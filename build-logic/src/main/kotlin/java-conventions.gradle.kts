// Settings shared by all modules.
plugins {
    java
    id("com.diffplug.spotless")
}

val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

dependencies {
    testImplementation(platform(libs.findLibrary("junit-bom").get()))
    testImplementation(libs.findLibrary("junit-jupiter").get())
    testRuntimeOnly(libs.findLibrary("junit-launcher").get())
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

spotless {
    java {
        // AOSP is the google-java-format style with an indentation of four spaces.
        googleJavaFormat(libs.findVersion("google-java-format").get().requiredVersion).aosp()
        removeUnusedImports()
    }
}

tasks.test {
    useJUnitPlatform()
}
