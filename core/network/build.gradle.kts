plugins {
    alias(libs.plugins.football.library)
    alias(libs.plugins.football.library.kover)
    alias(libs.plugins.football.hilt)
    id("kotlinx-serialization")
    id("com.google.android.libraries.mapsplatform.secrets-gradle-plugin")


}

extensions.configure<com.android.build.api.dsl.LibraryExtension> {
    namespace = "com.football.network"
    buildFeatures {
        buildConfig = true
    }
    defaultConfig {
        buildConfigField("String", "API_KEY_1", "bd76b5dcd87f082bc1966c6d4a04350b")
        buildConfigField("String", "API_KEY_2", "f2ff1a930186a41d6a77e859201698e0")
        buildConfigField("String", "API_FOOTBALL_API_KEY", "\"\"")
        // Same class of gap as app/proguard-rules.pro had — this file existed but was never
        // referenced, so its -dontwarn suppressions never actually applied to the app's R8 run.
        consumerProguardFiles("proguard-rules.pro")
    }

    buildTypes {
        debug {
            buildConfigField("String", "API_KEY_1", "bd76b5dcd87f082bc1966c6d4a04350b")
            buildConfigField("String", "API_KEY_2", "f2ff1a930186a41d6a77e859201698e0")
        }
        release {
            buildConfigField("String", "API_KEY_1", "bd76b5dcd87f082bc1966c6d4a04350b")
            buildConfigField("String", "API_KEY_2", "f2ff1a930186a41d6a77e859201698e0")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

}

kotlin {
    jvmToolchain(17)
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
    implementation(libs.retrofit.kotlin.serialization)

    api(project(":core:model"))
    implementation(project(":core:common"))

    implementation(libs.kotlinx.serialization.json)
    api(libs.androidx.dataStore.core)
    implementation(libs.androidx.datastore.preferences)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.appcheck.playintegrity)

}