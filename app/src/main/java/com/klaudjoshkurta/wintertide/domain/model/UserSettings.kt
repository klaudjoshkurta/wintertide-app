package com.klaudjoshkurta.wintertide.domain.model

data class UserSettings(
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 9,
    val reminderMinute: Int = 0,
    val snowfallEnabled: Boolean = true,
    val previewAllDoors: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
)

enum class ThemeMode(val key: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark"),
    ;

    companion object {
        fun fromKey(value: String?): ThemeMode =
            entries.firstOrNull { it.key == value } ?: SYSTEM
    }
}
