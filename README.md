# Finance Tracker

Personal finance tracker: accounts, transactions, monthly category budgets, a dashboard,
and alerts through Kafka when a budget is exceeded. All sample data is made up.

## Architecture

```mermaid
flowchart LR
    B[Browser] --> N[nginx + Angular]
    N -->|/api| A[Backend<br/>Spring Boot]
    N -->|/api/v1/notifications| S[Notification service]
    A --> D1[(PostgreSQL: finance)]
    A -->|outbox publisher| K{{Kafka: budget-alerts}}
    K --> S
    S --> D2[(PostgreSQL: notifications)]
    K -.failed messages.-> X{{budget-alerts.dlt}}
```

## Tech
Java 21, Spring Boot 4, Spring Security (RS256 JWT), PostgreSQL, Flyway, Kafka,
Angular 21 with Signals and custom components, JUnit, Mockito, Testcontainers, Vitest,
Docker Compose, GitHub Actions.

## Run it
Needs Docker and JDK 21.

1. Copy `.env.example` to `.env` and set a local `DB_PASSWORD`.
2. Create the JWT keys: `cd backend`, `java tools/GenerateKeys.java`, `cd ..`
3. `docker compose --profile app up -d --build`
4. Open http://localhost:8088 and register a made-up user.

Check the whole alert flow with `.\smoke-test.ps1` (PowerShell).

## Test
- `.\mvnw.cmd test` in `backend` and in `notification-service` (Docker must be running)
- `ng test --watch=false` in `frontend`

## Design decisions
| Decision | Reason |
|---|---|
| Modular monolith plus one service | The second service exists only for asynchronous alerts |
| Short-lived RS256 access token, rotating refresh cookie | Other services verify tokens without being able to sign them |
| User id taken only from the token | Users cannot reach each other's data |
| Transactional outbox | Alerts survive a Kafka outage |
| Idempotent consumer and dead-letter topic | Redelivery and bad messages are handled |

## Deployment
AWS-ready, **not deployed**. See [deploy/AWS.md](deploy/AWS.md).

## Known limits
- Login rate limiting is per email and held in memory; no email verification
- No database backups or failover
- One currency (INR), no transfers between accounts
- Polling for notifications
