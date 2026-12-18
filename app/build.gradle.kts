import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.detekt)
}

val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties().apply {
    if (keystorePropertiesFile.exists()) {
        keystorePropertiesFile.inputStream().use { load(it) }
    }
}

fun envOrProperty(env: String, property: String): String? =
    System.getenv(env) ?: keystoreProperties.getProperty(property)

android {
    namespace = "com.instinct.app"
    compileSdk = 37
    compileSdkMinor = 1

    defaultConfig {
        applicationId = "com.rawi.app"
        minSdk = 26
        targetSdk = 37
        // كل بناء بيزوّد الرقم، عشان أندرويد يعمل تحديث حقيقي ومان يشوف النسخة الجديدة.
        versionCode = 1500
        versionName = "1.5.0"
    }

    signingConfigs {
        create("release") {
            val path = System.getenv("KEYSTORE_PATH") ?: keystoreProperties.getProperty("storeFile")
            if (path != null) {
                storeFile = file(path)
                storePassword = envOrProperty("KEYSTORE_PASSWORD", "storePassword")
                keyAlias = envOrProperty("KEY_ALIAS", "keyAlias")
                keyPassword = envOrProperty("KEY_PASSWORD", "keyPassword")
            }
        }
    }

    buildTypes {
        release {
            // Sign only when a keystore is present, so a fresh checkout still builds debug.
            signingConfig = if (signingConfigs.getByName("release").storeFile != null) {
                signingConfigs.getByName("release")
            } else {
                null
            }
            // R8 needs more memory than a small build box has; -PskipMinify keeps the release
            // signed and installable without it.
            isMinifyEnabled = !project.hasProperty("skipMinify")
            isShrinkResources = !project.hasProperty("skipMinify")
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures { compose = true }
}

kotlin {
    compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) }
}

dependencies {
    implementation(project(":core:ui"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    debugImplementation(libs.compose.ui.tooling)
    detektPlugins(project(":detekt-rules"))
}

detekt {
    buildUponDefaultConfig = true
    config.setFrom(rootProject.file("config/detekt/detekt.yml"))
    parallel = false
}
