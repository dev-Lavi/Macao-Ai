package ai.macao.app.home

import ai.macao.app.R
import ai.macao.app.auth.ClashGroteskFontFamily
import ai.macao.app.data.network.LeaderboardResponse
import ai.macao.app.data.network.LeaderboardTimeframe
import ai.macao.app.data.network.LeaderboardUserItem
import ai.macao.app.home.viewmodel.LeaderboardUiState
import ai.macao.app.home.viewmodel.LeaderboardViewModel
import ai.macao.app.theme.*
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import java.text.NumberFormat
import java.util.Locale

// ─── Color Palette for Leaderboard ───────────────────────────────────────────

private val LeaderboardDarkBrown = Color(0xFF3E271D)
private val LeaderboardPedestalBeige = Color(0xFFD5C2B6)
private val LeaderboardTrayBg = Color(0xFFEFE8E2)
private val LeaderboardMutedText = Color(0xFF8E7E74)
private val LeaderboardCardBg = Color.White
private val LeaderboardActiveDotOrange = Color(0xFFFF7A00)
private val LeaderboardActiveDotBlue = Color(0xFF2979FF)

// ─── Font Configuration ──────────────────────────────────────────────────────

private val fontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage   = "com.google.android.gms",
    certificates      = R.array.com_google_android_gms_fonts_certs,
)

private val LeaderboardInterFont = FontFamily(
    Font(googleFont = GoogleFont("Inter"), fontProvider = fontProvider, weight = FontWeight.Normal),
    Font(googleFont = GoogleFont("Inter"), fontProvider = fontProvider, weight = FontWeight.Medium),
    Font(googleFont = GoogleFont("Inter"), fontProvider = fontProvider, weight = FontWeight.SemiBold),
    Font(googleFont = GoogleFont("Inter"), fontProvider = fontProvider, weight = FontWeight.Bold),
)

// ─── Dashed Border Utility ───────────────────────────────────────────────────

private fun Modifier.dashedBorder(
    color: Color,
    strokeWidth: Dp = 1.2.dp,
    dashLength: Dp = 4.dp,
    gapLength: Dp = 4.dp,
    cornerRadius: Dp = 20.dp,
) = this.drawBehind {
    val strokePx = strokeWidth.toPx()
    val dashPx = dashLength.toPx()
    val gapPx = gapLength.toPx()
    val cornerPx = cornerRadius.toPx()
    drawRoundRect(
        color = color,
        style = Stroke(
            width = strokePx,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(dashPx, gapPx), 0f)
        ),
        cornerRadius = CornerRadius(cornerPx, cornerPx)
    )
}

// ─── Main Leaderboard Screen ─────────────────────────────────────────────────

