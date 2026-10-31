# Module B — Smart Food Delivery Management System

This is a standalone Maven module for the driver, pricing, payment and notification responsibilities. It intentionally does not include the team's `Main` class or duplicate the teammate's `Order` class.

## Packages

- `domain.driver`: driver base class, four vehicle types and driver status.
- `domain.payment`: payment record, method and status.
- `strategy.driver`: nearest and fastest eligible-driver strategies.
- `strategy.pricing`: normal, peak-hour, express and promotional pricing strategies.
- `service`: driver assignment, pricing, payment and notification orchestration.
- `notification`: notification model, sender interface, console sender and SMTP sender.
- `integration`: `OrderDeliveryView`, a small boundary contract used until the team integrates Module B with the existing `domain.Order`.
- `src/test/java`: JUnit 5 and Mockito tests.

## Build and tests

Install JDK 17+ and Maven, then run:

```bash
mvn clean verify
```

JaCoCo creates `target/site/jacoco/index.html`. The build is configured to fail if line coverage is below 75%; raise this threshold after expanding tests and confirming the actual report. No coverage percentage is claimed before the build is run.

## Real email setup

`SmtpEmailSender` uses SMTP with STARTTLS. Set these environment variables in your local IDE/run configuration:

- `SMTP_HOST` (Gmail: `smtp.gmail.com`)
- `SMTP_PORT` (Gmail: `587`)
- `SMTP_USERNAME` (your full sender email)
- `SMTP_PASSWORD` (a provider app password, not your normal account password)
- `SMTP_FROM` (the sender email address)

Then create the sender with `SmtpEmailSender.fromEnvironment()` and pass it to `NotificationService`. Do not put real credentials in source code or commit them to GitHub. For tests, mock `NotificationSender`; tests should not send real email.

## Integration note

The existing team `domain.Order` does not currently expose a driver assignment or delivery distance directly. This module therefore depends on `integration.OrderDeliveryView`. During merge, implement an adapter that reads the team's `Order`, `Customer`, and `Restaurant` values and supplies this interface. Agree on distance units and item-count definition with the teammate before merging. The `DriverService.assignDriver` method returns the chosen driver; the integration layer should record it on the order once the team adds or agrees on the corresponding API.

## Assumptions

Vehicle limits, delivery fee rates, peak multiplier and promotional discount are configurable constructor values because the assignment examples do not prescribe numeric thresholds. The values used in tests are examples, not instructor-defined rules.
