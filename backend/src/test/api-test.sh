#!/bin/bash

# TODO API 自动化测试脚本
# 使用方法: bash api-test.sh

BASE_URL="http://localhost:8080/api"
TOKEN=""
TAG_ID=""
TODO_ID=""
SUMMARY_ID=""

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 测试计数
TOTAL=0
PASSED=0
FAILED=0

# 打印测试结果
print_result() {
    local test_name=$1
    local status_code=$2
    local expected=$3
    
    TOTAL=$((TOTAL + 1))
    
    if [ "$status_code" -eq "$expected" ]; then
        echo -e "${GREEN}✓ PASS${NC} - $test_name (HTTP $status_code)"
        PASSED=$((PASSED + 1))
    else
        echo -e "${RED}✗ FAIL${NC} - $test_name (Expected: $expected, Got: $status_code)"
        FAILED=$((FAILED + 1))
    fi
}

echo "=========================================="
echo "       TODO API 自动化测试"
echo "=========================================="
echo ""

# ==================== 认证模块 ====================
echo -e "${YELLOW}[认证模块]${NC}"

# 1. 用户登录
response=$(curl -s -w "\n%{http_code}" -X POST "$BASE_URL/auth/login" \
    -H "Content-Type: application/json" \
    -d '{"username":"admin","password":"admin123"}')
status_code=$(echo "$response" | tail -n1)
body=$(echo "$response" | sed '$d')
TOKEN=$(echo "$body" | grep -o '"token":"[^"]*"' | cut -d'"' -f4)
print_result "用户登录" "$status_code" 200

# 2. 获取当前用户
status_code=$(curl -s -o /dev/null -w "%{http_code}" -X GET "$BASE_URL/auth/current" \
    -H "Authorization: Bearer $TOKEN")
print_result "获取当前用户" "$status_code" 200

# 3. 登出
status_code=$(curl -s -o /dev/null -w "%{http_code}" -X POST "$BASE_URL/auth/logout" \
    -H "Authorization: Bearer $TOKEN")
print_result "用户登出" "$status_code" 200

echo ""

# ==================== 标签模块 ====================
echo -e "${YELLOW}[标签模块]${NC}"

# 4. 获取标签列表
status_code=$(curl -s -o /dev/null -w "%{http_code}" -X GET "$BASE_URL/tags" \
    -H "Authorization: Bearer $TOKEN")
print_result "获取标签列表" "$status_code" 200

# 5. 创建标签
response=$(curl -s -w "\n%{http_code}" -X POST "$BASE_URL/tags" \
    -H "Authorization: Bearer $TOKEN" \
    -H "Content-Type: application/json" \
    -d '{"name":"API测试标签","color":"#FF5722"}')
status_code=$(echo "$response" | tail -n1)
body=$(echo "$response" | sed '$d')
TAG_ID=$(echo "$body" | grep -o '"id":"[^"]*"' | head -1 | cut -d'"' -f4)
print_result "创建标签" "$status_code" 200

# 6. 更新标签
if [ -n "$TAG_ID" ]; then
    status_code=$(curl -s -o /dev/null -w "%{http_code}" -X PUT "$BASE_URL/tags/$TAG_ID" \
        -H "Authorization: Bearer $TOKEN" \
        -H "Content-Type: application/json" \
        -d '{"name":"更新后的标签","color":"#9C27B0"}')
    print_result "更新标签" "$status_code" 200
fi

# 7. 删除标签
if [ -n "$TAG_ID" ]; then
    status_code=$(curl -s -o /dev/null -w "%{http_code}" -X DELETE "$BASE_URL/tags/$TAG_ID" \
        -H "Authorization: Bearer $TOKEN")
    print_result "删除标签" "$status_code" 200
fi

echo ""

# ==================== 待办模块 ====================
echo -e "${YELLOW}[待办模块]${NC}"

# 8. 获取待办列表
status_code=$(curl -s -o /dev/null -w "%{http_code}" -X GET "$BASE_URL/todos?page=0&size=10" \
    -H "Authorization: Bearer $TOKEN")
print_result "获取待办列表" "$status_code" 200

