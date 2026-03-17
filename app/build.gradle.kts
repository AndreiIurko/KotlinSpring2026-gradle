plugins {
    alias(libs.plugins.kotlin.jvm)
    application
}

dependencies {
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")

    testImplementation(libs.junit.jupiter.engine)

    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    implementation(project(":utilities"))
    implementation(libs.guava)
    implementation("com.example:lib")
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
