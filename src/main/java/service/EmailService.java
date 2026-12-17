package service;

/** Defines the email operation used by application services. */
public interface EmailService {
    boolean sendEmail(String recipient, String subject, String body);
}
