
import kotlinx.coroutines.*
import java.io.IOException
import java.net.Socket
import java.nio.charset.StandardCharsets

class TCPConnection(
    private val listener: TCPConnectionListener,
    socket: Socket
) {
    private val socket = socket
    private val reader = socket.getInputStream().bufferedReader(StandardCharsets.UTF_8)
    private val writer = socket.getOutputStream().bufferedWriter(StandardCharsets.UTF_8)

    private val job = Job()
    private val scope = CoroutineScope(Dispatchers.IO + job)

    init {
        scope.launch {
            try {
                listener.onConnectionReady(this@TCPConnection)
                while (isActive && !socket.isClosed) {
                    val message = reader.readLine() ?: break
                    withContext(Dispatchers.Main) {
                        listener.onReceiveString(this@TCPConnection, message)
                    }
                }
            } catch (e: IOException) {
                withContext(Dispatchers.Main) {
                    listener.onException(this@TCPConnection, e)
                }
            } finally {
                withContext(Dispatchers.Main) {
                    disconnect()
                }
            }
        }
    }

    constructor(listener: TCPConnectionListener, ip: String, port: Int) : this(listener, Socket(ip, port))

    fun sendString(value: String) {
        try {
            scope.launch(Dispatchers.IO) {
                try {
                    writer.write("$value\n")
                    writer.flush()
                } catch (e: IOException) {
                    withContext(Dispatchers.Main) {
                        listener.onException(this@TCPConnection, e)
                    }
                    disconnect()
                }
            }
        } catch (e: Exception) {
            listener.onException(this, e as IOException)
        }
    }

    fun disconnect() {
        job.cancel()
        try {
            if (!socket.isClosed) {
                socket.close()
            }
        } catch (e: IOException) {
            listener.onException(this, e)
        }
    }

    override fun toString() = "TCPConnection: ${socket.inetAddress}:${socket.port}"
}