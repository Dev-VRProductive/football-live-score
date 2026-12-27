import java.io.FileInputStream
import java.util.Properties

plugins {
    alias(libs.plugins.football.application)
    alias(libs.plugins.football.application.compose)
    alias(libs.plugins.football.application.flavors)
    alias(libs.plugins.football.hilt)
    alias(libs.plugins.football.application.firebase)
    alias(libs.plugins.google.oss.licenses)
    alias(libs.plugins.baselineprofile)
    alias(libs.plugins.roborazzi)
    alias(libs.plugins.football.application.kover)
    alias(libs.plugins.football.room)

}


extensions.configure<com.android.build.api.dsl.ApplicationExtension> {
    namespace = "com.football.score.app"
    defaultConfig {
        applicationId = "com.football.score.app"
        versionCode = 31
        versionName = "3.1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
        androidResources.localeFilters += listOf("en", "pl", "pt-rBR", "es")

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
    val keystorePropertiesFile = rootProject.file("keystore.properties")
    val keystoreProperties = Properties().apply {
        if (keystorePropertiesFile.exists()) {
            FileInputStream(keystorePropertiesFile).use { load(it) }
        }
    }

    fun releaseSigningProperty(key: String): String? =
        System.getenv(key)?.trim()?.takeIf { it.isNotEmpty() }
            ?: keystoreProperties.getProperty(key)?.trim()?.takeIf { it.isNotEmpty() }

    val releaseStoreFilePath = releaseSigningProperty("RELEASE_STORE_FILE")
    val releaseStoreFile = releaseStoreFilePath?.let { rawPath ->
        val path = if (rawPath.startsWith("~/")) {
            "${System.getProperty("user.home")}${rawPath.substring(1)}"
        } else {
            rawPath
        }
        rootProject.file(path).takeIf { it.exists() } ?: file(path)
    }
    val releaseStorePassword = releaseSigningProperty("RELEASE_STORE_PASSWORD")
    val releaseKeyAlias = releaseSigningProperty("RELEASE_KEY_ALIAS")
    val releaseKeyPassword = releaseSigningProperty("RELEASE_KEY_PASSWORD")
    val hasReleaseSigning = releaseStoreFile?.exists() == true &&
        releaseStorePassword != null &&
        releaseKeyAlias != null &&
        releaseKeyPassword != null

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = releaseStoreFile
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }
    buildTypes {
        release {
            isDebuggable = false
            isMinifyEnabled = true
            isShrinkResources = true
            // proguard-rules.pro was never actually wired into the build — R8 ran with none of
            // its keep rules applied, only whatever consumer rules ship inside dependency AARs.
            // That silently stripped the no-arg constructor Firestore's toObject() reflection
            // needs on this app's own model classes (rule #12 in that file exists specifically
            // to prevent this), breaking every Firestore-backed POJO read in release builds only
            // — RuntimeException: "Could not deserialize object ... does not define a
            // no-argument constructor" — while debug (unminified) was unaffected.
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            optimization {
                enable = true // Enables code and resource optimizations.
            }
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }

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
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

}

kotlin {
    jvmToolchain(17)
}

configurations.all {
    exclude(group = "com.google.android.gms", module = "play-services-ads")
    exclude(group = "com.google.android.gms", module = "play-services-ads-lite")
}

dependencies {
    implementation(project(":feature:home"))
    implementation(project(":feature:matches"))
    implementation(project(":feature:news"))
    // Added when the top-level nav shell (NiaApp/NiaNavHost/TopLevelDestination) moved
    // here from :feature:home, which wired together every one of these feature screens.
    implementation(project(":feature:more"))
    implementation(project(":feature:favorites"))
    implementation(project(":feature:league"))
    implementation(project(":feature:teams"))
    implementation(project(":feature:player"))
    implementation(project(":feature:video"))
    implementation(project(":core:data"))
    implementation(project(":core:domain"))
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
    testImplementation(libs.junit)
    testImplementation(libs.truth)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
    androidTestImplementation(libs.androidx.test.espresso.core)


    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.startup.runtime)
    implementation(libs.androidx.work.runtime.ktx.v281)
    implementation(libs.androidx.hilt.work)
    ksp(libs.androidx.hilt.compiler)
    implementation(libs.app.update.ktx)
    implementation(libs.review.ktx)
    implementation(libs.firebase.appcheck.playintegrity)
    implementation(libs.firebase.appcheck.debug)
    implementation(libs.firebase.installations)
    implementation(libs.integrity)
    implementation(libs.timber)
    prodImplementation(libs.mixpanel.android)
    implementation(libs.unity.ads)
    implementation(libs.installreferrer)
    implementation(libs.androidx.glance.appwidget)
    implementation(libs.androidx.profileinstaller)

    baselineProfile(project(":benchmark"))
}





afterEvaluate {
    tasks.filter { it.name.endsWith("OssLicensesCleanUp") }.forEach {
        it.enabled = false
    }
}

baselineProfile {
    // Uses startup-prof.txt (BaselineProfileGenerator.startup) to put startup classes first in
    // the primary dex file
    dexLayoutOptimization = true
    warnings {
        maxAgpVersion = false
    }
}

// The baselineprofile plugin switches minification off for the build it profiles
// (nonMinifiedRelease), but predates AGP 9's `optimization` block, which that build inherits from
// release. Left on, R8 obfuscated it, and the profile recorded class names the real release build
// can't match, so almost none of the app's own code made it into the shipped profile.
androidComponents {
    finalizeDsl { android ->
        android.buildTypes.findByName("nonMinifiedRelease")?.optimization { enable = false }
    }
}

