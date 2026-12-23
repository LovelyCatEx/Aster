---
paths:
  - "composeApp/src/commonMain/kotlin/com/lovelycatv/aster/ui/**"
---

# 配色角色规范

约束 Material 3 色彩角色的用途与选用，适用于 `ui` 包内的界面代码与 `AsterTheme` 的角色定义。

## 总则

- 界面颜色只取自 `MaterialTheme.colorScheme` 的角色，不写色值、不自建 token 对象。
- 底色与其上的文字、图标必须成对：`primary` 配 `onPrimary`，`primaryContainer` 配 `onPrimaryContainer`，其余角色同理。
- 大面积背景只用 `surface` 与 `surfaceContainer*`；`primary`、`secondary`、`tertiary`、`error` 及其 `*Container` 只用于小面积强调块。
- 角色能表达语义时必须显式指定对应角色，不得依赖组件默认值或近似角色凑合（应用尽用）；组件默认色不符合语义时覆写为正确角色。
- 深浅色主题共用同一组角色名，代码不按主题分支取色。

## 主色系

- `primary`：强调操作与选中态，用于主按钮底、Switch 开启、FilterChip 选中、进度条、可点击文本与强调图标（顶栏类型图标、收藏星标、OTP 验证码数字、设置页分组标题）。
- `onPrimary`：`primary` 底上的文字与图标。
- `primaryContainer`：主色的浅色容器，用于大块被强调区域（详情页 OTP 卡片、类型图标方块、设置页头像圆底）。
- `onPrimaryContainer`：`primaryContainer` 上的文字与图标。
- `secondary` / `onSecondary`：比主色弱一档的次要强调，一般交给组件默认值。
- `secondaryContainer` / `onSecondaryContainer`：比 `primaryContainer` 更弱的容器，用于标识性小圆底（列表条目类型图标圆底、添加条目类型列表圆底）。
- `tertiary` / `onTertiary` / `tertiaryContainer` / `onTertiaryContainer`：与主色区分的第三强调色，用于需要与主色区分的场景，不用于大面积背景。

## 错误色系

- `error`：校验失败文字、错误态图标与危险操作强调。
- `onError`：`error` 底上的文字与图标。
- `errorContainer` / `onErrorContainer`：错误提示块底色与文字（详情页 OTP 不可用卡片）。

## 中性面与描边

- `background` / `onBackground`：窗口最底层底色与文字（应用切后台时的遮挡色）。
- `surface` / `onSurface`：页面与卡片上的默认内容面与正文文字（Scaffold 容器、TopAppBar、ListItem 默认底色）。
- `surfaceVariant` / `onSurfaceVariant`：次要文字与图标、占位符、字段标签；`surfaceVariant` 只作组件内部填充，不作页面或卡片底色。
- `surfaceTint`：高度着色（tonal elevation），由组件在抬高时叠加，不直接当底色使用。
- `inverseSurface` / `inverseOnSurface`：与页面反色的浮层（Snackbar、Tooltip）。
- `inversePrimary`：反色浮层上的主色动作（Snackbar 动作文字）。
- `outline`：需要清晰边界的中性描边（OutlinedTextField、OutlinedButton、未选中控件）。
- `outlineVariant`：更淡的分隔线与轨道（HorizontalDivider、卡片内分割线）。
- `scrim`：模态遮罩（AlertDialog、ModalBottomSheet 的背景变暗）。

## 容器层级

层级从浅到深：页面 `surface` → 分组卡片 `surfaceContainer` → 卡内控件 `surfaceContainerHigh`。

- `surfaceContainerLowest`：最亮最浮的面，用于菜单、对话框、选择器内的白底。
- `surfaceContainerLow`：略深于页面，用于 bottom sheet 默认底色与 Elevated 卡片。
- `surfaceContainer`：分组卡片的常规容器，本项目所有列表与详情卡片统一用它作 `Card` 底色。
- `surfaceContainerHigh`：卡内输入控件与次级容器（编辑页填充圆角输入框、手机号国家按钮）。
- `surfaceContainerHighest`：最重一档，M3 `Card` 的默认底色，仅用于需要明显抬离页面的大块；分组卡片不得停留在这一档。
- `surfaceBright` / `surfaceDim`：面的亮暗两端极值，只用于分栏、sheet 拖动等特殊场景，不作日常底色。

## 组合约定

- 列表卡片：`Card` 底色取 `surfaceContainer`，卡内 `ListItem` 容器置透明让卡片底色露出，行间用 `HorizontalDivider`（`outlineVariant`）。
- 输入控件：填充式输入框底色取 `surfaceContainerHigh`，指示线置透明以隐藏默认底线。
- 底部弹出选择：`ModalBottomSheet` 用默认容器色，行容器置透明随浮层底色。
- 强调块：主色强调用 `primaryContainer`，错误提示用 `errorContainer`，条目标识小圆底用 `secondaryContainer`。
