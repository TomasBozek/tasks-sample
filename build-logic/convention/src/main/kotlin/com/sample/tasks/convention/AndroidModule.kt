package com.sample.tasks.convention

import com.android.build.api.dsl.CommonExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

internal const val COMPILE_SDK = 37
internal const val COMPILE_SDK_MINOR = 2
internal const val TARGET_SDK = 37
internal const val MIN_SDK = 26
internal val JAVA_VERSION = JavaVersion.VERSION_17

// What the application module and the library modules have in common.
internal fun Project.configureAndroidModule() {
    configureKtlint()
    addKoinBom()
    addTestDependencies()
    addCoreTesting()

    extensions.configure<CommonExtension> {
        compileSdk {
            version = release(COMPILE_SDK) { minorApiLevel = COMPILE_SDK_MINOR }
        }
        defaultConfig.minSdk = MIN_SDK
        compileOptions.sourceCompatibility = JAVA_VERSION
        compileOptions.targetCompatibility = JAVA_VERSION
        configureLint(this)
    }
}
