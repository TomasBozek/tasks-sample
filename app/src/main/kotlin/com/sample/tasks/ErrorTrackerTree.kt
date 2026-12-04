package com.sample.tasks

import android.util.Log
import com.sample.tasks.core.domain.errortracker.ErrorTracker
import timber.log.Timber

class ErrorTrackerTree(private val errorTracker: ErrorTracker) : Timber.Tree() {

    override fun isLoggable(tag: String?, priority: Int): Boolean = priority >= Log.WARN

    override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
        // The message goes first: a crash reporter attaches the lines logged before an exception to its report.
        errorTracker.log(message)
        if (t != null) errorTracker.recordException(t)
    }
}
