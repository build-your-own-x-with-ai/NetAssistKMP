package com.iosdevlog.netassist.util

import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Feature: network-assistant, Property 12: ASCII encoding round trip
 * Validates: Requirements 4.4, 5.4, 7.1, 8.1
 * 
 * Property: For any ASCII text string, encoding it for transmission 
 * and then decoding it on receipt should produce the original string
 */
class AsciiEncodingTest {
    
    @Test
    fun testAsciiRoundTrip() {
        val testStrings = listOf(
            "Hello World",
            "Test123",
            "Network Assistant",
            "192.168.1.1:8080",
            "!@#$%^&*()",
            "The quick brown fox jumps over the lazy dog",
            "1234567890",
            "abcdefghijklmnopqrstuvwxyz",
            "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "",
            " ",
            "Line1\nLine2\nLine3",
            "Tab\tSeparated\tValues"
        )
        
        for (original in testStrings) {
            val encoded = encodeAscii(original)
            val decoded = decodeAscii(encoded)
            assertEquals(original, decoded, "Round trip failed for: '$original'")
        }
    }
    
    @Test
    fun testAsciiEncoding() {
        val text = "Hello"
        val encoded = encodeAscii(text)
        
        // "Hello" in ASCII: H=72, e=101, l=108, l=108, o=111
        assertEquals(5, encoded.size)
        assertEquals(72, encoded[0].toInt())
        assertEquals(101, encoded[1].toInt())
        assertEquals(108, encoded[2].toInt())
        assertEquals(108, encoded[3].toInt())
        assertEquals(111, encoded[4].toInt())
    }
    
    @Test
    fun testAsciiDecoding() {
        val data = byteArrayOf(72, 101, 108, 108, 111)
        val decoded = decodeAscii(data)
        
        assertEquals("Hello", decoded)
    }
}
