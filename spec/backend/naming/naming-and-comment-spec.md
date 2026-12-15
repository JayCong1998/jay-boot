# 🏷️ 后端命名与注释规范

本文适用于 `mall-admin`、`mall-portal`、`mall-domain`、`mall-infra` 和 `mall-common` 中的 Java 代码。命名应直接表达业务含义和代码职责，注释用于补充代码无法表达的约束、原因和外部契约。

## 🎯 1. 命名原则

- 优先使用完整、明确的英文业务词，避免拼音和难以辨认的缩写。`id`、`API` 等通用缩写按既有写法使用。
- 遵循仓库已有词汇。例如统一使用 `User`、`Plan`、`Product`、`Mail`、`Login` 和 `Request`，不要为同一概念新增同义词。
- 名称反映职责，不用 `Manager`、`Helper`、`Handler` 等宽泛后缀掩盖真实职责。框架组件确实承担对应职责时才使用 `Handler`、`Interceptor`、`Aspect` 等后缀。
- 新命名不能改变已有 API JSON 字段、数据库列名、路由或配置键。需要修改时先检查兼容性和所有调用方。

## 📦 2. 包命名

- 包名全部使用小写英文，单词之间不使用下划线或连字符。
- 根包统一为 `com.jaycong.mall`。
- 业务包使用业务主题名，例如 `user`、`product`、`plan`、`mail`、`auth`、`log`。
- 职责包使用已有约定，例如 `controller`、`service`、`mapper`、`entity`、`dto`、`config`、`constant`、`util`。
- 管理端和用户端入口需要区分时，在 Controller 下使用 `admin` 或 `web`。应用模块已经区分职责时，不在所有类名前重复增加端标识。
- 不为一个只有单个类的职责强行创建多层包，也不把不同业务的类放入没有明确边界的公共包。

✅ **正例** `com.jaycong.mall.user.service` 和 `com.jaycong.mall.user.controller.admin` 按业务与职责组织。

❌ **反例** `com.jaycong.mall.UserService` 在包名中使用大写，`com.jaycong.mall.user_service` 使用下划线。

## 🧱 3. 类、接口与记录命名

类型使用 PascalCase，名称应包含业务对象和职责。

| 类型 | 命名方式 | 项目示例 |
| --- | --- | --- |
| Spring Boot 启动类 | `<应用名>Application` | `MallAdminApplication`、`MallPortalApplication` |
| Controller | `[端标识]<业务>Controller` | `AdminUserController`、`PricingController` |
| Service | `[端标识]<业务或职责>Service` | `AdminPlanService`、`SitePricingService` |
| Mapper | `<实体>Mapper` | `UserMapper`、`MailChannelMapper` |
| Entity | `<业务>Entity` | `UserEntity`、`PlanEntity` |
| 请求模型 | 以 `Request` 结尾，体现用例 | `AdminUserCreateRequest`、`SiteLoginRequest` |
| 返回模型 | 以 `View` 或 `Response` 结尾，体现输出用途 | `AdminUserItemView`、`SiteAuthSessionResponse` |
| 分页请求 | 以 `PageRequest` 结尾 | `AdminPlanPageRequest` |
| 状态请求 | 以 `StatusUpdateRequest` 结尾 | `AdminPlanStatusUpdateRequest` |
| 枚举 | `<业务><属性>` | `PlanStatus`、`MailSendStatus` |
| 异常 | `<业务或能力>Exception` | `BusinessException`、`RateLimitException` |
| 配置 | `<能力>Config` 或 `<能力>Configuration` | `JacksonConfig`、`MailAutoConfiguration` |
| 配置属性 | `<能力>Properties` | `RateLimitProperties`、`MailProperties` |
| 切面 | `<能力>Aspect` | `RateLimitAspect`、`OperationLogAspect` |
| 拦截器 | `<能力>Interceptor` | `RequestLogInterceptor` |
| 处理器 | `<能力>Handler` | `GlobalExceptionHandler`、`ErrorLogHandler` |
| 提供者 | `<能力>Provider` | `CurrentActorProvider`、`MailProvider` |
| 工具类 | `<主题>Util` 或 `<主题>Utils` | `ValidateUtil`、`ClientIpUtils` |

接口名直接表达能力或扩展点，例如 `MailProvider`。实现类在确有多个实现时使用具体实现名，例如 `SmtpMailProvider`。不要为只有一个实现且没有替换边界的 Service 机械创建 `IxxxService` 接口。