@Composable
fun LeaderboardScreen(
    viewModel: LeaderboardViewModel,
    selectedTab: HomeTab,
    onTabSelected: (HomeTab) -> Unit,
    onBack: () -> Unit = { onTabSelected(HomeTab.Home) },
    currentLearningLanguage: String = "Japanese",
) {
    val uiState by viewModel.uiState.collectAsState()

    // Trigger refresh when tab is selected or language updates
    LaunchedEffect(selectedTab, currentLearningLanguage) {
        if (selectedTab == HomeTab.Leaderboard) {
            val langCode = when (currentLearningLanguage.lowercase()) {
                "spanish", "es" -> "es"
                "japanese", "ja" -> "ja"
                "english", "en" -> "en"
                "french", "fr" -> "fr"
                "german", "de" -> "de"
                "italian", "it" -> "it"
                "portuguese", "pt" -> "pt"
                "hindi", "hi" -> "hi"
                else -> "ja"
            }
            viewModel.loadLeaderboard(languageCode = langCode)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
    ) {
        when (val state = uiState) {
            is LeaderboardUiState.Loading -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                ) {
                    LeaderboardTopBar(onBack = onBack)
                    Spacer(modifier = Modifier.height(16.dp))
                    TimeframeSelectorStrip(
                        selected = LeaderboardTimeframe.Today,
                        onSelect = { viewModel.setTimeframe(it) }
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = OrangeAccent)
                    }
                }
            }

            is LeaderboardUiState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                ) {
                    LeaderboardTopBar(onBack = onBack)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Image(
                                painter = painterResource(id = R.drawable.owl_shy),
                                contentDescription = "Error",
                                modifier = Modifier.size(130.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Unable to load leaderboard",
                                fontFamily = ClashGroteskFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = MindfulBrown
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = state.message,
                                fontFamily = LeaderboardInterFont,
                                fontSize = 13.sp,
                                color = MindfulBrown60,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(18.dp))
                            Button(
                                onClick = { viewModel.refresh() },
                                colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent),
                                shape = RoundedCornerShape(24.dp)
                            ) {
                                Text("Retry", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            is LeaderboardUiState.Success -> {
                val data = state.data
                val topThree = data.topThree
                val rankFourPlus = data.leaderboard

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding(),
                    contentPadding = PaddingValues(bottom = 100.dp)
                ) {
                    // 1. Top Bar
                    item {
                        LeaderboardTopBar(onBack = onBack)
                        Spacer(modifier = Modifier.height(14.dp))
                    }

                    // 2. Timeframe Selector Strip ("Today", "This week", "All time")
                    item {
                        TimeframeSelectorStrip(
                            selected = state.selectedTimeframe,
                            onSelect = { viewModel.setTimeframe(it) }
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                    }

                    // 3. Top 3 Podium View
                    item {
                        if (topThree.isNotEmpty()) {
                            PodiumSection(topThree = topThree)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // 4. Ranks 4+ List Section Tray
                    item {
                        RankListHeader()
                    }

                    // 5. Leaderboard Items (Rank 4 and above)
                    if (rankFourPlus.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(LeaderboardTrayBg)
                                    .padding(vertical = 40.dp, horizontal = 24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Complete lessons to see your rank rise!",
                                    fontFamily = LeaderboardInterFont,
                                    fontSize = 14.sp,
                                    color = LeaderboardMutedText
                                )
                            }
                        }
                    } else {
                        itemsIndexed(rankFourPlus) { index, item ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(LeaderboardTrayBg)
                                    .padding(horizontal = 16.dp, vertical = 5.dp)
                            ) {
                                LeaderboardCardItem(item = item)
                            }
                        }

                        // Tray bottom round padding
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(24.dp)
                                    .background(
                                        LeaderboardTrayBg,
                                        shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                                    )
                            )
                        }
                    }
                }
            }
        }

        // Floating Bottom Navigation Bar
        BottomNavBar(
            selectedTab = selectedTab,
            onTabSelected = onTabSelected,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

// ─── 1. Top Bar ──────────────────────────────────────────────────────────────

@Composable
private fun LeaderboardTopBar(onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Circular back button with outline
        Box(
            modifier = Modifier
                .size(46.dp)
                .shadow(
                    elevation = 2.dp,
                    shape = CircleShape,
                    ambientColor = MindfulBrown.copy(alpha = 0.05f),
                    spotColor = MindfulBrown.copy(alpha = 0.08f)
                )
                .clip(CircleShape)
                .background(Color.White)
                .border(1.dp, MindfulBrown10, CircleShape)
                .clickable { onBack() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.back),
                contentDescription = "Back",
                tint = MindfulBrown,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = "Leaderboard",
            fontFamily = ClashGroteskFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            color = MindfulBrown
        )
    }
}

// ─── 2. Timeframe Selector Strip ─────────────────────────────────────────────