# 9. 按状态筛选
status_code=$(curl -s -o /dev/null -w "%{http_code}" -X GET "$BASE_URL/todos?status=NOT_STARTED" \
    -H "Authorization: Bearer $TOKEN")
print_result "按状态筛选待办" "$status_code" 200

# 10. 按优先级筛选
status_code=$(curl -s -o /dev/null -w "%{http_code}" -X GET "$BASE_URL/todos?priority=HIGH" \
    -H "Authorization: Bearer $TOKEN")
print_result "按优先级筛选待办" "$status_code" 200

# 11. 创建待办
response=$(curl -s -w "\n%{http_code}" -X POST "$BASE_URL/todos" \
    -H "Authorization: Bearer $TOKEN" \
    -H "Content-Type: application/json" \
    -d '{"title":"API测试待办","description":"测试描述","priority":"HIGH","dueDate":"2026-02-20"}')
status_code=$(echo "$response" | tail -n1)
body=$(echo "$response" | sed '$d')
TODO_ID=$(echo "$body" | grep -o '"id":"[^"]*"' | head -1 | cut -d'"' -f4)
print_result "创建待办" "$status_code" 200

# 12. 获取待办详情
if [ -n "$TODO_ID" ]; then
    status_code=$(curl -s -o /dev/null -w "%{http_code}" -X GET "$BASE_URL/todos/$TODO_ID" \
        -H "Authorization: Bearer $TOKEN")
    print_result "获取待办详情" "$status_code" 200
fi

# 13. 更新待办
if [ -n "$TODO_ID" ]; then
    status_code=$(curl -s -o /dev/null -w "%{http_code}" -X PUT "$BASE_URL/todos/$TODO_ID" \
        -H "Authorization: Bearer $TOKEN" \
        -H "Content-Type: application/json" \
        -d '{"title":"更新后的待办","description":"更新后的描述","priority":"MEDIUM","dueDate":"2026-02-25"}')
    print_result "更新待办" "$status_code" 200
fi

# 14. 更新待办状态
if [ -n "$TODO_ID" ]; then
    status_code=$(curl -s -o /dev/null -w "%{http_code}" -X PUT "$BASE_URL/todos/$TODO_ID/status" \
        -H "Authorization: Bearer $TOKEN" \
        -H "Content-Type: application/json" \
        -d '{"status":"IN_PROGRESS"}')
    print_result "更新待办状态" "$status_code" 200
fi

# 15. 获取状态历史
if [ -n "$TODO_ID" ]; then
    status_code=$(curl -s -o /dev/null -w "%{http_code}" -X GET "$BASE_URL/todos/$TODO_ID/history" \
        -H "Authorization: Bearer $TOKEN")
    print_result "获取状态历史" "$status_code" 200
fi

# 16. 获取即将到期的待办
status_code=$(curl -s -o /dev/null -w "%{http_code}" -X GET "$BASE_URL/todos/due-soon" \
    -H "Authorization: Bearer $TOKEN")
print_result "获取即将到期待办" "$status_code" 200

# 17. 删除待办(软删除)
if [ -n "$TODO_ID" ]; then
    status_code=$(curl -s -o /dev/null -w "%{http_code}" -X DELETE "$BASE_URL/todos/$TODO_ID" \
        -H "Authorization: Bearer $TOKEN")
    print_result "软删除待办" "$status_code" 200
fi

# 18. 获取回收站
status_code=$(curl -s -o /dev/null -w "%{http_code}" -X GET "$BASE_URL/todos/trash" \
    -H "Authorization: Bearer $TOKEN")
print_result "获取回收站" "$status_code" 200

# 19. 恢复待办
if [ -n "$TODO_ID" ]; then
    status_code=$(curl -s -o /dev/null -w "%{http_code}" -X PUT "$BASE_URL/todos/$TODO_ID/restore" \
        -H "Authorization: Bearer $TOKEN")
    print_result "恢复待办" "$status_code" 200
fi

# 20. 彻底删除待办
if [ -n "$TODO_ID" ]; then
    status_code=$(curl -s -o /dev/null -w "%{http_code}" -X DELETE "$BASE_URL/todos/$TODO_ID/permanent" \
        -H "Authorization: Bearer $TOKEN")
    print_result "彻底删除待办" "$status_code" 200
