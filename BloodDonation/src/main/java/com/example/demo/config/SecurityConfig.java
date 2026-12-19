package com.example.demo.config;

import com.example.demo.service.CustomUserDetailsService;
import com.example.demo.service.DonorService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.session.HttpSessionEventPublisher;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy;
import org.springframework.util.Assert;

@Configuration
public class SecurityConfig {

    // Scripts may only come from this site, so keep them in files under /js instead of inside pages
    private static final String CONTENT_SECURITY_POLICY = String.join("; ",
            "default-src 'self'",
            "style-src 'self' 'unsafe-inline' https://fonts.googleapis.com",
            "font-src 'self' https://fonts.gstatic.com",
            "img-src 'self' data:",
            "frame-src https://www.google.com",
            "object-src 'none'",
            "base-uri 'self'",
            "form-action 'self'",
            "frame-ancestors 'none'");

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // The admin account comes from configuration and is checked first, so donor data can never block it
    @Bean
    public AuthenticationManager authenticationManager(CustomUserDetailsService donors,
                                                       PasswordEncoder encoder,
                                                       @Value("${app.admin.username}") String adminUserName,
                                                       @Value("${app.admin.password}") String adminPassword) {
        Assert.hasText(adminPassword, "ADMIN_PASSWORD must be set");
        UserDetailsService admin = new InMemoryUserDetailsManager(
                User.withUsername(adminUserName).password(encoder.encode(adminPassword)).roles("ADMIN").build());
        return new ProviderManager(provider(admin, encoder), provider(donors, encoder));
    }

    private DaoAuthenticationProvider provider(UserDetailsService users, PasswordEncoder encoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(users);
        provider.setPasswordEncoder(encoder);
        return provider;
    }

    // Remembers who is logged in, so a password reset can end a donor's other sessions
    @Bean
    public SessionRegistry sessionRegistry() {
        return new SessionRegistryImpl();
    }

    @Bean
    public HttpSessionEventPublisher httpSessionEventPublisher() {
        return new HttpSessionEventPublisher();
    }

    // Security filter chain
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, AuthenticationManager authenticationManager,
                                           SessionRegistry sessionRegistry, DonorService donorService) throws Exception {
        http
                .headers(headers -> headers
                        .contentSecurityPolicy(csp -> csp.policyDirectives(CONTENT_SECURITY_POLICY))
                        .referrerPolicy(referrer -> referrer.policy(ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN))
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/account").hasRole("USER")
                        .requestMatchers("/", "/register", "/login", "/admin-login", "/forgot-password", "/reset-password", "/error", "/contact/**", "/contact.html", "/index.html", "/about-us.html", "/gallery-2.html", "/faq.html", "/css/**", "/js/**", "/images/**", "/fonts/**").permitAll()
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .successHandler((request, response, authentication) -> {
                            boolean isAdmin = authentication.getAuthorities().stream()
                                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
                            // Donors from before email was asked for could not reset a forgotten password
                            String next = isAdmin ? "/admin"
                                    : donorService.emailOf(authentication.getName()) == null ? "/account?add" : "/";
                            response.sendRedirect(request.getContextPath() + next);
                        })
                        .failureHandler((request, response, exception) -> {
                            // Only decides which login page shows the error
                            boolean adminPage = "admin".equals(request.getParameter("source"));
                            // A database failure is not the visitor's mistake
                            String reason = exception instanceof AuthenticationServiceException ? "unavailable" : "error";
                            response.sendRedirect(request.getContextPath() + (adminPage ? "/admin-login?" : "/login?") + reason);
                        })
                        .permitAll()
                )
                .authenticationManager(authenticationManager)
                .sessionManagement(session -> session.sessionConcurrency(concurrency -> concurrency
                        .maximumSessions(-1) // no limit, only tracked
                        .sessionRegistry(sessionRegistry)
                        .expiredUrl("/login?expired")))
                .logout(logout -> logout
                        .logoutSuccessUrl("/")
                        .permitAll()
                );

        return http.build();
    }

}
