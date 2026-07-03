package org.example.project

import androidx.compose.runtime.*

class GlobalTimerState {
    var isActive by mutableStateOf(false)
    var isRunning by mutableStateOf(false)
    var isFinished by mutableStateOf(false)
    var totalSeconds by mutableIntStateOf(0)
    var remainingSeconds by mutableIntStateOf(0)
    var musicName by mutableStateOf("")
    var animationName by mutableStateOf("")

    fun start(totalSecs: Int, music: String, anim: String) {
        totalSeconds = totalSecs
        remainingSeconds = totalSecs
        musicName = music
        animationName = anim
        isFinished = false
        isRunning = true
        isActive = true
    }

    fun pause() {
        isRunning = false
    }

    fun resume() {
        if (!isFinished) {
            isRunning = true
        }
    }
    
    fun toggle() {
        if (isRunning) pause() else resume()
    }

    fun stop() {
        isRunning = false
        isActive = false
        isFinished = false
        musicName = ""
        animationName = ""
    }
    
    fun finish() {
        isFinished = true
        isRunning = false
    }
}
