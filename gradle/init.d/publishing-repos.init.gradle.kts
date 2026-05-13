// gradle/init.d/publishing-repos.init.gradle.kts
//
// Injected via `-I gradle/init.d/publishing-repos.init.gradle.kts` during CI publish.
// Adds the SLNE releases repository to every project that has the maven-publish plugin.
// Credentials are read from environment variables set by GitHub Actions secrets.

val repoUrl      = System.getenv("SLNE_RELEASES_REPO_URL")      ?: "https://repo.slne-dev.eu/releases"
val repoUsername = System.getenv("SLNE_RELEASES_REPO_USERNAME")  ?: ""
val repoPassword = System.getenv("SLNE_RELEASES_REPO_PASSWORD")  ?: ""

allprojects {
    plugins.withId("maven-publish") {
        extensions.configure<PublishingExtension> {
            repositories {
                maven {
                    name = "SlneReleases"
                    url  = uri(repoUrl)
                    credentials {
                        username = repoUsername
                        password = repoPassword
                    }
                }
            }
        }
    }
}

