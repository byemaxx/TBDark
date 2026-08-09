package io.github.byemaxx.tbdark.settings

data class HookDecision(val hookEnable: Boolean, val hookSystemDark: Boolean)

fun DarkModeMode.hookDecision(): HookDecision = when (this) {
    DarkModeMode.DEFAULT -> HookDecision(false, false)
    DarkModeMode.FOLLOW_SYSTEM -> HookDecision(true, false)
    DarkModeMode.ALWAYS_DARK -> HookDecision(true, true)
}
