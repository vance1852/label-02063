# TODO管理系统

基于 Spring Boot 3 + MongoDB + Vue 3 的全栈待办事项管理系统。

## How to Run

### 环境要求

- JDK 17+
- Node.js 18+
- MongoDB 6.0+
- Docker & Docker Compose (可选)

### 方式一：Docker Compose (推荐)

```bash
# 一键启动所有服务
docker-compose up --build -d

# 查看日志
docker-compose logs -f

# 停止服务
docker-compose down
```

### 方式二：本地开发运行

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

## 题目内容

### 项目开发指令：基于Spring Boot+Java+MongoDB的全栈TODO管理系统

#### 一、项目背景与核心目标

开发一个本地化部署的全栈TODO管理系统，核心解决个人待办事项管理、每日复盘需求，同时具备易用性、可扩展性，数据持久化存储在本地MongoDB，前后端完整实现并可本地运行。

#### 二、技术栈强制要求

1. 后端：Spring Boot（最新稳定版）、Java（JDK版本与已配置环境兼容，建议17）、Spring Data MongoDB（操作本地MongoDB）、Spring Web（RESTful接口）、Lombok（简化代码）、Validation（参数校验）；
2. 前端：Vue3 + Vite + Element Plus（组件库）、Axios（请求）、ECharts（数据可视化）、Vue Router（路由）、Pinia（状态管理）；
3. 数据存储：本地MongoDB（无需远程部署，需提供本地连接配置说明）；
4. 运行环境：本地单机运行，提供清晰的启动/部署文档。

#### 三、核心功能

##### 基础核心功能

1. **待办事项管理模块**
   - 基础CRUD：新增、编辑、删除、查询待办
   - 状态管理：未开始/进行中/已完成/已取消
   - 状态筛选：按状态快速筛选

2. **每日小计模块**
   - 自动统计：待办总数/已完成数/完成率
   - 手动小结：每日文字小结
   - 趋势图表：ECharts可视化

##### 扩展功能

1. **待办进阶管理**
   - 优先级管理（高/中/低）
   - 截止日期与提醒
   - 标签分类
   - 重复待办
   - 软删除与回收站

2. **数据管理**
   - 数据导出（Excel/CSV）
   - 数据备份/恢复

3. **用户体验**
   - 本地用户认证
   - 响应式布局
   - 快捷键操作
   - 历史回溯
   - 待办提醒

---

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
├── docs/                    # 文档
├── docker-compose.yml       # Docker编排
└── README.md
```
