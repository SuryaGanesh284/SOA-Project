# ============================================================
# AWS ECS Fargate Cluster, CloudWatch Logs & Service Discovery
# ============================================================

resource "aws_ecs_cluster" "main" {
  name = "${var.project_name}-ecs-cluster"

  setting {
    name  = "containerInsights"
    value = "enabled"
  }
}

# ------------------------------------------------------------
# CloudWatch Log Groups
# ------------------------------------------------------------
locals {
  services = [
    "eureka-server",
    "auth-service",
    "book-service",
    "borrow-service",
    "fine-service",
    "api-gateway",
    "frontend"
  ]
}

resource "aws_cloudwatch_log_group" "services" {
  for_each          = toset(locals.services)
  name              = "/ecs/${var.project_name}/${each.key}"
  retention_in_days = 7
}

# ------------------------------------------------------------
# AWS Cloud Map Service Discovery (Private DNS Namespace)
# ------------------------------------------------------------
resource "aws_service_discovery_private_dns_namespace" "internal" {
  name        = "archivalia.local"
  description = "Internal service discovery namespace for Archivalia microservices"
  vpc         = aws_vpc.main.id
}

resource "aws_service_discovery_service" "discovery" {
  for_each = toset(locals.services)
  name     = each.key

  dns_config {
    namespace_id = aws_service_discovery_private_dns_namespace.internal.id

    dns_records {
      ttl  = 10
      type = "A"
    }

    routing_policy = "MULTIVALUE"
  }

  health_check_custom_config {
    failure_threshold = 1
  }
}

# ============================================================
# Task Definitions & ECS Fargate Services
# ============================================================

# 1. Netflix Eureka Server Task & Service (:8761)
resource "aws_ecs_task_definition" "eureka_server" {
  family                   = "${var.project_name}-eureka-server"
  network_mode             = "awsvpc"
  requires_compatibilities = ["FARGATE"]
  cpu                      = "256"
  memory                   = "512"
  execution_role_arn       = aws_iam_role.ecs_execution_role.arn
  task_role_arn            = aws_iam_role.ecs_task_role.arn

  container_definitions = jsonencode([
    {
      name      = "eureka-server"
      image     = "${var.ecr_repository_url}/eureka-server:${var.container_image_tag}"
      essential = true
      portMappings = [
        {
          containerPort = 8761
          hostPort      = 8761
          protocol      = "tcp"
        }
      ]
      environment = [
        { name = "SERVER_PORT", value = "8761" },
        { name = "EUREKA_CLIENT_REGISTER_WITH_EUREKA", value = "false" },
        { name = "EUREKA_CLIENT_FETCH_REGISTRY", value = "false" }
      ]
      logConfiguration = {
        logDriver = "awslogs"
        options = {
          "awslogs-group"         = aws_cloudwatch_log_group.services["eureka-server"].name
          "awslogs-region"        = var.aws_region
          "awslogs-stream-prefix" = "eureka"
        }
      }
    }
  ])
}

resource "aws_ecs_service" "eureka_server" {
  name            = "${var.project_name}-eureka-server"
  cluster         = aws_ecs_cluster.main.id
  task_definition = aws_ecs_task_definition.eureka_server.arn
  desired_count   = 1
  launch_type     = "FARGATE"

  network_configuration {
    subnets          = aws_subnet.private[*].id
    security_groups  = [aws_security_group.ecs_tasks.id]
    assign_public_ip = false
  }

  service_registries {
    registry_arn = aws_service_discovery_service.discovery["eureka-server"].arn
  }
}

