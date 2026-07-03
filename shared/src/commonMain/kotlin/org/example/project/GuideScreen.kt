package org.example.project

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

@Composable
fun GuideDialog(
    lang: Language,
    onDismiss: () -> Unit
) {
    val steps = listOf(
        Strings.get("guide_step1", lang),
        Strings.get("guide_step2", lang),
        Strings.get("guide_step3", lang),
        Strings.get("guide_step4", lang),
        Strings.get("guide_step5", lang)
    )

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
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier.wrapContentWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    steps.forEach { step ->
                        Row(verticalAlignment = Alignment.Top) {
                            Text(
                                text = "• ",
                                fontFamily = gloriaHallelujahFont(),
                                fontSize = 16.sp,
                                color = textColor,
                            )
                            Text(
                                text = step,
                                fontFamily = gloriaHallelujahFont(),
                                fontSize = 16.sp,
                                color = textColor,
                                lineHeight = 24.sp
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                MukoButton(
                    text = "OK",
                    onClick = onDismiss,
                    modifier = Modifier.width(120.dp)
                )
            }
        }
    }
}
