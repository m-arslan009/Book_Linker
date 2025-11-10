package com.example.demo.controller;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseToken;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class UserAuthController {

    // 🔹 User Sign-Up (Register)
    @PostMapping("/signup")
    public ResponseEntity<?> signUp(@RequestBody Map<String, String> user) {
        try {
            // 🔹 Validate input
            if (user.get("email") == null || user.get("name") == null || user.get("role") == null
                    || user.get("uid") == null ||
                    user.get("email").isEmpty() || user.get("name").isEmpty() || user.get("role").isEmpty()
                    || user.get("uid").isEmpty()) {
                return ResponseEntity.badRequest().body("Error: Fields cannot be empty (email, name, role, uid)");
            }

            String email = user.get("email");
            String name = user.get("name");
            String role = user.get("role");
            String uid = user.get("uid");

            // Validate role
            if (!role.equals("Buyer") && !role.equals("Seller") && !role.equals("Donator") && !role.equals("Exchanger")
                    && !role.equals("Lender") && !role.equals("Borrower" )  && !role.equals("Admin")) {
                return ResponseEntity.badRequest().body("Error: Role must be buyer, seller, donator, exchanger or admin");
            }

            // Get database reference
            DatabaseReference databaseRef = FirebaseDatabase.getInstance()
                    .getReferenceFromUrl("https://book-link-2ee53-default-rtdb.firebaseio.com/");

            // Create a Map of user data to store in the database
            Map<String, Object> userData = new HashMap<>();
            userData.put("email", email);
            userData.put("name", name);
            userData.put("role", role);
            userData.put("uid", uid);

            // Store user data in the Firebase Realtime Database
            databaseRef.child("users").child(uid).setValueAsync(userData);

            // 🔹 Prepare response
            Map<String, String> response = new HashMap<>();
            response.put("message", "User data saved successfully");
            response.put("uid", uid);
            response.put("email", email);
            response.put("name", name);
            response.put("role", role);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    // 🔹 User Login (Verify Token)
    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestHeader("Authorization") String authorizationHeader) {
        try {
            // 🔹 Extract and verify Firebase ID Token
            if (!authorizationHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body("Invalid Authorization header format");
            }

            String idToken = authorizationHeader.replace("Bearer ", "").trim();
            FirebaseToken decodedToken = FirebaseAuth.getInstance().verifyIdToken(idToken);
            String uid = decodedToken.getUid();

            return ResponseEntity.ok("Login successful! UID: " + uid);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(401).body("Invalid token: " + e.getMessage());
        }
    }
}