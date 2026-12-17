# Smart Food Delivery Management System

This is one Java 17 Maven project combining both supplied codebases. The core order, user, restaurant, and menu features are combined with driver assignment, delivery pricing, payments, and notifications. Existing classes are kept once; the integration package connects the current order model to the delivery module.

## Open and build

- In Eclipse: **File → Import → Existing Maven Projects**, then select this project folder.
- In IntelliJ IDEA: open the `pom.xml` as a project.
- Requirements: JDK 17+ and Maven.
- Build from this folder with `mvn clean package`.
- In IntelliJ IDEA, run `foodDelivery.Main` to open the desktop application.
- From PowerShell with Maven installed, run `mvn org.codehaus.mojo:exec-maven-plugin:3.5.0:java '-Dexec.mainClass=foodDelivery.Main'`.

## Desktop application

The first screen after sign-in is the restaurant menu. It shows meal cards with food photos, names, prices, quantity selection, and Add to cart buttons with an on-screen confirmation. The cart can be edited and reviewed before checkout, including the delivery address and total. The interface also supports order status changes, fastest-driver assignment, cash-payment recording, and notification/payment history. The demo restaurant, menu, driver, order, payment, and notification data live in memory and are reset when the application closes. Registered users are stored in the local `users.txt` file. Order confirmation and delivery status notifications use SMTP when configured; otherwise they are printed to the console.

The catalog is read-only because the current backend does not provide restaurant or menu editing operations. The interface does not claim to manage those records.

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

For real SMTP email, configure `SMTP_HOST`, `SMTP_PORT`, `SMTP_USERNAME`, `SMTP_PASSWORD`, and `SMTP_FROM` in IntelliJ's **Run → Edit Configurations → Environment variables** for the `foodDelivery.Main` run configuration. Use a provider app password and keep credentials out of source files. Notifications go to the email address on the signed-in customer's account; order confirmation is sent after checkout, while out-for-delivery and delivered emails follow the order status updates. Real delivery has not been verified until valid SMTP credentials and network access are configured.

## GitHub Actions and SonarCloud

The `Maven quality and SonarCloud` workflow runs `clean verify`, enforces the JaCoCo line-coverage threshold, and submits the Maven analysis to SonarCloud on pushes to `master` or `bailasan-work` and on pull requests targeting `master`.

The SonarCloud organization, project key, and host URL are configured in `pom.xml`. Before the first workflow run, add the Actions secret `SONAR_TOKEN` in the GitHub repository settings. Do not commit the token to this repository.
