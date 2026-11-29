# AWS infrastructure as code (starter)

This folder contains a reusable Terraform baseline for the AWS deployment layer.
It provisions an ECR repository per microservice and an ECS cluster. It does not
claim to deploy the application or create a public URL by itself. ECS task
definitions, service networking, RDS, ALB listeners, secrets, and TLS must be
configured for the target AWS account before a production deployment.

## Run

```bash
cd terraform
terraform init
terraform validate
terraform plan
```

Do not commit state files or real credentials. Use an S3 remote backend with
locking for team use. Store JWT and database credentials in AWS Secrets Manager.
