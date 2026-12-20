# ApexForge Consulting & Academy - Backend

Production-ready Spring Boot REST API for a software consulting & online courses platform.

## Tech Stack
- Java 21, Spring Boot 3.2.5, Maven
- Spring Web, Spring Data JPA, Spring Security (stateless JWT), Validation, Mail, Actuator
- H2 file database (dev/render), PostgreSQL (prod with Flyway migrations)
- JJWT 0.12.5 for JWT authentication
- AWS SDK S3 for file storage
- Flyway for production database migrations

## Directory Structure
```
consulting-academy-backend/
├── pom.xml
├── Dockerfile
├── .env.example
├── src/main/java/com/apexforge/academy/
│   ├── Application.java
│   ├── SecurityConfig.java
│   ├── JwtFilter.java
│   ├── JwtService.java
│   ├── Models.java (all JPA entities)
│   ├── Repos.java (all JPA repositories)
│   ├── AuthController.java
│   ├── PasswordResetController.java
│   ├── PasswordResetService.java
│   ├── ApiErrors.java
│   └── AuditService.java
└── src/main/resources/
    ├── application.properties
    ├── application-dev.properties
    ├── application-render.properties
    └── application-prod.properties
```

## Environment Variables
Copy `.env.example` to `.env` and fill in your values. Required for production:
- `SPRING_PROFILES_ACTIVE=prod`
- `CORS_ORIGIN=https://your-frontend.onrender.com`
- `JWT_SECRET` (secure base64-encoded secret)
- `DB_URL`, `DB_USER`, `DB_PASSWORD` (PostgreSQL)
- `MAIL_HOST`, `MAIL_USERNAME`, `MAIL_PASSWORD` (SMTP)
- `APP_STORAGE_S3_*` (S3 credentials)
- `ADMIN_USER`, `ADMIN_PASSWORD`

## Running Locally (Dev Profile)
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

Backend runs on `http://localhost:8080`. H2 console available at `http://localhost:8080/h2-console`.

## Running on Render
Set `SPRING_PROFILES_ACTIVE=render` and `CORS_ORIGIN=https://your-frontend.onrender.com` as environment variables on the Render backend service.

## Running with Docker
```bash
docker build -t apexforge-academy-backend .
docker run -p 8080:8080 -e SPRING_PROFILES_ACTIVE=render -e CORS_ORIGIN=https://your-frontend.onrender.com apexforge-academy-backend
```

## Running Tests
```bash
mvn test
mvn package -DskipTests
```

## Default Development Accounts
- Admin: `admin` / `changeme123` (created on startup if no admin exists)
