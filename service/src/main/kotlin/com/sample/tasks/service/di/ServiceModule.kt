package com.sample.tasks.service.di

import com.sample.tasks.core.domain.analytics.Analytics
import com.sample.tasks.core.domain.errortracker.ErrorTracker
import com.sample.tasks.service.analytics.LogcatAnalytics
import com.sample.tasks.service.errortracker.LogcatErrorTracker
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.bind
import org.koin.dsl.module

val serviceModule = module {
    factoryOf(::LogcatAnalytics) bind Analytics::class
    factoryOf(::LogcatErrorTracker) bind ErrorTracker::class
}
