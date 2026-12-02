# 基础设施能力

本包按技术能力组织可复用组件，业务模块通过注解、服务或扩展接口使用这些能力。

| 子包 | 职责 |
| --- | --- |
| auth | Sa-Token 认证、登录上下文与登录日志查询 |
| lock | Redisson 分布式锁、锁注解与 SpEL 键解析 |
| ratelimit | Redis 限流、限流注解与客户端 IP 获取 |
| mail | 邮件通道、模板渲染、投递、重试、验证码与发送记录 |
| log | 请求日志、操作日志、异常日志及查询服务 |
| context | 宿主项目提供的当前操作人接口 |

## 依赖方向

- `modules` 可以依赖 `infrastructure`。
- 通用基础设施组件不得依赖 `modules`；当前操作人通过 `CurrentActorProvider` 获取。注册、登录和密码管理等用户业务已迁入 `modules.auth.service.AuthService`，两端 Controller 共享认证业务服务。
- 宿主项目提供一个 `CurrentActorProvider` Bean；本项目在认证模块中通过 `AuthCurrentActorProvider` 适配登录上下文。
- 通用响应、异常、分页、基础实体与工具仍统一使用 `common`。
- 请求、操作、异常日志管理接口位于 `log.controller`，邮件通道、模板、通知、日志管理接口及邮箱验证码接口位于 `mail.controller`，登录日志管理接口位于 `auth.controller`；这些基础设施 Controller 保留现有路由与权限约束。业务 HTTP 接口统一位于 `modules.<业务>.controller.admin/web`，不再使用顶层 `rest` 包。

## 在其他项目中复用

目前按 Java 包组织，尚未发布为独立 Maven 依赖。迁移到其他项目时，需要一起提供所需的 `common` 类型、Spring 组件及 Mapper 扫描范围、Redis/Redisson、MyBatis-Plus、邮件与模板引擎依赖，并适配操作人接口。

邮件和日志涉及数据库表，目标项目需纳入对应表结构及迁移；本项目已执行的 Flyway 脚本不得修改。配置继续沿用现有 `distributed-lock`、`rate-limit`、`app.mail`、`app.log` 前缀，具体参数以各能力的 Properties 类为准。

新增技术组件优先放入对应技术子包，登录上下文、认证配置及登录日志能力位于 `infrastructure.auth`，认证、用户、套餐和仪表盘业务逻辑放在 `modules`。

## 登录日志接口

- `GET /api/admin/logs/logins/page`：分页查询，支持 `page`、`pageSize`、`userId`、`ip`、`success`、`startTime`、`endTime`。时间格式为 `yyyy-MM-dd HH:mm:ss`，每页最多 100 条。
- `GET /api/admin/logs/logins/{id}`：查询详情，记录不存在时返回未找到错误。
- 两个接口均要求 `admin` 或 `super_admin` 角色。
