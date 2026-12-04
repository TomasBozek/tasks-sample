plugins {
    alias(libs.plugins.tasks.android.library)
    alias(libs.plugins.tasks.android.compose)
}

android {
    namespace = "com.sample.tasks.core.presentation"

    defaultConfig {
        consumerProguardFiles("consumer-rules.pro")
    }
}

dependencies {
    api(projects.core.domain)

    api(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)
    api(libs.androidx.lifecycle.viewmodel)
    api(libs.androidx.navigation3.runtime)
    api(libs.kotlinx.coroutines.core)
    implementation(libs.androidx.lifecycle.runtime.compose)
}
