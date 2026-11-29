variable "aws_region" {
  description = "AWS region for the CertiVerify environment"
  type        = string
  default     = "ap-south-1"
}
variable "project_name" {
  description = "Resource name prefix"
  type        = string
  default     = "certiverify"
}
variable "environment" {
  description = "Deployment environment"
  type        = string
  default     = "dev"
}
