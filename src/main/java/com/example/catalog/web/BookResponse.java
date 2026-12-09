package com.example.catalog.web;

public record BookResponse(
        Long id,
        String isbn,
        String title,
        String author,
        int year
) {
    public static BookResponse from(Book book) {
        return new BookResponse(
                book.id(),
                book.isbn(),
                book.title(),
                book.author(),
                book.year()
        );
    }
}