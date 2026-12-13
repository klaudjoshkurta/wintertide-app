package com.klaudjoshkurta.wintertide.ui.components

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Cookie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.klaudjoshkurta.wintertide.R
import com.klaudjoshkurta.wintertide.domain.model.SurpriseCategory

/** Presentation for each [SurpriseCategory]; kept in the UI layer so the domain stays framework-free. */

@get:StringRes
val SurpriseCategory.labelRes: Int
    get() = when (this) {
        SurpriseCategory.RECIPE -> R.string.category_recipe
        SurpriseCategory.ACTIVITY -> R.string.category_activity
        SurpriseCategory.STORY -> R.string.category_story
        SurpriseCategory.KINDNESS -> R.string.category_kindness
        SurpriseCategory.MUSIC -> R.string.category_music
    }

val SurpriseCategory.icon: ImageVector
    get() = when (this) {
        SurpriseCategory.RECIPE -> Icons.Rounded.Cookie
        SurpriseCategory.ACTIVITY -> Icons.Rounded.Celebration
        SurpriseCategory.STORY -> Icons.Rounded.AutoStories
        SurpriseCategory.KINDNESS -> Icons.Rounded.VolunteerActivism
        SurpriseCategory.MUSIC -> Icons.Rounded.MusicNote
    }

val SurpriseCategory.badgeColor: Color
    get() = when (this) {
        SurpriseCategory.RECIPE -> Color(0xFFFFD43B)
        SurpriseCategory.ACTIVITY -> Color(0xFF7CE7C6)
        SurpriseCategory.STORY -> Color(0xFF8CD3FF)
        SurpriseCategory.KINDNESS -> Color(0xFFFF9BB0)
        SurpriseCategory.MUSIC -> Color(0xFFC5A3FF)
    }

val SurpriseCategory.badgeContentColor: Color
    get() = Color(0xFF111111)
