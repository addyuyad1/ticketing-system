# Ticket Booking Backend

Spring Boot backend for a ticket booking system with layered architecture, PostgreSQL persistence, DTO-based APIs, JWT authentication, and transactional seat booking.

## Implemented Requirements

- User registration and login with JWT in `user-service`
- Create event in `event-service`
- Fetch available seats in `event-service`
- Book a seat in `booking-service`
- PostgreSQL tables for `users`, `events`, `seats`, and `bookings`
- Transactional seat reservation that rejects already-booked seats
- Shared exception handling and response envelope in `common`

## Services

- `user-service`: registration, login, JWT issuance, current user profile
- `event-service`: event creation and available-seat lookup
- `booking-service`: authenticated seat booking and booking history
- `api-gateway`: request routing
- `common`: API response model, exceptions, and shared booking/auth contracts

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
  "seatNumber": "S-42"
}
```

## Data Model

- `users`: account data, password hash, role
- `events`: event details and available seat count
- `seats`: per-event seat inventory with booking flag
- `bookings`: seat-level booking records tied to user and event

## Concurrency Behavior

- Seat reservation uses a transactional, pessimistic row lock in `event-service`
- If a seat is already booked, the request fails with `409 Conflict`
- Booking service stores booking state and records rejections cleanly
- Redis still guards duplicate in-flight booking attempts for the same user/event/seat

## Run

```powershell
.\scripts\start-local.ps1
```

Or, if Maven is installed locally:

```powershell
.\scripts\build.ps1
```
