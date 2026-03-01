# 第一阶段：MVP 设计文档 - 自定义任务 + 积分升级系统（本地化应用）

## 系统架构设计


浏览器  
  
↓  
  
Vue3 + ElementPlus  
  
↓  
  
REST API  
  
↓  
  
SpringBoot  
  
↓  
  
SQLite（本地文件 task.db）

```

---

## 一、数据库设计（SQLite）

### 1. 用户表（单用户）

```sql
CREATE TABLE user (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username TEXT NOT NULL,
    total_points INTEGER DEFAULT 0,
    level INTEGER DEFAULT 1,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);
```

- **MVP 只允许一个用户**
- 启动时如果没有数据自动初始化一条默认用户

### 2. 任务表

```
CREATE TABLE task (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    title TEXT NOT NULL,
    description TEXT,
    points INTEGER NOT NULL,
    status INTEGER DEFAULT 0, -- 0=未完成 1=已完成
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    completed_at DATETIME
);
```

---

## 二、等级规则设计

### 等级规则（固定写死，后续可改配置化）


| 等级  | 所需总积分 |
| --- | ----- |
| 1   | 0     |
| 2   | 100   |
| 3   | 300   |
| 4   | 600   |
| 5   | 1000  |


### 等级计算逻辑

```
public int calculateLevel(int totalPoints) {
    if (totalPoints < 100) return 1;
    if (totalPoints < 300) return 2;
    if (totalPoints < 600) return 3;
    if (totalPoints < 1000) return 4;
    return 5;
}
```

---

## 三、后端设计（SpringBoot）

### 1. 项目结构

```
com.yourname.growth
 ├── controller
 ├── service
 ├── mapper
 ├── entity
 ├── config
 └── GrowthApplication
```

### 2. SQLite 配置

```
spring:
  datasource:
    url: jdbc:sqlite:task.db
    driver-class-name: org.sqlite.JDBC

mybatis:
  mapper-locations: classpath:mapper/*.xml
```

#### 依赖：

```
<dependency>
    <groupId>org.xerial</groupId>
    <artifactId>sqlite-jdbc</artifactId>
</dependency>
```

### 3. API 设计

#### ① 获取用户信息

```
GET /api/user
```

返回：

```
{
  "username": "默认用户",
  "totalPoints": 120,
  "level": 2
}
```

#### ② 获取任务列表

```
GET /api/tasks
```

#### ③ 新建任务

```
POST /api/tasks
```

请求体：

```
{
  "title": "学习Spring",
  "description": "学习1小时",
  "points": 50
}
```

#### ④ 完成任务

```
POST /api/tasks/{id}/complete
```

逻辑：

- 修改任务状态
- 增加用户 total_points
- 重新计算等级

#### ⑤ 删除任务

```
DELETE /api/tasks/{id}
```

---

## 四、前端设计（Vue3 + ElementPlus）

### 页面结构

```
首页
 ├── 用户信息卡片（等级 + 积分进度条）
 ├── 新建任务按钮
 ├── 任务列表
```

#### 1. 用户信息卡片

使用：

- `el-card`
- `el-progress`

展示：

- 当前等级
- 当前总积分
- 升级还需多少积分

示例逻辑：

```
progress = totalPoints / nextLevelPoints * 100
```

#### 2. 任务列表

使用：

- `el-table`
- `el-button`
- `el-tag`

列：

- 任务标题
- 积分
- 状态
- 操作（完成 / 删除）

#### 3. 新建任务弹窗

使用：

- `el-dialog`
- `el-form`

字段：

- title
- description
- points

---

## 五、核心业务流程

#### 1. 创建任务流程

```
用户填写表单
   ↓
POST /api/tasks
   ↓
数据库插入
   ↓
刷新列表
```

#### 2. 完成任务流程

```
点击完成
   ↓
POST /api/tasks/{id}/complete
   ↓
更新任务状态
   ↓
增加用户积分
   ↓
计算等级
   ↓
返回最新用户信息
   ↓
刷新页面
```

---

## 六、升级进度计算逻辑

示例：

```
public int nextLevelPoints(int level) {
    switch(level) {
        case 1: return 100;
        case 2: return 300;
        case 3: return 600;
        case 4: return 1000;
        default: return 1000;
    }
}
```

前端计算：

```
progressPercent = totalPoints / nextLevelPoints * 100
```

---

## 七、前端目录结构建议

```
src
 ├── api
 │     ├── user.js
 │     └── task.js
 ├── views
 │     └── Home.vue
 ├── components
 │     ├── UserCard.vue
 │     └── TaskDialog.vue
 └── App.vue
```

---

## 八、第一阶段验收标准

当满足以下条件时，第一阶段完成：

- 能创建任务
- 能完成任务
- 完成任务自动加积分
- 等级自动变化
- 关闭程序后数据不丢失
- 别人复制整个文件夹也能运行

---

## 九、第一阶段核心价值

你会得到：

- 一个完整可运行的单机产品
- 一个真正闭环的系统
- 一个可继续扩展的基础架构

---

## 十、下一步可以做什么？

第二阶段可以增加：

- 成就系统
- 连续签到奖励
- 任务统计图表
- 数据导出功能
- 本地密码保护

---

**产品进一步开发建议：**

1. **极简版本：** 实现核心功能即可；
2. **中等完整版本：** 添加一些用户体验优化（比如积分商城、奖励提示等）；
3. **类似小游戏的成长系统：** 可以添加游戏化元素，比如任务成就、排行榜、奖励积分等

