# Archivalia Enterprise Academic E-Library System (PS038)
## Hackathon Master Viva Guide & Technical Demonstration Blueprint

**Target Milestones**: Review 1, Rubric 1.5 & Review 3, Rubric 3.5 (Technical Demonstration & Individual Viva - Max 10 Marks Each)  
**System Architecture**: 6 Core Spring Boot 3.3.4 Microservices + Netflix Eureka + Spring Cloud Gateway + React 19 Frontend + Terraform AWS IaC + Kubernetes Manifests

---

## 1. Five-Minute Winning Presentation Pitch Script

> [!TIP]
> **Delivery Tip**: Have your browser open with three tabs: **Frontend** (`http://localhost:5173`), **Eureka Registry** (`http://localhost:8761`), and **Admin Dashboard** (`http://localhost:5173/admin`). Follow this exact 5-minute script:

### Minute 0:00 – 1:00: Problem Context & System Vision
*"Good morning respected evaluators. Today we are proud to present **Archivalia**, an enterprise-grade Academic E-Library and Circulation Management Platform developed under the **PS038 Service-Oriented Architecture** specification.*

*Traditional academic libraries suffer from brittle monolithic architectures, physical copy tracking discrepancies, and lack of real-time financial settlement for overdue fines. To solve this, we engineered Archivalia as a **decoupled, event-driven microservices ecosystem** comprising 6 discrete Spring Boot backend services, a Netflix Eureka discovery registry, a reactive Spring Cloud Gateway with perimeter JWT authentication, a modern React 19 Single Page Application, and full Infrastructure as Code in Terraform and Kubernetes."*

### Minute 1:00 – 2:00: Architecture, Discovery & Perimeter Security
*(Switch tab to Eureka Registry at `http://localhost:8761`)*  
*"As you can see on the Eureka console, our service discovery is 100% dynamic. Every microservice registers itself and maintains automated 30-second heartbeats. No service hardcodes network addresses; all inter-service calls use logical service names with client-side load balancing via Spring Cloud LoadBalancer.*

*At the ingress perimeter, our **Spring Cloud Gateway (:8080)** acts as the security boundary. We implemented a reactive `JwtAuthenticationFilter` that cryptographically validates HMAC-SHA256 tokens and enforces Role-Based Access Control at the edge—rejecting unauthorized callers with HTTP 401 and non-admins with HTTP 403 before requests ever reach internal services."*

### Minute 2:00 – 3:30: Live Circulation & Innovative Financial Processing
*(Switch tab to Frontend at `http://localhost:5173`, logged in as Scholar `user@archivalia.test`)*  
*"Let's demonstrate our core business workflows:*
1. *In the **Catalog**, publications are categorized across multiple formats—Physical, E-Books, Academic Papers, and Audio. Each physical title tracks individual holding copies with distinct barcodes and shelf locations.*
2. *When a student borrows a copy, `borrow-service` verifies real-time physical holding availability with `book-service`, allocates copy `CPY-101`, and sets status to `LOANED`.*
3. *For our advanced innovation (**Review 3.2**), we integrated an **Online Razorpay Payment Gateway Sandbox** in `fine-service`. When a loan becomes overdue, the system calculates the fee based on elapsed days, initializes an encrypted order ID, and verifies the client payment using HMAC-SHA256 signature verification to prevent tampering, instantly settling the fine balance to zero."*

### Minute 3:30 – 4:15: Cloud Infrastructure as Code (Terraform & Kubernetes)
*(Open `terraform/` and `k8s/` in IDE or terminal)*  
*"Fulfilling **Review 3.4**, our cloud deployment is entirely automated via **Terraform (AWS Provider ~> 5.0)**. We provisioned a custom multi-AZ VPC with public subnets for the Application Load Balancer, private subnets for AWS ECS Fargate container tasks, and an isolated database tier hosting Amazon RDS MySQL 8.0.*

*We also authored declarative **Kubernetes manifests** (`k8s/`) including a MySQL `StatefulSet` with persistent volume claims, deployments for all 6 microservices, and an NGINX Ingress controller for production cluster orchestration."*

