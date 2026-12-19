package com.example.demo.service;

import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

/** Logs a donor out everywhere, for example after a password reset. */
@Component
public class DonorSessions {

    private final SessionRegistry registry;

    public DonorSessions(SessionRegistry registry) {
        this.registry = registry;
    }

    public void end(String userName) {
        registry.getAllPrincipals().stream()
                .filter(principal -> principal instanceof UserDetails user && user.getUsername().equals(userName))
                .flatMap(principal -> registry.getAllSessions(principal, false).stream())
                .forEach(SessionInformation::expireNow);
    }
}
