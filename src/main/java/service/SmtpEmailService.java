package service;

import java.util.Objects;
import java.util.function.Supplier;

import notification.NotificationSender;
import notification.SmtpEmailSender;

/** Sends email through the SMTP settings supplied in the environment. */
public final class SmtpEmailService implements EmailService {
    private final Supplier<NotificationSender> senderFactory;

    public SmtpEmailService() {
        this(SmtpEmailSender::fromEnvironment);
    }

    SmtpEmailService(Supplier<NotificationSender> senderFactory) {
        this.senderFactory = Objects.requireNonNull(senderFactory, "senderFactory is required");
    }

    @Override
    public boolean sendEmail(String recipient, String subject, String body) {
        try {
            senderFactory.get().send(recipient, subject, body);
            return true;
        } catch (IllegalArgumentException | IllegalStateException exception) {
            return false;
        }
    }
}
