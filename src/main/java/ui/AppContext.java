package ui;

import domain.MenuItem;
import domain.Order;
import domain.Restaurant;
import domain.driver.CarDriver;
import domain.driver.Driver;
import domain.driver.MotorcycleDriver;
import notification.ConsoleNotificationSender;
import notification.NotificationSender;
import notification.SmtpEmailSender;
import service.AuthService;
import service.DriverService;
import service.NotificationService;
import service.OrderService;
import service.PaymentService;
import service.PricingService;
import service.RestaurantService;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/** Holds the existing application services and the in-memory demo data used by the desktop UI. */
public final class AppContext {
    private final AuthService authService;
    private final List<Restaurant> restaurants = createRestaurants();
    private final RestaurantService restaurantService = new RestaurantService(restaurants);
    private final NotificationService notificationService = new NotificationService(createNotificationSender());
    private final OrderService orderService = new OrderService(notificationService);
    private final DriverService driverService = new DriverService(notificationService);
    private final PricingService pricingService = new PricingService(2.0, 0.5);
    private final PaymentService paymentService = new PaymentService();
    private final List<Order> orders = new ArrayList<>();
    private final Map<Order, Double> finalTotals = new IdentityHashMap<>();
    private final Map<Order, Driver> assignedDrivers = new IdentityHashMap<>();

    public AppContext() {
        this(new AuthService());
    }

    AppContext(AuthService authService) {
        this.authService = java.util.Objects.requireNonNull(authService, "Auth service is required");
        driverService.addDriver(new CarDriver("CAR-1", "Omar", 31.95, 35.91, 42, 30, 20));
        driverService.addDriver(new MotorcycleDriver("MOTO-1", "Lina", 31.96, 35.92, 35, 18));
    }

    private static List<Restaurant> createRestaurants() {
        List<Restaurant> values = new ArrayList<>();
        values.add(new Restaurant("REST-1", "Orange Kitchen", true, 20, 15, List.of(
                new MenuItem("OK-1", "Chicken Wrap", 18.0, true),
                new MenuItem("OK-2", "Crispy Chicken Meal", 24.0, true),
                new MenuItem("OK-3", "Garden Salad", 12.0, true))));
        values.add(new Restaurant("REST-2", "Green Plate", true, 15, 12, List.of(
                new MenuItem("GP-1", "Falafel Bowl", 16.0, true),
                new MenuItem("GP-2", "Grilled Halloumi", 21.0, true),
                new MenuItem("GP-3", "Lentil Soup", 10.0, true))));
        return values;
    }

    private static NotificationSender createNotificationSender() {
        if (System.getenv("SMTP_HOST") != null) {
            try {
                return SmtpEmailSender.fromEnvironment();
            } catch (IllegalArgumentException | IllegalStateException ignored) {
                // The console sender keeps the local demo usable without SMTP credentials.
            }
        }
        return new ConsoleNotificationSender();
    }

    public AuthService authService() { return authService; }
    public List<Restaurant> restaurants() { return restaurantService.getAvailableRestaurants(); }
    public RestaurantService restaurantService() { return restaurantService; }
    public NotificationService notificationService() { return notificationService; }
    public OrderService orderService() { return orderService; }
    public DriverService driverService() { return driverService; }
    public PricingService pricingService() { return pricingService; }
    public PaymentService paymentService() { return paymentService; }
    public List<Order> orders() { return orders; }
    public Map<Order, Double> finalTotals() { return finalTotals; }
    public Map<Order, Driver> assignedDrivers() { return assignedDrivers; }
}
