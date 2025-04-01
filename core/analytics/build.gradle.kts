plugins {
    alias(libs.plugins.football.library)
    alias(libs.plugins.football.library.compose)
    alias(libs.plugins.football.hilt)
    

}

android {
    namespace = "com.football.score.app.analytics"
}

dependencies {
    testImplementation(libs.junit)
    implementation(libs.androidx.compose.runtime)

    prodImplementation(platform(libs.firebase.bom))
    prodImplementation(libs.firebase.analytics)
    prodImplementation(libs.mixpanel.android)


}