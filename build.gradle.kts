// Top-level build file where you can add configuration options common to all sub-projects/modules.
buildscript {
    repositories {
        google()
        mavenCentral()

        // Android Build Server
        maven { url = uri("../nowinandroid-prebuilts/m2repository") }
    }
}
subprojects {
    plugins.withId("com.android.application") {
        configureLint(this@subprojects)
    }
    plugins.withId("com.android.library") {
        configureLint(this@subprojects)
    }
    // Most modules (esp. those only applying football.hilt) have no real test classes yet —
    // Hilt's kspTest processing still registers a test source set for them, which trips
    // Gradle's "test sources present but none discovered" failure on a project-wide `test` run.
    // That failure predates this change (reproduced with it stashed out) and most likely means
    // nobody has run `./gradlew test` at the root since tests were added to any module — do that
    // instead of leaving every other module's real tests silently unrun by a single empty one.
    tasks.withType<Test>().configureEach {
        failOnNoDiscoveredTests = false
    }
}

fun configureLint(project: Project) {
    project.plugins.withId("com.android.application") {
        project.extensions.configure<com.android.build.api.dsl.ApplicationExtension> {
            lint {
                abortOnError = true
                warningsAsErrors = true
                checkReleaseBuilds = false
                lintConfig = file("${project.rootDir}/lint.xml")
            }
        }
    }

    project.plugins.withId("com.android.library") {
        project.extensions.configure<com.android.build.api.dsl.LibraryExtension> {
            lint {
                abortOnError = true
                warningsAsErrors = true
                checkReleaseBuilds = false
                lintConfig = file("${project.rootDir}/lint.xml")
            }
        }
    }
}
// Lists all plugins used throughout the project without applying them.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.android.test) apply false
    alias(libs.plugins.baselineprofile) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    // alias(libs.plugins.dependencyGuard) apply false
    alias(libs.plugins.firebase.crashlytics) apply false
    alias(libs.plugins.firebase.perf) apply false
    alias(libs.plugins.gms) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.roborazzi) apply false
    alias(libs.plugins.secrets) apply false
    alias(libs.plugins.room) apply false
    alias(libs.plugins.kotlinAndroid) apply false
    alias(libs.plugins.compose) apply false

    // Static analysis plugins
    id("io.gitlab.arturbosch.detekt") version "1.23.8"
    id("org.jlleitschuh.gradle.ktlint") version "14.2.0"
}
