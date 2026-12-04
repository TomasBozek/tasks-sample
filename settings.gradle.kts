pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "tasks-sample"

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

include(":app")
include(":core:domain")
include(":core:presentation")
include(":core:network")
include(":core:system")
include(":core:testing")
include(":service")
include(":fakebackend")
include(":feature:auth:api")
include(":feature:auth:impl")
include(":feature:tasks:api")
include(":feature:tasks:impl")
include(":feature:settings:api")
include(":feature:settings:impl")
include(":feature:devtools:api")
include(":feature:devtools:impl")
include(":feature:example:api")
include(":feature:example:impl")
