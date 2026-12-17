// Top-level build file where you can add configuration options common to all sub-projects/modules.
// Every version comes from gradle/libs.versions.toml.
plugins {
    alias(libs.plugins.android.application) apply false
    // AGP 9 provides built-in Kotlin: `org.jetbrains.kotlin.android` must NOT be applied any
    // more (developer.android.com/build/migrate-to-built-in-kotlin). The Kotlin Gradle plugin
    // version used by built-in Kotlin is taken from the build classpath, pinned by the catalog.
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.serialization)
}
