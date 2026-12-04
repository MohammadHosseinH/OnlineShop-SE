package org.example.model;

/**
 * Immutable outcome reported by the payment gateway.
 */
public final class PaymentResult {

    private final boolean success;
    private final String transactionId;
    private final Money paidAmount;
    private final String message;

    private PaymentResult(boolean success, String transactionId, Money paidAmount, String message) {
        this.success = success;
        this.transactionId = transactionId;
        this.paidAmount = paidAmount;
        this.message = message;
    }

    public static PaymentResult successful(String transactionId, Money paidAmount) {
        Validations.requireNotBlank(transactionId, "transaction id");
        Validations.requireNonNull(paidAmount, "paid amount");
        return new PaymentResult(true, transactionId, paidAmount, "Payment approved");
    }

    public static PaymentResult failed(String message) {
        return new PaymentResult(false, null, Money.ZERO, message);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public Money getPaidAmount() {
        return paidAmount;
    }

    public String getMessage() {
        return message;
    }
}
