
package notification;

import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.InternetAddress;

import org.junit.jupiter.api.Test;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class SmtpEmailSenderTest {

    @Test
    void testConstructorWithValidConfiguration() {
        assertDoesNotThrow(() -> new SmtpEmailSender(
            "smtp.gmail.com", 587, "test@gmail.com",
            "password", "test@gmail.com"
        ));
    }

    @Test
    void testConstructorWithInvalidConfiguration() {
        assertThrows(IllegalArgumentException.class, () ->
            new SmtpEmailSender(
                "", 587, "test@gmail.com",
                "password", "test@gmail.com"
            )
        );
    }

    @Test
    void testConstructorWithInvalidPort() {
        assertThrows(IllegalArgumentException.class, () ->
            new SmtpEmailSender(
                "smtp.gmail.com", 70000, "test@gmail.com",
                "password", "test@gmail.com"
            )
        );
    }

    @Test
    void testConstructorWithNullTransport() {
        assertThrows(IllegalArgumentException.class, () ->
            new SmtpEmailSender(
                "smtp.gmail.com", 587, "test@gmail.com",
                "password", "test@gmail.com", null
            )
        );
    }

    @Test
    void testSendWithInvalidRecipient() {
        SmtpEmailSender sender = new SmtpEmailSender(
            "smtp.gmail.com", 587, "test@gmail.com",
            "password", "test@gmail.com"
        );

        assertThrows(IllegalArgumentException.class, () ->
            sender.send("", "Subject", "Message")
        );
    }

    @Test
    void testSendSuccessfully() {
        boolean[] sent = {false};

        SmtpEmailSender.MailTransport fakeTransport =
            (mail, username, password) -> {
                sent[0] = true;

                assertEquals("test@gmail.com", username);
                assertEquals("password", password);

                assertEquals("sender@gmail.com",
                    ((InternetAddress) mail.getFrom()[0]).getAddress());

                assertEquals("recipient@gmail.com",
                    ((InternetAddress) mail.getRecipients(
                        Message.RecipientType.TO
                    )[0]).getAddress());

                assertEquals("Order Update", mail.getSubject());
            };

        SmtpEmailSender sender = new SmtpEmailSender(
            "smtp.gmail.com", 587, "test@gmail.com",
            "password", "sender@gmail.com", fakeTransport
        );

        assertDoesNotThrow(() ->
            sender.send(
                "recipient@gmail.com",
                "Order Update",
                "Your order is ready"
            )
        );

        assertTrue(sent[0]);
    }

    @Test
    void testSendWithNullSubjectAndMessage() {
        SmtpEmailSender.MailTransport fakeTransport =
            (mail, username, password) -> {
                assertEquals("", mail.getSubject());
                assertNotNull(mail);
            };

        SmtpEmailSender sender = new SmtpEmailSender(
            "smtp.gmail.com", 587, "test@gmail.com",
            "password", "sender@gmail.com", fakeTransport
        );

        assertDoesNotThrow(() ->
            sender.send("recipient@gmail.com", null, null)
        );
    }

    @Test
    void testSendWhenTransportFails() {
        SmtpEmailSender.MailTransport failingTransport =
            (mail, username, password) -> {
                throw new MessagingException("SMTP connection failed");
            };

        SmtpEmailSender sender = new SmtpEmailSender(
            "smtp.gmail.com", 587, "test@gmail.com",
            "password", "sender@gmail.com", failingTransport
        );

        assertThrows(IllegalStateException.class, () ->
            sender.send(
                "recipient@gmail.com",
                "Subject",
                "Message"
            )
        );
    }

    @Test
    void testConstructorWithNullHost() {
        assertThrows(IllegalArgumentException.class, () ->
            new SmtpEmailSender(
                null, 587, "test@gmail.com",
                "password", "test@gmail.com"
            )
        );
    }

    @Test
    void testConstructorWithNullUsername() {
        assertThrows(IllegalArgumentException.class, () ->
            new SmtpEmailSender(
                "smtp.gmail.com", 587, null,
                "password", "test@gmail.com"
            )
        );
    }

    @Test
    void testConstructorWithNullPassword() {
        assertThrows(IllegalArgumentException.class, () ->
            new SmtpEmailSender(
                "smtp.gmail.com", 587, "test@gmail.com",
                null, "test@gmail.com"
            )
        );
    }

    @Test
    void testConstructorWithNullFromAddress() {
        assertThrows(IllegalArgumentException.class, () ->
            new SmtpEmailSender(
                "smtp.gmail.com", 587, "test@gmail.com",
                "password", null
            )
        );
    }

    @Test
    void testConstructorWithPortZero() {
        assertThrows(IllegalArgumentException.class, () ->
            new SmtpEmailSender(
                "smtp.gmail.com", 0, "test@gmail.com",
                "password", "test@gmail.com"
            )
        );
    }

    @Test
    void testSendWithRecipientWithoutAt() {
        SmtpEmailSender sender = new SmtpEmailSender(
            "smtp.gmail.com", 587, "test@gmail.com",
            "password", "sender@gmail.com"
        );

        assertThrows(IllegalArgumentException.class, () ->
            sender.send("invalid-email", "Subject", "Message")
        );
    }
    @Test
    void testFromEnvironmentWithValidConfiguration() {
        Map<String, String> environment = Map.of(
            "SMTP_HOST", "smtp.gmail.com",
            "SMTP_PORT", "587",
            "SMTP_USERNAME", "test@gmail.com",
            "SMTP_PASSWORD", "password",
            "SMTP_FROM", "test@gmail.com"
        );

        assertDoesNotThrow(() ->
            SmtpEmailSender.fromEnvironment(environment)
        );
    }

    @Test
    void testFromEnvironmentWithMissingHost() {
        Map<String, String> environment = Map.of(
            "SMTP_PORT", "587",
            "SMTP_USERNAME", "test@gmail.com",
            "SMTP_PASSWORD", "password",
            "SMTP_FROM", "test@gmail.com"
        );

        assertThrows(IllegalStateException.class, () ->
            SmtpEmailSender.fromEnvironment(environment)
        );
    }

    @Test
    void testFromEnvironmentWithBlankHost() {
        Map<String, String> environment = Map.of(
            "SMTP_HOST", "",
            "SMTP_PORT", "587",
            "SMTP_USERNAME", "test@gmail.com",
            "SMTP_PASSWORD", "password",
            "SMTP_FROM", "test@gmail.com"
        );

        assertThrows(IllegalStateException.class, () ->
            SmtpEmailSender.fromEnvironment(environment)
        );
    }

    @Test
    void testFromEnvironmentWithInvalidPort() {
        Map<String, String> environment = Map.of(
            "SMTP_HOST", "smtp.gmail.com",
            "SMTP_PORT", "abc",
            "SMTP_USERNAME", "test@gmail.com",
            "SMTP_PASSWORD", "password",
            "SMTP_FROM", "test@gmail.com"
        );

        assertThrows(NumberFormatException.class, () ->
            SmtpEmailSender.fromEnvironment(environment)
        );
    }
}
