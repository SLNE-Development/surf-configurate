pluginManagement {
    repositories {
        gradlePluginPortal()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "surf-configurate"

// Include Configurate's nested composite builds so the IDE can resolve all
// transitive source dependencies (snakeyaml, typesafe-config, …).
// These directories are populated by `./gradlew applyConfiguratePatches`.
if (file("Configurate/build-logic/settings.gradle").exists()) {
    includeBuild("Configurate/build-logic")
}
if (file("Configurate/vendor/settings.gradle").exists()) {
    includeBuild("Configurate/vendor")
}
if (file("Configurate/settings.gradle.kts").exists() ||
    file("Configurate/settings.gradle").exists()) {
    includeBuild("Configurate")
}