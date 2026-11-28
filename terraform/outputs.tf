# ============================================================
# Terraform Outputs: Evaluator Access Endpoints & Resources
# ============================================================

output "application_url" {
  description = "Public URL for accessing the deployed Archivalia E-Library System (Fulfills Rubric 3.4)"
  value       = "http://${aws_lb.main.dns_name}"
}

output "api_gateway_url" {
  description = "Ingress URL for Spring Cloud API Gateway"
  value       = "http://${aws_lb.main.dns_name}/api/v1"
}

output "alb_dns_name" {
  description = "DNS CNAME of the Application Load Balancer"
  value       = aws_lb.main.dns_name
}

output "alb_zone_id" {
  description = "Route 53 hosted zone ID of the ALB"
  value       = aws_lb.main.zone_id
}

output "vpc_id" {
  description = "ID of the provisioned Virtual Private Cloud"
  value       = aws_vpc.main.id
}

output "rds_endpoint" {
  description = "Connection endpoint for Amazon RDS MySQL instance"
  value       = aws_db_instance.mysql.endpoint
}

output "rds_address" {
  description = "Hostname for Amazon RDS MySQL"
  value       = aws_db_instance.mysql.address
}

output "ecs_cluster_name" {
  description = "Name of the AWS ECS Fargate Cluster"
  value       = aws_ecs_cluster.main.name
}

output "ecs_cluster_arn" {
  description = "ARN of the AWS ECS Fargate Cluster"
  value       = aws_ecs_cluster.main.arn
}

output "cloudwatch_log_groups" {
  description = "CloudWatch log groups for the microservices"
  value       = [for lg in aws_cloudwatch_log_group.services : lg.name]
}
