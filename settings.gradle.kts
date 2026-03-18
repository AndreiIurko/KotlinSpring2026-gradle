pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.10.0"
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        mavenCentral()
    }
}

rootProject.name = "gradle-example"
include("app", "library", "utilities")

// TODO Task 1: Add a new "common" subproject here.
//  Create a "common" module with a shared data class (e.g., User(name: String, email: String)).
//  Make "library" and "utilities" depend on it.
//  Verify that "app" can use the data class transitively.

//includeBuild("../shared-library") {
//    dependencySubstitution {
//        substitute(module("com.example:lib")).using(project(":lib"))
//    }
//}
