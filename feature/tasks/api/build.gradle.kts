plugins {
    alias(libs.plugins.tasks.android.library)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.sample.tasks.feature.tasks.api"
}

dependencies {
    api(libs.androidx.navigation3.runtime)
    implementation(libs.kotlinx.serialization.core)
}
