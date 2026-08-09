package io.github.byemaxx.tbdark.hook

import android.app.Application
import android.app.Instrumentation
import android.content.Context
import android.net.Uri
import android.util.Log
import io.github.byemaxx.tbdark.BuildConfig
import io.github.byemaxx.tbdark.resolver.ResolverCacheProvider
import io.github.byemaxx.tbdark.settings.DarkModeMode
import io.github.byemaxx.tbdark.settings.SettingsRepository
import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XC_MethodReplacement
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage
import java.util.concurrent.atomic.AtomicBoolean

class TBDarkModule : IXposedHookLoadPackage {
    private val installed = AtomicBoolean(false)

    override fun handleLoadPackage(param: XC_LoadPackage.LoadPackageParam) {
        if (param.packageName == BuildConfig.APPLICATION_ID) {
            installActivationProbe(param.classLoader)
            return
        }
        if (param.packageName != ResolverCacheProvider.TARGET_PACKAGE || param.processName != param.packageName) return
        val start: (Context) -> Unit = start@{ context ->
            val processName = Application.getProcessName()
            if (processName != param.packageName) {
                info("skipping process $processName")
            } else if (installed.compareAndSet(false, true)) {
                val mode = readMode(context)
                if (mode == DarkModeMode.DEFAULT) {
                    info("Default mode; no hooks installed")
                    return@start
                }
                val hostVersionCode = runCatching {
                    context.packageManager.getPackageInfo(param.packageName, 0).longVersionCode
                }.getOrDefault(-1L)
                HookController(::info).install(
                    context,
                    mode,
                    hostVersionCode,
                    param.appInfo.sourceDir,
                    param.classLoader
                )
            }
        }
        hookApplicationCreation(start)
    }

    private fun readMode(context: Context): DarkModeMode = runCatching {
        val uri = Uri.parse("content://${ResolverCacheProvider.AUTHORITY}")
        val data = context.contentResolver.call(uri, ResolverCacheProvider.METHOD_LOAD_MODE, null, null)
        DarkModeMode.fromPersisted(data?.getString(ResolverCacheProvider.KEY_DARK_MODE))
    }.onFailure { info("module settings unavailable; using Follow system") }
        .getOrDefault(DarkModeMode.FOLLOW_SYSTEM)
        .also { info("mode=${it.persistedValue}") }

    private fun hookApplicationCreation(start: (Context) -> Unit) {
        XposedHelpers.findAndHookMethod(
            Instrumentation::class.java,
            "callApplicationOnCreate",
            Application::class.java,
            object : XC_MethodHook() {
                override fun afterHookedMethod(param: MethodHookParam) {
                    (param.args[0] as? Application)?.let(start)
                }
            }
        )
    }

    private fun installActivationProbe(classLoader: ClassLoader) {
        runCatching {
            XposedHelpers.findAndHookMethod(
                SettingsRepository::class.java.name,
                classLoader,
                "isModuleActive",
                XC_MethodReplacement.returnConstant(true)
            )
        }.onFailure { info("activation probe unavailable: ${it.javaClass.simpleName}: ${it.message}") }
    }

    private fun info(message: String) {
        XposedBridge.log("$TAG: $message")
        if (BuildConfig.DEBUG) Log.i(TAG, message)
    }

    companion object { private const val TAG = "TBDark" }
}
