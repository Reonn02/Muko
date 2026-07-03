package org.example.project

actual class AudioPlayer actual constructor() {
    private val player = JvmAudioPlayer()

    actual fun play(bytes: ByteArray, loop: Boolean) {
        player.play(bytes, loop)
    }

    actual fun stop() {
        player.stop()
    }
}
