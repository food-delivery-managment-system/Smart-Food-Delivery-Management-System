package service;

import domain.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;

@ExtendWith(MockitoExtension.class)
public class AuthServiceMockTest {

    @Mock
    private EmailService emailServiceMock;

    private AuthService authService;

    @TempDir
    private Path tempDir;

    private Customer testCustomer;

    @BeforeEach
    public void setUp() {
        authService = new AuthService(emailServiceMock, tempDir.resolve("users.txt"));
        testCustomer = new Customer("C100", "Bailasan", "Pass123!", "bailasan@example.com", "0590000000",3.5);
    }

    @Test
    @DisplayName("Should send confirmation email when user registers successfully (Mocked Email)")
    public void testRegisterTriggersEmailSending() {
        // Arrange
        when(emailServiceMock.sendEmail(anyString(), anyString(), anyString())).thenReturn(true);

        // Act
        boolean result = authService.register(testCustomer);

        // Assert
        assertTrue(result, "Registration should succeed");

        // Verify that EmailService.sendEmail was called exactly once with expected parameters
        verify(emailServiceMock, times(1)).sendEmail(
                eq("bailasan@example.com"),
                eq("Welcome to Smart Food Delivery!"),
                contains("Bailasan")
        );
    }

    @Test
    @DisplayName("Should NOT send confirmation email when registration fails due to duplicate email")
    public void testDuplicateRegisterDoesNotSendEmail() {
        // Arrange
        when(emailServiceMock.sendEmail(anyString(), anyString(), anyString())).thenReturn(true);
        authService.register(testCustomer); // First registration

        // Act
        Customer duplicateCustomer = new Customer("C101", "Other", "Pass123!", "bailasan@example.com", "0591111111",2.0);
        boolean result = authService.register(duplicateCustomer); // Second attempt

        // Assert
        assertFalse(result, "Registration should fail for duplicate email");

        // Verify that sendEmail was only called ONCE total (from the first successful register)
        verify(emailServiceMock, times(1)).sendEmail(anyString(), anyString(), anyString());
    }
}
