package com.example.demo.controller;

import com.example.demo.model.WishlistItem;
import com.example.demo.service.WishlistService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/wishlist")
@CrossOrigin(origins = "http://localhost:5173")

public class WishlistController {

    private final WishlistService wishlistService;

    public WishlistController(WishlistService wishlistService) {
        this.wishlistService = wishlistService;
    }

    @PostMapping("/add")
    public CompletableFuture<ResponseEntity<String>> addToWishlist(@RequestParam String userEmail, @RequestParam String bookId) {
        return wishlistService.addToWishlist(userEmail, bookId)
                .thenApply(unused -> ResponseEntity.ok("Book added to wishlist."))
                .exceptionally(e -> ResponseEntity.status(500).body("Failed to add to wishlist: " + e.getMessage()));
    }

    @DeleteMapping("/remove")
    public CompletableFuture<ResponseEntity<String>> removeFromWishlist(@RequestParam String userEmail, @RequestParam String bookId) {
        return wishlistService.removeFromWishlist(userEmail, bookId)
                .thenApply(unused -> ResponseEntity.ok("Book removed from wishlist."))
                .exceptionally(e -> ResponseEntity.status(500).body("Failed to remove from wishlist: " + e.getMessage()));
    }

    @GetMapping("/get")
    public CompletableFuture<ResponseEntity<List<WishlistItem>>> getWishlist(@RequestParam String userEmail) {
        return wishlistService.getWishlist(userEmail)
                .thenApply(ResponseEntity::ok)
                .exceptionally(e -> ResponseEntity.status(500).build());
    }
}
