# Leave Planner – Backend (Spring Boot)

[![CI](https://github.com/Krit-coder/leave-planner-backend/actions/workflows/ci.yml/badge.svg)](https://github.com/Krit-coder/leave-planner-backend/actions/workflows/ci.yml)

Backend service for the Leave Planner application built using **Spring Boot**, responsible for authentication, leave management, and role-based access control.

---

![Demo of the Leave Planner app](https://raw.githubusercontent.com/Krit-coder/leave-planner/main/docs/demo.gif)

The screens are in the [Angular frontend](https://github.com/Krit-coder/leave-planner).

---

## 🚀 Features

- JWT login; passwords stored as BCrypt hashes
- Managers can edit every calendar, users only their own, and guests can only view
- Leave types: planned, unplanned, first half, second half
- Weekends and holidays are blocked on the server too
- One leave per person per day, enforced by a database constraint
- Clear errors (400, 401, 403, 404, 409) in the standard problem-detail format

---

## 🛠️ Tech Stack

- Java 21, Spring Boot 4.1 (Web MVC, Data JPA, Security, Validation)
- MySQL 8.4 with Flyway migrations
- JUnit 5, Mockito, Testcontainers
- Docker Compose for the local database

---

## 📦 Local Setup

**Requirements:** Java 21 and Docker Desktop.

```bash
git clone https://github.com/Krit-coder/leave-planner-backend.git
cd leave-planner-backend
cp .env.example .env          # then set your own passwords and JWT_SECRET
docker compose up -d          # MySQL on port 3309
./mvnw spring-boot:run        # http://localhost:8080
```

Flyway creates the tables and adds demo data on the first start.

| Demo login | Password | Can edit |
|---|---|---|
| manager@demo.com | Demo@123 | Everyone |
| user@demo.com | Demo@123 | Only themselves |

Run the tests with `./mvnw test` (Docker must be running).

---

## 📡 API

| Method | Path | Access |
|---|---|---|
| POST | `/api/auth/login` | Public |
| GET | `/api/users` | Public (name, role, location and module only) |
| GET | `/api/leaves?startDate=&endDate=` | Public |
| GET | `/api/holidays?startDate=&endDate=` | Public |
| PUT | `/api/leaves` | Login: set a leave from `startDate` to `endDate`, all days or none |
| DELETE | `/api/leaves?userId=&startDate=&endDate=` | Login: remove leave in a range |

---
## ⚙️ Production

Run with `SPRING_PROFILES_ACTIVE=prod` and set `MYSQLHOST`, `MYSQLPORT`, `MYSQLDATABASE`, `MYSQLUSER`, `MYSQLPASSWORD`, `JWT_SECRET` and `CORS_ALLOWED_ORIGINS`. Demo users are not added in this profile.

---
## 🚀 Deployment

- GitHub Actions builds the app and runs all tests on every push
- Deployment is manual for now

---

## 🔮 Future Enhancements

- API documentation using Swagger/OpenAPI

- Improved logging and monitoring
---
## 📄 License

This project is for learning and demonstration purposes.

