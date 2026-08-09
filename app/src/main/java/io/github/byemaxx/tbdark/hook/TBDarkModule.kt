package io.github.byemaxx.tbdark.hook

import android.app.Application
import android.app.Instrumentation
import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import io.github.byemaxx.tbdark.BuildConfig
import io.github.byemaxx.tbdark.resolver.ResolverCacheProvider
import io.github.byemaxx.tbdark.settings.DarkModeMode
import io.github.byemaxx.tbdark.settings.SettingsRepository
import io.github.libxposed.api.XposedModule
import io.github.libxposed.api.XposedModuleInterface
import java.util.concurrent.atomic.AtomicBoolean

class TBDarkModule : XposedModule() {
    private val installed = AtomicBoolean(false)

    override fun onPackageReady(param: XposedModuleInterface.PackageReadyParam) {
        if (param.packageName != ResolverCacheProvider.TARGET_PACKAGE) return
        val appInfo = param.applicationInfo
        val mode = readMode()
        if (mode == DarkModeMode.DEFAULT) {
            info("Default mode; no hooks installed")
            return
        }
        val start: (Context) -> Unit = { context ->
            val processName = Application.getProcessName()
            if (processName != param.packageName) {
                info("skipping process $processName")
            } else if (installed.compareAndSet(false, true)) {
                val hostVersionCode = runCatching {
                    context.packageManager.getPackageInfo(param.packageName, 0).longVersionCode
                }.getOrDefault(-1L)
                HookController(this, ::info).install(
                    context,
                    mode,
                    hostVersionCode,
                    appInfo.sourceDir,
                    param.classLoader
                )
            }
        }
        hookApplicationCreation(start)
    }

    private fun readMode(): DarkModeMode = runCatching {
        val prefs: SharedPreferences = getRemotePreferences(SettingsRepository.REMOTE_GROUP)
        DarkModeMode.fromPersisted(prefs.getString(SettingsRepository.KEY_DARK_MODE, null))
    }.onFailure { info("remote settings unavailable; using Follow system") }
        .getOrDefault(DarkModeMode.FOLLOW_SYSTEM)

    private fun hookApplicationCreation(start: (Context) -> Unit) {
        val method = Instrumentation::class.java.getDeclaredMethod("callApplicationOnCreate", Application::class.java)
        hook(method).intercept { chain ->
            val result = chain.proceed()
            (chain.args[0] as? Application)?.let(start)
            result
        }
    }

    private fun info(message: String) {
        log(Log.INFO, TAG, "$TAG: $message")
        if (BuildConfig.DEBUG) Log.i(TAG, message)
    }

    companion object { private const val TAG = "TBDark" }
}
