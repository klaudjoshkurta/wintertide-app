package com.klaudjoshkurta.wintertide.domain.time

import java.util.Calendar

/** Source of the current time, abstracted so that date-dependent logic is testable. */
fun interface TimeProvider {
    fun now(): Calendar
}