### Minute 4:15 – 5:00: Quality Assurance & Conclusion
*"Finally, for code quality and testing (**Review 2.4 & Review 3.3**):*
- *We built a comprehensive test suite of **33 automated unit tests** using **JUnit 5, AssertJ, and Mockito**, achieving 100% passing results across all services.*
- *We have an automated End-to-End test suite (`verify-e2e.js`) validating **10 out of 10 integration test cases** through the Gateway.*
- *All REST contracts enforce strict **Jakarta Bean Validation** and centralized **`@RestControllerAdvice`** standardized error envelopes.*

*Archivalia demonstrates an end-to-end, production-ready implementation of modern Service-Oriented Architecture. We are now open for technical viva questions."*

---

## 2. Step-by-Step Live Demonstration Checklist

Follow this exact sequence during the live evaluator inspection:

| Step | Action | Endpoint / Screen | What to Highlight to Judges |
| :---: | :--- | :--- | :--- |
| **1** | Open Eureka Console | `http://localhost:8761` | Show all 6 microservices (`AUTH-SERVICE`, `BOOK-SERVICE`, `BORROW-SERVICE`, `FINE-SERVICE`, `API-GATEWAY`) with status `UP (1)`. |
| **2** | Login as Scholar | `http://localhost:5173` | Credentials: `user@archivalia.test` / `user123`. Show automatic JWT storage in localStorage. |
| **3** | Browse Catalog & Copies | `http://localhost:5173` -> Catalog | Show physical copies, barcode tags (e.g. `CPY-101`), and shelf locations (`East Wing - Level 3`). |
| **4** | Borrow a Physical Copy | Click "Borrow Physical Copy" | Show real-time loan creation, 14-day duration countdown, and copy status updating to `LOANED`. |
| **5** | Settle Fine via Razorpay | Click "Fines & Settlements" | Click "Pay Fine", demonstrate the Razorpay Sandbox payment simulation, and watch balance update to zero. |
| **6** | Login as Administrator | `http://localhost:5173` | Credentials: `admin@archivalia.test` / `admin123`. Show role transition. |
| **7** | Admin KPI Dashboard | `http://localhost:5173/admin` | Show aggregated KPIs (Total Titles: 10, Total Copies: 12, Active Loans, Overdue Fines) and the **Microservices Ecosystem Health Matrix** (6/6 UP). |
| **8** | Run Automated Unit Tests | Terminal: `cd Backend; .\mvnw.cmd test` | Show **33 / 33 tests passing** (JUnit 5 + AssertJ). |
| **9** | Run E2E Test Suite | Terminal: `node verify-e2e.js` | Show **10 / 10 E2E integration test scenarios passing**. |
| **10** | Show Terraform & K8s IaC | Terminal: `cd terraform; ls` | Show `vpc.tf`, `ecs.tf`, `alb.tf`, `rds.tf`, `variables.tf`, `k8s/` manifests. |

---

## 3. Top 25 Architectural Viva Questions & Model Technical Answers

### Q1: Why did you choose Netflix Eureka over Kubernetes DNS or static Docker service discovery?
**Answer**:  
*"Netflix Eureka provides dynamic, application-level service registration with sub-second instance health tracking and 30-second heartbeat renewals. Unlike static DNS, Eureka maintains real-time metadata (such as custom service tags, zone affinity, and instance status: UP/DOWN/OUT_OF_SERVICE). When coupled with Spring Cloud LoadBalancer, it enables client-side round-robin load balancing directly in the JVM without requiring an external proxy hop or hardware load balancer."*

---

### Q2: How does client-side load balancing work in your Spring Cloud API Gateway?
**Answer**:  
*"When a client makes a request to `lb://book-service`, the Spring Cloud LoadBalancer intercepts the URI, queries the local Eureka client cache for healthy instances of `book-service`, applies a round-robin load-balancing algorithm, and rewrites the logical hostname to the chosen instance's physical IP and port (e.g., `http://192.168.1.50:8082`). This distributes traffic evenly and eliminates single-point-of-failure bottlenecks."*

---

