# TODO API 自动化测试脚本 (PowerShell)
# 使用方法: .\api-test.ps1

$BASE_URL = "http://localhost:8080/api"
$TOKEN = ""
$TAG_ID = ""
$TODO_ID = ""
$SUMMARY_ID = ""

# 测试计数
$TOTAL = 0
$PASSED = 0
$FAILED = 0

function Print-Result {
    param($TestName, $StatusCode, $Expected)
    
    $script:TOTAL++
    
    if ($StatusCode -eq $Expected) {
        Write-Host "✓ PASS" -ForegroundColor Green -NoNewline
        Write-Host " - $TestName (HTTP $StatusCode)"
        $script:PASSED++
    } else {
        Write-Host "✗ FAIL" -ForegroundColor Red -NoNewline
        Write-Host " - $TestName (Expected: $Expected, Got: $StatusCode)"
        $script:FAILED++
    }
}

Write-Host "=========================================="
Write-Host "       TODO API 自动化测试"
Write-Host "=========================================="
Write-Host ""

# ==================== 认证模块 ====================
Write-Host "[认证模块]" -ForegroundColor Yellow

# 1. 用户登录
try {
    $body = @{username="admin"; password="admin123"} | ConvertTo-Json
    $response = Invoke-WebRequest -Uri "$BASE_URL/auth/login" -Method POST -Body $body -ContentType "application/json" -UseBasicParsing
    $TOKEN = ($response.Content | ConvertFrom-Json).data.token
    Print-Result "用户登录" $response.StatusCode 200
} catch {
    Print-Result "用户登录" $_.Exception.Response.StatusCode.value__ 200
}

# 2. 获取当前用户
try {
    $response = Invoke-WebRequest -Uri "$BASE_URL/auth/current" -Method GET -Headers @{Authorization="Bearer $TOKEN"} -UseBasicParsing
    Print-Result "获取当前用户" $response.StatusCode 200
} catch {
    Print-Result "获取当前用户" $_.Exception.Response.StatusCode.value__ 200
}

# 3. 登出
try {
    $response = Invoke-WebRequest -Uri "$BASE_URL/auth/logout" -Method POST -Headers @{Authorization="Bearer $TOKEN"} -UseBasicParsing
    Print-Result "用户登出" $response.StatusCode 200
} catch {
    Print-Result "用户登出" $_.Exception.Response.StatusCode.value__ 200
}

Write-Host ""

# ==================== 标签模块 ====================
Write-Host "[标签模块]" -ForegroundColor Yellow

# 4. 获取标签列表
try {
    $response = Invoke-WebRequest -Uri "$BASE_URL/tags" -Method GET -Headers @{Authorization="Bearer $TOKEN"} -UseBasicParsing
    Print-Result "获取标签列表" $response.StatusCode 200
} catch {
    Print-Result "获取标签列表" $_.Exception.Response.StatusCode.value__ 200
}

# 5. 创建标签
try {
    $body = @{name="API测试标签"; color="#FF5722"} | ConvertTo-Json
    $response = Invoke-WebRequest -Uri "$BASE_URL/tags" -Method POST -Body $body -ContentType "application/json" -Headers @{Authorization="Bearer $TOKEN"} -UseBasicParsing
    $TAG_ID = ($response.Content | ConvertFrom-Json).data.id
    Print-Result "创建标签" $response.StatusCode 200
} catch {
    Print-Result "创建标签" $_.Exception.Response.StatusCode.value__ 200
}

# 6. 更新标签
if ($TAG_ID) {
    try {
        $body = @{name="更新后的标签"; color="#2196F3"} | ConvertTo-Json
        $response = Invoke-WebRequest -Uri "$BASE_URL/tags/$TAG_ID" -Method PUT -Body $body -ContentType "application/json" -Headers @{Authorization="Bearer $TOKEN"} -UseBasicParsing
        Print-Result "更新标签" $response.StatusCode 200
    } catch {
        Print-Result "更新标签" $_.Exception.Response.StatusCode.value__ 200
    }
}

