package com.klaudjoshkurta.wintertide.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.klaudjoshkurta.wintertide.di.ApplicationScope
import com.klaudjoshkurta.wintertide.domain.usecase.RestoreReminderUseCase
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Re-arms the daily reminder after a reboot or app update, since alarms do not survive either. */
@AndroidEntryPoint
class BootReceiver : BroadcastReceiver() {

    @Inject lateinit var restoreReminder: RestoreReminderUseCase

    @Inject @ApplicationScope
    lateinit var appScope: CoroutineScope

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_MY_PACKAGE_REPLACED) return

        val pendingResult = goAsync()
        appScope.launch {
            try {
                restoreReminder()
            } finally {
                pendingResult.finish()
            }
        }
    }
}
