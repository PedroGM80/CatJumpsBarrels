import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    // Wasm para navegadores modernos (más rápido) y JS como respaldo para los antiguos.
    // La distribución conjunta se genera con :webApp:composeCompatibilityBrowserDistribution.
    js {
        browser {
            commonWebpackConfig {
                outputFileName = "catjumpbarrels.js"
            }
        }
        binaries.executable()
    }

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser {
            commonWebpackConfig {
                outputFileName = "catjumpbarrels.js"
            }
        }
        binaries.executable()
    }

    sourceSets {
        // Las declaraciones external de webMain (Web Audio, localStorage, navigator) usan interop JS/Wasm.
        matching { it.name.startsWith("web") || it.name.startsWith("js") || it.name.startsWith("wasmJs") }
            .configureEach { languageSettings.optIn("kotlin.js.ExperimentalWasmJsInterop") }
        commonMain.dependencies {
            // Compose
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)

            // Coroutines
            implementation(libs.kotlinx.coroutines.core)

            // DateTime para game loop
            implementation(libs.kotlinx.datetime)

            // Koin
            implementation(libs.koin.core)
            implementation(libs.koin.compose)
        }

        webMain.dependencies {
            // Módulos del proyecto
            implementation(project(":core"))
            implementation(project(":model"))
            implementation(project(":domain"))
            implementation(project(":input"))
            implementation(project(":data"))
            implementation(project(":presentation"))
            implementation(project(":composeApp"))
            implementation(project(":gameShell"))
        }
    }
}
