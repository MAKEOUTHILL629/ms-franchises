variable "aws_region" {
  description = "AWS region us-east-1"
  type        = string
  default     = "us-east-1"
}

variable "vpc_cidr" {
  description = "VPC CIDR block"
  type        = string
  default     = "10.0.0.0/16"
}

variable "public_subnet_cidrs" {
  description = "Public subnets CIDRs"
  type        = list(string)
  default     = ["10.0.10.0/24", "10.0.11.0/24"]
}

variable "private_subnet_cidrs" {
  description = "Private subnets CIDRs"
  type        = list(string)
  default     = ["10.0.20.0/24", "10.0.21.0/24"]
}

variable "project_name" {
  description = "Proyecto / prefijo de nombres"
  type        = string
  default     = "franchise"
}

variable "ecr_repo_name" {
  description = "ECR repository name"
  type        = string
  default     = "franchise-api"
}

variable "image_tag" {
  description = "Docker image tag to deploy from ECR"
  type        = string
  default     = "dev"
}

variable "container_port" {
  description = "Container port exposed by the app"
  type        = number
  default     = 8080
}

variable "task_cpu" {
  description = "Fargate task CPU units (e.g., 256, 512, 1024)"
  type        = number
  default     = 512
}

variable "task_memory" {
  description = "Fargate task memory (MiB)"
  type        = number
  default     = 1024
}

variable "desired_count" {
  description = "Number of ECS tasks"
  type        = number
  default     = 2
}

variable "spring_data_mongodb_uri" {
  description = "MongoDB connection URI (set after DocumentDB is created)"
  type        = string
  default     = "mongodb://admin:password123@localhost:27017/franchise_db?authSource=admin"
}

variable "docdb_username" {
  description = "DocumentDB username"
  type        = string
  default     = "franchiseUser"
}

variable "docdb_password" {
  description = "DocumentDB password (use SSM/Secrets in prod)"
  type        = string
  default     = "YourSecurePassword123!"
  sensitive   = true
}

variable "docdb_instance_class" {
  description = "DocumentDB instance class"
  type        = string
  default     = "db.t3.medium"
}

variable "mongo_db_name" {
  description = "Name de la base de datos Mongo/DocumentDB"
  type        = string
  default     = "franchise_db"
}


