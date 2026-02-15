# TODO管理系统 - 项目设计文档

## 一、系统架构

```mermaid
flowchart TD
    subgraph Frontend["前端 (Vue3 + Element Plus)"]
        A[登录页] --> B[主页面]
        B --> C[待办管理]
        B --> D[每日小计]
        B --> E[数据管理]
        B --> F[回收站]
        C --> C1[待办列表]
        C --> C2[标签管理]
        D --> D1[统计卡片]
        D --> D2[趋势图表]
        D --> D3[每日小结]
    end

    subgraph Backend["后端 (Spring Boot 3)"]
        G[Controller层] --> H[Service层]
        H --> I[Repository层]
        I --> J[(MongoDB)]
    end

    Frontend -->|HTTP/REST| Backend
```

## 二、数据模型 (ER图)

```mermaid
erDiagram
    USER {
        string id PK
        string username UK
        string password
        string salt
        datetime createdAt
        datetime lastLoginAt
    }

    TODO {
        string id PK
        string title
        string description
        string status
        string priority
        datetime dueDate
        datetime createdAt
        datetime completedAt
        datetime deletedAt
        boolean isDeleted
        string repeatType
        string repeatSourceId
        array tags
        array statusHistory
    }

    TAG {
        string id PK
        string name UK
        string color
        datetime createdAt
    }

    DAILY_SUMMARY {
        string id PK
        date date UK
        int totalCount
        int completedCount
        double completionRate
        string summary
        array topTodos
        datetime createdAt
        datetime updatedAt
    }

    USER ||--o{ TODO : creates
    TODO }o--o{ TAG : has
    USER ||--o{ DAILY_SUMMARY : writes
```

## 三、接口清单

### 1. AuthController - 认证接口

| 方法 | 路径               | 描述         |
| ---- | ------------------ | ------------ |
| POST | /api/auth/login    | 用户登录     |
| POST | /api/auth/logout   | 用户登出     |
| POST | /api/auth/setup    | 初始化密码   |
| GET  | /api/auth/status   | 检查认证状态 |
| PUT  | /api/auth/password | 修改密码     |

### 2. TodoController - 待办管理接口

| 方法   | 路径                      | 描述                   |
| ------ | ------------------------- | ---------------------- |
| GET    | /api/todos                | 获取待办列表(支持筛选) |
| GET    | /api/todos/{id}           | 获取待办详情           |
| POST   | /api/todos                | 创建待办               |
| PUT    | /api/todos/{id}           | 更新待办               |
| PATCH  | /api/todos/{id}/status    | 更新待办状态           |
| DELETE | /api/todos/{id}           | 软删除待办             |
| GET    | /api/todos/trash          | 获取回收站列表         |
| POST   | /api/todos/{id}/restore   | 恢复待办               |
| DELETE | /api/todos/{id}/permanent | 永久删除               |
| DELETE | /api/todos/trash/clear    | 清空回收站             |
| POST   | /api/todos/batch/restore  | 批量恢复               |

### 3. TagController - 标签管理接口

| 方法   | 路径           | 描述         |
| ------ | -------------- | ------------ |
| GET    | /api/tags      | 获取所有标签 |
| POST   | /api/tags      | 创建标签     |
| PUT    | /api/tags/{id} | 更新标签     |
| DELETE | /api/tags/{id} | 删除标签     |

### 4. DailySummaryController - 每日小计接口

| 方法 | 路径                              | 描述             |
| ---- | --------------------------------- | ---------------- |
| GET  | /api/daily-summary                | 获取每日小计列表 |
| GET  | /api/daily-summary/{date}         | 获取指定日期小计 |
| GET  | /api/daily-summary/today          | 获取今日小计     |
| PUT  | /api/daily-summary/{date}/summary | 更新每日小结     |
| GET  | /api/daily-summary/trend          | 获取趋势数据     |

### 5. DataController - 数据管理接口

| 方法 | 路径                       | 描述         |
| ---- | -------------------------- | ------------ |
| GET  | /api/data/export/todos     | 导出待办数据 |
| GET  | /api/data/export/summaries | 导出小计数据 |
| POST | /api/data/backup           | 创建数据备份 |
| POST | /api/data/restore          | 恢复数据     |
| GET  | /api/data/backups          | 获取备份列表 |

## 四、UI/UX 规范

### 色彩系统

- 主色调: #409EFF (Element Plus 默认蓝)
- 成功色: #67C23A
- 警告色: #E6A23C
- 危险色: #F56C6C
- 信息色: #909399
- 背景色: #F5F7FA
- 卡片背景: #FFFFFF
- 边框色: #EBEEF5

### 优先级颜色

- 高优先级: #F56C6C (红色)
- 中优先级: #E6A23C (橙色)
- 低优先级: #67C23A (绿色)

### 状态颜色

- 未开始: #909399 (灰色)
- 进行中: #409EFF (蓝色)
- 已完成: #67C23A (绿色)
- 已取消: #C0C4CC (浅灰)

### 间距规范

- 页面边距: 24px
- 卡片间距: 16px
- 元素间距: 8px
- 卡片圆角: 8px
- 按钮圆角: 4px

### 字体规范

- 标题字号: 20px / 18px / 16px
- 正文字号: 14px
- 辅助文字: 12px
- 字体: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial
