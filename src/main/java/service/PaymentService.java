package service;
import domain.payment.Payment;
import domain.payment.PaymentMethod;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
/** Processes and records cash-on-delivery payments. */
public class PaymentService {
    private final List<Payment> payments = new ArrayList<>();
    public Payment processCashPayment(String orderId, double amount, boolean orderValid) {
        if (!orderValid) throw new IllegalArgumentException("Cannot pay for an invalid order");
        Payment payment = new Payment(orderId, amount, PaymentMethod.CASH);
        payment.markCompleted();
        payments.add(payment);
        return payment;
    }
    public List<Payment> getPayments() { return Collections.unmodifiableList(payments); }
}
