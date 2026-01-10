import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    `kotlin-dsl`
}


// Configure the build-logic plugins to target JDK 17
// This matches the JDK used to build the project, and is not related to what is running on device.
java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.firebase.crashlytics.gradlePlugin)
    compileOnly(libs.firebase.performance.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.android.tools.common)
    compileOnly(libs.ksp.gradlePlugin)
    implementation(libs.kotlinx.kover.gradle.plugin)
    implementation(libs.truth)
}


gradlePlugin {
    plugins {
        register("androidApplicationCompose") {
            id = "football.application.compose"
            implementationClass = "AndroidApplicationComposeConventionPlugin"
        }
        register("androidApplication") {
            id = "football.application"
            implementationClass = "AndroidApplicationConventionPlugin"
        }
        register("androidApplicationKover") {
            id = "football.application.kover"
            implementationClass = "AndroidApplicationKoverConventionPlugin"
        }
        register("androidLibraryCompose") {
            id = "football.library.compose"
            implementationClass = "AndroidLibraryComposeConventionPlugin"
        }
        register("androidLibrary") {
            id = "football.library"
            implementationClass = "AndroidLibraryConventionPlugin"
        }
        register("androidFeature") {
            id = "football.feature"
            implementationClass = "AndroidFeatureConventionPlugin"
        }
        register("androidLibraryKover") {
            id = "football.library.kover"
            implementationClass = "AndroidLibraryKoverConventionPlugin"
        }
        register("androidTest") {
            id = "football.test"
            implementationClass = "AndroidTestConventionPlugin"
        }
        register("androidHilt") {
            id = "football.hilt"
            implementationClass = "AndroidHiltConventionPlugin"
        }
        register("androidFirebase") {
            id = "football.application.firebase"
            implementationClass = "AndroidApplicationFirebaseConventionPlugin"
        }
        register("androidFlavors") {
            id = "football.application.flavors"
            implementationClass = "AndroidApplicationFlavorsConventionPlugin"
        }
        register("androidLint") {
            id = "football.lint"
            implementationClass = "AndroidLintConventionPlugin"
        }
        register("jvmLibrary") {
            id = "football.jvm.library"
            implementationClass = "JvmLibraryConventionPlugin"
        }
        register("androidRoom") {
            id = "football.room"
            implementationClass = "AndroidRoomConventionPlugin"
        }
        register("timber") {
            id = "football.timber"
            implementationClass = "AndroidTimberPlugin"
        }
    }
}
