# 🧩 后端组件使用规范

本文按当前 `mall-common` 和 `mall-infra` 实现说明组件职责、调用入口和使用边界。公共组件调整前应检索管理端、用户端及其他调用方。本文描述当前实现，不替代具体业务规则，也不代表未列出的能力已经具备。

## 🧭 组件归属

| 位置 | 适合放置的能力 | 当前示例 |
| --- | --- | --- |
| `mall-common` | 两端及多个后端模块共同依赖的稳定类型、通用工具和公共 Spring 配置。 | API 响应、分页结果、基础实体、业务错误、参数校验、Jackson 和 MyBatis-Plus 配置。 |
| `mall-infra` | 可复用的技术接入和横切能力，以及其必要的实现、配置和配套接口。 | 登录上下文适配、当前操作人、Redis 限流、Redisson 锁、日志、邮件。 |
| 业务模块 | 只服务一个业务域或某个端的业务规则、应用流程及接口。 | 套餐定价、管理端用户管理、用户端认证流程。 |

✅ **正例** 新增限流能力时将 Redis 令牌桶和注解切面放在 `mall-infra`，由 `mall-admin` 和 `mall-portal` 使用。

❌ **反例** 把仅管理端商品业务使用的规则塞入 `mall-common`，使用户端也依赖端侧业务概念。

## 📦 `mall-common` 通用组件

### 🌐 统一响应与分页

- 普通 API 响应使用 `ApiResponse<T>`，字段为 `code`、`body`、`message` 和 `success`。成功工厂方法返回状态码 `200`、消息 `OK` 和成功标志，失败工厂方法返回指定错误码、消息及空 `body`。
- 分页响应使用 `PageResult<T>`，通过 `PageResult.of(records, total, page, pageSize)` 创建，并保持当前分页查询得到的页码、页大小和总数语义。
- Controller 负责 HTTP 入参与响应。HTTP 状态码与响应体应由现有全局异常处理、接口约定共同保持一致。`SystemHealthController` 当前返回健康状态 Map，是普通 `ApiResponse` 之外的现有特例，修改时应检查调用方。

```java
return ApiResponse.success(view);
return PageResult.of(records, page.getTotal(), page.getCurrent(), page.getSize());
```

✅ **正例** 普通 JSON 接口用 `ApiResponse.success(data)`，分页接口复用 `PageResult.of(...)`。

❌ **反例** 在单个 Controller 手写不同字段的 `Result<T>`，或把分页 total 错填成当前页记录数。

### ⚠️ 业务异常和错误码

- 可预期的业务失败使用 `BusinessException`，错误码优先从 `ErrorCode` 选择。当前枚举包含 400、401、403、404、409、429 和 500 对应类型。
- `GlobalExceptionHandler` 将业务异常转换为对应 HTTP 状态和 `ApiResponse` 失败体。参数校验异常转换为 400，未登录和无权限分别转换为 401、403，限流和锁竞争异常转换为 429，未处理异常对外返回通用 500 消息并记录错误日志。
- `BusinessException` 的自定义整数构造器只在现有错误码不适配且调用协议确实要求该码时使用。不要把未知异常包装成客户端可见的 500 内部细节。

```java
throw new BusinessException(ErrorCode.CONFLICT, "套餐编码已存在");
```

✅ **正例** 将可恢复的业务冲突映射到 `ErrorCode.CONFLICT`，返回明确且不泄露内部信息的消息。

❌ **反例** 捕获所有 `Exception` 后返回成功，或将 SQL、令牌、堆栈等内部细节放入异常消息。

### 🧱 `BaseEntity` 和审计填充

- 表字段与 `BaseEntity` 语义一致时才继承。基类包括 ASSIGN_ID 的 Long 主键、乐观锁 `lockVersion`、创建与更新审计字段，以及逻辑删除 `isDeleted`。
- `MybatisPlusMetaObjectHandler` 在插入和更新时填充审计信息。无法读取登录主体时，当前实现使用 `system` 和 `0L` 作为操作人默认值。插入时填充逻辑删除和版本初始值。
- 乐观锁依赖实体版本字段、MyBatis-Plus 拦截器以及已有的查询和更新方式。检查更新影响行数，不能把版本冲突或记录不存在当作更新成功。
- `BaseEntity` 的字段会影响数据库映射和逻辑删除查询。继承前核对表结构、迁移脚本和同表的其他实体映射。

✅ **正例** 数据库表具有相同审计、逻辑删除和版本字段时继承 `BaseEntity`，更新后确认影响行数。

❌ **反例** 对没有逻辑删除列的表直接继承，或绕过版本字段覆盖并发更新。

### ✅ `ValidateUtil` 参数校验

- `ValidateUtil` 提供非空、文本长度、数值区间、邮箱和正则等校验，失败时抛出 `BusinessException`。按现有方法传入面向用户的业务消息。
- 请求 DTO 的声明式校验仍使用 Spring Validation 和现有 Controller 校验流程。`ValidateUtil` 适合 Service 中的业务前置检查或现有代码的命令式校验。
- 先确认所选重载对应字符串、集合或数值，不要假设同名重载具有完全相同的空值语义。

