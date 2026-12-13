package com.klaudjoshkurta.wintertide.domain.usecase

import com.klaudjoshkurta.wintertide.domain.model.CountdownState
import com.klaudjoshkurta.wintertide.domain.time.TimeProvider
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/** Emits the Christmas countdown, refreshed every second. */
class ObserveCountdownUseCase @Inject constructor(
    private val timeProvider: TimeProvider,
) {
    operator fun invoke(): Flow<CountdownState> = flow {
        while (true) {
            emit(CountdownCalculator.countdownAt(timeProvider.now()))
            delay(TICK_MILLIS)
        }
    }.distinctUntilChanged()

    private companion object {
        const val TICK_MILLIS = 1_000L
    }
}
