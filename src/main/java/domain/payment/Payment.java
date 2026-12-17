package domain.payment;
import java.time.LocalDateTime;
import java.util.UUID;
/** Records the result of a cash payment. */
public class Payment {
    private final String paymentId = UUID.randomUUID().toString();
    private final String orderId;
    private final double amount;
    private final PaymentMethod method;
    private PaymentStatus status;
    private final LocalDateTime createdAt = LocalDateTime.now();
    public Payment(String orderId, double amount, PaymentMethod method) {
        if (orderId == null || orderId.isBlank()) throw new IllegalArgumentException("Order id is required");
        if (!Double.isFinite(amount) || amount <= 0) throw new IllegalArgumentException("Payment amount must be positive");
        if (method == null) throw new IllegalArgumentException("Payment method is required");
        this.orderId = orderId; this.amount = PricingAmount.round(amount); this.method = method; this.status = PaymentStatus.PENDING;
    }
    public void markCompleted() { status = PaymentStatus.COMPLETED; }
    public void markFailed() { status = PaymentStatus.FAILED; }
    public String getPaymentId() { return paymentId; }
    public String getOrderId() { return orderId; }
    public double getAmount() { return amount; }
    public PaymentMethod getMethod() { return method; }
    public PaymentStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    private static class PricingAmount { static double round(double v) { return Math.round(v * 100.0) / 100.0; } }
}