```java
ValidateUtil.notBlank(request.name(), "套餐名称不能为空");
ValidateUtil.range(request.pageSize(), 1, 100, "每页条数超出范围");
```

✅ **正例** 在 Service 中复用项目校验方法并提供清楚的业务错误消息。

❌ **反例** 手写含义重复的字符串校验，或只校验页面输入而忽略服务层入口也可能被其他调用方使用。

### ⚙️ 公共配置和序列化

- 修改 `mall-common.config` 中的 Jackson、MyBatis-Plus、Sa-Token 拦截器、CORS 或 Swagger 配置前，检查两个后端应用的启动配置与所有端点影响。
- Jackson 配置会把 `Long` 和 `long` 序列化为字符串，以避免 JavaScript 数值精度丢失。新增序列化器时核对前端 API 类型和既有数据格式。
- MyBatis-Plus 配置当前注册乐观锁与 MySQL 分页拦截器。分页或乐观锁变更需核实实体、查询调用和数据库类型。
- Sa-Token 全局拦截器按 `/api/**` 生效并配置若干放行路径。新增公开接口时核对拦截路径和两端认证行为，不要仅靠前端隐藏入口。
- CORS 是浏览器跨域策略，不承担登录认证或业务授权。变更来源、方法或凭据设置时结合部署配置核验。

✅ **正例** 新增 Long 字段后确认后端 JSON 仍按字符串输出，并同步检查前端类型。

❌ **反例** 通过关闭全局认证拦截来修复单个接口的权限问题。

## 🏗️ `mall-infra` 基础设施组件

### 👤 登录上下文与当前操作人

- HTTP 请求处理中的完整登录主体通过 `LoginContext.currentPrincipal()` 获取可空的 `Optional`，必须登录的业务路径使用 `requirePrincipal()`、`requireUserId()`、`requireUsername()` 或 `requireRole()`。
- 基础设施使用 `CurrentActorProvider` 获取最小操作人信息，认证适配由 `AuthCurrentActorProvider` 提供。新增日志或限流等通用能力时依赖该接口，不耦合某个端的用户实体。
- 未登录场景与无请求上下文场景可能返回空。定时任务、异步操作和启动流程不能假设存在当前 HTTP 用户，应明确系统操作人的业务语义。
- 登录主体提供身份上下文，不自动替代授权判断。读取或修改受保护资源时仍需执行业务权限和资源归属检查。

```java
Long operatorId = LoginContext.requireUserId();
Optional<CurrentActorProvider.Actor> actor = currentActorProvider.currentActor();
```

✅ **正例** 请求服务明确要求用户身份时调用 `requireUserId()`，通用基础设施通过 `CurrentActorProvider` 取操作人。

❌ **反例** 将登录 ID 直接当作资源权限结论，或在定时任务中无条件调用 `requireUserId()`。

### 🔒 分布式锁

- `@DistributedLock` 标注在 Spring 管理 Bean 的方法上。锁切面由代理执行，类内自调用不会经过代理，不能依赖注解加锁。
- `key` 支持 SpEL，当前参数名从方法反射参数读取。稳定使用 `#参数名` 前，应确认 Java 编译保留参数名；根 `pom.xml` 当前启用了 `maven.compiler.parameters`。
- key 应包含业务对象的稳定唯一标识，并避免将隐私信息或不受控的长文本放入 key。默认 key 前缀是 `lock`，实际值还受 `distributed-lock` 配置和注解时间参数影响。
- 当前切面在 `waitTime` 或 `leaseTime` 注解值大于 0 时使用注解值，否则回退到配置默认值。因此注解的 `0` 和 `-1` 不是强制覆盖配置的办法。配置默认等待时间为 0、持有时间为 -1。持有时间小于等于 0 时 Redisson 使用自动续期。
- 仅在确需跨实例互斥时使用。设置明确等待策略和锁范围，业务执行完成后切面在 `finally` 中释放当前线程持有的锁。锁不代替数据库事务、唯一约束或并发数据一致性设计。

```java
@DistributedLock(key = "'order:submit:' + #request.orderId")
public void submit(SubmitOrderRequest request) {
    // 保护同一订单的并发提交
}
```

✅ **正例** 对同一订单的并发提交使用稳定订单 ID 作为锁 key，并确认方法由 Spring Bean 外部调用。

❌ **反例** 用当前时间或随机数构造 key，导致竞争请求各自获取不同的锁。

### 🚦 Redis 限流

- `@RateLimit` 当前用于 Spring Bean 方法，代码注释设计为 Controller 方法。通过 Spring AOP 代理生效，避免在同类内部自调用上依赖限流。
- `qps` 和 `burst` 大于 0 时使用注解值，否则取 `rate-limit` 配置默认值。当前默认 QPS 为 10、桶容量为 20，配置前缀为 `rate-limit`。
- `dimension` 可选 `IP`、`USER`、`IP_USER`。`IP_USER` 要求可用维度都通过。未登录请求不进行用户维度限流。限流 key 还包括请求路径，因此不同路径分别计数。
- IP 维度受代理头可信配置和 `ClientIpUtils` 当前解析规则影响。部署在代理后时，应检查客户端 IP 解析，避免任意请求头被误认为可信来源。
- 限流依赖 Redis 和当前操作人提供器。变更 Redis key、维度或算法时确认两端共用配置的影响。

