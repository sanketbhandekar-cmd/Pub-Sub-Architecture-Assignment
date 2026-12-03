# Pub-Sub Architecture Assignment

This is a small Spring Boot app for the Pub-Sub User Registration assignment. It demonstrates the fan-out pattern using an in-memory broker (Option B) built with Java's `PropertyChangeSupport` and an `ExecutorService`.

## How it works

1. A user submits their name and email from the web form (or via `POST /api/register`).
2. `UserController` hands the request to `UserRegistrationService`, which creates a `user.registered` event and publishes it to `InMemoryEventBroker`.
3. The API returns `202 Accepted` right away without waiting for downstream work.
4. `InMemoryEventBroker` dispatches the event on background threads to all subscribers listening on `user.registered`:
   - `EmailService` prints a simulated welcome email message.
   - `AuditService` logs the registration timestamp.

Neither subscriber is called directly by `UserRegistrationService`.

## Project layout

- `src/main/java/com/example/user_registration/event/UserRegisteredEvent.java` - event payload (`eventId`, `eventType`, `timestamp`, `name`, `email`)
- `src/main/java/com/example/user_registration/broker/InMemoryEventBroker.java` - in-memory pub/sub broker using `PropertyChangeSupport` and a thread pool
- `src/main/java/com/example/user_registration/publisher/` - `UserController`, `UserRegistrationService` and `RegistrationRequest`
- `src/main/java/com/example/user_registration/subscriber/` - `EmailService` and `AuditService`
- `src/main/resources/static/index.html` - simple registration form

## Running the app

Requires Java 21. If `java` isn't already on your `PATH` on macOS, export `JAVA_HOME` first:

```bash
export JAVA_HOME=/Library/Java/JavaVirtualMachines/openjdk-21.jdk/Contents/Home
export PATH="$JAVA_HOME/bin:$PATH"
```

Start the server with the Maven wrapper:

```bash
./mvnw spring-boot:run
```

The app runs on `http://localhost:8080`.

## Testing it

### Using the UI

Open `http://localhost:8080`, fill in a name and email, then click **Register**.

### Using curl

```bash
curl -X POST http://localhost:8080/api/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Sanket Bhandekar","email":"sanket123@gmail.com"}'
```

Response:

```json
{
  "message": "User registered successfully! Welcome email and audit logging are processing asynchronously.",
  "eventId": "5837a807-72d2-42d9-8d47-49c19ea5a117",
  "eventType": "user.registered",
  "timestamp": "2026-12-03T09:38:41.036665Z"
}
```

Console logs will show the publisher returning on the HTTP thread and both subscribers running on separate worker threads:

```text
[Publisher - UserService] Publishing event user.registered (5837a807-72d2-42d9-8d47-49c19ea5a117) on thread [http-nio-8080-exec-3]
[Subscriber 2 - AuditService | pool-2-thread-1] Logging: New user signed up at 2026-12-03T09:38:41.036665Z
[Subscriber 1 - EmailService | pool-2-thread-2] Sending Welcome Email to sanket bhandekar (sanket123@gmail.com)
```
