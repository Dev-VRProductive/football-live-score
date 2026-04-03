plugins {
    alias(libs.plugins.football.feature)
    alias(libs.plugins.football.library.compose)
    alias(libs.plugins.football.library.kover)
}

extensions.configure<com.android.build.api.dsl.LibraryExtension> {
    namespace = "com.football.score.video"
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
    ksp(libs.androidx.hilt.compiler)
    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.play.services.ads)

    implementation(project(":core:ui"))
    implementation(project(":core:model"))
    implementation(project(":core:ads"))
    implementation(project(":core:data"))
    implementation(project(":core:common"))
    implementation(project(":core:analytics"))
    implementation(libs.coil.kt.compose)
}
