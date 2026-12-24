---
paths:
  - "composeApp/**"
---

# 界面与主题规范

约束 `ui` 包的分层结构、页面组织、组件选用与 Material 3 样式实现，适用于 `composeApp` 模块的界面代码。

## 分层结构

`ui` 包按三层组织，依赖方向只能是 `page → component → theme`，禁止反向：

- `ui/theme/`：只放主题配置（`AsterTheme`：完整 Material 3 色彩角色、默认 `Shapes` 与 `Typography`），不依赖其它界面层，不新建 token 对象。
- `ui/component/`：跨页面复用的通用组件，命名描述 UI 语义，不使用业务或页面词汇，不放业务数据；自绘图标集中在 `ui/component/icon/`。
- `ui/page/` 固定为一个根加四个页面目录。`root/` 是应用根：`AppRoot` 按类型定义就绪状态与当前库解锁状态在引导、解锁与主界面之间切换，`RootHost` 用 `NavDisplay` 承载根级路由（主界面、保险库管理与切换未解锁库的解锁页）。`onboarding/`（无库引导）、`unlock/`（解锁与主密码弹窗）、`main/`（主界面）、`vaultmanage/`（保险库管理）与根平级；`main/` 下的 `vault`、`favorites`、`typeitems`、`generator`、`settings` 是五个子页面，`typeitems` 展示按文件夹路径展平分组后的指定类型条目，`item` 放条目详情与编辑，`folder` 放文件夹的命名、选择与删除弹窗，`MainHost` 承载主界面内部的返回栈，子页面不进入根级路由。

## 页面组织

- `ui/page/<page>/`：`XxxScreen.kt` 承载页面组装与页面私有的区块组件（如头部、卡片、列表、底部栏），同一页面的组件可按内聚写入同一文件或少量文件，不强制一组件一文件；页面私有的展示模型与示例数据放同目录；被第二个页面使用时才上提到 `component`。
- 预览只加在页面主入口与独立主视图（如 `App`、`XxxScreen`、底部抽屉），页面内部私有组件、通用组件与图标不单独写预览；预览函数命名为 `XxxPreview`，与主入口同文件并包裹 `AsterTheme`，无参主入口直接标注 `@Preview` 即可。
- 组件文件与组件同名。

## 组件使用规则

- 界面一律使用 Material 3 标准组件实现。
- 优先使用 `ui/component/` 下已有的通用组件，不重复实现已有组件。
- 可能出现复用场景的界面块，优先拆为独立通用组件再在页面中使用。
- 仅当标准组件无法满足明确的定制需求时，方可使用其下层基础组件，并在注释中说明定制点。
- 标识符命名须与当前实现一致，实现更换后同步更名。

## Material 3 样式规则

- 界面按 Material 3 默认样式实现：间距、尺寸、圆角、字重与字距使用组件默认值，不引入自定义 token 体系；确需指定时直接写 `dp` 或 `sp`。
- 颜色只使用 `MaterialTheme.colorScheme` 标准角色，容器层级用 `surfaceContainerLowest` 至 `surfaceContainerHighest` 表达，不写色值；各角色的用途与选用按 `.claude/rules/color-roles.md` 执行。
- 字体只使用 `MaterialTheme.typography` 槽位，形状只使用 `MaterialTheme.shapes` 槽位。
- 页面骨架用 `Scaffold` 承载 `TopAppBar` 与 `NavigationBar`，内容区按 `paddingValues` 留白。
- 顶栏统一使用 `ui/component/AsterTopAppBar.kt` 的 `AsterTopAppBar`，保持 Material 3 `TopAppBar` 默认容器色与高度，不改成透明或与页面同色。
- 列表、卡片、对话框分别用 `ListItem`、`Card`、`AlertDialog` 等标准组件，不自绘指示条、分割线与手写高度，行为由组件默认样式表达。
- 禁止把设计稿画板尺寸写死为窗口尺寸或容器上限，界面按实际空间自适应。
- 图标使用 `ui/component/icon/` 的 Canvas 自绘，按 24×24 网格绘制，默认 24dp，颜色由调用方传入。

## 设计稿与规范引用

- 从 Figma 读取设计稿按 `.claude/skills/figma-design/SKILL.md` 执行，项目已有定义是基准。
- 新增或修改 `.claude/skills/` 下的技能按 `.claude/skills/writing-skills/SKILL.md` 执行，新增或修改 `.claude/rules/` 下的规则按 `.claude/skills/writing-rules/SKILL.md` 执行。
