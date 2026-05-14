plugins {
    id("ca.stellardrift.gitpatcher") version "2.0.0"
}

group = "dev.slne.forks.configurate"

// When triggered by a git tag (e.g. v4.2.0), use the tag as the version.
// Otherwise, default to a SNAPSHOT version.
val tagVersion = System.getenv("GITHUB_REF_NAME")
    ?.takeIf { System.getenv("GITHUB_REF_TYPE") == "tag" }
    ?.removePrefix("v")

version = tagVersion ?: "4.2.0-SNAPSHOT"

// Expose a 'snapshot' property so the CI workflow can detect snapshot builds.
extra["snapshot"] = (version as String).endsWith("-SNAPSHOT")

gitPatcher.patchedRepos {
    create("configurate") {
        submodule = "upstream"
        target = file("Configurate")
        patches = file("patches")
    }
}

val isWindows = System.getProperty("os.name").lowercase().contains("win")

val applyVendorPatches = tasks.register<Exec>("applyVendorPatches") {
    description = "Applies vendor patches (snakeyaml, typesafe-config) inside Configurate/vendor"
    group = "gitpatcher"

    onlyIf { file("Configurate/vendor").exists() }

    workingDir = file("Configurate/vendor")

    if (isWindows) {
        commandLine(
            file("Configurate/vendor/gradlew.bat"),
            "applyPatches",
            "--stacktrace"
        )
    } else {
        commandLine(
            "bash",
            file("Configurate/vendor/gradlew").absolutePath,
            "applyPatches",
            "--stacktrace"
        )
    }
}

tasks.named("applyConfiguratePatches") {
    finalizedBy(applyVendorPatches)
}


// Delegate build and publish to the Configurate composite build (populated after applyConfiguratePatches).
listOf("build", "publish").forEach { taskName ->
    tasks.register(taskName) {
        group = if (taskName == "build") "build" else "publishing"
        description = "Delegates '$taskName' to the Configurate composite build."
        dependsOn(
            gradle.includedBuilds
                .filter { it.name == "Configurate" }
                .map { it.task(":$taskName") }
        )
    }
}
