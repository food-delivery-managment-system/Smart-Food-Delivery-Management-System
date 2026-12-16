package service;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import domain.Customer;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;

class AuthServiceTest {

	private AuthService authService;
    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        authService = new AuthService((recipient, subject, body) -> true, tempDir.resolve("users.txt"));
        Customer customer = new Customer("C1", "Bailasan", "123", "bisan@test.com", "Camp", 2.0);
        authService.register(customer);
    }

    @Test
    void returnsTrueForValidCredentials() {
        // Arrange & Act
        boolean result = authService.login("bisan@test.com", "123");

        // Assert
        assertTrue(result);
    }

    @Test
    void loginReturnsFalseForWrongPassword() {
        // Arrange & Act
        boolean result = authService.login("bisan@test.com", "wrongpass");

        // Assert
        assertFalse(result);
    }

    @Test
    void registeredCustomerCanSignInAfterReloadingStoredUsers() {
        AuthService reloadedService = new AuthService(
                (recipient, subject, body) -> true, tempDir.resolve("users.txt"));

        assertTrue(reloadedService.login("bisan@test.com", "123"));
    }

}
