plugins {
    `java-library`
}

dependencies {
    api(project(":library"))

    testImplementation(libs.junit.jupiter.engine)
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

tasks.named<Test>("test") {
    useJUnitPlatform()
}

// TODO Task 4: Create a convention plugin in buildSrc to eliminate duplication.
//  Notice how java.toolchain, test config, and repositories are repeated across subprojects.
//  The goal: each subproject's build.gradle.kts should only contain what is unique to it.
