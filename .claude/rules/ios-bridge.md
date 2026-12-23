---
paths:
  - "iosApp/**"
  - "composeApp/src/iosMain/**"
---

# iOS 桥接规范

约束 Kotlin 与 Swift 之间的接口设计、调用与编译验证，适用于 iOS 原生壳、自动填充扩展及其调用核心层的桥接代码。

## 类型映射

- Kotlin `Boolean`、`Int`、`Long` 等基础类型经函数类型或回调导出到 Swift 后为装箱类型 `KotlinBoolean`、`KotlinInt`、`KotlinLong`，集合与属性中的元素同样如此
- Swift 侧必须显式解包后再参与运算、比较或赋值：`boolValue`、`intValue`、`int64Value`，不得直接当作原生 `Bool`、`Int`、`Int64` 使用
- Kotlin 可空类型映射为 Swift 可选值，使用前先判空；非空回调参数仍可能被系统框架包装为可选
- Kotlin `object` 导出为单例类，Swift 侧通过 `.shared` 访问；Kotlin 枚举导出为类，分支判断使用其导出常量
- Kotlin 默认参数不导出到 Swift，调用时必须显式传入全部参数

## 接口设计

- 桥接对象只做状态透传与形态转换，领域逻辑留在核心层，不在 Swift 侧重复实现
- 桥接回调属性在被赋值时立即回传当前状态，保证 SwiftUI 首次注册即拿到完整初值
- 回调参数优先使用简单基础类型或纯数据类，避免把 Kotlin 闭包、复杂泛型或集合嵌套暴露给 Swift
- 挂起函数导出为 completion handler 回调，回调可能不在主线程触发，Swift 侧更新界面状态前必须切回主线程
- 回调集合状态须与 Swift 侧一致（如数组长度、下标范围），Swift 侧做边界校验后再使用

## 编译验证

- 修改桥接代码后必须同时验证 Kotlin 目标与 Swift 目标，只通过 Kotlin 编译即视为未完成
- Kotlin 侧验证：`:composeApp:compileKotlinIosSimulatorArm64` 或对应的真机目标编译
- Swift 侧验证：使用真机 SDK 的 `xcodebuild` 构建（`-sdk iphoneos -destination 'generic/platform=iOS' CODE_SIGNING_ALLOWED=NO build`），不得跳过
- 构建输出禁止用 `tail` 截断，须完整查看直至出现最终结果，再定位首个错误
- 工程只声明 arm64 的 iOS 目标，通用模拟器构建要求 `x86_64` 时的失败与代码无关；以真机 SDK 或实际目标架构构建结果为准
