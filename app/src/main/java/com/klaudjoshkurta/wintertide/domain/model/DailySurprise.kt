package com.klaudjoshkurta.wintertide.domain.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

/**
 * A single advent calendar door and its content.
 *
 * Copy is referenced by string resource so that it can be localized; the UI layer resolves it.
 */
data class DailySurprise(
    val day: Int,
    val category: SurpriseCategory,
    val doorStyle: DoorStyle,
    /** Suggested time to spend on the surprise, or `null` when it lasts all day. */
    val durationMinutes: Int?,
    @StringRes val titleRes: Int,
    @StringRes val subtitleRes: Int,
    @StringRes val storyRes: Int,
    @StringRes val quoteRes: Int,
    val checklistRes: List<Int>,
    @DrawableRes val artworkRes: Int,
)

enum class SurpriseCategory {
    RECIPE,
    ACTIVITY,
    STORY,
    KINDNESS,
    MUSIC,
}

enum class DoorStyle {
    PINE,
    CRANBERRY,
    BRASS,
    FROST,
}
