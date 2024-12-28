pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "FGoalz"
include(":app")
include(":lint")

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
include(":feature:following")
include(":feature:more")
include(":feature:profile")
include(":feature:league")
include(":feature:teams")
include(":feature:player")
include(":core:ads")
include(":core:database")
include(":core:datastore")
include(":core:datastore-proto")
