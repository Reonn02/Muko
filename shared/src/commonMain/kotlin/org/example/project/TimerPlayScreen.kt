package org.example.project

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import muko.shared.generated.resources.Res
import muko.shared.generated.resources.back
import org.jetbrains.compose.resources.ExperimentalResourceApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.delay

/**
 * Timer play screen that displays a countdown with animation,
 * pause/resume and stop controls.
 */
@OptIn(ExperimentalResourceApi::class)
@Composable
fun TimerPlayScreen(
    timerState: GlobalTimerState,
    onBack: () -> Unit,
    onStop: () -> Unit,
    onTimerFinished: () -> Unit
) {
    val appState = LocalAppState.current
    val lang = appState.language

    // Auto-navigate after completion delay
    LaunchedEffect(timerState.isFinished) {
        if (timerState.isFinished) {
            delay(3000L)
            timerState.stop()
            onTimerFinished()
        }
    }



    // --- ANIMATION HANDLING ---
    var gifBytes by remember(timerState.animationName) { mutableStateOf<ByteArray?>(null) }

    // Load Animation Bytes
    LaunchedEffect(timerState.animationName) {
        if (timerState.animationName.isNotEmpty()) {
            gifBytes = readBytesFromUploads("${timerState.animationName}.gif", isAudio = false)
        }
    }

    // "Time's Up!" scale-in animation
    val finishedScale by animateFloatAsState(
        targetValue = if (timerState.isFinished) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        )
    )

    // Pulsing glow for finished state
    val infiniteTransition = rememberInfiniteTransition()
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        )
    )

    // Format remaining time
    val hours = timerState.remainingSeconds / 3600
    val mins = (timerState.remainingSeconds % 3600) / 60
    val secs = timerState.remainingSeconds % 60
    val timeText = String.format("%02d:%02d:%02d", hours, mins, secs)

    TexturedBackground {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            
            // Top Bar with Back Button
            Box(
                modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                MukoIconButton(
                    drawableRes = Res.drawable.back,
                    contentDescription = "Back",
                    onClick = {
                        onBack()
                    },
                    size = 44,
                    iconSize = 22,
                    withBorder = true
                )
            }
            
            Spacer(modifier = Modifier.weight(0.3f))

            // Music Name
            Text(
                text = if (timerState.musicName.isNotEmpty()) timerState.musicName else "No Music Selected",
                fontFamily = gloriaHallelujahFont(),
                fontSize = 28.sp,
                color = if (MukoTheme.colors.isDark) Color.White else MukoTheme.colors.primary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.weight(0.4f))

            // Animation
            Box(
                modifier = Modifier.size(160.dp),
                contentAlignment = Alignment.Center
            ) {
                if (gifBytes != null) {
                    GifImage(bytes = gifBytes!!, modifier = Modifier.fillMaxSize())
                } else {
                    // Fallback
                    Text("No Animation", color = Color.Gray, fontFamily = gloriaHallelujahFont())
                }
            }

            Spacer(modifier = Modifier.weight(0.4f))

            // Timer Text
            if (!timerState.isFinished) {
                Text(
                    text = timeText,
                    fontSize = 64.sp,
                    fontFamily = gloriaHallelujahFont(),
                    fontWeight = FontWeight.Bold,
                    color = if (MukoTheme.colors.isDark) Color.White else MukoTheme.colors.primary,
                    textAlign = TextAlign.Center
                )
            } else {
                Text(
                    text = Strings.get("times_up", lang),
                    fontSize = (64 * finishedScale).sp,
                    fontFamily = gloriaHallelujahFont(),
                    fontWeight = FontWeight.Bold,
                    color = MukoTheme.colors.accentDark.copy(alpha = pulseAlpha),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.weight(0.6f))

            // Control Buttons
            if (!timerState.isFinished) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Pause / Resume button
                    MukoButton(
                        text = if (timerState.isRunning) "Pause" else "Resume", // Using exact strings from design
                        onClick = { timerState.toggle() },
                        modifier = Modifier.width(140.dp)
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    // Stop button (White with Green border)
                    androidx.compose.material3.Button(
                        onClick = {
                            timerState.stop()
                            onStop()
                        },
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = MukoTheme.colors.outlinedButtonBg,
                            contentColor = MukoTheme.colors.outlinedButtonText
                        ),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MukoTheme.colors.outlinedButtonText),
                        modifier = Modifier.width(140.dp).height(48.dp)
                    ) {
                        Text(
                            text = "Stop",
                            fontFamily = gloriaHallelujahFont(),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Normal
                        )
                    }
                }
            } else {
                // Done button after timer finishes
                MukoButton(
                    text = Strings.get("done", lang),
                    onClick = {
                        timerState.stop()
                        onTimerFinished()
                    },
                    containerColor = MukoTheme.colors.accentDark,
                    modifier = Modifier.width(200.dp)
                )
            }

            Spacer(modifier = Modifier.weight(0.5f))
        }
    }
}
