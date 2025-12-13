package com.iosdevlog.netassist.model

data class ReceivedData(
    val data: ByteArray,
    val sourceAddress: String,
    val sourcePort: Int
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || this::class != other::class) return false

        other as ReceivedData

        if (!data.contentEquals(other.data)) return false
        if (sourceAddress != other.sourceAddress) return false
        if (sourcePort != other.sourcePort) return false

        return true
    }

    override fun hashCode(): Int {
        var result = data.contentHashCode()
        result = 31 * result + sourceAddress.hashCode()
        result = 31 * result + sourcePort
        return result
    }
}
