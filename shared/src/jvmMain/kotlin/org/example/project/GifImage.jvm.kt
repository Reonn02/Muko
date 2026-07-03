package org.example.project

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asComposeImageBitmap
import androidx.compose.ui.graphics.drawscope.scale
import kotlinx.coroutines.delay
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.Codec
import org.jetbrains.skia.Data

@Composable
actual fun GifImage(
    bytes: ByteArray,
    modifier: Modifier,
    contentDescription: String?
) {
    var codec by remember(bytes) { mutableStateOf<Codec?>(null) }
    var currentFrame by remember { mutableStateOf(0) }
    var bitmap by remember { mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null) }

    LaunchedEffect(bytes) {
        try {
            val data = Data.makeFromBytes(bytes)
            val c = Codec.makeFromData(data)
            codec = c
            
            if (c.frameCount > 0) {
                val b = Bitmap()
                b.allocPixels(c.imageInfo)
                
                while (true) {
                    val frameInfo = c.getFrameInfo(currentFrame)
                    c.readPixels(b, currentFrame)
                    bitmap = b.asComposeImageBitmap()
                    
                    delay(frameInfo.duration.toLong().coerceAtLeast(10L)) // minimum 10ms
                    currentFrame = (currentFrame + 1) % c.frameCount
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    bitmap?.let { b ->
        Canvas(modifier = modifier) {
            val scale = minOf(size.width / b.width, size.height / b.height)
            val dstWidth = (b.width * scale).toInt()
            val dstHeight = (b.height * scale).toInt()
            
            val dx = ((size.width - dstWidth) / 2f).toInt()
            val dy = ((size.height - dstHeight) / 2f).toInt()
            
            drawImage(
                image = b,
                dstOffset = androidx.compose.ui.unit.IntOffset(dx, dy),
                dstSize = androidx.compose.ui.unit.IntSize(dstWidth, dstHeight)
            )
        }
    }
}
