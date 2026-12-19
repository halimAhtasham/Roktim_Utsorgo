package com.example.demo.dto;

import com.example.demo.model.User;
import jakarta.validation.constraints.AssertTrue;

public class DonorEditForm extends DonorForm {

    /** Optional: blank keeps the current password. */
    private String newPassword;

    public static DonorEditForm from(User user) {
        DonorEditForm form = new DonorEditForm();
        form.setUserName(user.getUserName());
        form.setCity(user.getCity());
        form.setAge((int) user.getAge());
        form.setPhone(user.getPhone());
        form.setBloodGroup(user.getBloodGroup());
        form.setEmail(user.getEmail());
        return form;
    }

    public boolean hasNewPassword() {
        return newPassword != null && !newPassword.isEmpty();
    }

    @AssertTrue(message = "Password must be at least 8 characters (and not extremely long)")
    public boolean isNewPasswordValid() {
        return !hasNewPassword() || isAcceptablePassword(newPassword);
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }
}
