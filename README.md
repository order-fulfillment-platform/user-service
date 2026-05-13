[![LinkedIn][linkedin-shield]][linkedin-url]

[![CI][ci-shield]][ci-url]

<br />
<div align="center">
<h3 align="center">User Service</h3>

  <p align="center">
    Microservice responsible for user authentication and JWT token issuance within the Order Fulfillment Platform.
    <br />
    <br />
    <a href="https://github.com/order-fulfillment-platform">View Organization</a>
  </p>
</div>

<details>
  <summary>Table of Contents</summary>
  <ol>
    <li><a href="#about">About</a></li>
    <li><a href="#built-with">Built With</a></li>
    <li><a href="#architecture">Architecture</a></li>
    <li><a href="#api">API</a></li>
    <li><a href="#getting-started">Getting Started</a></li>
    <li><a href="#contact">Contact</a></li>
  </ol>
</details>

## About

The User Service is responsible for user authentication within the Order Fulfillment Platform. It exposes REST endpoints for registration and login, issuing signed JWT tokens that are validated by the **API Gateway** on every incoming request.

Passwords are stored securely using **BCrypt** hashing. The database schema is managed via **Flyway** migrations.

<p align="right">(<a href="#readme-top">back to top</a>)</p>

## Built With

[![Spring Boot][springboot-shield]][springboot-url]
[![Spring Security][security-shield]][security-url]
[![PostgreSQL][postgres-shield]][postgres-url]
[![Docker][docker-shield]][docker-url]
[![Java][java-shield]][java-url]

<p align="right">(<a href="#readme-top">back to top</a>)</p>

## Architecture

### Authentication Flow
```
Client
  │
  ▼
POST /auth/register or /auth/login
  │
  ▼
API Gateway
  │ (forwards to user-service, no JWT check on /auth/**)
  ▼
AuthController
  │
  ▼
UserService
  → validate credentials / check duplicates
  → BCrypt password encoding (register) or matching (login)
  → generate signed JWT token
  │
  ▼
Response: { token, username, role }

Client uses JWT on subsequent requests:
  Authorization: Bearer <token>
        │
        ▼
API Gateway JwtAuthFilter
  → validate token signature and expiration
  → forward to downstream microservice
```

<p align="right">(<a href="#readme-top">back to top</a>)</p>

## API

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/auth/register` | Register a new user |
| POST | `/auth/login` | Authenticate and receive a JWT token |

### Register Request
```json
{
  "username": "mario",
  "password": "password123",
  "email": "mario@example.com"
}
```

### Response
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "username": "mario",
  "role": "USER"
}
```

<p align="right">(<a href="#readme-top">back to top</a>)</p>

## Getting Started

### Prerequisites

- Java 21
- Maven 3.9+
- Docker

### Run with Docker Compose

Start the full platform from the [infrastructure](https://github.com/order-fulfillment-platform/infrastructure) repository:
```bash
docker-compose up -d --build
```

<p align="right">(<a href="#readme-top">back to top</a>)</p>

## Contact

Eros Burelli — [LinkedIn](https://www.linkedin.com/in/eros-burelli-a458b1145/)

<p align="right">(<a href="#readme-top">back to top</a>)</p>

<!-- MARKDOWN LINKS -->
[linkedin-shield]: https://img.shields.io/badge/-LinkedIn-black.svg?style=for-the-badge&logo=linkedin&colorB=555
[linkedin-url]: https://www.linkedin.com/in/eros-burelli-a458b1145/
[springboot-shield]: https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white
[springboot-url]: https://spring.io/projects/spring-boot
[security-shield]: https://img.shields.io/badge/Spring_Security-6DB33F?style=for-the-badge&logo=spring-security&logoColor=white
[security-url]: https://spring.io/projects/spring-security
[postgres-shield]: https://img.shields.io/badge/PostgreSQL-316192?style=for-the-badge&logo=postgresql&logoColor=white
[postgres-url]: https://www.postgresql.org/
[docker-shield]: https://img.shields.io/badge/Docker-2CA5E0?style=for-the-badge&logo=docker&logoColor=white
[docker-url]: https://www.docker.com/
[java-shield]: https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white
[java-url]: https://www.java.com/
[ci-shield]: https://github.com/order-fulfillment-platform/user-service/actions/workflows/ci.yml/badge.svg
[ci-url]: https://github.com/order-fulfillment-platform/user-service/actions/workflows/ci.yml