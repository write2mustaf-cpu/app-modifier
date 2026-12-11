package com.webtoapp.core.appmodifier.inject

import java.nio.ByteBuffer
import java.nio.ByteOrder

data class DexClassInfo(
    val descriptor: String,
    val superDescriptor: String?,
    val accessFlags: Int,
    val declaresOnCreate: Boolean,
    val methodCount: Int
) {
    val isAbstract: Boolean get() = accessFlags and ACC_ABSTRACT != 0
    val simpleName: String
        get() = descriptor.substringAfterLast('/').removeSuffix(";").substringAfter('$')
}

private const val ACC_ABSTRACT = 0x0400
private const val HEADER_SIZE = 112

class DexClassIndex private constructor(
    val dexName: String,
    private val classes: Map<String, DexClassInfo>
) {

    fun find(descriptor: String): DexClassInfo? = classes[descriptor]

    fun all(): Collection<DexClassInfo> = classes.values

    fun superChain(descriptor: String): List<String> {
        val chain = mutableListOf<String>()
        var current = classes[descriptor]?.superDescriptor
        var guard = 0
        while (current != null && guard < 32) {
            chain += current
            current = classes[current]?.superDescriptor
            guard++
        }
        return chain
    }

    companion object {

        fun empty(dexName: String): DexClassIndex = DexClassIndex(dexName, emptyMap())

        fun parse(dexName: String, bytes: ByteArray): DexClassIndex {
            val buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
            if (buffer.capacity() < HEADER_SIZE) return empty(dexName)
            if (buffer.get(0) != 0x64.toByte() || buffer.get(1) != 0x65.toByte() ||
                buffer.get(2) != 0x78.toByte() || buffer.get(3) != 0x0A.toByte()
            ) {
                return empty(dexName)
            }

            val stringCount = buffer.getInt(56)
            val stringOff = buffer.getInt(60)
            val typeCount = buffer.getInt(64)
            val typeOff = buffer.getInt(68)
            val methodCount = buffer.getInt(88)
            val methodOff = buffer.getInt(92)
            val classCount = buffer.getInt(96)
            val classOff = buffer.getInt(100)

            if (stringCount < 0 || typeCount < 0 || classCount < 0 || methodCount < 0) return empty(dexName)
            if (stringOff < 0 || typeOff < 0 || classOff < 0) return empty(dexName)

            val strings = arrayOfNulls<String>(stringCount)
            fun stringAt(index: Int): String? {
                if (index < 0 || index >= stringCount) return null
                strings[index]?.let { return it }
                val dataOff = try {
                    buffer.getInt(stringOff + index * 4)
                } catch (error: IndexOutOfBoundsException) {
                    return null
                }
                val value = try {
                    readMutf8(buffer, dataOff)
                } catch (error: Exception) {
                    null
                }
                strings[index] = value
                return value
            }

            fun typeAt(index: Int): String? {
                if (index < 0 || index >= typeCount) return null
                val stringIndex = buffer.getInt(typeOff + index * 4)
                return stringAt(stringIndex)
            }

            val classData = HashMap<String, DexClassInfo>(classCount)
            for (i in 0 until classCount) {
                val base = classOff + i * 32
                if (base + 32 > buffer.capacity()) break
                val classIdx = buffer.getInt(base)
                val accessFlags = buffer.getInt(base + 4)
                val superIdx = buffer.getInt(base + 8)
                val classDataOff = buffer.getInt(base + 24)

                val descriptor = typeAt(classIdx) ?: continue
                val superDescriptor = if (superIdx == -1) null else typeAt(superIdx)

                var hasOnCreate = false
                var methods = 0
                if (classDataOff > 0 && classDataOff < buffer.capacity()) {
                    var cursor = classDataOff
                    val staticFields = readUleb(buffer, cursor).also { cursor = it.next }
                    val instanceFields = readUleb(buffer, cursor).also { cursor = it.next }
                    val directMethods = readUleb(buffer, cursor).also { cursor = it.next }
                    val virtualMethods = readUleb(buffer, cursor).also { cursor = it.next }

                    repeat(staticFields.value + instanceFields.value) {
                        val step = readUleb(buffer, cursor)
                        cursor = readUleb(buffer, step.next).next
                    }

                    fun readMethods(count: Int) {
                        var methodIndex = 0
                        repeat(count) {
                            val diff = readUleb(buffer, cursor)
                            methodIndex += diff.value
                            val accessStep = readUleb(buffer, diff.next)
                            cursor = readUleb(buffer, accessStep.next).next
                            methods++
                            if (methodIndex in 0 until methodCount) {
                                val nameIdx = buffer.getInt(methodOff + methodIndex * 8 + 4)
                                if (stringAt(nameIdx) == "onCreate") hasOnCreate = true
                            }
                        }
                    }

                    readMethods(directMethods.value)
                    readMethods(virtualMethods.value)
                }

                classData[descriptor] = DexClassInfo(
                    descriptor = descriptor,
                    superDescriptor = superDescriptor,
                    accessFlags = accessFlags,
                    declaresOnCreate = hasOnCreate,
                    methodCount = methods
                )
            }
            return DexClassIndex(dexName, classData)
        }

        private class Uleb(val value: Int, val next: Int)

        private fun readUleb(buffer: ByteBuffer, start: Int): Uleb {
            var result = 0
            var shift = 0
            var cursor = start
            while (true) {
                if (cursor >= buffer.capacity() || shift > 28) return Uleb(result, cursor + 1)
                val byte = buffer.get(cursor).toInt() and 0xFF
                result = result or ((byte and 0x7F) shl shift)
                cursor++
                if (byte and 0x80 == 0) break
                shift += 7
            }
            return Uleb(result, cursor)
        }

        private fun readMutf8(buffer: ByteBuffer, start: Int): String {
            var cursor = start
            val first = readUleb(buffer, start)
            cursor = first.next
            val builder = StringBuilder(first.value.coerceAtMost(4096))
            while (cursor < buffer.capacity()) {
                val byte = buffer.get(cursor).toInt() and 0xFF
                when {
                    byte == 0 -> break
                    byte < 0x80 -> {
                        builder.append(byte.toChar())
                        cursor++
                    }
                    byte and 0xE0 == 0xC0 -> {
                        if (cursor + 1 >= buffer.capacity()) break
                        val next = buffer.get(cursor + 1).toInt() and 0xFF
                        builder.append((((byte and 0x1F) shl 6) or (next and 0x3F)).toChar())
                        cursor += 2
                    }
                    else -> {
                        if (cursor + 2 >= buffer.capacity()) break
                        val b2 = buffer.get(cursor + 1).toInt() and 0xFF
                        val b3 = buffer.get(cursor + 2).toInt() and 0xFF
                        builder.append(
                            (((byte and 0x0F) shl 12) or ((b2 and 0x3F) shl 6) or (b3 and 0x3F)).toChar()
                        )
                        cursor += 3
                    }
                }
            }
            return builder.toString()
        }
    }
}
