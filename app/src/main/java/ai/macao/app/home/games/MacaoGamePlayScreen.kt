package ai.macao.app.home.games

import ai.macao.app.R
import ai.macao.app.home.audio.TextToSpeechManager
import ai.macao.app.home.audio.TextToSpeechManagerImpl
import ai.macao.app.theme.*
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Interactive Duolingo-style "Guess the Object" vocabulary game screen.
 * Shows native script, romanization, pronunciation audio, and a 2x2 grid of 4 object picture cards.
 */
@Composable
fun MacaoGamePlayScreen(
    languageCode: String,
    onExitGame: () -> Unit,
    onGameComplete: (xpEarned: Int, accuracy: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val ttsManager: TextToSpeechManager = remember { TextToSpeechManagerImpl(context) }
    DisposableEffect(Unit) {
        onDispose { ttsManager.shutdown() }
    }

    // ── Session state ────────────────────────────────────────────────────────
    var questions by remember { mutableStateOf(MacaoGameRepository.generateGameSession(5)) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOptionId by remember { mutableStateOf<String?>(null) }
    var isChecked by remember { mutableStateOf(false) }
    var isCorrect by remember { mutableStateOf(false) }
    var correctCount by remember { mutableIntStateOf(0) }
    var isSessionComplete by remember { mutableStateOf(false) }

    val currentQuestion = questions.getOrNull(currentIndex)

    // Pronounce the target word automatically upon opening each question
    LaunchedEffect(currentIndex, isSessionComplete) {
        if (!isSessionComplete && currentQuestion != null) {
            val translation = currentQuestion.target.getTranslation(languageCode)
            ttsManager.speak(translation.nativeScript, languageCode, slowMode = false)
        }
    }

    if (isSessionComplete) {
        GameCompletionView(
            totalQuestions = questions.size,
            correctCount = correctCount,
            onPlayAgain = {
                questions = MacaoGameRepository.generateGameSession(5)
                currentIndex = 0
                selectedOptionId = null
                isChecked = false
                isCorrect = false
                correctCount = 0
                isSessionComplete = false
            },
            onFinish = {
                val xpEarned = correctCount * 10
                val accuracy = ((correctCount.toFloat() / questions.size.toFloat()) * 100).toInt()
                onGameComplete(xpEarned, accuracy)
            }
        )
        return
    }

    if (currentQuestion == null) return

    val targetTranslation = currentQuestion.target.getTranslation(languageCode)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFFBF9F5))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 100.dp) // Leave room for bottom bar
        ) {
            // ── 1. Top Header with Progress Bar ──────────────────────────────
            GameTopBar(
                currentIndex = currentIndex,
                totalCount = questions.size,
                onCloseClick = onExitGame
            )

            Spacer(modifier = Modifier.height(16.dp))

            // ── 2. Word Card & Audio Prompt ──────────────────────────────────
            WordPromptCard(
                nativeScript = targetTranslation.nativeScript,
                romanization = targetTranslation.romanization,
                meaning = targetTranslation.meaning,
                onAudioClick = {
                    ttsManager.speak(targetTranslation.nativeScript, languageCode, slowMode = false)
                },
                onSlowAudioClick = {
                    ttsManager.speak(targetTranslation.nativeScript, languageCode, slowMode = true)
                }
            )

            Spacer(modifier = Modifier.height(20.dp))

            // ── 3. 2x2 Picture Options Grid ──────────────────────────────────
            Text(
                text = "Select the matching picture",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = MindfulBrown60,
                modifier = Modifier.padding(horizontal = 24.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            PictureOptionsGrid(
                options = currentQuestion.options,
                selectedOptionId = selectedOptionId,
                targetId = currentQuestion.target.id,
                isChecked = isChecked,
                languageCode = languageCode,
                ttsManager = ttsManager,
                onOptionSelect = { option ->
                    if (!isChecked) {
                        selectedOptionId = option.id
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 20.dp)
            )
        }

        // ── 4. Duolingo-style Bottom Action / Feedback Banner ────────────────
        DuolingoFeedbackBar(
            selectedOptionId = selectedOptionId,
            isChecked = isChecked,
            isCorrect = isCorrect,
            targetTranslation = targetTranslation,
            targetDrawableRes = currentQuestion.target.drawableRes,
            onCheckClick = {
                if (selectedOptionId != null && !isChecked) {
                    val correct = selectedOptionId == currentQuestion.target.id
                    isCorrect = correct
                    if (correct) correctCount++
                    isChecked = true
                }
            },
            onContinueClick = {
                if (currentIndex + 1 < questions.size) {
                    currentIndex++
                    selectedOptionId = null
                    isChecked = false
                    isCorrect = false
                } else {
                    isSessionComplete = true
                }
            },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

// ─── Header with animated progress bar ───────────────────────────────────────

@Composable
private fun GameTopBar(
    currentIndex: Int,
    totalCount: Int,
    onCloseClick: () -> Unit
) {
    val progress by animateFloatAsState(
        targetValue = (currentIndex + 1).toFloat() / totalCount.toFloat(),
        animationSpec = tween(400),
        label = "progress"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Exit button
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color.White)
                .clickable(onClick = onCloseClick),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "✕",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MindfulBrown
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Duolingo-style linear progress bar
        Box(
            modifier = Modifier
                .weight(1f)
                .height(14.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFFE5E0D8))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progress)
                    .clip(RoundedCornerShape(8.dp))
                    .background(OrangeAccent)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        // XP / Step indicator
        Text(
            text = "${currentIndex + 1}/$totalCount",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MindfulBrown80
        )
    }
}

// ─── Word Card Prompt with Speakers ──────────────────────────────────────────

@Composable
private fun WordPromptCard(
    nativeScript: String,
    romanization: String,
    meaning: String,
    onAudioClick: () -> Unit,
    onSlowAudioClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "What is this object?",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = OrangeAccent,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Main Native Script
            Text(
                text = nativeScript,
                fontSize = 34.sp,
                fontWeight = FontWeight.Black,
                color = MindfulBrown,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Romanization & English Meaning
            Text(
                text = "$romanization • \"$meaning\"",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = MindfulBrown60,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Pronunciation Listen Buttons
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Normal Listen
                Button(
                    onClick = onAudioClick,
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFF2E6)),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(text = "🔊 Listen", color = OrangeAccent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }

                // Slow Mode
                Button(
                    onClick = onSlowAudioClick,
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF3EFEA)),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(text = "🐢 Slow", color = MindfulBrown80, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                }
            }
        }
    }
}

