package io.github.byemaxx.tbdark.settings

enum class DarkModeMode(val persistedValue: String) {
    DEFAULT("default"),
    FOLLOW_SYSTEM("follow_system"),
    ALWAYS_DARK("always_dark");

    companion object {
        fun fromPersisted(value: String?): DarkModeMode =
            entries.firstOrNull { it.persistedValue == value } ?: FOLLOW_SYSTEM
    }
}
