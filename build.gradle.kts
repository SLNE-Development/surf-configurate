plugins {
    java
}

group = "dev.slne.forks.configurate"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

tasks.register<Exec>("initUpstream") {
    group = "patching"
    description = "Clone or update the Configurate upstream"
    commandLine("bash", "scripts/init-upstream.sh")
}

tasks.register<Exec>("applyPatches") {
    group = "patching"
    description = "Apply all patches onto a fresh upstream checkout"
    commandLine("bash", "scripts/apply-patches.sh")
}

tasks.register<Exec>("rebuildPatches") {
    group = "patching"
    description = "Regenerate patches/*.patch from Configurate/ working copy"
    commandLine("bash", "scripts/rebuild-patches.sh")
}