# 7. 删除标签
if ($TAG_ID) {
    try {
        $response = Invoke-WebRequest -Uri "$BASE_URL/tags/$TAG_ID" -Method DELETE -Headers @{Authorization="Bearer $TOKEN"} -UseBasicParsing
        Print-Result "删除标签" $response.StatusCode 200
    } catch {
        Print-Result "删除标签" $_.Exception.Response.StatusCode.value__ 200
    }
}

Write-Host ""

# ==================== 待办模块 ====================
Write-Host "[待办模块]" -ForegroundColor Yellow

# 8. 获取待办列表
try {
    $response = Invoke-WebRequest -Uri "$BASE_URL/todos?page=0&size=20" -Method GET -Headers @{Authorization="Bearer $TOKEN"} -UseBasicParsing
    Print-Result "获取待办列表" $response.StatusCode 200
} catch {
    Print-Result "获取待办列表" $_.Exception.Response.StatusCode.value__ 200
}

# 9. 获取待办列表(带筛选)
try {
    $response = Invoke-WebRequest -Uri "$BASE_URL/todos?page=0&size=20&status=IN_PROGRESS" -Method GET -Headers @{Authorization="Bearer $TOKEN"} -UseBasicParsing
    Print-Result "获取待办列表(筛选)" $response.StatusCode 200
} catch {
    Print-Result "获取待办列表(筛选)" $_.Exception.Response.StatusCode.value__ 200
}

# 10. 创建待办
try {
    $body = @{title="API测试待办"; description="测试描述"; priority="HIGH"; dueDate="2026-02-28"} | ConvertTo-Json
    $response = Invoke-WebRequest -Uri "$BASE_URL/todos" -Method POST -Body $body -ContentType "application/json" -Headers @{Authorization="Bearer $TOKEN"} -UseBasicParsing
    $TODO_ID = ($response.Content | ConvertFrom-Json).data.id
    Print-Result "创建待办" $response.StatusCode 200
} catch {
    Print-Result "创建待办" $_.Exception.Response.StatusCode.value__ 200
}

# 11. 获取待办详情
if ($TODO_ID) {
    try {
        $response = Invoke-WebRequest -Uri "$BASE_URL/todos/$TODO_ID" -Method GET -Headers @{Authorization="Bearer $TOKEN"} -UseBasicParsing
        Print-Result "获取待办详情" $response.StatusCode 200
    } catch {
        Print-Result "获取待办详情" $_.Exception.Response.StatusCode.value__ 200
    }
}

# 12. 更新待办
if ($TODO_ID) {
    try {
        $body = @{title="更新后的待办"; description="更新后的描述"; priority="MEDIUM"} | ConvertTo-Json
        $response = Invoke-WebRequest -Uri "$BASE_URL/todos/$TODO_ID" -Method PUT -Body $body -ContentType "application/json" -Headers @{Authorization="Bearer $TOKEN"} -UseBasicParsing
        Print-Result "更新待办" $response.StatusCode 200
    } catch {
        Print-Result "更新待办" $_.Exception.Response.StatusCode.value__ 200
    }
}

# 13. 更新待办状态
if ($TODO_ID) {
    try {
        $body = @{status="IN_PROGRESS"} | ConvertTo-Json
        $response = Invoke-WebRequest -Uri "$BASE_URL/todos/$TODO_ID/status" -Method PUT -Body $body -ContentType "application/json" -Headers @{Authorization="Bearer $TOKEN"} -UseBasicParsing
        Print-Result "更新待办状态" $response.StatusCode 200
    } catch {
        Print-Result "更新待办状态" $_.Exception.Response.StatusCode.value__ 200
    }
}

# 14. 获取状态历史
if ($TODO_ID) {
    try {
        $response = Invoke-WebRequest -Uri "$BASE_URL/todos/$TODO_ID/history" -Method GET -Headers @{Authorization="Bearer $TOKEN"} -UseBasicParsing
        Print-Result "获取状态历史" $response.StatusCode 200
    } catch {
        Print-Result "获取状态历史" $_.Exception.Response.StatusCode.value__ 200
    }
}

