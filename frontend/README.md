# M-PLAN Frontend

基于 `Vue3 + Element Plus + Vite` 的前端实现，支持本地单机运行，并预留 SpringBoot + SQLite 接口。

## 1. 启动

```bash
cd frontend
npm install
npm run dev
```

## 2. 已实现能力

- 进入系统即开始计时（本次在线时长 + 累计在线时长）
- 阶段化任务系统
- 第一阶段（幽灵债主 1-2 周、猎杀日志 3-4 周）：每天 1 个任务
- 第二阶段（军衔晋升，5 周起）：每周 1 个任务
- 第二阶段启用军衔等级与生存点数
- 用户成长卡片（等级、积分、升级进度）
- 任务列表（创建、完成、删除、阶段标识）
- 本地 mock 数据持久化（`localStorage`）

## 3. 后端接口预留

`src/api` 已做统一抽象，切换后端时关闭 mock 即可：

1. 复制 `.env.example` 为 `.env`
2. 设置 `VITE_USE_MOCK=false`

接口签名：

- `GET /api/user`
- `POST /api/user/usage`
- `GET /api/tasks`
- `POST /api/tasks`
- `POST /api/tasks/{id}/complete`
- `DELETE /api/tasks/{id}`

## 4. 目录结构

```text
src
├─ api
│  ├─ http.js
│  ├─ task.js
│  └─ user.js
├─ components
│  ├─ CampaignCard.vue
│  ├─ TaskDialog.vue
│  ├─ TaskTable.vue
│  └─ UserCard.vue
├─ mock
│  └─ db.js
├─ utils
│  ├─ campaign.js
│  └─ level.js
└─ views
   └─ Home.vue
```
