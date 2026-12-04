package com.sample.tasks

import android.app.Application
import com.sample.tasks.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.workmanager.koin.workManagerFactory
import org.koin.core.context.startKoin
import timber.log.Timber

class TasksApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        val koin = startKoin {
            androidContext(this@TasksApplication)
            workManagerFactory()
            modules(appModule)
        }.koin

        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        } else {
            Timber.plant(ErrorTrackerTree(errorTracker = koin.get()))
        }
    }
}
