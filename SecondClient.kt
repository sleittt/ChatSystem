package client

import javax.swing.SwingUtilities

object SecondClient {
    @JvmStatic
    fun main(args: Array<String>) {
        SwingUtilities.invokeLater { Client() }
    }
}