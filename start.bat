@echo off
chcp 65001 >nul
echo ========================================
echo   TODO管理系统 - 一键启动
echo ========================================
echo.

REM 检查Docker是否运行
docker info >nul 2>&1
if errorlevel 1 (
    echo [错误] Docker未运行，请先启动Docker Desktop
    pause
    exit /b 1
)

echo [1/4] 停止旧容器...
docker-compose down 2>nul

echo [2/4] 清理旧镜像（可选）...
REM docker-compose down --rmi local 2>nul

echo [3/4] 构建并启动服务...
docker-compose up --build -d

if errorlevel 1 (
    echo [错误] 启动失败，请检查日志
    docker-compose logs
    pause
    exit /b 1
)

echo [4/4] 等待服务就绪...
echo.

REM 等待后端健康检查通过
set /a count=0
set /a max=60

:wait_loop
timeout /t 2 /nobreak >nul
set /a count+=2

REM 检查后端健康状态
curl -s -f http://localhost:8080/actuator/health >nul 2>&1
if %errorlevel%==0 (
    echo.
    echo ========================================
    echo   启动成功！
    echo ========================================
    echo.
    echo   前端地址: http://localhost:8081
    echo   后端API:  http://localhost:8080
    echo   Swagger:  http://localhost:8080/swagger-ui.html
    echo.
    echo   默认账号: admin / admin123
    echo.
    echo   查看日志: docker-compose logs -f
    echo   停止服务: docker-compose down
    echo ========================================
    echo.
    pause
    exit /b 0
)

if %count% geq %max% (
    echo.
    echo [警告] 服务启动超时，请检查日志
    docker-compose logs --tail=50
    pause
    exit /b 1
)

echo 等待服务启动... %count%/%max%秒
goto wait_loop
