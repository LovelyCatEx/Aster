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
| `core/` | 无界面的 KMP 共享核心，不依赖 Compose，供 composeApp、androidApp 与 iOS 自动填充扩展共用 |
| `core/src/commonMain/antlr/` | `AsterSchema.g4` 类型定义 DSL 语法 |
| `core/src/commonMain/kotlin/com/lovelycatv/aster/db/` | Room 数据层：实体、DAO 与数据服务 |
| `core/src/commonMain/kotlin/com/lovelycatv/aster/dsl/` | DSL 解析器与类型定义模型 |
| `core/src/commonMain/kotlin/com/lovelycatv/aster/otp/` | TOTP 生成与 otpauth URI 解析 |
| `core/src/commonMain/kotlin/com/lovelycatv/aster/generator/` | 随机密码与口令生成、熵估计与强度等级 |
| `core/src/commonMain/kotlin/com/lovelycatv/aster/backup/` | `.asterbackup` 备份格式、导出与导入服务、文件读写平台能力 |
| `core/src/commonMain/kotlin/com/lovelycatv/aster/autofill/` | 自动填充字段映射与平台能力接口 |
| `core/src/commonMain/kotlin/com/lovelycatv/aster/common/` | 跨模块共享的通用数据模型、静态数据与通用算法工具 |
| `core/src/commonMain/kotlin/com/lovelycatv/aster/util/` | 跨平台通用工具与平台相关能力的接口声明 |
| `composeApp/` | KMP 共享模块：Compose UI、界面文案资源与内置类型目录；桌面端入口 `Main.kt` 在此 |
| `composeApp/src/commonMain/composeResources/files/schema/` | 内置类型的 DSL 定义资源（`*.aster`）与多语言文案 |
| `composeApp/src/commonMain/kotlin/com/lovelycatv/aster/dsl/` | DSL 内置类型目录与资源加载入口 `BuiltinTypeCatalog` |
| `composeApp/src/commonMain/kotlin/com/lovelycatv/aster/i18n/` | 界面语言切换与多语言文案解析 |
| `composeApp/src/commonMain/kotlin/com/lovelycatv/aster/ui/theme/` | 主题：`AsterTheme`，完整 Material 3 色彩角色与默认 shapes、typography |
| `composeApp/src/commonMain/kotlin/com/lovelycatv/aster/ui/component/` | 跨页面通用组件与 `icon/` 下的自绘图标 |
| `composeApp/src/commonMain/kotlin/com/lovelycatv/aster/ui/page/` | 业务页面：应用根 `root/`、引导 `onboarding/`、解锁 `unlock/`、主界面 `main/`、保险库管理 `vaultmanage/` |
| `composeApp/src/commonMain/kotlin/com/lovelycatv/aster/di/` | Koin 模块，统一注册数据库与数据服务 |
| `androidApp/` | Android 应用入口（`AsterApplication`、`MainActivity`）与自动填充服务 `AsterAutofillService` |
| `iosApp/` | iOS 的 Xcode 工程与 SwiftUI 壳 |
| `iosApp/AsterAutofill/` | iOS 自动填充扩展（凭据提供控制器、`AsterCore` 桥接调用与 entitlements） |
| `.claude/skills/figma-design/` | 从 Figma 读取设计稿并按项目定义实现的技能说明 |
| `.claude/skills/writing-skills/` | 编写技能说明（`SKILL.md`）的规范与流程 |
| `.claude/skills/writing-rules/` | 编写路径作用域规则（`.claude/rules/`）的规范与流程 |
| `.claude/rules/` | 项目内编码规范：类型定义 DSL、iOS 桥接、配色角色与数据实体 |

## 数据模型

主键一律自增 Long，类型与枚举定义另存一列语义标识。

- `vault`：保险库
- `vault_key`：数据密钥包装，主密码与系统密钥库各一条，拆成 `iterations`、`salt`、`iv`、`ciphertext`、`mac` 列
- `item`：条目主体（`vault_id`、`type_id`、`type_version`、标题密文三列、收藏、排序、时间戳）
- `item_field`：字段（`item_id`、`group_key`、`group_index`、`field_key`、值密文三列）
- `type_definition`：类型定义 DSL 原文与版本
- `enum_definition`：枚举定义 DSL 原文与版本
- `preference`：本机偏好

