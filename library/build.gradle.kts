// Plugins = build logic (runs inside Gradle)
plugins {
    kotlin("jvm") // teaches Gradle how to compile .kt files
    `java-library`                  // adds api/implementation dependency scopes
}

// Dependencies = application libraries (runs inside your app)
dependencies {
    // strictly() pins the version — even if another dependency wants a higher one
    implementation("com.squareup.okhttp3:okhttp") {
        version {
            strictly("4.8.0")
        }
    }
    implementation("com.squareup.retrofit2:retrofit:2.11.0")   // wants okhttp:3.14.9 -> resolved to 4.8.0
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0") // wants okhttp:4.12.0 -> downgraded to 4.8.0

    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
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
