# Spring Boot Microservices Monorepo

![Java](https://img.shields.io/badge/Java-25-orange?style=flat-square&logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.0-brightgreen?style=flat-square&logo=springboot)
![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-2026.0.0-blue?style=flat-square&logo=spring)
![Maven](https://img.shields.io/badge/Build-Maven-C71A36?style=flat-square&logo=apachemaven)

A modern, production-oriented Microservices Architecture built with **Java 25**, **Spring Boot 4.2.0**, and **Spring Cloud 2026.0.0**. This monorepo demonstrates centralized configuration, service discovery, reactive API routing, asymmetric JWT (RS256 + JWKS) authentication with Role-Based Access Control (RBAC), declarative inter-service communication, and fault tolerance.

---

## Architecture & Port Map

| Service | Port | Description |
| :--- | :---: | :--- |
| **`config-server`** | `8888` | Centralized configuration server (Native/Local mode) |
| **`discovery-server`** | `8761` | Netflix Eureka Service Registry |
| **`user-service`** | `8083` | Authentication, User Registration, RS256 JWT Issuance & JWKS Endpoint |
| **`inventory-service`** | `8082` | Stock verification microservice |
| **`order-service`** | `8081` | Order management with OpenFeign & Resilience4j Circuit Breaker |
| **`api-gateway`** | `8080` | Reactive Spring Cloud Gateway (WebFlux), CORS, OAuth2 Resource Server & RBAC |

---

## Monorepo Structure

```text
microservice/
├── config-server/          # Port 8888 - Centralized YAML configurations
├── discovery-server/       # Port 8761 - Eureka Server
├── user-service/           # Port 8083 - Auth + RS256 JWT + /jwks
├── inventory-service/      # Port 8082 - Inventory API
├── order-service/          # Port 8081 - Order API (OpenFeign + Resilience4j)
├── api-gateway/            # Port 8080 - Reactive Gateway + Security + CORS
├── postman/
│   └── microservices-api-collection.json
├── start-all.bat           # One-click Windows startup script
├── stop-all.bat            # One-click Windows stop script
├── .gitignore
└── README.md
```

---

## Tech Stack & Key Decisions

- **Java 25 & Spring Boot 4.2.0 / Spring Cloud 2026.0.0**
- **Config Import:** Uses `spring.config.import` in `application.yaml` (replacing legacy `bootstrap.yml`).
- **Reactive Gateway (`spring-cloud-starter-gateway-server-webflux`):** Non-blocking Netty event-loop architecture with routes configured under `spring.cloud.gateway.server.webflux.routes`.
- **Asymmetric Security (RS256 + JWKS):**
  - `user-service` signs JWTs with an RSA Private Key and exposes the Public Key at `/api/v1/auth/jwks`.
  - `api-gateway` acts as an OAuth2 Resource Server, validating tokens via JWKS without sharing secrets, enforcing RBAC, and propagating `X-Auth-User` and `X-Auth-Roles` headers to downstream services.
- **Inter-Service Communication:** Declarative HTTP client via **Spring Cloud OpenFeign** with automatic Eureka load balancing.
- **Fault Tolerance:** **Resilience4j Circuit Breaker** protects `order-service` from cascading failures if `inventory-service` is unavailable.

---

## Getting Started

### Prerequisites

- **JDK 25** installed and configured in `PATH`
- **Apache Maven 3.9+**

### Option 1: One-Click Run (Windows)

Double-click `start-all.bat` in the root directory. It automatically starts services in the required order and waits for `config-server` (`8888`) and `discovery-server` (`8761`) to come online before launching the remaining services.

To stop all running services:
```cmd
stop-all.bat
```

### Option 2: Manual Startup Order

Run each service from its respective directory using `mvn spring-boot:run` in the following order:

1. `config-server` (`8888`)
2. `discovery-server` (`8761`)
3. `user-service` (`8083`)
4. `inventory-service` (`8082`)
5. `order-service` (`8081`)
6. `api-gateway` (`8080`)

---

## API Endpoints & RBAC Matrix

All client requests must go through the **API Gateway** (`http://localhost:8080`).

| Endpoint | Method | Required Role | Description |
| :--- | :---: | :---: | :--- |
| `/api/v1/auth/register` | `POST` | Public | Register a new user (`USER` or `ADMIN`) and receive a JWT |
| `/api/v1/auth/login` | `POST` | Public | Authenticate and receive a JWT |
| `/api/v1/auth/jwks` | `GET` | Public | Retrieve RSA Public Keys (JWKS) |
| `/api/orders` | `GET` | `USER`, `ADMIN` | Order service health/status |
| `/api/orders/{skuCode}` | `POST` | `USER`, `ADMIN` | Place an order (calls `inventory-service` via OpenFeign) |
| `/api/inventory` | `GET` | `ADMIN` | Inventory service health/status |
| `/api/inventory/{skuCode}` | `GET` | `ADMIN` | Check product stock |
| `/actuator/gateway/routes` | `GET` | Public | Inspect active API Gateway routes |

---

## Testing with Postman

1. Import `postman/microservices-api-collection.json` into Postman.
2. Run **Register USER** or **Register ADMIN** — the test script automatically saves the returned JWT into the `{{token}}` collection variable.
3. Test protected endpoints under **Order Service** and **Inventory Service** to verify RBAC (`200 OK` vs `403 Forbidden`).
4. **Circuit Breaker Test:** Stop `inventory-service` and call `POST /api/orders/IPHONE_17` to trigger the Resilience4j fallback response.

---

## Author

**Shamodha Sahan**
- GitHub: [@shamodhas](https://github.com/shamodhas)
- Website: [shamodha.com](https://shamodha.com)