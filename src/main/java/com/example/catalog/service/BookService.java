package com.example.catalog.service;

import com.example.catalog.dto.BookRequestDTO;
import com.example.catalog.dto.BookResponseDTO;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Service;

@Service
public class BookService {

    private final Map<Long, Book> books = new LinkedHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(0);

    public BookResponseDTO create(BookRequestDTO request) {
        Long id = idGenerator.incrementAndGet();
        Book book = new Book(id, request.isbn(), request.title(), request.author(), request.year());
        books.put(id, book);
        return toResponse(book);
    }

    public List<BookResponseDTO> list() {
        return books.values().stream()
                .map(this::toResponse)
                .toList();
    }

    public BookResponseDTO get(Long id) {
        Book book = books.get(id);
        return book != null ? toResponse(book) : null;
    }

    public BookResponseDTO update(Long id, BookRequestDTO request) {
        Book updated = new Book(id, request.isbn(), request.title(), request.author(), request.year());
        books.put(id, updated);
        return toResponse(updated);
    }

    public void delete(Long id) {
        books.remove(id);
    }

    private BookResponseDTO toResponse(Book book) {
        return new BookResponseDTO(book.id(), book.isbn(), book.title(), book.author(), book.year());
    }
}