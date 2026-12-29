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
        google()
        mavenCentral()
        // 저장소마다 가져올 그룹을 제한해 빌드 결과가 저장소 상태에 따라 달라지지 않게 한다.
        exclusiveContent {
            forRepository { maven("https://www.jitpack.io") }
            filter { includeGroup("com.github.a914-gowtham") }
        }
        exclusiveContent {
            forRepository { maven("https://repository.map.naver.com/archive/maven") }
            filter { includeGroup("com.naver.maps") }
        }
    }
}

rootProject.name = "ibooku"
include(":app")
include(":data")
include(":domain")
include(":presentation")
include(":core")
