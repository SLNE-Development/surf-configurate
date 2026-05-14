// gradle/init.d/publishing-repos.init.gradle.kts
//
// Injected via `-I gradle/init.d/publishing-repos.init.gradle.kts` during CI publish.
// Adds the SLNE releases/snapshots repository to every project that has the maven-publish plugin.
// Credentials are read from environment variables set by GitHub Actions secrets.

val releasesUrl  = System.getenv("SLNE_RELEASES_REPO_URL")   ?: "https://reposilite.slne.dev/releases"
val snapshotsUrl = System.getenv("SLNE_SNAPSHOTS_REPO_URL")  ?: "https://reposilite.slne.dev/releases"
val repoUsername = System.getenv("SLNE_RELEASES_REPO_USERNAME") ?: ""
val repoPassword = System.getenv("SLNE_RELEASES_REPO_PASSWORD") ?: ""

// Propagate the version from the CI tag (or fallback to SNAPSHOT) to all projects,
// including those in included builds (e.g. Configurate subprojects).
val dynamicVersion: String = System.getenv("GITHUB_REF_NAME")
    ?.takeIf { System.getenv("GITHUB_REF_TYPE") == "tag" }
    ?.removePrefix("v")
    ?: "4.2.0-SNAPSHOT"

allprojects {
    version = dynamicVersion

    // Disable requireClean – this fork uses gitpatcher which leaves vendor dirs
    // "dirty" from Git's perspective after patch application.
    tasks.configureEach {
        if (name == "requireClean") {
            enabled = false
        }
    }

    plugins.withId("maven-publish") {
        extensions.configure<PublishingExtension> {
            repositories {
                maven {
                    name = "SlneReleases"
                    url = uri(
                        if (dynamicVersion.endsWith("-SNAPSHOT")) snapshotsUrl
                        else releasesUrl
                    )
                    credentials {
                        username = repoUsername
                        password = repoPassword
                    }
                }
            }
        }
    }
}
