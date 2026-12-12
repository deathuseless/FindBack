pluginManagement {
    repositories {
        google { content { includeGroup("androidx.databinding"); includeGroup("com.google.testing.platform"); includeGroupByRegex("com\\.android.*") } }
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
                includeGroupByRegex("com\\.google\\.(testing|android).*")
            }
        }
        mavenCentral()
    }
}
rootProject.name = "FindBack"
include(":app")
