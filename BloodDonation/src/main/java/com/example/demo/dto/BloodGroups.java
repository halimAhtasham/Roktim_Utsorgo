package com.example.demo.dto;

import java.util.List;

public final class BloodGroups {

    public static final String PATTERN = "(A|B|AB|O)[+-]";
    public static final List<String> ALL = List.of("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-");

    private BloodGroups() {
    }
}
