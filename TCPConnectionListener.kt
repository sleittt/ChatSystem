
import java.io.IOException

interface TCPConnectionListener {
    fun onConnectionReady(tcpConnection: TCPConnection)
    fun onReceiveString(tcpConnection: TCPConnection, value: String)
    fun onDisconnect(tcpConnection: TCPConnection)
    fun onException(tcpConnection: TCPConnection, e: IOException)
}