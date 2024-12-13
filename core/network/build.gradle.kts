plugins {
    alias(libs.plugins.football.library)
    alias(libs.plugins.football.library.jacoco)
    alias(libs.plugins.football.hilt)
    id("kotlinx-serialization")
    id("com.google.android.libraries.mapsplatform.secrets-gradle-plugin")
    


}

android {
    namespace = "com.football.network"
    buildFeatures {
        buildConfig = true
    }
    defaultConfig {
        buildConfigField("String", "API_KEY_1", "51511b5d63983dc6262799e0c0a598e2")
        buildConfigField("String", "API_KEY_2", "f2ff1a930186a41d6a77e859201698e0")
    }

    buildTypes {
        debug {
            buildConfigField("String", "API_KEY_1", "51511b5d63983dc6262799e0c0a598e2")
            buildConfigField("String", "API_KEY_2", "f2ff1a930186a41d6a77e859201698e0")
        }
        release {
            buildConfigField("String", "API_KEY_1", "51511b5d63983dc6262799e0c0a598e2")
            buildConfigField("String", "API_KEY_2", "f2ff1a930186a41d6a77e859201698e0")
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }


}
secrets {
    defaultPropertiesFileName = "secrets.defaults.properties"
}

dependencies {

    api(libs.kotlinx.datetime)
    implementation(libs.coil.kt)
    implementation(libs.coil.kt.svg)
    implementation(libs.okhttp.logging)
    implementation(libs.retrofit.core)
    implementation(libs.gson.gson)
    implementation(libs.retrofit.kotlin.serialization)
    implementation(libs.gson.gson)
    implementation(project(":core:model"))
    implementation(project(":core:common"))
    implementation (libs.converter.gson)
    implementation(libs.kotlinx.serialization.json )


}