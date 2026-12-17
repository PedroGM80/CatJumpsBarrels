@file:OptIn(org.jetbrains.kotlin.gradle.ExperimentalWasmDsl::class)

plugins {
    alias(libs.plugins.androidKmpLibrary)
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    android {
        namespace = "dev.pgm.game.domain"
        // Compose 1.13 exige compilar contra la API 37.1 o superior
        compileSdk {
            version = release(libs.versions.android.compileSdk.get().toInt()) {
                minorApiLevel = 2
            }
        }
        minSdk = libs.versions.android.minSdk.get().toInt()
        androidResources { enable = true }
    }
    jvm()
    
    js {
        browser()
    }

    wasmJs {
        browser()
    }

    sourceSets {
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        commonMain.dependencies {
            implementation(project(":core"))
            implementation(project(":model"))
            implementation(project(":input"))

            // Compose UI para Offset, Color
            implementation(libs.compose.ui)

            // Coroutines
            implementation(libs.kotlinx.coroutines.core)

            // DateTime para timestamps multiplatform - MUST be explicit even with api from model
            api(libs.kotlinx.datetime)

            // Koin for DI
            implementation(libs.koin.core)
        }
    }
}
