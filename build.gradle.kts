plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.detekt) apply false
    alias(libs.plugins.roborazzi) apply false
}

// One command that fails the build when anyone leaves the design system.
tasks.register("gate") {
    group = "verification"
    description = "Detekt custom rules + Android Lint + Konsist + assembleDebug"
    dependsOn(":app:detekt")
    dependsOn(":core:ui:detekt")
    dependsOn(":core:ui:testDebugUnitTest")
    dependsOn(":app:lintDebug")
    dependsOn(":app:assembleDebug")
    dependsOn(":core:ui:verifyRoborazziDebug")
}
