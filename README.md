# eBikes Africa — Maker-Checker Service

> A generic approval workflow service that enforces four-eyes control over sensitive operations — any upstream service can submit a change request for human review before it takes effect.

---

## Overview

The Maker-Checker service is a platform-wide governance layer for operations that require a second human to approve before they are applied. An upstream service (the *maker*) publishes a `MakerCheckerRequest` event describing the change it wants to make; this service receives it, stores it as a pending request, and waits for a separate user (the *checker*) to approve, reject, or for the maker to cancel it. Once decided, a `MakerCheckerDecision` event is published via the outbox pattern so the originating service can act on the outcome.

The service is channel-agnostic to the upstream domain — it stores field-level diffs and operation context as supplied by the caller and does not interpret them. An inbox idempotency table prevents duplicate event processing. An outbox table with retry and dead-letter support ensures decision events are reliably delivered even under partial failure.

**Owns:**

- Inbound `MakerCheckerRequest` event deduplication via inbox idempotency table
- Pending request storage including field-level change diffs and operation context
- Approve, reject, and cancel lifecycle with self-approval prevention
- Decision storage and outbound `MakerCheckerDecision` event publishing
- Outbox event log, retry, and dead-letter management

**Does not own:**

- The business logic of what a change means — that belongs to the originating service
- Applying the approved change — the originating service acts on the decision event
- User identity and authentication — belongs to Keycloak / Identity service

---

## Platform Context

| Relationship | Service              | How                                                             |
|--------------|----------------------|-----------------------------------------------------------------|
| Consumed by  | Organisation service | Publishes `MakerCheckerRequest` events via RabbitMQ             |
| Consumed by  | Workforce service    | Publishes `MakerCheckerRequest` events via RabbitMQ             |
| Publishes to | Originating services | `MakerCheckerDecision` audit events via RabbitMQ outbox pattern |
| Auth via     | Keycloak             | JWT / OIDC — all REST endpoints require Bearer token            |
| Storage      | PostgreSQL           | Requests, field changes, decisions, inbox, outbox               |

---

## Tech Stack

| Concern   | Technology                                     |
|-----------|------------------------------------------------|
| Language  | Java 21                                        |
| Framework | Spring Boot 4.0.x                              |
| Database  | PostgreSQL (Liquibase migrations)              |
| Messaging | RabbitMQ (Spring Cloud Stream)                 |
| Auth      | Keycloak (JWT / OIDC — OAuth2 resource server) |
| Mapping   | MapStruct 1.6.x                                |

---

## Prerequisites

| Tool  | Version | Notes                             |
|-------|---------|-----------------------------------|
| Java  | 21+     | Use SDKMAN: `sdk install java 21` |
| Maven | 3.9+    | Or use the included `mvnw`        |

---

## Running Tests

```bash
# Full verify — mirrors the CI quality gate
./mvnw verify

# Unit tests only
./mvnw test
```

Coverage report: `target/site/jacoco/index.html`

---

## Database Schema

![Database schema](./documentation/maker-checker-database-schema.png)

---

## Environments & Deployment

| Environment  | Trigger                             | Image tag           |
|--------------|-------------------------------------|---------------------|
| `dev`        | Push to `dev` (after CI passes)     | `dev` + `sha-*`     |
| `staging`    | Push to `staging` (after CI passes) | `staging` + `sha-*` |
| `production` | Release Please semver tag on `main` | `vX.Y.Z`            |

Images are published to AWS ECR. Deployments are triggered via AWS SSM. CI pipeline: `.github/workflows/`
