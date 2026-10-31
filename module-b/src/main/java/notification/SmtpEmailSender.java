
package notification;

import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.util.Properties;
import java.util.Map;

/** Sends real email using SMTP credentials supplied through environment variables. */
public class SmtpEmailSender implements NotificationSender {

    @FunctionalInterface
    interface MailTransport {
        void send(Message mail, String username, String password)
                throws MessagingException;
    }

    private final String host;
    private final int port;
    private final String username;
    private final String password;
    private final String from;
    private final MailTransport transport;

    public SmtpEmailSender(String host, int port, String username,
                           String password, String from) {
        this(host, port, username, password, from,
                (mail, user, pass) -> Transport.send(mail, user, pass));
    }

    SmtpEmailSender(String host, int port, String username,
                    String password, String from, MailTransport transport) {

        if (host == null || host.isBlank() || port < 1 || port > 65535 ||
            username == null || username.isBlank() ||
            password == null || password.isBlank() ||
            from == null || from.isBlank() || transport == null) {

            throw new IllegalArgumentException(
                "SMTP configuration is incomplete"
            );
        }

        this.host = host;
        this.port = port;
        this.username = username;
        this.password = password;
        this.from = from;
        this.transport = transport;
    }

    public static SmtpEmailSender fromEnvironment() {
        return fromEnvironment(System.getenv());
    }

    static SmtpEmailSender fromEnvironment(Map<String, String> environment) {
        return new SmtpEmailSender(
            required("SMTP_HOST", environment),
            Integer.parseInt(required("SMTP_PORT", environment)),
            required("SMTP_USERNAME", environment),
            required("SMTP_PASSWORD", environment),
            required("SMTP_FROM", environment)
        );
    }

    private static String required(
            String key, Map<String, String> environment) {

        String value = environment.get(key);

        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                "Missing environment variable: " + key
            );
        }

        return value;
    }

    @Override
    public void send(String recipient, String subject, String message) {

        if (recipient == null || recipient.isBlank()
                || !recipient.contains("@")) {

            throw new IllegalArgumentException(
                "Valid recipient email is required"
            );
        }

        Properties props = new Properties();

        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.port", String.valueOf(port));
        props.put("mail.smtp.connectiontimeout", "10000");
        props.put("mail.smtp.timeout", "10000");

        Session session = Session.getInstance(props);

        try {
            Message mail = new MimeMessage(session);

            mail.setFrom(new InternetAddress(from));

            mail.setRecipients(
                Message.RecipientType.TO,
                InternetAddress.parse(recipient, false)
            );

            mail.setSubject(subject == null ? "" : subject);
            mail.setText(message == null ? "" : message);

            mail.setHeader(
                "Content-Type",
                "text/plain; charset=UTF-8"
            );

            transport.send(mail, username, password);

        } catch (MessagingException ex) {
            throw new IllegalStateException(
                "Email could not be sent; check SMTP settings and network access",
                ex
            );
        }
    }
}
