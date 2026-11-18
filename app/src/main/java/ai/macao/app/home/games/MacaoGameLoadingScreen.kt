package ai.macao.app.home.games

import ai.macao.app.R
import ai.macao.app.theme.AppBackground
import ai.macao.app.theme.MindfulBrown
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/**
 * Loading / Splash screen for Macao AI Games.
 * Recreates the exact warm, friendly aesthetic with the Momo owl mascot
 * and playful "MACAO AI GAMES" brand typography.
 */
@Composable
fun MacaoGameLoadingScreen(
    onLoadingComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Gentle floating / breathing animation for the owl mascot
    val infiniteTransition = rememberInfiniteTransition(label = "owlFloat")
    val owlScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "owlScale"
    )

    // Auto-advance after 1800ms
    LaunchedEffect(Unit) {
        delay(1800)
        onLoadingComplete()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFFBF9F5)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        ) {
            // ── Momo Owl Mascot ─────────────────────────────────────────────
            Image(
                painter = painterResource(id = R.drawable.owl_fly),
                contentDescription = "Momo Owl Mascot",
                modifier = Modifier
                    .size(175.dp)
                    .scale(owlScale)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // ── "MACAO AI" with Cyan Blue Dot on "i" ────────────────────────
            val macaoAiText = buildAnnotatedString {
                withStyle(
                    style = SpanStyle(
                        color = Color(0xFFC3A387),
                        fontWeight = FontWeight.Black,
                        fontSize = 42.sp,
                        letterSpacing = 1.5.sp
                    )
                ) {
                    append("MACAO A")
                }
                withStyle(
                    style = SpanStyle(
                        color = Color(0xFF2563EB), // Vibrant blue accent on the 'i'
                        fontWeight = FontWeight.Black,
                        fontSize = 42.sp
                    )
                ) {
                    append("i")
                }
            }

            Text(
                text = macaoAiText,
                fontFamily = FontFamily.SansSerif
            )

            // ── "GAMES" in Bold Dark Brown ──────────────────────────────────
            Text(
                text = "GAMES",
                fontWeight = FontWeight.Black,
                fontSize = 44.sp,
                color = Color(0xFF433022),
                letterSpacing = 2.sp,
                fontFamily = FontFamily.SansSerif
            )

            Spacer(modifier = Modifier.height(48.dp))

            // ── Gentle Loading Indicator ────────────────────────────────────
            LoadingDotsIndicator()
        }
    }
}

@Composable
private fun LoadingDotsIndicator() {
    val infiniteTransition = rememberInfiniteTransition(label = "dots")
    
    val dotAlpha1 by infiniteTransition.animateFloat(
        initialValue = 0.2f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(600, 0), RepeatMode.Reverse),
        label = "dot1"
    )
    val dotAlpha2 by infiniteTransition.animateFloat(
        initialValue = 0.2f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(600, 200), RepeatMode.Reverse),
        label = "dot2"
    )
    val dotAlpha3 by infiniteTransition.animateFloat(
        initialValue = 0.2f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(600, 400), RepeatMode.Reverse),
        label = "dot3"
    )

    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(Color(0xFFC3A387).copy(alpha = dotAlpha1), shape = androidx.compose.foundation.shape.CircleShape)
        )
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(Color(0xFFC3A387).copy(alpha = dotAlpha2), shape = androidx.compose.foundation.shape.CircleShape)
        )
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(Color(0xFFC3A387).copy(alpha = dotAlpha3), shape = androidx.compose.foundation.shape.CircleShape)
        )
    }
}
