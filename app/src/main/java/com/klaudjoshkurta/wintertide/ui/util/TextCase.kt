package com.klaudjoshkurta.wintertide.ui.util

import java.text.Normalizer
import java.util.Locale

private const val COMBINING_ACUTE_ACCENT = "́"

/**
 * Upper-cases text for the app's all-caps display style.
 *
 * Greek typography drops the tonos (stress accent) in all-caps text, which
 * [String.uppercase] does not do, so it is stripped here for Greek.
 */
fun String.uppercaseForDisplay(locale: Locale = Locale.getDefault()): String {
    val upper = uppercase(locale)
    if (locale.language != "el") return upper
    val decomposed = Normalizer.normalize(upper, Normalizer.Form.NFD).replace(COMBINING_ACUTE_ACCENT, "")
    return Normalizer.normalize(decomposed, Normalizer.Form.NFC)
}
