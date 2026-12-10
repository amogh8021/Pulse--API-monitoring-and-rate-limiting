# Pulse — API Monitoring & Rate Limiting

[Open the live sample workspace](https://amogh8021.github.io/Pulse--API-monitoring-and-rate-limiting/) to explore uptime and latency with preloaded data. For scheduled and on-demand checks against real endpoints, follow the local setup below.

The Spring Boot backend signs users in, groups GET monitors by application, runs manual and scheduled checks, opens incidents, and provides an in-app notification inbox, execution analytics, and inbound rate limiting. It uses Java 21, Maven, Spring Security, PostgreSQL, Flyway, Lombok, and MapStruct.

## Render preview

The included Render Blueprint builds the same-origin frontend and API into a single Docker image. It provisions private PostgreSQL and generates the signing and encryption keys. The hosted workspace only sends checks to its own health endpoint by default. The free database expires after 30 days, and the free web service sleeps when idle. Use the public sample workspace above for an always-available walkthrough.

## Run locally

1. Copy `.env.example` to `.env`. Set a database password and generate a JWT signing key with `openssl rand -base64 32`.
2. Optionally set both `ADMIN_EMAIL` and `ADMIN_PASSWORD` to create an administrator on startup. Use a password of at least eight characters and at most 72 UTF-8 bytes. Regular registration always creates a `USER`.
3. Run `docker compose up --build` and check `http://localhost:8080/actuator/health`.

Docker Compose publishes the API on loopback and keeps the database on its internal network. The default monitor target is the application's own health endpoint inside the container. To check an API you control, set `APPROVED_TARGETS` to a comma-separated list of exact URLs reachable from the container. An empty list in the standalone app disables outbound checks.

## Try the workflow

The shell example uses `jq`. Send the same HTTP requests in Postman if preferred.

```bash
set -euo pipefail
api=http://localhost:8080/api/v1
credentials='{"email":"owner@example.com","password":"sample-pass-123"}'

# Use a fresh email on the first run. On a repeat, reuse the account and skip registration.
curl -fsS -X POST "$api/auth/register" -H 'Content-Type: application/json' -d "$credentials"
token=$(curl -fsS -X POST "$api/auth/login" -H 'Content-Type: application/json' \
  -d "$credentials" | jq -er '.accessToken')
auth="Authorization: Bearer $token"

app_id=$(curl -fsS -X POST "$api/applications" -H "$auth" \
  -H 'Content-Type: application/json' -d '{"name":"Bookstore"}' | jq -er '.id')
monitors="$api/applications/$app_id/monitors"
monitor_id=$(curl -fsS -X POST "$monitors" -H "$auth" \
  -H 'Content-Type: application/json' \
  -d '{"name":"Health","url":"http://localhost:8080/actuator/health","expectedStatus":200}' | jq -er '.id')
runs="$monitors/$monitor_id/executions"

curl -fsS -X POST "$runs" -H "$auth"
curl -fsS "$runs?page=0&size=20" -H "$auth"
curl -fsS "$api/analytics?applicationId=$app_id&monitorId=$monitor_id" -H "$auth"
```

Administrators can enable or disable regular accounts via `PATCH /api/v1/admin/users/{id}/status` with `{"enabled":false}` or `{"enabled":true}`. Both roles can create and monitor their own applications. Each authenticated request resolves the current account state, so disabling a user blocks their existing access token while disabled. Access tokens expire after 15 minutes.

## Design

- Feature packages keep account security, applications, monitors, and execution history easy to locate. Flyway owns schema changes and Hibernate validates the schema.
- Scoped repository reads enforce ownership. Requests for another user's application return `404`.
- Each check is synchronous and capped by a shared four-slot limit. The client disables redirects, reads the status without consuming the response body, and records status mismatches, timeouts, or network failures. HTTP calls occur outside the database transaction.
- The outbound destination list is operator-controlled. Keep this deployment local and only configure trusted destinations. Use network egress controls and abuse limits before opening the service to external users.

Run `mvn test` for token and destination-policy unit tests. The commands above exercise the HTTP workflow against PostgreSQL.

## Analytics and rate limits

- `GET /api/v1/analytics` summarizes checks across the signed-in account. Pass `applicationId` for an application or both `applicationId` and `monitorId` for a monitor. The default is the last 24 hours. Supply ISO 8601 `from` and `to` for a custom range up to 30 days. The start is inclusive and the end is exclusive.
- Check availability is the share of recorded checks that passed. Latency statistics include every recorded check. Empty ranges return zero counts and null availability and latency.
- In each one-minute window, the API allows 10 logins and 5 registrations per remote IP, 120 general API requests per account or anonymous IP, and 10 manual executions within that general budget. A limit returns HTTP 429 with `Retry-After` in seconds. Limits are per instance and reset on restart.

## Backend API

All paths below are relative to `/api/v1`. Send the access token as a Bearer token on protected requests.

| Method | Path | Purpose |
| --- | --- | --- |
| POST | `/auth/register` | Register a regular account |
| POST | `/auth/login` | Obtain access and refresh tokens |
| POST | `/auth/refresh` | Exchange a refresh token for a new token pair |
| POST | `/auth/logout` | Revoke a refresh token |
| GET, POST | `/applications` | List or create applications |
| GET, PUT | `/applications/{applicationId}` | Read or rename an application |
| GET, POST | `/applications/{applicationId}/monitors` | List or create monitors |
| GET | `/applications/{applicationId}/monitors/{monitorId}` | Read a monitor |
| PUT | `/applications/{applicationId}/monitors/{monitorId}/schedule` | Configure recurring checks or disable a monitor |
| GET, POST | `/applications/{applicationId}/monitors/{monitorId}/executions` | Read execution history or run a manual check |
| GET | `/applications/{applicationId}/monitors/{monitorId}/incidents` | List incidents, newest first |
| GET | `/notifications` | List in-app notifications, newest first |
| PATCH | `/notifications/{id}/read` | Mark a notification as read |
| GET | `/analytics` | Summarize execution outcomes and latency |
| PATCH | `/admin/users/{id}/status` | Enable or disable a regular account |

Send `{"enabled":true,"intervalSeconds":60,"failureThreshold":2}` to the schedule endpoint. New monitors start with manual checks enabled. Omit `intervalSeconds` to use manual checks only. Setting `enabled` to false pauses both types of checks. Allowed intervals run from 60 to 86,400 seconds. A monitor opens one incident after the configured number of consecutive failures and resolves it after the configured number of consecutive successful checks. Set `recoveryThreshold` in the same schedule request to change the default of one. Both transitions create inbox notifications. For the next page of incidents or notifications, pass the last ID as `before`.

Refresh and logout take `{"refreshToken":"…"}`. A refresh token rotates on use and expires seven days after issuance. Logout revokes the submitted refresh token. Previously issued access tokens expire on their original schedule.

The scheduler claims due monitors through PostgreSQL and runs each batch sequentially. Manual and scheduled checks share the same per-process concurrency limit and per-monitor overlap protection. Run one API instance for the documented limits. A check skipped because slots are busy is eligible again at its next scheduled interval.

The backend supports status checks against operator-approved GET endpoints. Planned extensions include response-body assertions, analytics trends, and expanded administration.

## Optional credentials, assertions, and email

- Generate a separate 32-byte key with `openssl rand -base64 32` and set `MONITOR_ENCRYPTION_KEY`. Keep this key across restarts. Use `PUT /applications/{applicationId}/monitors/{monitorId}/credentials` with `{"bearerToken":"YOUR_TOKEN"}` for an approved HTTPS endpoint. Credentials are write-only and encrypted at rest. Use DELETE on the same path to remove the credential.
- Use `PUT /applications/{applicationId}/monitors/{monitorId}/assertions` with `{"maxLatencyMs":500,"expectedMediaType":"application/json"}`. Either field may be omitted to clear that assertion. Media types are compared case-insensitively without parameters. Failures appear in execution history and count toward incidents.
- Configure `SMTP_HOST`, `SMTP_PORT` (587 by default), `SMTP_FROM`, and `SMTP_ALERT_EMAIL` to send alert email for the account with that exact email address. Supply `SMTP_USERNAME` and `SMTP_PASSWORD` for authenticated SMTP. The provider must support STARTTLS. New incidents and recoveries enqueue email for that account and remain visible in the inbox. Delivery retries up to five times, with a two-minute delay after a failed attempt. Delivery can repeat if the process stops after sending but before recording success.

## Pulse web workspace

After `docker compose up --build`, open [Pulse](http://localhost:3000). The landing page links to a read-only sample workspace. To use live data, create an account, create an application, and register `http://localhost:8080/actuator/health` with expected status 200. Run a check, set a schedule, and inspect History and Analytics. To demonstrate incidents locally, create a second monitor for the same endpoint with expected status 503 and run two checks.

For frontend development with the API already available on port 8080, run `cd frontend && npm ci && npm run dev`. Vite proxies API calls in development. The Compose frontend serves the built app with same-origin API proxying. Use `npm test` and `npm run build` inside `frontend` for local verification.

The API Tester submits checks against an existing GET monitor. Configure approved targets, SMTP settings, and the monitor encryption key through backend environment variables. Account administration uses the administrator provisioned at startup and can enable or disable regular accounts from the account list.

### Frontend structure

`frontend/src/main.jsx` mounts React. Routes live in `App.jsx`, and the workspace shell lives in `layout/`. Each feature keeps its pages and related components under `features/`. For example, monitor schedules, assertions, and credentials each have their own form in `features/monitors/`. Reusable UI lives in `components/`, and shared HTTP requests and session handling live in `api.js`.

### Resume entry

**Pulse — API Monitoring & Rate Limiting Platform** | Java 21, Spring Boot, React, PostgreSQL, Docker

- Built a full-stack API monitoring dashboard with scheduled and on-demand health checks, execution history, and availability and latency analytics.
- Implemented JWT sessions with refresh-token rotation, per-account rate limits, and incident detection with in-app and SMTP notifications.
