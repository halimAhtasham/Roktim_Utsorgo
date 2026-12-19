package com.example.demo.controller;

import com.example.demo.dto.AccountForm;
import com.example.demo.dto.DonorForm;
import com.example.demo.service.DonorService;
import com.example.demo.service.PasswordResetService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AccountController {

    private final DonorService donorService;
    private final PasswordResetService passwordResetService;

    public AccountController(DonorService donorService, PasswordResetService passwordResetService) {
        this.donorService = donorService;
        this.passwordResetService = passwordResetService;
    }

    @GetMapping("/forgot-password")
    public String showForgotPassword() {
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    public String sendResetLink(@RequestParam @Size(max = 200) String email) {
        passwordResetService.sendLinks(email);
        return "redirect:/forgot-password?sent"; // the same answer for every address
    }

    @GetMapping("/reset-password")
    public String showResetPassword(@RequestParam(defaultValue = "") String token, Model model) {
        model.addAttribute("token", token);
        model.addAttribute("valid", passwordResetService.isValid(token));
        return "reset-password";
    }

    @PostMapping("/reset-password")
    public String resetPassword(@RequestParam String token, @RequestParam String password, Model model) {
        if (!DonorForm.isAcceptablePassword(password)) {
            model.addAttribute("passwordError", true);
            return showResetPassword(token, model);
        }
        if (passwordResetService.reset(token, password)) {
            return "redirect:/login?reset";
        }
        return showResetPassword(token, model);
    }

    @GetMapping("/account")
    public String showAccount(@ModelAttribute("form") AccountForm form, Authentication authentication) {
        form.setEmail(donorService.emailOf(authentication.getName()));
        return "account";
    }

    @PostMapping("/account")
    public String updateAccount(@Valid @ModelAttribute("form") AccountForm form, BindingResult result,
                                Authentication authentication) {
        if (!result.hasErrors()) {
            if (donorService.changeEmail(authentication.getName(), form.getEmail(), form.getCurrentPassword())) {
                return "redirect:/account?saved";
            }
            result.rejectValue("currentPassword", "wrong", "That is not your current password.");
        }
        return "account";
    }
}
