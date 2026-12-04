plugins {
    alias(libs.plugins.tasks.android.library)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.sample.tasks.feature.settings.api"
}

dependencies {
    api(projects.core.domain)

    api(libs.androidx.navigation3.runtime)
    implementation(libs.kotlinx.serialization.core)
    api(libs.kotlinx.coroutines.core)
}
