plugins {
    alias(libs.plugins.football.library)
    alias(libs.plugins.football.library.compose)
    alias(libs.plugins.football.library.jacoco)
    

}

android {
    namespace = "com.football.ui"

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

}

dependencies {
    api(libs.androidx.metrics)
    api(project(":core:analytics"))
    api(project(":core:designsystem"))
    api(project(":core:model"))
    api(project(":core:common"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.espresso.core)
    implementation(libs.androidx.browser)
    implementation(libs.coil.kt)
    implementation(libs.coil.kt.compose)
    implementation(libs.kotlinx.datetime)
    implementation(libs.androidx.compose.material3.adaptive)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material3.adaptive.layout)
    api(libs.androidx.compose.material.iconsExtended)
    api(libs.androidx.compose.foundation)
    api(libs.androidx.compose.foundation.layout)
}