package io.github.byemaxx.tbdark.settings

import android.content.Context
import android.content.SharedPreferences
import io.github.libxposed.service.XposedService
import io.github.libxposed.service.XposedServiceHelper

class SettingsRepository private constructor(context: Context) {
    private val local = context.getSharedPreferences(LOCAL_GROUP, Context.MODE_PRIVATE)
    @Volatile private var remote: SharedPreferences? = null

    init {
        XposedServiceHelper.registerListener(object : XposedServiceHelper.OnServiceListener {
            override fun onServiceBind(service: XposedService) {
                remote = service.getRemotePreferences(REMOTE_GROUP).also { prefs ->
                    val localValue = local.getString(KEY_DARK_MODE, DarkModeMode.FOLLOW_SYSTEM.persistedValue)
                    prefs.edit().putString(KEY_DARK_MODE, localValue).apply()
                }
            }

            override fun onServiceDied(service: XposedService) {
                remote = null
            }
        })
    }

    fun getMode(): DarkModeMode = DarkModeMode.fromPersisted(
        remote?.getString(KEY_DARK_MODE, null)
            ?: local.getString(KEY_DARK_MODE, DarkModeMode.FOLLOW_SYSTEM.persistedValue)
    )

    fun setMode(mode: DarkModeMode) {
        local.edit().putString(KEY_DARK_MODE, mode.persistedValue).apply()
        remote?.edit()?.putString(KEY_DARK_MODE, mode.persistedValue)?.apply()
    }

    companion object {
        const val REMOTE_GROUP = "settings"
        const val KEY_DARK_MODE = "dark_mode"
        private const val LOCAL_GROUP = "settings_local"

        @Volatile private var instance: SettingsRepository? = null
        fun get(context: Context): SettingsRepository = instance ?: synchronized(this) {
            instance ?: SettingsRepository(context.applicationContext).also { instance = it }
        }
    }
}
