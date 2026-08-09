package io.github.byemaxx.tbdark.settings

import android.content.Context

class SettingsRepository private constructor(context: Context) {
    private val local = context.getSharedPreferences(SETTINGS_GROUP, Context.MODE_PRIVATE)

    val moduleStatus: ModuleStatus
        get() = if (isModuleActive()) ModuleStatus.ACTIVE else ModuleStatus.INACTIVE

    fun getMode(): DarkModeMode = DarkModeMode.fromPersisted(
        local.getString(KEY_DARK_MODE, DarkModeMode.FOLLOW_SYSTEM.persistedValue)
    )

    fun setMode(mode: DarkModeMode) {
        local.edit().putString(KEY_DARK_MODE, mode.persistedValue).apply()
    }

    fun isModuleActive(): Boolean = false

    companion object {
        const val SETTINGS_GROUP = "settings_local"
        const val KEY_DARK_MODE = "dark_mode"

        @Volatile private var instance: SettingsRepository? = null
        fun get(context: Context): SettingsRepository = instance ?: synchronized(this) {
            instance ?: SettingsRepository(context.applicationContext).also { instance = it }
        }
    }
}

enum class ModuleStatus { ACTIVE, INACTIVE }
