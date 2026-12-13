package com.klaudjoshkurta.wintertide.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.klaudjoshkurta.wintertide.MainActivity
import com.klaudjoshkurta.wintertide.R
import com.klaudjoshkurta.wintertide.domain.model.AdventCalendar
import com.klaudjoshkurta.wintertide.domain.repository.SurpriseRepository
import com.klaudjoshkurta.wintertide.domain.time.TimeProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

/** Builds and posts Wintertide notifications. */
@Singleton
class ReminderNotifier @Inject constructor(
    @ApplicationContext private val context: Context,
    private val surpriseRepository: SurpriseRepository,
    private val timeProvider: TimeProvider,
) {

    fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notif_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = context.getString(R.string.notif_channel_desc)
                enableLights(true)
            }
            context.getSystemService(NotificationManager::class.java)?.createNotificationChannel(channel)
        }
    }

    fun showDailySurprise() {
        if (!hasNotificationPermission(context)) return
        ensureChannel()

        val targetDay = adventDayToday()
        val body = when {
            targetDay == AdventCalendar.TOTAL_DOORS -> context.getString(R.string.notif_body_christmas)
            targetDay != null -> {
                val title = surpriseRepository.getSurprise(targetDay)?.let { context.getString(it.titleRes) }.orEmpty()
                context.getString(R.string.notif_body_day, targetDay, title)
            }
            else -> context.getString(R.string.notif_body_generic)
        }
        post(DAILY_NOTIFICATION_ID, context.getString(R.string.notif_title), body, targetDay)
    }

    fun showTest(): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannel()
        post(
            notificationId = TEST_NOTIFICATION_ID,
            title = context.getString(R.string.notif_test_title),
            body = context.getString(R.string.notif_test_body),
            openDay = adventDayToday() ?: 1,
        )
        return true
    }

    private fun adventDayToday(): Int? {
        val now = timeProvider.now()
        val month = now.get(Calendar.MONTH) + 1
        val day = now.get(Calendar.DAY_OF_MONTH)
        return day.takeIf { month == 12 && it in 1..AdventCalendar.TOTAL_DOORS }
    }

    private fun post(notificationId: Int, title: String, body: String, openDay: Int?) {
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            if (openDay != null) putExtra(EXTRA_OPEN_DAY, openDay)
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            notificationId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notif_star)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .setColor(0xFF16382C.toInt())
            .build()

        try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        } catch (_: SecurityException) {
            // The user revoked the permission at runtime.
        }
    }

    companion object {
        const val CHANNEL_ID = "wintertide_daily_reminders"
        const val EXTRA_OPEN_DAY = "extra_open_day"
        private const val DAILY_NOTIFICATION_ID = 2501
        private const val TEST_NOTIFICATION_ID = 2502

        fun hasNotificationPermission(context: Context): Boolean =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                    PackageManager.PERMISSION_GRANTED
            } else {
                NotificationManagerCompat.from(context).areNotificationsEnabled()
            }
    }
}
