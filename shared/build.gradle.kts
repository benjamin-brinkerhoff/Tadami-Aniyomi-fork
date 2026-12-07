import mihon.buildlogic.AndroidConfig
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi

plugins {
    id("mihon.kmp.library")
    kotlin("multiplatform")
    alias(kotlinx.plugins.compose.compiler)
    alias(kotlinx.plugins.serialization)
    alias(libs.plugins.sqldelight)
}

kotlin {
    android {
        namespace = "com.tadami.shared"
        compileSdk = AndroidConfig.COMPILE_SDK
        minSdk = AndroidConfig.MIN_SDK
    }

    listOf(
        iosArm64(),
        iosSimulatorArm64(),
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "TadamiShared"
            isStatic = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(compose.multiplatform.runtime)
            implementation(compose.multiplatform.foundation)
            implementation(compose.multiplatform.material3)
            implementation(compose.multiplatform.ui)
            implementation(compose.multiplatform.animation)

            implementation(kotlinx.coroutines.core)
            implementation(kotlinx.serialization.json)
            implementation(kotlinx.serialization.protobuf)

            implementation(libs.sqldelight.coroutines.kmp)
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.serialization.kotlinx.json)
        }
        androidMain.dependencies {
            implementation(libs.sqldelight.android.driver)
            implementation(libs.ktor.client.okhttp)
        }
        iosMain.dependencies {
            implementation(libs.sqldelight.native.driver)
            implementation(libs.ktor.client.darwin)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(kotlinx.coroutines.test)
        }
    }

    @OptIn(ExperimentalKotlinGradlePluginApi::class)
    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
        freeCompilerArgs.add("-opt-in=kotlinx.serialization.ExperimentalSerializationApi")
    }
}

sqldelight {
    databases {
        create("AchievementsDatabase") {
            packageName.set("com.tadami.shared.db.achievement")
            dialect(libs.sqldelight.dialects.sql)
            srcDirs.from(rootProject.file("data/src/main/sqldelightachievements"))
        }
        create("TadamiLibraryDatabase") {
            packageName.set("com.tadami.shared.db.library")
            dialect(libs.sqldelight.dialects.sql)
            srcDirs.from(project.file("src/commonMain/sqldelight"))
        }
    }
}
