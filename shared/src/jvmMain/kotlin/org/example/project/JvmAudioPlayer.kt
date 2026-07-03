package org.example.project

import javazoom.jl.player.Player
import java.io.ByteArrayInputStream

/**
 * Simple MP3 audio player for the JVM / Desktop target.
 *
 * Uses the JLayer library (`javazoom.jl.player.Player`) to decode and
 * play MP3 byte data on a dedicated daemon thread so the UI stays
 * responsive.
 *
 * Usage:
 * ```
 * val player = JvmAudioPlayer()
 * player.play(mp3Bytes)   // starts playback on a background thread
 * player.stop()           // stops the current playback
 * ```
 */
class JvmAudioPlayer {

    @Volatile
    private var currentTask: PlaybackTask? = null

    @Volatile
    var isPlaying: Boolean = false
        private set

    private inner class PlaybackTask(val mp3Bytes: ByteArray, val loop: Boolean) {
        @Volatile var player: Player? = null
        var stopped = false
        var thread: Thread? = null

        fun stop() {
            synchronized(this) {
                stopped = true
                try {
                    player?.close()
                } catch (e: Exception) {}
            }
            thread?.interrupt()
        }

        fun start() {
            thread = Thread {
                try {
                    do {
                        synchronized(this) {
                            if (stopped) return@Thread
                        }
                        
                        val inputStream = ByteArrayInputStream(mp3Bytes)
                        val newPlayer = Player(inputStream)
                        
                        synchronized(this) {
                            if (stopped) {
                                newPlayer.close()
                                return@Thread
                            }
                            player = newPlayer
                        }
                        
                        isPlaying = true
                        newPlayer.play()
                        
                    } while (loop && !stopped && !Thread.currentThread().isInterrupted)
                } catch (_: Exception) {
                } finally {
                    synchronized(this@JvmAudioPlayer) {
                        if (currentTask == this) {
                            isPlaying = false
                            currentTask = null
                        }
                    }
                    synchronized(this) {
                        player = null
                    }
                }
            }.apply {
                isDaemon = true
                name = "MukoAudioPlayer"
                start()
            }
        }
    }

    @Synchronized
    fun play(mp3Bytes: ByteArray, loop: Boolean = false) {
        stop() // ensure only one track plays at a time
        
        val task = PlaybackTask(mp3Bytes, loop)
        currentTask = task
        task.start()
    }

    @Synchronized
    fun stop() {
        currentTask?.stop()
        currentTask = null
        isPlaying = false
    }
}