# 2. Auth Service Task & Service (:8081)
resource "aws_ecs_task_definition" "auth_service" {
  family                   = "${var.project_name}-auth-service"
  network_mode             = "awsvpc"
  requires_compatibilities = ["FARGATE"]
  cpu                      = "256"
  memory                   = "512"
  execution_role_arn       = aws_iam_role.ecs_execution_role.arn
  task_role_arn            = aws_iam_role.ecs_task_role.arn

  container_definitions = jsonencode([
    {
      name      = "auth-service"
      image     = "${var.ecr_repository_url}/auth-service:${var.container_image_tag}"
      essential = true
      portMappings = [
        {
          containerPort = 8081
          hostPort      = 8081
          protocol      = "tcp"
        }
      ]
      environment = [
        { name = "SERVER_PORT", value = "8081" },
        { name = "SPRING_PROFILES_ACTIVE", value = "mysql" },
        { name = "SPRING_DATASOURCE_URL", value = "jdbc:mysql://${aws_db_instance.mysql.endpoint}/${var.db_name}?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC" },
        { name = "SPRING_DATASOURCE_USERNAME", value = var.db_username },
        { name = "SPRING_DATASOURCE_PASSWORD", value = var.db_password },
        { name = "EUREKA_CLIENT_SERVICEURL_DEFAULTZONE", value = "http://eureka-server.archivalia.local:8761/eureka/" },
        { name = "JWT_SECRET", value = var.jwt_secret }
      ]
      logConfiguration = {
        logDriver = "awslogs"
        options = {
          "awslogs-group"         = aws_cloudwatch_log_group.services["auth-service"].name
          "awslogs-region"        = var.aws_region
          "awslogs-stream-prefix" = "auth"
        }
      }
    }
  ])
}

resource "aws_ecs_service" "auth_service" {
  name            = "${var.project_name}-auth-service"
  cluster         = aws_ecs_cluster.main.id
  task_definition = aws_ecs_task_definition.auth_service.arn
  desired_count   = 1
  launch_type     = "FARGATE"

  network_configuration {
    subnets          = aws_subnet.private[*].id
    security_groups  = [aws_security_group.ecs_tasks.id]
    assign_public_ip = false
  }

  service_registries {
    registry_arn = aws_service_discovery_service.discovery["auth-service"].arn
  }

  depends_on = [aws_ecs_service.eureka_server, aws_db_instance.mysql]
}

# 3. Book Service Task & Service (:8082)
resource "aws_ecs_task_definition" "book_service" {
  family                   = "${var.project_name}-book-service"
  network_mode             = "awsvpc"
  requires_compatibilities = ["FARGATE"]
  cpu                      = "256"
  memory                   = "512"
  execution_role_arn       = aws_iam_role.ecs_execution_role.arn
  task_role_arn            = aws_iam_role.ecs_task_role.arn

  container_definitions = jsonencode([
    {
      name      = "book-service"
      image     = "${var.ecr_repository_url}/book-service:${var.container_image_tag}"
      essential = true
      portMappings = [
        {
          containerPort = 8082
          hostPort      = 8082
          protocol      = "tcp"
        }
      ]
      environment = [
        { name = "SERVER_PORT", value = "8082" },
        { name = "SPRING_PROFILES_ACTIVE", value = "mysql" },
        { name = "SPRING_DATASOURCE_URL", value = "jdbc:mysql://${aws_db_instance.mysql.endpoint}/elibrary_book?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC" },
        { name = "SPRING_DATASOURCE_USERNAME", value = var.db_username },
        { name = "SPRING_DATASOURCE_PASSWORD", value = var.db_password },
        { name = "EUREKA_CLIENT_SERVICEURL_DEFAULTZONE", value = "http://eureka-server.archivalia.local:8761/eureka/" }
      ]
      logConfiguration = {
        logDriver = "awslogs"
        options = {
          "awslogs-group"         = aws_cloudwatch_log_group.services["book-service"].name
          "awslogs-region"        = var.aws_region
          "awslogs-stream-prefix" = "book"
        }
      }
    }
  ])
}

resource "aws_ecs_service" "book_service" {
  name            = "${var.project_name}-book-service"
  cluster         = aws_ecs_cluster.main.id
  task_definition = aws_ecs_task_definition.book_service.arn
  desired_count   = 1
  launch_type     = "FARGATE"

  network_configuration {
    subnets          = aws_subnet.private[*].id
    security_groups  = [aws_security_group.ecs_tasks.id]
    assign_public_ip = false
  }

  service_registries {
    registry_arn = aws_service_discovery_service.discovery["book-service"].arn
  }

  depends_on = [aws_ecs_service.eureka_server, aws_db_instance.mysql]
}

