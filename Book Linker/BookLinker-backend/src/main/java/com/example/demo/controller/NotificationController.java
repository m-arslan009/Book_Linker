package com.example.demo.controller;

import com.example.demo.model.Notification;
import com.google.firebase.FirebaseApp;
import com.google.firebase.database.*;

import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "http://localhost:5173")
public class NotificationController {

    private final FirebaseApp firebaseApp;

    public NotificationController(FirebaseApp firebaseApp) {
        this.firebaseApp = firebaseApp;
    }

    @GetMapping("/{userEmail}")
    public CompletableFuture<List<Notification>> getUserNotifications(@PathVariable String userEmail) {
        CompletableFuture<List<Notification>> future = new CompletableFuture<>();
    
        String sanitizedEmail = userEmail.replace(".", ",");
    
        DatabaseReference userNotificationsRef = FirebaseDatabase.getInstance(firebaseApp)
                .getReference("notifications")
                .child(sanitizedEmail);
    
        userNotificationsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                List<Notification> notifications = new ArrayList<>();
                for (DataSnapshot snap : snapshot.getChildren()) {
                    Notification notification = snap.getValue(Notification.class);
                    if (notification != null) {
                        notifications.add(notification);
                    }
                }
                future.complete(notifications);
            }
    
            @Override
            public void onCancelled(DatabaseError error) {
                future.completeExceptionally(error.toException());
            }
        });
    
        return future;
    }
    
}
