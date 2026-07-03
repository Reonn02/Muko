package org.example.project

/**
 * Cross-platform audio player wrapper.
 */
expect class AudioPlayer() {
    fun play(bytes: ByteArray, loop: Boolean = false)
    fun stop()
}
