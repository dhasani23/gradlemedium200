package com.gradlemedium200.payment.dto;

import com.gradlemedium200.payment.model.Payment;
import com.gradlemedium200.payment.model.PaymentStatus;
import com.gradlemedium200.payment.model.Transaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Data Transfer Object for payment response information.
 * Used to encapsulate payment processing results to be sent back to clients.
 */
public class PaymentResponse {

    private Long paymentId;
    private PaymentStatus status;
    private String transactionId;
    private String message;
    private LocalDateTime timestamp;
    private BigDecimal amount;
    private String currency;
    private LocalDateTime createdAt;

    /**
     * Default constructor
     */
    public PaymentResponse() {
        this.timestamp = LocalDateTime.now();
        this.createdAt = LocalDateTime.now();
    }

    /**
     * Constructor with all fields
     *
     * @param paymentId     ID of the payment
     * @param status        Status of the payment
     * @param transactionId Gateway transaction ID
     * @param message       Response message
     * @param timestamp     Timestamp of the response
     * @param amount        Payment amount
     * @param currency      Currency code
     * @param createdAt     Creation timestamp
     */
    public PaymentResponse(Long paymentId, PaymentStatus status, String transactionId, 
                          String message, LocalDateTime timestamp,
                          BigDecimal amount, String currency, LocalDateTime createdAt) {
        this.paymentId = paymentId;
        this.status = status;
        this.transactionId = transactionId;
        this.message = message;
        this.timestamp = timestamp != null ? timestamp : LocalDateTime.now();
        this.amount = amount;
        this.currency = currency;
        this.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
    }
    
    /**
     * Constructor with essential fields
     *
     * @param paymentId     ID of the payment
     * @param status        Status of the payment
     * @param transactionId Gateway transaction ID
     * @param message       Response message
     * @param timestamp     Timestamp of the response
     */
    public PaymentResponse(Long paymentId, PaymentStatus status, String transactionId, 
                          String message, LocalDateTime timestamp) {
        this(paymentId, status, transactionId, message, timestamp, null, null, null);
    }

    /**
     * Static factory method to create response from payment and transaction.
     *
     * @param payment     The payment entity
     * @param transaction The transaction entity
     * @return PaymentResponse object with data from payment and transaction
     */
    public static PaymentResponse fromPayment(Payment payment, Transaction transaction) {
        if (payment == null) {
            return createErrorResponse("Payment information missing");
        }
        
        String transId = transaction != null ? transaction.getGatewayTransactionId() : null;
        String responseMsg = transaction != null ? 
                             transaction.getResponseMessage() : 
                             getDefaultMessageForStatus(payment.getStatus());
        
        return new PaymentResponse(
                payment.getId(),
                payment.getStatus(),
                transId,
                responseMsg,
                LocalDateTime.now(),
                payment.getAmount(),
                payment.getCurrency(),
                payment.getCreatedAt()
        );
    }

    /**
     * Creates an error response with the given message.
     *
     * @param message Error message to include in the response
     * @return PaymentResponse object with FAILED status and error message
     */
    public static PaymentResponse createErrorResponse(String message) {
        return new PaymentResponse(
                null,
                PaymentStatus.FAILED,
                null,
                message,
                LocalDateTime.now(),
                null,
                null,
                null
        );
    }

    /**
     * Helper method to get a default message based on payment status
     * 
     * @param status Payment status
     * @return Default message for the status
     */
    private static String getDefaultMessageForStatus(PaymentStatus status) {
        // FIXME: Consider moving these messages to a resource bundle for internationalization
        switch (status) {
            case COMPLETED:
                return "Payment completed successfully";
            case FAILED:
                return "Payment processing failed";
            case PENDING:
                return "Payment is pending";
            case PROCESSING:
                return "Payment is being processed";
            case REFUNDED:
                return "Payment has been refunded";
            case CANCELLED:
                return "Payment was cancelled";
            default:
                return "Unknown payment status";
        }
    }

    // Getters and setters

    public Long getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(Long paymentId) {
        this.paymentId = paymentId;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public void setStatus(PaymentStatus status) {
        this.status = status;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    public BigDecimal getAmount() {
        return amount;
    }
    
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
    
    public String getCurrency() {
        return currency;
    }
    
    public void setCurrency(String currency) {
        this.currency = currency;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PaymentResponse that = (PaymentResponse) o;
        return Objects.equals(paymentId, that.paymentId) &&
                status == that.status &&
                Objects.equals(transactionId, that.transactionId) &&
                Objects.equals(message, that.message) &&
                Objects.equals(timestamp, that.timestamp) &&
                Objects.equals(amount, that.amount) &&
                Objects.equals(currency, that.currency) &&
                Objects.equals(createdAt, that.createdAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(paymentId, status, transactionId, message, timestamp, amount, currency, createdAt);
    }

    @Override
    public String toString() {
        return "PaymentResponse{" +
                "paymentId=" + paymentId +
                ", status=" + status +
                ", transactionId='" + transactionId + '\'' +
                ", message='" + message + '\'' +
                ", timestamp=" + timestamp +
                ", amount=" + amount +
                ", currency='" + currency + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}