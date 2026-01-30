plugins {
    alias(libs.plugins.football.library)
    alias(libs.plugins.football.library.kover)
    alias(libs.plugins.football.hilt)
    id("kotlinx-serialization")
    alias(libs.plugins.football.room)


}

extensions.configure<com.android.build.api.dsl.LibraryExtension> {
    namespace = "com.football.data"
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    api(project(":core:common"))
    implementation(project(":core:domain"))
    api(project(":core:network"))
    api(project(":core:model"))
    api(project(":core:database"))
    api(project(":core:datastore"))
    implementation(libs.kotlinx.datetime)
    testImplementation(libs.kotlinx.coroutines.test)
    implementation(libs.retrofit.core)
    api(libs.androidx.dataStore.core)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.firebase.config)
    implementation(libs.androidx.work.runtime.ktx.v281)
    implementation(libs.androidx.hilt.work)
    ksp(libs.assisted.inject.processor.dagger2)
    ksp(libs.hilt.compiler)
    ksp(libs.androidx.hilt.compiler)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.cloud.messaging)
    implementation(libs.firebase.firestore)
    implementation(libs.kotlinx.serialization.json)
}
