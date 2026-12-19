package com.example.demo.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** What donors may change on their own account page. */
public class AccountForm {

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email address")
    @Size(max = 200, message = "Email must be at most 200 characters")
    private String email;

    @NotNull
    private String currentPassword = "";

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = DonorForm.normalizeEmail(email);
    }

    public String getCurrentPassword() {
        return currentPassword;
    }

    public void setCurrentPassword(String currentPassword) {
        this.currentPassword = currentPassword;
    }
}
