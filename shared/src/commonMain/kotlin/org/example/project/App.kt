package org.example.project

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp

/**
 * Main App composable that manages navigation between screens.
 */
@Composable
fun App(
    onOpenNotesWindow: () -> Unit = {},
    globalTimerState: GlobalTimerState = remember { GlobalTimerState() },
    pipReturnTrigger: Int = 0
) {
    val appState = LocalAppState.current

    MukoTheme(darkTheme = appState.isDarkMode) {
            LaunchedEffect(Unit) {
                extractBundledFilesIfNeeded()
            }
            var currentScreen by remember { mutableStateOf(Screen.SPLASH) }
            val audioPlayer = remember { AudioPlayer() }
            
            LaunchedEffect(pipReturnTrigger) {
                if (pipReturnTrigger > 0 && currentScreen != Screen.SPLASH) {
                    currentScreen = Screen.TIMER_PLAY
                }
            }
            
            // --- GLOBAL TIMER ENGINE ---
            LaunchedEffect(globalTimerState.isRunning, globalTimerState.isFinished) {
                if (globalTimerState.isRunning && !globalTimerState.isFinished) {
                    while (globalTimerState.remainingSeconds > 0 && globalTimerState.isRunning) {
                        kotlinx.coroutines.delay(1000L)
                        if (globalTimerState.isRunning) {
                            globalTimerState.remainingSeconds--
                        }
                    }
                    if (globalTimerState.remainingSeconds == 0) {
                        globalTimerState.finish()
                    }
                }
            }

            // --- GLOBAL AUDIO ENGINE ---
            var musicBytes by remember(globalTimerState.musicName) { mutableStateOf<ByteArray?>(null) }
            LaunchedEffect(globalTimerState.musicName) {
                if (globalTimerState.musicName.isNotEmpty()) {
                    musicBytes = readBytesFromUploads("${globalTimerState.musicName}.mp3", isAudio = true)
                } else {
                    musicBytes = null
                }
            }

            LaunchedEffect(globalTimerState.isRunning, globalTimerState.isFinished, musicBytes, globalTimerState.isActive) {
                if (globalTimerState.isActive && musicBytes != null) {
                    if (globalTimerState.isRunning && !globalTimerState.isFinished) {
                        audioPlayer.play(musicBytes!!, loop = true)
                    } else {
                        audioPlayer.stop()
                    }
                } else {
                    audioPlayer.stop()
                }
            }
            
            Box(modifier = Modifier.fillMaxSize()) {

            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    when {
                        // Splash -> MainMenu: fade
                        targetState == Screen.MAIN_MENU && initialState == Screen.SPLASH -> {
                            fadeIn(animationSpec = tween(600)) togetherWith
                                    fadeOut(animationSpec = tween(600))
                        }
                        // Going deeper: slide left
                        targetState.ordinal > initialState.ordinal -> {
                            slideInHorizontally(
                                initialOffsetX = { fullWidth -> fullWidth },
                                animationSpec = tween(350)
                            ) + fadeIn(tween(350)) togetherWith
                                    slideOutHorizontally(
                                        targetOffsetX = { fullWidth -> -fullWidth },
                                        animationSpec = tween(350)
                                    ) + fadeOut(tween(350))
                        }
                        // Going back: slide right
                        else -> {
                            slideInHorizontally(
                                initialOffsetX = { fullWidth -> -fullWidth },
                                animationSpec = tween(350)
                            ) + fadeIn(tween(350)) togetherWith
                                    slideOutHorizontally(
                                        targetOffsetX = { fullWidth -> fullWidth },
                                        animationSpec = tween(350)
                                    ) + fadeOut(tween(350))
                        }
                    }
                },
                modifier = Modifier.fillMaxSize()
            ) { screen ->
                when (screen) {
                    Screen.SPLASH -> {
                        SplashScreen(
                            onNavigateToMainMenu = {
                                currentScreen = Screen.MAIN_MENU
                            }
                        )
                    }

                    Screen.MAIN_MENU -> {
                        MainMenuScreen(
                            appState = appState,
                            onNavigateToTimer = {
                                if (globalTimerState.isActive) {
                                    currentScreen = Screen.TIMER_PLAY
                                } else {
                                    currentScreen = Screen.TIMER_SETUP
                                }
                            },
                            onNavigateToCredit = {
                                currentScreen = Screen.CREDIT
                            },
                            onNavigateToNotes = onOpenNotesWindow
                        )
                    }

                    Screen.TIMER_SETUP -> {
                        TimerSetupScreen(
                            isTimerActive = globalTimerState.isActive,
                            onBack = {
                                currentScreen = Screen.MAIN_MENU
                            },
                            onStartTimer = { hours, minutes, seconds, musicName, animName ->
                                val totalSecs = hours * 3600 + minutes * 60 + seconds
                                globalTimerState.start(totalSecs, musicName, animName)
                                currentScreen = Screen.TIMER_PLAY
                            },
                            onNavigateToTimer = {
                                currentScreen = Screen.TIMER_PLAY
                            },
                            onNavigateToFiles = {
                                currentScreen = Screen.YOUR_FILES
                            }
                        )
                    }

                    Screen.TIMER_PLAY -> {
                        TimerPlayScreen(
                            timerState = globalTimerState,
                            onBack = {
                                currentScreen = Screen.MAIN_MENU
                            },
                            onStop = {
                                currentScreen = Screen.TIMER_SETUP
                            },
                            onTimerFinished = {
                                currentScreen = Screen.TIMER_SETUP
                            }
                        )
                    }

                    Screen.CREDIT -> {
                        CreditScreen(
                            onBack = {
                                currentScreen = Screen.MAIN_MENU
                            }
                        )
                    }

                    Screen.YOUR_FILES -> {
                        YourFilesScreen(
                            onBack = {
                                currentScreen = Screen.TIMER_SETUP
                            }
                        )
                    }
                }
            }

            // --- FLOATING MUSIC CONTROLLER ---
            if (globalTimerState.isActive && currentScreen != Screen.TIMER_PLAY) {
                FloatingMusicController(
                    timerState = globalTimerState,
                    onNavigateToTimer = {
                        currentScreen = Screen.TIMER_PLAY
                    },
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 24.dp)
                )
            }
        }
    }
}