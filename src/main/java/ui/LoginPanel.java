package ui;

import domain.Customer;
import domain.User;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.util.UUID;
import java.util.function.Consumer;

/** Testable login and customer-registration screen backed by AuthService. */
final class LoginPanel extends JPanel {
    private final AppContext app;
    private final Consumer<User> onAuthenticated;
    private final JTextField emailField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();

    LoginPanel(AppContext app, Consumer<User> onAuthenticated) {
        this.app = app;
        this.onAuthenticated = onAuthenticated;
        setLayout(new BorderLayout(0, 22));
        setBackground(UiStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(42, 52, 36, 52));

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        JLabel brand = new JLabel("SMART FOOD DELIVERY");
        brand.setForeground(UiStyle.ORANGE);
        brand.setFont(brand.getFont().deriveFont(Font.BOLD, 13f));
        JLabel title = new JLabel("Good food, on its way.");
        title.setForeground(UiStyle.DARK);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 27f));
        JLabel subtitle = new JLabel("Sign in to browse restaurants and manage your orders.");
        subtitle.setForeground(UiStyle.MUTED);
        heading.add(brand);
        heading.add(Box.createVerticalStrut(12));
        heading.add(title);
        heading.add(Box.createVerticalStrut(8));
        heading.add(subtitle);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        addField(form, "Email", emailField);
        addField(form, "Password", passwordField);
        JButton login = UiStyle.primaryButton("Sign in");
        login.setAlignmentX(LEFT_ALIGNMENT);
        login.addActionListener(event -> signIn());
        JButton register = UiStyle.secondaryButton("Create a customer account");
        register.setAlignmentX(LEFT_ALIGNMENT);
        register.addActionListener(event -> registerCustomer());
        form.add(Box.createVerticalStrut(12));
        form.add(login);
        form.add(Box.createVerticalStrut(10));
        form.add(register);

        JLabel note = new JLabel("Restaurant and menu data in this demo are kept in memory.");
        note.setForeground(UiStyle.MUTED);
        note.setFont(note.getFont().deriveFont(11f));
        add(heading, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        add(note, BorderLayout.SOUTH);
    }

    private void addField(JPanel parent, String label, java.awt.Component field) {
        JLabel text = new JLabel(label);
        text.setForeground(UiStyle.DARK);
        text.setAlignmentX(LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        field.setPreferredSize(new Dimension(340, 38));
        parent.add(text);
        parent.add(Box.createVerticalStrut(6));
        parent.add(field);
        parent.add(Box.createVerticalStrut(16));
    }

    private void signIn() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (!app.authService().login(email, password)) {
            UiDialogs.show(this, "Email or password is incorrect.", "Sign in failed", JOptionPane.ERROR_MESSAGE);
            return;
        }
        onAuthenticated.accept(app.authService().getLoggedInUser());
    }

    private void registerCustomer() {
        JTextField name = new JTextField();
        JTextField email = new JTextField();
        JPasswordField password = new JPasswordField();
        JTextField address = new JTextField();
        JTextField distance = new JTextField("3");
        JPanel form = new JPanel(new java.awt.GridLayout(0, 1, 4, 4));
        form.add(new JLabel("Name")); form.add(name);
        form.add(new JLabel("Email")); form.add(email);
        form.add(new JLabel("Password")); form.add(password);
        form.add(new JLabel("Delivery address")); form.add(address);
        form.add(new JLabel("Distance from restaurant (km)")); form.add(distance);

        int answer = JOptionPane.showConfirmDialog(this, form, "Create customer account",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) return;

        try {
            String customerName = name.getText().trim();
            String customerEmail = email.getText().trim();
            String customerPassword = new String(password.getPassword());
            String customerAddress = address.getText().trim();
            double distanceKm = Double.parseDouble(distance.getText().trim());
            if (customerName.isBlank() || !customerEmail.contains("@")
                    || customerPassword.isBlank() || customerAddress.isBlank()
                    || !Double.isFinite(distanceKm) || distanceKm < 0) {
                throw new IllegalArgumentException("Complete all fields with valid values.");
            }

            String id = "C-" + UUID.randomUUID().toString().substring(0, 8);
            Customer customer = new Customer(id, customerName, customerPassword,
                    customerEmail, customerAddress, distanceKm);
            if (!app.authService().register(customer)) {
                throw new IllegalArgumentException("An account with this email or ID already exists.");
            }
            app.authService().login(customerEmail, customerPassword);
            onAuthenticated.accept(customer);
        } catch (NumberFormatException exception) {
            UiDialogs.show(this, "Distance must be a number.", "Invalid account details", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException exception) {
            UiDialogs.show(this, exception.getMessage(), "Invalid account details", JOptionPane.ERROR_MESSAGE);
        }
    }
}
