// Plugins extend Gradle itself — they add new tasks, configurations, and DSL blocks.
// They run at BUILD TIME inside Gradle.
plugins {
    kotlin("jvm") // adds compileKotlin task, kotlin source sets
    application                     // adds "run" task, distribution packaging (distZip, distTar)
}

// Dependencies are libraries your APPLICATION CODE uses at compile time or runtime.
// They end up on the classpath — your .kt/.java files import classes from them.
dependencies {
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")

    testImplementation(libs.junit.jupiter.engine)

    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    implementation(project(":utilities"))
    implementation(libs.guava)                 // your code calls Guava's classes
//.    implementation("com.example:lib")          // substituted with local shared-library via includeBuild
    
    runtimeOnly(libs.logback.classic)
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

application {
    mainClass = "com.example.AppKt"
}

tasks.named<Test>("test") {
    useJUnitPlatform()
}
