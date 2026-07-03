package org.example.project

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.painterResource
import muko.shared.generated.resources.*

/**
 * The Gloria Hallelujah font family for header text.
 */
@Composable
fun gloriaHallelujahFont(): FontFamily {
    return FontFamily(
        Font(Res.font.GloriaHallelujah_Regular)
    )
}

/**
 * Background composable that applies the texture background to any screen.
 */
@Composable
fun TexturedBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier.fillMaxSize().background(MukoTheme.colors.background)
    ) {
        val isDark = MukoTheme.colors.isDark
        // Texture background image
        Image(
            painter = painterResource(if (isDark) Res.drawable.background_gelap else Res.drawable.texture_bg),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        // Content on top
        content()
    }
}

/**
 * Primary green button used across the app (filled style).
 */
@Composable
fun MukoButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = if (MukoTheme.colors.background == DarkBg) Color.White else MukoTheme.colors.primary,
    contentColor: Color = MukoTheme.colors.buttonText
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()

    val fontSize by animateFloatAsState(
        targetValue = if (isHovered) 18f else 16f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy)
    )

    Button(
        onClick = onClick,
        modifier = modifier
            .height(48.dp)
            .hoverable(interactionSource = interactionSource)
            .shadow(
                elevation = if (isHovered) 8.dp else 4.dp,
                shape = RoundedCornerShape(12.dp)
            ),
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor.copy(alpha = 0.5f),
            disabledContentColor = contentColor.copy(alpha = 0.5f)
        ),
        contentPadding = PaddingValues(horizontal = 32.dp, vertical = 8.dp),
        interactionSource = interactionSource
    ) {
        Text(
            text = text,
            fontSize = fontSize.sp,
            fontFamily = gloriaHallelujahFont(),
            fontWeight = FontWeight.Normal
        )
    }
}

/**
 * Outlined button with white background, border, and dark-green text.
 * Used for menu cards like "Take some Notes" and "Setup your Timer".
 */
@Composable
fun MukoOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    borderColor: Color = MukoTheme.colors.outlinedButtonBorder,
    textColor: Color = MukoTheme.colors.outlinedButtonText,
    containerColor: Color = MukoTheme.colors.outlinedButtonBg
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
    )

    val fontSize by animateFloatAsState(
        targetValue = if (isHovered) 16f else 14f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy)
    )

    Box(
        modifier = modifier
            .height(48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(12.dp))
            .background(containerColor)
            .border(2.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .hoverable(interactionSource = interactionSource)
            .padding(horizontal = 24.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontFamily = gloriaHallelujahFont(),
            fontSize = fontSize.sp,
            fontWeight = FontWeight.Normal,
            color = textColor
        )
    }
}

/**
 * Secondary button with transparent background, white border/text in dark mode, and primary color border/text in light mode.
 * Scales text on hover, used for Edit, Stop, Cancel.
 */
@Composable
fun MukoSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()

    val fontSize by animateFloatAsState(
        targetValue = if (isHovered) 16f else 14f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy)
    )

    val color = if (MukoTheme.colors.isDark) Color.White else MukoTheme.colors.primary

    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Transparent)
            .border(2.dp, color, RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .hoverable(interactionSource = interactionSource)
            .padding(horizontal = 24.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontFamily = gloriaHallelujahFont(),
            fontSize = fontSize.sp,
            fontWeight = FontWeight.Normal,
            color = color
        )
    }
}

/**
 * Top bar with back button and title.
 */
@Composable
fun MukoTopBar(
    title: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Back button
        IconButton(
            onClick = onBackClick,
            modifier = Modifier.size(40.dp)
        ) {
            Image(
                painter = painterResource(Res.drawable.back),
                contentDescription = "Back",
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Title
        Text(
            text = title,
            fontFamily = gloriaHallelujahFont(),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MukoTheme.colors.text,
            modifier = Modifier.weight(1f)
        )

        // Optional action buttons
        actions()
    }
}

/**
 * Circular icon button with hover effect.
 *
 * @param withBorder  If true, renders a white-filled circle with a 4 dp
 *                    light-gray stroke (matches the Muko design language for
 *                    top-bar action buttons such as Info, Setting, Back, etc.).
 */
@Composable
fun MukoIconButton(
    drawableRes: DrawableResource,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Int = 36,
    iconSize: Int = 20,
    withBorder: Boolean = false,
    tint: Color? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()

    val bgModifier = if (withBorder) {
        Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(MukoTheme.colors.iconButtonBg)
            .border(width = 2.dp, color = MukoTheme.colors.iconButtonStroke, shape = CircleShape)
    } else {
        Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(Color.Transparent)
    }

    val iconScale by animateFloatAsState(
        targetValue = if (isHovered) 1.15f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
    )

    Box(
        modifier = modifier
            .then(bgModifier)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .hoverable(interactionSource = interactionSource),
        contentAlignment = Alignment.Center
    ) {
        val finalTint = tint ?: if (withBorder && MukoTheme.colors.isDark) MukoTheme.colors.iconButtonIcon else null
        Image(
            painter = painterResource(drawableRes),
            contentDescription = contentDescription,
            colorFilter = finalTint?.let { ColorFilter.tint(it) },
            modifier = Modifier
                .size(iconSize.dp)
                .graphicsLayer {
                    scaleX = iconScale
                    scaleY = iconScale
                }
        )
    }
}
