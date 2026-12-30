@file:OptIn(org.jetbrains.kotlin.gradle.ExperimentalWasmDsl::class)

plugins {
    alias(libs.plugins.androidKmpLibrary)
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    android {
        namespace = "dev.pgm.game.data"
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
        // Las declaraciones external de webMain (Web Audio, localStorage, navigator) usan interop JS/Wasm.
        matching { it.name.startsWith("web") || it.name.startsWith("js") || it.name.startsWith("wasmJs") }
            .configureEach { languageSettings.optIn("kotlin.js.ExperimentalWasmJsInterop") }
        commonMain.dependencies {
            implementation(project(":model"))
            implementation(project(":domain"))

            // Koin
            implementation(libs.koin.core)

            // Coroutines
            implementation(libs.kotlinx.coroutines.core)
            
            // Serialization
            implementation(libs.kotlinx.serialization.json)
        }
        commonMain.dependencies {
            // Ranking mundial (Firebase por REST)
            implementation(libs.ktor.client.core)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        androidMain.dependencies {
            implementation(libs.ktor.client.okhttp)
        }
        jsMain.dependencies {
            implementation(libs.ktor.client.js)
        }
        wasmJsMain.dependencies {
            implementation(libs.ktor.client.js)
        }
        
        jvmMain.dependencies {
            implementation(libs.ktor.client.okhttp)
        }

    }
}
