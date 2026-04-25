# Ticket Booking Backend

Spring Boot backend for a ticket booking system with layered architecture, PostgreSQL persistence, DTO-based APIs, JWT authentication, Redis seat locking, Kafka-based asynchronous booking, retries, and per-user rate limiting.

## Implemented Requirements

- User registration and login with JWT in `user-service`
- Create event in `event-service`
- Fetch available seats in `event-service`
- Book a seat in `booking-service`
- PostgreSQL tables for `users`, `events`, `seats`, and `bookings`
- Transactional seat reservation that rejects already-booked seats
- Redis seat lock using key pattern `seat:{id}` with 5 minute TTL
- Kafka booking request queue with FIFO-style processing, retries, and DLT handling
- Per-user booking rate limiting backed by Redis
- Structured logging for attempts, failures, retries, and async processing
- Shared exception handling and response envelope in `common`

## Services

- `user-service`: registration, login, JWT issuance, current user profile
- `event-service`: event creation and available-seat lookup
- `booking-service`: authenticated seat booking and booking history
- `api-gateway`: request routing
- `common`: API response model, exceptions, and shared booking/auth contracts

## High-Concurrency Flow

1. Client sends an authenticated booking request with `eventId`, `seatId`, and `seatNumber`.
2. `booking-service` rate-limits the user and tries to acquire Redis lock `seat:{seatId}` for 5 minutes.
3. A `PENDING` booking record is stored in PostgreSQL.
4. `booking-service` publishes the booking request to Kafka.
5. A Kafka consumer in `booking-service` processes requests asynchronously in FIFO order using a single consumer thread and a fixed message key.
6. On transient failures, the consumer retries with backoff and logs each retry.
7. On final success or failure, the booking is updated, a status event is published, and the Redis seat lock is released.

## Main APIs

### Register

```http
POST /api/v1/users/register
Content-Type: application/json

{
  "email": "alex@example.com",
  "phone": "9999999999",
  "fullName": "Alex Johnson",
  "password": "StrongPass123"
}
```

### Login

```http
POST /api/v1/users/login
Content-Type: application/json

{
  "email": "alex@example.com",
  "password": "StrongPass123"
}
```

### Create Event

```http
POST /api/v1/events
Authorization: Bearer <jwt>
Content-Type: application/json

{
  "name": "Rock Fest",
  "venue": "Arena 1",
  "startsAt": "2026-10-01T18:00:00Z",
  "totalSeats": 500
}
```

### Fetch Available Seats

```http
GET /api/v1/events/{eventId}/available-seats
```

### Book Seat

```http
POST /api/v1/bookings
Authorization: Bearer <jwt>
Content-Type: application/json

{
  "eventId": "f9736be8-c9dd-4b57-954a-33c86945dc16",
  "seatId": "6db5a1a6-04a8-4d8b-a032-963d6523dbfa",
  "seatNumber": "S-42"
}
```

The booking API responds with `202 Accepted` because the actual reservation is processed asynchronously through Kafka.

## Data Model

- `users`: account data, password hash, role
- `events`: event details and available seat count
- `seats`: per-event seat inventory with booking flag
- `bookings`: seat-level booking records tied to user and event

## Concurrency Behavior

- Seat reservation uses a transactional, pessimistic row lock in `event-service`
- If a seat is already booked, the request fails with `409 Conflict`
- Booking service stores booking state and records rejections cleanly
- Redis locks seats before queueing so multiple users cannot lock the same seat concurrently
- Booking requests are rate limited per authenticated user
- Kafka retries are logged and exhausted messages are published to a booking request DLT

## Run

```powershell
.\scripts\start-local.ps1
```

Or, if Maven is installed locally:

```powershell
.\scripts\build.ps1
```
