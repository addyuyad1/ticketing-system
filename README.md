# 🎟️ High-Concurrency Ticketing System

A production-grade backend system designed to handle **high-traffic event bookings**, inspired by platforms like Ticketmaster.

---

## 🚀 Overview

This system is built to simulate real-world challenges such as:

* Handling **10K+ concurrent users**
* Preventing **double bookings**
* Ensuring **data consistency (ACID)**
* Managing **traffic spikes gracefully**

---

## 🧠 Key Features

### 🔒 Seat Locking (Redis)

* Prevents multiple users from booking the same seat
* Temporary locks with TTL (5 minutes)

### ⚡ Asynchronous Booking (Kafka)

* Booking requests handled via queue
* Ensures system stability under heavy load

### 🧵 Distributed Processing

* Decoupled services for scalability
* Event-driven architecture

### 🚦 Rate Limiting

* Prevents abuse and overload

### 🔁 Retry & Idempotency

* Safe retry mechanism
* Prevents duplicate bookings

### 📧 Notification System

* Email confirmation after booking

---

## 🏗️ System Architecture

```
Client → API Gateway → Booking Service → Kafka → Consumer → Database
                           ↓
                        Redis (Seat Locking)
```

---

## 🛠️ Tech Stack

| Layer       | Technology           |
| ----------- | -------------------- |
| Backend     | Spring Boot (Java)   |
| Database    | PostgreSQL           |
| Cache       | Redis                |
| Messaging   | Apache Kafka         |
| API Gateway | Spring Cloud Gateway |
| DevOps      | Docker               |

---

## 📁 Project Structure

```
ticketing-system/
│
├── api-gateway/
├── user-service/
├── event-service/
├── booking-service/
├── queue-service/
├── notification-service/
├── common/
└── docker/
```

---

## ⚙️ Setup Instructions

### 1. Clone the repository

```bash
git clone https://github.com/your-username/ticketing-system.git
cd ticketing-system
```

---

### 2. Run dependencies

Make sure you have:

* Java 17+
* Docker
* PostgreSQL
* Redis
* Kafka

---

### 3. Start services

```bash
docker-compose up
```

---

### 4. Run application

```bash
mvn clean install
mvn spring-boot:run
```

---

## 📡 API Endpoints (Sample)

### 🎫 Book Ticket

```
POST /api/bookings
```

### 🎭 Get Events

```
GET /api/events
```

### 💺 Get Available Seats

```
GET /api/seats/{eventId}
```

---

## 🧪 Load Testing

* Tool: JMeter / k6
* Simulated: 10,000 concurrent users
* Goal: Validate system stability and response time

---

## 📊 Future Improvements

* Real-time seat selection UI
* Waiting queue system
* Kubernetes deployment
* Advanced monitoring (Prometheus + Grafana)

---

## 🎯 What This Project Demonstrates

* Distributed system design
* High concurrency handling
* Event-driven architecture
* Production-level backend engineering

---

## 👨‍💻 Author

Your Name
GitHub: https://github.com/your-username

---

## ⭐ If you like this project

Give it a star ⭐ and feel free to contribute!
