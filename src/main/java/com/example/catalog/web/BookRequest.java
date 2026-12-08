package com.example.catalog.web;

public record BookRequest(
        String isbn,
        String title,
        String author,
        int year
) {
    public Book toBook(Long id) {
        return new Book(id, isbn, title, author, year);
    }
}