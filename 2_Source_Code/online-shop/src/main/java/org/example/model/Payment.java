package org.example.model;

import java.time.LocalDateTime;
import java.util.UUID;

import org.example.model.exception.BusinessRuleException;

/**
 * One payment attempt for an order.
 */
public class Payment {

    private static final int VISIBLE_REFERENCE_CHARS = 4;

    private final String id = UUID.randomUUID().toString();
    private final String orderId;
    private final Money amount;
    private PaymentStatus status = PaymentStatus.PENDING;
    private String transactionId;
    private String failureReason;
    private final LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime completedAt;

    public Payment(String orderId, Money amount) {
        this.orderId = Validations.requireNotBlank(orderId, "order id");
        this.amount = Validations.requireNonNull(amount, "amount");
    }

    public void markSuccessful(String transactionId) {
        if (status == PaymentStatus.SUCCESSFUL) {
            throw new BusinessRuleException("Payment is already confirmed");
        }
        this.transactionId = Validations.requireNotBlank(transactionId, "transaction id");
        this.status = PaymentStatus.SUCCESSFUL;
        this.completedAt = LocalDateTime.now();
    }

    public void markFailed(String reason) {
        if (status == PaymentStatus.SUCCESSFUL) {
            throw new BusinessRuleException("A confirmed payment cannot fail");
        }
        this.failureReason = reason;
        this.status = PaymentStatus.FAILED;
        this.completedAt = LocalDateTime.now();
    }

    public boolean isSuccessful() {
        return status == PaymentStatus.SUCCESSFUL;
    }

    public boolean amountMatches(Money paidAmount) {
        return amount.equals(paidAmount);
    }

    /** Transaction reference with all but the last characters hidden. */
    public String getMaskedTransactionId() {
        if (transactionId == null) {
            return "-";
        }
        int visible = Math.min(VISIBLE_REFERENCE_CHARS, transactionId.length());
        return "****" + transactionId.substring(transactionId.length() - visible);
    }

    public String getId() {
        return id;
    }

    public String getOrderId() {
        return orderId;
    }

    public Money getAmount() {
        return amount;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }
}
