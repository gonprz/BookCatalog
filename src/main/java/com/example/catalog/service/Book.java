package com.example.catalog.service;

public record Book(
        Long id,
        String isbn,
        String title,
        String author,
        int year
) {
}