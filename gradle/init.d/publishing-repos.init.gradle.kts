import java.util.Properties
import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication

val initScriptFile = gradle.startParameter.allInitScripts
    .first { it.name == "publishing-repos.init.gradle.kts" }

val repositoryRoot = initScriptFile.parentFile.parentFile.parentFile
val rootPropertiesFile = repositoryRoot.resolve("gradle.properties")

val rootProperties = Properties().apply {
    if (rootPropertiesFile.isFile) {
        rootPropertiesFile.inputStream().use(::load)
    }
}

val artifactGroup = rootProperties.getProperty("publishGroup")
    ?: error("Missing 'publishGroup' in ${rootPropertiesFile.absolutePath}")

val artifactVersion = rootProperties.getProperty("version")
    ?: error("Missing 'version' in ${rootPropertiesFile.absolutePath}")

val isSnapshot = artifactVersion.endsWith("-SNAPSHOT")

val releasesUrl = System.getenv("SLNE_RELEASES_REPO_URL") ?: "https://reposilite.slne.dev/releases"
val snapshotsUrl = System.getenv("SLNE_SNAPSHOTS_REPO_URL") ?: "https://reposilite.slne.dev/releases"
val repoUsername = System.getenv("SLNE_RELEASES_REPO_USERNAME") ?: ""
val repoPassword = System.getenv("SLNE_RELEASES_REPO_PASSWORD") ?: ""

allprojects {
    tasks.configureEach {
        if (name == "requireClean") {
            enabled = false
        }
    }

    // Only affect Configurate's main build publications.
    // Do NOT set project.group, because format/yaml uses project.group for SnakeYAML relocation.
    if (rootProject.name != "configurate-parent") {
        return@allprojects
    }

    plugins.withId("maven-publish") {
        extensions.configure<PublishingExtension> {
            publications.withType(MavenPublication::class.java).configureEach {
                groupId = artifactGroup
                version = artifactVersion
            }

            repositories {
                maven {
                    name = "SlneReleases"
                    url = uri(if (isSnapshot) snapshotsUrl else releasesUrl)
                    credentials {
                        username = repoUsername
                        password = repoPassword
                    }
                }
            }
        }
    }
}