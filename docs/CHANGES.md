# Changes made after the Review 1 gap analysis

## REST API (rubric 2)
- application-service: added PUT `/{id}`, DELETE `/{id}`, GET `/{id}/history`, list filters; POST now returns 201 + Location
- certificate-service: added PUT, DELETE, authenticated list with filters; POST now returns 201 + Location
- certificate-service: partial-update DTO with validation (`@Valid`)
- Global exception handlers (consistent JSON error body; 400/404/409/502/503) in application, certificate, auth
- `RuntimeException("not found")` replaced by `ResourceNotFoundException` (404)

## Security (rubric 3)
- JWT `role` claim mapped to `ROLE_*` (JwtAuthenticationConverter) in gateway, application, certificate
- Role rules: INSTITUTION/ADMIN for create/read/update, ADMIN only for DELETE (gateway + services)
- CORS configured at the gateway (origins from `CORS_ALLOWED_ORIGINS`)
- Certificate list endpoint is no longer public (only `GET /api/certificates/{id}` is)
- ADMIN account seeded only from `ADMIN_EMAIL` / `ADMIN_PASSWORD`
- DB username/password now overridable via `DB_USERNAME` / `DB_PASSWORD`

## Database (rubric 4)
- New entity `ApplicationStatusHistory` (many-to-one -> `CertificateApplication`, one-to-many back)
- Derived query methods (status / institution filters, `existsByCertificateId`)
- Transaction handling: `create()` no longer wraps a remote call in a local transaction; failures are recorded as FAILED
- `@Transactional` / `readOnly` on service methods; certificate IDs checked for uniqueness

## Microservices (rubric 1)
- Verification service now returns 404 only for a real "not found"; 503 when Certificate Service is down; 502 otherwise
- Feign connect/read timeouts in application + verification service

## Documentation / team (rubric 5)
- Root README, `.env.example`, `.gitignore`, `docs/TEAM_CONTRIBUTIONS.md` (template to fill with real data)
