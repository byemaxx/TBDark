package io.github.byemaxx.tbdark.hook

import android.content.Context
import io.github.byemaxx.tbdark.resolver.CachedDarkModeTargets
import io.github.byemaxx.tbdark.resolver.DarkModeTargets
import io.github.byemaxx.tbdark.resolver.MethodDescriptor
import io.github.byemaxx.tbdark.resolver.ResolverCacheClient
import io.github.byemaxx.tbdark.resolver.ResolverCachePolicy
import io.github.byemaxx.tbdark.resolver.TaobaoDarkModeResolver
import io.github.byemaxx.tbdark.settings.DarkModeMode
import io.github.byemaxx.tbdark.settings.hookDecision
import io.github.libxposed.api.XposedModule

class HookController(
    private val module: XposedModule,
    private val log: (String) -> Unit
) {
    fun install(
        context: Context,
        mode: DarkModeMode,
        hostVersionCode: Long,
        apkPath: String,
        classLoader: ClassLoader
    ) {
        runCatching {
            val decision = mode.hookDecision()
            if (!decision.hookEnable) return@runCatching
            val cache = ResolverCacheClient(context)
            val targets = restore(cache, hostVersionCode, classLoader, decision.hookSystemDark) ?: run {
                log("resolver cache miss")
                cache.clear()
                TaobaoDarkModeResolver(apkPath, classLoader, log).resolve()?.also { resolved ->
                    if (!decision.hookSystemDark || resolved.systemDarkMethod != null) {
                        cache.save(
                            CachedDarkModeTargets(
                                hostVersionCode,
                                ResolverCachePolicy.RESOLVER_SCHEMA_VERSION,
                                MethodDescriptor.of(resolved.enableMethod),
                                resolved.systemDarkMethod?.let(MethodDescriptor::of)
                            )
                        )
                    }
                }
            } ?: return@runCatching

            module.hook(targets.enableMethod).intercept { true }
            log("enable dark method hooked")
            if (decision.hookSystemDark) {
                targets.systemDarkMethod?.let {
                    module.hook(it).intercept { true }
                    log("system dark method hooked")
                } ?: log("system dark method unresolved; Always Dark unavailable")
            }
        }.onFailure { log("hook installation failed safely: ${it.javaClass.simpleName}: ${it.message}") }
    }

    private fun restore(
        cacheClient: ResolverCacheClient,
        hostVersionCode: Long,
        classLoader: ClassLoader,
        requireSystemDark: Boolean
    ): DarkModeTargets? {
        val cache = cacheClient.load() ?: return null
        if (!ResolverCachePolicy.isCurrent(cache, hostVersionCode, requireSystemDark)) return null
        val enable = MethodDescriptor.restore(cache.enableMethodDescriptor, classLoader) ?: return null
        val system = cache.systemDarkMethodDescriptor?.let { MethodDescriptor.restore(it, classLoader) }
        if (!TaobaoDarkModeResolver.validBooleanGetter(enable) ||
            (system != null && (!TaobaoDarkModeResolver.validBooleanGetter(system) || system.declaringClass != enable.declaringClass)) ||
            (cache.systemDarkMethodDescriptor != null && system == null)
        ) return null
        log("resolver cache hit")
        return DarkModeTargets(enable, system)
    }
}
