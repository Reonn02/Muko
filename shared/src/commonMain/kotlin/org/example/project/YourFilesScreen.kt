package org.example.project

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import muko.shared.generated.resources.Res
import muko.shared.generated.resources.back
import muko.shared.generated.resources.plus
import muko.shared.generated.resources.trash
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateListOf
import muko.shared.generated.resources.chevron_up

@Composable
fun YourFilesScreen(
    onBack: () -> Unit
) {
    var showUploadDialog by remember { mutableStateOf<Boolean?>(null) } // true for audio, false for animation, null for closed
    var audioFiles by remember { mutableStateOf(listUploadedFiles(isAudio = true)) }
    var animationFiles by remember { mutableStateOf(listUploadedFiles(isAudio = false)) }

    TexturedBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            // Top Bar
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                // Back Button (Left)
                MukoIconButton(
                    drawableRes = Res.drawable.back,
                    contentDescription = "Back",
                    onClick = onBack,
                    modifier = Modifier.align(Alignment.CenterStart),
                    size = 44,
                    iconSize = 22,
                    withBorder = true
                )

                // Title (Center)
                Text(
                    text = "YOUR FILES",
                    fontFamily = gloriaHallelujahFont(),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (MukoTheme.colors.isDark) Color.White else MukoTheme.colors.primary
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // SONG/AUDIO List Section
            FileSection(
                title = "SONG/AUDIO List",
                files = audioFiles,
                onAddClick = { showUploadDialog = true },
                onDeleteSelected = { fileNames ->
                    var changed = false
                    fileNames.forEach { fileName ->
                        if (deleteUploadFile(fileName, isAudio = true)) changed = true
                    }
                    if (changed) audioFiles = listUploadedFiles(isAudio = true)
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Animation Section
            FileSection(
                title = "Animation",
                files = animationFiles,
                onAddClick = { showUploadDialog = false },
                onDeleteSelected = { fileNames ->
                    var changed = false
                    fileNames.forEach { fileName ->
                        if (deleteUploadFile(fileName, isAudio = false)) changed = true
                    }
                    if (changed) animationFiles = listUploadedFiles(isAudio = false)
                }
            )
        }

        // Upload Dialog
        if (showUploadDialog != null) {
            UploadFileDialog(
                isAudio = showUploadDialog ?: false,
                onDismiss = { showUploadDialog = null },
                onUploadComplete = {
                    // Refresh lists
                    if (showUploadDialog == true) {
                        audioFiles = listUploadedFiles(isAudio = true)
                    } else {
                        animationFiles = listUploadedFiles(isAudio = false)
                    }
                    showUploadDialog = null
                }
            )
        }
    }
}

@Composable
private fun FileSection(
    title: String,
    files: List<String>,
    onAddClick: () -> Unit,
    onDeleteSelected: (List<String>) -> Unit
) {
    var expanded by remember { mutableStateOf(true) }
    val selectedFiles = remember { mutableStateListOf<String>() }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Section Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Expand/Collapse Button (Chevron pointing up or down)
                // For simplicity, we can use chevron_left and rotate it, or simply standard icons,
                // but since the design shows a caret up/down, let's just use Text or a basic MukoIconButton.
                // We'll use a rotated back chevron for up, or down.
                val rotation by animateFloatAsState(
                    targetValue = if (expanded) 0f else 180f
                )

                MukoIconButton(
                    drawableRes = Res.drawable.chevron_up,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    onClick = { expanded = !expanded },
                    size = 36,
                    iconSize = 16,
                    withBorder = true,
                    modifier = Modifier.padding(end = 12.dp).rotate(rotation)
                )

                Text(
                    text = title,
                    fontFamily = gloriaHallelujahFont(),
                    fontSize = 20.sp,
                    color = if (MukoTheme.colors.isDark) DarkFont else MukoTheme.colors.primary,
                    modifier = Modifier.weight(1f)
                )

                // Trash Button
                MukoIconButton(
                    drawableRes = Res.drawable.trash,
                    contentDescription = "Delete Selected",
                    onClick = { 
                        if (selectedFiles.isNotEmpty()) {
                            onDeleteSelected(selectedFiles.toList())
                            selectedFiles.clear()
                        }
                    },
                    size = 36,
                    iconSize = 16,
                    withBorder = true,
                    tint = if (MukoTheme.colors.isDark) Color.White else Color(0xFFD32F2F), // White or Red
                    modifier = Modifier.padding(end = 8.dp)
                )

                // Add Button
                MukoIconButton(
                    drawableRes = Res.drawable.plus,
                    contentDescription = "Add",
                    onClick = onAddClick,
                    size = 36,
                    iconSize = 16,
                    withBorder = true,
                    tint = if (MukoTheme.colors.isDark) Color.White else MukoTheme.colors.primary
                )
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(16.dp))
                
                if (files.isEmpty()) {
                    Text(
                        text = "No files uploaded yet.",
                        fontFamily = gloriaHallelujahFont(),
                        fontSize = 16.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(start = 48.dp)
                    )
                }

                // Items
                val scrollState = rememberScrollState()
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 115.dp) // Max height before scrolling (fits ~3 items)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(scrollState)
                    ) {
                        files.forEachIndexed { index, fileName ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp, horizontal = 48.dp), // Indented
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${index + 1}. ",
                                    fontFamily = gloriaHallelujahFont(),
                                    fontSize = 18.sp,
                                    color = if (MukoTheme.colors.isDark) DarkFont else MukoTheme.colors.primary,
                                    modifier = Modifier.width(32.dp)
                                )
                                
                                Text(
                                    text = fileName,
                                    fontFamily = gloriaHallelujahFont(),
                                    fontSize = 18.sp,
                                    color = if (MukoTheme.colors.isDark) DarkFont else MukoTheme.colors.primary,
                                    modifier = Modifier.weight(1f)
                                )
                                
                                androidx.compose.material3.Checkbox(
                                    checked = selectedFiles.contains(fileName),
                                    onCheckedChange = { checked ->
                                        if (checked) selectedFiles.add(fileName)
                                        else selectedFiles.remove(fileName)
                                    },
                                    colors = androidx.compose.material3.CheckboxDefaults.colors(
                                        checkedColor = MukoTheme.colors.primary,
                                        uncheckedColor = Color.LightGray,
                                        checkmarkColor = Color.White
                                    )
                                )
                            }
                        }
                    }
                    
                    if (files.size > 3) {
                        androidx.compose.foundation.VerticalScrollbar(
                            modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight(),
                            adapter = androidx.compose.foundation.rememberScrollbarAdapter(scrollState)
                        )
                    }
                }
            }
        }
    }
}
