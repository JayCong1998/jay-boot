# 🏗️ 后端分层架构

本文描述当前仓库后端模块和代码分层的实际组织方式，并约定新增后端代码应遵循的边界。项目使用 Spring MVC 与 MyBatis-Plus，不采用 WebFlux、Reactor 或 R2DBC 的分层示例。

## 🧱 Maven 模块边界

后端由两个可独立启动的应用模块和三个共享模块组成。下面依赖关系来自当前各模块 `pom.xml`。

```text
mall-admin ─┐
            ├──> mall-domain ───> mall-infra ───> mall-common
mall-portal ┘         └─────────────────────────> mall-common
```

| 模块 | 职责与代码位置 |
| --- | --- |
| `mall-admin` | 管理端应用入口及管理端业务接口，包含 `auth`、`dashboard`、`plan`、`product`、`user` 等业务包。 |
| `mall-portal` | 用户端应用入口及用户端业务接口，当前包含 `auth`、`plan` 等业务包。 |
| `mall-domain` | 供两个应用共享的业务数据访问和领域支持，当前包含 `user`、`product`、`plan` 的实体、Mapper，以及用户认证支持服务。 |
| `mall-infra` | 通用技术能力及其配套实现，当前包含认证上下文、锁、日志、邮件、限流和 Web 异常处理等代码。邮件和日志能力也包含各自的实体、Mapper、Service 和 Controller。 |
| `mall-common` | 多模块共用的响应、异常、配置、枚举、基础实体和工具类。 |

`mall-admin` 和 `mall-portal` 分别通过各自的 `MallAdminApplication`、`MallPortalApplication` 启动。新增应用级配置时确认只影响目标应用，新增共享 Bean 时检查两个应用的组件扫描和运行配置。

当前模块名表达项目现有代码归属，不代表严格的领域驱动设计分层。新增依赖遵循 POM 中已有方向，避免共享模块反向依赖应用模块或引入循环依赖。调整模块职责属于架构变更，应同时检查两个应用、构建依赖和运行配置。

## 📦 业务包组织

Java 根包为 `com.jaycong.mall`。业务代码按业务主题组织，再在业务包内按职责划分子包。例如：

```text
mall-admin/src/main/java/com/jaycong/mall/user/
├── controller/admin/     # 管理端 HTTP 入口
├── dto/                  # 管理端接口请求和视图模型
└── service/              # 管理端用例编排

mall-domain/src/main/java/com/jaycong/mall/user/
├── entity/               # 用户表映射
├── mapper/               # 用户数据访问
└── service/              # 管理端与用户端共用的用户能力
```

具体业务只创建实际需要的层。简单功能不需要为套模板添加空目录、空接口或无行为的转发类。

管理端和用户端通过应用模块区分入口。HTTP Controller 在需要区分端时分别放入应用模块的业务包，例如管理端使用 `controller.admin`，用户端使用 `controller.web`。接口专属 DTO 放在拥有该接口的应用模块。可复用的数据实体和 Mapper 放在当前共享数据模块中。是否共享 Service 或 DTO 由真实调用和契约决定，不为消除少量重复而合并不同接口语义。

## 🔗 层级职责与调用链

常见业务调用链如下：

```text
HTTP 请求
  → Controller
  → Service
  → Mapper
  → 数据库
```

Service 可依赖所需的公共组件或共享业务能力。跨模块时优先依赖被调用模块明确提供的 Service / Component 能力，不让 Controller 越过业务层直接访问 Mapper。

### 🌐 Controller

- 负责 Spring MVC 路由、参数绑定、入口校验、权限注解、调用 Service 和包装 HTTP 响应。
- 保持薄层，不承载多步骤业务流程、数据库查询拼装或事务编排。
- 使用 Request / DTO 表达接口输入和输出，不把持久化实体直接作为 API 契约。
- 管理端与用户端的 Controller 分别属于 `mall-admin` 和 `mall-portal`。`mall-infra` 中为日志、邮件等基础能力提供的 Controller 是当前既有结构，新增此类入口前先判断它是否确属基础能力。

### ⚙️ Service

