# ECR Repository
resource "aws_ecr_repository" "api" {
  name                 = var.ecr_repo_name
  image_tag_mutability = "MUTABLE"

  image_scanning_configuration { scan_on_push = true }

  tags = {
    Project = var.project_name
  }
}

output "ecr_repo_url" {
  description = "ECR repository URL"
  value       = aws_ecr_repository.api.repository_url
}
