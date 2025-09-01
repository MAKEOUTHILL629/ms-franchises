# CloudWatch Log Group
resource "aws_cloudwatch_log_group" "ecs" {
  name              = "/ecs/${var.project_name}-api"
  retention_in_days = 7

  tags = {
    Project = var.project_name
  }
}

output "log_group_name" {
  description = "CloudWatch Logs group for ECS"
  value       = aws_cloudwatch_log_group.ecs.name
}
