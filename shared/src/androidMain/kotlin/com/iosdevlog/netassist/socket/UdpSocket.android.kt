package com.iosdevlog.netassist.socket

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress

actual class UdpSocket {
    private var socket: DatagramSocket? = null
    @Volatile
    private var isClosed = false
    
    actual fun bind(address: String, port: Int) {
        isClosed = false
        socket = DatagramSocket(port, InetAddress.getByName(address)).apply {
            soTimeout = 1000 // Set 1 second timeout for receive operations
        }
    }
    
    actual fun send(data: ByteArray, address: String, port: Int) {
        val socket = this.socket ?: throw IllegalStateException("Socket not bound")
        val packet = DatagramPacket(
            data,
            data.size,
            InetAddress.getByName(address),
            port
        )
        socket.send(packet)
    }
    
    actual fun receive(): Flow<Pair<ByteArray, SocketAddress>> = flow {
        val socket = this@UdpSocket.socket ?: throw IllegalStateException("Socket not bound")
        
        while (!isClosed && !socket.isClosed) {
            val buffer = ByteArray(65536)
            val packet = DatagramPacket(buffer, buffer.size)
            
            try {
                withContext(Dispatchers.IO) {
                    socket.receive(packet)
                }
                
                val data = packet.data.copyOfRange(0, packet.length)
                val sourceAddress = SocketAddress(
                    packet.address.hostAddress ?: "",
                    packet.port
                )
                
                emit(Pair(data, sourceAddress))
            } catch (e: java.net.SocketTimeoutException) {
                // Timeout is expected, continue loop to check isClosed flag
                continue
            } catch (e: java.net.SocketException) {
                // Socket closed, exit loop
                break
            }
        }
    }
    
    actual fun close() {
        isClosed = true
        socket?.close()
        socket = null
    }
}
