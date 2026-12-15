# ☕ 后端开发规范入口

本文是后端规范索引，说明当前模块职责、常见改动需要检查的范围和验证命令。详细实现以当前源码、各模块 `pom.xml`、配置及数据库脚本为准。发现文档与实现不一致时，先核实并在交付中说明。

## 🛠️ 技术栈

| 范围 | 当前技术 |
| --- | --- |
| 语言与构建 | Java 21、Maven 多模块 |
| Web | Spring Boot 3.3.5、Spring MVC |
| 数据访问 | MyBatis-Plus 3.5.7、MySQL |
| 数据库变更 | Flyway 增量迁移 |
| 登录与会话 | Sa-Token 1.39.0、Redis |
| 其他基础能力 | Spring Validation、Springdoc OpenAPI、Actuator、Spring Mail、Redisson 3.27.0 |

版本以根目录 `pom.xml` 和各模块 `pom.xml` 为准。

## 📚 规范分类

```text
spec/backend/
├── README.md
├── architecture/   # 模块边界、依赖方向和代码分层
├── naming/         # 类型、方法、字段命名及注释约定
├── components/     # common、infra 与框架组件的使用说明
└── coding/         # API 设计、分层实现、事务和 MyBatis 约定
```

| 分类 | 适用主题 |
| --- | --- |
| [`architecture/`](architecture/README.md) | 模块职责、业务包组织、分层和模块间调用边界。 |
| [`naming/`](naming/README.md) | 类、方法、变量、常量及包命名，注释和文档约定。 |
| [`components/`](components/README.md) | 项目已有公共类、配置、注解和基础设施组件的正确用法及限制。 |
| [`coding/`](coding/README.md) | RESTful API、Controller、Service、事务和 Mapper 的实现约定。 |

改动前按涉及主题查阅对应分类。一个主题的详细规则集中维护在该主题内，其他文档通过链接引用，避免重复规定。

## 🧱 模块与依赖

模块依赖按当前 Maven POM 整理，修改前应重新核对目标模块的 `pom.xml`。

```text
mall-admin ─┐
            ├──> mall-domain ───> mall-infra ───> mall-common
mall-portal ┘         └─────────────────────────> mall-common
```

| 模块 | 当前职责概览 |
| --- | --- |
| `mall-admin` | 管理端 Spring Boot 应用，包含管理端认证、用户、商品、套餐及仪表盘接口与业务服务。 |
| `mall-portal` | 用户端 Spring Boot 应用，包含用户端认证及站点定价等接口与业务服务。 |
| `mall-domain` | 共享领域数据与能力，包含用户、商品、套餐等实体和 Mapper，并承载数据库迁移资源。 |
| `mall-infra` | 可复用基础设施，当前包含认证上下文、日志、邮件、限流及相关服务。部分基础设施模块也包含其配套 Web 接口。 |
| `mall-common` | 通用响应、异常、基础实体、配置、枚举和工具。 |

以上是当前代码概览，不代表所有模块都已严格按单一职责拆分。新增代码优先遵循对应业务的现有包结构，不为符合概览而搬动无关代码。

## 🧭 常见改动的阅读路径

| 改动范围 | 修改前检查 |
| --- | --- |
| 新增或修改 HTTP 接口 | 对应 Controller、Service、DTO、全局异常处理；检查 `mall-admin-ui/docs` 或 `mall-portal-ui/docs` 中的接口说明及对应 `src/api` 调用。 |
| 认证、会话或当前操作人 | 对应应用的认证 Controller / Service，`mall-infra` 中的认证上下文、拦截器和当前操作人提供器，以及前端登录与会话逻辑。 |
| 实体、Mapper 或查询 | 相关 Entity、Mapper、Service、调用方和数据库表定义；确认逻辑删除、审计字段及乐观锁行为。 |
| 数据库结构变更 | [`mall-domain` Flyway 迁移说明](../../mall-domain/src/main/resources/db/migration/README.md)、现有迁移脚本及 `database` 下的数据库脚本。已执行的迁移脚本不可修改、改名或删除，修正通过新版本迁移完成。 |
| `mall-common` 或 `mall-infra` 公共能力 | 搜索所有调用方，检查管理端和用户端是否都受影响，并维持现有异常、配置和响应约定。 |
| 跨模块或跨前后端变更 | 沿依赖方向检查调用链，核对接口字段、错误语义、前端类型和文档，不只修改单个入口。 |

业务代码通常按业务包组织，常见目录包括 `controller`、`service`、`dto`、`entity` 和 `mapper`。具体业务可能只包含其中一部分，新增目录或类型前先确认相邻实现是否已有合适位置。

✅ **正例** 给商品表新增字段时，沿 Entity、Mapper 和调用方追踪影响，并根据 Flyway 说明新增迁移。

❌ **反例** 只改 Entity 字段，遗漏已有数据库的结构变更。

## 📌 重要实现约定

- `mall-common.model.BaseEntity` 提供 Long 主键、审计字段、乐观锁版本和逻辑删除字段。只有表结构与实体语义匹配时才继承。
- 乐观锁更新沿用项目现有 MyBatis-Plus 配置和实体读取、更新路径。更新无影响行时按业务处理冲突或记录不存在，不报告为成功。
- 数据库首次初始化脚本与 Flyway 增量迁移用途不同。按迁移说明准备数据库，不在已经迁移的数据库上重放全量初始化脚本。
- 接口变更同步检查管理端和用户端的 API 文档、请求类型与实际调用，按需求范围执行构建验证。
- 不把 WebFlux、Reactor、R2DBC 或其他仓库的实现规范直接用于本项目。当前后端使用 Spring MVC 与 MyBatis-Plus。

## 🔍 验证

在仓库根目录执行：

```bash
mvn test
```

涉及打包、模块依赖或 Spring Boot 可执行包时执行：

```bash
mvn package
```

按改动范围选择验证命令，并在交付说明中列出实际执行结果。未运行的检查应注明原因。纯文档修改检查文档内容、链接和引用即可。
