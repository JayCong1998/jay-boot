# 📚 项目规范

本目录用于维护适用于本仓库的长期开发约定。需求说明、接口细节和数据库变更记录仍放在各自业务文档中，避免在规范里重复维护。

## 📁 目录

```text
spec/
├── README.md
├── backend/    # 后端规范
└── frontend/   # 管理端与用户端前端规范
```

## 🧭 阅读方式

- 所有任务先阅读仓库根目录的 [`AGENTS.md`](../AGENTS.md)，了解技术栈、项目结构和常用验证命令。
- 后端任务阅读 [`backend/README.md`](backend/README.md)，再结合目标模块内的 README、配置和相邻实现。
- 后端 Java 命名与注释约定见[后端命名规范入口](backend/naming/README.md)。
- API、Controller、Service、事务和 MyBatis 约定见[后端编码规范入口](backend/coding/README.md)。
- 前端任务阅读 [`frontend/README.md`](frontend/README.md)，再结合 `mall-admin-ui` 或 `mall-portal-ui` 中的 README、API 文档和相邻实现。
- 跨越前后端的接口改动同时阅读两侧约定，并核对后端接口和前端 API 文档、类型及调用。
- 数据库改动还需阅读 [`mall-domain` 的迁移说明](../mall-domain/src/main/resources/db/migration/README.md)，确认现有数据库脚本和迁移版本。

## 🛠️ 维护约定

- 规范以本仓库实际采用的 Java、Spring MVC、MyBatis-Plus 和 Vue 技术栈为基础，不直接复制其他项目的框架规则或代码示例。
- 每份规范聚焦一个长期主题。总入口负责索引，详细约定放在对应主题文档中，避免多处重复定义。
- 章节标题可用 Emoji 标识主题，示例统一用 ✅ **正例** 和 ❌ **反例**，并说明各自对应的规则。
- 新增或移动规范文件时同步更新本目录索引和根目录 `AGENTS.md` 中的阅读指引。
- 文档与实际实现不一致时，先核对源码、构建配置和数据库脚本，再明确记录适用规则。

✅ **正例** 把 Java 方法命名规则写在命名规范里，更新入口导航指向该文档。

❌ **反例** 在多个入口里分别维护同一条命名规则，修改时只更新其中一份。
