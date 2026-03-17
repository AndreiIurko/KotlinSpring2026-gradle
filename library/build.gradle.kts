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

    // TODO Task 2: Experiment with api vs implementation vs testImplementation vs runtimeOnly.
    //  1. Change "implementation" to "api" for okhttp. What will be changed? Verify this by hand
    //  2. Try moving retrofit to "runtimeOnly". What happens at compile time? At runtime?
    //  3. What is the difference between "testImplementation" and "testRuntimeOnly"?
    //     Try moving junit-jupiter-engine to testRuntimeOnly — do tests still compile? Still run?
    //  Hint: run ./gradlew :library:dependencies --configuration runtimeClasspath
    //     vs ./gradlew :library:dependencies --configuration compileClasspath to see the difference.
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

tasks.named<Test>("test") {
    useJUnitPlatform()
}
