pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        mavenCentral()
    }
}

rootProject.name = "distributed-task-processing-platform"

include(
    "services:shared",
    "services:api-gateway",
    "services:task-service",
    "services:worker-service",
    "services:scheduler-service",
    "services:notification-service",
)
