@echo off
echo =====================================================================
echo   Starting Archivalia SOA Enterprise E-Library (Docker Compose)
echo =====================================================================
echo.
docker compose up -d
echo.
echo Containers status:
docker compose ps
echo.
echo =====================================================================
echo Access Points:
echo   - Frontend Portal:    http://localhost:5173
echo   - Eureka Registry:    http://localhost:8761
echo   - API Gateway Health: http://localhost:8080/actuator/health
echo   - MySQL Database:     localhost:3307 (User: root / Pass: Surya_285888)
echo =====================================================================
pause
