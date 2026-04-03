plugins {
    alias(libs.plugins.football.library)
    alias(libs.plugins.football.library.compose)
    alias(libs.plugins.football.hilt)
}

extensions.configure<com.android.build.api.dsl.LibraryExtension> {
    namespace = "com.football.score.app.ads"
    buildFeatures {
        buildConfig = true
    }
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

    implementation(libs.androidx.lifecycle.runtimeCompose)
    implementation(libs.androidx.compose.material3.adaptive)
    implementation(libs.androidx.compose.material3.adaptive.layout)
    implementation(libs.androidx.compose.material3.adaptive.navigation)
    implementation(libs.androidx.compose.material3.windowSizeClass)
    implementation(libs.play.services.ads)
    implementation(libs.androidx.startup.runtime)
    implementation(libs.unity.ads)
    implementation(project(":core:common"))
    implementation(project(":core:designsystem"))
    implementation(libs.androidx.constraintlayout)


}