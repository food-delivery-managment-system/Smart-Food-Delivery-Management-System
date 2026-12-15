package service;
import org.junit.jupiter.api.Test;
import strategy.pricing.*;
import static org.junit.jupiter.api.Assertions.*;
class PricingServiceTest {
 @Test void calculatesDistanceBasedDeliveryAndFinalTotal() {
  PricingService s = new PricingService(2,1.5);
  assertEquals(8.0,s.calculateDeliveryFee(4));
  assertEquals(28.0,s.calculateFinalTotal(20,4,new NormalPricingStrategy()));
 }
 @Test void appliesPeakMultiplier() {
  assertEquals(25.0,new PeakHourPricingStrategy(1.25).calculate(20));
 }
 @Test void addsExpressFee() {
  assertEquals(25.0,new ExpressPricingStrategy(5).calculate(20));
 }
 @Test void appliesPromotionalDiscount() {
  assertEquals(15.0,new PromotionalPricingStrategy(0.25).calculate(20));
 }
 @Test void rejectsInvalidValues() {
  assertThrows(IllegalArgumentException.class,()->new NormalPricingStrategy().calculate(-1));
  assertThrows(IllegalArgumentException.class,()->new PromotionalPricingStrategy(1.1));
  assertThrows(IllegalArgumentException.class,()->new PricingService(1,-1));
  assertThrows(IllegalArgumentException.class,()->new PricingService(1,1).calculateDeliveryFee(-2));
 }
}