```java
@RateLimit(qps = 5, burst = 10, dimension = RateLimit.Dimension.IP)
public ApiResponse<?> sendCode(EmailCodeSendRequest request) {
    // 请求级防刷
}
```

✅ **正例** 在验证码发送入口使用 IP 限流，并检查代理部署下的客户端 IP 识别。

❌ **反例** 对所有用户共用一个固定业务 key，或认为 `USER` 维度也会限制未登录请求。

### 📝 请求日志、操作日志与异常日志

- 请求日志由 MVC 拦截器建立请求上下文，再由 Controller 切面记录方法执行信息。当前拦截 `/api/**`，排除 `/api/admin/auth/**` 与 `/api/health/**`。请求日志开关位于 `app.log.request.enabled`。
- 当前请求日志提取 URL 查询参数，不读取 JSON 请求体。路径、查询参数、客户端 IP、User-Agent 和主体信息可能含敏感数据，新增查询参数和日志字段时应避免口令、令牌、验证码及个人敏感内容。
- 有业务副作用且需要审计的 Service 方法使用 `@OperationLog`，填写稳定的模块名、动作和必要的简短详情。详情支持以 `#{#参数名}` 形式读取方法参数。避免记录口令、完整邮箱等不必要敏感信息。
- 操作日志切面在目标方法成功执行后写日志。日志写入失败不会影响业务结果。目标方法抛出异常时当前切面不会记录成功操作日志。
- 未处理异常由 `GlobalExceptionHandler` 调用错误日志处理器。业务异常由统一处理器转换，不要在 Controller 重复构造另一套错误响应。

```java
@OperationLog(module = "套餐管理", action = "修改", detail = "修改套餐ID：#{#id}")
public void update(Long id, PlanUpdateRequest request) {
    // 执行更新
}
```

✅ **正例** 对成功的关键状态变更记录对象 ID 和动作，不记录密码或访问令牌。

❌ **反例** 将整个认证请求或密钥对象序列化写入日志，或通过日志内容代替异常处理。

### ✉️ 邮件投递

- 业务通知通过 `MailDeliveryService.deliver(MailDeliveryCommand)` 投递，使用已启用模板和通道，并记录邮件发送日志。验证码、系统通知等调用方应沿用对应 Service 与场景类型。
- `MailProvider` 抽象实际投递实现，当前实现为 `SmtpMailProvider`。切换供应商时实现提供器接口并检查 SMTP 配置、凭据和失败处理，不在业务服务中直接创建邮件客户端。
- 邮件发送失败会更新发送日志。`strictMode` 为 true 时抛出业务异常，为 false 时返回发送日志供调用方处理。邮件投递与数据库事务、外部 SMTP 发送不是同一个原子操作，调用方应按业务需要处理重复、失败与补偿。
- `bizKey` 用于业务幂等检查。当前重复 key 在严格模式下抛冲突，非严格模式下该检查不会阻止再次发送。为每个业务事件构造稳定 key，并确认对应模式语义。
- 邮件重试任务每 30 秒扫描到期失败记录，具体最大次数、扫描数量和间隔由 `app.mail.retry` 配置控制。验证邮件、收件人或模板变量时不要写入不必要的个人数据。
- 邮件配置前缀为 `app.mail`。`security.secretKey` 的代码默认值是 `change-me`，部署环境应通过外部安全配置提供密钥，不得将真实密钥提交到仓库。

```java
mailDeliveryService.deliver(new MailDeliveryCommand(
        MailBizType.SYSTEM_NOTICE, null, templateCode, recipient,
        variables, bizKey, traceId, false
));
```

✅ **正例** 复用投递服务、启用模板和通道，并为业务事件生成稳定幂等键。

❌ **反例** 在 Controller 中直接调用 JavaMail API，或硬编码邮件服务器密码和加密密钥。

## 🧰 扩展或调整组件

- 先搜索全部调用方并确认两端影响，再确定放在 `mall-common`、`mall-infra` 或业务模块。基础能力依赖方向应保持清晰，公共组件不依赖端侧业务类型。
- 配置项放入对应的 `@ConfigurationProperties` 类型，沿用模块当前配置前缀和属性绑定方式。默认值应与运行配置及部署方式一起核对。
- 新增注解、拦截器或切面时记录生效范围、代理或请求生命周期要求、异常语义、开关和配置来源。调用方能观察到的变化需同步 API 文档或相关规范。
- 保持现有调用契约。改动公共响应、错误码、审计字段或 Redis key 时核对前端、数据库及跨实例兼容影响。
- 为组件行为变化补充与风险相称的验证，并检查两个应用的依赖和启动配置。

✅ **正例** 新增通用能力时提供稳定接口，在 `mall-infra` 实现，并让两端通过依赖注入使用。

❌ **反例** 在 `mall-common` 引用某个业务 Controller 或业务 Entity，导致公共模块依赖端侧实现。
