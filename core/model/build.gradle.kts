@Suppress("DSL_SCOPE_VIOLATION") // TODO: Remove once KTIJ-19369 is fixed
plugins {
    alias(libs.plugins.football.jvm.library)
    id("kotlinx-serialization")

}

dependencies {
    api(platform(libs.androidx.compose.bom))
    api(libs.androidx.compose.runtime)
    api(libs.kotlinx.datetime)
    api(libs.retrofit.kotlin.serialization)
    api(libs.kotlinx.serialization.json)
}