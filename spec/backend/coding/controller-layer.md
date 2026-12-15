# 🎛️ Controller 层规范

Controller 是 Spring MVC 的 HTTP 适配层，位于各应用模块或带有配套 Web 接口的基础设施模块。它负责将 HTTP 输入映射到 DTO、执行请求校验和访问控制，并把 Service 结果包装为 API 响应。

## 🧱 职责边界

- 按业务包组织 Controller，沿用项目中的 `@RestController`、类级 `@RequestMapping` 和方法级映射注解。
- Controller 处理 HTTP 参数绑定、声明式校验、必要的身份或角色注解、调用 Service 和响应包装。
- 业务规则、跨实体状态判断、数据访问、事务和实体到响应 View 的主要转换放在 Service 或对应应用业务层。
- 使用构造器注入依赖。保持端点方法聚焦，不在 Controller 中直接调用 Mapper、拼查询条件或包含多步业务流程。

✅ **正例** Controller 校验并绑定请求，然后委托 `AdminProductService.update(...)` 完成状态和数据处理。

❌ **反例** 在 Controller 中查询 Entity、检查业务状态、更新 Mapper，再自行决定异常响应。

## 📥 参数绑定与校验

- JSON 请求体使用专用 DTO、`@RequestBody` 和 `@Valid`。简单查询条件使用 `@RequestParam`，资源 ID 等路由变量使用 `@PathVariable`。
- DTO 使用 Jakarta Bean Validation 声明字段约束。需要方法级校验的查询参数，可沿用项目的 `@Validated` 和约束注解。
- 对分页参数明确默认值和最大值。输入字段的验证消息应说明对调用者有意义的原因。
- HTTP 层格式与基础约束在入口校验。依赖数据库现状或多个字段、多个对象的业务约束由 Service 再校验。
- 避免在 Controller 重复声明与 DTO 不一致的校验规则，防止不同入口出现矛盾。

```java
@PostMapping
public ApiResponse<Void> create(@Valid @RequestBody AdminPlanCreateRequest request) {
    adminPlanService.create(request);
    return ApiResponse.success(null);
}
```

✅ **正例** 创建和更新请求使用独立 DTO，并通过 `@Valid` 触发声明式校验。

❌ **反例** 接收 `Map<String, Object>` 后在 Controller 逐个强转字段，或仅依赖浏览器表单校验。

## 🔐 访问控制与响应

- 新增受保护 API 时检查全局 `/api/**` Sa-Token 拦截和对应 `@SaCheckRole` 等权限要求。公开认证路径应按项目配置处理。
- 控制器层身份认证和角色要求不替代 Service 中必要的资源归属或业务授权检查。
- 成功结果按 `ApiResponse`、`PageResult` 和当前 API 契约包装。错误由统一异常处理器输出，不在方法内散布重复 try/catch。
- OpenAPI 的 `@Tag`、`@Operation` 描述实际接口用途，存在 Swagger 文档的同类接口沿用相邻方式。
- 控制器路径和请求方法变化时检查相关 UI API、类型和文档。

✅ **正例** 管理端 Controller 按实际角色配置权限，并返回 `ApiResponse.success(service.page(...))`。

❌ **反例** 只在前端隐藏按钮来保护管理接口，或在每个方法中手工拼装 400、500 响应 JSON。

## 🧩 端点组织

- 同一资源的列表、分页和详情路由保持清楚，例如现有 `/api/admin/products/page` 和 `/api/admin/products/{id}`。
- 创建、完整更新和局部更新按 [API 设计规范](api-design.md)选择 HTTP 方法。调整已有端点时先核对调用兼容性。
- 端点方法名体现接口用途，入参和返回类型明确。无返回业务数据的成功操作可使用当前已有 `ApiResponse<Void>` 约定。
- Controller 不把 Service 内部异常或 Entity 结构直接变为新的公开 API 契约。

✅ **正例** 详情接口接收 `@PathVariable Long id`，调用 Service 并返回 View。

❌ **反例** 在一个 Controller 方法中处理列表、创建、更新、删除多种动作，并以字符串判断分支。
