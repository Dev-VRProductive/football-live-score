plugins {
    alias(libs.plugins.football.library)
    alias(libs.plugins.football.library.compose)
    alias(libs.plugins.football.library.kover)


}

extensions.configure<com.android.build.api.dsl.LibraryExtension> {
    namespace = "com.football.ui"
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
    api(libs.androidx.metrics)
    api(project(":core:analytics"))
    api(project(":core:designsystem"))
    api(project(":core:model"))
    api(project(":core:common"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.activity.compose)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.espresso.core)
    implementation(libs.androidx.browser)
    implementation(libs.coil.kt)
    implementation(libs.coil.kt.compose)
    implementation(libs.kotlinx.datetime)
    implementation(libs.androidx.compose.material3.adaptive)
    api(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material3.adaptive.layout)
    api(libs.androidx.compose.material.iconsExtended)
    api(libs.androidx.compose.foundation)
    api(libs.androidx.compose.foundation.layout)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.tooling)
    implementation(libs.androidx.palette)
}