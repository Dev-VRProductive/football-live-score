plugins {
    alias(libs.plugins.football.library)
    alias(libs.plugins.football.library.compose)
    alias(libs.plugins.football.hilt)
}

android {
    namespace = "com.football.score.app.ads"
}

dependencies {

    implementation(libs.androidx.lifecycle.runtimeCompose)
    implementation(libs.androidx.compose.material3.adaptive)
    implementation(libs.androidx.compose.material3.adaptive.layout)
    implementation(libs.androidx.compose.material3.adaptive.navigation)
    implementation(libs.androidx.compose.material3.windowSizeClass)
    implementation(libs.play.services.ads)
    implementation(libs.androidx.startup.runtime)
    implementation(libs.unity.ads)
    implementation(project(":core:common"))
    implementation(libs.androidx.constraintlayout)
    implementation(libs.audience.network.sdk)
    implementation(libs.androidx.annotation)


}