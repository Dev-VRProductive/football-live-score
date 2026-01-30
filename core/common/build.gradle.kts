/*
 * Copyright 2022 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
plugins {
    alias(libs.plugins.football.library)
    alias(libs.plugins.football.library.kover)
    alias(libs.plugins.football.hilt)
    alias(libs.plugins.football.library.compose)

    id("kotlin-parcelize")
    id("kotlinx-serialization")


}

extensions.configure<com.android.build.api.dsl.LibraryExtension> {
    namespace = "com.football.common"
    defaultConfig {
        // resourceConfigurations += listOf("en", "pl", "pt-rBR","es")
        // Note: resourceConfigurations is deprecated. Resource filtering should typically be done in the app module.
    }
    lint {
        baseline = file("lint-baseline.xml")
        disable += "MissingTranslation"
        disable += "ExtraTranslation"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

}

kotlin {
    jvmToolchain(17)
}

dependencies {
    implementation(libs.androidx.appcompat)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
    implementation(libs.androidx.lifecycle.runtimeCompose)
    implementation(libs.androidx.lifecycle.viewModelCompose)
    implementation(libs.androidx.navigation.compose)
    api(libs.androidx.compose.material.iconsExtended)
    implementation(libs.kotlinx.serialization.json)
    implementation(platform(libs.firebase.bom))

    implementation(libs.androidx.work.runtime.ktx.v281)
    implementation(libs.androidx.hilt.work)
    implementation(libs.firebase.crashlytics)
    api(project(":core:model"))
    api(project(":core:database"))
    implementation(libs.androidx.palette)

}