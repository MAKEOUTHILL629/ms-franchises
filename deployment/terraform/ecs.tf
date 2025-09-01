# ECS Cluster
resource "aws_ecs_cluster" "this" {
  name = "${var.project_name}-cluster"
  tags = { Project = var.project_name }
}

# Task Definition (Fargate)
resource "aws_ecs_task_definition" "api" {
  family                   = "${var.project_name}-task"
  network_mode             = "awsvpc"
  requires_compatibilities = ["FARGATE"]
  cpu                      = var.task_cpu
  memory                   = var.task_memory
  execution_role_arn       = aws_iam_role.ecs_execution.arn
  task_role_arn            = aws_iam_role.ecs_task.arn

  container_definitions = jsonencode([
    {
      name         = "${var.project_name}-api",
      image        = "${aws_ecr_repository.api.repository_url}:${var.image_tag}",
      essential    = true,
      portMappings = [{ containerPort = var.container_port, protocol = "tcp" }],
      logConfiguration = {
        logDriver = "awslogs",
        options = {
          awslogs-group         = aws_cloudwatch_log_group.ecs.name,
          awslogs-region        = var.aws_region,
          awslogs-stream-prefix = "${var.project_name}-api"
        }
      },
      secrets = [
        {
          name      = "SPRING_DATA_MONGODB_URI",
          valueFrom = aws_ssm_parameter.spring_mongo_uri.arn
        }
      ],
      environment = [
        { name = "SPRING_PROFILES_ACTIVE", value = "aws" },
        { name = "JAVA_OPTS", value = "-XX:+UseContainerSupport -XX:MaxRAMPercentage=70 -Djavax.net.ssl.trustStore=rds-truststore.jks -Djavax.net.ssl.trustStorePassword=changeit" }
      ]
    }
  ])

  runtime_platform {
    operating_system_family = "LINUX"
    cpu_architecture        = "X86_64"
  }

  tags = { Project = var.project_name }
}

# ECS Service (Fargate behind ALB)
resource "aws_ecs_service" "api" {
  name                   = "${var.project_name}-service"
  cluster                = aws_ecs_cluster.this.id
  task_definition        = aws_ecs_task_definition.api.arn
  desired_count          = var.desired_count
  launch_type            = "FARGATE"
  enable_execute_command = true

  network_configuration {
    subnets          = [for s in aws_subnet.private : s.id]
    security_groups  = [aws_security_group.ecs.id]
    assign_public_ip = false
  }

  load_balancer {
    target_group_arn = aws_lb_target_group.api.arn
    container_name   = "${var.project_name}-api"
    container_port   = var.container_port
  }

  depends_on = [aws_lb_listener.http]

  tags = { Project = var.project_name }
}
