package org.example.project

import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import muko.shared.generated.resources.*
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/**
 * Sub-pages managed internally by the CreditScreen.
 */
private enum class CreditPage {
    OUR_TEAM,
    SPECIAL_THANKS
}

@Composable
fun CreditScreen(onBack: () -> Unit) {
    val appState = LocalAppState.current
    val language = appState.language

    var currentPage by remember { mutableStateOf(CreditPage.OUR_TEAM) }

    TexturedBackground {
        AnimatedContent(
            targetState = currentPage,
            transitionSpec = {
                val direction = if (targetState.ordinal > initialState.ordinal) {
                    slideInHorizontally { it } + fadeIn() togetherWith
                            slideOutHorizontally { -it } + fadeOut()
                } else {
                    slideInHorizontally { -it } + fadeIn() togetherWith
                            slideOutHorizontally { it } + fadeOut()
                }
                direction
            },
            label = "CreditPageTransition",
            modifier = Modifier.fillMaxSize()
        ) { page ->
            when (page) {
                CreditPage.OUR_TEAM -> OurTeamPage(
                    language = language,
                    onBack = onBack,
                    onNext = { currentPage = CreditPage.SPECIAL_THANKS }
                )
                CreditPage.SPECIAL_THANKS -> SpecialThanksCreditsPage(
                    language = language,
                    onBack = onBack,
                    onPrevious = { currentPage = CreditPage.OUR_TEAM }
                )
            }
        }
    }
}

// ── Sub-page 1: OUR TEAM ───────────────────────────────────────────────────────

@Composable
private fun OurTeamPage(
    language: Language,
    onBack: () -> Unit,
    onNext: () -> Unit
) {
    data class TeamMember(val imageRes: DrawableResource, val name: String)

    val row1 = listOf(
        TeamMember(Res.drawable.alfian, "ALFIAN"),
        TeamMember(Res.drawable.azzam, "AZZAM"),
        TeamMember(Res.drawable.fifka, "FIFKA")
    )
    val row2 = listOf(
        TeamMember(Res.drawable.fitri, "FITRI"),
        TeamMember(Res.drawable.fathi, "FATHI")
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Back button – top left
        MukoIconButton(
            drawableRes = Res.drawable.back,
            contentDescription = "Back",
            onClick = onBack,
            withBorder = true,
            size = 44,
            iconSize = 24,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
        )

        // Main content – centered
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 16.dp, bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Heading
            Text(
                text = Strings.get("our_team", language),
                fontFamily = gloriaHallelujahFont(),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = if (MukoTheme.colors.isDark) Color.White else MukoTheme.colors.primary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Row 1: 3 members
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Top
            ) {
                row1.forEach { member ->
                    CreditMemberCard(
                        imageRes = member.imageRes,
                        name = member.name,
                        imageHeight = 160
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Row 2: 2 members, centered
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.Top
            ) {
                Spacer(modifier = Modifier.width(32.dp))
                row2.forEach { member ->
                    CreditMemberCard(
                        imageRes = member.imageRes,
                        name = member.name,
                        imageHeight = 150
                    )
                    Spacer(modifier = Modifier.width(32.dp))
                }
            }
        }

        // Next button – right center
        MukoIconButton(
            drawableRes = Res.drawable.chevron_right,
            contentDescription = "Next",
            onClick = onNext,
            withBorder = true,
            size = 44,
            iconSize = 24,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 16.dp)
        )
    }
}

/**
 * Single team member card: image (no circle clip) with name below.
 */
@Composable
private fun CreditMemberCard(
    imageRes: DrawableResource,
    name: String,
    imageHeight: Int
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(horizontal = 8.dp)
    ) {
        Image(
            painter = painterResource(imageRes),
            contentDescription = name,
            modifier = Modifier.height(imageHeight.dp),
            contentScale = ContentScale.Fit
        )

        Text(
            text = name,
            fontFamily = gloriaHallelujahFont(),
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = if (MukoTheme.colors.isDark) Color.White else MukoTheme.colors.primary,
            textAlign = TextAlign.Center
        )
    }
}

// ── Sub-page 2: Special Thanks ─────────────────────────────────────────────────

@Composable
private fun SpecialThanksCreditsPage(
    language: Language,
    onBack: () -> Unit,
    onPrevious: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Back button – top left
        MukoIconButton(
            drawableRes = Res.drawable.back,
            contentDescription = "Back",
            onClick = onBack,
            withBorder = true,
            size = 44,
            iconSize = 24,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
        )

        // Heading
        Text(
            text = Strings.get("special_thanks", language),
            fontFamily = gloriaHallelujahFont(),
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = if (MukoTheme.colors.isDark) Color.White else MukoTheme.colors.primary,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 32.dp)
        )

        // Main content – centered
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 48.dp)
                .padding(top = 64.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Font credit
            Text(
                text = Strings.get("font_credit", language),
                fontFamily = gloriaHallelujahFont(),
                fontSize = 18.sp,
                color = if (MukoTheme.colors.isDark) Color.White else MukoTheme.colors.primary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Background credit
            Text(
                text = Strings.get("bg_credit", language),
                fontFamily = gloriaHallelujahFont(),
                fontSize = 18.sp,
                color = if (MukoTheme.colors.isDark) Color.White else MukoTheme.colors.primary,
                textAlign = TextAlign.Center
            )
        }

        // Previous button – left center
        MukoIconButton(
            drawableRes = Res.drawable.chevron_left,
            contentDescription = "Previous",
            onClick = onPrevious,
            withBorder = true,
            size = 44,
            iconSize = 24,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 16.dp)
        )
    }
}