@Composable
private fun TimeframeSelectorStrip(
    selected: LeaderboardTimeframe,
    onSelect: (LeaderboardTimeframe) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LeaderboardTimeframe.values().forEach { timeframe ->
            val isSelected = timeframe == selected
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(22.dp))
                    .then(
                        if (isSelected) {
                            Modifier
                                .dashedBorder(
                                    color = LeaderboardDarkBrown,
                                    strokeWidth = 1.3.dp,
                                    dashLength = 4.dp,
                                    gapLength = 4.dp,
                                    cornerRadius = 22.dp
                                )
                                .background(Color.White, RoundedCornerShape(22.dp))
                        } else {
                            Modifier
                                .shadow(
                                    elevation = 1.dp,
                                    shape = RoundedCornerShape(22.dp),
                                    ambientColor = MindfulBrown.copy(alpha = 0.03f),
                                    spotColor = MindfulBrown.copy(alpha = 0.05f)
                                )
                                .background(Color.White, RoundedCornerShape(22.dp))
                        }
                    )
                    .clickable { onSelect(timeframe) }
                    .padding(horizontal = 18.dp, vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = timeframe.label,
                    fontFamily = LeaderboardInterFont,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    fontSize = 13.5.sp,
                    color = if (isSelected) LeaderboardDarkBrown else LeaderboardMutedText
                )
            }
        }
    }
}

// ─── 3. Top 3 Podium View ────────────────────────────────────────────────────