# 4. Borrow Service Task & Service (:8083)
resource "aws_ecs_task_definition" "borrow_service" {
  family                   = "${var.project_name}-borrow-service"
  network_mode             = "awsvpc"
  requires_compatibilities = ["FARGATE"]
  cpu                      = "256"
  memory                   = "512"
  execution_role_arn       = aws_iam_role.ecs_execution_role.arn
  task_role_arn            = aws_iam_role.ecs_task_role.arn

  container_definitions = jsonencode([
    {
      name      = "borrow-service"
      image     = "${var.ecr_repository_url}/borrow-service:${var.container_image_tag}"
      essential = true
      portMappings = [
        {
          containerPort = 8083
          hostPort      = 8083
          protocol      = "tcp"
        }
      ]
      environment = [
        { name = "SERVER_PORT", value = "8083" },
        { name = "SPRING_PROFILES_ACTIVE", value = "mysql" },
        { name = "SPRING_DATASOURCE_URL", value = "jdbc:mysql://${aws_db_instance.mysql.endpoint}/elibrary_borrow?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC" },
        { name = "SPRING_DATASOURCE_USERNAME", value = var.db_username },
        { name = "SPRING_DATASOURCE_PASSWORD", value = var.db_password },
        { name = "EUREKA_CLIENT_SERVICEURL_DEFAULTZONE", value = "http://eureka-server.archivalia.local:8761/eureka/" }
      ]
      logConfiguration = {
        logDriver = "awslogs"
        options = {
          "awslogs-group"         = aws_cloudwatch_log_group.services["borrow-service"].name
          "awslogs-region"        = var.aws_region
          "awslogs-stream-prefix" = "borrow"
        }
      }
    }
  ])
}

resource "aws_ecs_service" "borrow_service" {
  name            = "${var.project_name}-borrow-service"
  cluster         = aws_ecs_cluster.main.id
  task_definition = aws_ecs_task_definition.borrow_service.arn
  desired_count   = 1
  launch_type     = "FARGATE"

  network_configuration {
    subnets          = aws_subnet.private[*].id
    security_groups  = [aws_security_group.ecs_tasks.id]
    assign_public_ip = false
  }

  service_registries {
    registry_arn = aws_service_discovery_service.discovery["borrow-service"].arn
  }

  depends_on = [aws_ecs_service.eureka_server, aws_db_instance.mysql]
}

# 5. Fine Service Task & Service (:8084)
resource "aws_ecs_task_definition" "fine_service" {
  family                   = "${var.project_name}-fine-service"
  network_mode             = "awsvpc"
  requires_compatibilities = ["FARGATE"]
  cpu                      = "256"
  memory                   = "512"
  execution_role_arn       = aws_iam_role.ecs_execution_role.arn
  task_role_arn            = aws_iam_role.ecs_task_role.arn

  container_definitions = jsonencode([
    {
      name      = "fine-service"
      image     = "${var.ecr_repository_url}/fine-service:${var.container_image_tag}"
      essential = true
      portMappings = [
        {
          containerPort = 8084
          hostPort      = 8084
          protocol      = "tcp"
        }
      ]
      environment = [
        { name = "SERVER_PORT", value = "8084" },
        { name = "SPRING_PROFILES_ACTIVE", value = "mysql" },
        { name = "SPRING_DATASOURCE_URL", value = "jdbc:mysql://${aws_db_instance.mysql.endpoint}/elibrary_fine?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC" },
        { name = "SPRING_DATASOURCE_USERNAME", value = var.db_username },
        { name = "SPRING_DATASOURCE_PASSWORD", value = var.db_password },
        { name = "EUREKA_CLIENT_SERVICEURL_DEFAULTZONE", value = "http://eureka-server.archivalia.local:8761/eureka/" }
      ]
      logConfiguration = {
        logDriver = "awslogs"
        options = {
          "awslogs-group"         = aws_cloudwatch_log_group.services["fine-service"].name
          "awslogs-region"        = var.aws_region
          "awslogs-stream-prefix" = "fine"
        }
      }
    }
  ])
}

resource "aws_ecs_service" "fine_service" {
  name            = "${var.project_name}-fine-service"
  cluster         = aws_ecs_cluster.main.id
  task_definition = aws_ecs_task_definition.fine_service.arn
  desired_count   = 1
  launch_type     = "FARGATE"

  network_configuration {
    subnets          = aws_subnet.private[*].id
    security_groups  = [aws_security_group.ecs_tasks.id]
    assign_public_ip = false
  }

  service_registries {
    registry_arn = aws_service_discovery_service.discovery["fine-service"].arn
  }

  depends_on = [aws_ecs_service.eureka_server, aws_db_instance.mysql]
}

