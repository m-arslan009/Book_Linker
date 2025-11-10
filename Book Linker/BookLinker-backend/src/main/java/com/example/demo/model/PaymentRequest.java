package com.example.demo.model;

public class PaymentRequest {
    private int amount; // in **cents** (stripe take it in cents)
    private String currency;
    private String receiptEmail;
    private String orderId;

    public PaymentRequest() {}

    public PaymentRequest(int amount, String currency, String receiptEmail, String orderId) {
        this.amount = amount;
        this.currency = currency;
        this.receiptEmail = receiptEmail;
        this.orderId = orderId;
    }

    // getters and setters
    public int getAmount() { return amount; }
    public void setAmount(int amount) { this.amount = amount; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public String getReceiptEmail() { return receiptEmail; }
    public void setReceiptEmail(String receiptEmail) { this.receiptEmail = receiptEmail; }

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
}
