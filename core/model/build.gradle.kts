@Suppress("DSL_SCOPE_VIOLATION") // TODO: Remove once KTIJ-19369 is fixed
plugins {
    alias(libs.plugins.football.jvm.library)
    id("kotlinx-serialization")

}

dependencies {

    api(libs.kotlinx.datetime)
    implementation (libs.converter.gson)
    implementation(libs.retrofit.kotlin.serialization)

}