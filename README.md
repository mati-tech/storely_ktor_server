# Storely

Storely is an Android shopping application backed by a Kotlin/Ktor REST API. This repository contains the server implementation in the `storely/` directory; the related Android client is maintained in the private [Storely repository](https://github.com/mati-tech/Storely).

## Server capabilities

The API is organized around common e-commerce resources:

- Products and categories
- User registration and login with BCrypt password hashing and JWT bearer tokens
- Shopping baskets
- Favourites / wish lists
- Orders and order items
- Payments
- PostgreSQL persistence using JetBrains Exposed
- JSON serialization with kotlinx.serialization
- Static content and product-upload resources

The route implementations live in `storely/src/main/kotlin/plugins/routings/`. Check those files for the exact methods, request models and authorization requirements before integrating a client.

## Technology

- Kotlin/JVM and Gradle
- Ktor 3 with Netty
- PostgreSQL
- JetBrains Exposed
- Auth0 java-jwt
- BCrypt via Spring Security Crypto
- Docker and Docker Compose

## Requirements

- JDK 17
- Docker Engine and Docker Compose (recommended for local PostgreSQL)
- PostgreSQL, if running the API without Compose

## Run with Docker Compose

The Compose file is in `storely/`. Provide a local database password and a random JWT signing secret before starting:

```bash
cd storely
export POSTGRES_PASSWORD="<local-database-password>"
export JWT_SECRET="<random-secret-at-least-32-characters>"
docker compose up --build
```

The API listens on port `8080` by default. Override it with `PORT` if needed. PostgreSQL is exposed on port `5432` for local development.

## Run without Docker

Start PostgreSQL separately, then configure the environment:

```bash
cd storely
export DATABASE_URL="jdbc:postgresql://localhost:5432/storelydb?user=storely_user&password=<local-database-password>"
export JWT_SECRET="<random-secret-at-least-32-characters>"
bash ./gradlew run
```

Do not commit real database credentials or JWT secrets. Keep local environment files out of version control.

## Build and test

From the `storely/` directory:

```bash
bash ./gradlew test
bash ./gradlew build
bash ./gradlew run
```

## Repository layout

```text
storely/
├── src/main/kotlin/
│   ├── Application.kt
│   ├── dao/                 # Data access interfaces
│   ├── db/                  # Exposed table definitions
│   ├── model/               # API/domain models
│   ├── plugins/             # Database, routing and serialization setup
│   ├── repositories/        # Repository interfaces and implementations
│   └── utils/               # JWT and serializer helpers
├── src/main/resources/
│   ├── application.yaml
│   └── static/
├── Dockerfile
├── docker-compose.yml
└── build.gradle.kts
```

See [docs/security-review.md](docs/security-review.md) for the full access-control findings and production-readiness checklist.

## Authentication and security status

- `POST /register` hashes new passwords with BCrypt and forces the role to `user`.
- `POST /login` verifies BCrypt hashes and issues a JWT bearer token.
- Legacy records created by older code with plaintext passwords are upgraded to BCrypt after one successful login.
- User-administration routes under `/users` require a JWT with the `admin` role. User responses omit password hashes.

**Important:** the other commerce route groups (basket, favourites, orders, payments and product administration) still need complete per-user ownership and admin authorization checks. Do not expose this API to the public internet or treat it as production-ready until that access-control work is implemented and tested. The Android client in the linked private repository also needs an authenticated API integration before those routes can be protected without breaking client flows.

## Security

Use a unique, high-entropy `JWT_SECRET` per environment. Rotating the key invalidates tokens signed with the previous key. Never store production credentials in source code, Compose files or committed configuration.
