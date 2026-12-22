# Aster

本地优先的跨平台密码管理器，使用 Kotlin Multiplatform + Compose Multiplatform 构建，覆盖 Android、iOS 与桌面端。

## 技术栈

- Kotlin 2.4.21，Compose Multiplatform 1.12.2，Material 3，Koin 4.2.2
- Room 2.8.5 + KSP，SQLite 驱动 `sqlite-bundled`
- Navigation 3 1.2.0，Lifecycle 2.11.0
- ANTLR Kotlin 1.0.14，生成语法 `AsterSchema.g4`
- 版本统一在 `gradle/libs.versions.toml` 管理

## 目录

| 路径 | 职责 |
| --- | --- |
| `composeApp/` | KMP 共享模块：Compose UI、Room 数据层、类型定义 DSL；桌面端入口 `Main.kt` 在此 |
| `androidApp/` | Android 应用入口（`AsterApplication`、`MainActivity`） |
| `iosApp/` | iOS 的 Xcode 工程与 SwiftUI 壳 |
| `composeApp/src/commonMain/antlr/` | `AsterSchema.g4` 类型定义 DSL 语法 |
| `composeApp/src/commonMain/composeResources/files/schema/` | 内置类型的 DSL 定义资源（`*.aster`） |
| `composeApp/src/commonMain/kotlin/com/lovelycatv/aster/dsl/` | DSL 内置类型目录与加载入口 |
| `composeApp/src/commonMain/kotlin/com/lovelycatv/aster/ui/theme/` | 主题与设计 token：`AsterTheme`、`AsterDimens`、`AsterTypography`、`AsterOpacity` |
| `composeApp/src/commonMain/kotlin/com/lovelycatv/aster/ui/component/` | 跨页面通用组件与 `icon/` 下的自绘图标 |
| `composeApp/src/commonMain/kotlin/com/lovelycatv/aster/ui/page/` | 业务页面，一页一目录（如 `page/vault/`） |
| `composeApp/src/commonMain/kotlin/com/lovelycatv/aster/di/` | Koin 模块，统一注册数据库与数据服务 |
| `composeApp/src/commonMain/kotlin/com/lovelycatv/aster/common/` | 跨模块共享的通用领域模型与静态数据 |
| `.claude/skills/figma-design/` | 从 Figma 读取设计稿并按项目定义实现的技能说明 |

## 数据模型（MVP）

四张表，明文存储：

- `vault`：保险库（默认一条 `vault_default`）
- `item`：条目主体（`vault_id`、`type_id`、`title`、时间戳）
- `item_field`：字段值（`item_id`、`group_key`、`group_index`、`field_key`、`value`）
- `type_definition`：用户自定义类型的 DSL 原文

内置类型随应用资源发布；字段类型、掩码、激活条件由类型定义推导，不落入 `item_field`。

## 规则

### 数据层

`db` 包必须有 `entity`、`dao`、`service` 三个子包：

- `entity`：Room 实体与表定义，类名以 `Entity` 结尾
- `dao`：Room DAO，只放数据访问方法
- `service`：数据服务，负责单表查询后的组装、业务判断与事务编排，类名以 `Service` 结尾

- 数据库通用约束（禁止 join、单表查询、第三范式、关联以普通列表达）遵循上级仓库 `../CLAUDE.md` 的硬性规则。

### 界面与主题

`ui` 包按三层组织，依赖方向只能是 `page → component → theme`，禁止反向：

- `ui/theme/`：只放主题与设计 token（`AsterTheme`、`AsterDimens`、`AsterTypography`、`AsterOpacity`），不依赖其它界面层。
- `ui/component/`：跨页面复用的通用组件，命名描述 UI 语义，不使用业务或页面词汇，不放业务数据；自绘图标集中在 `ui/component/icon/`。
- `ui/page/<page>/`：业务页面，一页一目录。`XxxScreen.kt` 承载页面组装与页面私有的区块组件（如头部、卡片、列表、底部栏），同一页面的组件可按内聚写入同一文件或少量文件，不强制一组件一文件；页面私有的展示模型与示例数据放同目录；被第二个页面使用时才上提到 `component`。
- 预览只加在页面主入口与独立主视图（如 `App`、`XxxScreen`、底部抽屉），页面内部私有组件、通用组件与图标不单独写预览；预览函数命名为 `XxxPreview`，与主入口同文件并包裹 `AsterTheme`，无参主入口直接标注 `@Preview` 即可。
- 组件文件与组件同名。

组件使用规则：

- 界面一律使用 Material 3 标准组件实现。
- 仅当标准组件无法满足明确的定制需求时，方可使用其下层基础组件，并在注释中说明定制点。
- 标识符命名须与当前实现一致，实现更换后同步更名。

设计 token 使用规则：

- 颜色只使用 `MaterialTheme.colorScheme` 标准角色，透明度使用 `AsterOpacity` 档位。
- 字体只使用 `MaterialTheme.typography` 槽位，字重与字距使用 `AsterFontWeight`、`AsterLetterSpacing`。
- 间距使用 `AsterSpacing`，图标尺寸使用 `AsterSizes`，圆角使用 `AsterRadius`。
- 控件骨架尺寸（高度、宽度等结构值）允许直接写 `dp`，不建 token。
- 禁止把设计稿画板尺寸写死为窗口尺寸或容器上限，界面按实际空间自适应。
- 图标使用 `ui/component/icon/` 的 Canvas 自绘，或按 24×24 网格新增自绘，颜色由调用方传入。
- 从 Figma 读取设计稿按 `.claude/skills/figma-design/SKILL.md` 执行，项目已有定义是基准。

### 界面文案

界面文案遵循上级仓库「文档与注释的语言」一节，并满足以下要求：

- 专业、简洁、精炼，不丢失用户操作所需的关键信息。
- 只陈述功能、状态与结果，禁止一切口语化表达，不使用第二人称、语气词、哄劝、口号与营销性修饰。
- 不声明未实现的能力，不重复控件与布局已表达的语义。
- 不承载信息的装饰性文案不保留。
- 各语言资源语义一致，按目标语言的书面语书写，不逐字直译。

### 依赖注入

- 数据服务由 Koin 模块统一注册与解析，界面层通过 `koinInject` 获取，不手动创建或传递服务实例。
- 各平台入口负责创建数据库并启动 Koin。

### 工程

- 除 `ui` 包外，一个 Kotlin 文件只允许一个顶层定义，文件名与定义同名；出现第二个顶层定义即拆分。
- 构建验证：`:composeApp:desktopTest`、`:composeApp:compileKotlinIosSimulatorArm64`、`:androidApp:assembleDebug`。
- 不自行启动或停止应用与服务进程。
- 文档与代码注释使用专业、简洁的书面语，注释说明原因，不复述代码。
- 上级通用规范见 `../CLAUDE.md` 与 `../.claude/rules/`。

### 提交信息

- 提交信息使用英文，格式固定为 `<type>(<scope>): <subject>`，一行一句；`type` 仅取 `feat` / `fix` / `refactor` / `test` / `ci` 之一，`scope` 明确到改动所属的模块或功能范围，不得使用项目名或省略。
- 不自行执行任何 git 命令，只给出提交信息由用户自行提交。
