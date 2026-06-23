# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

企业级统一认证与权限管理中心，基于 Spring Boot 3.2 + Sa-Token + MyBatis-Plus 构建，支持 OAuth2、RBAC、JWT。

## Tech Stack

- **Backend**: Spring Boot 3.2, Java 17, Maven
- **Auth**: Sa-Token 1.37 (JWT mode, Redis-backed)
- **ORM**: MyBatis-Plus 3.5.5
- **Database**: MySQL + Redis
- **Frontend**: Vue (vue-auth-admin/, empty — set up with `npm create vue`)
- **Utilities**: Hutool 5.8.25, Lombok

## Build & Run

```bash
# Build
./mvnw clean package -DskipTests

# Run
./mvnw spring-boot:run

# Dev mode (auto-restart with spring-boot-devtools if added)
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

## Prerequisites

- MySQL: create `auth_center` database, run `sql/init.sql`
- Redis: default localhost:6379
- Config: `src/main/resources/application.yml` (DB, Redis, Sa-Token settings)

## Architecture

### Layered Structure

```
com.auth.center
├── AuthCenterApplication.java       # 启动入口
├── annotation/                      # 自定义注解（权限、限流、审计日志、角色）
│   ├── CheckPermission.java         # 权限校验 @CheckPermission("sys:user:list")
│   ├── RateLimit.java               # 接口限流 @RateLimit(time=60, count=10)
│   ├── AuditLog.java                # 审计日志 @AuditLog(action="...", resourceType="...")
│   └── RequireRole.java             # 角色校验 @RequireRole("ROLE_ADMIN")
├── aspect/                          # AOP 实现注解逻辑
│   ├── CheckPermissionAspect.java   # 支持 AND/OR 逻辑的权限校验
│   ├── RateLimitAspect.java         # 基于 Hutool Cache 的 IP+方法 限流
│   ├── AuditLogAspect.java          # 异步记录操作日志
│   └── RequireRoleAspect.java       # 角色校验
├── config/
│   ├── SaTokenConfig.java           # Sa-Token 拦截器 + CORS 跨域
│   ├── AuthProperties.java          # 自定义配置（登录锁定、审计路径等）
│   ├── MybatisPlusConfig.java       # 分页插件
│   └── JacksonConfig.java           # Jackson 序列化配置
├── controller/                      # REST 控制器
│   ├── AuthController.java          # /api/auth/* (登录/登出/刷新/用户信息)
│   ├── OAuth2Controller.java        # /api/oauth2/* (授权码/token/客户端管理)
│   ├── UserController.java          # /api/user/* (用户 CRUD)
│   ├── RoleController.java          # /api/role/* (角色 CRUD + 权限分配)
│   ├── PermissionController.java    # /api/permission/* (菜单/权限 CRUD)
│   └── AuditLogController.java      # /api/audit/* (审计日志查询)
├── service/                         # 业务逻辑层
│   ├── impl/
│   │   ├── SysUserServiceImpl.java  # 登录流程、账号锁定、角色互斥检查、路由树构建
│   │   ├── SysRoleServiceImpl.java
│   │   ├── SysPermissionServiceImpl.java
│   │   ├── SysAuditLogServiceImpl.java
│   │   └── OAuth2ServiceImpl.java   # OAuth2 四种授权模式
├── mapper/                          # MyBatis-Plus Mapper
├── model/
│   ├── entity/                      # 数据库实体（sys_user, sys_role, sys_permission...）
│   ├── dto/                         # 请求 DTO
│   ├── vo/                          # 响应 VO（R<T> 统一响应、RouterVO 路由树、UserVO）
│   └── query/                       # 查询参数
├── enums/ResultCode.java            # 统一错误码
├── exception/
│   ├── BusinessException.java       # 业务异常（带 code）
│   └── GlobalExceptionHandler.java  # 全局异常处理（Sa-Token、校验、数据库异常）
└── utils/
    ├── SecurityUtils.java           # 获取当前用户 ID/IP/UserAgent
    └── PasswordUtils.java           # BCrypt 密码加密/校验
```

### Key Design Decisions

- **认证**: Sa-Token JWT 模式，无状态 Token，Redis 缓存会话
- **权限模型**: RBAC (User → Role → Permission)，支持菜单/按钮/接口三级粒度
- **角色互斥**: `sys_role_exclusion` 表，分配角色时 AOP 校验互斥关系
- **登录安全**: 失败 N 次锁定 M 分钟，异地登录检测，账号过期/禁用检查
- **审计**: `@AuditLog` 注解 + AOP 自动记录操作日志和登录记录
- **限流**: `@RateLimit` 注解基于 Hutool 本地缓存，IP + 方法维度
- **路由**: 权限菜单表构建前端路由树（RouterVO 树形结构）

### Database Tables

| Table | Description |
|-------|-------------|
| sys_user | 用户（BCrypt密码，登录锁定字段） |
| sys_role | 角色（支持角色继承 parent_id） |
| sys_permission | 权限/菜单（目录/菜单/按钮/接口四级） |
| sys_user_role | 用户-角色关联 |
| sys_role_permission | 角色-权限关联 |
| sys_role_exclusion | 角色互斥 |
| sys_oauth2_client | OAuth2 客户端 |
| sys_audit_log | 审计日志 |
| sys_login_record | 登录记录 |

### API Routes

- `/api/auth/*` — 登录/登出/刷新/用户信息
- `/api/oauth2/*` — OAuth2 授权码模式 + token 管理
- `/api/user/*` — 用户 CRUD（分页、状态、重置密码、角色分配）
- `/api/role/*` — 角色 CRUD、权限分配
- `/api/permission/*` — 权限/菜单 CRUD（树形）
- `/api/audit/*` — 审计日志、登录记录查询
