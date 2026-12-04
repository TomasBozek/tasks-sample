plugins {
    alias(libs.plugins.tasks.android.application)
    alias(libs.plugins.tasks.android.compose)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.sample.tasks"

    defaultConfig {
        applicationId = "com.sample.tasks"
        versionCode = 1
        versionName = "1.0"
    }

    buildFeatures {
        buildConfig = true
    }

    androidResources {
        generateLocaleConfig = true
    }
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.core.network)
    implementation(projects.core.presentation)
    implementation(projects.core.system)
    implementation(projects.fakebackend)
    implementation(projects.service)
    implementation(projects.feature.auth.api)
    implementation(projects.feature.auth.impl)
    implementation(projects.feature.devtools.impl)
    implementation(projects.feature.settings.api)
    implementation(projects.feature.settings.impl)
    implementation(projects.feature.tasks.api)
    implementation(projects.feature.tasks.impl)

    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.serialization.core)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.compose.material3.navigation.suite)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.koin.android)
    implementation(libs.koin.androidx.compose)
    implementation(libs.koin.androidx.workmanager)
    implementation(libs.timber)

    testImplementation(libs.androidx.work.runtime)
    testImplementation(libs.koin.test.junit4)
}
