plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
}


tasks.register<Exec>("apksimDebug") {
    group = "run"
    description = "Builds the debug APK and launches it with apksim"
    dependsOn(":app:assembleDebug")
    workingDir(rootProject.projectDir)
    environment("ANDROID_CLI_APKSIM", "1")
    commandLine(
        File(System.getProperty("user.home"), ".local/bin/android").absolutePath,
        "apksim",
        "--",
        "app/build/outputs/apk/debug/app-debug.apk"
    )
}