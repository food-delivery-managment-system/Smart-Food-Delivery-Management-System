package service;
import domain.driver.*;
import integration.OrderDeliveryView;
import org.junit.jupiter.api.Test;
import notification.NotificationSender;
import org.mockito.ArgumentCaptor;
import static org.mockito.Mockito.*;
import strategy.driver.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
class DriverServiceTest {
 private OrderDeliveryView order(double distance, int items) {
  return new OrderDeliveryView() {
   public String getOrderId(){return "o1";} public double getDeliveryDistanceKm(){return distance;}
   public int getItemCount(){return items;} public double getFoodSubtotal(){return 20;}
   public String getCustomerEmail(){return "customer@example.com";} public String getCustomerName(){return "Customer";}
  };
 }
 @Test void assignsEligibleDriverAndMarksBusy() {
  DriverService s = new DriverService();
  MotorcycleDriver d = new MotorcycleDriver("m","M",0,0,30,10);
  s.addDriver(d);
  Driver result = s.assignDriver(order(4,2), new FastestDriverStrategy());
  assertSame(d,result); assertEquals(DriverStatus.BUSY,d.getStatus());
 }
 @Test void sendsDriverAssignedNotificationAfterSuccessfulAssignment() {
  NotificationSender sender = mock(NotificationSender.class);
  NotificationService notifications = new NotificationService(sender);
  DriverService service = new DriverService(notifications);
  MotorcycleDriver driver = new MotorcycleDriver("m", "Mina", 0, 0, 30, 10);
  OrderDeliveryView order = order(4, 2);
  service.addDriver(driver);

  assertSame(driver, service.assignDriver(order, new FastestDriverStrategy()));

  ArgumentCaptor<String> message = ArgumentCaptor.forClass(String.class);
  verify(sender).send(eq("customer@example.com"), contains("o1"), message.capture());
  assertTrue(message.getValue().contains("Mina"));
 }
 @Test void doesNotNotifyWhenNoDriverCanBeAssigned() {
  NotificationSender sender = mock(NotificationSender.class);
  DriverService service = new DriverService(new NotificationService(sender));
  service.addDriver(new MotorcycleDriver("m", "Mina", 0, 0, 30, 2));

  assertNull(service.assignDriver(order(4, 2), new FastestDriverStrategy()));

  verifyNoInteractions(sender);
 }
 @Test void rejectsUnavailableOrIneligibleDrivers() {
  DriverService s = new DriverService();
  MotorcycleDriver d = new MotorcycleDriver("m","M",0,0,30,2);
  d.setStatus(DriverStatus.BUSY); s.addDriver(d);
  assertNull(s.assignDriver(order(4,2), new FastestDriverStrategy()));
 }
 @Test void rejectsNullAndDuplicateDrivers() {
  DriverService s = new DriverService();
  assertThrows(IllegalArgumentException.class, () -> s.addDriver(null));
  s.addDriver(new CarDriver("c","C",0,0,30,10,10));
  assertThrows(IllegalArgumentException.class, () -> s.addDriver(new CarDriver("c","Other",0,0,30,10,10)));
 }
 @Test void nearestStrategyPicksCloserDriver() {
  Driver near = new CarDriver("near","Near",0.01,0,30,20,10);
  Driver far = new CarDriver("far","Far",10,10,30,20,10);
  assertEquals("near", new NearestDriverStrategy(0,0).select(List.of(far,near),5).getId());
 }
 @Test void fastestStrategyPicksHighestSpeed() {
  Driver slow = new CarDriver("s","Slow",0,0,20,20,10);
  Driver fast = new CarDriver("f","Fast",0,0,60,20,10);
  assertEquals("f",new FastestDriverStrategy().select(List.of(slow,fast),10).getId());
 }
}
