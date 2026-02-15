@echo off
chcp 65001 >nul
echo ========================================
echo   TODO管理系统 - 一键启动脚本
echo ========================================
echo.

echo [1/3] 检查 Docker 环境...
docker --version >nul 2>&1
if errorlevel 1 (
    echo [错误] 未检测到 Docker，请先安装 Docker Desktop
    pause
    exit /b 1
)

docker-compose --version >nul 2>&1
if errorlevel 1 (
    echo [错误] 未检测到 Docker Compose，请先安装 Docker Compose
    pause
    exit /b 1
)

echo [2/3] 启动服务...
docker-compose up --build -d

if errorlevel 1 (
    echo [错误] 服务启动失败，请检查日志
    pause
    exit /b 1
)

echo [3/3] 等待服务就绪...
timeout /t 10 /nobreak >nul

echo.
echo ========================================
echo   服务启动成功！
echo ========================================
echo.
echo   前端地址: http://localhost:8081
echo   后端API:  http://localhost:8080
echo   Swagger:  http://localhost:8080/swagger-ui.html
echo.
echo   默认账号: admin
echo   默认密码: admin123
echo.
echo   查看日志: docker-compose logs -f
echo   停止服务: docker-compose down
echo ========================================
echo.
pause
