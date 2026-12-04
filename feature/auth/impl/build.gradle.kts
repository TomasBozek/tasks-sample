plugins {
    alias(libs.plugins.tasks.android.library)
    alias(libs.plugins.tasks.android.compose)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.sample.tasks.feature.auth"
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.core.network)
    implementation(projects.core.presentation)
    implementation(projects.feature.auth.api)

    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.retrofit)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.kotlinx.serialization.core)
    implementation(libs.koin.androidx.compose)
    implementation(libs.timber)
}
