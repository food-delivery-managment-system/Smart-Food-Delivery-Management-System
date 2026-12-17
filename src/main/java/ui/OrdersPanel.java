package ui;

import domain.Customer;
import domain.MenuItem;
import domain.Order;
import domain.OrderItem;
import domain.OrderStatus;
import domain.Restaurant;
import domain.StandardOrder;
import domain.User;
import domain.driver.Driver;
import domain.payment.Payment;
import strategy.driver.FastestDriverStrategy;
import strategy.pricing.NormalPricingStrategy;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.ImageIcon;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Creates orders through OrderService and exposes the implemented delivery actions. */
final class OrdersPanel extends JPanel {
    private final AppContext app;
    private final User user;
    private final Runnable onChange;
    private final JComboBox<Restaurant> restaurantChoice = new JComboBox<>();
    private final JPanel restaurantOptions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
    private final java.util.Map<String, JButton> restaurantButtons = new java.util.LinkedHashMap<>();
    private final JPanel menuCards = new JPanel(new GridLayout(0, 3, 14, 14));
    private final JSpinner quantity = new JSpinner(new SpinnerNumberModel(1, 1, 30, 1));
    private final DefaultListModel<CartEntry> cartModel = new DefaultListModel<>();
    private final JLabel cartHeading = new JLabel("Your cart (0 items)");
    private final JLabel cartFeedback = new JLabel(" ");
    private Timer cartFeedbackTimer;
    private final DefaultTableModel orderModel = new DefaultTableModel(
            new Object[]{"Order", "Restaurant", "Food total", "Delivery total", "Status", "Driver"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable orderTable = new JTable(orderModel);
    private String cartRestaurantId;

    OrdersPanel(AppContext app, User user, Runnable onChange) {
        this.app = app;
        this.user = user;
        this.onChange = onChange;
        cartFeedbackTimer = new Timer(2800, event -> cartFeedback.setText(" "));
        cartFeedbackTimer.setRepeats(false);
        setLayout(new BorderLayout());
        setBackground(UiStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(12, 18, 14, 18));
        configureCatalogChoices();
        JTabbedPane orderTabs = new JTabbedPane();
        orderTabs.addTab("Browse menu", createOrderComposer());
        orderTabs.addTab("Your orders", createOrdersSection());
        add(orderTabs, BorderLayout.CENTER);
        refresh();
    }

    private void configureCatalogChoices() {
        app.restaurants().forEach(restaurantChoice::addItem);
        restaurantChoice.addActionListener(event -> {
            loadMenu();
            updateRestaurantButtons();
        });
        restaurantOptions.setOpaque(false);
        for (Restaurant restaurant : app.restaurants()) {
            JButton choose = UiStyle.secondaryButton(restaurant.getName());
            choose.addActionListener(event -> restaurantChoice.setSelectedItem(restaurant));
            restaurantButtons.put(restaurant.getRestaurantId(), choose);
            restaurantOptions.add(choose);
        }
        updateRestaurantButtons();
        loadMenu();
    }

    private JPanel createOrderComposer() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(UiStyle.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiStyle.BORDER),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));
        JLabel title = new JLabel("Choose a restaurant and add a meal to your cart");
        title.setForeground(UiStyle.DARK);
        title.setFont(title.getFont().deriveFont(java.awt.Font.BOLD, 17f));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 0));
        controls.setOpaque(false);
        JLabel restaurantLabel = new JLabel("Choose a restaurant:");
        restaurantLabel.setFont(restaurantLabel.getFont().deriveFont(java.awt.Font.BOLD, 14f));
        controls.add(restaurantLabel); controls.add(restaurantOptions);
        controls.add(new JLabel("Quantity per meal:")); controls.add(quantity);

        JList<CartEntry> cart = new JList<>(cartModel);
        cart.setVisibleRowCount(3);
        cart.setCellRenderer((list, value, index, selected, focus) -> {
            JLabel label = new JLabel(value.item().getName() + "  x " + value.quantity()
                    + "  -  " + String.format("%.2f", value.total()));
            label.setOpaque(true);
            label.setBackground(selected ? new java.awt.Color(250, 232, 218) : UiStyle.WHITE);
            label.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
            return label;
        });
        JPanel cartBox = new JPanel(new BorderLayout(10, 0));
        cartBox.setOpaque(false);
        cartHeading.setFont(cartHeading.getFont().deriveFont(java.awt.Font.BOLD, 15f));
        cartBox.add(cartHeading, BorderLayout.NORTH);
        cartBox.add(new JScrollPane(cart), BorderLayout.CENTER);
        JButton remove = UiStyle.secondaryButton("Remove selected");
        remove.addActionListener(event -> {
            int selected = cart.getSelectedIndex();
            if (selected >= 0) cartModel.remove(selected);
            if (cartModel.isEmpty()) cartRestaurantId = null;
            updateCartHeading();
        });
        JButton clear = UiStyle.secondaryButton("Clear cart");
        clear.addActionListener(event -> {
            cartModel.clear();
            cartRestaurantId = null;
            updateCartHeading();
            cartFeedback.setText("Cart cleared.");
            cartFeedbackTimer.restart();
        });
        JPanel cartActions = new JPanel(new GridLayout(0, 1, 0, 6));
        cartActions.setOpaque(false);
        cartActions.add(remove);
        cartActions.add(clear);
        cartBox.add(cartActions, BorderLayout.EAST);
        cartFeedback.setForeground(new java.awt.Color(29, 120, 70));
        cartFeedback.setFont(cartFeedback.getFont().deriveFont(java.awt.Font.BOLD, 13f));
        cartBox.add(cartFeedback, BorderLayout.SOUTH);
        JButton place = UiStyle.primaryButton("Review cart & checkout");
        place.setEnabled(user instanceof Customer);
        place.addActionListener(event -> placeOrder());
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        JLabel pricing = new JLabel("Delivery fee: base 2.00 + 0.50 per km; cash on delivery.");
        pricing.setForeground(UiStyle.MUTED);
        bottom.add(pricing, BorderLayout.WEST);
        bottom.add(place, BorderLayout.EAST);

        JPanel menuArea = new JPanel(new BorderLayout(0, 8));
        menuArea.setOpaque(false);
        JLabel menuLabel = new JLabel("Menu — photo, meal name, price, and quick add");
        menuLabel.setFont(menuLabel.getFont().deriveFont(java.awt.Font.BOLD, 14f));
        menuArea.add(menuLabel, BorderLayout.NORTH);
        menuCards.setOpaque(false);
        JScrollPane menuScroll = new JScrollPane(menuCards);
        menuScroll.setBorder(BorderFactory.createEmptyBorder());
        menuScroll.getViewport().setBackground(UiStyle.BACKGROUND);
        menuArea.add(menuScroll, BorderLayout.CENTER);
        JPanel lower = new JPanel(new BorderLayout(0, 8));
        lower.setOpaque(false);
        lower.add(cartBox, BorderLayout.CENTER);
        lower.add(bottom, BorderLayout.SOUTH);
        JPanel content = new JPanel(new BorderLayout(0, 8));
        content.setOpaque(false);
        content.add(controls, BorderLayout.NORTH);
        content.add(menuArea, BorderLayout.CENTER);
        content.add(lower, BorderLayout.SOUTH);
        panel.add(title, BorderLayout.NORTH);
        panel.add(content, BorderLayout.CENTER);
        if (!(user instanceof Customer)) {
            place.setToolTipText("Order creation is available for customer accounts.");
        }
        return panel;
    }

    private JPanel createOrdersSection() {
        JPanel section = new JPanel(new BorderLayout(0, 9));
        section.setOpaque(false);
        JLabel heading = new JLabel("Your orders");
        heading.setForeground(UiStyle.DARK);
        heading.setFont(heading.getFont().deriveFont(java.awt.Font.BOLD, 17f));
        orderTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        orderTable.setRowHeight(30);
        orderTable.getTableHeader().setReorderingAllowed(false);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        JButton advance = UiStyle.primaryButton("Advance status");
        advance.addActionListener(event -> advanceStatus());
        JButton cancel = UiStyle.secondaryButton("Cancel pending");
        cancel.addActionListener(event -> cancelOrder());
        JButton assign = UiStyle.secondaryButton("Assign fastest driver");
        assign.addActionListener(event -> assignDriver());
        JButton payment = UiStyle.secondaryButton("Record cash payment");
        payment.addActionListener(event -> payCash());
        actions.add(advance); actions.add(cancel); actions.add(assign); actions.add(payment);

        section.add(heading, BorderLayout.NORTH);
        JScrollPane ordersScroll = new JScrollPane(orderTable);
        section.add(ordersScroll, BorderLayout.CENTER);
        section.add(actions, BorderLayout.SOUTH);
        return section;
    }

    private void loadMenu() {
        Restaurant restaurant = (Restaurant) restaurantChoice.getSelectedItem();
        menuCards.removeAll();
        if (restaurant != null) {
            app.restaurantService().getRestaurantMenu(restaurant.getRestaurantId())
                    .forEach(item -> menuCards.add(createMenuCard(restaurant, item)));
        }
        menuCards.revalidate();
        menuCards.repaint();
    }

    private void updateRestaurantButtons() {
        Restaurant selected = (Restaurant) restaurantChoice.getSelectedItem();
        restaurantButtons.forEach((restaurantId, button) -> {
            Restaurant restaurant = app.restaurants().stream()
                    .filter(value -> value.getRestaurantId().equals(restaurantId)).findFirst().orElse(null);
            if (restaurant == selected) {
                button.setBackground(UiStyle.ORANGE);
                button.setForeground(java.awt.Color.BLACK);
            } else {
                button.setBackground(UiStyle.WHITE);
                button.setForeground(UiStyle.DARK);
            }
        });
    }

    private JPanel createMenuCard(Restaurant restaurant, MenuItem item) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(UiStyle.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiStyle.BORDER),
                BorderFactory.createEmptyBorder(9, 9, 10, 9)));

        JLabel photo = new JLabel();
        photo.setHorizontalAlignment(SwingConstants.CENTER);
        photo.setPreferredSize(new Dimension(240, 178));
        photo.setOpaque(true);
        photo.setBackground(new java.awt.Color(243, 239, 232));
        String fileName = imageFor(item.getItemId());
        java.net.URL imageUrl = fileName == null ? null : getClass().getResource("/images/menu/" + fileName);
        if (imageUrl != null) {
            ImageIcon original = new ImageIcon(imageUrl);
            photo.setIcon(new ImageIcon(original.getImage().getScaledInstance(250, 178, Image.SCALE_SMOOTH)));
        } else {
            photo.setText("Food photo");
        }
        card.add(photo, BorderLayout.NORTH);

        JPanel details = new JPanel(new BorderLayout(0, 5));
        details.setOpaque(false);
        JLabel name = new JLabel(item.getName());
        name.setFont(name.getFont().deriveFont(java.awt.Font.BOLD, 15f));
        name.setForeground(UiStyle.DARK);
        JLabel price = new JLabel(String.format("%.2f", item.getPrice()) + " JOD");
        price.setFont(price.getFont().deriveFont(java.awt.Font.BOLD, 14f));
        price.setForeground(UiStyle.DARK);
        details.add(name, BorderLayout.NORTH);
        details.add(price, BorderLayout.CENTER);
        card.add(details, BorderLayout.CENTER);

        JButton add = UiStyle.primaryButton("Add to cart");
        add.setEnabled(user instanceof Customer && item.isAvailable());
        add.addActionListener(event -> addToCart(restaurant, item));
        card.add(add, BorderLayout.SOUTH);
        return card;
    }

    private String imageFor(String itemId) {
        return switch (itemId) {
            case "OK-1" -> "chicken-wrap.png";
            case "OK-2" -> "crispy-chicken.png";
            case "OK-3" -> "garden-salad.png";
            case "GP-1" -> "falafel-bowl.png";
            case "GP-2" -> "grilled-halloumi.png";
            case "GP-3" -> "lentil-soup.png";
            default -> null;
        };
    }

    private void addToCart(Restaurant restaurant, MenuItem item) {
        if (cartRestaurantId != null && !cartRestaurantId.equals(restaurant.getRestaurantId())) {
            showError("Your cart has items from another restaurant. Remove them before switching restaurants.");
            return;
        }
        if (cartRestaurantId == null) cartRestaurantId = restaurant.getRestaurantId();
        int count = (Integer) quantity.getValue();
        for (int index = 0; index < cartModel.size(); index++) {
            CartEntry existing = cartModel.get(index);
            if (existing.item().getItemId().equals(item.getItemId())) {
                cartModel.set(index, new CartEntry(item, existing.quantity() + count));
                updateCartHeading();
                showAddedMessage(item);
                return;
            }
        }
        cartModel.addElement(new CartEntry(item, count));
        updateCartHeading();
        showAddedMessage(item);
    }

    private void updateCartHeading() {
        int itemCount = 0;
        for (int index = 0; index < cartModel.size(); index++) {
            itemCount += cartModel.get(index).quantity();
        }
        cartHeading.setText("Your cart (" + itemCount + (itemCount == 1 ? " item)" : " items)"));
    }

    private void showAddedMessage(MenuItem item) {
        int itemCount = 0;
        for (int index = 0; index < cartModel.size(); index++) {
            itemCount += cartModel.get(index).quantity();
        }
        cartFeedback.setText("تمت إضافة «" + item.getName() + "» إلى السلة — فيها " + itemCount + " عنصر");
        cartFeedbackTimer.restart();
    }

    private void placeOrder() {
        if (!(user instanceof Customer customer)) {
            showError("Sign in with a customer account to place an order.");
            return;
        }
        Restaurant restaurant = app.restaurants().stream()
                .filter(value -> value.getRestaurantId().equals(cartRestaurantId)).findFirst().orElse(null);
        if (restaurant == null || cartModel.isEmpty()) {
            showError("Choose a restaurant and add at least one item.");
            return;
        }
        List<OrderItem> items = new ArrayList<>();
        for (int index = 0; index < cartModel.size(); index++) {
            items.add(cartModel.get(index).toOrderItem());
        }
        double foodSubtotal = items.stream().mapToDouble(item -> item.getMenuItem().getPrice() * item.getQuantity()).sum();
        double estimatedTotal = app.pricingService().calculateFinalTotal(
                foodSubtotal, customer.getDistanceToRestaurantKm(), new NormalPricingStrategy());
        StringBuilder summary = new StringBuilder("Restaurant: ").append(restaurant.getName()).append("\n");
        for (int index = 0; index < cartModel.size(); index++) {
            CartEntry entry = cartModel.get(index);
            summary.append("• ").append(entry.item().getName()).append(" x ").append(entry.quantity())
                    .append(" — ").append(String.format("%.2f", entry.total())).append("\n");
        }
        summary.append("\nDelivery address: ").append(customer.getDeliveryAddress())
                .append("\nFood subtotal: ").append(String.format("%.2f", foodSubtotal))
                .append("\nTotal including delivery: ").append(String.format("%.2f", estimatedTotal))
                .append("\nPayment: cash on delivery\n\nConfirm this order?");
        if (!UiDialogs.confirm(this, summary.toString(), "Review your order")) return;

        String orderId = "ORD-" + UUID.randomUUID().toString().substring(0, 8);
        Order order = new StandardOrder(orderId, customer, restaurant, items);
        try {
            app.orderService().placeOrder(order);
            double finalTotal = app.pricingService().calculateFinalTotal(
                    order.getTotalAmount(), customer.getDistanceToRestaurantKm(), new NormalPricingStrategy());
            app.orders().add(order);
            app.finalTotals().put(order, finalTotal);
            boolean emailSent = false;
            try {
                app.notificationService().notifyOrderPlaced(new integration.OrderAdapter(order));
                emailSent = app.notificationService().isUsingSmtp();
            } catch (RuntimeException emailFailure) {
                // The order is already accepted; report email failure without undoing it.
            }
            cartModel.clear();
            cartRestaurantId = null;
            updateCartHeading();
            refresh();
            onChange.run();
            UiDialogs.show(this,
                    "Order " + orderId + " placed. Total including delivery: " + String.format("%.2f", finalTotal)
                            + (emailSent ? "\nAn order confirmation email was sent to " + customer.getEmail() + "."
                            : "\nEmail was not sent. Configure SMTP in IntelliJ to receive notifications."),
                    "Order placed", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException | IllegalStateException exception) {
            showError(exception.getMessage());
        }
    }

    private void advanceStatus() {
        Order order = selectedOrder();
        if (order == null) return;
        OrderStatus next = switch (order.getStatus()) {
            case PENDING -> OrderStatus.CONFIRMED;
            case CONFIRMED -> OrderStatus.PREPARING;
            case PREPARING -> OrderStatus.READY;
            case READY -> OrderStatus.OUT_FOR_DELIVERY;
            case OUT_FOR_DELIVERY -> OrderStatus.DELIVERED;
            case DELIVERED, CANCELLED -> null;
        };
        if (next == null) {
            showError("This order is already finished.");
            return;
        }
        try {
            app.orderService().updateOrderStatus(order, next);
            refresh();
            onChange.run();
        } catch (IllegalArgumentException | IllegalStateException exception) {
            showError(exception.getMessage());
        }
    }

    private void cancelOrder() {
        Order order = selectedOrder();
        if (order == null) return;
        try {
            app.orderService().cancelOrder(order);
            refresh();
            onChange.run();
        } catch (IllegalArgumentException | IllegalStateException exception) {
            showError(exception.getMessage());
        }
    }

    private void assignDriver() {
        Order order = selectedOrder();
        if (order == null) return;
        if (order.getStatus() == OrderStatus.DELIVERED || order.getStatus() == OrderStatus.CANCELLED) {
            showError("A driver cannot be assigned to a finished order.");
            return;
        }
        if (app.assignedDrivers().containsKey(order)) {
            showError("A driver is already assigned to this order.");
            return;
        }
        Driver driver = app.driverService().assignDriver(new integration.OrderAdapter(order),
                new FastestDriverStrategy());
        if (driver == null) {
            showError("No available driver can deliver this order.");
            return;
        }
        app.assignedDrivers().put(order, driver);
        refresh();
        onChange.run();
    }

    private void payCash() {
        Order order = selectedOrder();
        if (order == null) return;
        if (order.getStatus() != OrderStatus.DELIVERED) {
            showError("Cash on delivery can be recorded after the order is delivered.");
            return;
        }
        boolean alreadyPaid = app.paymentService().getPayments().stream()
                .anyMatch(payment -> payment.getOrderId().equals(order.getOrderId()));
        if (alreadyPaid) {
            showError("A cash payment is already recorded for this order.");
            return;
        }
        Payment payment = app.paymentService().processCashPayment(
                order.getOrderId(), app.finalTotals().getOrDefault(order, order.getTotalAmount()), true);
        refresh();
        onChange.run();
        UiDialogs.show(this, "Cash payment recorded: " + String.format("%.2f", payment.getAmount()),
                "Payment", JOptionPane.INFORMATION_MESSAGE);
    }

    private Order selectedOrder() {
        int row = orderTable.getSelectedRow();
        if (row < 0) {
            showError("Select an order first.");
            return null;
        }
        String id = (String) orderModel.getValueAt(orderTable.convertRowIndexToModel(row), 0);
        return app.orders().stream().filter(order -> order.getOrderId().equals(id)
                && belongsToUser(order)).findFirst().orElse(null);
    }

    private boolean belongsToUser(Order order) {
        return user instanceof Customer customer
                && order.getCustomer().getUserId().equals(customer.getUserId());
    }

    void refresh() {
        orderModel.setRowCount(0);
        for (Order order : app.orders()) {
            if (!belongsToUser(order)) continue;
            Driver driver = app.assignedDrivers().get(order);
            orderModel.addRow(new Object[]{order.getOrderId(), order.getRestaurant().getName(),
                    String.format("%.2f", order.getTotalAmount()),
                    String.format("%.2f", app.finalTotals().getOrDefault(order, order.getTotalAmount())),
                    order.getStatus(), driver == null ? "Unassigned" : driver.getName()});
        }
    }

    private void showError(String message) {
        UiDialogs.show(this, message, "Cannot complete action", JOptionPane.ERROR_MESSAGE);
    }

    private record CartEntry(MenuItem item, int quantity) {
        private double total() { return item.getPrice() * quantity; }
        private OrderItem toOrderItem() { return new OrderItem(item, quantity); }
    }
}
