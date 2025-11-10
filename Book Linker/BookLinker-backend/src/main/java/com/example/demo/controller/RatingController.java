package com.example.demo.controller;

import com.example.demo.model.Rating;
import com.example.demo.service.RatingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/ratings")
@CrossOrigin(origins = "http://localhost:5173")
public class RatingController {
    private final RatingService ratingService;

    public RatingController(RatingService ratingService) {
        this.ratingService = ratingService;
    }

    @PostMapping("/submit")
    public CompletableFuture<ResponseEntity<Map<String, Object>>> submitRating(
            @RequestBody Rating rating,
            @RequestHeader("X-User-Email") String userEmail) {
        
        if (userEmail == null || userEmail.isBlank()) {
            return CompletableFuture.completedFuture(
                ResponseEntity.badRequest().body(Map.of(
                    "error", "Missing user identification",
                    "details", "X-User-Email header is required"
                ))
            );
        }

        if (rating.getRatedEmail() == null || 
            rating.getStars() < 1 || 
            rating.getStars() > 5) {
            return CompletableFuture.completedFuture(
                ResponseEntity.badRequest().body(Map.of(
                    "error", "Invalid rating data",
                    "details", "Missing required fields or invalid rating value"
                ))
            );
        }

        if (userEmail.equals(rating.getRatedEmail())) {
            return CompletableFuture.completedFuture(
                ResponseEntity.badRequest().body(Map.of(
                    "error", "Invalid rating",
                    "details", "Cannot rate yourself"
                ))
            );
        }

        rating.setRaterEmail(userEmail);

        return ratingService.submitRating(rating)
            .thenApply(result -> ResponseEntity.ok(Map.of(
                "message", "Rating submitted successfully",
                "ratingId", result.get("ratingId"),
                "averageRating", result.get("averageRating"),
                "ratingCount", result.get("ratingCount")
            )))
            .exceptionally(e -> ResponseEntity.internalServerError()
                .body(Map.of(
                    "error", "Failed to submit rating",
                    "details", e.getMessage()
                )));
    }

    @GetMapping("/user/{email}")
    public CompletableFuture<ResponseEntity<List<Rating>>> getRatingsForUser(
            @PathVariable String email,
            @RequestParam(defaultValue = "10") int limit) {
        return ratingService.getRatingsByUser(email, limit)
            .thenApply(ResponseEntity::ok)
            .exceptionally(e -> ResponseEntity.internalServerError().build());
    }

    @GetMapping("/stats/{email}")
    public CompletableFuture<ResponseEntity<Map<String, Object>>> getUserRatingStats(
            @PathVariable String email) {
        return ratingService.getUserRatingStats(email)
            .thenApply(ResponseEntity::ok)
            .exceptionally(e -> ResponseEntity.internalServerError()
                .body(Map.of(
                    "error", "Failed to fetch rating stats",
                    "details", e.getMessage()
                )));
    }
}