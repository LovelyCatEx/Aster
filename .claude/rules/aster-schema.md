---
paths:
  - "core/**"
  - "composeApp/**"
---

# AsterSchema 规范

约束 Aster 类型定义 DSL（`AsterSchema.g4`）的语法与编写方式，适用于类型定义、枚举定义文件及其解析实现。

## 文件与定义

- 一个 `.aster` 文件只承载一个顶层定义：类型定义以 `type(...)` 声明，枚举定义以 `enum(...)` 声明
- 枚举一枚举一文件；类型定义引用枚举，不得在字段内重复书写同一组选项
- 内置定义随应用资源发布并登记在类型目录中；用户自定义定义写入数据库，同步时仅在内容或版本变化时更新

## 通用语法

- 空白与换行忽略；语句以分号分隔，块内最后一条语句的分号可省略
- 调用支持命名参数、可选 `version` 子句与尾随块；赋值仅用于 `provides` 块内
- 声明参数必须写成 `名称 = 值`，禁止位置参数；参数须按声明顺序出现，乱序、重复或未知名称均为解析错误
- 标识符支持带点写法，用 `枚举标识.成员` 引用全局枚举成员
- 文案可写成 `{{key}}` 占位，由界面语言资源解析

## 类型定义

`type(typeId = ..., label = ..., subtitle = ..., icon = icon(...)) version N { ... }`

- 参数顺序固定为 typeId、label、subtitle、icon；typeId 必填，label 缺省取 typeId
- `icon` 的取值是预设图标库中的名称
- 块内语句仅使用 `field`、`require`、`provides`

### field

`field(key = ..., type = ..., label = ...) { ... }`

- 参数顺序固定为 key、type、label
- 字段类型取自 text、password、email、phone、url、multiline、date、number、boolean、enum、reference；text、password 与 date 可带 `format`
- 枚举字段引用全局枚举，写成 `enum(enumId = "...")`；仅当选项只被该字段使用且不复用时才允许内联 `enum("值" to "标签", ...)`
- 修饰语句仅使用 `protected()`、`required()`、`requiredWhen(条件)`、`visibleWhen(条件)`、`generator(...)`
- 条件中的枚举成员必须带枚举前缀，解析时归一化为存储值；引用未定义的枚举或成员为解析错误
- `visibleWhen` 为假时字段不显示且不保存；`requiredWhen` 为真时字段必填

### require

- `require(atLeastOne(字段...))` 声明至少一个字段有值的类型级约束

### provides

`provides(ProvideType.Autofill) { 输入框类型 = 字段或字段列表 }`

- 块内为赋值语句，左侧是自动填充字段类型枚举的键，右侧是字符串或字符串列表
- 字段列表按顺序取首个非空字段，用于替代多字段回退逻辑
- 提供的类型必须是已定义的枚举值，未知类型忽略

## 枚举定义

`enum(enumId = ..., label = ...) version N { value(...); ... }`

- 参数顺序固定为 enumId、label；块内成员仅使用 `value(value = ..., label = ...)`
- 枚举标识与成员值一律全大写，成员值即条目字段的存储值，同一枚举内不得重复
- 成员标签写成文案占位，由界面语言资源解析

## 编写约定

- 定义文件只描述结构、约束与对外能力，不承载平台逻辑与业务分支
- 同一取值集合只定义一次枚举，字段选项与条件判断引用同一枚举
- 条件中的枚举成员不得写成裸字符串，避免魔法值散落
- 结构、约束或取值集合变更时递增定义版本
