package com.example.demo.controller;

import com.example.demo.model.Book;
import com.example.demo.service.BookService;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.concurrent.CompletableFuture;
import java.util.List;
import org.springframework.http.MediaType;

@RestController
@RequestMapping("/api/books")
@CrossOrigin(origins = "http://localhost:5173")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @PostMapping(value = "/add", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> addBook(
            @RequestPart("book") String bookJson,
            @RequestPart("image") MultipartFile imageFile,
            @RequestParam boolean isSeller) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            Book bookRequest = objectMapper.readValue(bookJson, Book.class);

            String bookId = bookService.addBook(bookRequest, imageFile, isSeller);
            return ResponseEntity.ok("Book added successfully with ID: " + bookId);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Failed to add book: " + e.getMessage());
        }
    }

    @GetMapping("/available-books")
    public CompletableFuture<List<Book>> getBooksByRole(
            @RequestParam String role,
            @RequestParam(required = false) String userEmail) {
        return bookService.getBooksByRole(role, userEmail);
    }

    @DeleteMapping("/delete")
    public ResponseEntity<?> deleteBook(
            @RequestParam String userEmail,
            @RequestParam String bookId) {
        try {
            bookService.deleteBook(userEmail, bookId).get();
            return ResponseEntity.ok("Book deleted successfully.");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Failed to delete book: " + e.getMessage());
        }
    }

    @GetMapping("/search")
    public CompletableFuture<ResponseEntity<List<Book>>> searchBooks(
            @RequestParam String query,
            @RequestParam(required = false) String userEmail) {
        return bookService.searchBooks(query, userEmail)
                .thenApply(books -> ResponseEntity.ok(books))
                .exceptionally(e -> ResponseEntity.status(500).build());
    }

    @GetMapping("/{bookId}")
    public CompletableFuture<ResponseEntity<Book>> getBookById(@PathVariable String bookId) {
        return bookService.getBookById(bookId)
                .thenApply(ResponseEntity::ok)
                .exceptionally(e -> ResponseEntity.status(404).build());
    }

    @PutMapping("/update-status")
    public ResponseEntity<?> updateBookStatus(
            @RequestParam String bookId,
            @RequestParam String userEmail,
            @RequestParam String newStatus) {
        try {
            bookService.updateBookStatus(bookId, userEmail, newStatus);
            return ResponseEntity.ok("Book status updated successfully.");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Failed to update book status: " + e.getMessage());
        }
    }
}
