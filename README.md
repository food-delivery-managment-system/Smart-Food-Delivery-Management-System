# Smart Food Delivery Management System

This is one Java 17 Maven project combining both supplied codebases. The core order, user, restaurant, and menu features are combined with driver assignment, delivery pricing, payments, and notifications. Existing classes are kept once; the integration package connects the current order model to the delivery module.

## Open and build

- In Eclipse: **File → Import → Existing Maven Projects**, then select this project folder.
- In IntelliJ IDEA: open the `pom.xml` as a project.
- Requirements: JDK 17+ and Maven.
- Build from this folder with `mvn clean package`.

## Source layout

- `domain`: users, customers, restaurants, menus, and orders.
- `domain.driver` and `domain.payment`: driver and payment models.
- `service`: authentication, orders, restaurants, pricing, drivers, payments, and notifications.
- `strategy`: driver selection and pricing strategies.
- `notification`: console and SMTP notification senders.
- `integration.OrderAdapter`: adapts `domain.Order` to `OrderDeliveryView` for driver and delivery services.
- `src/test/java`: tests combined from both projects.

`OrderAdapter` reads the delivery distance from `Customer.distanceToRestaurantKm`, uses the sum of item quantities as item count, and uses `Order.totalAmount` as the food subtotal.

## Email configuration

The default `AuthService` uses `SmtpEmailService` to send the registration welcome email. Delivery updates use `NotificationService`; pass it `SmtpEmailSender.fromEnvironment()` when creating it to send through the same SMTP account. Unit tests inject Mockito mocks, so they do not send real messages.

For real SMTP email, configure `SMTP_HOST`, `SMTP_PORT`, `SMTP_USERNAME`, `SMTP_PASSWORD`, and `SMTP_FROM` in your local run configuration. Use a provider app password and keep credentials out of source files.

## GitHub Actions and SonarCloud

The `Maven quality and SonarCloud` workflow runs `clean verify`, enforces the JaCoCo line-coverage threshold, and submits the Maven analysis to SonarCloud on pushes to `master` or `bailasan-work` and on pull requests targeting `master`.

The SonarCloud organization, project key, and host URL are configured in `pom.xml`. Before the first workflow run, add the Actions secret `SONAR_TOKEN` in the GitHub repository settings. Do not commit the token to this repository.
