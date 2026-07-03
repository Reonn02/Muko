package org.example.project

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * A multiplatform component for displaying animated GIFs.
 */
@Composable
expect fun GifImage(
    bytes: ByteArray,
    modifier: Modifier = Modifier,
    contentDescription: String? = null
)
