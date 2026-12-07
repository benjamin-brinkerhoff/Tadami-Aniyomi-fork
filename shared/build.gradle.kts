import mihon.buildlogic.AndroidConfig
import org.jetbrains.compose.ComposeExtension
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi

plugins {
    id("mihon.kmp.library")
    kotlin("multiplatform")
    alias(compose.plugins.multiplatform)
    alias(kotlinx.plugins.compose.compiler)
}

val cmpDeps = extensions.getByType<ComposeExtension>().dependencies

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
            implementation(cmpDeps.runtime)
            implementation(cmpDeps.foundation)
            implementation(cmpDeps.material3)
            implementation(cmpDeps.ui)
            implementation(cmpDeps.animation)
            implementation(kotlinx.coroutines.core)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }

    @OptIn(ExperimentalKotlinGradlePluginApi::class)
    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }
}
