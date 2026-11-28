# ============================================================
# Security Groups: Tiered Defense-in-Depth Architecture
# ============================================================

# 1. Application Load Balancer Security Group (Public Edge)
resource "aws_security_group" "alb" {
  name        = "${var.project_name}-alb-sg"
  description = "Allows incoming public HTTP/HTTPS traffic to Load Balancer"
  vpc_id      = aws_vpc.main.id

  ingress {
    description = "HTTP Public Ingress"
    from_port   = 80
    to_port     = 80
    protocol    = "tcp"
    cidr_blocks = ["0.0.0.0/0"]
  }

  ingress {
    description = "HTTPS Public Ingress"
    from_port   = 433
    to_port     = 433
    protocol    = "tcp"
    cidr_blocks = ["0.0.0.0/0"]
  }

  egress {
    description = "Outbound to private subnet services"
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }

  tags = {
    Name = "${var.project_name}-alb-sg"
  }
}

# 2. ECS Microservices Security Group (Private App Tier)
resource "aws_security_group" "ecs_tasks" {
  name        = "${var.project_name}-ecs-tasks-sg"
  description = "Controls ingress to containerized microservices"
  vpc_id      = aws_vpc.main.id

  # Ingress from ALB to API Gateway (:8080)
  ingress {
    description     = "Ingress from ALB to Spring Cloud Gateway"
    from_port       = 8080
    to_port         = 8080
    protocol        = "tcp"
    security_groups = [aws_security_group.alb.id]
  }

  # Ingress from ALB to React Frontend (:80)
  ingress {
    description     = "Ingress from ALB to React Frontend SPA"
    from_port       = 80
    to_port         = 80
    protocol        = "tcp"
    security_groups = [aws_security_group.alb.id]
  }

  # Intra-cluster service-to-service communication
  # Allows microservices to communicate with Eureka (:8761), Gateway (:8080), Auth (:8081), Book (:8082), Borrow (:8083), Fine (:8084)
  ingress {
    description = "Intra-cluster microservice mesh discovery and REST RPCs"
    from_port   = 8000
    to_port     = 8999
    protocol    = "tcp"
    self        = true
  }

  egress {
    description = "Outbound internet access for container registry and dependency retrieval"
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }

  tags = {
    Name = "${var.project_name}-ecs-tasks-sg"
  }
}

# 3. Amazon RDS Database Security Group (Isolated Tier)
resource "aws_security_group" "rds" {
  name        = "${var.project_name}-rds-sg"
  description = "Guards MySQL RDS instance; permits access ONLY from ECS containers"
  vpc_id      = aws_vpc.main.id

  ingress {
    description     = "MySQL port 3306 restricted strictly to ECS application tasks"
    from_port       = 3306
    to_port         = 3306
    protocol        = "tcp"
    security_groups = [aws_security_group.ecs_tasks.id]
  }

  egress {
    description = "Outbound access restricted"
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }

  tags = {
    Name = "${var.project_name}-rds-sg"
  }
}
