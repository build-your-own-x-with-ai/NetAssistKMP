package com.iosdevlog.netassist.util

/**
 * Validates an IPv4 address string.
 * 
 * @param address The IP address string to validate
 * @return true if the address is a valid IPv4 address, false otherwise
 */
fun isValidIpAddress(address: String): Boolean {
    if (address.isBlank()) return false
    
    val parts = address.split(".")
    if (parts.size != 4) return false
    
    return parts.all { part ->
        part.toIntOrNull()?.let { it in 0..255 } ?: false
    }
}

/**
 * Validates a port number.
 * 
 * @param port The port number to validate
 * @return true if the port is in the valid range (1-65535), false otherwise
 */
fun isValidPort(port: Int): Boolean {
    return port in 1..65535
}

/**
 * Validates a port number from a string.
 * 
 * @param portString The port number string to validate
 * @return true if the port string represents a valid port number, false otherwise
 */
fun isValidPortString(portString: String): Boolean {
    val port = portString.toIntOrNull() ?: return false
    return isValidPort(port)
}
