plugins {
    alias(libs.plugins.football.feature)
    alias(libs.plugins.football.library.compose)
    alias(libs.plugins.football.library.kover)
    id("com.google.devtools.ksp")
}

extensions.configure<com.android.build.api.dsl.LibraryExtension> {
    namespace = "com.football.score.player"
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
    implementation(project(":feature:matches"))
    ksp(libs.androidx.hilt.compiler)

    implementation(project(":core:ui"))
    implementation(project(":core:ads"))

    testImplementation(libs.kotlinx.coroutines.test)
    implementation(libs.retrofit.core)
}