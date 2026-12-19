package com.example.demo.dto;

import com.example.demo.model.User;

/** What other users may see about a donor. Never add the password here. */
public record DonorView(String userName, int age, String city, String phone, String bloodGroup) {

    public static DonorView from(User user) {
        return new DonorView(user.getUserName(), (int) user.getAge(), user.getCity(), user.getPhone(), user.getBloodGroup());
    }
}
