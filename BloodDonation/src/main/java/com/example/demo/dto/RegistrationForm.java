package com.example.demo.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;

public class RegistrationForm extends DonorForm {

    private String password;

    @AssertTrue(message = "Please agree before registering")
    private boolean consent;

    @AssertTrue(message = "Password must be at least 8 characters (and not extremely long)")
    public boolean isPasswordValid() {
        return isAcceptablePassword(password);
    }

    // Optional when an admin edits an older account, but required for new ones
    @Override
    @NotBlank(message = "Email is required")
    public String getEmail() {
        return super.getEmail();
    }

    public boolean isConsent() {
        return consent;
    }

    public void setConsent(boolean consent) {
        this.consent = consent;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
