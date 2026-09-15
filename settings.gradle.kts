pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Format"
include(":app")
include(":lint")
include(":benchmark")

include(":core:analytics")
include(":core:common")
include(":core:data")
include(":core:designsystem")
include(":core:domain")
include(":core:model")
include(":core:network")
include(":feature:home")
include(":core:ui")
include(":feature:matches")
include(":feature:favorites")
include(":feature:more")
include(":feature:league")
include(":feature:teams")
include(":feature:player")
include(":feature:news")
include(":feature:video")
include(":core:ads")
include(":core:database")
include(":core:datastore")

