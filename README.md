# TODO管理系统

基于 Spring Boot 3 + MongoDB + Vue 3 的全栈待办事项管理系统。

## 功能特性

### 核心功能

- ✅ 待办事项 CRUD（新增、编辑、删除、查询）
- ✅ 状态管理（未开始/进行中/已完成/已取消）
- ✅ 状态筛选（默认显示未完成待办）
- ✅ 每日小计（自动统计 + 手动小结）
- ✅ 趋势图表（ECharts 可视化）

### 扩展功能

- ✅ 优先级管理（高/中/低）
- ✅ 截止日期与提醒（登录自动弹出提醒）
- ✅ 标签分类管理
- ✅ 重复待办（每日/每周/每月）
- ✅ 软删除与回收站（支持批量恢复）
- ✅ 数据导出（Excel/CSV）
- ✅ 数据备份/恢复（JSON格式）
- ✅ 本地用户认证（JWT）
- ✅ 响应式布局（PC/平板/手机）
- ✅ 快捷键操作（Ctrl+N新增、Ctrl+D删除、Ctrl+S保存）
- ✅ 历史回溯（查看待办状态修改历史）

## How to Run

### 环境要求

- JDK 17+
- Node.js 18+
- MongoDB 6.0+
- Docker & Docker Compose (推荐)

### 方式一：一键启动脚本 (推荐)

```bash
# Windows
start.bat

# Linux / macOS
chmod +x start.sh
./start.sh
```

### 方式二：Docker Compose

```bash
# 一键启动所有服务
docker-compose up --build -d

# 查看日志
docker-compose logs -f

# 停止服务
docker-compose down
```

### 网络问题解决

如果构建时遇到网络超时（npm install 或 maven 下载失败），Dockerfile 已配置国内镜像：

- npm: npmmirror.com（淘宝镜像）
- maven: maven.aliyun.com（阿里云镜像）

如仍有问题，可尝试：

```bash
# 清除Docker构建缓存后重试
docker builder prune -f
docker-compose build --no-cache
docker-compose up -d
```

### 方式三：本地开发运行

#### 1. 启动 MongoDB

```bash
# 使用 Docker 启动 MongoDB
docker run -d --name mongodb -p 27017:27017 mongo:6.0

# 或使用本地安装的 MongoDB
mongod --dbpath /your/data/path
```

#### 2. 启动后端

```bash
cd backend
./mvnw spring-boot:run

# Windows
mvnw.cmd spring-boot:run
```

#### 3. 启动前端

```bash
cd frontend-user
npm install
npm run dev
```

## Services

| 服务        | 地址                                  | 说明                 |
| ----------- | ------------------------------------- | -------------------- |
| 前端应用    | http://localhost:8081                 | Vue3 用户界面        |
| 后端API     | http://localhost:8080                 | Spring Boot REST API |
| Swagger文档 | http://localhost:8080/swagger-ui.html | API文档              |
| MongoDB     | localhost:27017                       | 数据库               |

## 测试账号

系统启动后会自动创建默认账号：

- 用户名: `admin`
- 密码: `admin123`

## MongoDB 配置说明

### 默认连接

```
mongodb://localhost:27017/todo_db
```

### 修改配置

在 `backend/src/main/resources/application.yml` 中调整：

```yaml
spring:
  data:
    mongodb:
      uri: mongodb://localhost:27017/todo_db
```

### 端口冲突处理

如果 27017 端口被占用，可以：

1. 修改 `docker-compose.yml` 中的端口映射
2. 或修改 `application.yml` 中的连接 URI

## 快捷键

| 快捷键   | 功能     | 页面     |
| -------- | -------- | -------- |
| Ctrl + N | 新增待办 | 待办列表 |
| Ctrl + D | 删除待办 | 待办列表 |
| Ctrl + S | 保存小结 | 每日小计 |

## API 接口

### 认证接口

| 方法 | 路径               | 说明         |
| ---- | ------------------ | ------------ |
| POST | /api/auth/login    | 用户登录     |
| GET  | /api/auth/current  | 获取当前用户 |
| PUT  | /api/auth/password | 修改密码     |
| POST | /api/auth/logout   | 登出         |

