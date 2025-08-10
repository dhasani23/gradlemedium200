package com.gradlemedium200.webapi.model.request;

import javax.validation.constraints.NotBlank;

/**
 * Request model for payment verification
 */
public class PaymentVerificationRequest {
    
    @NotBlank(message = "Payment ID is required")
    private String paymentId;
    
    @NotBlank(message = "Transaction ID is required")
    private String transactionId;
    
    // Optional verification token provided by payment gateway
    private String verificationToken;

    // Getters and Setters
    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public String getVerificationToken() {
        return verificationToken;
    }

    public void setVerificationToken(String verificationToken) {
        this.verificationToken = verificationToken;
    }

    @Override
    public String toString() {
        return "PaymentVerificationRequest{" +
                "paymentId='" + paymentId + '\'' +
                ", transactionId='" + transactionId + '\'' +
                ", verificationToken='" + (verificationToken != null ? "[PRESENT]" : "[NOT_PRESENT]") + '\'' +
                '}';
    }
}