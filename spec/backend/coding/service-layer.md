# ⚙️ Service 层规范

Service 组织应用用例并承载业务规则，是 Controller 与 Mapper、领域服务或基础设施之间的业务编排层。按相邻业务包的实现方式组织，不为符合模板创建无意义的接口或空实现。

## 🧭 用例与业务规则

- Service 方法围绕业务动作组织，例如分页查询、创建、更新状态和认证。保持方法输入输出明确，并让业务失败使用 `BusinessException` 与合适的 `ErrorCode` 表达。
- 在 Service 检查依赖数据库状态的约束、跨字段规则、对象状态转换、唯一性竞争和乐观锁结果。Controller 的 DTO 校验不能替代这些规则。
- 根据需要协调多个 Mapper、领域服务或基础设施服务。共享业务能力放置位置遵循后端架构规范和现有模块边界。
- Service 不依赖 Controller 或 HTTP Servlet 请求对象。需要操作者信息时使用项目登录上下文或 `CurrentActorProvider`，并明确非 HTTP 任务的无用户语义。
- 对外返回 DTO 或 View。持久化 Entity 应留在数据访问和业务实现内部，不直接作为 API 契约。

✅ **正例** `AdminProductService.updateStatus(...)` 加载商品、校验允许的状态迁移、检查版本并保存。

❌ **反例** 在 Controller 校验数据库状态，或让 Service 返回 Spring MVC 的 `ResponseEntity` 并决定 HTTP 状态。

## 🧩 依赖和数据转换

- 使用构造器注入明确声明 Mapper、配置和协作者依赖。优先复用已有服务和组件，避免重复查询、校验或转换实现。
- 查询返回数据时在业务边界将 Entity 映射为对应 View 或 DTO。按当前实现使用清楚的转换方法，避免暴露持久化字段。
- 查询前对筛选条件做必要的空值和格式处理，并使用稳定排序。批量处理时评估单条循环查询导致的 N+1 次访问。
- 插入或更新后检查 Mapper 返回值和版本冲突。依赖唯一索引保证最终一致性的场景，应把并发下的重复键异常转换为业务冲突。
- 不吞掉 `BusinessException` 或数据库异常后伪造成功结果。只捕获能恢复或能转换语义的异常，并保留必要根因用于诊断。

✅ **正例** Service 使用 `PageResult` 返回已映射 View，并在更新影响行数为 0 时报告冲突。

❌ **反例** Mapper 返回 Entity 后直接序列化给前端，或忽略 `updateById` 的结果。

## 🔄 事务边界与回滚

- 在 Service 用例入口定义 `@Transactional`，覆盖必须一起提交或回滚的数据库操作，以及和写入属于同一用例的必要读取与校验。
- 事务范围覆盖保证业务不变量所需的读取、校验和写入步骤。不要把事务放在 Controller，也不要仅因方法访问 Mapper 就默认开启事务。
- 纯查询方法通常无需开启写事务。确有一致性需求时再评估事务隔离和读写范围，避免无谓持有数据库连接。
- 按 Spring 代理模式调用事务方法。通过同一个对象的 `this.someTransactionalMethod()` 自调用不会经过事务代理，不能按预期开启方法级事务。
- Spring 默认对传播到事务边界的 `RuntimeException` 和 `Error` 回滚。检查型异常需要触发回滚时，使用 `rollbackFor` 声明实际异常类型并验证数据状态。
- 默认让业务运行时异常向事务边界传播。不在事务方法内部捕获异常、记录后正常返回，除非业务明确接受部分成功并定义了数据状态处理方式。
- 需要把数据库异常转换为 `BusinessException` 时，确认转换后的运行时异常仍会传播并触发回滚。`BusinessException` 当前继承 `RuntimeException`。
- `noRollbackFor` 会改变特定异常的回滚规则。只有业务明确需要保留特定写入时使用，并说明提交记录及失败后的预期状态。当前登录服务采用该设置，调整时核对认证失败日志的调用语义。
- 常规用例沿用默认传播级别 `REQUIRED`，有事务时加入，否则新建事务。`REQUIRES_NEW` 独立开启事务，使用前确认外层回滚后内层提交的数据仍符合业务预期。
- 事务提交可能发生在目标方法返回之后。若拦截器、异步逻辑或日志依赖提交结果，核对其执行顺序和数据库状态。

```java
@Transactional
public void update(Long id, AdminProductSaveRequest request) {
    var product = requireProduct(id);
    requireVersion(product, request.lockVersion());
    applyDetails(product, request);
    saveUpdate(product);
}
```

✅ **正例** 在 `AdminProductService.update` 的事务内读取商品、校验版本并更新，保存时检查受影响行数。

❌ **反例** 在每个 Mapper 调用周围分别开启事务，导致某一步失败后前序写入已经提交。

## 🌐 外部副作用和并发

- 数据库事务不能自动回滚 Redis、邮件、HTTP 请求或 Sa-Token 会话等外部副作用。协调这些操作时明确失败顺序、重试和补偿语义。
- 不假设 SMTP 邮件或 Redis 操作与 MySQL 写入属于同一个原子事务。邮件组件通过发送日志和重试记录状态，调用方应遵循其接口语义。
- 网络调用可能延长事务和数据库连接占用时间。确实需要在事务中调用时，评估超时、重复提交和失败恢复。
- 分布式锁不能替代数据库事务。需要多个实例互斥时结合锁组件和数据库约束，确保事务失败后仍能释放锁。
- 不为绕开事务异常随意改变隔离级别。优先用唯一约束、乐观锁和针对性的行级并发控制表达并发规则。
- 使用 `BaseEntity` 乐观锁的更新检查实际影响行数，并将版本冲突转换为适当业务错误。
- 事务性 Service 方法应由 Spring 容器 Bean 代理调用。验证时通过业务公开入口触发实际事务配置。

✅ **正例** 更新带版本字段的记录时沿用乐观锁，将未更新成功识别为冲突。

❌ **反例** 认为回滚 MySQL 事务会撤销已发送的邮件或已写入 Redis 的值。

## 🧪 验证与审计

- 适合使用 `@OperationLog` 的业务写操作按组件规范记录审计信息，日志详情避免密码、令牌等敏感字段。
- 为新增用例检查成功路径、业务拒绝路径、事务回滚和并发或持久化失败处理。

✅ **正例** 唯一键冲突转换为 `BusinessException` 并向外抛出，使事务回滚。

❌ **反例** 捕获 `DuplicateKeyException` 后正常返回，使调用方误以为写入成功。
