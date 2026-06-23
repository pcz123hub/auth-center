# 统一认证与权限管理中心

![Java](https://img.shields.io/badge/Java-17-blue) ![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.2-green) ![Vue](https://img.shields.io/badge/Vue-3.4-4FC08D) ![Sa-Token](https://img.shields.io/badge/Sa--Token-1.37-blueviolet) ![License](https://img.shields.io/badge/License-MIT-yellow)

企业级统一认证与权限管理中心，基于 RBAC（基于角色的访问控制）模型，提供统一的认证授权、权限管理和审计监控能力。支持 OAuth2 四种授权模式、JWT 无状态 Token、动态菜单路由、操作审计日志等特性。

## 功能特性

- **统一认证** — 支持用户名密码登录、OAuth2 授权码/密码/客户端凭证/刷新令牌四种模式
- **RBAC 权限模型** — 用户 → 角色 → 权限三级管控，支持菜单、按钮、接口三种粒度
- **动态路由** — 权限菜单驱动前端路由树，不同角色看到不同菜单
- **角色互斥** — 支持角色互斥配置，防止权限越权
- **登录安全** — 登录失败锁定、账号过期/禁用检查、异地登录检测
- **接口限流** — 基于注解的 IP+方法维度限流保护
- **审计日志** — 敏感操作全记录，支持操作日志和登录记录查询
- **JWT 无状态 Token** — Sa-Token JWT 模式，Redis 缓存会话

## 技术栈

### 后端

| 技术 | 版本 | 说明 |
|------|------|------|
| Java | 17 | 运行环境 |
| Spring Boot | 3.2.0 | 应用框架 |
| Sa-Token | 1.37.0 | 认证授权框架（JWT 模式） |
| MyBatis-Plus | 3.5.5 | ORM 框架 |
| MySQL | 8.0+ | 关系型数据库 |
| Redis | 6.0+ | 缓存（Token 会话存储） |
| Hutool | 5.8.25 | 工具库 |
| Lombok | - | 简化实体代码 |

### 前端

| 技术 | 版本 | 说明 |
|------|------|------|
| Vue | 3.4 | 前端框架 |
| Vite | 5.4 | 构建工具 |
| Element Plus | 2.5 | UI 组件库 |
| Axios | 1.7 | HTTP 客户端 |
| Pinia | 2.1 | 状态管理 |
| Vue Router | 4.3 | 路由管理 |

## 目录结构

```
auth-center/
├── src/main/java/com/auth/center/
│   ├── annotation/          # 自定义注解（权限、限流、审计日志、角色）
│   │   ├── CheckPermission.java
│   │   ├── RateLimit.java
│   │   ├── AuditLog.java
│   │   └── RequireRole.java
│   ├── aspect/              # AOP 实现（权限校验、限流、审计日志）
│   │   ├── CheckPermissionAspect.java
│   │   ├── RateLimitAspect.java
│   │   ├── AuditLogAspect.java
│   │   └── RequireRoleAspect.java
│   ├── config/              # 配置类（Sa-Token、MyBatis-Plus、Jackson 等）
│   ├── controller/          # REST 控制器
│   │   ├── AuthController.java      # /api/auth/* (登录/登出/刷新/用户信息)
│   │   ├── OAuth2Controller.java    # /api/oauth2/* (OAuth2 授权)
│   │   ├── UserController.java      # /api/user/* (用户 CRUD)
│   │   ├── RoleController.java      # /api/role/* (角色 CRUD)
│   │   ├── PermissionController.java# /api/permission/* (菜单/权限 CRUD)
│   │   └── AuditLogController.java  # /api/audit/* (审计日志查询)
│   ├── service/             # 业务逻辑层
│   │   └── impl/            # 业务实现
│   ├── mapper/              # MyBatis-Plus Mapper
│   ├── model/
│   │   ├── entity/          # 数据库实体
│   │   ├── dto/             # 请求 DTO
│   │   ├── vo/              # 响应 VO
│   │   └── query/           # 查询参数
│   ├── enums/               # 枚举（统一错误码）
│   ├── exception/           # 异常处理
│   └── utils/               # 工具类（安全、密码加密）
├── src/main/resources/
│   ├── application.yml      # 应用配置
│   └── mapper/              # MyBatis XML 映射
├── sql/
│   └── init.sql             # 数据库初始化脚本
├── vue-auth-admin/          # 前端管理界面
│   └── src/
│       ├── api/             # API 接口封装
│       ├── views/           # 页面组件
│       │   ├── system/      # 系统管理（用户/角色/菜单/OAuth2）
│       │   ├── audit/       # 审计管理（操作日志/登录记录）
│       │   ├── dashboard/   # 仪表盘
│       │   └── login/       # 登录页
│       ├── layout/          # 布局组件
│       ├── router/          # 路由配置
│       ├── stores/          # Pinia 状态管理
│       └── utils/           # 工具（Axios 封装）
├── pom.xml                  # Maven 配置
└── CLAUDE.md                # 项目规范
```

## 数据库

### 表结构

| 表名 | 说明 |
|------|------|
| sys_user | 用户表（BCrypt 密码加密，登录锁定字段） |
| sys_role | 角色表（支持角色层级继承） |
| sys_permission | 权限/菜单表（目录/菜单/按钮/接口四级） |
| sys_user_role | 用户-角色关联 |
| sys_role_permission | 角色-权限关联 |
| sys_role_exclusion | 角色互斥配置 |
| sys_oauth2_client | OAuth2 客户端注册表 |
| sys_audit_log | 操作审计日志 |
| sys_login_record | 登录记录 |

## 安装步骤

### 环境要求

- JDK 17+
- Maven 3.8+
- MySQL 8.0+
- Redis 6.0+
- Node.js 18+

### 1. 后端配置

```bash
# 1. 创建数据库
mysql -u root -p -e "CREATE DATABASE auth_center DEFAULT CHARSET utf8mb4;"

# 2. 导入初始化数据
mysql -u root -p auth_center < sql/init.sql

# 3. 修改配置（数据库连接、Redis 地址）
# 编辑 src/main/resources/application.yml
```

### 2. 启动后端

```bash
# 使用 Maven Wrapper 构建并启动
./mvnw clean package -DskipTests
./mvnw spring-boot:run

# 或开发模式（需要 spring-boot-devtools）
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

后端服务启动在 `http://localhost:8500`。

### 3. 启动前端

```bash
cd vue-auth-admin
npm install
npm run dev
```

前端开发服务器启动在 `http://localhost:8501`。

## 使用说明

### 默认账号

| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin | admin123 | 超级管理员 |
| user | user123 | 普通用户 |

（具体账号以 `sql/init.sql` 初始化数据为准）

### API 接口

#### 认证接口 (`/api/auth/*`)

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/auth/login | 登录 |
| POST | /api/auth/logout | 登出 |
| POST | /api/auth/refresh | 刷新 Token |
| GET | /api/auth/info | 获取当前用户信息 |
| POST | /api/auth/change-password | 修改密码 |

#### 用户管理 (`/api/user/*`)

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/user/page | 分页查询用户 |
| GET | /api/user/{id} | 查询用户详情 |
| POST | /api/user | 新增用户 |
| PUT | /api/user | 编辑用户 |
| DELETE | /api/user/{id} | 删除用户 |
| PUT | /api/user/status | 修改用户状态 |
| PUT | /api/user/reset-password | 重置密码 |
| GET | /api/user/{userId}/roles | 获取用户角色 |
| PUT | /api/user/roles | 分配用户角色 |

#### 角色管理 (`/api/role/*`)

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/role/page | 分页查询角色 |
| GET | /api/role/{id} | 查询角色详情 |
| POST | /api/role | 新增角色 |
| PUT | /api/role | 编辑角色 |
| DELETE | /api/role/{id} | 删除角色 |
| PUT | /api/role/status | 修改角色状态 |
| GET | /api/role/{roleId}/permissions | 获取角色权限 |
| PUT | /api/role/permissions | 分配角色权限 |

#### 权限/菜单管理 (`/api/permission/*`)

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/permission/tree | 获取权限树 |
| GET | /api/permission/{id} | 查询权限详情 |
| POST | /api/permission | 新增权限/菜单 |
| PUT | /api/permission | 编辑权限/菜单 |
| DELETE | /api/permission/{id} | 删除权限/菜单 |

#### OAuth2 (`/api/oauth2/*`)

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/oauth2/authorize | OAuth2 授权码请求 |
| POST | /api/oauth2/token | OAuth2 Token 获取 |
| GET | /api/oauth2/client/list | OAuth2 客户端列表 |
| POST | /api/oauth2/client | 新增 OAuth2 客户端 |
| PUT | /api/oauth2/client | 编辑 OAuth2 客户端 |
| DELETE | /api/oauth2/client/{id} | 删除 OAuth2 客户端 |

#### 审计日志 (`/api/audit/*`)

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/audit/logs | 分页查询操作日志 |
| GET | /api/audit/login-records | 分页查询登录记录 |

### OAuth2 授权流程示例

以授权码模式为例：

```
1. 用户访问第三方应用 → 重定向到认证中心
   GET /api/oauth2/authorize?clientId=xxx&redirectUri=xxx&responseType=code

2. 用户登录确认 → 重定向回第三方应用
   HTTP 302 → {redirectUri}?code=xxxx

3. 第三方应用用授权码换 Token
   POST /api/oauth2/token?grantType=authorization_code&clientId=xxx&clientSecret=xxx&code=xxxx

4. 第三方应用使用 Token 获取用户信息
   → 调用 /api/auth/info 带 Authorization: Bearer {token}
```

### 前端页面

| 路由 | 页面 | 说明 |
|------|------|------|
| /dashboard | 首页 | 系统概览 |
| /system/user | 用户管理 | 用户 CRUD、角色分配、状态管理 |
| /system/role | 角色管理 | 角色 CRUD、权限分配、互斥设置 |
| /system/menu | 菜单管理 | 权限/菜单树形 CRUD |
| /system/oauth2 | OAuth2 管理 | OAuth2 客户端注册管理 |
| /audit/log | 审计日志 | 操作日志分页查询 |
| /audit/login | 登录记录 | 登录记录分页查询 |

## 贡献指南

1. Fork 本仓库
2. 创建特性分支：`git checkout -b feature/your-feature`
3. 提交更改：`git commit -am 'feat: add some feature'`
4. 推送分支：`git push origin feature/your-feature`
5. 提交 Pull Request

### 代码规范

- 后端遵循阿里巴巴 Java 开发手册
- 前端遵循 Vue 3 组合式 API 风格（`<script setup>`）
- commit message 使用 Conventional Commits 规范

## 许可证

本项目基于 MIT 许可证开源。