### Q3: How do you prevent race conditions when two users attempt to borrow the last available physical copy of a book simultaneously?
**Answer**:  
*"We implement concurrency control at the database and application layer. In `book-service`, holding copy allocation checks the copy status inside an ACID transaction (`@Transactional`). If two concurrent requests arrive, the first request transitions the copy status from `AVAILABLE` to `LOANED`. When the second request attempts to claim the same copy code, the repository condition fails and throws an `IllegalStateException('Copy is no longer available')`. Our `@RestControllerAdvice` translates this into an HTTP 409 Conflict with a clean error payload."*

---

### Q4: How does your dual-persistence layer operate between in-memory H2 and production MySQL 8.0?
**Answer**:  
*"We implemented Spring Boot profiles (`default` and `mysql`). In the `default` development profile, an embedded in-memory H2 database boots instantly without external database setup, populated with seed data by `DataInitializer` classes. In the `mysql` production profile, the microservice switches to `com.mysql.cj.jdbc.Driver` and connects to the MySQL container or Amazon RDS instance. This gives developers zero-setup local velocity while ensuring production-grade durability."*

---

### Q5: How does your Razorpay payment integration prevent tampering and fraud?
**Answer**:  
*"We use cryptographic **HMAC-SHA256 signature verification**. When an order is created, Razorpay generates a unique `order_id`. Upon customer payment, Razorpay's checkout returns a `payment_id` and a `signature`. In `fine-service`, we compute:  
$$\text{Generated Signature} = \text{HMAC-SHA256}(\text{order\_id} + "|" + \text{payment\_id}, \text{secret\_key})$$  
Only if the computed signature matches the submitted signature is the fine marked as `PAID`. This ensures that malicious clients cannot spoof payment confirmations."*

---

### Q6: What is the difference between `@Valid` and `@Validated` in Spring Boot?
**Answer**:  
*"Both trigger validation on constrained objects. `@Valid` is the standard Jakarta EE specification annotation (from `jakarta.validation.Valid`), typically placed on `@RequestBody` parameters in Spring MVC controllers. `@Validated` is a Spring-specific variant (from `org.springframework.validation.annotation.Validated`) that supports validation groups and can be placed on class-level service components to trigger method-parameter validation via AOP."*

---

### Q7: How does the API Gateway propagate authenticated user identity to downstream microservices?
**Answer**:  
*"Our reactive `JwtAuthenticationFilter` validates the Bearer token at the gateway ingress. Upon successful signature and claims verification, the filter mutates the incoming request using `ServerHttpRequest.Builder` to inject trusted internal headers: `X-User-Id`, `X-User-Role`, and `X-User-Email`. Downstream microservices (like `borrow-service` and `fine-service`) read these headers using `@RequestHeader(name = 'X-User-Id')`, allowing them to execute business logic without needing to re-parse the JWT token."*

---

### Q8: Why did you use BCrypt instead of SHA-256 for password hashing?
**Answer**:  
*"SHA-256 is a fast cryptographic digest designed for data integrity; its speed makes it vulnerable to GPU-accelerated brute-force and rainbow table attacks. BCrypt is an adaptive, salted key-derivation function based on the Blowfish cipher. It includes automatic per-user salting and a configurable cost factor (work factor). This makes computing billions of password hashes per second computationally infeasible for attackers."*

---

### Q9: How are distributed transactions handled between Borrow Service and Book Service without two-phase commit (2PC)?
**Answer**:  
*"In cloud-native microservices, traditional two-phase commit (2PC) creates tight locking and high latency. Instead, we use an **orchestration-based Saga pattern with eventual consistency**. When `borrow-service` checks out a book, it first invokes `book-service` to allocate the copy. If the copy allocation succeeds, `borrow-service` persists the loan. If any subsequent step fails, a compensating transaction is invoked on `book-service` to restore the copy status to `AVAILABLE`."*

---

### Q10: How does your `@RestControllerAdvice` Global Exception Handler improve API architecture?
**Answer**:  
*"Without a centralized exception handler, uncaught exceptions leak Java stack traces, database schema details, and framework version numbers to clients, which is a major security vulnerability. Our `@RestControllerAdvice` catches `MethodArgumentNotValidException`, `IllegalArgumentException`, `IllegalStateException`, and `ResourceNotFoundException`, transforming them into an immutable `ErrorResponse` envelope containing the HTTP status code, error category, client-friendly message, request URI, and field-level validation error maps."*