标题与字段值的密文拆成 `iv`、`ciphertext`、`mac` 三列 base64 文本；内置类型随应用资源发布，字段类型、掩码、激活条件由类型定义推导，不落入 `item_field`。

## 未发布阶段

应用尚未正式发布，不存在需要兼容的历史数据与历史文件。

- 数据库结构与文件格式直接收敛到当前定义，不保留旧版兼容分支与兼容读取。
- 数据库版本固定为 1，不新增迁移，结构变更直接改写当前定义。
- 文件格式不设版本号，不因结构变更递增版本。
- 密文与密钥包装按原子列存储，不携带版本标记。
- 类型定义的版本号在开发阶段不递增。
- 数据库结构变更时须先提醒用户是否清空本机数据库；用户测试期间保留既有数据库文件。

## 规则

### 包结构

- 模块依赖方向为 composeApp、androidApp 与 iOS 扩展指向 `core`，`core` 不依赖 Compose 与界面层。
- 与业务无关的通用算法与工具一律放 `common/`，业务包只承载该域的概念与逻辑；通用实现落入业务包会导致其他业务域无法复用并产生重复副本。
- 依赖方向只能是业务包引用 `common/`，`common/` 不得引用任何业务包。
- 同一能力只保留一份实现并置于公共包，其他位置直接复用，不复制、不按业务域另起实现。
- 新增包前先判定其内容是否与业务域绑定；不绑定的内容放入 `common/`，不新建业务包。

### 数据层

`core` 模块的 `db` 包必须有 `entity`、`dao`、`service` 三个子包：

- `entity`：Room 实体与表定义，类名以 `Entity` 结尾，注解与属性排版按 `.claude/rules/db-entity.md` 执行
- `dao`：Room DAO，只放数据访问方法
- `service`：数据服务，负责单表查询后的组装、业务判断与事务编排，类名以 `Service` 结尾

- 数据库通用约束（禁止 join、单表查询、第三范式、关联以普通列表达）遵循上级仓库 `../CLAUDE.md` 的硬性规则。

### 内部类型

- `typeId` 以 `_` 开头的类型为内部类型，由应用逻辑解释，不对应 `.aster` 定义。
- 内部类型不能被条目编辑器打开；展示所需的名称与图标由应用代码提供。

### 界面与主题

`ui` 包按三层组织，依赖方向只能是 `page → component → theme`，禁止反向：

- `ui/theme/`：只放主题配置（`AsterTheme`：完整 Material 3 色彩角色、默认 `Shapes` 与 `Typography`），不依赖其它界面层，不新建 token 对象。
- `ui/component/`：跨页面复用的通用组件，命名描述 UI 语义，不使用业务或页面词汇，不放业务数据；自绘图标集中在 `ui/component/icon/`。
- `ui/page/` 固定为一个根加四个页面目录。`root/` 是应用根：`AppRoot` 按类型定义就绪状态与当前库解锁状态在引导、解锁与主界面之间切换，`RootHost` 用 `NavDisplay` 承载根级路由（主界面、保险库管理与切换未解锁库的解锁页）。`onboarding/`（无库引导）、`unlock/`（解锁与主密码弹窗）、`main/`（主界面）、`vaultmanage/`（保险库管理）与根平级；`main/` 下的 `vault`、`favorites`、`generator`、`settings` 是四个子页面，`item` 放条目详情与编辑，`folder` 放文件夹的命名、选择与删除弹窗，`MainHost` 承载主界面内部的返回栈，子页面不进入根级路由。
- `ui/page/<page>/`：`XxxScreen.kt` 承载页面组装与页面私有的区块组件（如头部、卡片、列表、底部栏），同一页面的组件可按内聚写入同一文件或少量文件，不强制一组件一文件；页面私有的展示模型与示例数据放同目录；被第二个页面使用时才上提到 `component`。
- 预览只加在页面主入口与独立主视图（如 `App`、`XxxScreen`、底部抽屉），页面内部私有组件、通用组件与图标不单独写预览；预览函数命名为 `XxxPreview`，与主入口同文件并包裹 `AsterTheme`，无参主入口直接标注 `@Preview` 即可。
- 组件文件与组件同名。

组件使用规则：

