package service;
import domain.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AuthServiceTest {
	
	private AuthService authService;

    @BeforeEach
    public void setUp() {
        authService = new AuthService();
        Customer customer = new Customer("Bisan", "bisan@test.com", "123456");
        authService.register(customer);
    }

    @Test
    public void testLoginSuccess() {
        boolean result = authService.login("bisan@test.com", "123456");
        assertTrue(result, "Login should succeed with correct credentials");
    }

    @Test
    public void testLoginWrongPassword() {
        boolean result = authService.login("bisan@test.com", "wrongpassword");
        assertFalse(result, "Login should fail with incorrect password");
    }

    @Test
    public void testLoginEmailNotFound() {
        boolean result = authService.login("notfound@test.com", "123456");
        assertFalse(result, "Login should fail if email does not exist");
    }
}