---

### Q11: What is the purpose of the Application Load Balancer (ALB) in front of the API Gateway in your Terraform setup?
**Answer**:  
*"The AWS ALB operates at Layer 7 (HTTP/HTTPS) as the public internet-facing edge in the public subnets. It provides SSL/TLS termination, DDoS protection via AWS Shield, and path-based routing: traffic matching `/api/*` is routed to the Spring Cloud Gateway target group on port 8080, while all other traffic `/*` is routed to the React Frontend Single Page Application on port 80. The internal microservices reside safely in private subnets with no public IP addresses."*

---

### Q12: Why did you choose AWS ECS Fargate instead of raw EC2 instances or EKS?
**Answer**:  
*"AWS ECS Fargate is a serverless container compute engine. It eliminates the operational overhead of provisioning, patching, updating, and scaling underlying Linux EC2 virtual machines. Each microservice task runs in its own isolated kernel environment with exact CPU and memory allocations (e.g., 256 CPU units, 512 MB memory), auto-integrating seamlessly with AWS CloudWatch Logs, IAM task execution roles, and AWS Cloud Map service discovery."*

---

### Q13: How does Amazon RDS MySQL remain private while still being accessible to microservices?
**Answer**:  
*"In our Terraform configuration (`security_groups.tf` and `rds.tf`), the RDS instance is assigned `publicly_accessible = false` and deployed into private database subnets across multiple availability zones. Furthermore, its Security Group permits inbound traffic on port 3306 **strictly from the ECS Tasks Security Group ID**. Any direct connection attempt from the public internet or unauthorized VPC subnets is dropped at the AWS hypervisor level."*

---

### Q14: What is AWS Cloud Map and why did you configure the `archivalia.local` private DNS namespace?
**Answer**:  
*"AWS Cloud Map (`aws_service_discovery_private_dns_namespace`) provides cloud-native service discovery within the VPC. It automatically registers ECS task private IP addresses under human-readable hostnames like `eureka-server.archivalia.local` or `auth-service.archivalia.local`. When an ECS container launches or reschedules, Cloud Map updates the Route 53 private hosted zone with a 10-second TTL, ensuring zero downtime inter-service discovery in the cloud."*

---

### Q15: How are sensitive secrets managed in your Kubernetes manifests?
**Answer**:  
*"In `k8s/01-configmap-secrets.yaml`, non-sensitive configuration parameters (database hosts, port numbers, active profiles) are stored in a Kubernetes `ConfigMap`. Sensitive credentials (MySQL root password, JWT signing secret key) are isolated in a Kubernetes `Secret` resource. Pods inject these secrets as environment variables using `valueFrom.secretKeyRef`, preventing hardcoded credentials in application source code."*

---

### Q16: Why did you deploy MySQL as a `StatefulSet` rather than a `Deployment` in Kubernetes?
**Answer**:  
*"A Kubernetes `Deployment` is designed for stateless workloads where pods are interchangeable and can be killed or rescheduled without data affinity. A database requires stable network identity, ordered graceful startup/shutdown, and dedicated persistent disk storage. A `StatefulSet` combined with a `PersistentVolumeClaim` (PVC) ensures that even if the MySQL pod restarts or migrates to another node, the underlying cloud storage volume (`mysql-pvc`) reattaches with zero data loss."*

---

### Q17: Why are all Archivalia microservices stateless? How does that enable horizontal scaling?
**Answer**:  
*"Statelessness means that no microservice stores client session state or authentication state in JVM memory or local disk between requests. Authentication is encapsulated entirely within self-contained JWT tokens verified via digital signatures. This means that 10 or 100 instances of `borrow-service` or `book-service` can run in parallel behind a load balancer; any instance can service any client request without sticky sessions or session-replication overhead."*

---

### Q18: How does CORS work across your architecture?
**Answer**:  
*"Because the React frontend runs on port 5173 (or port 80 in Docker/cloud) and the API Gateway runs on port 8080, browsers enforce the Same-Origin Policy. In `Backend/api-gateway/src/main/java/com/archivalia/gateway/config/CorsConfig.java`, we configure a global `CorsWebFilter` permitting origins (`http://localhost:5173`), allowed HTTP methods (`GET`, `POST`, `PUT`, `DELETE`, `OPTIONS`), and allowed headers (`Authorization`, `Content-Type`, `X-User-Id`). Additionally, `application.yml` applies `DedupeResponseHeader` to prevent duplicate header conflicts."*

