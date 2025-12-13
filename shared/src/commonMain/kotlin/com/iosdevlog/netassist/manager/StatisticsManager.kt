package com.iosdevlog.netassist.manager

import com.iosdevlog.netassist.model.NetworkStatistics

class StatisticsManager {
    private var _statistics = NetworkStatistics()
    val statistics: NetworkStatistics get() = _statistics
    
    /**
     * Increments the RX (received) byte counter.
     */
    fun incrementRxBytes(bytes: Int) {
        _statistics = _statistics.copy(rxBytes = _statistics.rxBytes + bytes)
    }
    
    /**
     * Increments the TX (transmitted) byte counter.
     */
    fun incrementTxBytes(bytes: Int) {
        _statistics = _statistics.copy(txBytes = _statistics.txBytes + bytes)
    }
    
    /**
     * Resets both RX and TX counters to zero.
     */
    fun reset() {
        _statistics = NetworkStatistics(rxBytes = 0, txBytes = 0)
    }
    
    /**
     * Gets the current RX byte count.
     */
    fun getRxBytes(): Long = _statistics.rxBytes
    
    /**
     * Gets the current TX byte count.
     */
    fun getTxBytes(): Long = _statistics.txBytes
}
