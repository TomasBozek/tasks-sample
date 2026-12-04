plugins {
    alias(libs.plugins.tasks.android.library)
    alias(libs.plugins.tasks.android.compose)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.sample.tasks.feature.settings"
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.core.network)
    implementation(projects.core.presentation)
    implementation(projects.feature.settings.api)
    implementation(projects.feature.auth.api)
    implementation(projects.feature.devtools.api)

    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.retrofit)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.datastore)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.koin.androidx.compose)
    implementation(libs.timber)
}
