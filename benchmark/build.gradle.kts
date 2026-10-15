plugins {
    id("football.test")
    alias(libs.plugins.baselineprofile)
}

android {
    namespace = "com.football.score.benchmark"

    defaultConfig {
        minSdk = 24
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        testInstrumentationRunnerArguments["androidx.benchmark.suppressErrors"] = "EMULATOR"
        testInstrumentationRunnerArguments["androidx.benchmark.killProcessDelayMillis"] = "2000"
    }

    targetProjectPath = ":app"

    // The benchmark module itself needs the same "prod" flavor dimension as :app so AGP can
    // pick a matching variant to instrument (see build-logic's configureFlavors).
    flavorDimensions += "contentType"
    productFlavors {
        create("prod") {
            dimension = "contentType"
        }
    }

    buildTypes {
        // This benchmark buildType is used for benchmarking, and should function like release
        // (for accurate measurements), but keep debuggable=true so profiling tools can attach.
        create("benchmark") {
            isDebuggable = true
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += listOf("release")
        }
    }
}

baselineProfile {
    // Generate the profile against the already-running local emulator/device rather than
    // provisioning a Gradle Managed Device (GMD support is currently disabled in this project's
    // convention plugin, see GradleManagedDevices.kt).
    useConnectedDevices = true
}

dependencies {
    implementation(libs.androidx.test.ext.junit)
    implementation(libs.androidx.test.espresso.core)
    implementation(libs.androidx.uiautomator)
    implementation(libs.androidx.benchmark.macro.junit4)
}
