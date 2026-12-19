package com.example.demo.dto;

import jakarta.validation.constraints.AssertTrue;

public class RegistrationForm extends DonorForm {

    private String password;

    @AssertTrue(message = "Password must be at least 8 characters (and not extremely long)")
    public boolean isPasswordValid() {
        return password != null && isAcceptablePassword(password);
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
