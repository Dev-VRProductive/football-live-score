plugins {
    alias(libs.plugins.football.feature)
    alias(libs.plugins.football.library.compose)
    alias(libs.plugins.football.library.jacoco)
    

}

android {
    namespace = "com.football.score.matches"

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtimeCompose)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3.adaptive)
    implementation(libs.androidx.compose.material3.adaptive.layout)
    implementation(libs.androidx.compose.material3.adaptive.navigation)
    implementation(libs.androidx.compose.material3.windowSizeClass)
    kapt(libs.androidx.hilt.compiler)
    implementation(libs.gson.gson)
    implementation(project(":core:ui"))
    implementation(project(":core:ads"))
    testImplementation(libs.kotlinx.coroutines.test)
    implementation(libs.retrofit.core)
    implementation("io.coil-kt:coil-svg:2.6.0")




}