# 15. 获取即将到期的待办
try {
    $response = Invoke-WebRequest -Uri "$BASE_URL/todos/due-soon" -Method GET -Headers @{Authorization="Bearer $TOKEN"} -UseBasicParsing
    Print-Result "获取即将到期待办" $response.StatusCode 200
} catch {
    Print-Result "获取即将到期待办" $_.Exception.Response.StatusCode.value__ 200
}

# 16. 删除待办(软删除)
if ($TODO_ID) {
    try {
        $response = Invoke-WebRequest -Uri "$BASE_URL/todos/$TODO_ID" -Method DELETE -Headers @{Authorization="Bearer $TOKEN"} -UseBasicParsing
        Print-Result "删除待办(软删除)" $response.StatusCode 200
    } catch {
        Print-Result "删除待办(软删除)" $_.Exception.Response.StatusCode.value__ 200
    }
}

# 17. 获取回收站列表
try {
    $response = Invoke-WebRequest -Uri "$BASE_URL/todos/trash?page=0&size=20" -Method GET -Headers @{Authorization="Bearer $TOKEN"} -UseBasicParsing
    Print-Result "获取回收站列表" $response.StatusCode 200
} catch {
    Print-Result "获取回收站列表" $_.Exception.Response.StatusCode.value__ 200
}

# 18. 恢复待办
if ($TODO_ID) {
    try {
        $response = Invoke-WebRequest -Uri "$BASE_URL/todos/$TODO_ID/restore" -Method PUT -Headers @{Authorization="Bearer $TOKEN"} -UseBasicParsing
        Print-Result "恢复待办" $response.StatusCode 200
    } catch {
        Print-Result "恢复待办" $_.Exception.Response.StatusCode.value__ 200
    }
}

# 19. 彻底删除待办
if ($TODO_ID) {
    try {
        # 先软删除
        Invoke-WebRequest -Uri "$BASE_URL/todos/$TODO_ID" -Method DELETE -Headers @{Authorization="Bearer $TOKEN"} -UseBasicParsing | Out-Null
        # 再彻底删除
        $response = Invoke-WebRequest -Uri "$BASE_URL/todos/$TODO_ID/permanent" -Method DELETE -Headers @{Authorization="Bearer $TOKEN"} -UseBasicParsing
        Print-Result "彻底删除待办" $response.StatusCode 200
    } catch {
        Print-Result "彻底删除待办" $_.Exception.Response.StatusCode.value__ 200
    }
}

Write-Host ""

# ==================== 每日小计模块 ====================
Write-Host "[每日小计模块]" -ForegroundColor Yellow

# 20. 获取今日统计
try {
    $response = Invoke-WebRequest -Uri "$BASE_URL/summaries/today" -Method GET -Headers @{Authorization="Bearer $TOKEN"} -UseBasicParsing
    Print-Result "获取今日统计" $response.StatusCode 200
} catch {
    Print-Result "获取今日统计" $_.Exception.Response.StatusCode.value__ 200
}

# 21. 获取趋势数据(周)
try {
    $response = Invoke-WebRequest -Uri "$BASE_URL/summaries/trend?type=week" -Method GET -Headers @{Authorization="Bearer $TOKEN"} -UseBasicParsing
    Print-Result "获取趋势数据(周)" $response.StatusCode 200
} catch {
    Print-Result "获取趋势数据(周)" $_.Exception.Response.StatusCode.value__ 200
}

# 22. 获取趋势数据(月)
try {
    $response = Invoke-WebRequest -Uri "$BASE_URL/summaries/trend?type=month" -Method GET -Headers @{Authorization="Bearer $TOKEN"} -UseBasicParsing
    Print-Result "获取趋势数据(月)" $response.StatusCode 200
} catch {
    Print-Result "获取趋势数据(月)" $_.Exception.Response.StatusCode.value__ 200
}

