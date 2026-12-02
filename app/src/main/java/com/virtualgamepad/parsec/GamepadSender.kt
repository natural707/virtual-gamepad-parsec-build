package com.virtualgamepad.parsec

import android.util.Log
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import kotlin.concurrent.thread

/**
 * Sends the controller state to the PC receiver over UDP at ~60 Hz.
 * A dedicated daemon thread keeps the UI thread completely free.
 */
class GamepadSender(private val state: GamepadState) {

    companion object {
        private const val TAG = "GamepadSender"
        const val DEFAULT_HOST = "192.168.0.10"
        const val DEFAULT_PORT = 4567
        private const val FRAME_MS = 16L
    }

    @Volatile private var running = false
    @Volatile private var address: InetAddress? = null
    @Volatile private var port: Int = DEFAULT_PORT
    private var worker: Thread? = null

    fun configure(host: String, port: Int) {
        this.port = port
        address = try {
            InetAddress.getByName(host.trim())
        } catch (e: Exception) {
            Log.w(TAG, "Endereco invalido: $host", e)
            null
        }
    }

    fun start() {
        if (running) return
        running = true
        worker = thread(isDaemon = true, name = "gamepad-sender") {
            val socket = try {
                DatagramSocket()
            } catch (e: Exception) {
                Log.e(TAG, "Falha ao abrir socket UDP", e)
                running = false
                return@thread
            }

            var sequence = 0
            try {
                while (running) {
                    val target = address
                    if (target != null) {
                        val payload = state.toPacket(sequence++).toByteArray(Charsets.US_ASCII)
                        try {
                            socket.send(DatagramPacket(payload, payload.size, target, port))
                        } catch (e: Exception) {
                            Log.w(TAG, "Falha ao enviar pacote", e)
                        }
                    }
                    try {
                        Thread.sleep(FRAME_MS)
                    } catch (e: InterruptedException) {
                        break
                    }
                }
            } finally {
                socket.close()
            }
        }
    }

    fun stop() {
        running = false
        worker?.interrupt()
        worker = null
        state.reset()
    }

    fun isRunning(): Boolean = running
}