@Suppress("DSL_SCOPE_VIOLATION") // TODO: Remove once KTIJ-19369 is fixed
plugins {
    alias(libs.plugins.football.library)
    alias(libs.plugins.football.library.kover)
    id("com.google.devtools.ksp")


}

extensions.configure<com.android.build.api.dsl.LibraryExtension> {
    namespace = "com.football.domain"
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    implementation(libs.javax.inject)
    implementation(libs.kotlinx.coroutines.guava)
    api(project(":core:common"))

    api(project(":core:model"))
    api(project(":core:datastore"))
    implementation(libs.retrofit.core)
    implementation(libs.androidx.paging.runtime)   // Core Paging library
    implementation(libs.androidx.paging.compose)
    api(libs.androidx.dataStore.core)
    implementation(libs.androidx.datastore.preferences)

}