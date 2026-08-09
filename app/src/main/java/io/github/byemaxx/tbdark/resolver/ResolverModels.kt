package io.github.byemaxx.tbdark.resolver

import java.lang.reflect.Method

data class DarkModeTargets(
    val enableMethod: Method,
    val systemDarkMethod: Method?
)

data class CachedDarkModeTargets(
    val hostVersionCode: Long,
    val resolverSchemaVersion: Int,
    val enableMethodDescriptor: String,
    val systemDarkMethodDescriptor: String?
)

object ResolverCachePolicy {
    const val RESOLVER_SCHEMA_VERSION = 2

    fun isCurrent(
        cache: CachedDarkModeTargets,
        hostVersionCode: Long,
        requireSystemDark: Boolean = false
    ): Boolean =
        cache.hostVersionCode == hostVersionCode &&
            cache.resolverSchemaVersion == RESOLVER_SCHEMA_VERSION &&
            MethodDescriptor.isSyntacticallyValid(cache.enableMethodDescriptor) &&
            (!requireSystemDark || cache.systemDarkMethodDescriptor != null) &&
            (cache.systemDarkMethodDescriptor == null ||
                MethodDescriptor.isSyntacticallyValid(cache.systemDarkMethodDescriptor))
}

object CandidateSelection {
    fun <T> uniqueHighConfidence(candidates: List<Pair<T, Int>>, minimumScore: Int): T? {
        val eligible = candidates.filter { it.second >= minimumScore }
        val bestScore = eligible.maxOfOrNull { it.second } ?: return null
        val best = eligible.filter { it.second == bestScore }
        return best.singleOrNull()?.first
    }
}
