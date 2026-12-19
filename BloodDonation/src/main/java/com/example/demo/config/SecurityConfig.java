package com.example.demo.config;

import com.example.demo.service.CustomUserDetailsService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.util.Assert;

@Configuration
public class SecurityConfig {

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
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(encoder);
        provider.setUserDetailsService(users);
        return provider;
    }

    // Security filter chain
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, AuthenticationManager authenticationManager) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/", "/register", "/login", "/admin-login", "/error", "/contact/**", "/contact.html", "/index.html", "/about-us.html", "/gallery-2.html", "/faq.html", "/css/**", "/js/**", "/images/**", "/fonts/**").permitAll()
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .successHandler((request, response, authentication) -> {
                            boolean isAdmin = authentication.getAuthorities().stream()
                                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
                            response.sendRedirect(request.getContextPath() + (isAdmin ? "/admin" : "/"));
                        })
                        .failureHandler((request, response, exception) -> {
                            // Only decides which login page shows the error
                            boolean adminPage = "admin".equals(request.getParameter("source"));
                            response.sendRedirect(request.getContextPath() + (adminPage ? "/admin-login?error" : "/login?error"));
                        })
                        .permitAll()
                )
                .authenticationManager(authenticationManager)
                .logout(logout -> logout
                        .logoutSuccessUrl("/")
                        .permitAll()
                );

        return http.build();
    }

}
