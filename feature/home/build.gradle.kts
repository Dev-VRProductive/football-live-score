plugins {
    alias(libs.plugins.football.feature)
    alias(libs.plugins.football.library.compose)
    alias(libs.plugins.football.library.kover)


}

extensions.configure<com.android.build.api.dsl.LibraryExtension> {
    namespace = "com.football.score.home"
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
    ksp(libs.androidx.hilt.compiler)
    implementation(libs.androidx.hilt.navigation.compose)


    implementation(project(":core:ui"))
    implementation(project(":core:ads"))
    implementation(project(":feature:matches"))
    implementation(project(":feature:more"))
    implementation(project(":feature:favorites"))
    implementation(project(":feature:league"))
    implementation(project(":feature:teams"))
    implementation(project(":feature:player"))
    implementation(project(":feature:news"))
    implementation(project(":feature:video"))

    implementation(libs.androidx.paging.runtime)   // Core Paging library
    implementation(libs.androidx.paging.compose)
    coreLibraryDesugaring(libs.android.desugarJdkLibs)
}
