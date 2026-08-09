package io.github.byemaxx.tbdark.resolver

import java.lang.reflect.Method

object MethodDescriptor {
    private val pattern = Regex(
        "^L[^;]+;->[A-Za-z_$<>][A-Za-z0-9_$<>]*\\([^)]*\\)(?:[VZBCSIJFD]|L[^;]+;|\\[.+)$"
    )

    fun isSyntacticallyValid(descriptor: String): Boolean = pattern.matches(descriptor)

    fun of(method: Method): String = buildString {
        append(typeDescriptor(method.declaringClass))
        append("->")
        append(method.name)
        append('(')
        method.parameterTypes.forEach { append(typeDescriptor(it)) }
        append(')')
        append(typeDescriptor(method.returnType))
    }

    fun restore(descriptor: String, classLoader: ClassLoader): Method? = runCatching {
        require(isSyntacticallyValid(descriptor))
        val arrow = descriptor.indexOf("->")
        val open = descriptor.indexOf('(', arrow)
        val close = descriptor.indexOf(')', open)
        val className = descriptor.substring(1, arrow - 1).replace('/', '.')
        val name = descriptor.substring(arrow + 2, open)
        val parameters = parseTypes(descriptor.substring(open + 1, close), classLoader)
        Class.forName(className, false, classLoader).getDeclaredMethod(name, *parameters.toTypedArray())
    }.getOrNull()

    private fun parseTypes(value: String, loader: ClassLoader): List<Class<*>> {
        val result = mutableListOf<Class<*>>()
        var index = 0
        while (index < value.length) {
            val start = index
            while (value[index] == '[') index++
            if (value[index] == 'L') index = value.indexOf(';', index) + 1 else index++
            result += classForDescriptor(value.substring(start, index), loader)
        }
        return result
    }

    private fun classForDescriptor(value: String, loader: ClassLoader): Class<*> = when (value) {
        "Z" -> Boolean::class.javaPrimitiveType!!
        "B" -> Byte::class.javaPrimitiveType!!
        "C" -> Char::class.javaPrimitiveType!!
        "S" -> Short::class.javaPrimitiveType!!
        "I" -> Int::class.javaPrimitiveType!!
        "J" -> Long::class.javaPrimitiveType!!
        "F" -> Float::class.javaPrimitiveType!!
        "D" -> Double::class.javaPrimitiveType!!
        else -> Class.forName(if (value[0] == 'L') value.substring(1, value.length - 1).replace('/', '.') else value.replace('/', '.'), false, loader)
    }

    private fun typeDescriptor(type: Class<*>): String = when {
        type.isArray -> type.name.replace('.', '/')
        type.isPrimitive -> when (type) {
            Void.TYPE -> "V"; Boolean::class.javaPrimitiveType -> "Z"; Byte::class.javaPrimitiveType -> "B"
            Char::class.javaPrimitiveType -> "C"; Short::class.javaPrimitiveType -> "S"; Int::class.javaPrimitiveType -> "I"
            Long::class.javaPrimitiveType -> "J"; Float::class.javaPrimitiveType -> "F"; Double::class.javaPrimitiveType -> "D"
            else -> error("Unknown primitive")
        }
        else -> "L${type.name.replace('.', '/')};"
    }
}
