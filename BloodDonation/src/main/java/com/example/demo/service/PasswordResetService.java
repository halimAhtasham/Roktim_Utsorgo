package com.example.demo.service;

import com.example.demo.dto.DonorForm;
import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class PasswordResetService {

    static final Duration LINK_LIFETIME = Duration.ofMinutes(30);
    private static final Duration TIME_BETWEEN_EMAILS = Duration.ofMinutes(2);
    private static final Logger log = LoggerFactory.getLogger(PasswordResetService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final DonorSessions sessions;
    private final String baseUrl;
    private final SecureRandom random = new SecureRandom();

    // The address comes from configuration: a request's Host header can be forged
    public PasswordResetService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                                EmailService emailService, DonorSessions sessions,
                                @Value("${app.base-url}") String baseUrl) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.sessions = sessions;
        this.baseUrl = baseUrl;
    }

    /**
     * Emails a link for each account using this address. Runs in the background, so the reply
     * takes equally long whether or not the address is registered.
     */
    @Async
    public void sendLinks(String email) {
        String address = DonorForm.normalizeEmail(email);
        if (address == null) {
            return;
        }
        Instant expires = Instant.now().plus(LINK_LIFETIME);
        Map<String, String> links = new LinkedHashMap<>();
        for (User user : userRepository.findTop10ByEmailOrderById(address)) {
            byte[] bytes = new byte[32];
            random.nextBytes(bytes);
            String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
            if (userRepository.startReset(user.getId(), hash(token), expires, expires.minus(TIME_BETWEEN_EMAILS)) == 1) {
                links.put(user.getUserName(), baseUrl + "/reset-password?token=" + token);
            }
        }
        if (links.isEmpty()) {
            return;
        }
        try {
            emailService.sendPasswordReset(address, links, LINK_LIFETIME.toMinutes());
        } catch (MailException e) {
            log.error("Password reset email could not be sent", e);
        }
    }

    public boolean isValid(String token) {
        return find(hash(token)) != null;
    }

    /** Returns false when the link is unknown, expired or already used. */
    public boolean reset(String token, String newPassword) {
        String hash = hash(token);
        User user = find(hash);
        if (user == null || userRepository.finishReset(hash, passwordEncoder.encode(newPassword), Instant.now()) == 0) {
            return false;
        }
        sessions.end(user.getUserName());
        return true;
    }

    private User find(String hash) {
        return userRepository.findByResetTokenHashAndResetTokenExpiresAfter(hash, Instant.now());
    }

    private static String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
