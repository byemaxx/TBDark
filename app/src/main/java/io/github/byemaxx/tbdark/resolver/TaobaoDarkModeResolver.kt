package io.github.byemaxx.tbdark.resolver

import org.luckypray.dexkit.DexKitBridge
import org.luckypray.dexkit.result.MethodData

class TaobaoDarkModeResolver(
    private val apkPath: String,
    private val classLoader: ClassLoader,
    private val log: (String) -> Unit
) {
    fun resolve(): DarkModeTargets? = runCatching {
        log("DexKit scan started")
        System.loadLibrary("dexkit")
        DexKitBridge.create(apkPath).use { bridge ->
            val enableData = resolveEnable(bridge) ?: return null
            val enable = enableData.getMethodInstance(classLoader)
            if (!validBooleanGetter(enable)) return null
            log("resolved enable method = ${enableData.descriptor}")

            val systemData = resolveSystemDark(bridge, enableData)
            val system = systemData?.getMethodInstance(classLoader)?.takeIf(::validBooleanGetter)
            if (system != null) log("resolved system dark method = ${systemData.descriptor}")
            else log("system dark method unresolved; Always Dark unavailable")
            DarkModeTargets(enable, system)
        }
    }.onFailure { log("resolver failed safely: ${it.javaClass.simpleName}: ${it.message}") }.getOrNull()

    private fun resolveEnable(bridge: DexKitBridge): MethodData? {
        fun search(packageName: String?) = bridge.findMethod {
            if (packageName != null) searchPackages(packageName)
            matcher {
                returnType = "boolean"
                paramCount = 0
                usingStrings("defaultNightMode")
            }
        }

        val candidates = search("tb").ifEmpty { search(null) }
        if (candidates.size != 1) {
            log("enable method ambiguous or missing: ${candidates.size} candidates")
            return null
        }
        return candidates.single()
    }

    private fun resolveSystemDark(bridge: DexKitBridge, enable: MethodData): MethodData? {
        val classDescriptor = enable.descriptor.substringBefore("->")
        val classData = bridge.getClassData(classDescriptor) ?: return null
        val candidates = bridge.findMethod {
            searchInClass(listOf(classData))
            matcher { returnType = "boolean"; paramCount = 0 }
        }.filter { it.descriptor != enable.descriptor }

        val uiModeReaders = bridge.findMethod {
            searchInMethod(candidates)
            matcher { addUsingField("Landroid/content/res/Configuration;->uiMode:I") }
        }.mapTo(hashSetOf()) { it.descriptor }

        val nightConstantUsers = listOf(48, 32).flatMap { constant ->
            bridge.findMethod {
                searchInMethod(candidates)
                matcher { usingNumbers(constant) }
            }
        }.mapTo(hashSetOf()) { it.descriptor }

        val enableCallers = bridge.findMethod {
            searchInClass(listOf(classData))
            matcher {
                returnType = "boolean"
                paramCount = 0
                addInvoke(enable.descriptor)
            }
        }.mapTo(hashSetOf()) { it.descriptor }

        val scored = candidates.map { candidate ->
            var score = 0
            if (candidate.descriptor in uiModeReaders) score += 4
            if (candidate.descriptor in nightConstantUsers) score += 3
            val candidateCallers = bridge.findMethod {
                searchInClass(listOf(classData))
                matcher {
                    returnType = "boolean"
                    paramCount = 0
                    addInvoke(candidate.descriptor)
                }
            }.mapTo(hashSetOf()) { it.descriptor }
            val sharesEffectiveCaller = enableCallers.any(candidateCallers::contains)
            if (sharesEffectiveCaller) score += 4
            score += 2
            log(
                "system candidate ${candidate.descriptor}: score=$score " +
                    "uiMode=${candidate.descriptor in uiModeReaders} " +
                    "nightConstant=${candidate.descriptor in nightConstantUsers} " +
                    "pairedCaller=$sharesEffectiveCaller"
            )
            candidate to score
        }
        // A unique candidate with the night-mode constants plus same-class evidence is
        // sufficient when Configuration access has been moved into a helper method.
        return CandidateSelection.uniqueHighConfidence(scored, minimumScore = 5)
    }

    companion object {
        fun validBooleanGetter(method: java.lang.reflect.Method): Boolean =
            method.returnType == Boolean::class.javaPrimitiveType && method.parameterCount == 0
    }
}
