package com.example.myapplication

import java.util.Arrays

/**
 * A wrapper around a CharArray that can be cleared from memory.
 */
class SecureString(private var chars: CharArray?) {

    val length: Int
        get() = chars?.size ?: 0

    fun clear() {
        chars?.let {
            Arrays.fill(it, '\u0000')
        }
        chars = null
    }

    /**
     * Use the underlying characters. Be sure to clear any copies made.
     */
    fun <T> use(block: (CharArray) -> T): T {
        val currentChars = chars ?: throw IllegalStateException("SecureString already cleared")
        return block(currentChars)
    }

    /**
     * Compares this SecureString to a String.
     * Note: This is primarily for comparison with constants like BuildConfig.
     */
    fun contentEquals(other: String): Boolean {
        val currentChars = chars ?: return false
        if (currentChars.size != other.length) return false
        for (i in currentChars.indices) {
            if (currentChars[i] != other[i]) return false
        }
        return true
    }

    override fun toString(): String = "********"

    companion object {
        fun fromString(s: String): SecureString {
            return SecureString(s.toCharArray())
        }
    }
}
