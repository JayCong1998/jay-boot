# 🤖 AI 编码规范

## 🧭 项目概况

### 📁 目录结构

```text
jay-boot/
├── pom.xml                         # Maven 父工程
├── database/                       # 数据库初始化脚本及开发账号说明
├── mall-admin/                     # 管理端后端应用
├── mall-portal/                    # 用户端后端应用
├── mall-common/                    # 通用响应、异常、配置、枚举和基础模型
├── mall-infra/                     # 认证、日志、邮件、限流等基础设施
├── mall-domain/                    # 领域数据访问、共享业务能力和数据库迁移
├── mall-admin-ui/                  # 管理端前端
├── mall-portal-ui/                 # 用户端前端
├── spec/
│   ├── backend/                    # 后端需求与技术规范
│   └── frontend/                   # 前端需求与界面规范
└── output/                         # 项目输出及设计资源
```

- Java 代码位于各后端模块的 `src/main/java`，资源和配置位于 `src/main/resources`。
- Flyway 增量迁移位于 `mall-domain/src/main/resources/db/migration`。
- 前端源码位于各 UI 项目的 `src`，API 说明位于各 UI 项目的 `docs`。
- 后端和前端的项目级专项规范分别放在 `spec/backend` 和 `spec/frontend`。
- `target`、`node_modules` 和 `dist` 是构建或依赖目录，不作为源码修改位置。

### 🛠️ 技术栈

- 后端使用 Java 21、Spring Boot 3.3.5 和 Maven 多模块。
- 数据访问使用 MyBatis-Plus 3.5.7，数据库为 MySQL，结构迁移使用 Flyway。
- Redis 相关能力使用 Spring Data Redis、Redisson 3.27.0，登录会话使用 Sa-Token 1.39.0。
- 后端还使用 Spring Validation、Springdoc OpenAPI、Actuator、Spring Mail 和 Spring AOP。
- 两个前端均使用 Vue 3.5、TypeScript 6、Vite 8、Vue Router 4、Pinia 3 和 Ant Design Vue 4。
- 依赖版本以根 `pom.xml` 和各前端 `package.json`、锁文件为准。

## 📚 规范阅读

- 开始修改前先读 [`spec/README.md`](spec/README.md)，再按改动范围阅读对应规范入口。
- 后端改动读 [`spec/backend/README.md`](spec/backend/README.md)，数据库变更同时读迁移说明和现有 SQL。
- 涉及后端 Java 命名或注释的改动，查阅[后端命名规范入口](spec/backend/naming/README.md)。
- 涉及 `mall-common` 公共组件、`mall-infra` 基础设施或 AOP 注解的改动，查阅[后端组件规范入口](spec/backend/components/README.md)。
- 涉及 API、Controller、Service、事务或 Mapper 的改动，查阅[后端编码规范入口](spec/backend/coding/README.md)。
- 前端改动读 [`spec/frontend/README.md`](spec/frontend/README.md)，并查阅对应前端项目的 README、API 文档和相邻实现。
- 同时涉及后端接口与前端调用时，后端、前端两侧规范和 API 文档都要核对。
- 规范文档描述约定，当前实现以源码、构建配置和数据库脚本为准。发现不一致时先核实，不把其他项目的技术规则直接套用到本项目。

## 🧩 通用修改原则

- 修改前阅读相关实现、调用方和邻近测试，遵循现有目录结构与代码风格。
- 优先复用已有类、方法和依赖。保持改动聚焦，不做需求之外的重构、格式化或依赖升级。
- 变更接口时检查对应前端调用和 `docs` 中的 API 说明，并保持请求、响应和错误处理一致。
- 不在代码、配置或文档中写入真实密码、令牌、密钥及个人数据。不要把本地配置或构建产物提交进版本控制。
- 对会影响数据或兼容性的改动，先检查现有数据结构、调用方和迁移方式，再实施。

## ☕ 后端约定

- 保持 Maven 模块边界，新增依赖前先确认现有模块是否已有可复用能力。
- `mall-common` 放跨业务通用类型和配置，`mall-infra` 放可复用的技术基础能力，业务代码放在相应业务模块。具体分层以相邻代码和该目录说明为准。
- Controller 负责 HTTP 入参与响应，业务规则放在 Service。DTO 按接口需要定义，不直接把持久化实体作为外部 API 契约。
- 修改公共接口或数据库字段时，检查管理端和用户端的影响，并同步相关前端 API 类型与说明。
- 数据库增量变更遵守 `mall-domain/src/main/resources/db/migration/README.md`。已执行的 Flyway 脚本不可修改、改名或删除，修正应新增更高版本迁移。
- 更新使用乐观锁的实体时，沿用现有版本字段处理方式并检查更新影响行数。

## 🖥️ 前端约定

- 分别在 `mall-admin-ui` 或 `mall-portal-ui` 中修改对应产品界面，沿用 Vue 3 Composition API、TypeScript 和现有组件库用法。
- API 请求集中遵循现有 `src/api` 与 `src/config` 实现。不要在视图组件中重复实现通用请求、鉴权或错误处理逻辑。
- 路由、状态和业务类型分别沿用现有 `src/router`、`src/stores` 和 `src/enums` 组织方式。
- API 有变化时同步更新相应的 `docs` 文档。不要只改文档而遗漏真实调用或类型。

✅ **正例** 修改管理端接口字段时，同步检查 Controller、DTO、`mall-admin-ui/src/api` 和对应接口文档。

❌ **反例** 只改后端返回字段，导致管理端页面仍读取旧字段。

## 🔍 验证

- 后端改动运行 `mvn test`。涉及打包或模块依赖时运行 `mvn package`。
- 管理端前端在 `mall-admin-ui` 运行 `npm ci`（依赖未安装或锁文件变化时）和 `npm run build`。
- 用户端前端在 `mall-portal-ui` 运行 `npm ci`（依赖未安装或锁文件变化时）和 `npm run build`。
- 修改完成后检查差异，确认没有意外文件、敏感信息或无关变更。
- 未运行验证时，在交付说明中写明未运行的命令及原因。
