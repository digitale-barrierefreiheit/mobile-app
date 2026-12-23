pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

/**
 * The folder with the InCL library for Android, which
 * scripts/update-library.sh fills (decision D-56 in AGENTS.md).
 */
val libraryRepository: File = rootDir.resolve("libraries/repository")

if (!libraryRepository.exists()) {
    logger.warn("The InCL library is missing. Run \"make android-library\" in the main folder of the project first.")
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        exclusiveContent {
            forRepository {
                maven {
                    url = uri(libraryRepository)
                }
            }
            filter {
                includeGroup("org.digitale-barrierefreiheit")
            }
        }
        google()
        mavenCentral()
    }
}

rootProject.name = "digitale-barrierefreiheit-android"

include(":app")
