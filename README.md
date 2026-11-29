# CertiVerify – Certificate Verification System

Spring Boot microservices that let institutions apply for certificates, issue them
with a SHA-256 integrity hash, and let anyone verify them.

## Architecture

```
                        ┌──────────────────┐
   Client / Frontend ──▶│   API Gateway    │ :8080  (JWT check, roles, CORS)
                        └────────┬─────────┘
          lb://  (service names resolved through Eureka :8761)
   ┌───────────────┬─────────────┴──────┬──────────────────┐
   ▼               ▼                    ▼                  ▼
Auth Service   Application Service   Certificate Service   Verification Service
   :8084           :8081  ──Feign──▶     :8082  ◀──Feign──      :8083
 certiverify_auth  certiverify_application  certiverify_certificate   (no DB)
```

| Module | Port | Responsibility |
|---|---|---|
| eureka-server | 8761 | Service registry |
| api-gateway | 8080 | Single entry point, JWT validation, role rules, CORS |
| auth-service | 8084 | Register / login, BCrypt, issues JWT |
| application-service | 8081 | Certificate applications (CRUD), status history |
| certificate-service | 8082 | Issues certificates + SHA-256 hash (CRUD) |
| verification-service | 8083 | Recomputes the hash and verifies a certificate |

## Running locally

1. Install Java 17+, Maven (or use each module's `mvnw`) and PostgreSQL.
2. Create the three databases:
   ```sql
   CREATE DATABASE certiverify_auth;
   CREATE DATABASE certiverify_application;
   CREATE DATABASE certiverify_certificate;
   ```
3. (Optional) set environment variables – see `.env.example`.
4. Start in this order, each from its own folder with `./mvnw spring-boot:run`:
   1. `eureka-server`
   2. `auth-service`, `certificate-service`
   3. `application-service`, `verification-service`
   4. `api-gateway`
5. Open http://localhost:8761 and confirm all five services are registered.

### Configuration (environment variables)

| Variable | Used by | Default (local dev only) |
|---|---|---|
| `DB_USERNAME`, `DB_PASSWORD`, `DB_URL` | auth, application, certificate | `postgres` / `root` / localhost URL |
| `JWT_SECRET` | gateway, auth, application, certificate | a local-dev secret – **must be overridden outside local dev** (min. 32 characters) |
| `JWT_EXPIRATION` | auth | `86400000` (24 h) |
| `EUREKA_URL` | all clients | `http://localhost:8761/eureka/` |
| `CORS_ALLOWED_ORIGINS` | gateway | `http://localhost:3000,http://localhost:4200,http://localhost:5173` |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | auth | not set → no admin account is created |

All services that validate JWTs must share the **same** `JWT_SECRET`.

## Roles and authorization

| Role | How it is obtained | Allowed |
|---|---|---|
| `INSTITUTION` | `POST /api/auth/register` (always this role) | create / read / update applications and certificates |
| `ADMIN` | seeded from `ADMIN_EMAIL` / `ADMIN_PASSWORD` | everything above **plus** DELETE |
| *(no token)* | – | register, login, `GET /api/verify/{id}`, `GET /api/certificates/{id}`, Swagger |

Authorization is enforced twice: at the gateway and again inside application-service
and certificate-service (defence in depth). The JWT `role` claim is mapped to
`ROLE_<role>` by a `JwtAuthenticationConverter` in each of those services.

## REST API

| Method | Path | Success | Notes |
|---|---|---|---|
| POST | `/api/auth/register` | 201 | creates an INSTITUTION |
| POST | `/api/auth/login` | 200 | returns `{token, email, role}` |
| POST | `/api/applications` | **201** + `Location` | generates the certificate |
| GET | `/api/applications?status=&institutionName=` | 200 | optional filters |
| GET | `/api/applications/{id}` | 200 / 404 | |
| GET | `/api/applications/{id}/history` | 200 | status audit trail |
| PUT | `/api/applications/{id}` | 200 | also updates the linked certificate |
| DELETE | `/api/applications/{id}` | 204 | ADMIN; revokes the linked certificate first |
| POST | `/api/certificates` | **201** + `Location` | query params: holderName, institutionName, courseName |
| GET | `/api/certificates/{certificateId}` | 200 / 404 | public |
| GET | `/api/certificates?status=&institutionName=` | 200 | authenticated |
| PUT | `/api/certificates/{certificateId}` | 200 | partial update; hash recalculated; `status` = VALID/REVOKED |
| DELETE | `/api/certificates/{certificateId}` | 204 | ADMIN |
| GET | `/api/verify/{certificateId}` | 200 / 404 / 503 | public |

All errors share one JSON shape:
```json
{ "timestamp": "...", "status": 404, "error": "Not Found",
  "message": "Application not found with id 99", "path": "/api/applications/99" }
```
Validation errors add a `details` array. Downstream failures are reported as
**503** (service down / timeout) or **502** (service returned an error) instead of being hidden as 404.

## Demo script (curl, through the gateway)

```bash
# 1. register + login
curl -X POST localhost:8080/api/auth/register -H "Content-Type: application/json" \
  -d '{"institutionName":"ABC University","email":"abc@uni.edu","password":"secret123"}'
TOKEN=$(curl -s -X POST localhost:8080/api/auth/login -H "Content-Type: application/json" \
  -d '{"email":"abc@uni.edu","password":"secret123"}' | sed -E 's/.*"token":"([^"]+)".*/\1/')

# 2. create an application (201) -> certificate is generated
curl -i -X POST localhost:8080/api/applications -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"applicantName":"Ravi Kumar","institutionName":"ABC University","courseName":"B.Tech CSE"}'

# 3. verify it (public, no token)
curl localhost:8080/api/verify/<certificateId>

# 4. update (PUT)
curl -X PUT localhost:8080/api/applications/1 -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"applicantName":"Ravi K","institutionName":"ABC University","courseName":"B.Tech CSE"}'

# 5. role check: INSTITUTION token on DELETE -> 403; ADMIN token -> 204
curl -i -X DELETE localhost:8080/api/applications/1 -H "Authorization: Bearer $TOKEN"
```

## Design notes

- **Data ownership:** each service owns its database. The application stores the
  certificate ID as a plain string (no cross-database foreign key) – intentional.
- **Entity relationship:** `CertificateApplication` 1 ── * `ApplicationStatusHistory`
  (inside application-service).
- **Transactions:** `ApplicationService.create()` is deliberately *not* one big
  transaction because it calls another service; failure leaves the application as
  `FAILED` with a history row. Reads use `@Transactional(readOnly = true)`.
- **Known limitation:** a SHA-256 hash proves the data was not changed relative to
  the stored hash, not who issued it. A production design would add a digital signature.
- **Not implemented:** circuit breaker / retry (Resilience4j), config server,
  DB migrations (Flyway), per-institution data ownership checks.

See `docs/TEAM_CONTRIBUTIONS.md` for the team workflow.
