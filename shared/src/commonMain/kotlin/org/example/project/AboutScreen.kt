package org.example.project

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import muko.shared.generated.resources.Res
import muko.shared.generated.resources.kadal_timer
import org.jetbrains.compose.resources.painterResource

@Composable
fun AboutDialog(
    lang: Language,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        val surfaceColor = if (MukoTheme.colors.isDark) MukoTheme.colors.surface else Color.White
        val textColor = if (MukoTheme.colors.isDark) Color.White else MukoTheme.colors.primary

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = surfaceColor,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Image(
                    painter = painterResource(Res.drawable.kadal_timer),
                    contentDescription = "Muko mascot",
                    modifier = Modifier.size(64.dp),
                    contentScale = ContentScale.Fit
                )
                
                Text(
                    text = Strings.get("about_desc", lang),
                    fontFamily = gloriaHallelujahFont(),
                    fontSize = 16.sp,
                    color = textColor,
                    textAlign = TextAlign.Center,
                    lineHeight = 24.sp
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                MukoButton(
                    text = "OK",
                    onClick = onDismiss,
                    modifier = Modifier.width(120.dp)
                )
            }
        }
    }
}
