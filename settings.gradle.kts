pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        // Putting the ByteDance public repo at the top
        maven { url = uri("https://artifact.bytedance.com/repository/maven-public/") }
        google()
        mavenCentral()
        maven { url = uri("https://artifact.bytedance.com/repository/TikTok_Open_SDK_Android/") }
        maven { url = uri("https://artifact.bytedance.com/repository/Tiktok_Open_SDK/") }
    }
}

rootProject.name = "tiktokcomment"
include(":app")
