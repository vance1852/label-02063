#!/bin/bash

echo "========================================"
echo "  TODO管理系统 - 一键启动"
echo "========================================"
echo

# 检查Docker是否运行
if ! docker info > /dev/null 2>&1; then
    echo "[错误] Docker未运行，请先启动Docker"
    exit 1
fi

echo "[1/4] 停止旧容器..."
docker-compose down 2>/dev/null

echo "[2/4] 清理旧镜像（可选）..."
# docker-compose down --rmi local 2>/dev/null

echo "[3/4] 构建并启动服务..."
docker-compose up --build -d

if [ $? -ne 0 ]; then
    echo "[错误] 启动失败，请检查日志"
    docker-compose logs
    exit 1
fi

echo "[4/4] 等待服务就绪..."
echo

# 等待后端健康检查通过
count=0
max=60

while [ $count -lt $max ]; do
    sleep 2
    count=$((count + 2))
    
    # 检查后端健康状态
    if curl -s -f http://localhost:8080/actuator/health > /dev/null 2>&1; then
        echo
        echo "========================================"
        echo "  启动成功！"
        echo "========================================"
        echo
        echo "  前端地址: http://localhost:8081"
        echo "  后端API:  http://localhost:8080"
        echo "  Swagger:  http://localhost:8080/swagger-ui.html"
        echo
        echo "  默认账号: admin / admin123"
        echo
        echo "  查看日志: docker-compose logs -f"
        echo "  停止服务: docker-compose down"
        echo "========================================"
        exit 0
    fi
    
    echo "等待服务启动... ${count}/${max}秒"
done

echo
echo "[警告] 服务启动超时，请检查日志"
docker-compose logs --tail=50
exit 1
