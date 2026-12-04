plugins {
    alias(libs.plugins.tasks.android.library)
}

android {
    namespace = "com.sample.tasks.service"
}

dependencies {
    implementation(projects.core.domain)

    implementation(libs.koin.core)
}
