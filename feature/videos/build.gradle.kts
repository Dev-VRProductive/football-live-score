plugins {
    alias(libs.plugins.football.feature)
    alias(libs.plugins.football.library.compose)
    alias(libs.plugins.football.library.jacoco)


}
android {
    namespace = "com.football.score.videos"
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.espresso.core)
    implementation(project(":core:ui"))
    implementation(project(":core:common"))
    implementation(libs.androidyoutubeplayer)

}