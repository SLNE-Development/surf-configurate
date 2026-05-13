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
