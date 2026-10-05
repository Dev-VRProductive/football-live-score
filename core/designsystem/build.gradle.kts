plugins {
    alias(libs.plugins.football.library)
    alias(libs.plugins.football.library.compose)
    alias(libs.plugins.football.library.kover)
    alias(libs.plugins.roborazzi)


}

extensions.configure<com.android.build.api.dsl.LibraryExtension> {
    namespace = "designsystem"
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    lint {
        baseline = file("lint-baseline.xml")
    }
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    implementation(project(":core:common"))
    api(libs.androidx.compose.foundation)
    api(libs.androidx.compose.foundation.layout)
    api(libs.androidx.compose.material.iconsExtended)
    api(libs.androidx.compose.material3)
    api(libs.androidx.compose.runtime)
    api(libs.androidx.compose.ui.tooling.preview)
    api(libs.androidx.compose.ui.util)
    api(libs.androidx.compose.material3.navigationSuite)
    debugApi(libs.androidx.compose.ui.tooling)
    implementation(libs.coil.kt.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtimeCompose)
    testImplementation(libs.androidx.compose.ui.test)
    testImplementation(libs.hilt.android.testing)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    androidTestImplementation(libs.androidx.compose.ui.test)
    implementation(libs.coil.kt.svg)
    implementation(libs.lottie.compose)
    // For AppWidgets support
    implementation(libs.androidx.glance.appwidget)
// For interop APIs with Material 3
    implementation(libs.androidx.glance.material3)
}
