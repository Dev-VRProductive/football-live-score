plugins {
    alias(libs.plugins.football.library)
    alias(libs.plugins.football.library.jacoco)
    alias(libs.plugins.football.hilt)
}

android {
    namespace = "com.football.datastore"
    compileSdk = 34

    defaultConfig {
        minSdk = 24

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
    }

}

dependencies {

    api(libs.androidx.dataStore.core)
    api(project(":core:model"))
    implementation(project(":core:common"))
    implementation(libs.androidx.datastore.preferences)

}