# 23. 获取小计列表
try {
    $response = Invoke-WebRequest -Uri "$BASE_URL/summaries?startDate=2026-02-01&endDate=2026-02-28" -Method GET -Headers @{Authorization="Bearer $TOKEN"} -UseBasicParsing
    Print-Result "获取小计列表" $response.StatusCode 200
} catch {
    Print-Result "获取小计列表" $_.Exception.Response.StatusCode.value__ 200
}

# 24. 保存每日小结
try {
    $body = @{summaryDate="2026-02-14"; summary="API测试小结"} | ConvertTo-Json
    $response = Invoke-WebRequest -Uri "$BASE_URL/summaries" -Method POST -Body $body -ContentType "application/json" -Headers @{Authorization="Bearer $TOKEN"} -UseBasicParsing
    $SUMMARY_ID = ($response.Content | ConvertFrom-Json).data.id
    Print-Result "保存每日小结" $response.StatusCode 200
} catch {
    Print-Result "保存每日小结" $_.Exception.Response.StatusCode.value__ 200
}

# 25. 更新小结
if ($SUMMARY_ID) {
    try {
        $body = @{summary="更新后的小结"} | ConvertTo-Json
        $response = Invoke-WebRequest -Uri "$BASE_URL/summaries/$SUMMARY_ID" -Method PUT -Body $body -ContentType "application/json" -Headers @{Authorization="Bearer $TOKEN"} -UseBasicParsing
        Print-Result "更新小结" $response.StatusCode 200
    } catch {
        Print-Result "更新小结" $_.Exception.Response.StatusCode.value__ 200
    }
}

# 26. 删除小结
if ($SUMMARY_ID) {
    try {
        $response = Invoke-WebRequest -Uri "$BASE_URL/summaries/$SUMMARY_ID" -Method DELETE -Headers @{Authorization="Bearer $TOKEN"} -UseBasicParsing
        Print-Result "删除小结" $response.StatusCode 200
    } catch {
        Print-Result "删除小结" $_.Exception.Response.StatusCode.value__ 200
    }
}

Write-Host ""

# ==================== 数据管理模块 ====================
Write-Host "[数据管理模块]" -ForegroundColor Yellow

# 27. 导出数据(Excel)
try {
    $response = Invoke-WebRequest -Uri "$BASE_URL/data/export?format=excel&startDate=2026-02-01&endDate=2026-02-28" -Method GET -Headers @{Authorization="Bearer $TOKEN"} -UseBasicParsing
    Print-Result "导出数据(Excel)" $response.StatusCode 200
} catch {
    Print-Result "导出数据(Excel)" $_.Exception.Response.StatusCode.value__ 200
}

# 28. 导出数据(CSV)
try {
    $response = Invoke-WebRequest -Uri "$BASE_URL/data/export?format=csv&startDate=2026-02-01&endDate=2026-02-28" -Method GET -Headers @{Authorization="Bearer $TOKEN"} -UseBasicParsing
    Print-Result "导出数据(CSV)" $response.StatusCode 200
} catch {
    Print-Result "导出数据(CSV)" $_.Exception.Response.StatusCode.value__ 200
}

# 29. 备份数据
try {
    $response = Invoke-WebRequest -Uri "$BASE_URL/data/backup" -Method POST -Headers @{Authorization="Bearer $TOKEN"} -UseBasicParsing
    Print-Result "备份数据" $response.StatusCode 200
} catch {
    Print-Result "备份数据" $_.Exception.Response.StatusCode.value__ 200
}

Write-Host ""
Write-Host "=========================================="
Write-Host "              测试结果汇总"
Write-Host "=========================================="
Write-Host "总计: $TOTAL | " -NoNewline
Write-Host "通过: $PASSED" -ForegroundColor Green -NoNewline
Write-Host " | " -NoNewline
Write-Host "失败: $FAILED" -ForegroundColor Red
Write-Host ""

if ($FAILED -eq 0) {
    Write-Host "所有测试通过！" -ForegroundColor Green
} else {
    Write-Host "有 $FAILED 个测试失败" -ForegroundColor Red
}
