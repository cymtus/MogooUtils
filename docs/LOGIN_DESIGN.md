"# 食堂送货数据管理系统 — 登录功能设计方案

## 1. 概述

为 `MogooUtils` 系统添加用户认证功能，实现基于用户名/密码的登录，保护后台管理接口。采用 **Spring Security + JWT（无状态）** 方案，确保前后端分离架构下的安全性和可扩展性。

## 2. 需求分析

| 需求项 | 说明 |
|--------|------|
| 用户角色 | 单一管理员角色，暂不需要 RBAC |
| 认证方式 | 用户名 + 密码登录 |
| 会话管理 | 无状态 JWT Token，前端存储，每次请求携带 |
| 密码安全 | BCrypt 加密存储 |
| Token 有效期 | 2 小时（可配置） |
| 登录页面 | 前端登录表单，对接登录 API |
| 鉴权范围 | 除登录接口外，所有 `/api/**` 接口均需认证 |
| 错误处理 | 401 未授权 → 前端跳转登录页；403 无权限 → 提示无权限 |

## 3. 技术选型

| 组件 | 技术 | 说明 |
|------|------|------|
| 安全框架 | Spring Security | 拦截请求、认证授权 |
| Token 方案 | JSON Web Token (jjwt 0.12.3) | 无状态会话 |
| 密码加密 | BCryptPasswordEncoder | 安全散列 |
| 数据访问 | MyBatis-Plus（已有） | 查询用户表 |

## 4. 数据库设计

### 4.1 用户表 `sys_user`

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 |
| username | VARCHAR(50) | NOT NULL, UNIQUE | 用户名 |
| password | VARCHAR(200) | NOT NULL | BCrypt 加密密码 |
| real_name | VARCHAR(50) | DEFAULT NULL | 真实姓名 |
| enabled | TINYINT | NOT NULL, DEFAULT 1 | 启用状态（1-启用, 0-禁用） |
| create_time | DATETIME | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 创建时间 |

**建表 + 初始化 SQL**：见 `src/main/resources/sql/user.sql`

默认管理员：`admin / admin123`（BCrypt 加密存储）

## 5. 接口设计

### 5.1 登录

**请求**

| 方法 | 路径 | Content-Type |
|------|------|--------------|
| POST | `/api/auth/login` | `application/json` |

**请求体**

```json
{
  "username": "admin",
  "password": "admin123"
}
```

**参数说明**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| username | string | 是 | 用户名 |
| password | string | 是 | 明文密码 |

**成功响应** (200)

```json
{
  "success": true,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbiIsImlhdCI6MTcwMDAwMDAwMCwiZXhwIjoxNzAwMDA3MjAwfQ.xxx",
    "username": "admin",
    "realName": "系统管理员"
  }
}
```

**失败响应** (401)

```json
{
  "success": false,
  "message": "用户名或密码错误",
  "data": null
}
```

```json
{
  "success": false,
  "message": "账号已被禁用",
  "data": null
}
```

### 5.2 Token 验证

所有非登录接口的请求需在 Header 中携带 Token：

```
Authorization: Bearer <token>
```

| 场景 | 响应码 | 处理 |
|------|--------|------|
| Token 缺失 | 401 | 前端跳转登录页 |
| Token 过期 | 401 | 前端清除 Token，跳转登录页 |
| Token 无效 | 401 | 前端清除 Token，跳转登录页 |
| 用户被禁用 | 403 | 提示"账号已被禁用，请联系管理员" |

## 6. 安全配置

| 配置项 | 值 | 说明 |
|--------|-----|------|
| 放行路径 | `/api/auth/login` | 登录接口无需认证 |
| 会话策略 | `SessionCreationPolicy.STATELESS` | 无状态，不创建 HttpSession |
| CSRF | 禁用 | 无状态 API 无需 CSRF 保护 |
| CORS | 沿用现有跨域配置 | 允许前端域名 |
| 密码编码器 | `BCryptPasswordEncoder` | 强度 10 |
| JWT 密钥 | 配置文件 `jwt.secret` | 至少 256 位 |
| JWT 有效期 | 配置文件 `jwt.expiration` | 默认 7200000ms（2 小时） |

## 7. 后端实施清单

| 步骤 | 文件 | 说明 |
|------|------|------|
| 1 | `pom.xml` | 添加 `spring-boot-starter-security` + `jjwt` 依赖 |
| 2 | `application.yaml` | 添加 `jwt.secret` 和 `jwt.expiration` 配置 |
| 3 | `entity/SysUser.java` | 用户实体类 |
| 4 | `mapper/SysUserMapper.java` | MyBatis-Plus Mapper |
| 5 | `security/JwtTokenProvider.java` | JWT 生成/解析/校验工具类 |
| 6 | `security/UserDetailsServiceImpl.java` | 实现 `UserDetailsService`，加载用户 |
| 7 | `security/JwtAuthenticationFilter.java` | 从请求头提取 Token，设置 SecurityContext |
| 8 | `config/SecurityConfig.java` | SecurityFilterChain 配置 |
| 9 | `controller/AuthController.java` | 登录接口、登录请求 DTO |
| 10 | `dto/LoginRequest.java` | 登录请求体 |
| 11 | `dto/LoginResponse.java` | 登录响应体 |

## 8. 前端实施清单

| 步骤 | 说明 |
|------|------|
| 1 | 创建登录页面 `LoginView.vue` |
| 2 | 路由添加 `/login`，设置路由守卫 `beforeEach` |
| 3 | Axios 请求拦截器注入 `Authorization` 头 |
| 4 | Axios 响应拦截器处理 401 → 清除 Token → 跳转登录页 |
| 5 | Token 存储到 `localStorage` |

## 9. 流程示意

### 9.1 登录流程

```
用户访问系统
    │
    ▼
前端路由守卫检查 localStorage 是否有 token
    │
  ┌─┴─┐
 有   无
  │    │
  ▼    ▼
进入  跳转 /login 页面
主页    │
        ▼
   用户输入用户名、密码 → POST /api/auth/login
        │
      ┌─┴─┐
    成功  失败
     │     │
     ▼     ▼
  存储    提示错误
  token  留在登录页
     │
     ▼
  跳转主页
```

### 9.2 鉴权流程

```
前端发送请求（自动携带 Authorization 头）
    │
    ▼
JwtAuthenticationFilter 拦截请求
    │
  ┌─┴─┐
有Token 无Token
  │      │
  ▼      ▼
解析   返回 401
Token    │
  │      ▼
┌─┴─┐  前端跳转
有效 无效 登录页
  │   │
  ▼   ▼
设置  返回 401
Security  │
Context   ▼
  │    前端跳转
  ▼    登录页
进入
Controller
```

## 10. 配置示例

### application.yaml 新增

```yaml
jwt:
  secret: YourBase64EncodedSecretKeyAtLeast256BitsHerePleaseChangeInProduction
  expiration: 7200000  # 2小时，单位毫秒
```

## 11. 后续可扩展项

- **用户管理界面**：增删改查用户、修改密码、启用/禁用
- **Token 刷新**：Refresh Token 机制，避免频繁登录
- **操作日志**：记录登录/登出/关键操作日志
- **多角色权限**：管理员、普通用户等角色区分
"