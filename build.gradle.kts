plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    // AGP brings its own Kotlin; this raises it to the version in the catalog.
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.compose.compiler) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ktlint)
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.room) apply false
}

ktlint {
    version = libs.versions.ktlint
}

// ktlintCheck and ktlintFormat of this build cover the convention plugins too.
listOf("ktlintCheck", "ktlintFormat").forEach { name ->
    tasks.named(name) {
        dependsOn(gradle.includedBuild("build-logic").task(":convention:$name"))
    }
}
