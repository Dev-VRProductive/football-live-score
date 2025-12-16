plugins {
    alias(libs.plugins.football.feature)
    alias(libs.plugins.football.library.compose)
    alias(libs.plugins.football.library.jacoco)


}

android {
    namespace = "com.football.score.matches"
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    jvmToolchain(17)
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtimeCompose)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3.adaptive)
    implementation(libs.androidx.compose.material3.adaptive.layout)
    implementation(libs.androidx.compose.material3.adaptive.navigation)
    implementation(libs.androidx.compose.material3.windowSizeClass)
    implementation(project(":core:database"))
    kapt(libs.androidx.hilt.compiler)
    implementation(libs.gson)
    implementation(project(":core:ui"))
    implementation(project(":core:ads"))

    testImplementation(libs.kotlinx.coroutines.test)

    implementation(libs.retrofit.core)

    implementation(libs.androidx.paging.runtime)   // Core Paging library
    implementation(libs.androidx.paging.compose)
    implementation(libs.google.credentials)
    implementation(libs.identity.googleid)


}