fi

echo ""

# ==================== 每日小计模块 ====================
echo -e "${YELLOW}[每日小计模块]${NC}"

# 21. 获取今日统计
status_code=$(curl -s -o /dev/null -w "%{http_code}" -X GET "$BASE_URL/summaries/today" \
    -H "Authorization: Bearer $TOKEN")
print_result "获取今日统计" "$status_code" 200

# 22. 获取趋势数据-周
status_code=$(curl -s -o /dev/null -w "%{http_code}" -X GET "$BASE_URL/summaries/trend?type=week" \
    -H "Authorization: Bearer $TOKEN")
print_result "获取周趋势数据" "$status_code" 200

# 23. 获取趋势数据-月
status_code=$(curl -s -o /dev/null -w "%{http_code}" -X GET "$BASE_URL/summaries/trend?type=month" \
    -H "Authorization: Bearer $TOKEN")
print_result "获取月趋势数据" "$status_code" 200

# 24. 获取小计列表
status_code=$(curl -s -o /dev/null -w "%{http_code}" -X GET "$BASE_URL/summaries?startDate=2026-02-01&endDate=2026-02-28" \
    -H "Authorization: Bearer $TOKEN")
print_result "获取小计列表" "$status_code" 200

# 25. 保存每日小结
response=$(curl -s -w "\n%{http_code}" -X POST "$BASE_URL/summaries" \
    -H "Authorization: Bearer $TOKEN" \
    -H "Content-Type: application/json" \
    -d '{"summaryDate":"2026-02-14","summary":"API测试小结"}')
status_code=$(echo "$response" | tail -n1)
body=$(echo "$response" | sed '$d')
SUMMARY_ID=$(echo "$body" | grep -o '"id":"[^"]*"' | head -1 | cut -d'"' -f4)
print_result "保存每日小结" "$status_code" 200

# 26. 更新小结
if [ -n "$SUMMARY_ID" ]; then
    status_code=$(curl -s -o /dev/null -w "%{http_code}" -X PUT "$BASE_URL/summaries/$SUMMARY_ID" \
        -H "Authorization: Bearer $TOKEN" \
        -H "Content-Type: application/json" \
        -d '{"summary":"更新后的小结内容"}')
    print_result "更新小结" "$status_code" 200
fi

# 27. 删除小结
if [ -n "$SUMMARY_ID" ]; then
    status_code=$(curl -s -o /dev/null -w "%{http_code}" -X DELETE "$BASE_URL/summaries/$SUMMARY_ID" \
        -H "Authorization: Bearer $TOKEN")
    print_result "删除小结" "$status_code" 200
fi

echo ""

# ==================== 数据管理模块 ====================
echo -e "${YELLOW}[数据管理模块]${NC}"

# 28. 导出Excel
status_code=$(curl -s -o /dev/null -w "%{http_code}" -X GET "$BASE_URL/data/export?format=excel&startDate=2026-02-01&endDate=2026-02-28" \
    -H "Authorization: Bearer $TOKEN")
print_result "导出Excel" "$status_code" 200

# 29. 导出CSV
status_code=$(curl -s -o /dev/null -w "%{http_code}" -X GET "$BASE_URL/data/export?format=csv&startDate=2026-02-01&endDate=2026-02-28" \
    -H "Authorization: Bearer $TOKEN")
print_result "导出CSV" "$status_code" 200

# 30. 备份数据
status_code=$(curl -s -o /dev/null -w "%{http_code}" -X POST "$BASE_URL/data/backup" \
    -H "Authorization: Bearer $TOKEN")
print_result "备份数据" "$status_code" 200

echo ""
echo "=========================================="
echo "              测试结果汇总"
echo "=========================================="
echo -e "总计: $TOTAL | ${GREEN}通过: $PASSED${NC} | ${RED}失败: $FAILED${NC}"
echo ""

if [ $FAILED -eq 0 ]; then
    echo -e "${GREEN}所有测试通过！${NC}"
    exit 0
else
    echo -e "${RED}有 $FAILED 个测试失败${NC}"
    exit 1
fi
