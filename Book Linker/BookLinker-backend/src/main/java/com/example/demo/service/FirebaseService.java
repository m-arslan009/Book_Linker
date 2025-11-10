package com.example.demo.service;

import com.example.demo.model.Message;
import com.google.firebase.database.*;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.Map;

@Service
public class FirebaseService {

    private final DatabaseReference database = FirebaseDatabase.getInstance().getReference();

    private String sanitizeEmail(String email) {
        return email.replace(".", ",");
    }

    public CompletableFuture<String> createOrGetChatRoom(String senderEmail, String receiverEmail) {
        CompletableFuture<String> future = new CompletableFuture<>();

        String sanitizedSender = sanitizeEmail(senderEmail);
        String sanitizedReceiver = sanitizeEmail(receiverEmail);

        DatabaseReference chatRoomsRef = database.child("chatRooms");

        chatRoomsRef.child(sanitizedSender).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                for (DataSnapshot roomSnapshot : snapshot.getChildren()) {
                    if (roomSnapshot.hasChild(sanitizedReceiver)) {
                        // Chat room already exists
                        future.complete(roomSnapshot.getKey());
                        return;
                    }
                }

                // No chat room found -> create a new one
                String chatId = database.child("chats").push().getKey();
                if (chatId == null) {
                    future.completeExceptionally(new RuntimeException("Failed to create chatId"));
                    return;
                }

                // Save chat room mapping for both sender and receiver
                chatRoomsRef.child(sanitizedSender).child(chatId).child(sanitizedReceiver).setValueAsync(true);
                chatRoomsRef.child(sanitizedReceiver).child(chatId).child(sanitizedSender).setValueAsync(true);

                future.complete(chatId);
            }

            @Override
            public void onCancelled(DatabaseError error) {
                future.completeExceptionally(new RuntimeException(error.getMessage()));
            }
        });

        return future;
    }

    public List<Map<String, String>> getChattedUsersWithChatIds(String currentUserEmail) throws Exception {
        CompletableFuture<List<Map<String, String>>> future = new CompletableFuture<>();
        String sanitizedEmail = sanitizeEmail(currentUserEmail);
    
        DatabaseReference userChatRoomsRef = database.child("chatRooms").child(sanitizedEmail);
    
        userChatRoomsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                List<Map<String, String>> result = new ArrayList<>();
    
                for (DataSnapshot chatRoom : snapshot.getChildren()) {
                    String chatId = chatRoom.getKey();
    
                    for (DataSnapshot userSnapshot : chatRoom.getChildren()) {
                        String otherUserSanitizedEmail = userSnapshot.getKey();
    
                        if (!otherUserSanitizedEmail.equals(sanitizedEmail)) {
                            String originalEmail = otherUserSanitizedEmail.replace(",", ".");
    
                            Map<String, String> entry = new HashMap<>();
                            entry.put("email", originalEmail);
                            entry.put("chatId", chatId);
    
                            result.add(entry);
                        }
                    }
                }
    
                future.complete(result);
            }
    
            @Override
            public void onCancelled(DatabaseError error) {
                future.completeExceptionally(new RuntimeException(error.getMessage()));
            }
        });
    
        return future.get(); // synchronous return for controller
    }
    
    public void sendMessage(String chatId, Message message) {
        String sanitizedSender = sanitizeEmail(message.getSenderEmail());
        String sanitizedReceiver = sanitizeEmail(message.getReceiverEmail());

        // Sender path
        DatabaseReference senderRef = database.child("chats").child(chatId)
                .child("messages").child(sanitizedSender).child(sanitizedReceiver);

        // Receiver path (mirror for both users)
        DatabaseReference receiverRef = database.child("chats").child(chatId)
                .child("messages").child(sanitizedReceiver).child(sanitizedSender);

        // Generate message ID
        String messageId = senderRef.push().getKey();
        message.setMessageId(messageId);

        // Store message for both sender and receiver
        senderRef.child(messageId).setValueAsync(message);
        receiverRef.child(messageId).setValueAsync(message);
    }

    public CompletableFuture<List<Message>> getMessages(String chatId, String senderEmail, String receiverEmail) {
        CompletableFuture<List<Message>> future = new CompletableFuture<>();

        String sanitizedSender = sanitizeEmail(senderEmail);
        String sanitizedReceiver = sanitizeEmail(receiverEmail);

        DatabaseReference messagesRef = database.child("chats").child(chatId)
                .child("messages").child(sanitizedSender).child(sanitizedReceiver);

        messagesRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                List<Message> messages = new ArrayList<>();
                for (DataSnapshot data : snapshot.getChildren()) {
                    Message message = data.getValue(Message.class);
                    messages.add(message);
                }
                future.complete(messages);
            }

            @Override
            public void onCancelled(DatabaseError error) {
                future.completeExceptionally(new RuntimeException(error.getMessage()));
            }
        });

        return future;
    }

    public void deleteMessage(String chatId, String senderEmail, String receiverEmail, String messageId) {
        String sanitizedSender = sanitizeEmail(senderEmail);
        String sanitizedReceiver = sanitizeEmail(receiverEmail);

        // Remove message from both sender and receiver paths
        database.child("chats").child(chatId)
                .child("messages").child(sanitizedSender).child(sanitizedReceiver).child(messageId).removeValueAsync();

        database.child("chats").child(chatId)
                .child("messages").child(sanitizedReceiver).child(sanitizedSender).child(messageId).removeValueAsync();
    }

    public void updateSeen(String chatId, String senderEmail, String receiverEmail, String messageId) {
        String sanitizedSender = sanitizeEmail(senderEmail);
        String sanitizedReceiver = sanitizeEmail(receiverEmail);

        // Update seen status for both sender and receiver
        database.child("chats").child(chatId)
                .child("messages").child(sanitizedSender).child(sanitizedReceiver)
                .child(messageId).child("seen").setValueAsync(true);

        database.child("chats").child(chatId)
                .child("messages").child(sanitizedReceiver).child(sanitizedSender)
                .child(messageId).child("seen").setValueAsync(true);
    }
}
