@echo off
echo =====================================================================
echo   Archivalia Cloudflare HTTPS Public Tunnel
echo   Connecting Render Deployment to Local Microservices
echo =====================================================================
echo.
echo Starting Cloudflare tunnel to Docker API Gateway (http://localhost:8080)...
echo Keep this window open while using the deployed application on Render.
echo.
.\cloudflared.exe tunnel --url http://localhost:8080
pause
