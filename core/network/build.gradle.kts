plugins {
    alias(libs.plugins.tasks.android.library)
}

android {
    namespace = "com.sample.tasks.core.network"

    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    implementation(projects.core.domain)

    implementation(libs.okhttp)
    implementation(libs.okhttp.logging.interceptor)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.kotlinx.serialization)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.koin.core)
    implementation(libs.timber)

    testImplementation(libs.okhttp.mockwebserver)
}
