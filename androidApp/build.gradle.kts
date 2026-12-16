plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeCompiler)
}

// IDs de AdMob de prueba de Google; los reales se pasan en gradle.properties (no van al repo).
val admobAppId: String = (findProperty("catjump.admob.appId") as String?)
    ?: "ca-app-pub-3940256099942544~3347511713"
val admobInterstitialId: String = (findProperty("catjump.admob.interstitialId") as String?)
    ?: "ca-app-pub-3940256099942544/1033173712"

android {
    namespace = "com.teckelsoft.catjump"
    // Compose 1.13 exige compilar contra la API 37.1 o superior
    compileSdk {
        version = release(libs.versions.android.compileSdk.get().toInt()) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        applicationId = "com.teckelsoft.catjump"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.4.0"
    }

    buildFeatures {
        buildConfig = true
        compose = true
    }

    buildTypes {
        debug {
            manifestPlaceholders["admobAppId"] = "ca-app-pub-3940256099942544~3347511713"
            buildConfigField("String", "INTERSTITIAL_ID", "\"ca-app-pub-3940256099942544/1033173712\"")
            // En depuración el intervalo es corto para poder probar el anuncio
            buildConfigField("long", "AD_MIN_INTERVAL_MS", "20000L")
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            manifestPlaceholders["admobAppId"] = admobAppId
            buildConfigField("String", "INTERSTITIAL_ID", "\"$admobInterstitialId\"")
            buildConfigField("long", "AD_MIN_INTERVAL_MS", "180000L")
            // La firma de subida se configura en el Mac con catjump.keystore.* (ver docs/ANDROID.md)
            val storeFilePath = findProperty("catjump.keystore.file") as String?
            if (storeFilePath != null) {
                signingConfig = signingConfigs.create("upload") {
                    storeFile = file(storeFilePath)
                    storePassword = findProperty("catjump.keystore.password") as String?
                    keyAlias = findProperty("catjump.keystore.alias") as String?
                    keyPassword = findProperty("catjump.keystore.keyPassword") as String?
                }
            }
        }
    }
}

dependencies {
    implementation(project(":gameShell"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.compose.runtime)
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.koin.core)
    implementation(libs.play.services.ads)
    implementation(libs.ump)
}
