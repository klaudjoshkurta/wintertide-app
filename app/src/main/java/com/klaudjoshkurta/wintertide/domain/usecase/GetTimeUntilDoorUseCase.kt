package com.klaudjoshkurta.wintertide.domain.usecase

import com.klaudjoshkurta.wintertide.domain.model.TimeRemaining
import com.klaudjoshkurta.wintertide.domain.time.TimeProvider
import javax.inject.Inject

class GetTimeUntilDoorUseCase @Inject constructor(
    private val timeProvider: TimeProvider,
) {
    operator fun invoke(day: Int): TimeRemaining =
        CountdownCalculator.timeUntilDoor(day, timeProvider.now())
}
