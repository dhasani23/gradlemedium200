package com.gradlemedium200.payment.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entity that represents a payment transaction record with gateway information.
 * 
 * This class tracks the details of individual payment transactions processed through
 * various payment gateways. It maintains a reference to the parent Payment entity
 * and records gateway-specific information, response codes, and transaction lifecycle.
 * 
 * @see com.gradlemedium200.payment.model.Payment
 * @see com.gradlemedium200.payment.model.TransactionStatus
 */
public class Transaction {
    
    private Long id;
    private Payment payment;
    private String gatewayName;
    private String gatewayTransactionId;
    private BigDecimal amount;
    private TransactionStatus status;
    private String responseCode;
    private String responseMessage;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
    
    /**
     * Default constructor
     */
    public Transaction() {
        this.createdAt = LocalDateTime.now();
        this.status = TransactionStatus.INITIATED;
    }
    
    /**
     * Constructs a new Transaction with essential fields
     * 
     * @param payment The payment this transaction is associated with
     * @param gatewayName Name of the payment gateway used
     * @param amount Transaction amount
     */
    public Transaction(Payment payment, String gatewayName, BigDecimal amount) {
        this();
        this.payment = payment;
        this.gatewayName = gatewayName;
        this.amount = amount;
    }
    
    /**
     * Updates the transaction status with gateway response information.
     * This method is typically called when a response is received from the payment gateway.
     * 
     * @param status Updated transaction status
     * @param responseCode Response code from the payment gateway
     * @param responseMessage Response message from the payment gateway
     */
    public void updateStatus(TransactionStatus status, String responseCode, String responseMessage) {
        this.status = status;
        this.responseCode = responseCode;
        this.responseMessage = responseMessage;
        
        // If the transaction reached a terminal state, update the completion time
        if (status.isTerminal()) {
            this.completedAt = LocalDateTime.now();
        }
    }
    
    /**
     * Marks the transaction as completed and sets the completedAt timestamp.
     * This is a convenience method for successful transaction completion.
     */
    public void markCompleted() {
        this.status = TransactionStatus.COMPLETED;
        this.completedAt = LocalDateTime.now();
    }
    
    /**
     * Checks if the transaction was successful based on status and response codes.
     * A successful transaction has COMPLETED status and typically has gateway-specific
     * success response codes.
     * 
     * @return true if the transaction was successful
     */
    public boolean isSuccessful() {
        // Primary check is based on transaction status
        if (status != TransactionStatus.COMPLETED) {
            return false;
        }
        
        // Additional verification based on gateway response code
        // Common success codes start with "0" or "00" but may vary by gateway
        if (responseCode == null) {
            // FIXME: Decide how to handle missing response codes - should this be considered successful?
            return false;
        }
        
        // Response code validation logic
        // This is a simplified implementation and should be enhanced based on 
        // specific gateway response code patterns
        return responseCode.equals("00") || responseCode.equals("0") || 
               responseCode.startsWith("2") || "SUCCESS".equals(responseCode);
    }
    
    /**
     * Calculates the transaction processing duration.
     * 
     * @return Processing duration in seconds, or -1 if the transaction hasn't completed
     */
    public long getProcessingDuration() {
        if (completedAt == null || createdAt == null) {
            return -1;
        }
        
        // Calculate the duration between creation and completion
        return java.time.Duration.between(createdAt, completedAt).getSeconds();
    }
    
    // Getters and Setters
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Payment getPayment() {
        return payment;
    }
    
    public void setPayment(Payment payment) {
        this.payment = payment;
    }
    
    public String getGatewayName() {
        return gatewayName;
    }
    
    public void setGatewayName(String gatewayName) {
        this.gatewayName = gatewayName;
    }
    
    public String getGatewayTransactionId() {
        return gatewayTransactionId;
    }
    
    public void setGatewayTransactionId(String gatewayTransactionId) {
        this.gatewayTransactionId = gatewayTransactionId;
    }
    
    public BigDecimal getAmount() {
        return amount;
    }
    
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
    
    public TransactionStatus getStatus() {
        return status;
    }
    
    public void setStatus(TransactionStatus status) {
        this.status = status;
    }
    
    public String getResponseCode() {
        return responseCode;
    }
    
    public void setResponseCode(String responseCode) {
        this.responseCode = responseCode;
    }
    
    public String getResponseMessage() {
        return responseMessage;
    }
    
    public void setResponseMessage(String responseMessage) {
        this.responseMessage = responseMessage;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getCompletedAt() {
        return completedAt;
    }
    
    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Transaction that = (Transaction) o;
        return Objects.equals(id, that.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return "Transaction{" +
                "id=" + id +
                ", paymentId=" + (payment != null ? payment.getId() : null) +
                ", gatewayName='" + gatewayName + '\'' +
                ", gatewayTransactionId='" + gatewayTransactionId + '\'' +
                ", amount=" + amount +
                ", status=" + status +
                ", responseCode='" + responseCode + '\'' +
                '}';
    }
    
    // TODO: Add validation for amount to ensure it matches the payment amount
    // TODO: Consider adding transaction type (CHARGE, REFUND, etc.)
    // TODO: Add support for tracking partial refunds and multiple related transactions
}