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
    
    actual fun bind(address: String, port: Int) {
        socket = DatagramSocket(port, InetAddress.getByName(address))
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
        
        while (!socket.isClosed) {
            val buffer = ByteArray(65536)
            val packet = DatagramPacket(buffer, buffer.size)
            
            withContext(Dispatchers.IO) {
                socket.receive(packet)
            }
            
            val data = packet.data.copyOfRange(0, packet.length)
            val sourceAddress = SocketAddress(
                packet.address.hostAddress ?: "",
                packet.port
            )
            
            emit(Pair(data, sourceAddress))
        }
    }
    
    actual fun close() {
        socket?.close()
        socket = null
    }
}
