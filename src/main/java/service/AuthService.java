package service;

import domain.Customer;
import domain.Manager;
import domain.User;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.nio.file.Path;
import java.util.Objects;

public class AuthService {
    private Map<String, User> users = new HashMap<>();
    private User loggedInUser = null;
    private EmailService emailService;
    private final Path usersFile;
    private static final Path DEFAULT_USERS_FILE = Path.of("users.txt");

    // Constructor with Dependency Injection for EmailService
    public AuthService(EmailService emailService) {
        this(emailService, DEFAULT_USERS_FILE);
    }

    public AuthService(EmailService emailService, Path usersFile) {
        this.emailService = emailService;
        this.usersFile = Objects.requireNonNull(usersFile, "Users file path is required");
        loadUsersFromFile();
    }

    // Default Constructor
    public AuthService() {
        this(new SmtpEmailService(), DEFAULT_USERS_FILE);
    }

    public boolean register(User user) {
        if (users.containsKey(user.getUserId()) || 
            users.values().stream().anyMatch(u -> u.getEmail().equals(user.getEmail()))) {
            return false;
        }
        users.put(user.getUserId(), user);
        
        // حفظ المستخدمين تلقائياً في ملف الـ txt
        saveUsersToFile();

        // إرسال إيميل ترحيبي عند التسجيل الناجح
        if (emailService != null) {
            emailService.sendEmail(
                user.getEmail(), 
                "Welcome to Smart Food Delivery!", 
                "Hello " + user.getUsername() + ",\nYour account has been successfully created."
            );
        }
        return true;
    }

    private void saveUsersToFile() {
        List<String> lines = new java.util.ArrayList<>();
        for (User u : users.values()) {
            String role;
            String profileValue;
            double distance = 0.0;

            if (u instanceof Customer) {
                Customer customer = (Customer) u;
                role = "CUSTOMER";
                profileValue = customer.getDeliveryAddress();
                distance = customer.getDistanceToRestaurantKm();
            } else if (u instanceof Manager) {
                role = "MANAGER";
                profileValue = ((Manager) u).getRestaurantId();
            } else {
                continue;
            }

            String line = u.getUserId() + "," + u.getUsername() + "," +
                    u.getPassword() + "," + u.getEmail() + "," + role + "," +
                    profileValue + "," + distance;
            lines.add(line);
        }
        TextFileStorage.saveToFile(usersFile.toString(), lines);
    }
    
    private void loadUsersFromFile() {
        List<String> lines = TextFileStorage.readFromFile(usersFile.toString());
        for (String line : lines) {
            String[] parts = line.split(",");
            if (parts.length >= 7) {
                String id = parts[0];
                String name = parts[1];
                String pass = parts[2];
                String email = parts[3];
                String role = parts[4];
                String phone = parts[5];
                double distance = Double.parseDouble(parts[6]);

                if ("CUSTOMER".equals(role)) {
                    users.put(id, new Customer(id, name, pass, email, phone, distance));
                } else if ("MANAGER".equals(role)) {
                    users.put(id, new Manager(id, name, pass, email, phone));
                }
            }
        }
    }

    public boolean login(String email, String password) {
        for (User user : users.values()) {
            if (user.getEmail().equals(email) && user.getPassword().equals(password)) {
                loggedInUser = user;
                return true;
            }
        }
        return false;
    }

    public void logout() {
        loggedInUser = null;
    }

    public User getLoggedInUser() {
        return loggedInUser;
    }
}
