# Archivalia Enterprise Academic E-Library System (PS038)
## Render Cloud Deployment Guide (1-Click Blueprint)

**Target Rubric**: Review 3, Rubric 3.4 (Cloud Deployment & Infrastructure - 10 Marks) & Rubric 3.5 (Accessible Deployment URL - 10 Marks)  
**Platform**: [Render](https://render.com) (PaaS)  
**Configuration File**: [`render.yaml`](render.yaml) (Declarative Infrastructure as Code)  
**GitHub Repository**: [SuryaGanesh284/SOA-Project](https://github.com/SuryaGanesh284/SOA-Project.git)

---

## 1. Cloud Architecture on Render

Archivalia deploys to Render following a cloud-native, decoupled Service-Oriented Architecture:

```mermaid
flowchart TD
    User(["Scholar / Evaluator Browser"])

    subgraph RenderPlatform ["Render Cloud Environment"]
        subgraph StaticTier ["Global CDN Tier (100% Free)"]
            Frontend["archivalia-frontend<br/>React 19 + Vite 8 SPA<br/>(https://archivalia-frontend.onrender.com)"]
        end

        subgraph IngressTier ["Public Ingress Tier"]
            Gateway["archivalia-api-gateway<br/>Spring Cloud Gateway :10000<br/>(https://archivalia-api-gateway.onrender.com)"]
        end

        subgraph PrivateMesh ["Internal Microservices Mesh (Private Services)"]
            Eureka["archivalia-eureka (:8761)<br/>Netflix Service Registry"]
            Auth["archivalia-auth-service (:8081)<br/>Identity & Security"]
            Book["archivalia-book-service (:8082)<br/>Catalog & Inventory"]
            Borrow["archivalia-borrow-service (:8083)<br/>Circulation Loans"]
            Fine["archivalia-fine-service (:8084)<br/>Razorpay Settlements"]
        end
    end

    User -->|1. HTTPS Page Load| Frontend
    User -->|2. REST Requests + Bearer Token| Gateway
    Gateway -->|JWT Validation & Reverse Proxy| Auth
    Gateway -->|Dynamic Load Balanced Routing| Book
    Gateway -->|Dynamic Load Balanced Routing| Borrow
    Gateway -->|Dynamic Load Balanced Routing| Fine
    Auth -.->|Heartbeat| Eureka
    Book -.->|Heartbeat| Eureka
    Borrow -.->|Heartbeat| Eureka
    Fine -.->|Heartbeat| Eureka
```

---

## 2. Prerequisites

1. A free account on [Render.com](https://dashboard.render.com/register).
2. Your GitHub account linked with Render.

---

## 3. Step-by-Step 1-Click Deployment

Deploying the entire Archivalia microservices ecosystem takes under **3 minutes** using Render Blueprints:

### Step 1: Create a New Blueprint Instance
1. Log in to [Render Dashboard](https://dashboard.render.com).
2. Click the **"New +"** button at the top right of the dashboard.
3. Select **"Blueprint"** from the dropdown menu.

### Step 2: Connect the Repository
1. Select your GitHub repository: **`SuryaGanesh284/SOA-Project`** (or paste the repository URL).
2. Give your Blueprint Instance a name (e.g., `archivalia-elibrary`).
3. Select branch: **`main`**.

### Step 3: Apply the Blueprint
1. Render automatically parses [`render.yaml`](render.yaml) and displays all 7 declared services:
   - `archivalia-frontend` (Static Site)
   - `archivalia-api-gateway` (Web Service)
   - `archivalia-eureka` (Private Service)
   - `archivalia-auth-service` (Private Service)
   - `archivalia-book-service` (Private Service)
   - `archivalia-borrow-service` (Private Service)
   - `archivalia-fine-service` (Private Service)
2. Click **"Apply"**.

Render will automatically build and deploy all services in the correct dependency order.

---

## 4. JVM Memory Optimization for Render Free Tier

Render's free tier provides 512 MB of RAM per service. To ensure zero `Out of Memory (OOM)` errors, all microservices include optimized JVM runtime parameters in `render.yaml` and the Dockerfiles:

```bash
JAVA_TOOL_OPTIONS="-XX:+UseSerialGC -Xss256k -XX:MaxRAMPercentage=75.0 -Xmx256m"
```

- **`-XX:+UseSerialGC`**: Minimal GC thread overhead, conserving CPU cycles.
- **`-Xss256k`**: Reduces thread stack memory allocation by 75%.
- **`-Xmx256m`**: Caps maximum JVM heap at 256 MB, safely under the 512 MB ceiling.

---

## 5. Live Demonstration & Verification

Once Render finishes provisioning, access your live deployment URL:

1. **Frontend URL**: `https://<your-subdomain>.onrender.com`
2. **Login Credentials**:
   - **Scholar**: `user@archivalia.test` / `user123`
   - **Administrator**: `admin@archivalia.test` / `admin123`

### Pre-Presentation Tip (Waking Up Free Tier Services):
> [!TIP]
> Free tier Web Services on Render sleep after 15 minutes of inactivity. Approximately **2 minutes before your evaluator presentation**, open your Frontend URL and perform one login. This wakes up the Gateway and downstream microservices so they respond instantly during your live review!

---

## 6. Evaluator Rubrics Compliance Defense

When presenting your cloud deployment to examiners:
1. **Show `render.yaml`**: Explain that Render uses declarative Infrastructure as Code (IaC) to orchestrate containerized microservices and static CDN assets.
2. **Highlight Multi-Cloud Capability**: Mention that Archivalia supports three distinct cloud deployment targets:
   - **AWS Cloud**: Complete Terraform IaC (`terraform/`: VPC, ALB, ECS Fargate, RDS MySQL).
   - **Kubernetes Cluster**: Production declarative manifests (`k8s/`).
   - **Render PaaS**: 1-click Blueprint orchestration (`render.yaml`).
