# PS028 – Rubric Gap Analysis (based on supplied Review 1, Review 2 and Review 3 images)

## Review 1 – Architecture, Design & Initial Implementation

| Rubric item | Found in source archive | Gap / action |
|---|---|---|
| Microservices design and Eureka discovery | Eureka, API Gateway, Auth, Application, Certificate and Verification modules exist; Eureka clients and `lb://` routes are configured | Verify all services register at runtime; Docker Eureka hostname is configured for container networking |
| REST API and HTTP methods | Controllers provide application, certificate, auth and verification endpoints | Run positive and negative API checks; see README and smoke test |
| Security implementation | JWT issuance/validation, BCrypt and role-based rules exist | Replace development secret, use HTTPS and secret manager in deployment |
| Database integration and CRUD | PostgreSQL/JPA entities and repositories exist; separate DBs are configured | Run against clean databases and verify persistence and failure paths |
| Team coordination and code management | Team contribution and changes documents are included | Team must fill in actual names, commits, branches and evidence; do not fabricate contributions |

## Review 2 – Advanced Implementation, Integration & Testing

| Rubric item | Found in source archive | Gap / action |
|---|---|---|
| Microservice implementation, discovery and configuration | Six modules with Eureka registration and Feign clients | Validate startup/registration and service-to-service calls |
| JWT authentication and security | JWT, BCrypt, authorization roles and protected APIs | Test expired, malformed and insufficient-role tokens in a running environment |
| API Gateway and service integration | Gateway routes to services using Eureka load-balancing; Feign calls connect Application→Certificate and Verification→Certificate | Run integration flow and inspect downstream error responses |
| Testing, validation and demonstration | Existing tests are mainly Spring context-load smoke tests; not comprehensive business unit/contract/E2E tests | Add service-level unit tests and run API smoke test; comprehensive coverage remains a team validation task |
| Review 1 assigned tasks | Architecture and service implementation are present | Attach actual Review 1 task allocation and commit evidence; this cannot be inferred from source code |

## Review 3 – Complete Implementation, Deployment & Demonstration

| Rubric item | Found in source archive | Gap / action |
|---|---|---|
| Complete end-to-end project | Core application→certificate issue→public verification workflow is implemented | Demonstrate using a fresh database and record evidence |
| New feature development and integration | Application status history, certificate updates/revocation and public verification are present | Demonstrate these workflows |
| Code quality, testing and validation | Validation, shared error responses and exception handling are present | Expand unit/integration/contract tests; check coverage and static analysis |
| Cloud deployment and infrastructure | Docker/Compose and an AWS Terraform starter are now included | Terraform starter provisions ECR and ECS cluster only; ECS services, RDS, ALB/TLS, secrets and public URL still need account-specific setup. No cloud deployment is claimed |

## Important integrity note

The supplied rubric images describe the expected outcomes, not proof that those outcomes have been achieved. The archive includes implementation and deployment scaffolding, but runtime success, test coverage, Git contributions, and an accessible cloud URL must be demonstrated by running the project and capturing evidence.
