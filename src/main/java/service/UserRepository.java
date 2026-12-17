package service;

import domain.Customer;
import domain.Manager;
import domain.User;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Handles loading and saving users in the application's text-file format. */
public class UserRepository {

    private final Path usersFile;

    public UserRepository(Path usersFile) {
        this.usersFile = Objects.requireNonNull(usersFile, "Users file path is required");
    }

    public Map<String, User> loadAll() {
        Map<String, User> loadedUsers = new HashMap<>();
        List<String> lines = TextFileStorage.readFromFile(usersFile.toString());

        for (String line : lines) {
            String[] parts = line.split(",");
            if (parts.length >= 7) {
                String id = parts[0];
                String name = parts[1];
                String pass = parts[2];
                String email = parts[3];
                String role = parts[4];
                String profileValue = parts[5];
                double distance = Double.parseDouble(parts[6]);

                if ("CUSTOMER".equals(role)) {
                    loadedUsers.put(id, new Customer(id, name, pass, email, profileValue, distance));
                } else if ("MANAGER".equals(role)) {
                    loadedUsers.put(id, new Manager(id, name, pass, email, profileValue));
                }
            }
        }
        return loadedUsers;
    }

    public void saveAll(Map<String, User> users) {
        List<String> lines = new ArrayList<>();
        for (User user : users.values()) {
            String serializedUser = serialize(user);
            if (serializedUser != null) {
                lines.add(serializedUser);
            }
        }
        TextFileStorage.saveToFile(usersFile.toString(), lines);
    }

    /** Converts a supported user subtype to the existing comma-separated file format. */
    public String serialize(User user) {
        String role;
        String profileValue;
        double distance = 0.0;

        if (user instanceof Customer) {
            Customer customer = (Customer) user;
            role = "CUSTOMER";
            profileValue = customer.getDeliveryAddress();
            distance = customer.getDistanceToRestaurantKm();
        } else if (user instanceof Manager) {
            Manager manager = (Manager) user;
            role = "MANAGER";
            profileValue = manager.getRestaurantId();
        } else {
            return null;
        }

        return user.getUserId() + "," + user.getUsername() + "," +
                user.getPassword() + "," + user.getEmail() + "," + role + "," +
                profileValue + "," + distance;
    }
}
