package com.example.demo.controller;

import com.example.demo.model.Order;
import com.example.demo.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "http://localhost:5173")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/place")
    public CompletableFuture<ResponseEntity<String>> placeOrder(@RequestParam String userEmail) {
        return orderService.placeOrder(userEmail)
                .thenApply(orderId -> ResponseEntity.ok("Order placed with ID: " + orderId))
                .exceptionally(e -> ResponseEntity.status(500).body("Failed to place order: " + e.getMessage()));
    }

    @GetMapping("/getOrders")
    public CompletableFuture<ResponseEntity<List<Order>>> getUserOrders(@RequestParam String userEmail) {
        return orderService.getUserOrders(userEmail)
                .thenApply(ResponseEntity::ok)
                .exceptionally(e -> ResponseEntity.status(500).build());
    }
}
