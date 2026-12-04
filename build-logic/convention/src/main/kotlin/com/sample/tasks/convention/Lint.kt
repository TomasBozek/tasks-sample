package com.sample.tasks.convention

import com.android.build.api.dsl.CommonExtension

internal fun configureLint(commonExtension: CommonExtension) {
    commonExtension.lint.apply {
        abortOnError = true
        warningsAsErrors = true
        // Dependabot proposes updates; a newly released version must not fail the build.
        disable += listOf("GradleDependency", "AndroidGradlePluginVersion")
    }
}
