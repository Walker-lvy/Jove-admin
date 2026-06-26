# Jove Admin

Jove Admin 是一个基于 Spring Boot 3 和 Vue 3 的前后端分离中后台脚手架，内置认证鉴权、系统管理、定时任务、文件管理、消息中心和操作日志等常用能力，适合快速启动企业内部管理系统、运营后台和 SaaS 管理端。
<p align="center">
  <img src="./jove-frontend/public/logo.png" alt="LinkerX Logo" width="220"/>
</p>
## 特性

- Spring Boot 3 + MyBatis-Plus 多模块后端
- Vue 3 + Vite + Element Plus 前端
- JWT 登录认证、RBAC 菜单/按钮权限
- 用户、角色、菜单、部门、岗位、字典、参数管理
- Quartz 定时任务和调度日志
- 文件上传下载、本地存储
- 消息中心和站内消息管理
- Liquibase 自动建表和初始化数据
- pnpm、ESLint、Prettier、StyleLint、commitlint 工程化约束

## 技术栈

| 端       | 技术                                                                                 |
| -------- | ------------------------------------------------------------------------------------ |
| 后端     | Java 17, Spring Boot 3.3, Spring Security, MyBatis-Plus, Liquibase, Quartz, Redisson |
| 前端     | Vue 3.5, Vite 7, TypeScript, Element Plus, Pinia, Vue Router, Tailwind CSS           |
| 基础设施 | MySQL 8, Redis 7                                                                     |

## 快速开始

### 1. 环境要求

- JDK 17+
- Maven 3.9+
- Node.js 20.19+ 或 22.13+
- pnpm 9+
- MySQL 8+
- Redis 7+

### 2. 初始化配置

创建数据库：

```sql
CREATE DATABASE jove DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

填写本地配置[application-dev.yml](jove-backend/jove-admin/src/main/resources/application-dev.yml)：



### 3. 启动后端

```bash
cd jove-backend
mvn clean install -DskipTests
mvn spring-boot:run -pl jove-admin -am
```

后端默认运行在 `http://localhost:7777`。

### 4. 启动前端

```bash
cd jove-frontend
pnpm install
pnpm dev
```

前端默认运行在 `http://localhost:8848`。

默认账号：

| 账号    | 密码       |
| ------- | ---------- |
| `admin` | `admin123` |

## 项目结构

```text
Jove-admin/
├── jove-backend/
│   ├── jove-common/       # 公共工具
│   ├── jove-framework/    # 安全、权限、异常、日志等框架能力
│   ├── jove-system/       # 系统管理和认证
│   ├── jove-job/          # 定时任务
│   ├── jove-file/         # 文件管理
│   ├── jove-message/      # 消息中心
│   ├── jove-generator/    # 代码生成器
│   └── jove-admin/        # 启动模块
└── jove-frontend/         # Vue 前端
```

## 常用命令

### 后端

```bash
cd jove-backend
mvn clean install -DskipTests
mvn spring-boot:run -pl jove-admin -am
```

代码生成器为可选模块：

```bash
mvn -Pgenerator clean install -DskipTests
```

### 前端

```bash
cd jove-frontend
pnpm dev
pnpm build
pnpm lint
pnpm typecheck
```

## 访问地址

| 服务       | 地址                                    |
| ---------- | --------------------------------------- |
| 前端       | `http://localhost:8848`                 |
| 后端 API   | `http://localhost:7777`                 |


## 截图
<p align="center">
  <img src="./docs/1.png" alt="截图" width="550"/>
</p>

## License

MIT
