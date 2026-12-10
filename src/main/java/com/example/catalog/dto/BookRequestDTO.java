package com.example.catalog.dto;

import jakarta.validation.constraints.NotBlank;

public record BookRequestDTO(
        String isbn,
        @NotBlank String title,
        String author,
        int year
) {
}