`View` 用于面向页面或管理端列表的输出模型，`Response` 用于明确的接口响应结构。二者按现有模块习惯选择，同一业务不要随意混用多个后缀表达相同用途。

仓库中已有少量 `VO` 后缀类型属于历史命名。新代码优先使用能够表达用途的 `View` 或 `Response`，不因本规范单独重命名已有公开类型。

✅ **正例** `AdminUserCreateRequest` 表达管理端创建用户的请求。

❌ **反例** `UserData` 同时指代创建请求和详情输出，调用方无法从类型名判断用途。

## 🔧 4. 方法命名

- 方法使用 camelCase，并以动词或动词短语开头，例如 `create`、`update`、`getById`、`findByEmail`、`resetPassword`、`updateStatus`。
- 查询方法使用 `getById`、`findByEmail`、`page`、`list`、`count`、`existsByCode` 等名称表达查询意图。新业务方法需要对象存在时优先使用 `requireXxx`，允许查无结果时可使用 `findXxx`。沿用 `getById` 等已有命名时，核对实际返回值和异常约定。
- 创建、修改、删除和状态动作使用 `create`、`update`、`delete`、`restore`、`updateStatus` 等动作名，不使用含义模糊的 `handle`、`process` 或 `doSomething`。
- 布尔判断使用 `is`、`has`、`can`、`should` 或 `exists` 等有明确含义的词，例如 `isActive`、`hasPermission`、`canResetPassword`。
- 转换方法使用 `toXxx` 或 `fromXxx`，例如 `toItemView`、`fromRequest`。转换方法只表达对象转换，不在名称上隐藏数据库查询或远程调用。
- 方法参数名称使用完整业务含义，例如 `userId`、`expectedVersion`、`pageSize`、`request`。不要使用 `obj`、`data`、`param` 等无法表达含义的名称作为核心业务参数。

| 场景 | ✅ 正例 | ❌ 反例 |
| --- | --- | --- |
| 查询允许查无结果的用户 | `findByEmail(email)` | `handle(email)` |
| 读取必须存在的用户 | `requireUser(userId)` | `getData(userId)` |
| 判断密码能否重置 | `canResetPassword(user)` | `checkFlag(user)` |

## 🧾 5. 字段、变量与参数

- 字段、局部变量和参数使用 camelCase，例如 `createdTime`、`passwordHash`、`loginAction`。
- 布尔字段使用能直接表达状态的名称，例如 `active`、`success`。修改已有映射字段时检查访问器、JSON 和 MyBatis-Plus 映射。`BaseEntity.isDeleted` 沿用现有逻辑删除字段名和 `Integer` 类型。
- ID 字段统一使用 `id`、`userId`、`planId` 等形式。时间字段使用 `createdTime`、`updatedTime`、`loginTime` 等带语义的名称，不使用单独的 `time`。
- 密码、令牌、密钥等敏感值应在名称中体现存储或用途，例如 `passwordHash`、`accessToken`、`secretKey`，避免使用含义不清的 `value`。
- 局部变量不使用过短缩写，例如使用 `normalizedEmail`，不使用 `ne`。循环索引使用 `index` 或在简单循环中使用 `i`，复杂循环应使用有意义的名称。
- 临时变量的名称应说明它保存的业务状态或阶段，例如 `currentActiveManagement`、`nextActiveManagement`。

✅ **正例** `normalizedEmail` 表明地址已经规范化，`passwordHash` 表明字段存储的是哈希值。

❌ **反例** 用 `ne` 指代规范化后的邮箱，用 `pwd` 混指明文密码和哈希值。

## 🔢 6. 常量与枚举

- `static final` 常量使用全大写蛇形命名，例如 `ROLE_SUPER_ADMIN`、`AUTO_USERNAME_MAX_LENGTH`、`EMAIL_PATTERN`。
- 常量名称应表达值的业务含义和使用范围。不要将所有数字和字符串机械提取为常量。
- 枚举类型使用 PascalCase，枚举值使用全大写蛇形命名，例如 `PlanBillingCycle.MONTHLY`、`AdminUserStatus.ACTIVE`。
- 枚举涉及 JSON 或数据库存储时，核对实际使用的值和映射。例如 `PlanStatus` 通过 `@JsonValue` 和 `@JsonCreator` 定义 JSON 与枚举之间的转换。枚举常量改名时检查 API 调用方及数据库存储值。
- 配置值放入对应的 `Properties` 类或配置文件，不把会随环境变化的地址、凭据和资源限制写入常量。

