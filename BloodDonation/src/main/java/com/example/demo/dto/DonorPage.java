package com.example.demo.dto;

import java.util.List;

public record DonorPage(List<DonorView> donors, int page, int totalPages) {
}
