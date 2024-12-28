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

    api(project(":core:model"))
    api(project(":core:datastore-proto"))
    implementation(project(":core:common"))
    api(libs.androidx.dataStore.core)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.gson)
}