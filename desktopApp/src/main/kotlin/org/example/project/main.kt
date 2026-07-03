package org.example.project

import androidx.compose.runtime.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.window.WindowDraggableArea

fun main() = application {
    val appState = remember { AppState() }
    val globalTimerState = remember { GlobalTimerState() }
    var pipReturnTrigger by remember { mutableStateOf(0) }
    var isMainWindowFocused by remember { mutableStateOf(true) }

    val mainWindowState = rememberWindowState(
        size = DpSize(800.dp, 600.dp)
    )

    // ── Notes window state ──
    var showNotesWindow by remember { mutableStateOf(false) }
    val notesWindowState = rememberWindowState(
        size = DpSize(550.dp, 450.dp)
    )

    // ── Main Window ──
    Window(
        onCloseRequest = ::exitApplication,
        title = "Muko - Desktop Timer",
        icon = painterResource("kadal_splash2_square.png"),
        state = mainWindowState,
        resizable = false
    ) {
        CompositionLocalProvider(LocalAppState provides appState) {
            val windowInfo = androidx.compose.ui.platform.LocalWindowInfo.current
            LaunchedEffect(windowInfo.isWindowFocused) {
                isMainWindowFocused = windowInfo.isWindowFocused
            }
            App(
                onOpenNotesWindow = { showNotesWindow = true },
                globalTimerState = globalTimerState,
                pipReturnTrigger = pipReturnTrigger
            )
        }
    }

    // ── Notes Window (separate) ──
    if (showNotesWindow) {
        var notesFileName by remember { mutableStateOf("Untitled.txt") }

        Window(
            onCloseRequest = { showNotesWindow = false },
            title = "$notesFileName - Muko Notes",
            icon = painterResource("kadal_splash2_square.png"),
            state = notesWindowState,
            resizable = true
        ) {
            CompositionLocalProvider(LocalAppState provides appState) {
                MukoTheme(darkTheme = appState.isDarkMode) {
                    NotesScreen(
                        lang = appState.language,
                        onClose = { showNotesWindow = false },
                        onFileNameChanged = { notesFileName = it }
                    )
                }
            }
        }
    }

    // ── PiP Floating Window ──
    if (!isMainWindowFocused && globalTimerState.isActive) {
        val pipWindowState = rememberWindowState(
            size = DpSize(150.dp, 60.dp)
        )
        Window(
            onCloseRequest = { /* PiP cannot be closed explicitly this way */ },
            state = pipWindowState,
            transparent = true,
            undecorated = true,
            alwaysOnTop = true,
            resizable = false
        ) {
            WindowDraggableArea {
                CompositionLocalProvider(LocalAppState provides appState) {
                    MukoTheme(darkTheme = appState.isDarkMode) {
                        FloatingMusicController(
                            timerState = globalTimerState,
                            onNavigateToTimer = {
                                pipReturnTrigger++
                                mainWindowState.isMinimized = false
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}