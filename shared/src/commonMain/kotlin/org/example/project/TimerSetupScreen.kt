package org.example.project

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.border
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import org.jetbrains.compose.resources.painterResource
import org.example.project.MukoTheme
import muko.shared.generated.resources.*

/**
 * Timer setup screen where the user picks duration, music track,
 * and animation before starting the countdown.
 */
@Composable
fun TimerSetupScreen(
    isTimerActive: Boolean,
    onBack: () -> Unit,
    onStartTimer: (hours: Int, minutes: Int, seconds: Int, musicName: String, animName: String) -> Unit,
    onNavigateToTimer: () -> Unit,
    onNavigateToFiles: () -> Unit = {}
) {
    val appState = LocalAppState.current
    val lang = appState.language

    // Timer values (default 1 hour)
    var hours by remember { mutableStateOf(1) }
    var minutes by remember { mutableStateOf(0) }
    var seconds by remember { mutableStateOf(0) }

    // Selection indices
    var selectedMusicIndex by remember { mutableStateOf(0) }
    var selectedAnimationIndex by remember { mutableStateOf(0) }

    // Edit dialog visibility
    var showEditDialog by remember { mutableStateOf(false) }

    val isStartEnabled = if (isTimerActive) true else (hours > 0 || minutes > 0 || seconds > 0)

    // Formatted timer string
    val timerText = String.format("%02d:%02d:%02d", hours, minutes, seconds)

    // Dynamic Lists
    var musicTracks by remember { mutableStateOf<List<String>>(emptyList()) }
    var animationNames by remember { mutableStateOf<List<String>>(emptyList()) }

    LaunchedEffect(Unit) {
        musicTracks = listUploadedFiles(isAudio = true).map { it.substringBeforeLast(".") }
        animationNames = listUploadedFiles(isAudio = false).map { it.substringBeforeLast(".") }
    }

    TexturedBackground {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // ── Top bar ──────────────────────────────────────────────
            TopBar(onBack = onBack, lang = lang, onUploadClick = onNavigateToFiles)

            // ── Main content ─────────────────────────────────────────
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Music selection row
                MusicSelector(
                    selectedIndex = selectedMusicIndex,
                    musicTracks = musicTracks,
                    onPrevious = {
                        if (musicTracks.isNotEmpty()) {
                            selectedMusicIndex =
                                if (selectedMusicIndex > 0) selectedMusicIndex - 1
                                else musicTracks.lastIndex
                        }
                    },
                    onNext = {
                        if (musicTracks.isNotEmpty()) {
                            selectedMusicIndex =
                                if (selectedMusicIndex < musicTracks.lastIndex) selectedMusicIndex + 1
                                else 0
                        }
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Animation selection row
                AnimationSelector(
                    selectedIndex = selectedAnimationIndex,
                    animationNames = animationNames,
                    onPrevious = {
                        if (animationNames.isNotEmpty()) {
                            selectedAnimationIndex =
                                if (selectedAnimationIndex > 0) selectedAnimationIndex - 1
                                else animationNames.lastIndex
                        }
                    },
                    onNext = {
                        if (animationNames.isNotEmpty()) {
                            selectedAnimationIndex =
                                if (selectedAnimationIndex < animationNames.lastIndex) selectedAnimationIndex + 1
                                else 0
                        }
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Timer display
                Text(
                    text = timerText,
                    fontSize = 56.sp,
                    fontFamily = gloriaHallelujahFont(),
                    fontWeight = FontWeight.Bold,
                    color = if (MukoTheme.colors.isDark) androidx.compose.ui.graphics.Color.White else MukoTheme.colors.primary,
                    textAlign = TextAlign.Center
                )
            }

            // ── Bottom buttons ───────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 40.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MukoButton(
                    text = if (isTimerActive) "Running..." else Strings.get("start", lang),
                    onClick = {
                        if (isTimerActive) {
                            onNavigateToTimer()
                        } else if (hours > 0 || minutes > 0 || seconds > 0) {
                            val mName = if (musicTracks.isNotEmpty()) musicTracks[selectedMusicIndex] else ""
                            val aName = if (animationNames.isNotEmpty()) animationNames[selectedAnimationIndex] else ""
                            onStartTimer(hours, minutes, seconds, mName, aName)
                        }
                    },
                    enabled = isStartEnabled,
                    modifier = Modifier.width(180.dp)
                )

                Spacer(modifier = Modifier.width(16.dp))

                MukoSecondaryButton(
                    text = Strings.get("edit", lang),
                    onClick = { showEditDialog = true },
                    modifier = Modifier.width(180.dp)
                )
            }
        }

        // ── Timer Picker Popup ─────────────────────────────────────
        if (showEditDialog) {
            TimerPickerDialog(
                initialHours = hours,
                initialMinutes = minutes,
                initialSeconds = seconds,
                lang = lang,
                onConfirm = { h, m, s ->
                    hours = h
                    minutes = m
                    seconds = s
                    showEditDialog = false
                },
                onDismiss = { showEditDialog = false }
            )
        }
    }
}

