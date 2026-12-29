# Task Tracker

A full-stack task management REST API and web UI built with **Java 17**, **Spring Boot 4.2.1**, **Spring Security**, **Spring Data JPA**, **Flyway**, **PostgreSQL**, and **Docker**.

---

## Quick Start with Docker (Recommended — ~3 Minutes)

### Prerequisites
- [Docker Desktop](https://docker.com) (or Docker Engine + Docker Compose)
- Git

### Steps
1. **Clone the repository:**
   ```bash
   git clone <YOUR_GITHUB_REPO_URL>
   cd task-tracker
   ```

2. **Create your environment file:**
   ```bash
   cp .env.example .env
   ```

3. **Build and start the app + PostgreSQL database:**
   ```bash
   docker compose up --build
   ```

4. **Open the application:**
   - **Web UI:** http://localhost:8080/
   - **Health Check:** http://localhost:8080/actuator/health
   - **Demo Logins:**
     - Username: `alice` | Password: `password123`
     - Username: `bob` | Password: `password123`

To stop the containers:
```bash
docker compose down
```

---

## Local Development Without Docker (H2 In-Memory DB)

### Prerequisites
- JDK 17+

### Run & Test
```bash
# Run all unit and integration tests
./mvnw test

# Start locally with H2 profile
./mvnw spring-boot:run
```
- **H2 Console:** http://localhost:8080/h2-console (`JDBC URL`: `jdbc:h2:mem:taskdb`, `User`: `sa`, `Password`: *blank*)

---

## API Endpoints (HTTP Basic Auth Required for `/api/**`)

| Method | Endpoint | Description | Status Codes |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/tasks/me` | Get authenticated username | `200`, `401` |
| `GET` | `/api/tasks` | List tasks (`status`, `q`, `overdue`, `page`, `size`, `sort`) | `200`, `401` |
| `GET` | `/api/tasks/{id}` | Get owned task by ID | `200`, `404` |
| `POST` | `/api/tasks` | Create a task (`title`, `description`, `priority`, `dueDate`, `status`) | `201`, `400` |
| `PUT` | `/api/tasks/{id}` | Update owned task | `200`, `400`, `404` |
| `PATCH` | `/api/tasks/{id}/status` | Move status (`TODO` -> `IN_PROGRESS` -> `DONE`) | `200`, `400`, `404` |
| `DELETE` | `/api/tasks/{id}` | Delete owned task (cascades comments) | `204`, `404` |
| `GET` | `/api/tasks/{id}/comments` | List comments on owned task | `200`, `404` |
| `POST` | `/api/tasks/{id}/comments` | Add comment to owned task | `201`, `400`, `404` |
