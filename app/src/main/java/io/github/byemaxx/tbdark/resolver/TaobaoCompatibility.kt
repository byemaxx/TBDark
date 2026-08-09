package io.github.byemaxx.tbdark.resolver

/** Compatibility baseline verified on a real device. */
object TaobaoCompatibility {
    const val MIN_SUPPORTED_VERSION_CODE = 849L
    const val MIN_SUPPORTED_VERSION_NAME = "10.62.20"

    // Resolved and verified for Taobao 10.62.20 (849). These are recorded as
    // diagnostics only; runtime resolution remains authoritative for later versions.
    const val BASELINE_ENABLE_METHOD_DESCRIPTOR = "Ltb/ldd0;->e()Z"
    const val BASELINE_SYSTEM_DARK_METHOD_DESCRIPTOR = "Ltb/ldd0;->c()Z"

    fun isSupported(versionCode: Long): Boolean = versionCode >= MIN_SUPPORTED_VERSION_CODE
}
