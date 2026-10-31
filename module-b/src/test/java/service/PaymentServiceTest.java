package service;
import domain.payment.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class PaymentServiceTest {
 @Test void completesAndRecordsCashPayment() {
  PaymentService s = new PaymentService();
  Payment p = s.processCashPayment("o1",12.349,true);
  assertEquals(PaymentStatus.COMPLETED,p.getStatus());
  assertEquals(PaymentMethod.CASH,p.getMethod());
  assertEquals(12.35,p.getAmount(),0.001);
  assertEquals(1,s.getPayments().size());
 }
 @Test void rejectsInvalidPaymentAndInvalidOrder() {
  PaymentService s = new PaymentService();
  assertThrows(IllegalArgumentException.class,()->s.processCashPayment("o1",0,true));
  assertThrows(IllegalArgumentException.class,()->s.processCashPayment("o1",10,false));
  assertTrue(s.getPayments().isEmpty());
 }
}
