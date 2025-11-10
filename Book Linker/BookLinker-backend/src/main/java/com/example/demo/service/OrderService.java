package com.example.demo.service;

import com.example.demo.model.*;
import com.google.firebase.FirebaseApp;
import com.google.firebase.database.*;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.CompletableFuture;

@Service
public class OrderService {
    private final DatabaseReference cartRef;
    private final DatabaseReference bookRef;
    private final DatabaseReference orderRef;

    public OrderService(FirebaseApp firebaseApp) {
        this.cartRef = FirebaseDatabase.getInstance(firebaseApp).getReference("carts");
        this.bookRef = FirebaseDatabase.getInstance(firebaseApp).getReference("books");
        this.orderRef = FirebaseDatabase.getInstance(firebaseApp).getReference("orders");
    }

    private String sanitizeEmail(String email) {
        return email.replace(".", ",");
    }

    public CompletableFuture<String> placeOrder(String userEmail) {
        String safeEmail = sanitizeEmail(userEmail);
        CompletableFuture<String> future = new CompletableFuture<>();

        // Fetch cart items
        cartRef.child(safeEmail).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    future.completeExceptionally(new RuntimeException("Cart is empty"));
                    return;
                }

                List<OrderItem> orderItems = new ArrayList<>();
                List<CompletableFuture<OrderItem>> itemFutures = new ArrayList<>();

                for (DataSnapshot child : snapshot.getChildren()) {
                    CartItem cartItem = child.getValue(CartItem.class);
                    if (cartItem != null) {
                        CompletableFuture<OrderItem> itemFuture = new CompletableFuture<>();
                        itemFutures.add(itemFuture);

                        // Fetch book details for each cart item
                        bookRef.child(cartItem.getBookId()).addListenerForSingleValueEvent(new ValueEventListener() {
                            @Override
                            public void onDataChange(DataSnapshot bookSnap) {
                                Book book = bookSnap.getValue(Book.class);
                                if (book != null) {
                                    OrderItem item = new OrderItem(
                                            cartItem.getBookId(),
                                            book.getName(),
                                            cartItem.getQuantity(),
                                            book.getPrice()
                                    );
                                    itemFuture.complete(item);
                                } else {
                                    itemFuture.completeExceptionally(new RuntimeException("Book not found: " + cartItem.getBookId()));
                                }
                            }

                            @Override
                            public void onCancelled(DatabaseError error) {
                                itemFuture.completeExceptionally(error.toException());
                            }
                        });
                    }
                }

                // When all items are processed
                CompletableFuture.allOf(itemFutures.toArray(new CompletableFuture[0]))
                        .thenApply(v -> {
                            // Collect all order items and calculate total
                            double totalAmount = 0.0;
                            for (CompletableFuture<OrderItem> itemFuture : itemFutures) {
                                try {
                                    OrderItem item = itemFuture.get();
                                    orderItems.add(item);
                                    totalAmount += item.getTotalPrice();
                                } catch (Exception e) {
                                    future.completeExceptionally(e);
                                    return null;
                                }
                            }

                            // Create and save the order
                            String orderId = UUID.randomUUID().toString();
                            Order order = new Order();
                            order.setOrderId(orderId);
                            order.setUserEmail(userEmail);
                            order.setItems(orderItems);
                            order.setTotalAmount(totalAmount);
                            order.setOrderTimestamp(System.currentTimeMillis());
                            order.setStatus("Pending");

                            // Save order to Firebase
                            orderRef.child(safeEmail).child(orderId).setValue(order, (databaseError, databaseReference) -> {
                                if (databaseError != null) {
                                    future.completeExceptionally(databaseError.toException());
                                } else {
                                    // Clear the cart after successful order placement
                                    cartRef.child(safeEmail).removeValue((error, ref) -> {
                                        if (error != null) {
                                            future.completeExceptionally(error.toException());
                                        } else {
                                            future.complete(orderId);
                                        }
                                    });
                                }
                            });

                            return null;
                        })
                        .exceptionally(ex -> {
                            future.completeExceptionally(ex);
                            return null;
                        });
            }

            @Override
            public void onCancelled(DatabaseError error) {
                future.completeExceptionally(error.toException());
            }
        });

        return future;
    }


    public CompletableFuture<List<Order>> getUserOrders(String userEmail) {
        CompletableFuture<List<Order>> future = new CompletableFuture<>();
        String safeEmail = sanitizeEmail(userEmail);
        orderRef.child(safeEmail).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                List<Order> orders = new ArrayList<>();
                for (DataSnapshot child : snapshot.getChildren()) {
                    Order order = child.getValue(Order.class);
                    if (order != null) {
                        orders.add(order);
                    }
                }
                future.complete(orders);
            }

            @Override
            public void onCancelled(DatabaseError error) {
                future.completeExceptionally(error.toException());
            }
        });
        return future;
    }
}
