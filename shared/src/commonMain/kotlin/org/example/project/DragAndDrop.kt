package org.example.project

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

expect fun Modifier.onDesktopExternalDrag(onDrop: (List<String>) -> Unit): Modifier

@Composable
expect fun DesktopDragDropHandler(onDrop: (List<String>) -> Unit)
