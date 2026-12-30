pluginManagement {
    includeBuild("build-logic")
}

rootProject.name = "hausstudio-3d"

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        mavenCentral()
    }
}

include("core", "desktop")
