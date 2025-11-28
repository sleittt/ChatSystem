package server

import java.io.*
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.CopyOnWriteArrayList

object Server {
    private const val PORT = 8189
    private val clients = CopyOnWriteArrayList<ClientHandler>()

    @JvmStatic
    fun main(args: Array<String>) {
        println("Сервер запущен...")

        try {
            ServerSocket(PORT).use { serverSocket ->
                while (clients.size < 2) {
                    val socket = serverSocket.accept()
                    println("Подключился клиент: $socket")

                    val client = ClientHandler(socket, "User${clients.size + 1}")
                    clients.add(client)
                    Thread(client).start()

                    if (clients.size == 2) {
                        broadcastMessage("СЕРВЕР: Оба пользователя подключены. Чат начался!")
                    }
                }
            }
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    fun broadcastMessage(message: String) {
        println(message)
        clients.forEach { it.sendMessage(message) }
    }

    fun removeClient(client: ClientHandler) {
        clients.remove(client)
        broadcastMessage("СЕРВЕР: ${client.clientName} покинул чат")
    }
}

class ClientHandler(
    private val socket: Socket,
    val clientName: String
) : Runnable {
    private val reader: BufferedReader
    private val writer: BufferedWriter

    init {
        reader = BufferedReader(InputStreamReader(socket.getInputStream(), "UTF-8"))
        writer = BufferedWriter(OutputStreamWriter(socket.getOutputStream(), "UTF-8"))
    }

    override fun run() {
        try {
            sendMessage("СЕРВЕР: Добро пожаловать в чат! Вы: $clientName")
            sendMessage("СЕРВЕР: Ожидаем второго пользователя...")

            var message: String?
            while (reader.readLine().also { message = it } != null) {
                val formattedMessage = "$clientName: $message"
                Server.broadcastMessage(formattedMessage)
            }
        } catch (e: IOException) {
            println("Ошибка клиента $clientName: ${e.message}")
        } finally {
            try {
                socket.close()
            } catch (e: IOException) {
                e.printStackTrace()
            }
            Server.removeClient(this)
        }
    }

    fun sendMessage(message: String) {
        try {
            writer.write(message)
            writer.newLine()
            writer.flush()
        } catch (e: IOException) {
            println("Ошибка отправки сообщения клиенту $clientName: ${e.message}")
        }
    }
}