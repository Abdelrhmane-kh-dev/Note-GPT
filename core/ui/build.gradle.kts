plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.roborazzi)
    alias(libs.plugins.detekt)
}

android {
    namespace = "com.instinct.core.ui"
    compileSdk = 37
    compileSdkMinor = 1
    defaultConfig { minSdk = 26 }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures { compose = true }
    testOptions { unitTests.isIncludeAndroidResources = true }
}

kotlin {
    compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) }
}

dependencies {
    api(platform(libs.compose.bom))
    api(libs.compose.ui)
    api(libs.compose.ui.graphics)
    api(libs.compose.ui.tooling.preview)
    api(libs.compose.material3)
    api(libs.coil.compose)
    api(libs.lottie.compose)
    api(libs.shimmer)
    api(libs.reorderable)
    api(libs.accompanist.insets)
    api(libs.androidx.datastore.preferences)
    implementation(libs.androidx.activity.compose)
    debugApi(libs.compose.ui.tooling)
    testImplementation(libs.junit)
    testImplementation(libs.konsist)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.compose.ui.test.junit4)
    testImplementation(libs.androidx.test.ext.junit)
    debugImplementation(libs.compose.ui.test.manifest)
    // The lint jar must be the only file in this configuration: the Kotlin
    // plugin would otherwise add kotlin-stdlib as a second jar.
    lintPublish(project(":lint")) { isTransitive = false }
    detektPlugins(project(":detekt-rules"))
}

detekt {
    buildUponDefaultConfig = true
    config.setFrom(rootProject.file("config/detekt/detekt.yml"))
    parallel = false
}

tasks.withType<Test>().configureEach {
    // ذاكرة محدودة على ماكينات البناء الصغيرة
    maxHeapSize = "820m"
    maxParallelForks = 1
    testLogging {
        events("failed", "passed")
        showStandardStreams = true
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    }
}

roborazzi {
    outputDir.set(layout.projectDirectory.dir("src/test/snapshots"))
}
