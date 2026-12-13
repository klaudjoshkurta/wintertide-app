package com.klaudjoshkurta.wintertide.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.klaudjoshkurta.wintertide.domain.repository.ReminderScheduler
import com.klaudjoshkurta.wintertide.domain.time.TimeProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

/** [ReminderScheduler] backed by an inexact daily [AlarmManager] alarm. */
@Singleton
class AlarmReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val notifier: ReminderNotifier,
    private val timeProvider: TimeProvider,
) : ReminderScheduler {

    private val alarmManager: AlarmManager?
        get() = context.getSystemService(AlarmManager::class.java)

    override fun scheduleDailyReminder(hour: Int, minute: Int) {
        notifier.ensureChannel()
        val alarmManager = alarmManager ?: return
        val pendingIntent = reminderPendingIntent()

        val now = timeProvider.now()
        val triggerAt = (now.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= now.timeInMillis) add(Calendar.DAY_OF_YEAR, 1)
        }

        // Inexact repeating keeps us Play-policy compliant without the exact-alarm permission.
        alarmManager.cancel(pendingIntent)
        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            triggerAt.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent,
        )
    }

    override fun cancelDailyReminder() {
        alarmManager?.cancel(reminderPendingIntent())
    }

    override fun showTestNotification(): Boolean = notifier.showTest()

    private fun reminderPendingIntent(): PendingIntent = PendingIntent.getBroadcast(
        context,
        REMINDER_REQUEST_CODE,
        Intent(context, ReminderReceiver::class.java),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    private companion object {
        const val REMINDER_REQUEST_CODE = 1225
    }
}
