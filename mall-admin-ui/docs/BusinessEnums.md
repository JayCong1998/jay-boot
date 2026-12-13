# 固定业务枚举

业务选项由前后端代码分别维护，不再从数据库加载。前端统一引用 `src/enums/business.ts`，其中包含枚举编码、显示标签、标签颜色及 `enumOptions` 选项转换函数。
后端对应枚举位于 `common/constant/enums`，已有业务接口中的字符串编码保持不变。

| 业务含义 | 前端枚举 | 后端枚举 | 编码 |
| --- | --- | --- | --- |
| 用户角色 | AdminUserRole | AdminUserRole | super_admin、admin、user |
| 用户状态 | AdminUserStatus | AdminUserStatus | ACTIVE、INACTIVE |
| 套餐计费周期 | PlanBillingCycle | PlanBillingCycle | MONTHLY、YEARLY |
| 套餐状态 | PlanStatus | PlanStatus | ACTIVE、INACTIVE |
| HTTP 请求方法 | HttpMethod | HttpRequestMethod | GET、POST |

新增选项时同步修改两端枚举；前端表单、筛选项和标签引用集中元数据，避免页面重复定义。用户和套餐 API 文件继续导出对应类型供现有调用方使用。
请求日志原始方法仍以字符串展示，非 GET/POST 的历史日志使用默认标签颜色；方法筛选仅支持上述枚举值。

## 移除的功能

- 字典管理菜单、页面及 `/admin/dicts` 路由。
- `/api/admin/dicts/**` 下全部字典管理接口。
- `/api/public/dict/**` 下全部字典查询接口。
- 前端字典 API 和 Pinia 字典缓存，不再需要异步加载字典。

数据库通过 `V1__drop_dictionary_tables.sql` 在下次后端启动时删除 `sys_dict_item` 和 `sys_dict_type` 及其中配置；`database/schema.sql` 同步移除字典建表和初始化数据。此前通过字典页面自定义的标签、颜色等配置不再生效，统一以代码枚举为准。
