import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    // No `org.jetbrains.kotlin.android`: AGP 9's built-in Kotlin compiles this module
    // (developer.android.com/build/migrate-to-built-in-kotlin).
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "org.mathieu.projet2"
    // compileSdk 37: required by the latest androidx set (core 1.19.1, lifecycle 2.11.0,
    // compose 1.12.1, navigation3 1.2.0 all declare minCompileSdk 37 in their AAR metadata).
    compileSdk = 37

    defaultConfig {
        applicationId = "org.mathieu.projet2"
        minSdk = 28
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        // Java 17: the current androidx/compose/navigation3 set ships bytecode built with
        // JVM target 11+ and the Kotlin compiler refuses to inline it into 1.8 bytecode
        // ("Cannot inline bytecode built with JVM target 11 into bytecode that is being
        // built with JVM target 1.8").
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

// Keep the Kotlin JVM target aligned with the Java one declared in `android.compileOptions`.
// (With AGP 9 built-in Kotlin the default is already `android.compileOptions.targetCompatibility`;
// this block keeps the value explicit and consistent for every Kotlin compile task.)
tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
    compilerOptions.jvmTarget.set(JvmTarget.JVM_17)
}

// Every version comes from gradle/libs.versions.toml: no version is written here.
dependencies {

    // region AndroidX
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    // collectAsStateWithLifecycle(): declared explicitly instead of relying on a transitive dependency.
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.datastore)
    // endregion

    // region Compose
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    // material-icons-core is no longer a transitive dependency of material3: the BOM pins it.
    implementation(libs.androidx.compose.material.icons.core)
    // endregion

    // region Navigation3
    implementation(libs.navigation3.ui)
    implementation(libs.lifecycle.viewmodel.navigation3)
    // endregion

    // region Images (Coil 3)
    // Coil 3's core no longer fetches from the network: coil-network-ktor3 restores it and reuses
    // the Ktor CIO engine already on this module's classpath (coil-kt.github.io/coil/network/).
    implementation(libs.coil)
    implementation(libs.coil.compose)
    implementation(libs.coil.gif)
    implementation(libs.coil.network.ktor3)
    // endregion

    // region Dependency injection (Koin)
    implementation(libs.koin.androidx.compose)
    implementation(libs.koin.android)
    // endregion

    // region Network (Ktor)
    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.cio)
    implementation(libs.ktor.client.content.negotiation)
    implementation(libs.ktor.serialization.kotlinx.json)
    // endregion

    // region Local database (Room)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    // endregion

    // region Kotlin libraries
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.serialization.json)
    // endregion

    // region Tests and debug tooling
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.test.junit)
    androidTestImplementation(libs.androidx.test.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    // endregion

}
