package service;
import domain.driver.Driver;
import domain.driver.DriverStatus;
import integration.OrderDeliveryView;
import strategy.driver.DriverSelectionStrategy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
/** Finds eligible available drivers and marks the selected driver busy. */
public class DriverService {
    private final List<Driver> drivers = new ArrayList<>();
    private final NotificationService notificationService;

    public DriverService() {
        this(null);
    }

    public DriverService(NotificationService notificationService) {
        this.notificationService = notificationService;
    }
    public void addDriver(Driver driver) {
        if (driver == null) throw new IllegalArgumentException("Driver is required");
        if (drivers.stream().anyMatch(d -> d.getId().equals(driver.getId()))) throw new IllegalArgumentException("Duplicate driver id");
        drivers.add(driver);
    }
    public List<Driver> getDrivers() { return Collections.unmodifiableList(drivers); }
    public Driver assignDriver(OrderDeliveryView order, DriverSelectionStrategy strategy) {
        if (order == null || strategy == null) throw new IllegalArgumentException("Order and strategy are required");
        double distance = order.getDeliveryDistanceKm();
        int itemCount = order.getItemCount();
        if (!Double.isFinite(distance) || distance < 0 || itemCount <= 0) throw new IllegalArgumentException("Invalid order delivery details");
        List<Driver> eligible = drivers.stream()
            .filter(d -> d.getStatus() == DriverStatus.AVAILABLE)
            .filter(d -> d.canDeliver(distance, itemCount)).toList();
        Driver selected = strategy.select(eligible, distance);
        if (selected == null || !eligible.contains(selected)) return null;
        selected.setStatus(DriverStatus.BUSY);
        if (notificationService != null) {
            notificationService.notifyDriverAssigned(order, selected.getName());
        }
        return selected;
    }
}