### 待办接口

| 方法   | 路径                         | 说明               |
| ------ | ---------------------------- | ------------------ |
| GET    | /api/todos                   | 获取待办列表       |
| GET    | /api/todos/{id}              | 获取待办详情       |
| POST   | /api/todos                   | 创建待办           |
| PUT    | /api/todos/{id}              | 更新待办           |
| PUT    | /api/todos/{id}/status       | 更新待办状态       |
| DELETE | /api/todos/{id}              | 删除待办（软删除） |
| GET    | /api/todos/{id}/history      | 获取待办历史       |
| GET    | /api/todos/trash             | 获取回收站列表     |
| PUT    | /api/todos/{id}/restore      | 恢复待办           |
| PUT    | /api/todos/trash/restore-all | 批量恢复所有       |
| DELETE | /api/todos/{id}/permanent    | 永久删除           |
| DELETE | /api/todos/trash/clear       | 清空回收站         |
| GET    | /api/todos/due-soon          | 获取即将到期待办   |

### 标签接口

| 方法   | 路径           | 说明         |
| ------ | -------------- | ------------ |
| GET    | /api/tags      | 获取标签列表 |
| POST   | /api/tags      | 创建标签     |
| PUT    | /api/tags/{id} | 更新标签     |
| DELETE | /api/tags/{id} | 删除标签     |

### 每日小计接口

| 方法   | 路径                 | 说明         |
| ------ | -------------------- | ------------ |
| GET    | /api/summaries       | 获取小计列表 |
| GET    | /api/summaries/today | 获取今日统计 |
| GET    | /api/summaries/trend | 获取趋势数据 |
| POST   | /api/summaries       | 保存小结     |
| PUT    | /api/summaries/{id}  | 更新小结     |
| DELETE | /api/summaries/{id}  | 删除小结     |

### 数据管理接口

| 方法 | 路径              | 说明                  |
| ---- | ----------------- | --------------------- |
| GET  | /api/data/export  | 导出数据（Excel/CSV） |
| GET  | /api/data/backup  | 备份数据（JSON）      |
| POST | /api/data/restore | 恢复数据              |

## 项目结构

```
todo-system/
├── backend/                 # Spring Boot 后端
│   ├── src/main/java/
│   │   └── com/todo/
│   │       ├── config/      # 配置类
│   │       ├── controller/  # 控制器
│   │       ├── service/     # 服务层
│   │       ├── repository/  # 数据访问层
│   │       ├── entity/      # 实体类
│   │       ├── dto/         # 数据传输对象
│   │       ├── exception/   # 异常处理
│   │       └── util/        # 工具类
│   └── Dockerfile
├── frontend-user/           # Vue3 前端
│   ├── src/
│   │   ├── api/            # API接口
│   │   ├── components/     # 通用组件
│   │   ├── views/          # 页面视图
│   │   ├── stores/         # Pinia状态
│   │   ├── router/         # 路由配置
│   │   └── styles/         # 样式文件
│   └── Dockerfile
├── docker-compose.yml       # Docker编排
└── README.md
```

## 技术栈

### 后端

- Spring Boot 3.2
- Spring Data MongoDB
- Spring Web (RESTful)
- JWT 认证
- Lombok
- Validation
- Swagger/OpenAPI

### 前端

- Vue 3 + Composition API
- Vite
- Element Plus
- Axios
- ECharts
- Vue Router
- Pinia
- Day.js

### 数据库

- MongoDB 6.0+

## 记住登录说明

"记住登录"功能通过调整 JWT Token 有效期实现：

- 勾选"记住登录"：Token 有效期 7 天，存储在 localStorage
- 不勾选：Token 有效期 1 天，存储在 sessionStorage（关闭浏览器后失效）

不会保存明文密码，安全可靠。

## 交付物清单

- `docs/api-list.csv` - 接口清单（Excel兼容格式，与后端实现一致）
- `docs/test-cases.csv` - 功能测试用例（测试步骤与预期结果，Excel兼容格式）
- `start.bat` / `start.sh` - 一键启动脚本
- Swagger 在线文档：http://localhost:8080/swagger-ui.html
