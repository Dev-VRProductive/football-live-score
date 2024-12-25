plugins {
    alias(libs.plugins.football.library)
    alias(libs.plugins.football.library.jacoco)
    alias(libs.plugins.football.hilt)
}

android {
    namespace = "com.football.datastore"
    compileSdk = 34

}

dependencies {

    api(libs.androidx.dataStore.core)
    api(project(":core:model"))
    implementation(project(":core:common"))
    implementation(libs.androidx.datastore.preferences)

}