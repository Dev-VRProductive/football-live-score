plugins {
    alias(libs.plugins.football.application)
    alias(libs.plugins.football.application.compose)
    alias(libs.plugins.football.application.flavors)
    alias(libs.plugins.football.hilt)
    alias(libs.plugins.football.application.firebase)
    id("com.google.android.gms.oss-licenses-plugin")
    alias(libs.plugins.baselineprofile)
    alias(libs.plugins.roborazzi)
    alias(libs.plugins.football.room)


}


android {
    namespace = "com.football.score.app"
    defaultConfig {
        applicationId = "com.football.score.app"
        versionCode = 17
        versionName = "1.3.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
        androidResources.localeFilters += listOf("en", "pl", "pt-rBR","es")

    }
    lint {
        baseline = file("lint-baseline.xml")
        disable += "MissingTranslation"
        disable += "ExtraTranslation"
        disable += "GradleDependency"
        disable += "AndroidGradlePluginVersion"
    }
    bundle {
        language {
            enableSplit = false
        }
    }
    signingConfigs {
        create("release") {
            storeFile = file("keystore/format11.jks")
            storePassword = "maRANCoNEtherAterSkAB"
            keyAlias = "format11alias"
            keyPassword = "#3.ce+L0!LPj<~i<P:U3b"
        }
    }
    buildTypes {
        release {
            isDebuggable = false
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("release")

        }
        debug {
            isDebuggable = true
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("debug")

        }
    }

    packaging {
        resources {
            excludes.add("/META-INF/{AL2.0,LGPL2.1}")
        }
    }
    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
    }

}
dependencies {
    implementation(project(":feature:home"))
    implementation(project(":feature:matches"))
    implementation(project(":core:data"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:network"))
    implementation(project(":core:model"))
    api(project(":core:common"))
    implementation(project(":core:analytics"))
    implementation(project(":core:ads"))
    implementation(project(":core:ui"))
    implementation(project(":core:datastore"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtimeCompose)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3.adaptive)
    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.compose.material3.adaptive.layout)
    implementation(libs.androidx.compose.material3.adaptive.navigation)
    implementation(libs.androidx.compose.material3.windowSizeClass)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.test.espresso.core)
    ksp(libs.androidx.hilt.compiler)
    implementation(libs.gson)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.startup.runtime)
    implementation(libs.androidx.work.runtime.ktx.v281)
    implementation(libs.androidx.hilt.work)
    implementation(libs.app.update.ktx)
    implementation(libs.review.ktx)
    implementation(libs.firebase.appcheck.playintegrity)
    implementation(libs.firebase.appcheck.debug)
    implementation(libs.firebase.installations.ktx)
    implementation(libs.integrity)
    implementation(libs.timber)
    prodImplementation(libs.mixpanel.android)
    implementation(libs.unity.ads)
    implementation(libs.installreferrer)
    implementation(libs.androidx.glance.appwidget)
    implementation(libs.audience.network.sdk)
    implementation(libs.androidx.annotation)
}




afterEvaluate {
    val cleanUpTask = tasks.findByName("prodReleaseOssLicensesCleanUp")
    if (cleanUpTask != null) {
        cleanUpTask.enabled = false
    }
}