- 界面一律使用 Material 3 标准组件实现。
- 仅当标准组件无法满足明确的定制需求时，方可使用其下层基础组件，并在注释中说明定制点。
- 标识符命名须与当前实现一致，实现更换后同步更名。

Material 3 样式规则：

- 界面按 Material 3 默认样式实现：间距、尺寸、圆角、字重与字距使用组件默认值，不引入自定义 token 体系；确需指定时直接写 `dp` 或 `sp`。
- 颜色只使用 `MaterialTheme.colorScheme` 标准角色，容器层级用 `surfaceContainerLowest` 至 `surfaceContainerHighest` 表达，不写色值；各角色的用途与选用按 `.claude/rules/color-roles.md` 执行。
- 字体只使用 `MaterialTheme.typography` 槽位，形状只使用 `MaterialTheme.shapes` 槽位。
- 页面骨架用 `Scaffold` 承载 `TopAppBar` 与 `NavigationBar`，内容区按 `paddingValues` 留白。
- 顶栏统一使用 `ui/component/AsterTopAppBar.kt` 的 `AsterTopAppBar`，保持 Material 3 `TopAppBar` 默认容器色与高度，不改成透明或与页面同色。
- 列表、卡片、对话框分别用 `ListItem`、`Card`、`AlertDialog` 等标准组件，不自绘指示条、分割线与手写高度，行为由组件默认样式表达。
- 禁止把设计稿画板尺寸写死为窗口尺寸或容器上限，界面按实际空间自适应。
- 图标使用 `ui/component/icon/` 的 Canvas 自绘，按 24×24 网格绘制，默认 24dp，颜色由调用方传入。
- 从 Figma 读取设计稿按 `.claude/skills/figma-design/SKILL.md` 执行，项目已有定义是基准。
- 新增或修改 `.claude/skills/` 下的技能按 `.claude/skills/writing-skills/SKILL.md` 执行，新增或修改 `.claude/rules/` 下的规则按 `.claude/skills/writing-rules/SKILL.md` 执行。

### 界面文案

界面文案遵循上级仓库「文档与注释的语言」一节，并满足以下要求：

- 专业、简洁、精炼，不丢失用户操作所需的关键信息。
- 只陈述功能、状态与结果，禁止一切口语化表达，不使用第二人称、语气词、哄劝、口号与营销性修饰。
- 不声明未实现的能力，不重复控件与布局已表达的语义。
- 不承载信息的装饰性文案不保留。
- 各语言资源语义一致，按目标语言的书面语书写，不逐字直译。

### 依赖注入

- 数据服务由 Koin 模块统一注册与解析，界面层通过 `koinInject` 获取，不手动创建或传递服务实例。
- 各平台入口负责创建数据库并启动 Koin；iOS 自动填充扩展为独立进程，不启动 Koin，由 `core` 的 `AutofillBridge` 直接构造数据库与数据服务。

### 代码注释

- 注释与文档使用专业、简洁的书面语，一句一个事实。
- 类与对象的说明使用 KDoc `/** */`；函数内的步骤注释使用行注释 `//`。
- 数据类必须有类级 KDoc 注释，并为每个属性在上方添加行注释，说明含义与取值。
- 业务逻辑函数必须按执行步骤添加序号注释：`// 1. 步骤说明`、`// 2. ...`，序号连续递增，每条序号注释与上一行之间空一行；步骤说明陈述该步的处理与结果。
- 其余注释说明原因，不复述代码。

### 工程

- 除 `ui` 包外，一个 Kotlin 文件只允许一个顶层定义，文件名与定义同名；出现第二个顶层定义即拆分。
- 取值来自固定集合且存在对应枚举时，字段类型必须使用枚举，不得使用字符串。
- 构建验证：`:composeApp:desktopTest`、`:composeApp:compileKotlinIosSimulatorArm64`、`:androidApp:assembleDebug`。
- 不自行启动或停止应用与服务进程。
- 项目内规范见 `.claude/rules/`，上级通用规范见 `../CLAUDE.md` 与 `../.claude/rules/`。

### 提交信息

- 提交信息使用英文，格式固定为 `<type>(<scope>): <subject>`，一行一句；`type` 仅取 `feat` / `fix` / `refactor` / `test` / `ci` 之一，`scope` 明确到改动所属的模块或功能范围，不得使用项目名或省略。
- 不自行执行任何 git 命令，只给出提交信息由用户自行提交。