// ─── 2x2 Picture Grid ────────────────────────────────────────────────────────

@Composable
private fun PictureOptionsGrid(
    options: List<GameObject>,
    selectedOptionId: String?,
    targetId: String,
    isChecked: Boolean,
    languageCode: String,
    ttsManager: TextToSpeechManager,
    onOptionSelect: (GameObject) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Row 1
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            options.getOrNull(0)?.let { obj ->
                PictureCard(
                    gameObject = obj,
                    isSelected = selectedOptionId == obj.id,
                    isTarget = obj.id == targetId,
                    isChecked = isChecked,
                    languageCode = languageCode,
                    ttsManager = ttsManager,
                    onClick = { onOptionSelect(obj) },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
            options.getOrNull(1)?.let { obj ->
                PictureCard(
                    gameObject = obj,
                    isSelected = selectedOptionId == obj.id,
                    isTarget = obj.id == targetId,
                    isChecked = isChecked,
                    languageCode = languageCode,
                    ttsManager = ttsManager,
                    onClick = { onOptionSelect(obj) },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
        }

        // Row 2
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            options.getOrNull(2)?.let { obj ->
                PictureCard(
                    gameObject = obj,
                    isSelected = selectedOptionId == obj.id,
                    isTarget = obj.id == targetId,
                    isChecked = isChecked,
                    languageCode = languageCode,
                    ttsManager = ttsManager,
                    onClick = { onOptionSelect(obj) },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
            options.getOrNull(3)?.let { obj ->
                PictureCard(
                    gameObject = obj,
                    isSelected = selectedOptionId == obj.id,
                    isTarget = obj.id == targetId,
                    isChecked = isChecked,
                    languageCode = languageCode,
                    ttsManager = ttsManager,
                    onClick = { onOptionSelect(obj) },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
        }
    }
}

@Composable
private fun PictureCard(
    gameObject: GameObject,
    isSelected: Boolean,
    isTarget: Boolean,
    isChecked: Boolean,
    languageCode: String,
    ttsManager: TextToSpeechManager,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = when {
        isChecked && isTarget -> Color(0xFF58CC02) // Green for correct target
        isChecked && isSelected && !isTarget -> Color(0xFFEA2B2B) // Red for selected wrong answer
        isSelected -> OrangeAccent
        else -> Color(0xFFE5E0D8)
    }

    val borderWidth = if (isSelected || (isChecked && isTarget)) 3.dp else 1.5.dp
    val elevation = if (isSelected) 6.dp else 1.dp

    Card(
        modifier = modifier
            .shadow(elevation, RoundedCornerShape(20.dp), ambientColor = MindfulBrown.copy(0.12f))
            .border(borderWidth, borderColor, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .clickable {
                onClick()
                // Speak the tapped item's name so user hears its vocabulary too!
                val trans = gameObject.getTranslation(languageCode)
                ttsManager.speak(trans.nativeScript, languageCode, slowMode = false)
            },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = gameObject.drawableRes),
                contentDescription = gameObject.id,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        }
    }
}

// ─── Duolingo-style Bottom Feedback Banner ───────────────────────────────────

@Composable
private fun DuolingoFeedbackBar(
    selectedOptionId: String?,
    isChecked: Boolean,
    isCorrect: Boolean,
    targetTranslation: ObjectTranslation,
    targetDrawableRes: Int,
    onCheckClick: () -> Unit,
    onContinueClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = if (isChecked) {
            if (isCorrect) Color(0xFFD7FFB8) else Color(0xFFFFDFE0)
        } else Color.White,
        shadowElevation = 12.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            if (isChecked) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Feedback Icon Circle
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (isCorrect) Color(0xFF58CC02) else Color(0xFFEA2B2B)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isCorrect) "✓" else "✕",
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 20.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isCorrect) "Amazing! 🎉" else "Correct Answer:",
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = if (isCorrect) Color(0xFF2E7D32) else Color(0xFFC62828)
                        )
                        Text(
                            text = "${targetTranslation.nativeScript} (${targetTranslation.romanization}) • ${targetTranslation.meaning}",
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            color = MindfulBrown
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
            }

            // Action Button
            val buttonColor = when {
                isChecked && isCorrect -> Color(0xFF58CC02)
                isChecked && !isCorrect -> Color(0xFFEA2B2B)
                selectedOptionId != null -> OrangeAccent
                else -> Color(0xFFE5E0D8)
            }

            val buttonTextColor = if (selectedOptionId != null || isChecked) Color.White else MindfulBrown40

            Button(
                onClick = {
                    if (!isChecked) onCheckClick() else onContinueClick()
                },
                enabled = selectedOptionId != null || isChecked,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = buttonColor,
                    disabledContainerColor = Color(0xFFE5E0D8)
                )
            ) {
                Text(
                    text = when {
                        !isChecked -> "CHECK"
                        isCorrect -> "CONTINUE"
                        else -> "GOT IT"
                    },
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp,
                    color = buttonTextColor,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

// ─── Game Completion Summary View ───────────────────────────────────────────

@Composable
private fun GameCompletionView(
    totalQuestions: Int,
    correctCount: Int,
    onPlayAgain: () -> Unit,
    onFinish: () -> Unit
) {
    val accuracy = ((correctCount.toFloat() / totalQuestions.toFloat()) * 100).toInt()
    val xpEarned = correctCount * 10

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFBF9F5))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.owl_celebrate),
                contentDescription = "Mascot Celebration",
                modifier = Modifier.size(180.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Game Complete! 🏆",
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                color = MindfulBrown
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "You're building strong vocabulary recognition!",
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = MindfulBrown60,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Stats Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "+$xpEarned XP", fontWeight = FontWeight.Black, fontSize = 24.sp, color = OrangeAccent)
                        Text(text = "Earned", fontSize = 12.sp, color = MindfulBrown60)
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(40.dp)
                            .background(Color(0xFFE5E0D8))
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "$accuracy%", fontWeight = FontWeight.Black, fontSize = 24.sp, color = Color(0xFF2E7D32))
                        Text(text = "Accuracy", fontSize = 12.sp, color = MindfulBrown60)
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(40.dp)
                            .background(Color(0xFFE5E0D8))
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "$correctCount/$totalQuestions", fontWeight = FontWeight.Black, fontSize = 24.sp, color = MindfulBrown)
                        Text(text = "Correct", fontSize = 12.sp, color = MindfulBrown60)
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = onFinish,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent)
            ) {
                Text(text = "Finish & Return", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onPlayAgain,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(text = "Play Another Round", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MindfulBrown)
            }
        }
    }
}
