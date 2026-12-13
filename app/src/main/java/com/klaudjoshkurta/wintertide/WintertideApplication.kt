package com.klaudjoshkurta.wintertide

import android.app.Application
import com.klaudjoshkurta.wintertide.notifications.ReminderNotifier
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class WintertideApplication : Application() {

    @Inject lateinit var reminderNotifier: ReminderNotifier

    override fun onCreate() {
        super.onCreate()
        reminderNotifier.ensureChannel()
    }
}
