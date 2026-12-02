# AI编程助手行为规范与编码规则

# AI行为规范

- 始终用中文进行回答
- 使用superpowers编写执行计划与方案都必须是中文的
- 代码全部使用文件统一使用 UTF-8（无 BOM）的编码方式进行编码

# 项目概览

本项目为 前后端同仓全栈应用，包含：

```plain text
jayboot
├── jay-boot-backend  # 后端服务
├── jay-boot-frontend # 前端服务
├── database       # DB脚本
├── design         # 设计文档
└── scripts        # 自动化脚本
```

# 代码质量要求

- **可测试性**：编写可测试的代码，组件应保持单一职责，没有我的允许不能创建测试用例
- **DRY 原则**：避免重复代码，提取共用逻辑到单独的函数或类
- **代码简洁**：保持代码简洁明了，遵循 KISS 原则（保持简单直接），每个方法行数不超过300行
- **命名规范**：使用描述性的变量、函数和类名，反映其用途和含义
- **注释文档**：为复杂逻辑添加注释，编写清晰的文档说明功能和用法
- **风格一致**：遵循项目或语言的官方风格指南和代码约定
- **利用生态**：优先使用成熟的库和工具，避免不必要的自定义实现
- **架构设计**：考虑代码的可维护性、可扩展性和性能需求
- **版本控制**：编写有意义的提交信息，保持逻辑相关的更改在同一提交中
- **异常处理**：正确处理边缘情况和错误，提供有用的错误信息 


# 请求规范
仅允许使用 GET 和 POST 两种请求方式
GET: 用于数据查询和获取
POST: 用于数据创建、更新、删除


# 数据库规范
必须包含 creator_id、creator_name、updater_id、updater_name、created_time、updated_time、is_deleted

## 固定业务枚举规范

- 用户角色、用户状态、套餐计费周期、套餐状态和 HTTP 请求方法由前后端分别维护枚举，不再使用字典表或字典查询接口。
- 后端枚举位于 `jay-boot-backend/src/main/java/com/jaycong/boot/common/constant/enums`，前端枚举及显示元数据集中于 `jay-boot-frontend/src/enums/business.ts`。
- 新增或修改枚举值时，必须同步两端编码、标签和使用位置，保持已有数据库编码兼容；前端表单、筛选项和标签统一引用枚举元数据。

## Flyway 增量迁移规范

- 当前开发数据库只接管后续增量，现有表结构作为版本 0，不生成或自动执行全量初始化迁移。
- 修改表、字段、索引或需要随版本执行的数据变更时，必须在 `jay-boot-backend/src/main/resources/db/migration` 新增迁移 SQL，不能只修改实体或 `database/schema.sql`。
- 命名使用 `V<递增整数>__<英文描述>.sql`（两个下划线），从 `V1` 开始，新增前检查已有最大版本，禁止重复版本或补入较小版本。
- 已执行的迁移文件禁止修改、重命名或删除；修正必须新增更高版本脚本。
- 迁移由后端启动自动执行，不再要求用户手动执行同一份 SQL；除非明确要求，不提前直接执行待迁移脚本。
- 迁移文件使用 UTF-8（无 BOM）；新建业务表必须包含上述审计字段，Flyway 自带历史表保持工具默认结构。
- 详细使用方式及失败处理见 `jay-boot-backend/src/main/resources/db/migration/README.md`。


# 前端开发规范
开发前端代码时必须加载@rules/frontend/develop.md文件并遵守其中的规范

# 后端开发规范
开发后端代码时必须加载@rules/backend/java.md文件并遵守其中的规范

# 禁止行为（非常重要）

AI 绝对禁止：

- 修改部署脚本
- 重构整个项目结构

# AI 输出代码要求

生成代码必须：
- 可直接运行
- 不留 TODO
- 不写伪代码
- 不省略 import

# 构建与编码操作规范（Maven）

当前后端目录下可以直接运行mvn命令
- 后端代码改动后，默认执行一次编译验证（不跑测试）：
- 构建失败时，必须在回复中明确：
  - 失败命令
  - 首个关键报错
  - 涉及文件路径

# 文件编码规范（必须遵守）

- Java/SQL/YAML/Markdown 文件统一使用 `UTF-8（无 BOM）`。
- 禁止写入 `UTF-8 BOM`，避免 `javac` 报错：`非法字符: '\ufeff'`。
- 修改文件后若出现编码异常，优先先修复编码再继续功能开发。


## 数据库地址

url: jdbc:mysql://127.0.0.1:3306/jay_boot?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=true
username: root
password: root
