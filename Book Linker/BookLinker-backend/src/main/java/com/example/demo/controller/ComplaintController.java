package com.example.demo.controller;

import com.example.demo.model.Complaint;
import com.example.demo.service.ComplaintService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/complaints")
@CrossOrigin(origins = "http://localhost:5173")
public class ComplaintController {

    private final ComplaintService complaintService;

    public ComplaintController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }
@PostMapping("/file")
public CompletableFuture<ResponseEntity<Map<String, String>>> fileComplaint(@RequestBody Map<String, String> complaintData) {
    // Validate required fields
    if (complaintData.get("natureOfConcern") == null || complaintData.get("details") == null ||
        complaintData.get("email") == null || complaintData.get("complaineeEmail") == null || complaintData.get("username") == null) {
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("error", "natureOfConcern, details, email, and username are required");
        return CompletableFuture.completedFuture(ResponseEntity.badRequest().body(errorResponse));
    }

    // Create complaint object
    Complaint complaint = new Complaint();
    complaint.setNatureOfConcern(complaintData.get("natureOfConcern"));
    complaint.setDetails(complaintData.get("details"));
    complaint.setEmail(complaintData.get("email"));
    complaint.setComplaineeEmail(complaintData.get("complaineeEmail"));
    complaint.setUsername(complaintData.get("username"));

    // File the complaint
    return complaintService.fileComplaint(complaint)
        .thenApply(complaintId -> {
            Map<String, String> response = new HashMap<>();
            response.put("message", "Complaint filed successfully");
            response.put("complaintId", complaintId);
            return ResponseEntity.ok(response);
        })
        .exceptionally(e -> {
            e.printStackTrace();
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Error filing complaint: " + e.getMessage());
            return ResponseEntity.internalServerError().body(errorResponse);
        });
}

   // ✅ New endpoint for general complaints (without complainee/email/username)
    @PostMapping("/file-general")
    public CompletableFuture<ResponseEntity<Map<String, String>>> fileGeneralComplaint(@RequestBody Map<String, String> complaintData) {
        if (complaintData.get("natureOfConcern") == null || complaintData.get("details") == null) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "natureOfConcern and details are required");
            return CompletableFuture.completedFuture(ResponseEntity.badRequest().body(errorResponse));
        }

        Complaint complaint = new Complaint();
        complaint.setNatureOfConcern(complaintData.get("natureOfConcern"));
        complaint.setDetails(complaintData.get("details"));
        // Leave email, username, and complaineeEmail as null

        return complaintService.fileComplaint(complaint)
            .thenApply(complaintId -> {
                Map<String, String> response = new HashMap<>();
                response.put("message", "General complaint filed successfully");
                response.put("complaintId", complaintId);
                return ResponseEntity.ok(response);
            })
            .exceptionally(e -> {
                e.printStackTrace();
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("error", "Error filing complaint: " + e.getMessage());
                return ResponseEntity.internalServerError().body(errorResponse);
            });
    }

}