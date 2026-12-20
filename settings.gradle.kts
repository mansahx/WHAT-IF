pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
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

rootProject.name = "WHAT-IF"

include(":app")

include(":core:model")
include(":core:simulation")
include(":core:common")
include(":core:database")
include(":core:design")

include(":domain")
include(":data")

include(":feature:home")
include(":feature:scenario")
include(":feature:variables")
include(":feature:rules")
include(":feature:simulation")
include(":feature:timeline")
include(":feature:comparison")
include(":feature:settings")

