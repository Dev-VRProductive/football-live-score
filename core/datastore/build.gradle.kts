plugins {
    alias(libs.plugins.football.library)
    alias(libs.plugins.football.library.kover)
    alias(libs.plugins.football.hilt)

}

extensions.configure<com.android.build.api.dsl.LibraryExtension> {
    namespace = "com.football.datastore"
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    jvmToolchain(17)
}

dependencies {

    api(project(":core:model"))
    implementation(project(":core:common"))
    api(libs.androidx.dataStore.core)
    implementation(libs.androidx.datastore.preferences)

}