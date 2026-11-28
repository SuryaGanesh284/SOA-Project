# Archivalia Enterprise E-Library - Kubernetes Deployment (K8s)

This directory provides complete declarative Kubernetes orchestration manifests for deploying the **6 Core Spring Boot Microservices**, **MySQL 8.0 StatefulSet**, and **React SPA Frontend** to any Kubernetes cluster (Minikube, Kind, Docker Desktop, AWS EKS, or Google GKE).

---

## Manifests Architecture

| File | Resource Kind | Service Name | Internal Port | Description |
| :--- | :--- | :--- | :---: | :--- |
| `00-namespace.yaml` | `Namespace` | `archivalia` | - | Isolated Kubernetes namespace |
| `01-configmap-secrets.yaml` | `ConfigMap` & `Secret` | `elibrary-config` | - | Centralized DB URLs, credentials, JWT keys |
| `02-mysql.yaml` | `StatefulSet` & `PVC` | `mysql` | 3306 | Persistent MySQL 8.0 instance |
| `03-eureka-server.yaml` | `Deployment` & `Service` | `eureka-server` | 8761 | Netflix Eureka Service Discovery |
| `04-auth-service.yaml` | `Deployment` & `Service` | `auth-service` | 8081 | Authentication & RBAC JWT engine |
| `05-book-service.yaml` | `Deployment` & `Service` | `book-service` | 8082 | Catalog & Physical Copy tracking |
| `06-borrow-service.yaml` | `Deployment` & `Service` | `borrow-service` | 8083 | Circulation & Loan lifecycle |
| `07-fine-service.yaml` | `Deployment` & `Service` | `fine-service` | 8084 | Fine calculations & Razorpay payments |
| `08-api-gateway.yaml` | `Deployment` & `Service` | `api-gateway` | 8080 | Perimeter Spring Cloud Gateway Ingress |
| `09-frontend.yaml` | `Deployment` & `Service` | `frontend` | 80 | Nginx container hosting React 19 SPA |
| `10-ingress.yaml` | `Ingress` | `archivalia-ingress` | 80 / 443 | Path-based routing (`/api` & `/`) |

---

## Deployment Instructions

### 1. Apply Manifests
```bash
cd k8s
kubectl apply -f 00-namespace.yaml
kubectl apply -f 01-configmap-secrets.yaml
kubectl apply -f 02-mysql.yaml
kubectl apply -f 03-eureka-server.yaml
kubectl apply -f 04-auth-service.yaml
kubectl apply -f 05-book-service.yaml
kubectl apply -f 06-borrow-service.yaml
kubectl apply -f 07-fine-service.yaml
kubectl apply -f 08-api-gateway.yaml
kubectl apply -f 09-frontend.yaml
kubectl apply -f 10-ingress.yaml
```
*(Or run `deploy-k8s.bat` on Windows)*

### 2. Monitor Pod Status
```bash
kubectl get pods -n archivalia -w
```

### 3. Local Port Forwarding (Minikube / Docker Desktop)
To access the frontend without an external ingress controller:
```bash
# Frontend
kubectl port-forward svc/frontend 5173:80 -n archivalia

# API Gateway
kubectl port-forward svc/api-gateway 8080:8080 -n archivalia
```
Access the application at: **`http://localhost:5173`**.
