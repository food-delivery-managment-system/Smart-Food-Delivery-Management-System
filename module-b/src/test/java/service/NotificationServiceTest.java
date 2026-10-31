package service;
import integration.OrderDeliveryView;
import notification.NotificationSender;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {
 @Mock NotificationSender sender;
 private OrderDeliveryView order() {
  return new OrderDeliveryView() {
   public String getOrderId(){return "o-7";} public double getDeliveryDistanceKm(){return 3;}
   public int getItemCount(){return 2;} public double getFoodSubtotal(){return 25;}
   public String getCustomerEmail(){return "person@example.com";} public String getCustomerName(){return "Sam";}
  };
 }
 @Test void notifiesWhenDriverAssigned() {
  NotificationService service = new NotificationService(sender);
  service.notifyDriverAssigned(order(),"Lina");
  verify(sender).send(eq("person@example.com"),contains("o-7"),contains("Lina"));
  assertEquals(1,service.getHistory().size());
 }
 @Test void notifiesDeliveryLifecycleEvents() {
  NotificationService service = new NotificationService(sender);
  service.notifyOutForDelivery(order()); service.notifyDelivered(order());
  verify(sender,times(2)).send(eq("person@example.com"),anyString(),anyString());
  assertEquals(2,service.getHistory().size());
 }
 @Test void rejectsMissingOrder() {
  NotificationService service = new NotificationService(sender);
  assertThrows(IllegalArgumentException.class,()->service.notifyDelivered(null));
  verifyNoInteractions(sender);
 }
}
