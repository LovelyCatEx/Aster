# Aster

本地优先的跨平台密码管理器，使用 Kotlin Multiplatform + Compose Multiplatform 构建，覆盖 Android、iOS 与桌面端。

## 技术栈

- Kotlin 2.4.21，Compose Multiplatform 1.12.2，Material 3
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
| `composeApp/src/commonMain/kotlin/com/lovelycatv/aster/ui/theme/` | 主题与设计 token：`AsterTheme`、`AsterDimens`、`AsterTypography`、`AsterOpacity` |
| `composeApp/src/commonMain/kotlin/com/lovelycatv/aster/ui/component/` | 跨页面通用组件与 `icon/` 下的自绘图标 |
| `composeApp/src/commonMain/kotlin/com/lovelycatv/aster/ui/page/` | 业务页面，一页一目录（如 `page/vault/`） |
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

**不允许一个文件多个定义，必须拆分。**

- 一个文件只包含一个顶层定义（entity、DAO、service、扩展类等），文件名与定义同名。
- 实体、DAO、服务不得合并书写，也不得在一个文件里声明多个实体或多个 DAO，出现第二个定义即拆分。
- 数据库通用约束（禁止 join、单表查询、第三范式、关联以普通列表达）遵循上级仓库 `../CLAUDE.md` 的硬性规则。

### 界面与主题

`ui` 包按三层组织，依赖方向只能是 `page → component → theme`，禁止反向：

- `ui/theme/`：只放主题与设计 token（`AsterTheme`、`AsterDimens`、`AsterTypography`、`AsterOpacity`），不依赖其它界面层。
- `ui/component/`：跨页面复用的通用组件，命名描述 UI 语义，不使用业务或页面词汇，不放业务数据；自绘图标集中在 `ui/component/icon/`。
- `ui/page/<page>/`：业务页面，一页一目录。`XxxScreen.kt` 只做组装；页面私有的子组件、展示模型、示例数据放同目录；被第二个页面使用时才上提到 `component`。
- 预览函数以 `@Preview` 标注，命名为 `XxxPreview`，与被预览组件同文件，包裹 `AsterTheme` 并补足背景；能预览的组件、页面区块、图标组都提供预览，不单独建预览文件，无参组件直接标注 `@Preview` 即可。
- 组件文件与组件同名。

设计 token 使用规则：

- 颜色只使用 `MaterialTheme.colorScheme` 标准角色，透明度使用 `AsterOpacity` 档位。
- 字体只使用 `MaterialTheme.typography` 槽位，字重与字距使用 `AsterFontWeight`、`AsterLetterSpacing`。
- 间距使用 `AsterSpacing`，图标尺寸使用 `AsterSizes`，圆角使用 `AsterRadius`。
- 控件骨架尺寸（高度、宽度等结构值）允许直接写 `dp`，不建 token。
- 禁止把设计稿画板尺寸写死为窗口尺寸或容器上限，界面按实际空间自适应。
- 图标使用 `ui/component/icon/` 的 Canvas 自绘，或按 24×24 网格新增自绘，颜色由调用方传入。
- 从 Figma 读取设计稿按 `.claude/skills/figma-design/SKILL.md` 执行，项目已有定义是基准。

### 工程

- 构建验证：`:composeApp:desktopTest`、`:composeApp:compileKotlinIosSimulatorArm64`、`:androidApp:assembleDebug`。
- 不自行启动或停止应用与服务进程。
- 文档与代码注释使用专业、简洁的书面语，注释说明原因，不复述代码。
- 上级通用规范见 `../CLAUDE.md` 与 `../.claude/rules/`。
