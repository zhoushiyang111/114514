## 推箱子（Vue3 + Spring Boot，无数据库）

### 目录结构
- `frontend/`: Vue3 + Vite 前端（推箱子游戏）
- `backend/`: Spring Boot 后端（提供关卡、内存排行榜 API）

### 运行环境
- Node.js 18+（推荐 20+）
- JDK 17+

### 启动后端（Spring Boot）
在项目根目录执行：

```bash
cd backend
mvn spring-boot:run
```

后端默认地址：`http://localhost:8080`

API：
- `GET /api/levels` 获取关卡列表（含网格）
- `GET /api/levels/{id}` 获取单个关卡
- `GET /api/scores` 获取内存排行榜
- `POST /api/scores` 提交通关成绩（内存保存，重启丢失）

### 启动前端（Vue3）
在项目根目录执行：

```bash
cd frontend
npm install
npm run dev
```

前端默认地址：`http://localhost:5173`

### 说明
- 不使用数据库：关卡与排行榜都在后端内存里；刷新/重启后端会重置排行榜。
- 游戏逻辑在前端：后端主要用于“关卡数据/成绩提交”的示例接口，方便后续扩展为有数据库版本。

