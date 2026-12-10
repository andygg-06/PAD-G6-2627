import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    //para guardar perfil
    kotlin("plugin.serialization") version "2.4.20"}

kotlin {
    jvm()
    
    js {
        browser()
        binaries.executable()
    }
    
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
        binaries.executable()
    }
    
    android {
       namespace = "com.pad.dishmatch.shared"
       compileSdk = libs.versions.android.compileSdk.get().toInt()
       minSdk = libs.versions.android.minSdk.get().toInt()
    
       compilerOptions {
           jvmTarget = JvmTarget.JVM_11
       }
       androidResources {
           enable = true
       }
       withHostTest {
           isIncludeAndroidResources = true
       }
       withDeviceTestBuilder {
           sourceSetTreeName = "test"
       }.configure {
           instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
       }
    }
    
    sourceSets {
        androidMain.dependencies {
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.compose.uiTooling)
            implementation(libs.ktor.client.okhttp)
        }
        commonMain.dependencies {


            implementation("org.jetbrains.androidx.navigation:navigation-compose:2.10.0-rc01")
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")
            // Fecha y hora en commonMain: ninguna de las cuatro plataformas
            // comparte una API de fechas, esta biblioteca las cubre todas
            implementation("org.jetbrains.kotlinx:kotlinx-datetime:0.7.1")
            implementation("com.russhwolf:multiplatform-settings-no-arg:1.3.0")
            implementation("org.kotlincrypto.hash:sha2:0.8.0")
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.serialization.kotlinx.json)
            implementation("org.jetbrains.compose.material3.adaptive:adaptive:1.3.0")
            implementation("org.jetbrains.compose.material3.adaptive:adaptive-layout:1.3.0")
            implementation("org.jetbrains.compose.material3.adaptive:adaptive-navigation:1.3.0")
        }
        jvmMain.dependencies {
            implementation(libs.ktor.client.cio)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            //navegación con rutas
            implementation("org.jetbrains.androidx.navigation:navigation-compose:2.10.0-rc01")
            //diseños adaptativos
            implementation("org.jetbrains.compose.material3.adaptive:adaptive:1.3.0")
            implementation("org.jetbrains.compose.material3.adaptive:adaptive-layout:1.3.0")
            implementation("org.jetbrains.compose.material3.adaptive:adaptive-navigation:1.3.0")
        }
        jsMain.dependencies {
            implementation(libs.wrappers.browser)
            implementation(libs.ktor.client.js)
        }
        wasmJsMain.dependencies {
            implementation(libs.ktor.client.js)
        }
    }
}

dependencies {
    androidRuntimeClasspath(libs.compose.uiTooling)
}
