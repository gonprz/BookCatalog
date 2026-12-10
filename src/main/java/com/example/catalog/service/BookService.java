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
        if (request == null || isBlank(request.isbn()) || isBlank(request.title()) || isBlank(request.author())) {
            throw new InvalidBookException("isbn, title y author son obligatorios");
        }
        if (request.year() < 0) {
            throw new InvalidBookException("year no puede ser negativo");
        }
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
        if (book == null) {
            throw new BookNotFoundException("Book not found");
        }
        return toResponse(book);
    }

    public BookResponseDTO update(Long id, BookRequestDTO request) {
        if (!books.containsKey(id)) {
            throw new BookNotFoundException("Book not found");
        }
        Book updated = new Book(id, request.isbn(), request.title(), request.author(), request.year());
        books.put(id, updated);
        return toResponse(updated);
    }

    public void delete(Long id) {
        if (!books.containsKey(id)) {
            throw new BookNotFoundException("Book not found");
        }
        books.remove(id);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private BookResponseDTO toResponse(Book book) {
        return new BookResponseDTO(book.id(), book.isbn(), book.title(), book.author(), book.year());
    }
}