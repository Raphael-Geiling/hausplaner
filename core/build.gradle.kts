plugins {
    id("java-conventions")
    `java-library`
}

dependencies {
    testImplementation(libs.archunit)
}

// The core is shared with the planned Android app, which requires Java 17 bytecode.
tasks.withType<JavaCompile>().configureEach {
    options.release = 17
}
