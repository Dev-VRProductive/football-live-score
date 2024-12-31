plugins {
    alias(libs.plugins.football.library)
    alias(libs.plugins.football.library.jacoco)
    alias(libs.plugins.football.hilt)
    alias(libs.plugins.football.room)
    id("kotlin-parcelize")

}

android {
    namespace = "com.football.score.database"
}

dependencies {
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.espresso.core)
    implementation(libs.gson)

}