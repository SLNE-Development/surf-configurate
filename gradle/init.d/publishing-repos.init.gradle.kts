import java.io.File
import java.util.Properties
import org.gradle.api.publish.PublishingExtension

// gradle/init.d/publishing-repos.init.gradle.kts
//
// Injected via `-I gradle/init.d/publishing-repos.init.gradle.kts` during CI publish.
// Adds the SLNE releases/snapshots repository to every project that has the maven-publish plugin.
// Credentials are read from environment variables set by GitHub Actions secrets.

val rootProperties = Properties().apply {
    val file = File(gradle.startParameter.currentDir, "gradle.properties")
    if (file.isFile) {
        file.inputStream().use(::load)
    }
}

val artifactGroup = rootProperties.getProperty("group") ?: "dev.slne.forks.configurate"
val artifactVersion = rootProperties.getProperty("version") ?: "1.0.0-SNAPSHOT"
val isSnapshot = artifactVersion.endsWith("-SNAPSHOT")

val releasesUrl  = System.getenv("SLNE_RELEASES_REPO_URL")   ?: "https://reposilite.slne.dev/releases"
val snapshotsUrl = System.getenv("SLNE_SNAPSHOTS_REPO_URL")  ?: "https://reposilite.slne.dev/releases"
val repoUsername = System.getenv("SLNE_RELEASES_REPO_USERNAME") ?: ""
val repoPassword = System.getenv("SLNE_RELEASES_REPO_PASSWORD") ?: ""

allprojects {
    group = artifactGroup
    version = artifactVersion

    tasks.configureEach {
        if (name == "requireClean") {
            enabled = false
        }
    }

    plugins.withId("maven-publish") {
        extensions.configure<PublishingExtension> {
            repositories {
                maven {
                    name = "slne-releases"
                    url = uri(
                        if (isSnapshot) snapshotsUrl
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