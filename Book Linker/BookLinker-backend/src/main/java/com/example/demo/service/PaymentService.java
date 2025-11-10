package com.example.demo.service;

import com.example.demo.model.PaymentRequest;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;

import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class PaymentService {

    public Map<String, Object> createPaymentIntent(PaymentRequest paymentRequest) throws Exception {
      
        PaymentIntentCreateParams params =
                PaymentIntentCreateParams.builder()
                        .setAmount((long) paymentRequest.getAmount())
                        .setCurrency(paymentRequest.getCurrency())
                        .setReceiptEmail(paymentRequest.getReceiptEmail())
                        .putMetadata("orderId", paymentRequest.getOrderId()) // Save orderId in Stripe
                        .build();
    
        PaymentIntent paymentIntent = PaymentIntent.create(params);
    
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("clientSecret", paymentIntent.getClientSecret());
    
        return responseData;
    }
}
