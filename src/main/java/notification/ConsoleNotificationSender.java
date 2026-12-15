package notification;
/** Local development sender. It logs notifications but does not send real email. */
public class ConsoleNotificationSender implements NotificationSender {
    @Override public void send(String recipient, String subject, String message) {
        System.out.printf("NOTIFICATION to=%s subject=%s message=%s%n", recipient, subject, message);
    }
}
