package notification;
import java.time.LocalDateTime;
public record Notification(String recipient, String subject, String message, LocalDateTime createdAt) { }
