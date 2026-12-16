pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("androidx.*")
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
            }
        }
        // Maven Central by its canonical host and by Google's mirror of it. Some CI networks cannot reach
        // repo.maven.apache.org; Gradle then reports "Could not find <artifact>" for artifacts that do exist, which is
        // exactly how the first Antiagy build failed. mavenCentral() stays as the last fallback.
        maven("https://repo1.maven.org/maven2")
        maven("https://maven-central.storage-download.googleapis.com/maven2")
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google {
            content {
                includeGroupByRegex("androidx.*")
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
            }
        }
        // same hosts as pluginManagement above (see the note there)
        maven("https://repo1.maven.org/maven2")
        maven("https://maven-central.storage-download.googleapis.com/maven2")
        mavenCentral()
        maven("https://jitpack.io")
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "Antiagy"
include(":app")
// Keep the upstream Termux source and AntiGem's Gradle/NDK configuration in separate directories.
include(":termux-terminal-emulator")
project(":termux-terminal-emulator").projectDir = file("termux-terminal-emulator-build")
// am.apk (the `am` command's Java code) from the termux-am submodule (termux/TermuxAm), built for ai.antigem
include(":termux-am")
project(":termux-am").projectDir = file("termux-am-build")
