package integration;

/**
 * Minimal integration contract so Module B can be developed independently of the team's Order class.
 * During integration, create an adapter around domain.Order rather than duplicating or editing that class.
 */
public interface OrderDeliveryView {
    String getOrderId();
    double getDeliveryDistanceKm();
    int getItemCount();
    double getFoodSubtotal();
    String getCustomerEmail();
    String getCustomerName();
}
