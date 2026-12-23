import com.strumenta.antlrkotlin.gradle.AntlrKotlinTask
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.antlrKotlin)
    alias(libs.plugins.ksp)
}

val generateAsterSchemaSource = tasks.register<AntlrKotlinTask>("generateAsterSchemaSource") {
    source = fileTree(layout.projectDirectory.dir("src/commonMain/antlr")) {
        include("**/*.g4")
    }
    packageName = "com.lovelycatv.aster.schema.generated"
    arguments = listOf("-visitor")
    outputDirectory = layout.buildDirectory
        .dir("generated/antlr/kotlin/com/lovelycatv/aster/schema/generated")
        .get()
        .asFile
}

kotlin {
    android {
        namespace = "com.lovelycatv.aster.core"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()

        // 生物识别提示的文案以 Android 资源提供，需显式启用资源处理
        androidResources {
            enable = true
        }

        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }

    jvm("desktop")

    listOf(
        iosArm64(),
        iosSimulatorArm64(),
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "AsterCore"
            isStatic = true
        }
    }

    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }

    sourceSets {
        named("commonMain") {
            kotlin.srcDir(generateAsterSchemaSource)
        }
        commonMain.dependencies {
            implementation(libs.antlr.kotlin.runtime)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.kotlincrypto.hmac.sha1)
            implementation(libs.kotlincrypto.hmac.sha2)
            implementation(libs.room.runtime)
            implementation(libs.sqlite.bundled)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
        }
        getByName("androidMain").dependencies {
            implementation(libs.androidx.biometric)
        }
    }
}

dependencies {
    add("kspAndroid", libs.room.compiler)
    add("kspDesktop", libs.room.compiler)
    add("kspIosArm64", libs.room.compiler)
    add("kspIosSimulatorArm64", libs.room.compiler)
}
