package io.github.byemaxx.tbdark

import io.github.byemaxx.tbdark.resolver.CachedDarkModeTargets
import io.github.byemaxx.tbdark.resolver.CandidateSelection
import io.github.byemaxx.tbdark.resolver.ResolverCachePolicy
import io.github.byemaxx.tbdark.resolver.TaobaoCompatibility
import io.github.byemaxx.tbdark.settings.DarkModeMode
import io.github.byemaxx.tbdark.settings.HookDecision
import io.github.byemaxx.tbdark.settings.hookDecision
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CoreLogicTest {
    @Test fun taobaoCompatibilityStartsAtVerifiedBaseline() {
        assertFalse(TaobaoCompatibility.isSupported(848))
        assertTrue(TaobaoCompatibility.isSupported(849))
        assertTrue(TaobaoCompatibility.isSupported(850))
    }

    @Test fun modeSerializationRoundTripsAndDefaultsSafely() {
        DarkModeMode.entries.forEach { assertEquals(it, DarkModeMode.fromPersisted(it.persistedValue)) }
        assertEquals(DarkModeMode.FOLLOW_SYSTEM, DarkModeMode.fromPersisted("corrupted"))
    }

    @Test fun hookDecisionsMatchModes() {
        assertEquals(HookDecision(false, false), DarkModeMode.DEFAULT.hookDecision())
        assertEquals(HookDecision(true, false), DarkModeMode.FOLLOW_SYSTEM.hookDecision())
        assertEquals(HookDecision(true, true), DarkModeMode.ALWAYS_DARK.hookDecision())
    }

    @Test fun hostVersionChangeInvalidatesCache() {
        assertFalse(ResolverCachePolicy.isCurrent(cache(), hostVersionCode = 43))
    }

    @Test fun schemaChangeInvalidatesCache() {
        assertFalse(ResolverCachePolicy.isCurrent(cache(schema = ResolverCachePolicy.RESOLVER_SCHEMA_VERSION + 1), 42))
    }

    @Test fun corruptedDescriptorIsCacheMiss() {
        assertFalse(ResolverCachePolicy.isCurrent(cache(enable = "not a descriptor"), 42))
    }

    @Test fun ambiguousTopCandidatesFailSafely() {
        assertNull(CandidateSelection.uniqueHighConfidence(listOf("a" to 8, "b" to 8), 6))
        assertEquals("a", CandidateSelection.uniqueHighConfidence(listOf("a" to 8, "b" to 7), 6))
    }

    @Test fun validCacheIsAccepted() {
        assertTrue(ResolverCachePolicy.isCurrent(cache(), 42))
    }

    @Test fun alwaysDarkRejectsAnEnableOnlyCache() {
        assertFalse(ResolverCachePolicy.isCurrent(cache().copy(systemDarkMethodDescriptor = null), 42, true))
    }

    private fun cache(
        schema: Int = ResolverCachePolicy.RESOLVER_SCHEMA_VERSION,
        enable: String = "Lx/y;->a()Z"
    ) = CachedDarkModeTargets(42, schema, enable, "Lx/y;->b()Z")
}
