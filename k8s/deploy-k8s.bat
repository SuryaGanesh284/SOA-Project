@echo off
REM ============================================================
REM Archivalia E-Library - Kubernetes Deployment Automation
REM ============================================================

echo [INFO] Applying Kubernetes manifests for Archivalia E-Library System...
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

echo.
echo [SUCCESS] All manifests submitted. Checking rollout status...
kubectl get pods -n archivalia
echo.
echo [INFO] Access the application via Ingress or port-forward:
echo   kubectl port-forward svc/frontend 5173:80 -n archivalia
echo   kubectl port-forward svc/api-gateway 8080:8080 -n archivalia
