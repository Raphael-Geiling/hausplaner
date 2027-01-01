plugins {
    id("java-conventions")
    application
    alias(libs.plugins.javafx)
}

dependencies {
    implementation(project(":core"))
    implementation(libs.atlantafx)
    testImplementation(libs.archunit)
}

javafx {
    version = libs.versions.javafx.get()
    modules = listOf("javafx.controls", "javafx.fxml")
}

application {
    mainClass = "io.github.raphaelgeiling.hausstudio.desktop.app.Launcher"
    applicationDefaultJvmArgs =
        listOf(
            "--enable-native-access=javafx.graphics",
            "-Djavafx.enablePreview=true",
            "-Dprism.vsync=false",
        )
}

tasks.test {
    jvmArgs(application.applicationDefaultJvmArgs)
}
