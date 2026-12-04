package com.sample.tasks.service.errortracker

import android.util.Log
import com.sample.tasks.core.domain.errortracker.ErrorTracker

// Writes to Log directly, not to Timber: Timber forwards warnings and errors here.
internal class LogcatErrorTracker : ErrorTracker {

    override fun recordException(throwable: Throwable) {
        Log.e(TAG, throwable.message, throwable)
    }

    override fun log(message: String) {
        Log.w(TAG, message)
    }

    private companion object {
        const val TAG = "ErrorTracker"
    }
}
