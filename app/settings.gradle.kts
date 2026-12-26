rootProject.name = "nearly"

pluginManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
    }
}

include(":core")
include(":composeApp")
include(":androidApp")

// The Wear OS app is Android-only; skip it when building without an Android SDK
// (e.g. `:core:jvmTest -Pnearly.android=false`).
val androidEnabled = (providers.gradleProperty("nearly.android").orNull ?: "true") != "false"
if (androidEnabled) { include(":wearApp") }
