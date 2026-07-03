package org.example.project

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.painterResource
import muko.shared.generated.resources.*

/**
 * Main menu screen of the Muko app.
 *
 * Layout (matching the design screenshots):
 *   ┌───────────────────────────────────────────────────┐
 *   │          MUKO (bigfont)               [i] [⚙]    │
 *   │     Manage your task in fun way                   │
 *   │                                                   │
 *   │  kadal_note.png          kadal_timer.png          │
 *   │ [Take some Notes]       [Setup your Timer]        │
 *   │                                                   │
 *   │                 • CREDIT •                        │
 *   └───────────────────────────────────────────────────┘
 *
 * Notes tab opens as a fullscreen overlay (not a separate screen).
 */
@Composable
fun MainMenuScreen(
    appState: AppState,
    onNavigateToTimer: () -> Unit,
    onNavigateToCredit: () -> Unit,
    onNavigateToNotes: () -> Unit = {}
) {
    val lang = appState.language


    // ── Dropdown states ──
    var showSettingDropdown by remember { mutableStateOf(false) }
    var showInfoDropdown by remember { mutableStateOf(false) }

    // ── Dialog states ──
    var showGuideDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    // ── Entrance animation ──
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }

    val mascotScale by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "mascotScale"
    )
    val mascotAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "mascotAlpha"
    )

    TexturedBackground {
        // ── Main menu content ──
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // ── Header area ──
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, start = 16.dp, end = 24.dp)
            ) {
                // Logo + subtitle (centered)
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(if (MukoTheme.colors.isDark) Res.drawable.muko_bigfontW else Res.drawable.muko_bigfont),
                        contentDescription = "Muko Logo",
                        modifier = Modifier.width(220.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = Strings.get("subtitle", lang),
                        fontFamily = gloriaHallelujahFont(),
                        fontSize = 16.sp,
                        color = if (MukoTheme.colors.isDark) androidx.compose.ui.graphics.Color.White else MukoTheme.colors.primary
                    )
                }

                // Info & Setting buttons (top-right)
                Row(
                    modifier = Modifier.align(Alignment.TopEnd),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // ── Info button + dropdown ──
                    Box {
                        TooltipBox(
                            positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
                            tooltip = {
                                val isDark = MukoTheme.colors.isDark
                                PlainTooltip(
                                    containerColor = if (isDark) MidGray else MukoTheme.colors.cardBackground,
                                    contentColor = if (isDark) Color.White else MukoTheme.colors.primary,
                                    modifier = if (isDark) Modifier.border(1.dp, DarkGray, RoundedCornerShape(4.dp)) else Modifier
                                ) {
                                    Text(
                                        text = "Info",
                                        fontSize = 12.sp,
                                        fontFamily = gloriaHallelujahFont(),
                                        modifier = Modifier.padding(4.dp)
                                    )
                                }
                            },
                            state = rememberTooltipState()
                        ) {
                            MukoIconButton(
                                drawableRes = Res.drawable.info,
                                contentDescription = "Info",
                                onClick = {
                                    showInfoDropdown = !showInfoDropdown
                                    showSettingDropdown = false
                                },
                                size = 44,
                                iconSize = 22,
                                withBorder = true
                            )
                        }
                        DropdownMenu(
                            expanded = showInfoDropdown,
                            onDismissRequest = { showInfoDropdown = false },
                            offset = DpOffset(0.dp, 4.dp),
                            containerColor = if (MukoTheme.colors.isDark) MidGray else White,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, if (MukoTheme.colors.isDark) DarkGray else LightGray)
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        Strings.get("about", lang),
                                        fontFamily = gloriaHallelujahFont(),
                                        fontSize = 13.sp,
                                        color = if (MukoTheme.colors.isDark) White else MukoTheme.colors.primary
                                    )
                                },
                                onClick = {
                                    showInfoDropdown = false
                                    showAboutDialog = true
                                }
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        Strings.get("guide", lang),
                                        fontFamily = gloriaHallelujahFont(),
                                        fontSize = 13.sp,
                                        color = if (MukoTheme.colors.isDark) White else MukoTheme.colors.primary
                                    )
                                },
                                onClick = {
                                    showInfoDropdown = false
                                    showGuideDialog = true
                                }
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.width(16.dp))

                    // ── Setting button + dropdown ──
                    Box {
                        TooltipBox(
                            positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
                            tooltip = {
                                val isDark = MukoTheme.colors.isDark
                                PlainTooltip(
                                    containerColor = if (isDark) MidGray else MukoTheme.colors.cardBackground,
                                    contentColor = if (isDark) Color.White else MukoTheme.colors.primary,
                                    modifier = if (isDark) Modifier.border(1.dp, DarkGray, RoundedCornerShape(4.dp)) else Modifier
                                ) {
                                    Text(
                                        text = "Settings",
                                        fontSize = 12.sp,
                                        fontFamily = gloriaHallelujahFont(),
                                        modifier = Modifier.padding(4.dp)
                                    )
                                }
                            },
                            state = rememberTooltipState()
                        ) {
                            MukoIconButton(
                                drawableRes = Res.drawable.setting,
                                contentDescription = "Settings",
                                onClick = {
                                    showSettingDropdown = !showSettingDropdown
                                    showInfoDropdown = false
                                },
                                size = 44,
                                iconSize = 22,
                                withBorder = true
                            )
                        }
                        DropdownMenu(
                            expanded = showSettingDropdown,
                            onDismissRequest = { showSettingDropdown = false },
                            offset = DpOffset(0.dp, 4.dp),
                            containerColor = if (MukoTheme.colors.isDark) MidGray else White,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(2.dp, if (MukoTheme.colors.isDark) DarkGray else LightGray)
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        Strings.get("language", lang),
                                        fontFamily = gloriaHallelujahFont(),
                                        fontSize = 13.sp,
                                        color = if (MukoTheme.colors.isDark) White else MukoTheme.colors.primary
                                    )
                                },
                                onClick = {
                                    appState.toggleLanguage()
                                    showSettingDropdown = false
                                }
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        if (MukoTheme.colors.isDark) "Light Mode" else Strings.get("dark_mode", lang),
                                        fontFamily = gloriaHallelujahFont(),
                                        fontSize = 13.sp,
                                        color = if (MukoTheme.colors.isDark) White else MukoTheme.colors.primary
                                    )
                                },
                                onClick = {
                                    appState.toggleDarkMode()
                                    showSettingDropdown = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(0.3f))

            // ── Menu area: Notes & Timer side by side ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                // ── Notes menu ──
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Image(
                        painter = painterResource(Res.drawable.kadal_note),
                        contentDescription = "Notes Kadal",
                        modifier = Modifier
                            .height(200.dp)
                            .graphicsLayer {
                                scaleX = mascotScale
                                scaleY = mascotScale
                            }
                            .alpha(mascotAlpha),
                        contentScale = ContentScale.Fit
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    MukoOutlinedButton(
                        text = Strings.get("take_notes", lang),
                        onClick = onNavigateToNotes,
                        modifier = Modifier.widthIn(max = 280.dp).fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                // ── Timer menu ──
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Image(
                        painter = painterResource(Res.drawable.kadal_timer),
                        contentDescription = "Timer Kadal",
                        modifier = Modifier
                            .height(200.dp)
                            .graphicsLayer {
                                scaleX = mascotScale
                                scaleY = mascotScale
                            }
                            .alpha(mascotAlpha),
                        contentScale = ContentScale.Fit
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    MukoOutlinedButton(
                        text = Strings.get("setup_timer", lang),
                        onClick = onNavigateToTimer,
                        modifier = Modifier.widthIn(max = 280.dp).fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.weight(0.2f))

            // ── Credit link ──
            val creditInteraction = remember { MutableInteractionSource() }
            val creditHovered by creditInteraction.collectIsHoveredAsState()
            val creditScale by animateFloatAsState(
                targetValue = if (creditHovered) 1.2f else 1.0f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy)
            )
            Text(
                text = "• ${Strings.get("credit", lang)} •",
                fontFamily = gloriaHallelujahFont(),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = if (MukoTheme.colors.isDark) androidx.compose.ui.graphics.Color.White else MukoTheme.colors.primary,
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = creditScale
                        scaleY = creditScale
                    }
                    .clickable(
                        interactionSource = creditInteraction,
                        indication = null,
                        onClick = onNavigateToCredit
                    )
                    .hoverable(creditInteraction)
                    .padding(bottom = 32.dp)
            )
        }

        if (showGuideDialog) {
            GuideDialog(lang = lang, onDismiss = { showGuideDialog = false })
        }
        if (showAboutDialog) {
            AboutDialog(lang = lang, onDismiss = { showAboutDialog = false })
        }
    }
}
// ─────────────────────────────────────────────────────────────────────────────
// Notes Screen  (separate window)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun NotesScreen(
    lang: Language,
    onClose: () -> Unit,
    onFileNameChanged: (String) -> Unit = {}
) {
    var noteText by remember { mutableStateOf("") }
    var fileName by remember { mutableStateOf("Untitled.txt") }

    // Notify parent whenever fileName changes (for window title)
    LaunchedEffect(fileName) {
        onFileNameChanged(fileName)
    }

    TexturedBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            // ── Toolbar row: Save | Open ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MukoTheme.colors.background)
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Save button
                ToolbarButton(
                    text = Strings.get("save", lang),
                    onClick = {
                        val savedName = saveFileDialog(
                            defaultName = fileName,
                            content = noteText
                        )
                        if (savedName != null) {
                            fileName = savedName
                        }
                    }
                )

                // Open button
                ToolbarButton(
                    text = Strings.get("open", lang),
                    onClick = {
                        val result = openFileDialog()
                        if (result != null) {
                            fileName = result.fileName
                            noteText = result.content
                        }
                    }
                )
            }

            // ── Thin divider ──
            HorizontalDivider(
                thickness = 1.dp,
                color = LightGray
            )

            // ── Text area with Scrollbar ──
            val scrollState = rememberScrollState()
            val fontColor = if (MukoTheme.colors.isDark) Color.White else MukoTheme.colors.primary
            
            Box(modifier = Modifier.fillMaxSize()) {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 16.dp) // padding for scrollbar
                        .verticalScroll(scrollState)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    textStyle = TextStyle(
                        fontFamily = gloriaHallelujahFont(),
                        fontSize = 16.sp,
                        color = fontColor
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        cursorColor = fontColor
                    )
                )
                
                VerticalScrollbar(
                    modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight(),
                    adapter = rememberScrollbarAdapter(scrollState)
                )
            }
        }
    }
}

/**
 * Simple text button used in the Notes toolbar (Save, Open).
 * Styled to look like a classic menu-bar item with hover highlight.
 */
@Composable
private fun ToolbarButton(
    text: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(if (isHovered) MukoTheme.colors.hover else androidx.compose.ui.graphics.Color.Transparent)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .hoverable(interactionSource)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontFamily = gloriaHallelujahFont(),
            fontSize = 13.sp,
            color = MukoTheme.colors.text
        )
    }
}

// ── Removed Dialogs ──
