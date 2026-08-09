package io.github.byemaxx.tbdark.resolver

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import android.os.Process
import io.github.byemaxx.tbdark.settings.SettingsRepository

class ResolverCacheProvider : ContentProvider() {
    override fun onCreate() = true

    override fun call(method: String, arg: String?, extras: Bundle?): Bundle? {
        if (!isAllowedCaller()) return Bundle().apply { putBoolean(KEY_OK, false) }
        if (method == METHOD_LOAD_MODE) return Bundle().apply {
            val settings = context!!.getSharedPreferences(SettingsRepository.SETTINGS_GROUP, 0)
            putString(KEY_DARK_MODE, settings.getString(SettingsRepository.KEY_DARK_MODE, null))
        }
        val prefs = context!!.getSharedPreferences(GROUP, 0)
        return when (method) {
            METHOD_LOAD -> Bundle().apply {
                if (!prefs.contains(KEY_HOST_VERSION)) return@apply
                putLong(KEY_HOST_VERSION, prefs.getLong(KEY_HOST_VERSION, -1))
                putInt(KEY_SCHEMA, prefs.getInt(KEY_SCHEMA, -1))
                putString(KEY_ENABLE, prefs.getString(KEY_ENABLE, null))
                putString(KEY_SYSTEM, prefs.getString(KEY_SYSTEM, null))
            }
            METHOD_SAVE -> Bundle().apply {
                val enable = extras?.getString(KEY_ENABLE)
                val hostVersion = extras?.getLong(KEY_HOST_VERSION, -1) ?: -1
                val schema = extras?.getInt(KEY_SCHEMA, -1) ?: -1
                if (hostVersion >= 0 && schema >= 0 && enable != null) {
                    prefs.edit()
                        .putLong(KEY_HOST_VERSION, hostVersion)
                        .putInt(KEY_SCHEMA, schema)
                        .putString(KEY_ENABLE, enable)
                        .putString(KEY_SYSTEM, extras.getString(KEY_SYSTEM))
                        .apply()
                    putBoolean(KEY_OK, true)
                }
            }
            METHOD_CLEAR -> Bundle().apply {
                prefs.edit().clear().apply()
                putBoolean(KEY_OK, true)
            }
            else -> super.call(method, arg, extras)
        }
    }

    private fun isAllowedCaller(): Boolean {
        val uid = callingPackage?.let { context?.packageManager?.getApplicationInfo(it, 0)?.uid }
            ?: android.os.Binder.getCallingUid()
        if (uid == Process.myUid()) return true
        return context?.packageManager?.getPackagesForUid(uid)?.contains(TARGET_PACKAGE) == true
    }

    override fun query(uri: Uri, projection: Array<out String>?, selection: String?, selectionArgs: Array<out String>?, sortOrder: String?): Cursor? = null
    override fun getType(uri: Uri): String? = null
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?) = 0
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?) = 0

    companion object {
        const val AUTHORITY = "io.github.byemaxx.tbdark.resolver"
        const val TARGET_PACKAGE = "com.taobao.taobao"
        const val METHOD_LOAD = "load"
        const val METHOD_SAVE = "save"
        const val METHOD_CLEAR = "clear"
        const val METHOD_LOAD_MODE = "load_mode"
        const val KEY_OK = "ok"
        const val KEY_HOST_VERSION = "host_version_code"
        const val KEY_SCHEMA = "resolver_schema_version"
        const val KEY_ENABLE = "enable_method_descriptor"
        const val KEY_SYSTEM = "system_dark_method_descriptor"
        const val KEY_DARK_MODE = "dark_mode"
        private const val GROUP = "resolver"
    }
}
