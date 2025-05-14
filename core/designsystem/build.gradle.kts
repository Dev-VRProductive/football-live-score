plugins {
    alias(libs.plugins.football.library)
    alias(libs.plugins.football.library.compose)
    alias(libs.plugins.football.library.jacoco)
    alias(libs.plugins.roborazzi)


}

android {
    namespace = "designsystem"
}

dependencies {
    //lintPublish(":lint")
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
    testImplementation(libs.androidx.compose.ui.test)
    testImplementation(libs.accompanist.testharness)
    testImplementation(libs.hilt.android.testing)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    androidTestImplementation(libs.androidx.compose.ui.test)
    implementation(libs.coil.kt.svg)
    implementation(libs.accompanist.permissions)
    implementation(libs.lottie.compose)
    // For AppWidgets support
    implementation(libs.androidx.glance.appwidget)
// For interop APIs with Material 3
    implementation(libs.androidx.glance.material3)
}
