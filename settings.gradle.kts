plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
rootProject.name = "surf-configurate"

if (file("Configurate/settings.gradle.kts").exists() ||
    file("Configurate/settings.gradle").exists()) {
    includeBuild("Configurate") {
        dependencySubstitution {
            substitute(module("org.spongepowered:configurate-core"))
                .using(project(":core"))
        }
    }
}