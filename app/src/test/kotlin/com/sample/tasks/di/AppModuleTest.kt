package com.sample.tasks.di

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.work.WorkerParameters
import org.junit.Test
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.test.verify.verify
import java.io.File

class AppModuleTest {

    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun `every constructor parameter in the app graph has a definition`() {
        // Types created inside definitions, passed as parameters or provided by Android, not resolved from the graph.
        appModule.verify(
            extraTypes = listOf(
                Context::class,
                File::class,
                SavedStateHandle::class,
                WorkerParameters::class,
                String::class,
            ),
        )
    }
}
