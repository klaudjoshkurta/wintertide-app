package com.klaudjoshkurta.wintertide.domain.repository

/** Schedules and posts the daily advent reminder. */
interface ReminderScheduler {
    fun scheduleDailyReminder(hour: Int, minute: Int)

    fun cancelDailyReminder()

    /** Posts a preview notification. Returns `false` when notifications are not permitted. */
    fun showTestNotification(): Boolean
}
