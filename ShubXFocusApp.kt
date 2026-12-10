package com.shubxfocus.app

import android.app.Application
import com.shubxfocus.app.timer.FocusNotifier
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

/** Application entry point. Hilt builds the dependency graph from here. */
@HiltAndroidApp
class ShubXFocusApp : Application() {
    @Inject lateinit var notifier: FocusNotifier

    override fun onCreate() {
        super.onCreate()
        notifier.ensureChannels()
    }
}
