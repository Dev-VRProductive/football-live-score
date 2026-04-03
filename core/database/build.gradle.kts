plugins {
    alias(libs.plugins.football.library)
    alias(libs.plugins.football.library.kover)
    alias(libs.plugins.football.hilt)
    alias(libs.plugins.football.room)
    id("kotlin-parcelize")
    id("kotlinx-serialization")
}

extensions.configure<com.android.build.api.dsl.LibraryExtension> {
    namespace = "com.football.score.database"
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.espresso.core)
    implementation(libs.kotlinx.serialization.json)

}