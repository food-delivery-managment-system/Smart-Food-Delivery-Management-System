package service;

import notification.NotificationSender;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class EmailServiceTest {

    @Mock
    private NotificationSender sender;

    @Test
    void delegatesEmailToTheConfiguredSender() {
        EmailService emailService = new SmtpEmailService(() -> sender);

        assertTrue(emailService.sendEmail(
                "customer@example.com", "Order update", "Your order is ready"));

        verify(sender).send(
                "customer@example.com", "Order update", "Your order is ready");
    }

    @Test
    void returnsFalseWhenTheSenderFails() {
        EmailService emailService = new SmtpEmailService(() -> sender);

        doThrow(new IllegalStateException("SMTP is unavailable"))
                .when(sender).send("customer@example.com", "Order update", "Your order is ready");

        assertFalse(emailService.sendEmail(
                "customer@example.com", "Order update", "Your order is ready"));
    }

    @Test
    void returnsFalseWhenSmtpConfigurationIsMissing() {
        EmailService unconfiguredService = new SmtpEmailService(() -> {
            throw new IllegalStateException("Missing SMTP configuration");
        });

        assertFalse(unconfiguredService.sendEmail(
                "customer@example.com", "Order update", "Your order is ready"));
    }
}
