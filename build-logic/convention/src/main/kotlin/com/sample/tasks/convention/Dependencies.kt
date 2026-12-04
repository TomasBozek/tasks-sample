package com.sample.tasks.convention

import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

internal fun Project.addKoinBom() {
    dependencies {
        add("implementation", platform(libs.findLibrary("koin-bom").get()))
    }
}

internal fun Project.addTestDependencies() {
    dependencies {
        add("testImplementation", libs.findLibrary("junit").get())
        add("testImplementation", libs.findLibrary("kotlinx-coroutines-test").get())
        add("testImplementation", libs.findLibrary("turbine").get())
    }
}

// For the Android modules only: :core:testing is a JVM module built on :core:domain.
internal fun Project.addCoreTesting() {
    dependencies {
        add("testImplementation", project(":core:testing"))
    }
}
