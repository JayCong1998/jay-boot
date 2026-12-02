# 业务模块分层

按业务组织模块，仅在 Controller 层区分管理端和用户端。

```text
modules/<业务>/
├── controller/
│   ├── admin/
│   └── web/
├── service/
├── dto/
├── entity/
└── mapper/
```

- 管理端调用 `controller.admin → service → mapper`。
- 用户端调用 `controller.web → service → mapper`。
- Service、DTO、Entity、Mapper 均不按端分包；Service 按业务职责组织，DTO 按接口字段需求定义，允许保留 Admin、Site 等描述性前缀。
- 仅创建实际需要的层和端，例如仪表盘目前仅提供管理端，且没有自己的持久化层。
- 通用响应、异常和枚举位于 `common`；限流、邮件、日志、登录上下文等技术能力位于 `infrastructure`，可供两端调用。
- 认证业务位于 `modules.auth`，两端共用 `service.AuthService` 和 `dto.AuthRequestContext`，用户存储继续复用 `modules.user.entity/mapper`。
- 当前仪表盘服务保留原有演示数据，仅将组装逻辑从 Controller 移到 Service。
- 本次分包保持既有接口 URL、请求字段、响应结构及数据库结构；`web` 包名不代表 URL 前缀变更。
