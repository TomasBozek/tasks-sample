plugins {
    `kotlin-dsl`
    alias(libs.plugins.ktlint)
}

ktlint {
    version = libs.versions.ktlint
}

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.ktlint.gradlePlugin)
}

gradlePlugin {
    plugins {
        register("androidApplication") {
            id = libs.plugins.tasks.android.application.get().pluginId
            implementationClass = "com.sample.tasks.convention.AndroidApplicationConventionPlugin"
        }
        register("androidLibrary") {
            id = libs.plugins.tasks.android.library.get().pluginId
            implementationClass = "com.sample.tasks.convention.AndroidLibraryConventionPlugin"
        }
        register("androidCompose") {
            id = libs.plugins.tasks.android.compose.get().pluginId
            implementationClass = "com.sample.tasks.convention.AndroidComposeConventionPlugin"
        }
        register("jvmLibrary") {
            id = libs.plugins.tasks.jvm.library.get().pluginId
            implementationClass = "com.sample.tasks.convention.JvmLibraryConventionPlugin"
        }
    }
}
