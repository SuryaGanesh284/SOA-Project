@echo off
setlocal
echo ============================================================
echo Archivalia Enterprise E-Library - Cloud Deployment Manager
echo (Review 3, Rubric 4: Cloud Deployment and Infrastructure)
echo ============================================================
echo.
echo Select Cloud Deployment Target:
echo [1] AWS Terraform Plan (Dry-run IaC inspection)
echo [2] AWS Terraform Apply (Deploy to AWS Cloud)
echo [3] AWS Terraform Destroy (Tear down AWS resources)
echo [4] Kubernetes Local/Cluster Deploy (kubectl apply)
echo [5] Exit
echo.
set /p TARGET="Enter selection [1-5]: "

if "%TARGET%"=="1" (
    echo.
    echo [INFO] Running Terraform Plan...
    cd terraform
    terraform init
    terraform plan
    cd ..
    goto end
)

if "%TARGET%"=="2" (
    echo.
    echo [INFO] Deploying to AWS via Terraform...
    cd terraform
    terraform init
    terraform apply -auto-approve
    cd ..
    goto end
)

if "%TARGET%"=="3" (
    echo.
    echo [WARN] Destroying AWS resources via Terraform...
    cd terraform
    terraform destroy -auto-approve
    cd ..
    goto end
)

if "%TARGET%"=="4" (
    echo.
    echo [INFO] Deploying to Kubernetes...
    cd k8s
    call deploy-k8s.bat
    cd ..
    goto end
)

:end
echo.
echo Operation finished.
pause
