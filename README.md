# EnterpriseKB · 企业智能知识库平台 🚀

Spring Boot 3 + Spring AI + DeepSeek RAG + React 18 + Ant Design 5

[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![Java 17](https://img.shields.io/badge/Java-17-orange)](https://adoptium.net/)
[![Spring Boot 3](https://img.shields.io/badge/Spring%20Boot-3.2.5-brightgreen)](https://spring.io/)
[![React 18](https://img.shields.io/badge/React-18-61dafb)](https://react.dev/)
[![DeepSeek](https://img.shields.io/badge/LLM-DeepSeek-purple)](https://deepseek.com/)

> 企业知识分散在聊天记录、网盘和个人电脑里。EnterpriseKB 用 **RAG 检索增强生成** 将私有文档变成可对话的知识大脑。

---

## 📸 界面预览

| 登录页面 |
| ![登录](screenshots/login.png) | 
![img.png](img.png)
| 工作台 | 知识空间 |
|-------|---------|
| ![工作台](screenshots/dashboard.png) | ![知识空间](screenshots/workspace.png) |
![img_1.png](img_1.png)
| 文档管理 | 用户管理 |
|---------|---------|
| ![文档](screenshots/document.png) | ![用户](screenshots/user.png) |
![img_2.png](img_2.png)
![img_3.png](img_3.png)
---

## ✨ 核心功能

| 模块 | 功能 |
|------|------|
| 🤖 **AI 智能问答** | DeepSeek RAG 流式对话、Markdown 渲染、引用溯源、多轮会话 |
| 📚 **知识空间** | 多空间管理、成员协作、拥有者/编辑者/查看者角色 |
| 📝 **文档管理** | 在线编辑、Markdown、版本历史、收藏点赞、文件上传 |
| 🔍 **全文检索** | Elasticsearch 引擎、关键词高亮、相关度排序 |
| 👥 **用户管理** | 用户/角色/部门 CRUD、RBAC 权限 |
| 🔐 **权限体系** | 菜单级 + 路由级控制、JWT 无状态认证 |
| 📊 **工作台** | 统计看板、最近活动、快捷入口 |
| 🔔 **通知中心** | 站内消息、已读/未读状态 |

---

## 🏗 技术架构

```
┌──────────────────────────────────────┐
│          前端 React 18 + Antd 5       │
│    Markdown 渲染 · SSE 流式消费       │
└────────────────┬─────────────────────┘
                 │ HTTP
┌────────────────┼─────────────────────┐
│      auth-service  :8081             │
│      登录认证/用户/角色/菜单          │
├──────────────────────────────────────┤
│    knowledge-service  :8082           │
│    知识空间/文档/搜索/分类/通知        │
├──────────────────────────────────────┤
│      ai-service  :8083               │
│    RAG 问答 · 流式生成 · DeepSeek     │
└────────────────┬─────────────────────┘
                 │
    ┌────────────┼────────────┐
    ▼            ▼            ▼
  MySQL    Elasticsearch   DeepSeek API
```

---

## 🛠 技术栈

**后端**
- Spring Boot 3.2.5 + Spring AI 1.0.0
- DeepSeek Chat — SSE 流式生成
- MyBatis-Plus 3.5 + MySQL 8
- Elasticsearch 8 — 全文检索
- Spring Cloud OpenFeign — 微服务调用
- JWT + BCrypt — 无状态认证

**前端**
- React 18 + TypeScript 5 + Vite 5
- Ant Design 5 + ProComponents
- react-markdown + remark-gfm
- SSE ReadableStream — 流式渲染
- Zustand 状态管理

---

## 🚀 快速开始

### 环境要求

- JDK 17+ · Maven 3.9+ · Node.js 18+
- MySQL 8.0+ · DeepSeek API Key

### 1. 初始化数据库

```bash
mysql -u root -p < init/mysql/01_auth_schema.sql
mysql -u root -p < init/mysql/02_knowledge_schema.sql
```

### 2. 配置 DeepSeek Key

```bash
export DEEPSEEK_API_KEY=sk-your-key-here
```

### 3. 启动后端

```bash
cd enterprise-kb

mvn -pl auth-service spring-boot:run       # 终端1
mvn -pl knowledge-service spring-boot:run  # 终端2
mvn -pl ai-service spring-boot:run         # 终端3
```

### 4. 启动前端

```bash
cd frontend
npm install
npm run dev
```

### 5. 访问

打开 http://localhost:5173

| 角色 | 账号 | 密码 |
|------|------|------|
| 管理员 | admin | admin123 |
| 用户 | user | admin123 |

---

## ⚡ 无外部依赖模式

**未配置** DeepSeek Key 时，AI 服务自动启用**本地模拟模式**——基于规则生成的回答，无需任何外部 API 即可演示完整 RAG 流程。

---

## 📁 项目结构

```
enterprise-kb/
├── auth-service/          认证/用户/角色/部门
├── knowledge-service/     知识空间/文档/搜索/通知
├── ai-service/            RAG 问答/摘要/标签/向量化
├── common/                公共模块(Result/异常/JWT)
├── frontend/              React 前端
├── init/mysql/            数据库建表脚本
└── pom.xml                父 POM
```
---

