# 💻 后端编码规范

本目录维护后端 API 设计、Spring MVC Controller、Service 业务实现、事务和 MyBatis-Plus Mapper 约定。规范依据当前 Spring MVC、Spring Boot、MyBatis-Plus 和 MySQL 项目实现整理。

| 文档 | 内容 |
| --- | --- |
| [API 设计与 RESTful 风格](api-design.md) | URI、HTTP 方法、状态码、请求与响应契约、分页和兼容性。 |
| [Controller 层规范](controller-layer.md) | Spring MVC 路由、参数绑定、校验、授权、响应和职责边界。 |
| [Service 层规范](service-layer.md) | 用例组织、业务规则、依赖、DTO 转换、事务边界和回滚语义。 |
| [Mapper 与 MyBatis 规范](mapper-mybatis.md) | BaseMapper、条件构造、分页、XML 参数、安全和更新结果。 |

新增代码按相关主题查阅细则，维护已有接口时先核对实际调用和数据契约。模块边界、命名与注释、已有组件的调用方式分别见[架构规范](../architecture/README.md)、[命名规范](../naming/README.md)和[组件规范](../components/README.md)。

✅ **正例** 新增业务接口时按 API 设计、Controller、Service、事务和 Mapper 各自职责组织实现。

❌ **反例** 在 Controller 直接拼接 SQL、实现业务事务并手工构造与项目不一致的响应体。
