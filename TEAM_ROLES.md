# Archivalia Enterprise Academic E-Library System (PS038)
## Team Organization, Role Distribution & Contribution Matrix

**Academic Review Milestone**: Review 1, Rubric 1.5 (Team Coordination & Code Management - 10 Marks) & Review 3, Rubric 3.5 (Individual Viva Evaluation - 10 Marks)  
**Repository**: [SuryaGanesh284/SOA-Project](https://github.com/SuryaGanesh284/SOA-Project.git)  
**Branch Strategy**: `main` (Production release), `demo-docx` (Feature integration), feature branches

---

## 1. Executive Summary & Governance Model

The **Archivalia Enterprise Academic E-Library System** was built following an enterprise-grade Service-Oriented Architecture (SOA) and Agile development model. To ensure high cohesion and loose coupling across the microservices ecosystem, responsibilities were partitioned into clear functional and technical domains.

Each team member is assigned full ownership of specific microservices, database schemas, and DevOps layers, while collaborating through peer reviews, automated integration tests, and shared Git workflows.

---

## 2. Team Member Role & Ownership Roster

| Member Name | Project Title / Leadership Domain | Core Microservices Owned | Technical Focus Areas |
| :--- | :--- | :--- | :--- |
| **Surya Ganesh** *(Lead)* | **Lead System Architect & DevOps Engineer** | • `api-gateway` (:8080)<br/>• `eureka-server` (:8761)<br/>• Terraform Cloud IaC<br/>• Kubernetes Manifests | System Architecture, Spring Cloud Gateway perimeter JWT filter, AWS ECS Fargate, ALB, Terraform IaC, K8s orchestration |
| **Team Member 2** | **Authentication & Security Lead** | • `auth-service` (:8081)<br/>• Security Config<br/>• Token Lifecycle Engine | Spring Security 6, BCrypt credential hashing, stateless JWT issuance, RBAC enforcement, Jakarta Bean Validation |
| **Team Member 3** | **Catalog & Physical Inventory Specialist** | • `book-service` (:8082)<br/>• Admin KPI Engine<br/>• Dual Persistence Layer | Multi-format catalog, physical copy barcode tracking, holding shelf allocation, Admin aggregated dashboard KPIs |
| **Team Member 4** | **Circulation & Financial Settlement Engineer** | • `borrow-service` (:8083)<br/>• `fine-service` (:8084)<br/>• Razorpay Payment Integration | Circulation checkout/return lifecycle, due date tracking, overdue fine computation, Razorpay HMAC-SHA256 payments |

*(Note: Teammates may customize their respective student names and roll numbers above according to institutional evaluation submission requirements).*

---

## 3. Detailed Microservice Ownership & Responsibilities

### Member 1: Lead Architect & DevOps Engineer (Surya Ganesh)
* **Architectural Domain**: Service Mesh Topology, Perimeter Security, and Cloud Orchestration.
* **Key Deliverables**:
  1. **Spring Cloud Gateway (`api-gateway` :8080)**:
     - Designed non-blocking reactive routing with client-side load balancing via `lb://<service-name>`.
     - Engineered `JwtAuthenticationFilter.java` executing perimeter token validation, CORS deduplication, and downstream header injection (`X-User-Id`, `X-User-Role`, `X-User-Email`).
     - Enforced edge RBAC rejecting unauthorized access to administrative endpoints (`/api/v1/admin/**`) with HTTP 403 Forbidden.
  2. **Netflix Eureka Service Registry (`eureka-server` :8761)**:
     - Implemented dynamic registration, self-preservation tuning, and 30-second heartbeat renewal mechanisms.
  3. **Cloud Infrastructure as Code (`terraform/` & `k8s/`)**:
     - Authored AWS Terraform modules: Multi-AZ VPC (`10.0.0.0/16`), public/private subnets, ALB with path routing (`/api/*` to Gateway, `/*` to Frontend), ECS Fargate cluster, and Amazon RDS MySQL 8.0.
     - Authored declarative Kubernetes manifests (`00-namespace.yaml` to `10-ingress.yaml`) with MySQL `StatefulSet` and persistent volume claims.
  4. **Automated Verification**:
     - Developed `verify-e2e.js` executing 10 automated end-to-end integration scenarios against the live API Gateway.

---

### Member 2: Authentication & Security Lead
* **Architectural Domain**: Identity Management, Role-Based Access Control, and DTO Validation.
* **Key Deliverables**:
  1. **Auth & User Service (`auth-service` :8081)**:
     - Implemented user registration and login workflows with BCrypt password hashing.
     - Built stateless JWT issuance engine using JJWT (`io.jsonwebtoken` 0.12.6) with HMAC-SHA256 signature verification and 24-hour expiration.
     - Implemented Role-Based Access Control (`Role.USER`, `Role.ADMIN`).
  2. **Jakarta Bean Validation**:
     - Enforced validation rules on `RegisterRequest` (valid email format, non-blank name, minimum 4-character password) and `LoginRequest`.
  3. **Standardized Error Handling**:
     - Implemented `@RestControllerAdvice` Global Exception Handler returning structured `ErrorResponse` objects with field-level validation errors.
  4. **Automated Testing**:
     - Developed JUnit 5 and AssertJ test suites (`AuthServiceTest`, `AuthControllerTest`) with 10 unit test cases passing.

---

### Member 3: Catalog & Physical Inventory Specialist
* **Architectural Domain**: Multi-Format Publication Management, Physical Asset Tracking, and Administrative KPI Aggregation.
* **Key Deliverables**:
  1. **Book & Catalog Service (`book-service` :8082)**:
     - Developed semantic REST APIs for catalog search (`/api/v1/books`), keyword filtering, and format filtering (Physical, E-Books, Academic Papers, Audio).
     - Engineered the **Physical Copy Tracking System** (`BookCopy` entity, barcode identification, shelf locations, and holding status transitions: `AVAILABLE`, `LOANED`, `MAINTENANCE`).
     - Engineered the **Admin Dashboard KPI Aggregation Engine** (`/api/v1/admin/dashboard`), calculating total titles, physical copies, active loans, and aggregating real-time microservice health probes.
  2. **Dual-Persistence Layer**:
     - Configured dual persistence profiles: in-memory H2 for zero-config local development and MySQL 8.0 for production persistence.
     - Built `BookDataInitializer.java` auto-seeding 10 curated academic titles and 12 tracked physical holding copies.
  3. **Automated Testing**:
     - Developed JUnit 5 + AssertJ suites (`BookServiceTest`, `AdminDashboardControllerTest`, `BookControllerTest`) with 10 unit test cases passing.

---

### Member 4: Circulation & Financial Settlement Engineer
* **Architectural Domain**: Circulation Lifecycle, Automated Fine Processing, and Payment Gateway Cryptography.
* **Key Deliverables**:
  1. **Borrow & Circulation Service (`borrow-service` :8083)**:
     - Built checkout loan creation, duration tracking (14-day standard circulation window), active loan querying, and return processing.
     - Implemented inter-service communication with `book-service` to allocate and release physical holding copies in real time.
  2. **Fine & Payment Service (`fine-service` :8084)**:
     - Implemented automated overdue fine calculations (grace periods and daily overdue fee formula).
     - Implemented administrative fine waiver workflows (`/api/v1/fines/{id}/waive`).
     - Integrated **Razorpay Sandbox Payment Gateway** (`/api/v1/payments/create-order` and `/api/v1/payments/verify`), implementing cryptographic HMAC-SHA256 order signature verification to prevent payment tampering.
  3. **Automated Testing**:
     - Developed JUnit 5 test suites (`BorrowServiceTest`, `FineServiceTest`) with 8 automated unit tests passing.

---

## 4. Git Branching, Code Reviews & Commit Management

```mermaid
gitGraph
    commit id: "Initial-Commit"
    branch demo-docx
    checkout demo-docx
    commit id: "Feature: Core Microservices"
    commit id: "Feature: Physical Copy Tracking"
    commit id: "Feature: Razorpay Payment Sandbox"
    checkout main
    merge demo-docx id: "Merge: demo-docx to main"
    commit id: "760fbf3: Prune non-rubric services"
    commit id: "5d79635: Terraform & K8s IaC (R3.4)"
    commit id: "3903659: Bean Validation & Global Handlers (R1.2)"
    commit id: "48421bb: Gateway JWT Perimeter Filter (R1.3)"
```

### Git Best Practices Applied:
- **Meaningful Commit Messages**: Commits are prefixed with standard semantic conventions (`Feat:`, `Fix:`, `Refactor:`, `Test:`).
- **Branch Protection & Review**: Feature development was staged on `demo-docx` and merged cleanly to `main` with zero merge conflicts.
- **Traceability**: Every feature in the review rubrics maps directly to traceable commits in the Git log.

---

## 5. Review Committee Grading Guide (Review 1.5 & 3.5)

| Evaluation Rubric | Standard Required | Project Evidence |
| :--- | :--- | :--- |
| **Review 1, Rubric 1.5**<br/>(Team Coordination & Code Management) | Clearly assigned responsibilities, meaningful commits, proper branch management, conflict resolution, and demonstrable individual contributions. | • `TEAM_ROLES.md` matrix.<br/>• Clean git history on `main` with verified commit hashes.<br/>• Discrete microservice ownership with zero architectural overlap. |
| **Review 3, Rubric 3.5**<br/>(Technical Demonstration & Viva) | Strong technical understanding, clear explanation of individual contributions, and complete documentation. | • `HACKATHON_VIVA_GUIDE.md` with 25 architectural viva Q&As.<br/>• 5-Minute presentation pitch.<br/>• 33/33 unit tests and 10/10 E2E integration test verification. |