# 6. API Gateway Task & Service (:8080)
resource "aws_ecs_task_definition" "api_gateway" {
  family                   = "${var.project_name}-api-gateway"
  network_mode             = "awsvpc"
  requires_compatibilities = ["FARGATE"]
  cpu                      = "512"
  memory                   = "1024"
  execution_role_arn       = aws_iam_role.ecs_execution_role.arn
  task_role_arn            = aws_iam_role.ecs_task_role.arn

  container_definitions = jsonencode([
    {
      name      = "api-gateway"
      image     = "${var.ecr_repository_url}/api-gateway:${var.container_image_tag}"
      essential = true
      portMappings = [
        {
          containerPort = 8080
          hostPort      = 8080
          protocol      = "tcp"
        }
      ]
      environment = [
        { name = "SERVER_PORT", value = "8080" },
        { name = "EUREKA_CLIENT_SERVICEURL_DEFAULTZONE", value = "http://eureka-server.archivalia.local:8761/eureka/" },
        { name = "JWT_SECRET", value = var.jwt_secret }
      ]
      logConfiguration = {
        logDriver = "awslogs"
        options = {
          "awslogs-group"         = aws_cloudwatch_log_group.services["api-gateway"].name
          "awslogs-region"        = var.aws_region
          "awslogs-stream-prefix" = "gateway"
        }
      }
    }
  ])
}

resource "aws_ecs_service" "api_gateway" {
  name            = "${var.project_name}-api-gateway"
  cluster         = aws_ecs_cluster.main.id
  task_definition = aws_ecs_task_definition.api_gateway.arn
  desired_count   = 1
  launch_type     = "FARGATE"

  network_configuration {
    subnets          = aws_subnet.private[*].id
    security_groups  = [aws_security_group.ecs_tasks.id]
    assign_public_ip = false
  }

  load_balancer {
    target_group_arn = aws_lb_target_group.gateway.arn
    container_name   = "api-gateway"
    container_port   = 8080
  }

  service_registries {
    registry_arn = aws_service_discovery_service.discovery["api-gateway"].arn
  }

  depends_on = [aws_lb_listener.http, aws_ecs_service.eureka_server]
}

# 7. React Frontend Task & Service (:80)
resource "aws_ecs_task_definition" "frontend" {
  family                   = "${var.project_name}-frontend"
  network_mode             = "awsvpc"
  requires_compatibilities = ["FARGATE"]
  cpu                      = "256"
  memory                   = "512"
  execution_role_arn       = aws_iam_role.ecs_execution_role.arn
  task_role_arn            = aws_iam_role.ecs_task_role.arn

  container_definitions = jsonencode([
    {
      name      = "frontend"
      image     = "${var.ecr_repository_url}/frontend:${var.container_image_tag}"
      essential = true
      portMappings = [
        {
          containerPort = 80
          hostPort      = 80
          protocol      = "tcp"
        }
      ]
      environment = [
        { name = "VITE_API_URL", value = "/api" }
      ]
      logConfiguration = {
        logDriver = "awslogs"
        options = {
          "awslogs-group"         = aws_cloudwatch_log_group.services["frontend"].name
          "awslogs-region"        = var.aws_region
          "awslogs-stream-prefix" = "frontend"
        }
      }
    }
  ])
}

resource "aws_ecs_service" "frontend" {
  name            = "${var.project_name}-frontend"
  cluster         = aws_ecs_cluster.main.id
  task_definition = aws_ecs_task_definition.frontend.arn
  desired_count   = 1
  launch_type     = "FARGATE"

  network_configuration {
    subnets          = aws_subnet.private[*].id
    security_groups  = [aws_security_group.ecs_tasks.id]
    assign_public_ip = false
  }

  load_balancer {
    target_group_arn = aws_lb_target_group.frontend.arn
    container_name   = "frontend"
    container_port   = 80
  }

  service_registries {
    registry_arn = aws_service_discovery_service.discovery["frontend"].arn
  }

  depends_on = [aws_lb_listener.http]
}
