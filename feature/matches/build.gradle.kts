plugins {
    alias(libs.plugins.football.feature)
    alias(libs.plugins.football.library.compose)
    alias(libs.plugins.football.library.jacoco)


}

android {
    namespace = "com.football.score.matches"

}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtimeCompose)
    implementation(libs.androidx.compose.material3.adaptive)
    implementation(libs.androidx.compose.material3.adaptive.layout)
    implementation(libs.androidx.compose.material3.adaptive.navigation)
    implementation(libs.androidx.compose.material3.windowSizeClass)
    kapt(libs.androidx.hilt.compiler)
    implementation(libs.gson)
    implementation(project(":core:ui"))
    implementation(project(":core:ads"))
    implementation(project(":core:designsystem"))
    testImplementation(libs.kotlinx.coroutines.test)
    implementation(libs.retrofit.core)
    implementation(libs.coil.kt.svg)
    implementation(libs.google.credentials)
    implementation(libs.google.credentials.auth)
    implementation(libs.identity.googleid)
// For AppWidgets support
    implementation(libs.androidx.glance.appwidget)
// For interop APIs with Material 3
    implementation(libs.androidx.glance.material3)
    implementation(libs.androidx.localbroadcastmanager)
}