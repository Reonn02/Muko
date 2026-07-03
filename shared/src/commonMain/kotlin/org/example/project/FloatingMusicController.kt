package org.example.project

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import muko.shared.generated.resources.Res
import muko.shared.generated.resources.music
import org.jetbrains.compose.resources.ExperimentalResourceApi

@OptIn(ExperimentalResourceApi::class)
@Composable
fun FloatingMusicController(
    timerState: GlobalTimerState,
    onNavigateToTimer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hours = timerState.remainingSeconds / 3600
    val mins = (timerState.remainingSeconds % 3600) / 60
    val secs = timerState.remainingSeconds % 60
    val timeText = if (hours > 0) String.format("%02d:%02d:%02d", hours, mins, secs) else String.format("%02d:%02d", mins, secs)

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(32.dp))
            .background(Color.White)
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.End
    ) {
        Spacer(modifier = Modifier.width(8.dp))
        
        val contentColor = if (MukoTheme.colors.isDark) MukoTheme.colors.darkBackground else MukoTheme.colors.primary
        
        Text(
            text = timeText,
            fontFamily = gloriaHallelujahFont(),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = contentColor,
            modifier = Modifier.padding(end = 8.dp)
        )
        
        // Music Icon
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(contentColor)
                .clickable { onNavigateToTimer() },
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.foundation.Image(
                painter = org.jetbrains.compose.resources.painterResource(Res.drawable.music),
                contentDescription = "Return to Timer",
                modifier = Modifier.size(24.dp),
                colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(Color.White)
            )
        }
    }
}
