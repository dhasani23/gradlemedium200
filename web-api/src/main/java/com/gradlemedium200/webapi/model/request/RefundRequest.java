package com.gradlemedium200.webapi.model.request;

import java.math.BigDecimal;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;

/**
 * Request model for payment refund processing
 */
public class RefundRequest {
    
    @NotBlank(message = "Payment ID is required")
    private String paymentId;
    
    @NotNull(message = "Refund amount is required")
    @Positive(message = "Refund amount must be greater than zero")
    private BigDecimal amount;
    
    private String reason;
    
    // Indicates whether this is a full refund or partial refund
    private boolean fullRefund = false;

    // Getters and Setters
    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public boolean isFullRefund() {
        return fullRefund;
    }

    public void setFullRefund(boolean fullRefund) {
        this.fullRefund = fullRefund;
    }

    @Override
    public String toString() {
        return "RefundRequest{" +
                "paymentId='" + paymentId + '\'' +
                ", amount=" + amount +
                ", reason='" + reason + '\'' +
                ", fullRefund=" + fullRefund +
                '}';
    }
}