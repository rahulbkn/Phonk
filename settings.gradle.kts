pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Phonk"

include(":app")
include(":core-audio")
include(":core-render")
include(":core-project")
include(":core-export")
include(":core-ui")
include(":feature-editor")
include(":feature-export")
include(":feature-library")
include(":feature-settings")
