# Archivalia Enterprise E-Library - Cloud Infrastructure as Code (Terraform)

This directory contains the production-grade **Infrastructure as Code (IaC)** configuration using **Terraform (AWS Provider ~> 5.0)** for the **Archivalia Enterprise Academic E-Library System (PS038)**, fulfilling **Review 3, Rubric 4 (Cloud Deployment and Infrastructure - 10 Marks)**.

---

## Architecture Topology

```
                                  [ INTERNET ]
                                       │
                         [ Route 53 / Custom Domain ]
                                       │
                      [ AWS Application Load Balancer ]
                               (Public Subnets)
                                ┌──────┴──────┐
                       Path: /api/*       Path: /*
                                │             │
                    ┌───────────▼──┐       ┌──▼───────────┐
                    │  API Gateway │       │   Frontend   │
                    │   (Port 8080)│       │  React SPA   │
                    └───────────┬──┘       └──────────────┘
                                │ (Private App Subnets)
         ┌──────────────────────┼──────────────────────┐
         │                      │                      │
  ┌──────▼──────┐        ┌──────▼──────┐        ┌──────▼──────┐
  │ Auth Service│        │ Book Service│        │Borrow Service│
  │ (Port 8081) │        │ (Port 8082) │        │ (Port 8083) │
  └──────┬──────┘        └──────┬──────┘        └──────┬──────┘
         │                      │                      │
         └──────────────┬───────┴──────────────────────┘
                        │
                 ┌──────▼──────┐
                 │ Fine Service│
                 │ (Port 8084) │
                 └──────┬──────┘
                        │
                        ▼ (Database Subnets - Port 3306 Restricted)
               [ Amazon RDS MySQL 8.0 ]
```

---

## Infrastructure Components Provisioned

1. **Networking (`vpc.tf`)**:
   - Custom AWS Virtual Private Cloud (`10.0.0.0/16`).
   - 2 Public Subnets across multi-AZ (`ap-south-1a`, `ap-south-1b`) for the ALB and NAT Gateway.
   - 2 Private Application Subnets for ECS Fargate microservices.
   - 2 Isolated Database Subnets for Amazon RDS MySQL.
   - Internet Gateway, NAT Gateway with Elastic IP, and route table associations.

2. **Security & Perimeter Defense (`security_groups.tf`)**:
   - **ALB Security Group**: Accepts public HTTP (80) and HTTPS (443).
   - **ECS Microservices Security Group**: Accepts traffic *only* from the ALB for edge ports (8080, 80) and allows intra-cluster service discovery communication.
   - **Database Security Group**: Strictly locked down to port 3306 originating *only* from the ECS Tasks security group.

3. **Compute & Containers (`ecs.tf` & `iam.tf`)**:
   - AWS ECS Fargate Cluster (`archivalia-elibrary-ecs-cluster`) with Container Insights enabled.
   - AWS Cloud Map Private DNS Namespace (`archivalia.local`) for automatic zero-configuration inter-service discovery.
   - Dedicated ECS Task Definitions and Fargate Services for all 6 core microservices:
     - `eureka-server` (:8761)
     - `api-gateway` (:8080)
     - `auth-service` (:8081)
     - `book-service` (:8082)
     - `borrow-service` (:8083)
     - `fine-service` (:8084)
     - `frontend` (:80)
   - CloudWatch Log Groups with 7-day retention for centralized audit and error logging.

4. **Edge Routing & Ingress (`alb.tf`)**:
   - AWS Application Load Balancer with intelligent path-based routing:
     - `/api/*` -> Forwarded to Spring Cloud API Gateway.
     - `/*` -> Forwarded to React Single Page Application (SPA).
   - Target group health checks monitoring `/actuator/health` and `/`.

5. **Persistence (`rds.tf`)**:
   - Amazon RDS MySQL 8.0 engine (`db.t3.micro` free-tier eligible).
   - Encrypted gp3 SSD storage, automated minor version upgrades, and multi-subnet high availability.

---

## Quick Start & Deployment Instructions

### Prerequisites
- [Terraform CLI >= 1.5.0](https://www.terraform.io/downloads.html)
- AWS CLI configured with administrator access (`aws configure`)

### 1. Initialize Working Directory
```bash
cd terraform
terraform init
```

### 2. Configure Environment Variables
```bash
cp terraform.tfvars.example terraform.tfvars
# Edit terraform.tfvars with your database password, AWS region, and ECR registry URI
```

### 3. Review Execution Plan (Dry Run)
```bash
terraform plan
```

### 4. Provision Cloud Infrastructure
```bash
terraform apply -auto-approve
```

### 5. Inspect Outputs & Access Application
```bash
terraform output application_url
# Returns: http://archivalia-elibrary-alb-123456789.ap-south-1.elb.amazonaws.com
```

### 6. Teardown / Cleanup
```bash
terraform destroy -auto-approve
```
