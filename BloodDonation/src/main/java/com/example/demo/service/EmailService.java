package com.example.demo.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final String recipient;
    private final String sender;

    public EmailService(JavaMailSender mailSender,
                        @Value("${app.contact.recipient}") String recipient,
                        @Value("${spring.mail.username}") String sender) {
        this.mailSender = mailSender;
        this.recipient = recipient;
        this.sender = sender;
    }

    public void sendMessage(String name, String userEmail, String subject, String messageText) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(sender);
        message.setTo(recipient); // Your inbox
        message.setSubject("New Message from Blood Donation Website: " + subject);
        message.setText("Name: " + name + "\nEmail: " + userEmail + "\n\nMessage:\n" + messageText);
        message.setReplyTo(userEmail); //hit reply, goes to user

        mailSender.send(message);
    }

    public void sendPasswordReset(String to, Map<String, String> linksByUserName, long validMinutes) {
        StringBuilder text = new StringBuilder("Someone asked to reset the password for your Roktim Utsorgo account.\n");
        linksByUserName.forEach((userName, link) -> text.append("\nUsername: ").append(userName)
                .append("\nChoose a new password: ").append(link).append("\n"));
        text.append("\nThe link works once and expires in ").append(validMinutes).append(" minutes.\n")
                .append("If this was not you, ignore this email. Your password has not changed.\n");

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(sender);
        message.setTo(to);
        message.setSubject("Reset your Roktim Utsorgo password");
        message.setText(text.toString());
        mailSender.send(message);
    }
}
