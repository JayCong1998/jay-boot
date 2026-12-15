# 🌐 API 设计与 RESTful 风格

本文约束新增及有计划调整的 HTTP API。当前项目通过 Spring MVC 提供 JSON API，普通响应使用 `mall-common` 的 `ApiResponse<T>`，分页数据使用 `PageResult<T>`。已有 API 是前后端契约，改动前需查找两端调用和 `docs` 说明。

## 🧭 URI 与资源

- URI 使用资源名表达对象或集合，通常使用复数小写英文名，并按业务层级组织。例如 `/api/admin/products`、`/api/admin/plans/{id}`。
- URI 使用路径变量标识单个资源，查询和筛选条件放 query 参数，创建或更新的数据放 JSON 请求体。
- 路径表达资源关系或有明确语义的子资源。避免把 `get`、`create`、`update` 等动作词放在普通 CRUD 资源路径中。
- API 继续遵循项目已有 `/api/admin` 和 `/api/user` 路径分区。路径本身不代替 Sa-Token 登录检查、角色注解和业务授权。

✅ **正例** `GET /api/admin/products/{id}` 获取指定商品。

❌ **反例** `GET /api/admin/getProduct?id=12` 用动作词和 query 参数拼出资源详情路由。

## 🔁 HTTP 方法与操作语义

| 方法 | 推荐用途 | 语义约定 |
| --- | --- | --- |
| `GET` | 查询集合、详情或只读计算结果。 | 保持业务状态不变，允许通过查询参数筛选。 |
| `POST` | 创建资源或执行无法自然表达为资源替换的命令。 | 请求体承载创建内容或命令参数。 |
| `PUT` | 按完整请求模型替换或更新指定资源。 | 使用资源 ID 定位目标，明确请求是完整更新。 |
| `PATCH` | 局部更新资源或子资源状态。 | 只修改约定字段，并说明未传字段的处理语义。 |
| `DELETE` | 删除指定资源。 | 路由目标应可定位，成功响应遵循该接口既有契约。 |

状态更新可用 `PATCH /resources/{id}` 携带 `status` 字段。若状态有独立的校验或权限，也可建模为 `/resources/{id}/status` 子资源。对 `PUT`、`DELETE` 和设置为指定状态的操作，明确重复请求的效果。涉及重复创建、发信等副作用的命令，按业务需要定义去重或幂等规则。

当前商品、套餐等部分更新接口采用 `POST /{id}` 和 `POST /{id}/status`。新接口优先采用匹配语义的 `PUT` 或 `PATCH`。已有接口若要调整方法或路径，应同时检查前端 `src/api`、接口文档、自动化调用和部署路由，安排兼容迁移。

当前 `WebCorsConfig` 只允许 `GET`、`POST` 和 `OPTIONS`。新增供浏览器跨域调用的 `PUT`、`PATCH` 或 `DELETE` 接口时，同步核对并更新对应的 CORS 方法配置，验证预检请求和实际调用。见 [WebCorsConfig.java](../../../mall-common/src/main/java/com/jaycong/mall/config/WebCorsConfig.java)。

✅ **正例** `PATCH /api/admin/products/{id}/status` 携带状态 DTO，仅表达状态变更。

❌ **反例** `GET /api/admin/products/{id}/delete` 执行删除，或通过 `GET` 请求修改业务数据。

## 🧾 请求、响应和错误

- 新接口使用专用请求 DTO 和响应 View，不直接把数据库 Entity 暴露为 API 模型。
- 请求字段定义清楚的必填、可空、长度、数值范围和枚举语义。分页和筛选参数应有默认值或明确的必填约定，并限制单页最大数量。
- 普通 JSON 接口沿用 `ApiResponse.success(...)`，默认 HTTP `200`。需要 `201 Created` 的新建接口应在接口契约中说明响应与资源位置。使用 `204 No Content` 时响应体为空，调用方需按无响应体处理。
- 错误交由全局异常处理器生成统一响应。常见场景包括参数错误 `400`、未登录 `401`、无权限 `403`、资源不存在 `404`、并发或唯一性冲突 `409`、限流 `429` 和意外故障 `500`。
- 分页接口的 records、total、page、pageSize 分别对应当前页记录、总数、当前页码和页大小。
- 修改或新增 API 时同步更新相应前端 API 类型、调用和 `mall-admin-ui/docs` 或 `mall-portal-ui/docs`。核对 Long 字段的 JSON 字符串约定。
- 接口契约同时说明 HTTP 状态和 `ApiResponse.code`。采用 `201` 等非默认状态时，核对客户端对响应体 `code` 与 HTTP 状态的判断。

✅ **正例** 创建请求使用 `AdminPlanCreateRequest`，成功时沿用 `ApiResponse`，同时更新 Plans API 文档。

❌ **反例** 直接返回 `PlanEntity`，让 Entity 新增的数据库字段自动变成公开 API 字段。

## 🔄 兼容性

- 已发布的 API 路径、HTTP 方法、请求字段、响应字段、错误语义都属于调用契约。破坏性变更前搜索管理端、用户端以及外部调用入口。
- 对新增必填字段、字段重命名、分页语义变化和方法路径变化，考虑先兼容旧调用，再同步前端和文档后清理旧契约。
- 不根据单个 Controller 的局部风格推断整个项目已完成 RESTful 迁移。相邻实现和已有文档可用于理解旧行为，新增设计遵循本文推荐。

✅ **正例** 调整接口方法前同步更新所有 API client 和文档，并核验其他调用方。

❌ **反例** 只把后端 `@PostMapping` 改为 `@PatchMapping`，未修改前端请求方法。
