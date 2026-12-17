package service;
import integration.OrderDeliveryView;
import notification.NotificationSender;
import domain.Customer;
import domain.MenuItem;
import domain.Order;
import domain.OrderItem;
import domain.OrderStatus;
import domain.Restaurant;
import domain.StandardOrder;
import java.util.Collections;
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
 @Test void notifiesCustomerWhenOrderIsPlaced() {
  NotificationService service = new NotificationService(sender);
  service.notifyOrderPlaced(order());
  verify(sender).send(eq("person@example.com"), contains("o-7"), contains("received your order"));
  assertEquals(1, service.getHistory().size());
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

 @Test void orderServiceAutomaticallyNotifiesLifecycleChanges() {
  NotificationService notifications = new NotificationService(sender);
  OrderService orders = new OrderService(notifications);
  Customer customer = new Customer("c-1", "Sam", "123", "person@example.com", "Home", 3);
  Restaurant restaurant = new Restaurant("r-1", "Kitchen", true, 5, 10, Collections.emptyList());
  MenuItem item = new MenuItem("m-1", "Meal", 20, true);
  Order order = new StandardOrder("o-7", customer, restaurant,
          Collections.singletonList(new OrderItem(item, 1)));

  orders.placeOrder(order);
  orders.updateOrderStatus(order, OrderStatus.CONFIRMED);
  orders.updateOrderStatus(order, OrderStatus.PREPARING);
  orders.updateOrderStatus(order, OrderStatus.READY);
  orders.updateOrderStatus(order, OrderStatus.OUT_FOR_DELIVERY);
  orders.updateOrderStatus(order, OrderStatus.DELIVERED);

  verify(sender, times(5)).send(eq("person@example.com"), anyString(), anyString());
  verify(sender).send(eq("person@example.com"), contains("o-7"), contains("out for delivery"));
  verify(sender).send(eq("person@example.com"), contains("o-7"), contains("delivered"));
  assertEquals(5, notifications.getHistory().size());
 }
}
