pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

rootProject.name = "resilient-bff"

include(
    "bff",
    "mock-user-service",
    "mock-product-service"
)
