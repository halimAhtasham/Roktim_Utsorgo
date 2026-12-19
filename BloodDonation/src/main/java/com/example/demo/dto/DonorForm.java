package com.example.demo.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

/** Donor details that a form may set. Deliberately has no id. */
public abstract class DonorForm {

    // BCrypt only accepts passwords up to 72 bytes
    private static final int MAX_PASSWORD_BYTES = 72;

    @NotNull(message = "Name is required")
    @Size(min = 2, max = 50, message = "Name must be 2 to 50 characters")
    private String userName;

    @NotBlank(message = "City is required")
    @Size(max = 100, message = "City must be at most 100 characters")
    private String city;

    @NotNull(message = "Age is required")
    @Min(value = 18, message = "Donors must be at least 18")
    @Max(value = 65, message = "Donors must be at most 65")
    private Integer age;

    @NotNull(message = "Phone is required")
    @Pattern(regexp = "\\+?[0-9][0-9 ()-]{5,18}", message = "Enter a valid phone number")
    private String phone;

    @NotNull(message = "Blood group is required")
    @Pattern(regexp = BloodGroups.PATTERN, message = "Choose a valid blood group")
    private String bloodGroup;

    @Email(message = "Enter a valid email address")
    @Size(max = 200, message = "Email must be at most 200 characters")
    private String email;

    public static boolean isAcceptablePassword(String password) {
        return password != null
                && password.length() >= 8
                && !password.isBlank()
                && password.getBytes(StandardCharsets.UTF_8).length <= MAX_PASSWORD_BYTES;
    }

    /** One spelling per address, so a reset request finds it. Blank becomes null. */
    public static String normalizeEmail(String email) {
        return email == null || email.isBlank() ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    private static String trim(String value) {
        return value == null ? null : value.trim();
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = trim(userName);
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = trim(city);
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = trim(phone);
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = trim(bloodGroup);
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = normalizeEmail(email);
    }
}