// ═══════════════════════════════════════════════════════════════════
// Private composables
// ═══════════════════════════════════════════════════════════════════

/**
 * Custom top bar with back button on the left and upload icon on the right.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopBar(onBack: () -> Unit, lang: Language, onUploadClick: () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 24.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Left – back button
        MukoIconButton(
            drawableRes = Res.drawable.back,
            contentDescription = "Back",
            onClick = onBack,
            size = 44,
            iconSize = 24,
            withBorder = true
        )

        Spacer(modifier = Modifier.weight(1f))

        // Right – upload icon with tooltip
        TooltipBox(
            positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
            tooltip = {
                val isDark = MukoTheme.colors.isDark
                PlainTooltip(
                    containerColor = if (isDark) MidGray else MukoTheme.colors.cardBackground,
                    contentColor = if (isDark) Color.White else MukoTheme.colors.primary,
                    modifier = if (isDark) Modifier.border(1.dp, DarkGray, RoundedCornerShape(4.dp)) else Modifier
                ) {
                    Text(
                        text = Strings.get("upload", lang),
                        fontSize = 12.sp,
                        fontFamily = gloriaHallelujahFont(),
                        modifier = Modifier.padding(4.dp)
                    )
                }
            },
            state = rememberTooltipState()
        ) {
            MukoIconButton(
                drawableRes = Res.drawable.upload,
                contentDescription = "Upload",
                onClick = onUploadClick,
                size = 44,
                iconSize = 24,
                withBorder = true
            )
        }
    }
}

/**
 * Music track selector row with chevron left/right and track name.
 */
@Composable
private fun MusicSelector(
    selectedIndex: Int,
    musicTracks: List<String>,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth()
    ) {
        MukoIconButton(
            drawableRes = Res.drawable.chevron_left,
            contentDescription = "Previous track",
            onClick = onPrevious,
            size = 40,
            iconSize = 20,
            withBorder = true
        )

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = if (musicTracks.isNotEmpty()) musicTracks[selectedIndex] else "No Music",
            fontSize = 20.sp,
            fontFamily = gloriaHallelujahFont(),
            fontWeight = FontWeight.Normal,
            color = if (MukoTheme.colors.isDark) androidx.compose.ui.graphics.Color.White else MukoTheme.colors.primary,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(min = 180.dp)
        )

        Spacer(modifier = Modifier.width(16.dp))

        MukoIconButton(
            drawableRes = Res.drawable.chevron_right,
            contentDescription = "Next track",
            onClick = onNext,
            size = 40,
            iconSize = 20,
            withBorder = true
        )
    }
}

/**
 * Animation selector with chevron buttons and a static placeholder image.
 */
