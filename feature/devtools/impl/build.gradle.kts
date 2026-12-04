plugins {
    alias(libs.plugins.tasks.android.library)
    alias(libs.plugins.tasks.android.compose)
}

android {
    namespace = "com.sample.tasks.feature.devtools"
}

dependencies {
    implementation(projects.core.presentation)
    implementation(projects.feature.devtools.api)

    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.koin.androidx.compose)
}
