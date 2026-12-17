package service;

import domain.User;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class AuthService {
    private final Map<String, User> users = new HashMap<>();
    private User loggedInUser = null;
    private final EmailService emailService;
    private final UserRepository userRepository;
    private static final Path DEFAULT_USERS_FILE = Path.of("users.txt");

    // Constructor with Dependency Injection for EmailService
    public AuthService(EmailService emailService) {
        this(emailService, DEFAULT_USERS_FILE);
    }

    public AuthService(EmailService emailService, Path usersFile) {
        this.emailService = emailService;
        this.userRepository = new UserRepository(Objects.requireNonNull(usersFile,
                "Users file path is required"));
        users.putAll(userRepository.loadAll());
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

        // Persist the newly registered user.
        userRepository.saveAll(users);

        // Send a welcome email after successful registration.
        if (emailService != null) {
            emailService.sendEmail(
                user.getEmail(),
                "Welcome to Smart Food Delivery!",
                "Hello " + user.getUsername() + ",\nYour account has been successfully created."
            );
        }
        return true;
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
