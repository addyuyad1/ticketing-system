# High-Concurrency Ticket Booking System

Production-grade Spring Boot backend for ticket sales under heavy contention. The system is split into focused services so inventory updates, booking orchestration, rate limiting, and notifications can scale independently.

## Modules

- `api-gateway`: Spring Cloud Gateway entrypoint with Redis-backed rate limiting for booking traffic.
- `user-service`: User registration and lookup.
- `event-service`: Event catalog and seat inventory with optimistic locking plus retry.
- `booking-service`: Booking orchestration with Redis in-flight request deduplication and Kafka booking status events.
- `queue-service`: Kafka consumer/producer layer for downstream processing and dead-letter publishing.
- `notification-service`: Internal notification dispatch through pluggable email and SMS channels.
- `common`: Shared exceptions, response envelopes, constants, and message contracts.

## Concurrency Design

- Redis request guard blocks duplicate in-flight booking attempts for the same user-event pair.
- Gateway rate limiting protects booking endpoints during spikes.
- Event inventory uses optimistic locking with retries to reduce overselling risk.
- Booking state is persisted before and after inventory calls so failures remain observable.
- Kafka decouples booking completion from notification fan-out.
- Dedicated databases per bounded context reduce coupling and support independent scaling.

## Project Structure

```text
ticketing-system/
├── api-gateway/
├── user-service/
├── event-service/
├── booking-service/
├── queue-service/
├── notification-service/
├── common/
├── docker/
├── scripts/
└── README.md
```

## Local Run

### Option 1: Dockerized full stack

```powershell
.\scripts\start-local.ps1
```

This uses multi-stage Docker builds, so the services can be built in containers even if Maven is not installed on the host.

### Option 2: Local Maven build

```powershell
.\scripts\build.ps1
```

## Ports

- Gateway: `8080`
- User Service: `8081`
- Event Service: `8082`
- Booking Service: `8083`
- Queue Service: `8084`
- Notification Service: `8085`
- Redis: `6379`
- Kafka: `9092`

## Booking Flow

1. Client calls `POST /api/v1/bookings` through the gateway.
2. `api-gateway` applies Redis-backed rate limiting.
3. `booking-service` writes a `PENDING` booking and acquires a short Redis lock.
4. `booking-service` calls the internal inventory API in `event-service`.
5. `event-service` reserves seats with optimistic locking and retry.
6. `booking-service` marks the booking `CONFIRMED` or `REJECTED` and publishes Kafka status events.
7. `queue-service` consumes the status event and forwards a notification command.
8. `notification-service` dispatches the message to all configured channels.

## Example Requests

### Create User

```http
POST /api/v1/users
Content-Type: application/json

{
  "email": "alex@example.com",
  "phone": "9999999999",
  "fullName": "Alex Johnson"
}
```

### Create Event

```http
POST /api/v1/events
Content-Type: application/json

{
  "name": "Rock Fest",
  "venue": "Arena 1",
  "startsAt": "2026-10-01T18:00:00Z",
  "totalSeats": 5000
}
```

### Create Booking

```http
POST /api/v1/bookings
X-User-Id: 95b10a62-d1e7-4f0f-bcc2-761d2892ec7d
Content-Type: application/json

{
  "userId": "95b10a62-d1e7-4f0f-bcc2-761d2892ec7d",
  "eventId": "f9736be8-c9dd-4b57-954a-33c86945dc16",
  "quantity": 2
}
```

## Production Extensions

- Add authentication and propagate trusted user identity from the gateway.
- Replace log-based notification channels with SMTP and SMS providers.
- Introduce outbox or saga patterns for stronger cross-service delivery guarantees.
- Add resilience policies such as circuit breakers and replay tooling for dead-letter events.
- Add performance and integration tests to validate concurrency targets in your deployment environment.
