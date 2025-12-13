package com.iosdevlog.netassist.util

import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.test.assertFalse

/**
 * Feature: network-assistant, Property 2: Valid IP addresses are accepted
 * Validates: Requirements 2.1, 2.3, 2.5
 * 
 * Property: For any valid IP address string (IPv4 format), 
 * the configuration fields should accept the address without error
 */
class IpValidationTest {
    
    @Test
    fun testValidIpAddresses() {
        // Test standard valid IP addresses
        assertTrue(isValidIpAddress("192.168.1.1"))
        assertTrue(isValidIpAddress("10.0.0.1"))
        assertTrue(isValidIpAddress("172.16.0.1"))
        assertTrue(isValidIpAddress("8.8.8.8"))
        
        // Test boundary values
        assertTrue(isValidIpAddress("0.0.0.0"))
        assertTrue(isValidIpAddress("255.255.255.255"))
        assertTrue(isValidIpAddress("127.0.0.1"))
        
        // Test each octet at boundaries
        assertTrue(isValidIpAddress("0.0.0.1"))
        assertTrue(isValidIpAddress("255.0.0.0"))
        assertTrue(isValidIpAddress("0.255.0.0"))
        assertTrue(isValidIpAddress("0.0.255.0"))
        assertTrue(isValidIpAddress("0.0.0.255"))
    }
    
    @Test
    fun testInvalidIpAddresses() {
        // Test invalid formats
        assertFalse(isValidIpAddress(""))
        assertFalse(isValidIpAddress("   "))
        assertFalse(isValidIpAddress("192.168.1"))
        assertFalse(isValidIpAddress("192.168.1.1.1"))
        assertFalse(isValidIpAddress("192.168.1."))
        assertFalse(isValidIpAddress(".192.168.1.1"))
        
        // Test out of range values
        assertFalse(isValidIpAddress("256.1.1.1"))
        assertFalse(isValidIpAddress("1.256.1.1"))
        assertFalse(isValidIpAddress("1.1.256.1"))
        assertFalse(isValidIpAddress("1.1.1.256"))
        assertFalse(isValidIpAddress("300.300.300.300"))
        assertFalse(isValidIpAddress("-1.0.0.0"))
        
        // Test non-numeric values
        assertFalse(isValidIpAddress("abc.def.ghi.jkl"))
        assertFalse(isValidIpAddress("192.168.a.1"))
        assertFalse(isValidIpAddress("192.168.1.1a"))
    }
}
