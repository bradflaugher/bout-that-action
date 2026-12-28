pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "bout-that-action"
include(":app")

// Patch vulnerable transitive dependencies pulled in by AGP's buildscript and
// lint tool classpaths (build-time tooling only; never shipped in the APK/AAB).
gradle.beforeProject {
    val patchBuildToolDeps: org.gradle.api.artifacts.Configuration.() -> Unit = {
        resolutionStrategy.eachDependency {
            when ("${requested.group}:${requested.name}") {
                "org.bouncycastle:bcprov-jdk18on",
                "org.bouncycastle:bcpkix-jdk18on",
                "org.bouncycastle:bcutil-jdk18on" -> useVersion("1.87")
                "com.google.guava:guava" -> useVersion(
                    if (requested.version?.endsWith("-android") == true) "33.8.0-android" else "33.8.0-jre"
                )
                "org.bitbucket.b_c:jose4j" -> useVersion("0.9.7")
                "org.jdom:jdom2" -> useVersion("2.0.6.1")
                "org.apache.commons:commons-lang3" -> useVersion("3.22.0")
                "org.apache.httpcomponents:httpclient" -> useVersion("4.5.14")
            }
        }
    }
    buildscript.configurations.configureEach(patchBuildToolDeps)
    configurations.configureEach(patchBuildToolDeps)
}
