package service;

import domain.User;
import java.util.HashMap;
import java.util.Map;

public class AuthService {
    private Map<String, User> userDatabase = new HashMap<>();

    public void register(User user) {
        if (user == null || user.getEmail() == null) {
            throw new IllegalArgumentException("Invalid user data");
        }
        userDatabase.put(user.getEmail(), user);
    }

    public boolean login(String email, String password) {
        if (email == null || password == null) {
            return false;
        }
        User user = userDatabase.get(email);
        if (user != null && user.getPassword().equals(password)) {
            return true;
        }
        return false;
    }
}