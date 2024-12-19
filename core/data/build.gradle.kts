
plugins {
    alias(libs.plugins.football.library)
    alias(libs.plugins.football.library.jacoco)
    alias(libs.plugins.football.hilt)
    id("kotlinx-serialization")
    alias(libs.plugins.football.room)



}

android {
    namespace = "com.football.data"
}

dependencies {
    api(project(":core:common"))
    api(project(":core:network"))
    api(project(":core:model"))
    api(project(":core:database"))
    implementation(libs.kotlinx.datetime)
    testImplementation(libs.kotlinx.coroutines.test)
    implementation(libs.retrofit.core)
}