---

### Q19: How did you implement unit and integration testing without spinning up live databases?
**Answer**:  
*"We utilized **Mockito and JUnit 5** with `@ExtendWith(MockitoExtension.class)`. In service tests (e.g., `AuthServiceTest`, `BookServiceTest`), we mock repository interfaces (`@Mock UserRepository`) and define behavior using `when(...).thenReturn(...)`. In controller tests (`AuthControllerTest`, `BookControllerTest`), we use Spring's standalone `MockMvc` with `.setControllerAdvice(new GlobalExceptionHandler())`. This allows running all **33 unit tests in under 15 seconds** without external network or database dependencies."*

---

### Q20: What happens if a user submits a loan return request for a book that has already been returned?
**Answer**:  
*"In `BorrowService.java`, the return method first retrieves the loan entity by ID. It verifies the current status. If the loan status is already `LoanStatus.RETURNED`, the service throws an `IllegalStateException('Loan has already been returned')`. The `@RestControllerAdvice` catches this and returns an HTTP 409 Conflict with a clear explanation, preventing duplicate book copy counts."*

---

### Q21: How does the system calculate dynamic overdue fines?
**Answer**:  
*"In `FineService.java`, the system calculates fines based on the circulation due date and the actual return timestamp (or current date for active loans). It computes:  
$$\text{Overdue Days} = \max(0, \text{Current Date} - \text{Due Date})$$  
If $\text{Overdue Days} > 0$, an overdue fine is generated using a configurable daily rate (e.g., ₹10 per day). The student can then view the fine in 'My Fines' and settle it using the integrated Razorpay sandbox."*

---

### Q22: Why did you prune non-core and AI services before the hackathon evaluation?
**Answer**:  
*"During our architectural audit against the official 15 rubrics across Review 1, Review 2, and Review 3, we verified that the rubrics evaluate core Service-Oriented Architecture competencies: service discovery, API gateway routing, stateless JWT security, CRUD operations, Bean validation, cloud IaC, and automated JUnit 5 testing. External LLM services introduced third-party API token dependencies and network latency. Pruning them allowed us to present an ultra-clean, 100% reliable 6-microservice core with 33 passing unit tests and zero external failure modes."*

---

### Q23: How do you perform health monitoring across the microservice mesh?
**Answer**:  
*"Every microservice includes `spring-boot-starter-actuator` exposing `/actuator/health`. Furthermore, in `book-service`, the `AdminDashboardController` queries the Eureka registry and performs health probes across all microservices, aggregating their statuses into an administrative JSON matrix (`servicesStatus: {'auth-service': 'UP', 'book-service': 'UP', ...}`) which is visually rendered in real time on the Admin Dashboard."*

---

### Q24: What is the purpose of the `verify-e2e.js` test suite?
**Answer**:  
*"While JUnit 5 tests verify individual components and isolated classes, `verify-e2e.js` is an external black-box integration test harness. It boots as an external client, sends HTTP requests exclusively through the API Gateway (:8080), authenticates users, receives real JWT tokens, and tests complete end-to-end workflows across catalog search, physical copy tracking, circulation borrowing, fine management, and admin dashboard KPI aggregation."*

---

### Q25: If Archivalia scaled to 1,000,000 concurrent students, what architectural enhancements would you add?
**Answer**:  
*"We would implement three architectural upgrades:
1. **Asynchronous Event-Driven Messaging**: Introduce Apache Kafka or AWS SQS/SNS for loan creation and return events, fully decoupling `borrow-service` from `book-service` and `fine-service`.
2. **Distributed Caching Tier**: Deploy a multi-node Redis cluster in front of `book-service` to cache catalog searches and popular title metadata, reducing database read pressure by up to 90%.
3. **Database Sharding & Read Replicas**: Configure MySQL read replicas for read-heavy catalog operations and shard circulation loans by student academic department."*
