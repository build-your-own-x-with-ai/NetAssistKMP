package com.iosdevlog.netassist.util

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/**
 * Feature: network-assistant, Property 13: HEX encoding round trip
 * Validates: Requirements 4.5, 5.5, 7.2, 8.2
 * 
 * Property: For any valid hexadecimal string, encoding it to bytes for transmission 
 * and then decoding the bytes to hex on receipt should produce an equivalent representation
 */
class HexEncodingTest {
    
    @Test
    fun testHexRoundTrip() {
        val testHexStrings = listOf(
            "48 65 6C 6C 6F",  // "Hello"
            "48656C6C6F",       // "Hello" without spaces
            "00 01 02 03 04",
            "FF FE FD FC FB",
            "A0 B1 C2 D3 E4 F5",
            "00",
            "FF",
            "01 23 45 67 89 AB CD EF"
        )
        
        for (original in testHexStrings) {
            val encoded = encodeHex(original)
            val decoded = decodeHex(encoded)
            
            // Normalize both strings for comparison (remove spaces, uppercase)
            val normalizedOriginal = original.replace(" ", "").uppercase()
            val normalizedDecoded = decoded.replace(" ", "").uppercase()
            
            assertEquals(normalizedOriginal, normalizedDecoded, 
                "Round trip failed for: '$original'")
        }
    }
    
    @Test
    fun testHexEncoding() {
        // Test "Hello" = 48 65 6C 6C 6F
        val hex = "48 65 6C 6C 6F"
        val encoded = encodeHex(hex)
        
        assertEquals(5, encoded.size)
        assertEquals(0x48.toByte(), encoded[0])
        assertEquals(0x65.toByte(), encoded[1])
        assertEquals(0x6C.toByte(), encoded[2])
        assertEquals(0x6C.toByte(), encoded[3])
        assertEquals(0x6F.toByte(), encoded[4])
    }
    
    @Test
    fun testHexEncodingWithoutSpaces() {
        val hex = "48656C6C6F"
        val encoded = encodeHex(hex)
        
        assertEquals(5, encoded.size)
        assertEquals(0x48.toByte(), encoded[0])
        assertEquals(0x6F.toByte(), encoded[4])
    }
    
    @Test
    fun testHexDecoding() {
        val data = byteArrayOf(0x48, 0x65, 0x6C, 0x6C, 0x6F)
        val decoded = decodeHex(data)
        
        assertEquals("48 65 6C 6C 6F", decoded)
    }
    
    @Test
    fun testHexDecodingWithAllValues() {
        val data = byteArrayOf(0x00, 0xFF.toByte(), 0xAB.toByte(), 0xCD.toByte())
        val decoded = decodeHex(data)
        
        assertEquals("00 FF AB CD", decoded)
    }
    
    @Test
    fun testInvalidHexString() {
        // Odd length
        assertFailsWith<IllegalArgumentException> {
            encodeHex("48 6")
        }
        
        // Invalid characters
        assertFailsWith<IllegalArgumentException> {
            encodeHex("48 GH")
        }
        
        assertFailsWith<IllegalArgumentException> {
            encodeHex("Hello")
        }
    }
    
    @Test
    fun testHexCaseInsensitive() {
        val lowercase = "48 65 6c 6c 6f"
        val uppercase = "48 65 6C 6C 6F"
        val mixed = "48 65 6C 6c 6F"
        
        val encodedLower = encodeHex(lowercase)
        val encodedUpper = encodeHex(uppercase)
        val encodedMixed = encodeHex(mixed)
        
        assertTrue(encodedLower.contentEquals(encodedUpper))
        assertTrue(encodedLower.contentEquals(encodedMixed))
    }
}