@Composable
private fun PodiumSection(topThree: List<LeaderboardUserItem>) {
    val first = topThree.find { it.rank == 1 } ?: topThree.getOrNull(0)
    val second = topThree.find { it.rank == 2 } ?: topThree.getOrNull(1)
    val third = topThree.find { it.rank == 3 } ?: topThree.getOrNull(2)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.Bottom
    ) {
        // Rank 2 (Left)
        if (second != null) {
            PodiumColumn(
                item = second,
                rankNumber = "2",
                pedestalHeight = 110.dp,
                pedestalWidth = 92.dp,
                pedestalColor = LeaderboardPedestalBeige,
                avatarSize = 56.dp,
                isWinner = false,
                pedestalShape = RoundedCornerShape(topStart = 24.dp, topEnd = 0.dp),
                modifier = Modifier.weight(1f)
            )
        } else {
            Spacer(modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.width(6.dp))

        // Rank 1 (Center - Winner with Crown)
        if (first != null) {
            PodiumColumn(
                item = first,
                rankNumber = "1",
                pedestalHeight = 145.dp,
                pedestalWidth = 104.dp,
                pedestalColor = LeaderboardDarkBrown,
                avatarSize = 64.dp,
                isWinner = true,
                pedestalShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 16.dp, bottomEnd = 16.dp),
                modifier = Modifier.weight(1.15f)
            )
        }

        Spacer(modifier = Modifier.width(6.dp))

        // Rank 3 (Right)
        if (third != null) {
            PodiumColumn(
                item = third,
                rankNumber = "3",
                pedestalHeight = 92.dp,
                pedestalWidth = 92.dp,
                pedestalColor = LeaderboardPedestalBeige,
                avatarSize = 56.dp,
                isWinner = false,
                pedestalShape = RoundedCornerShape(topStart = 0.dp, topEnd = 24.dp),
                modifier = Modifier.weight(1f)
            )
        } else {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun PodiumColumn(
    item: LeaderboardUserItem,
    rankNumber: String,
    pedestalHeight: Dp,
    pedestalWidth: Dp,
    pedestalColor: Color,
    avatarSize: Dp,
    isWinner: Boolean,
    pedestalShape: RoundedCornerShape,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Points Badge (Dual dot + formatted points)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(LeaderboardActiveDotOrange)
            )
            Spacer(modifier = Modifier.width(2.dp))
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(LeaderboardActiveDotBlue)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = formatPoints(item.points),
                fontFamily = LeaderboardInterFont,
                fontWeight = FontWeight.Bold,
                fontSize = if (isWinner) 13.5.sp else 12.sp,
                color = LeaderboardDarkBrown
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // User Avatar with Crown overlay for winner
        Box(
            modifier = Modifier.size(avatarSize + 16.dp),
            contentAlignment = Alignment.Center
        ) {
            // Avatar Circle
            Box(
                modifier = Modifier
                    .size(avatarSize)
                    .clip(CircleShape)
                    .border(2.dp, Color.White, CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF8D6E63), Color(0xFF5D4037))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (item.photoUrl.isNotBlank()) {
                    AsyncImage(
                        model = item.photoUrl,
                        contentDescription = item.displayName,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Text(
                        text = item.displayName.take(1).uppercase(),
                        fontFamily = ClashGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (isWinner) 22.sp else 18.sp,
                        color = Color.White
                    )
                }
            }

            // Winner Crown badge (crown.xml) at top-right
            if (isWinner) {
                Icon(
                    painter = painterResource(id = R.drawable.crown),
                    contentDescription = "Leader Crown",
                    tint = Color.Unspecified,
                    modifier = Modifier
                        .size(28.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 2.dp, y = (-4).dp)
                        .rotate(15f)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Pedestal Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(pedestalHeight)
                .clip(pedestalShape)
                .background(pedestalColor),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = rankNumber,
                fontFamily = ClashGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (isWinner) 44.sp else 36.sp,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // User Name Container
        if (isWinner) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(LeaderboardDarkBrown)
                    .padding(vertical = 5.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = item.displayName,
                    fontFamily = LeaderboardInterFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.5.sp,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else {
            Text(
                text = item.displayName,
                fontFamily = LeaderboardInterFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = LeaderboardDarkBrown,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// ─── 4. Ranks 4+ List Header ─────────────────────────────────────────────────

@Composable
private fun RankListHeader() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
            .background(LeaderboardTrayBg)
            .padding(top = 12.dp, bottom = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        // Little curved pill handle
        Box(
            modifier = Modifier
                .width(36.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color(0xFF8E7E74).copy(alpha = 0.35f))
        )
    }
}

// ─── 5. Rank 4+ Card Item ────────────────────────────────────────────────────

@Composable
private fun LeaderboardCardItem(item: LeaderboardUserItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 2.dp,
                shape = RoundedCornerShape(18.dp),
                ambientColor = MindfulBrown.copy(alpha = 0.05f),
                spotColor = MindfulBrown.copy(alpha = 0.08f)
            )
            .clip(RoundedCornerShape(18.dp))
            .background(LeaderboardCardBg)
            .then(
                if (item.isCurrentUser) {
                    Modifier.border(1.5.dp, OrangeAccent, RoundedCornerShape(18.dp))
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Two-digit Rank ("04", "05", "06", ...)
        Box(
            modifier = Modifier
                .width(32.dp)
                .padding(end = 4.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = String.format("%02d", item.rank),
                fontFamily = LeaderboardInterFont,
                fontWeight = FontWeight.Medium,
                fontSize = 13.5.sp,
                color = LeaderboardMutedText
            )
        }

        // Circular Avatar
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF8D6E63), Color(0xFF5D4037))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            if (item.photoUrl.isNotBlank()) {
                AsyncImage(
                    model = item.photoUrl,
                    contentDescription = item.displayName,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Text(
                    text = item.displayName.take(1).uppercase(),
                    fontFamily = ClashGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Display Name & Points
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = item.displayName,
                fontFamily = LeaderboardInterFont,
                fontWeight = FontWeight.Bold,
                fontSize = 14.5.sp,
                color = LeaderboardDarkBrown,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${formatPoints(item.points)} points",
                fontFamily = LeaderboardInterFont,
                fontWeight = FontWeight.Normal,
                fontSize = 12.5.sp,
                color = LeaderboardMutedText
            )
        }

        // Country Flag (Emoji)
        Text(
            text = item.countryFlag,
            fontSize = 22.sp,
            modifier = Modifier.padding(horizontal = 10.dp)
        )

        // Rank Change Indicator (rank_increase.xml or rank_down.xml)
        val isRankUp = item.rankChange >= 0
        Icon(
            painter = painterResource(
                id = if (isRankUp) R.drawable.rank_increase else R.drawable.rank_down
            ),
            contentDescription = if (isRankUp) "Rank Up" else "Rank Down",
            tint = Color.Unspecified, // Retains vector fill: #4B3425 for increase, #FF5252 for down
            modifier = Modifier.size(18.dp)
        )
    }
}

// ─── Helpers ─────────────────────────────────────────────────────────────────

private fun formatPoints(points: Int): String {
    return NumberFormat.getNumberInstance(Locale.US).format(points)
}

