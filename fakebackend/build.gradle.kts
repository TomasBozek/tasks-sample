plugins {
    alias(libs.plugins.tasks.android.library)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.sample.tasks.fakebackend"
}

dependencies {
    implementation(projects.feature.devtools.api)

    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.okhttp)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.koin.android)
}
