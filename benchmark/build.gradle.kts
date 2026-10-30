plugins {
    id("football.test")
    alias(libs.plugins.baselineprofile)
}

android {
    namespace = "com.football.score.benchmark"

    defaultConfig {
        minSdk = 24
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        // Emulators are fine for generating the baseline profile, but StartupBenchmark's timings
        // are only meaningful on a real device, so its emulator error is left on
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
    // No custom build type: the baselineprofile plugin creates the app variants these tests run
    // against (nonMinifiedRelease for generating, benchmarkRelease for StartupBenchmark).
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
