package client

import java.awt.BorderLayout
import java.awt.Color
import java.awt.event.ActionEvent
import java.awt.event.ActionListener
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.Socket
import javax.swing.*

class Client : JFrame(), ActionListener {
    companion object {
        private const val SERVER_HOST = "localhost"
        private const val SERVER_PORT = 8189
        private const val WIDTH = 500
        private const val HEIGHT = 400

        @JvmStatic
        fun main(args: Array<String>) {
            SwingUtilities.invokeLater { Client() }
        }
    }

    private val chatArea = JTextArea().apply {
        isEditable = false
        background = Color(240, 240, 240)
    }
    private val inputField = JTextField()
    private val sendButton = JButton("Отправить")

    private lateinit var writer: BufferedWriter
    private lateinit var reader: BufferedReader
    private lateinit var socket: Socket

    init {
        initializeGUI()
        connectToServer()
    }

    private fun initializeGUI() {
        title = "Локальный чат для двух пользователей"
        defaultCloseOperation = EXIT_ON_CLOSE
        setSize(WIDTH, HEIGHT)
        setLocationRelativeTo(null)

        // Панель чата
        val scrollPane = JScrollPane(chatArea)
        add(scrollPane, BorderLayout.CENTER)

        // Панель ввода
        val inputPanel = JPanel(BorderLayout())
        inputField.addActionListener(this)
        sendButton.addActionListener(this)

        inputPanel.add(inputField, BorderLayout.CENTER)
        inputPanel.add(sendButton, BorderLayout.EAST)
        add(inputPanel, BorderLayout.SOUTH)

        isVisible = true
    }

    private fun connectToServer() {
        try {
            socket = Socket(SERVER_HOST, SERVER_PORT)
            writer = BufferedWriter(OutputStreamWriter(socket.getOutputStream(), "UTF-8"))
            reader = BufferedReader(InputStreamReader(socket.getInputStream(), "UTF-8"))

            // Поток для чтения сообщений от сервера
            Thread(MessageReader()).start()

            appendToChat("Подключено к серверу...")

        } catch (e: Exception) {
            appendToChat("Ошибка подключения: ${e.message}")
        }
    }

    override fun actionPerformed(e: ActionEvent) {
        val message = inputField.text.trim()
        if (message.isNotEmpty()) {
            sendMessage(message)
            inputField.text = ""
        }
    }

    private fun sendMessage(message: String) {
        try {
            writer.write(message)
            writer.newLine()
            writer.flush()
        } catch (e: Exception) {
            appendToChat("Ошибка отправки сообщения: ${e.message}")
        }
    }

    private fun appendToChat(message: String) {
        SwingUtilities.invokeLater {
            chatArea.append("$message\n")
            chatArea.caretPosition = chatArea.document.length
        }
    }

    private inner class MessageReader : Runnable {
        override fun run() {
            try {
                var message: String?
                while (reader.readLine().also { message = it } != null) {
                    appendToChat(message!!)
                }
            } catch (e: Exception) {
                appendToChat("Соединение с сервером потеряно")
            } finally {
                try {
                    socket.close()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }
}