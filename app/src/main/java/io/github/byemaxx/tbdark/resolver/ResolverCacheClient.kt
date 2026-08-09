package io.github.byemaxx.tbdark.resolver

import android.content.Context
import android.net.Uri
import android.os.Bundle

class ResolverCacheClient(private val context: Context) {
    private val uri = Uri.parse("content://${ResolverCacheProvider.AUTHORITY}")

    fun load(): CachedDarkModeTargets? = runCatching {
        val data = context.contentResolver.call(uri, ResolverCacheProvider.METHOD_LOAD, null, null) ?: return null
        val enable = data.getString(ResolverCacheProvider.KEY_ENABLE) ?: return null
        CachedDarkModeTargets(
            data.getLong(ResolverCacheProvider.KEY_HOST_VERSION, -1),
            data.getInt(ResolverCacheProvider.KEY_SCHEMA, -1),
            enable,
            data.getString(ResolverCacheProvider.KEY_SYSTEM)
        )
    }.getOrNull()

    fun save(cache: CachedDarkModeTargets): Boolean = runCatching {
        val extras = Bundle().apply {
            putLong(ResolverCacheProvider.KEY_HOST_VERSION, cache.hostVersionCode)
            putInt(ResolverCacheProvider.KEY_SCHEMA, cache.resolverSchemaVersion)
            putString(ResolverCacheProvider.KEY_ENABLE, cache.enableMethodDescriptor)
            putString(ResolverCacheProvider.KEY_SYSTEM, cache.systemDarkMethodDescriptor)
        }
        context.contentResolver.call(uri, ResolverCacheProvider.METHOD_SAVE, null, extras)
            ?.getBoolean(ResolverCacheProvider.KEY_OK) == true
    }.getOrDefault(false)

    fun clear() {
        runCatching { context.contentResolver.call(uri, ResolverCacheProvider.METHOD_CLEAR, null, null) }
    }
}
