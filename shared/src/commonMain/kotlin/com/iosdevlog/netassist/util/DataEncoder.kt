package com.iosdevlog.netassist.util

/**
 * Encodes a string to ByteArray using ASCII encoding.
 * 
 * @param text The text to encode
 * @return ByteArray representation of the text
 */
fun encodeAscii(text: String): ByteArray {
    return text.encodeToByteArray()
}

/**
 * Decodes a ByteArray to string using ASCII encoding.
 * 
 * @param data The byte array to decode
 * @return String representation of the data
 */
fun decodeAscii(data: ByteArray): String {
    return data.decodeToString()
}

/**
 * Encodes a hex string to ByteArray.
 * Hex string should contain space-separated or continuous hex values.
 * Examples: "48 65 6C 6C 6F" or "48656C6C6F"
 * 
 * @param hexString The hex string to encode
 * @return ByteArray representation of the hex string
 * @throws IllegalArgumentException if the hex string is invalid
 */
fun encodeHex(hexString: String): ByteArray {
    // Remove spaces and convert to uppercase
    val cleanHex = hexString.replace(" ", "").uppercase()
    
    // Check if the string has even length
    if (cleanHex.length % 2 != 0) {
        throw IllegalArgumentException("Hex string must have even length")
    }
    
    // Check if all characters are valid hex digits
    if (!cleanHex.all { it in '0'..'9' || it in 'A'..'F' }) {
        throw IllegalArgumentException("Hex string contains invalid characters")
    }
    
    return cleanHex.chunked(2)
        .map { it.toInt(16).toByte() }
        .toByteArray()
}

/**
 * Decodes a ByteArray to space-separated hex string.
 * 
 * @param data The byte array to decode
 * @return Space-separated hex string representation
 */
fun decodeHex(data: ByteArray): String {
    return data.joinToString(" ") { byte ->
        val value = byte.toInt() and 0xFF
        val hex = value.toString(16).uppercase()
        if (hex.length == 1) "0$hex" else hex
    }
}
