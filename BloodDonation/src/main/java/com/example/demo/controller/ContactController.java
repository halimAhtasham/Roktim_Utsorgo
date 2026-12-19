package com.example.demo.controller;

import com.example.demo.service.EmailService;
import jakarta.validation.constraints.Size;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ContactController {

    private static final Logger log = LoggerFactory.getLogger(ContactController.class);

    private final EmailService emailService;

    public ContactController(EmailService emailService) {
        this.emailService = emailService;
    }

    @PostMapping("/contact/send")
    public String handleContactForm(
            @RequestParam("user_name") @Size(max = 100) String userName,
            @RequestParam("user_email") @Size(max = 200) String userEmail,
            @RequestParam("email_subject") @Size(max = 150) String subject,
            @RequestParam("email_message") @Size(max = 5000) String messageText,
            RedirectAttributes redirectAttributes) {

        try {
            emailService.sendMessage(userName, userEmail, subject, messageText);
            redirectAttributes.addFlashAttribute("message", "Your message has been sent successfully!");
        } catch (MailException e) {
            log.error("Contact email could not be sent", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Sorry, your message could not be sent. Please try again later.");
        }
        return "redirect:/contact";
    }
}