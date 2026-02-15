# TODO 待办管理系统

## 本地运行

### 环境要求

- Docker & Docker Compose
- 端口要求：27017 (MongoDB), 8080 (后端), 8081 (前端)

### 启动命令

```bash
docker-compose up -d
```

### 默认账号

- 用户名：admin
- 密码：admin123

### 端口冲突处理

如遇端口冲突，可修改 `docker-compose.yml` 中的端口映射：

```yaml
ports:
  - "新端口:原端口"
```

### MongoDB 配置

- 默认连接：`mongodb://localhost:27017/todo_db`
- 修改位置：`backend/src/main/resources/application.yml` 中的 `spring.data.mongodb.uri`

---

## 功能实现矩阵

| 功能点        | 后端 | 前端 | 状态   | 备注                        |
| ------------- | ---- | ---- | ------ | --------------------------- |
| 待办 CRUD     | ✅   | ✅   | 已实现 |                             |
| 状态管理      | ✅   | ✅   | 已实现 | 未开始/进行中/已完成/已取消 |
| 优先级设置    | ✅   | ✅   | 已实现 | 高/中/低                    |
| 标签分类      | ✅   | ✅   | 已实现 |                             |
| 截止日期      | ✅   | ✅   | 已实现 |                             |
| 待办提醒      | ✅   | ✅   | 已实现 | 自动弹出提醒                |
| 重复任务      | ✅   | ✅   | 已实现 | 每日/每周/每月              |
| 回收站        | ✅   | ✅   | 已实现 | 7天自动清除                 |
| 批量恢复      | ✅   | ✅   | 已实现 |                             |
| 历史回溯      | ✅   | ✅   | 已实现 | 状态变更时间线              |
| 每日小结      | ✅   | ✅   | 已实现 |                             |
| 数据导出      | ✅   | ✅   | 已实现 | JSON格式                    |
| 数据备份/恢复 | ✅   | ✅   | 已实现 |                             |
| 响应式设计    | -    | ✅   | 已实现 | PC/平板/手机                |
| 快捷键        | -    | ✅   | 已实现 | Ctrl+N/S/D                  |
| 记住登录      | ✅   | ✅   | 已实现 | 保存token，非明文密码       |

---

## 快捷键说明

| 快捷键 | 功能     | 适用页面               |
| ------ | -------- | ---------------------- |
| Ctrl+N | 新增待办 | 待办列表               |
| Ctrl+S | 保存     | 弹窗/小结编辑          |
| Ctrl+D | 删除待办 | 待办列表               |
| Enter  | 新增待办 | 待办列表（非输入状态） |
| Esc    | 关闭弹窗 | 全局                   |

---

## "记住登录"功能说明

当前实现为"记住登录状态"：

- 勾选后，token 保存到 localStorage
- 关闭浏览器后再次访问无需重新登录
- **不会保存明文密码**，确保安全性
- 如需真正的"记住账号"功能，可在设置中配置

---

## API 接口

### Swagger 文档

http://localhost:8080/swagger-ui.html

### 接口清单

详见 `docs/api-list.csv`（可用 Excel 打开）

### 主要接口

| 方法 | 路径                         | 说明             |
| ---- | ---------------------------- | ---------------- |
| POST | /api/auth/login              | 用户登录         |
| GET  | /api/todos                   | 获取待办列表     |
| POST | /api/todos                   | 创建待办         |
| PUT  | /api/todos/{id}/status       | 更新状态         |
| GET  | /api/todos/{id}/history      | 获取历史记录     |
| GET  | /api/todos/trash             | 获取回收站       |
| PUT  | /api/todos/trash/restore-all | 批量恢复         |
| GET  | /api/todos/due-soon          | 获取即将到期待办 |

---

## 测试

### 测试用例文档

详见 `docs/test-cases.md`

### API 测试脚本

```bash
# Linux/Mac
cd backend/src/test
./api-test.sh

# Windows PowerShell
cd backend/src/test
./api-test.ps1
```

### HTTP 测试文件

使用 VS Code REST Client 或 IntelliJ HTTP Client：
`backend/src/test/api-test.http`

---

## 技术栈

### 后端

- Java 17 + Spring Boot 3
- MongoDB
- JWT 认证

### 前端

- Vue 3 + Vite
- Element Plus
- Pinia 状态管理

### 部署

- Docker + Docker Compose
- Nginx 反向代理
