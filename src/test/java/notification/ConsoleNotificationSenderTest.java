
package notification;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConsoleNotificationSenderTest {

    @Test
    void testSendNotification() {

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;

        try {
            System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));

            NotificationSender sender = new ConsoleNotificationSender();

            sender.send(
                "customer@gmail.com",
                "Order Update",
                "Your order is ready"
            );

            String result = output.toString(StandardCharsets.UTF_8);

            assertEquals(
                "NOTIFICATION to=customer@gmail.com subject=Order Update message=Your order is ready"
                    + System.lineSeparator(),
                result
            );

        } finally {
            System.setOut(originalOut);
        }
    }
}