@Composable
private fun AnimationSelector(
    selectedIndex: Int,
    animationNames: List<String>,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth()
    ) {
        MukoIconButton(
            drawableRes = Res.drawable.chevron_left,
            contentDescription = "Previous animation",
            onClick = onPrevious,
            size = 40,
            iconSize = 20,
            withBorder = true
        )

        Spacer(modifier = Modifier.width(16.dp))

        val animName = if (animationNames.isNotEmpty()) animationNames[selectedIndex] else ""
        var gifBytes by remember(animName) { mutableStateOf<ByteArray?>(null) }

        LaunchedEffect(animName) {
            if (animName.isNotEmpty()) {
                try {
                    // Try bundled first, then local uploads
                    val bundledBytes = try { Res.readBytes("files/animation/$animName.gif") } catch (e: Exception) { null }
                    if (bundledBytes != null) {
                        gifBytes = bundledBytes
                    } else {
                        val localFile = java.io.File(getUploadsDirectory("animation"), "$animName.gif")
                        if (localFile.exists()) {
                            gifBytes = localFile.readBytes()
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }

        if (gifBytes != null) {
            GifImage(
                bytes = gifBytes!!,
                modifier = Modifier.height(160.dp).width(160.dp),
                contentDescription = animName
            )
        } else {
            // Static placeholder – using kadal_timer as fallback while loading
            Image(
                painter = painterResource(Res.drawable.kadal_timer),
                contentDescription = animName,
                modifier = Modifier.height(160.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        MukoIconButton(
            drawableRes = Res.drawable.chevron_right,
            contentDescription = "Next animation",
            onClick = onNext,
            size = 40,
            iconSize = 20,
            withBorder = true
        )
    }
}

/**
 * Timer picker popup dialog with hours, minutes, seconds columns
 * and Okay/Cancel buttons.
 */
@Composable
private fun TimerPickerDialog(
    initialHours: Int,
    initialMinutes: Int,
    initialSeconds: Int,
    lang: Language,
    onConfirm: (hours: Int, minutes: Int, seconds: Int) -> Unit,
    onDismiss: () -> Unit
) {
    var tempHours by remember { mutableStateOf(initialHours) }
    var tempMinutes by remember { mutableStateOf(initialMinutes) }
    var tempSeconds by remember { mutableStateOf(initialSeconds) }

    Dialog(onDismissRequest = onDismiss) {
        // Semi-transparent overlay is handled by Dialog's scrim

        val surfaceColor = if (MukoTheme.colors.isDark) MukoTheme.colors.surface else Color.White
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = surfaceColor
            ),
            modifier = Modifier
                .shadow(
                    elevation = 8.dp,
                    shape = RoundedCornerShape(16.dp)
                )
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Time picker columns
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    // Hours column
                    TimePickerColumn(
                        value = tempHours,
                        onIncrement = { tempHours = if (tempHours < 23) tempHours + 1 else 0 },
                        onDecrement = { tempHours = if (tempHours > 0) tempHours - 1 else 23 }
                    )

                    // Colon separator
                    ColonSeparator()

                    // Minutes column
                    TimePickerColumn(
                        value = tempMinutes,
                        onIncrement = { tempMinutes = if (tempMinutes < 59) tempMinutes + 1 else 0 },
                        onDecrement = { tempMinutes = if (tempMinutes > 0) tempMinutes - 1 else 59 }
                    )

                    // Colon separator
                    ColonSeparator()

                    // Seconds column
                    TimePickerColumn(
                        value = tempSeconds,
                        onIncrement = { tempSeconds = if (tempSeconds < 59) tempSeconds + 1 else 0 },
                        onDecrement = { tempSeconds = if (tempSeconds > 0) tempSeconds - 1 else 59 }
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Buttons row
                Row(
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    MukoButton(
                        text = Strings.get("okay", lang),
                        onClick = { onConfirm(tempHours, tempMinutes, tempSeconds) },
                        modifier = Modifier.width(120.dp)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    MukoSecondaryButton(
                        text = Strings.get("cancel", lang),
                        onClick = onDismiss,
                        modifier = Modifier.width(120.dp)
                    )
                }
            }
        }
    }
}

/**
 * A single time-picker column with plus/minus buttons and a number display.
 */
@Composable
private fun TimePickerColumn(
    value: Int,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(72.dp)
    ) {
        // Up button
        MukoIconButton(
            drawableRes = Res.drawable.chevron_up,
            contentDescription = "Increase",
            onClick = onIncrement,
            size = 36,
            iconSize = 18,
            withBorder = true
        )

        Spacer(modifier = Modifier.height(8.dp))

        val textColor = if (MukoTheme.colors.isDark) Color.White else MukoTheme.colors.primary
        
        // Number display
        Text(
            text = String.format("%02d", value),
            fontSize = 48.sp,
            fontFamily = gloriaHallelujahFont(),
            fontWeight = FontWeight.Bold,
            color = textColor,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Down button
        MukoIconButton(
            drawableRes = Res.drawable.chevron_down,
            contentDescription = "Decrease",
            onClick = onDecrement,
            size = 36,
            iconSize = 18,
            withBorder = true
        )
    }
}

/**
 * Colon separator between time columns.
 */
@Composable
private fun ColonSeparator() {
    val textColor = if (MukoTheme.colors.isDark) Color.White else MukoTheme.colors.primary
    Text(
        text = ":",
        fontSize = 48.sp,
        fontFamily = gloriaHallelujahFont(),
        fontWeight = FontWeight.Bold,
        color = textColor,
        modifier = Modifier.padding(horizontal = 8.dp)
    )
}
