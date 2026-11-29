locals {
  services = [
    "api-gateway",
    "application-service",
    "auth-service",
    "certificate-service",
    "verification-service",
    "eureka-server"
  ]
  prefix = "${var.project_name}-${var.environment}"
}

resource "aws_ecr_repository" "services" {
  for_each             = toset(local.services)
  name                 = "${local.prefix}/${each.value}"
  image_tag_mutability = "IMMUTABLE"
  image_scanning_configuration {
    scan_on_push = true
  }
  encryption_configuration {
    encryption_type = "AES256"
  }
}

resource "aws_ecs_cluster" "main" {
  name = "${local.prefix}-cluster"
  setting {
    name  = "containerInsights"
    value = "enabled"
  }
}

output "ecs_cluster_name" {
  value = aws_ecs_cluster.main.name
}
output "ecr_repository_urls" {
  value = { for name, repo in aws_ecr_repository.services : name => repo.repository_url }
}
