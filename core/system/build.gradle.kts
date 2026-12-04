plugins {
    alias(libs.plugins.tasks.android.library)
}

android {
    namespace = "com.sample.tasks.core.system"
}

dependencies {
    implementation(projects.core.domain)

    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.koin.core)
}
