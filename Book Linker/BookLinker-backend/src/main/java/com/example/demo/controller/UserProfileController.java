package com.example.demo.controller;

import com.example.demo.service.ImageUploadService;
import com.example.demo.service.UserProfileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/profile")
@CrossOrigin(origins = "http://localhost:5173")
public class UserProfileController {
    @Autowired
    private ImageUploadService imageUploadService;

    @Autowired
    private UserProfileService userProfileService;

    // API to upload profile image and save to Firebase
    @PostMapping("/upload-image")
    public ResponseEntity<String> uploadProfileImage(@RequestParam("file") MultipartFile file,
            @RequestParam("email") String email) {
        try {
            String imageUrl = imageUploadService.uploadImage(file);

            // Save the imageUrl in Firebase with respective email
            userProfileService.saveUserProfileImage(email, imageUrl);

            return ResponseEntity.ok(imageUrl);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to upload profile image");
        }
    }
}