✅ **正例** `AUTO_USERNAME_MAX_RETRY` 写明限制用途，`AdminUserStatus.ACTIVE` 表达状态。

❌ **反例** 用 `limit` 命名自动用户名重试上限常量，或用 `active_user` 命名枚举常量。

## 📝 7. 注释与 Javadoc

注释说明代码的职责、约束、设计原因和外部行为，不记录“修改过什么”或“下一步要做什么”。

- 公开类型的职责或适用范围需要补充时，添加简短的类级 Javadoc。
- 公开方法有调用方需要知道的约束时，用 Javadoc 说明。按需使用 `@param`、`@return` 和 `@throws` 记录格式或单位、缺省与空结果、异常条件。事务及副作用也应在会影响调用方式时说明。
- Controller 方法优先使用 `@Operation`、`@Tag` 等 OpenAPI 注解描述接口用途。Javadoc 不替代接口文档注解，也不能替代 Bean Validation。
- Entity 的字段注释说明审计、版本、逻辑删除等特殊语义。例如 `BaseEntity.lockVersion` 的注释说明版本携带和递增规则。
- 行内注释只解释非显然的原因、兼容性限制、算法边界或安全约束，放在被说明代码附近。
- 注释应与当前实现同步。实现改变后删除失效注释，不保留注释掉的旧代码。
- 注释使用中文或项目已有的英文术语，业务名词保持统一。不要在同一概念上交替使用多个翻译。

✅ **正例** Javadoc 说明找不到用户时会抛出异常，调用方可以据此选择处理方式。

```java
/**
 * 按用户 ID 读取账号，供需要已存在账号的流程使用。
 *
 * @param userId 用户主键
 * @return 对应的用户实体
 * @throws BusinessException 用户不存在时抛出
 */
public UserEntity requireUser(Long userId) { /* 实现省略 */ }
```

❌ **反例** 只写 `/** 获取用户。 */`，调用方仍需阅读实现才能确认查不到用户时的行为。

## 🖥️ 8. 端标识和模型后缀

- 接口模型需要区分端时，沿用同业务的前缀。管理端用户管理使用 `Admin`，例如 `AdminUserCreateRequest`。用户端站点认证和定价使用 `Site`，例如 `SiteLoginRequest` 和 `SitePricingOverviewResponse`。
- 数据库实体不使用 `Admin` 或 `Site` 前缀，因为实体表示持久化对象，不表示某个 HTTP 端。
- 同一个实体可以被多个端读取，但每个端的输出模型按字段可见性和接口契约决定。不要仅为字段名称相同就复用不兼容的 Request 或 View。

✅ **正例** 管理端套餐列表使用 `AdminPlanItemView`，用户端定价接口使用 `SitePricingOverviewResponse`。

❌ **反例** 因为两端模型字段名称相近，直接把含管理字段的 `AdminUserItemView` 暴露给用户端。

## 🔄 9. 兼容与改名检查

修改已有名称前检查以下位置：

1. Java 代码中的 import、注入点、方法引用和反射配置。
2. Controller 路由、JSON 字段、OpenAPI 注解和前端 API 类型。
3. MyBatis-Plus 的实体字段、数据库列名、Mapper 查询和迁移脚本。
4. 配置键、日志切面表达式、权限注解和 SpEL 表达式。
5. 管理端与用户端中使用该接口的调用、文档和枚举值。

只为改善命名而改动已有公开类、方法、字段或接口时，应优先保留兼容方式，并在需求明确时再执行完整改名。新增代码遵循本文规则即可，不需要顺带重命名相邻旧代码。

✅ **正例** 只改方法内部的变量名，保留前端读取的 `email` JSON 字段。

❌ **反例** 把已有响应字段 `email` 改成 `mailAddress`，遗漏前端类型、调用和接口文档。

## 🔍 10. 提交前检查

- [ ] 包名是否全部使用小写英文，并位于正确的业务模块。
- [ ] 类型后缀是否准确表达 Controller、Service、Mapper、Entity、Request、View 或 Response 的职责。
- [ ] 方法名是否表达动作、查询结果或判断条件。
- [ ] 常量、枚举、字段和 ID 命名是否符合项目现有写法。
- [ ] 调用约束和非显然的业务规则是否有准确、未过期的注释。
- [ ] 是否误把 HTTP、数据库或端侧契约字段改名。
