#!/bin/bash

echo "========================================"
echo "  TODO管理系统 - 一键启动脚本"
echo "========================================"
echo

echo "[1/3] 检查 Docker 环境..."
if ! command -v docker &> /dev/null; then
    echo "[错误] 未检测到 Docker，请先安装 Docker"
    exit 1
fi

if ! command -v docker-compose &> /dev/null && ! docker compose version &> /dev/null; then
    echo "[错误] 未检测到 Docker Compose，请先安装 Docker Compose"
    exit 1
fi

echo "[2/3] 启动服务..."
if command -v docker-compose &> /dev/null; then
    docker-compose up --build -d
else
    docker compose up --build -d
fi

if [ $? -ne 0 ]; then
    echo "[错误] 服务启动失败，请检查日志"
    exit 1
fi

echo "[3/3] 等待服务就绪..."
sleep 10

echo
echo "========================================"
echo "  服务启动成功！"
echo "========================================"
echo
echo "  前端地址: http://localhost:8081"
echo "  后端API:  http://localhost:8080"
echo "  Swagger:  http://localhost:8080/swagger-ui.html"
echo
echo "  默认账号: admin"
echo "  默认密码: admin123"
echo
echo "  查看日志: docker-compose logs -f"
echo "  停止服务: docker-compose down"
echo "========================================"
