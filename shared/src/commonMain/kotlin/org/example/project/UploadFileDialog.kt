package org.example.project

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.launch

@Composable
fun UploadFileDialog(
    isAudio: Boolean,
    onDismiss: () -> Unit,
    onUploadComplete: (String) -> Unit
) {
    var selectedFilePath by remember { mutableStateOf<String?>(null) }
    var isUploading by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {
        DesktopDragDropHandler { fileUris ->
            val firstFileUri = fileUris.firstOrNull()
            if (firstFileUri != null) {
                var cleaned = firstFileUri.removePrefix("file:///")
                cleaned = cleaned.removePrefix("file://")
                cleaned = cleaned.removePrefix("file:/")
                if (cleaned.startsWith("/") && cleaned.getOrNull(2) == ':') {
                    cleaned = cleaned.drop(1)
                }
                val ext = cleaned.substringAfterLast('.', "").lowercase()
                val allowed = if (isAudio) listOf("mp3", "wav") else listOf("gif")
                if (allowed.contains(ext)) {
                    selectedFilePath = cleaned
                }
            }
        }
        
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            // Semi-transparent background
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.3f)))

            // Dialog Content
            Box(
                modifier = Modifier
                    .width(600.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Title
                    Text(
                        text = if (isAudio) "UPLOAD AUDIO" else "UPLOAD ANIMATION",
                        fontFamily = gloriaHallelujahFont(),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = MukoTheme.colors.primary,
                        modifier = Modifier.padding(bottom = 24.dp)
                    )

                    // Drag or Click Area
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .drawBehind {
                                drawRoundRect(
                                    color = Color.Gray,
                                    style = Stroke(
                                        width = 2.dp.toPx(),
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 15f))
                                    ),
                                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                                )
                            }
                            .clickable {
                                // Important: We are using a synchronous file dialog call here.
                                // In production with Compose Desktop, blocking calls should ideally
                                // be on a separate thread, but JFileChooser works synchronously.
                                val path = selectMediaFileDialog(isAudio)
                                if (path != null) {
                                    selectedFilePath = path
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            if (selectedFilePath != null) {
                                val fileName = selectedFilePath!!.substringAfterLast("\\").substringAfterLast("/")
                                Text(
                                    text = fileName,
                                    fontFamily = gloriaHallelujahFont(),
                                    fontSize = 16.sp,
                                    color = MukoTheme.colors.primary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(16.dp)
                                )
                            } else {
                                Row {
                                    Text(
                                        text = "DRAG OR ",
                                        fontFamily = gloriaHallelujahFont(),
                                        fontSize = 16.sp,
                                        color = Color.Gray
                                    )
                                    Text(
                                        text = "CLICK TO IMPORT",
                                        fontFamily = gloriaHallelujahFont(),
                                        fontSize = 16.sp,
                                        color = Color(0xFF4FC3F7) // Light blue as in screenshot
                                    )
                                }
                                Text(
                                    text = if (isAudio) "only .mp3, .wav files are allowed" else "only .gif files are allowed",
                                    fontFamily = gloriaHallelujahFont(),
                                    fontSize = 12.sp,
                                    color = Color.Gray,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        // Upload Button
                        MukoButton(
                            text = if (isUploading) "..." else "Upload",
                            onClick = {
                                if (selectedFilePath != null && !isUploading) {
                                    isUploading = true
                                    coroutineScope.launch {
                                        val newName = saveFileToUploads(selectedFilePath!!, isAudio)
                                        isUploading = false
                                        if (newName != null) {
                                            onUploadComplete(newName)
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.width(160.dp).height(48.dp)
                        )
                        
                        Spacer(modifier = Modifier.width(32.dp))

                        // Cancel Button
                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = MukoTheme.colors.primary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MukoTheme.colors.primary),
                            modifier = Modifier.width(160.dp).height(48.dp)
                        ) {
                            Text(
                                text = "Cancel",
                                fontFamily = gloriaHallelujahFont(),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            
            // Close (X) button positioned at top right of the modal
            // (Screenshot shows a red X button, we can use a simple icon or just rely on Cancel)
            // It's optional since we have Cancel, but I'll omit the red X for simplicity unless strictly needed.
        }
    }
}
