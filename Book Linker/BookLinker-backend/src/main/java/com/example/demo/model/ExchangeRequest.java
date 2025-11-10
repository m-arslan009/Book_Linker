package com.example.demo.model;

import com.google.firebase.database.Exclude;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class ExchangeRequest {
    private String id;
    private String requesterId;
    private String targetBookId;
    private String targetUserEmail; // Add this field
    private String offeredBookTitle;
    private String offeredBookAuthor;
    private String offeredBookISBN;
    private String offeredBookCondition;
    private String offeredBookId; // Add this field
    private String offeredBookImageUrl; // Add this field for offered book image
    private String status; // "pending", "accepted", "rejected"
    private Date createdAt;
    private String safeRequesterEmail; // For Firebase key compatibility

    public ExchangeRequest() {
        // Default constructor required for Firebase deserialization
    }

    public ExchangeRequest(String requesterId, String targetBookId, String targetUserEmail,
                         String offeredBookTitle, String offeredBookAuthor, 
                         String offeredBookISBN, String offeredBookCondition, String offeredBookId) {
        this.requesterId = requesterId;
        this.targetBookId = targetBookId;
        this.targetUserEmail = targetUserEmail;
        this.offeredBookTitle = offeredBookTitle;
        this.offeredBookAuthor = offeredBookAuthor;
        this.offeredBookISBN = offeredBookISBN;
        this.offeredBookCondition = offeredBookCondition;
        this.offeredBookId = offeredBookId;
        this.status = "pending";
        this.createdAt = new Date();
    }

    // Getters and Setters with null checks
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getRequesterId() {
        return requesterId;
    }

    public void setRequesterId(String requesterId) {
        this.requesterId = requesterId;
    }

    public String getTargetBookId() {
        return targetBookId;
    }

    public void setTargetBookId(String targetBookId) {
        this.targetBookId = targetBookId;
    }

    public String getTargetUserEmail() {
        return targetUserEmail;
    }

    public void setTargetUserEmail(String targetUserEmail) {
        this.targetUserEmail = targetUserEmail;
    }

    public String getOfferedBookTitle() {
        return offeredBookTitle;
    }

    public void setOfferedBookTitle(String offeredBookTitle) {
        this.offeredBookTitle = offeredBookTitle != null ? offeredBookTitle : "";
    }

    public String getOfferedBookAuthor() {
        return offeredBookAuthor;
    }

    public void setOfferedBookAuthor(String offeredBookAuthor) {
        this.offeredBookAuthor = offeredBookAuthor != null ? offeredBookAuthor : "";
    }

    public String getOfferedBookISBN() {
        return offeredBookISBN;
    }

    public void setOfferedBookISBN(String offeredBookISBN) {
        this.offeredBookISBN = offeredBookISBN != null ? offeredBookISBN : "";
    }

    public String getOfferedBookCondition() {
        return offeredBookCondition;
    }

    public void setOfferedBookCondition(String offeredBookCondition) {
        this.offeredBookCondition = offeredBookCondition != null ? offeredBookCondition : "good";
    }

    public String getOfferedBookId() {
        return offeredBookId;
    }

    public void setOfferedBookId(String offeredBookId) {
        this.offeredBookId = offeredBookId;
    }

    public String getOfferedBookImageUrl() {
        return offeredBookImageUrl;
    }

    public void setOfferedBookImageUrl(String offeredBookImageUrl) {
        this.offeredBookImageUrl = offeredBookImageUrl;
    }

    public String getStatus() {
        return status != null ? status : "pending";
    }

    public void setStatus(String status) {
        this.status = status != null ? status : "pending";
    }

    public Date getCreatedAt() {
        return createdAt != null ? createdAt : new Date();
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt != null ? createdAt : new Date();
    }

    @Exclude
    public String getSafeRequesterEmail() {
        return safeRequesterEmail;
    }

    public void setSafeRequesterEmail(String email) {
        this.safeRequesterEmail = email != null ? email.replace(".", ",") : null;
    }

    @Override
    public String toString() {
        return "ExchangeRequest{" +
                "id='" + id + '\'' +
                ", requesterId='" + requesterId + '\'' +
                ", targetBookId='" + targetBookId + '\'' +
                ", targetUserEmail='" + targetUserEmail + '\'' +
                ", offeredBookTitle='" + offeredBookTitle + '\'' +
                ", offeredBookImageUrl='" + offeredBookImageUrl + '\'' +
                ", status='" + status + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }

    @Exclude
    public Map<String, Object> toMap() {
        Map<String, Object> result = new HashMap<>();
        result.put("id", id);
        result.put("requesterId", requesterId);
        result.put("targetBookId", targetBookId);
        result.put("targetUserEmail", targetUserEmail);
        result.put("offeredBookTitle", offeredBookTitle);
        result.put("offeredBookAuthor", offeredBookAuthor);
        result.put("offeredBookISBN", offeredBookISBN);
        result.put("offeredBookCondition", offeredBookCondition);
        result.put("offeredBookId", offeredBookId);
        result.put("offeredBookImageUrl", offeredBookImageUrl); // Add this field
        result.put("status", getStatus());
        result.put("createdAt", getCreatedAt().getTime());
        result.put("safeRequesterEmail", safeRequesterEmail);
        return result;
    }
}