- 承载用例编排、业务校验、状态转换和需要原子执行的事务流程。
- 调用 Mapper 完成持久化，并按需要复用基础设施或共享业务能力。
- 不依赖 Servlet 请求对象来隐式取得业务输入。需要当前操作人时，沿用仓库现有的认证上下文提供方式。
- 管理端和用户端的 Service 通常位于各自应用模块。两个端共用的账号验证等能力可放在共享模块，具体沿用 `UserAuthenticationSupport` 的现有模式。

### 🗄️ Mapper 与 Entity

- Mapper 使用 MyBatis-Plus 执行数据查询和变更。当前部分分页与筛选条件由 Service 使用 MyBatis-Plus Wrapper 构造后传给 Mapper，新增实现应遵循相邻业务的查询模式；需要复用的复杂 SQL 可由 Mapper 方法及其映射文件承载。
- Entity 映射数据库表，按表字段和业务语义维护，不作为默认的接口输入输出对象。
- 当前业务 Entity 和 Mapper 主要位于 `mall-domain`。日志、邮件等基础设施自身的数据模型和 Mapper 位于 `mall-infra`。
- 更新时遵循现有完整实体读取、乐观锁和逻辑删除行为。不要只构造带 ID 的局部 Entity 并假定它等同于安全的局部更新。

### 🔄 DTO 与模型转换

- DTO 放在消费它的应用或业务模块中，按接口用途定义 Request、Query、View 等明确模型。
- 在 Controller / Service 边界显式完成必要转换，避免把 HTTP 字段、数据库字段和业务含义混为一体。
- 多个模块或端只有在字段含义、可见范围和演进需求一致时才共享模型。模型名相似不代表它们是同一个契约。

### 🧩 Common 与 Infra

- `mall-common` 只放具有跨模块稳定复用价值的基础模型、配置、枚举、异常和工具。新增公共能力前先搜索现有实现及调用方。
- `mall-infra` 提供认证、日志、邮件、限流、锁等基础能力。该模块目前也包含部分能力专属的 Controller、Service、Entity 和 Mapper，因此不要把“Controller 只能存在 admin / portal”当作对现有结构的描述。
- Common 和 Infra 中的代码不应承载仅属于某个业务页面的规则。若基础能力因某业务需求新增专用行为，先明确复用范围，再决定归属。

## 💡 分层示例

| 场景 | ✅ 正例 | ❌ 反例 |
| --- | --- | --- |
| 查询管理端用户 | `AdminUserController` 调用 `AdminUserService`，由 Service 使用 `UserMapper` 查询并组装 `AdminUserItemView`。 | 在 Controller 注入 `UserMapper` 拼装分页查询，并直接返回 `UserEntity`。 |
| 两端共用凭据校验 | 管理端和用户端的认证 Service 调用 `mall-domain` 中的 `UserAuthenticationSupport`。 | 让 `mall-portal` 依赖 `mall-admin`，直接调用管理端登录用例。 |
| 调整用户状态 | Controller 校验请求格式，Service 检查操作者与目标用户的业务约束，再调用 Mapper 更新。 | Controller 绑定请求后直接执行数据库更新，遗漏状态变更的业务检查。 |

## ✅ 修改时的边界检查

1. 从 Controller 入口追踪到 Service、Mapper、实体和所有调用方，确认改动覆盖完整调用链。
2. 公共模块改动同时检查管理端、用户端和基础设施中的使用方。
3. 接口模型变更检查对应前端 API、类型、接口文档和错误处理。
4. 数据字段或持久化行为变更检查实体、Mapper、`database` 脚本和 Flyway 迁移说明。
5. 只在确有复用、边界清晰时提取共享能力，不顺带重构无关业务包。

## ⚠️ 现有文档与代码差异

`mall-domain/src/main/java/com/jaycong/mall/README.md` 中描述了 `modules/<业务>` 目录示例，但当前 Java 源码直接位于 `com/jaycong/mall/<业务>` 下，尚未采用该示例路径。本规范的目录示例以当前源码为准。若后续执行包结构迁移，应单独检查依赖、扫描路径、接口行为和数据库无关的运行影响，并同步更新该 README。
