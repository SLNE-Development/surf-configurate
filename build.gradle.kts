plugins {
    id("ca.stellardrift.gitpatcher") version "2.0.0"
}

group = "dev.slne.forks.configurate"
version = "1.0-SNAPSHOT"

gitPatcher.patchedRepos {
    create("configurate") {
        submodule = "upstream"
        target = file("Configurate")
        patches = file("patches")
    }
}

tasks.named("applyConfiguratePatches") {
    finalizedBy("applyVendorPatches")
}

tasks.register<Exec>("applyVendorPatches") {
    description = "Applies vendor patches (snakeyaml, typesafe-config) inside Configurate/vendor"
    group = "gitpatcher"

    onlyIf { file("Configurate/vendor").exists() }

    workingDir = file("Configurate/vendor")
    commandLine(
        file("Configurate/vendor/gradlew${if (System.getProperty("os.name").lowercase().contains("win")) ".bat" else ""}"),
        "applyPatches",
        "--stacktrace"
    )
}

