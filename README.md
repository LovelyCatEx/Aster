# Aster

本地优先、以加密为底座的跨平台密码管理器。当前仓库为空壳工程，包含 Android、iOS、桌面的目标配置与 Room 跨平台数据层。

## 目录结构

| 路径 | 职责 |
| --- | --- |
| `composeApp/` | Kotlin Multiplatform 共享模块：Compose Multiplatform 界面、Room 数据库，以及桌面端入口 `Main.kt` |
| `androidApp/` | Android 应用入口：`MainActivity`、`AsterApplication` |
| `iosApp/` | iOS 应用外壳：Xcode 工程与 SwiftUI 入口，调用共享模块的 `MainViewController` |
| `gradle/libs.versions.toml` | 依赖与插件版本目录 |

## 目标平台

| 平台 | 目标 | 入口 |
| --- | --- | --- |
| 桌面 | JVM，`desktop` | `composeApp/src/desktopMain/kotlin/com/lovelycatv/aster/Main.kt` |
| Android | `android`（Android-KMP library） | `androidApp/src/main/kotlin/com/lovelycatv/aster/MainActivity.kt` |
| iOS | `iosArm64`、`iosSimulatorArm64` | `iosApp/iosApp/ContentView.swift` |

AGP 9 不再允许 `com.android.application` 与 Kotlin Multiplatform 插件同模块共存，Android 应用入口因此独立为 `androidApp` 模块。共享模块使用 `com.android.kotlin.multiplatform.library` 插件声明 Android 目标。

## Room 跨平台配置

- 数据库定义位于 `composeApp/src/commonMain/kotlin/com/lovelycatv/aster/db/`，`AsterDatabase` 通过 `@ConstructedBy` 绑定 `expect object AsterDatabaseConstructor`，各平台实现由 Room 编译器生成。
- 驱动统一使用 `androidx.sqlite:sqlite-bundled` 的 `BundledSQLiteDriver`，由 `buildDatabase` 装配。
- 各平台工厂负责数据库文件路径与查询协程上下文：Android 使用应用数据库目录与 `Dispatchers.IO`；桌面使用 `~/.aster/aster.db` 与 `Dispatchers.IO`；iOS 使用 Application Support 目录与 `Dispatchers.Default`（原生平台不公开 `Dispatchers.IO`）。
- KSP 按目标分别执行，`composeApp/build.gradle.kts` 为 `kspAndroid`、`kspDesktop`、`kspIosArm64`、`kspIosSimulatorArm64` 添加 `androidx.room:room-compiler`。
- `VaultEntry` 为占位表，用于验证三端建库与读写，进入业务开发后替换。

## 构建

环境要求：标准 JDK 17 及以上（GraalVM 17 的 jlink 缺少 `jdk.internal.vm.ci` 模块，无法完成 Android 的 JDK 镜像转换）、Android SDK（`compileSdk 37`）、Xcode（iOS 链接阶段需要）。

```bash
# 桌面单元测试：内存库验证 Room 建库与读写
./gradlew :composeApp:desktopTest

# 桌面运行
./gradlew :composeApp:run

# Android 调试包
./gradlew :androidApp:assembleDebug

# iOS 编译（链接框架与构建应用需已安装 Xcode，在 Xcode 中打开 iosApp/iosApp.xcodeproj）
./gradlew :composeApp:compileKotlinIosSimulatorArm64
```
