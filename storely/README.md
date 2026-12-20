# Storely Ktor API

This directory contains the Kotlin/Ktor backend for the Storely Android shopping application. For the project overview, local setup, Docker Compose instructions and repository structure, see the [repository README](../README.md).

The API is built with Ktor and Netty, uses PostgreSQL through JetBrains Exposed, serializes JSON with kotlinx.serialization, and signs authentication tokens with JWT.

## Main resource groups

Route implementations are in `src/main/kotlin/plugins/routings/`:

- `/products` — list, search and manage products.
- `/users` — account registration and login.
- Basket, favourites, order and payment route groups — see their corresponding routing files for exact endpoints and authorization rules.

## Commands

Run these commands from this directory:

```bash
bash ./gradlew test
bash ./gradlew build
bash ./gradlew run
```

The server reads `PORT`, `DATABASE_URL` and `JWT_SECRET` from the environment. The Compose setup also requires `POSTGRES_PASSWORD`. Do not commit credentials or signing keys.
