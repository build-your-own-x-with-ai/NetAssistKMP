package com.iosdevlog.netassist.util

import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.test.assertFalse

/**
 * Feature: network-assistant, Property 3: Valid port numbers are accepted
 * Validates: Requirements 2.2, 2.4, 2.6
 * 
 * Property: For any port number in the range 1-65535, 
 * the configuration fields should accept the port without error
 */
class PortValidationTest {
    
    @Test
    fun testValidPorts() {
        // Test boundary values
        assertTrue(isValidPort(1))
        assertTrue(isValidPort(65535))
        
        // Test common ports
        assertTrue(isValidPort(80))
        assertTrue(isValidPort(443))
        assertTrue(isValidPort(8080))
        assertTrue(isValidPort(3000))
        assertTrue(isValidPort(5432))
        
        // Test mid-range values
        assertTrue(isValidPort(1000))
        assertTrue(isValidPort(10000))
        assertTrue(isValidPort(30000))
        assertTrue(isValidPort(50000))
    }
    
    @Test
    fun testInvalidPorts() {
        // Test out of range values
        assertFalse(isValidPort(0))
        assertFalse(isValidPort(-1))
        assertFalse(isValidPort(-100))
        assertFalse(isValidPort(65536))
        assertFalse(isValidPort(70000))
        assertFalse(isValidPort(100000))
    }
    
    @Test
    fun testValidPortStrings() {
        // Test valid port strings
        assertTrue(isValidPortString("1"))
        assertTrue(isValidPortString("80"))
        assertTrue(isValidPortString("8080"))
        assertTrue(isValidPortString("65535"))
    }
    
    @Test
    fun testInvalidPortStrings() {
        // Test invalid formats
        assertFalse(isValidPortString(""))
        assertFalse(isValidPortString("   "))
        assertFalse(isValidPortString("abc"))
        assertFalse(isValidPortString("80a"))
        assertFalse(isValidPortString("a80"))
        
        // Test out of range
        assertFalse(isValidPortString("0"))
        assertFalse(isValidPortString("-1"))
        assertFalse(isValidPortString("65536"))
        assertFalse(isValidPortString("100000"))
    }
}
