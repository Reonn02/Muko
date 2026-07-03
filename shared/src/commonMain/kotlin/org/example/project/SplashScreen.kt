package org.example.project

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import muko.shared.generated.resources.*

/**
 * Splash screen shown on app launch.
 *
 * Displays the kadal mascot with "Muko" text below it,
 * holds for 3 seconds, then transitions to the main menu.
 */
@Composable
fun SplashScreen(onNavigateToMainMenu: () -> Unit) {
    val appState = LocalAppState.current
    val lang = appState.language

    // Fade-in trigger
    var showContent by remember { mutableStateOf(false) }

    // Animated alpha
    val contentAlpha by animateFloatAsState(
        targetValue = if (showContent) 1f else 0f,
        animationSpec = tween(durationMillis = 800, easing = LinearEasing),
        label = "contentAlpha"
    )

    LaunchedEffect(Unit) {
        // Trigger fade-in
        showContent = true

        // Hold for 3 seconds then navigate
        delay(3000)
        onNavigateToMainMenu()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MukoTheme.colors.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.alpha(contentAlpha)
        ) {
            // --- Mascot ---
            Image(
                painter = painterResource(Res.drawable.kadal_splash),
                contentDescription = "Kadal Mascot",
                modifier = Modifier.height(200.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // --- "Muko" text ---
            Text(
                text = Strings.get("muko_open", lang),
                fontFamily = gloriaHallelujahFont(),
                fontSize = 20.sp,
                color = MukoTheme.colors.primary
            )
        }
    }
}
