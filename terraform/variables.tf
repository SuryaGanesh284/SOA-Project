variable "aws_region" {
  description = "AWS deployment region"
  type        = string
  default     = "ap-south-1"
}

variable "environment" {
  description = "Target deployment environment (dev, staging, prod)"
  type        = string
  default     = "production"
}

variable "project_name" {
  description = "Prefix identifier for all infrastructure components"
  type        = string
  default     = "archivalia-elibrary"
}

variable "vpc_cidr" {
  description = "CIDR block for the AWS Virtual Private Cloud"
  type        = string
  default     = "10.0.0.0/16"
}

variable "availability_zones" {
  description = "Availability zones for multi-AZ fault tolerance"
  type        = list(string)
  default     = ["ap-south-1a", "ap-south-1b"]
}

variable "public_subnet_cidrs" {
  description = "CIDR blocks for public subnets (ALB & NAT Gateway)"
  type        = list(string)
  default     = ["10.0.1.0/24", "10.0.2.0/24"]
}

variable "private_subnet_cidrs" {
  description = "CIDR blocks for private application subnets (ECS Microservices)"
  type        = list(string)
  default     = ["10.0.10.0/24", "10.0.11.0/24"]
}

variable "database_subnet_cidrs" {
  description = "CIDR blocks for private database subnets (Amazon RDS MySQL)"
  type        = list(string)
  default     = ["10.0.20.0/24", "10.0.21.0/24"]
}

variable "db_name" {
  description = "Default database schema name on MySQL RDS"
  type        = string
  default     = "elibrary_auth"
}

variable "db_username" {
  description = "Master administrative username for Amazon RDS MySQL"
  type        = string
  default     = "archivalia_admin"
}

variable "db_password" {
  description = "Master administrative password for Amazon RDS MySQL"
  type        = string
  sensitive   = true
  default     = "ArchivaliaSecure2026!Pass"
}

variable "db_instance_class" {
  description = "Amazon RDS instance compute size"
  type        = string
  default     = "db.t3.micro"
}

variable "container_image_tag" {
  description = "Container image tag version"
  type        = string
  default     = "latest"
}

variable "ecr_repository_url" {
  description = "Base URI or registry path for container images"
  type        = string
  default     = "archivalia"
}

variable "jwt_secret" {
  description = "HMAC-SHA256 signing secret for Auth Service and Gateway validation"
  type        = string
  sensitive   = true
  default     = "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970"
}
