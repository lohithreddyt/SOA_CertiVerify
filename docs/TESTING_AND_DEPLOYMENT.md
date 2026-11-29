# Testing and deployment checklist

## Local prerequisites
- Java 17 and Maven 3.9+
- Docker Desktop with Docker Compose
- Ports 5432, 8080, 8081–8084 and 8761 available

## Start with Docker Compose
1. Copy `.env.example` to `.env`.
2. Replace the sample passwords and JWT secret with private values.
3. From the repository root run `docker compose up --build -d`.
4. Open `http://localhost:8761` and confirm all six applications appear in the Eureka registry.
5. Run `bash deployment/smoke-test.sh`.
6. Check `docker compose ps` and `docker compose logs -f <service-name>` if a service is unhealthy.

## Verify the main workflows
- Register an institution and log in; verify a JWT is returned.
- Submit an application with a valid bearer token.
- Confirm the application response contains a certificate ID and the certificate exists.
- Call the public verification endpoint without a token.
- Update the application/certificate and verify the hash is recalculated.
- Revoke a certificate and confirm verification returns `verified=false`.
- Try a missing ID, invalid body, malformed token, expired token and unauthorized role.
- Stop Certificate Service temporarily and confirm the dependent service reports a downstream availability error.

## Maven tests
Run `mvn test` inside each module. Existing default tests verify Spring context startup; they do not by themselves prove full business logic, security, contract or end-to-end coverage. Add and execute dedicated tests for each workflow before claiming the 10-mark testing criterion.

## Cloud deployment
The Dockerfiles are multi-stage builds. GitHub Actions runs Maven verification for each service. Terraform creates an ECR repository for each service and an ECS cluster; it is a foundation, not a complete production deployment. Complete ECS task/service definitions, VPC/subnets/security groups, RDS, ALB, TLS, health checks, autoscaling and Secrets Manager values for the target AWS account. Record the actual public URL only after a successful deployment.
