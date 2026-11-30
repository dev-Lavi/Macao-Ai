package ai.macao.app.home

import ai.macao.app.data.LanguageRegistry
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import ai.macao.app.R
import ai.macao.app.auth.ClashGroteskFontFamily
import ai.macao.app.home.audio.SpeechRecognizerManager
import ai.macao.app.home.audio.SpeechRecognizerManagerImpl
import ai.macao.app.home.audio.TextToSpeechManager
import ai.macao.app.home.audio.TextToSpeechManagerImpl
import ai.macao.app.home.data.*
import ai.macao.app.theme.*
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/**
 * Situation-Based Language Learning Screen for Missions (e.g. Mission 1: The Airport).
 * Reuses the existing design language, TTS, and Speech Recognition engines.
 */
@Composable
fun SituationMissionScreen(
    missionData: MissionData,
    languageCode: String,
    onMissionComplete: (xpEarned: Int, accuracy: Double) -> Unit,
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val ttsManager = remember { TextToSpeechManagerImpl(context) }
    val speechManager = remember { SpeechRecognizerManagerImpl(context) }

    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var pendingMicAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasAudioPermission = isGranted
        if (isGranted) {
            pendingMicAction?.invoke()
        }
        pendingMicAction = null
    }

    val requestAudioPermissionAndRun: (() -> Unit) -> Unit = { action ->
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            hasAudioPermission = true
            action()
        } else {
            pendingMicAction = action
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            ttsManager.shutdown()
            speechManager.destroy()
        }
    }

    val initialStep = SituationStepType.SCENE_INTRO
    var currentStepType by remember(missionData.id) { mutableStateOf(initialStep) }

    // State variables for individual steps
    var selectedDialogueOptionId by remember { mutableStateOf<String?>(missionData.getDialogueOptions().firstOrNull()?.id ?: "d0") }
    var currentPlaceIndex by remember { mutableIntStateOf(0) }
    var selectedPackingIds by remember { mutableStateOf(setOf<String>()) }
    var speakingState by remember { mutableStateOf(SpeechPracticeState.IDLE) }
    var spokenTranscript by remember { mutableStateOf("") }
    var mistakeCount by remember(missionData.id) { mutableIntStateOf(0) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AppBackground)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        when (currentStepType) {
            SituationStepType.SCENE_INTRO,
            SituationStepType.HOTEL_RECEPTION,
            SituationStepType.PHARMACY_COUNTER,
            SituationStepType.INTRO -> {
                MissionSceneStep(
                    mission = missionData,
                    selectedOptionId = selectedDialogueOptionId,
                    languageCode = languageCode,
                    ttsManager = ttsManager,
                    onSelectOption = { option ->
                        selectedDialogueOptionId = option.id
                        ttsManager.speak(option.targetText, languageCode)
                    },
                    onListenScene = {
                        ttsManager.speak(missionData.getSceneAudioText(), languageCode)
                    },
                    onContinue = {
                        if (missionData.places.isNotEmpty()) {
                            currentPlaceIndex = 0
                            currentStepType = SituationStepType.PRONUNCIATION_PRACTICE
                        } else {
                            currentStepType = SituationStepType.VERIFICATION_GRID
                        }
                    },
                    onBackClick = onCancelClick
                )
            }

            SituationStepType.PRONUNCIATION_PRACTICE,
            SituationStepType.LEARN_PLACES -> {
                MissionPronunciationStep(
                    mission = missionData,
                    places = missionData.places,
                    currentIndex = currentPlaceIndex,
                    languageCode = languageCode,
                    ttsManager = ttsManager,
                    speechManager = speechManager,
                    onRequestAudioPermission = requestAudioPermissionAndRun,
                    onNextPlace = {
                        if (currentPlaceIndex < missionData.places.lastIndex) {
                            currentPlaceIndex++
                        } else {
                            currentStepType = SituationStepType.VERIFICATION_GRID
                        }
                    },
                    onBackClick = {
                        if (currentPlaceIndex > 0) {
                            currentPlaceIndex--
                        } else {
                            currentStepType = SituationStepType.SCENE_INTRO
                        }
                    }
                )
            }

            SituationStepType.VERIFICATION_GRID,
            SituationStepType.HOTEL_VERIFICATION,
            SituationStepType.PHARMACY_VERIFICATION,
            SituationStepType.PACKING -> {
                MissionVerificationStep(
                    mission = missionData,
                    items = missionData.packingItems,
                    selectedIds = selectedPackingIds,
                    languageCode = languageCode,
                    ttsManager = ttsManager,
                    speechManager = speechManager,
                    onRequestAudioPermission = requestAudioPermissionAndRun,
                    onToggleItem = { item ->
                        val newSet = if (selectedPackingIds.contains(item.id)) {
                            selectedPackingIds - item.id
                        } else {
                            selectedPackingIds + item.id
                        }
                        selectedPackingIds = newSet
                        ttsManager.speak(item.targetName, languageCode)
                    },
                    onListenHost = {
                        ttsManager.speak(missionData.getHostDialogue(), languageCode)
                    },
                    onVerifyAndContinue = {
                        currentStepType = SituationStepType.SPEAKING_CHALLENGE
                    },
                    onBackClick = {
                        currentStepType = if (missionData.places.isNotEmpty()) {
                            SituationStepType.PRONUNCIATION_PRACTICE
                        } else {
                            SituationStepType.SCENE_INTRO
                        }
                    }
                )
            }

            SituationStepType.SPEAKING_CHALLENGE,
            SituationStepType.HOTEL_SPEAKING,
            SituationStepType.PHARMACY_SPEAKING -> {
                MissionSpeakingStep(
                    mission = missionData,
                    challenge = missionData.speakingChallenge,
                    practiceState = speakingState,
                    spokenTranscript = spokenTranscript,
                    languageCode = languageCode,
                    ttsManager = ttsManager,
                    speechManager = speechManager,
                    onMicClick = {
                        if (speakingState == SpeechPracticeState.IDLE || speakingState == SpeechPracticeState.INCORRECT) {
                            requestAudioPermissionAndRun {
                                speakingState = SpeechPracticeState.LISTENING
                                speechManager.startListening(
                                    languageCode = languageCode,
                                    onPartialResult = { partial ->
                                        spokenTranscript = partial
                                    },
                                    onFinalResult = { finalResult ->
                                        spokenTranscript = finalResult
                                        speakingState = SpeechPracticeState.PROCESSING
                                        val isMatch = validateBeginnerSpeech(finalResult, missionData.speakingChallenge.phrase)
                                        if (isMatch) {
                                            speakingState = SpeechPracticeState.CORRECT
                                        } else {
                                            mistakeCount++
                                            speakingState = SpeechPracticeState.INCORRECT
                                        }
                                    },
                                    onError = {
                                        mistakeCount++
                                        speakingState = SpeechPracticeState.INCORRECT
                                    }
                                )
                            }
                        } else if (speakingState == SpeechPracticeState.CORRECT) {
                            currentStepType = SituationStepType.MISSION_COMPLETE
                        }
                    },
                    onSkipSpeaking = {
                        mistakeCount++
                        currentStepType = SituationStepType.MISSION_COMPLETE
                    },
                    onBackClick = {
                        currentStepType = SituationStepType.VERIFICATION_GRID
                    }
                )
            }

            SituationStepType.MISSION_COMPLETE -> {
                MissionCompleteStep(
                    summary = missionData.summary,
                    onReturnHome = {
                        val accuracy = if (mistakeCount == 0) 100.0 else (100.0 - mistakeCount * 10.0).coerceIn(50.0, 85.0)
                        val xpEarned = if (mistakeCount == 0) 90 else (90 - mistakeCount * 10).coerceIn(30, 80)
                        onMissionComplete(xpEarned, accuracy)
                    }
                )
            }

            SituationStepType.LISTENING_ANNOUNCEMENT,
            SituationStepType.FIND_SEAT -> {
                currentStepType = SituationStepType.SPEAKING_CHALLENGE
            }
        }
    }
}

/**
 * Accurate speech validator that compares spoken audio against primary target and parenthetical romaji.
 */
private fun validateBeginnerSpeech(spoken: String, target: String): Boolean {
    if (spoken.isBlank() || target.isBlank()) return false

    val primaryTarget = target.substringBefore("(").trim()
    val romajiTarget = if (target.contains("(")) {
        target.substringAfter("(").substringBefore(")").trim()
    } else ""

    val cleanSpoken = spoken.lowercase().replace(Regex("[^\\p{L}\\p{N}\\s]"), "").trim()
    val cleanPrimary = primaryTarget.lowercase().replace(Regex("[^\\p{L}\\p{N}\\s]"), "").trim()
    val cleanRomaji = romajiTarget.lowercase().replace(Regex("[^\\p{L}\\p{N}\\s]"), "").trim()

    if (cleanSpoken.isBlank()) return false

    // Check direct equality or substring inclusion with primary target or romaji guide
    if (cleanPrimary.isNotEmpty() && (cleanSpoken == cleanPrimary || cleanSpoken.contains(cleanPrimary) || cleanPrimary.contains(cleanSpoken))) {
        return true
    }
    if (cleanRomaji.isNotEmpty() && (cleanSpoken == cleanRomaji || cleanSpoken.contains(cleanRomaji) || cleanRomaji.contains(cleanSpoken))) {
        return true
    }

    val spokenTokens = cleanSpoken.split("\\s+".toRegex()).filter { it.isNotEmpty() }
    val targetTokens = (cleanPrimary + " " + cleanRomaji).split("\\s+".toRegex()).filter { it.isNotEmpty() }

    if (spokenTokens.isEmpty() || targetTokens.isEmpty()) return false

    val matches = spokenTokens.count { token ->
        targetTokens.any { t -> t == token || t.contains(token) || token.contains(t) }
    }
    return matches > 0 && matches >= (targetTokens.size * 0.5).toInt().coerceAtLeast(1)
}

// ─── GENERALIZED UNIVERSAL MISSION STEPS ────────────────────────────────────────

@Composable
private fun MissionSceneStep(
    mission: MissionData,
    selectedOptionId: String?,
    languageCode: String,
    ttsManager: TextToSpeechManager,
    onSelectOption: (MissionDialogueOption) -> Unit,
    onListenScene: () -> Unit,
    onContinue: () -> Unit,
    onBackClick: () -> Unit,
) {
    val scrollState = rememberScrollState()
    val options = remember(mission) { mission.getDialogueOptions() }

    val langDisplay = remember(languageCode) {
        val config = LanguageRegistry.getByCode(languageCode)
        "${config.name} (${config.code.uppercase()})"
    }

    val venueIcon = remember(mission.missionType) {
        when (mission.missionType) {
            MissionType.HOTEL -> "🛏️"
            MissionType.PHARMACY -> "💊"
            MissionType.AIRPORT -> "✈️"
        }
    }

    val sceneChipText = remember(mission.missionType) {
        when (mission.missionType) {
            MissionType.HOTEL -> "Front Desk • Reception"
            MissionType.PHARMACY -> "Pharmacy • Counter"
            MissionType.AIRPORT -> "Airport • Gate"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(1.dp, MindfulBrown10, CircleShape)
                        .clickable { onBackClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.back),
                        contentDescription = "Back",
                        tint = MindfulBrown,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Text(
                    text = mission.title.ifEmpty { "Mission ${mission.order}: Scenario" },
                    fontFamily = ClashGroteskFontFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MindfulBrown
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Step Progress Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "STEP 1 OF 5",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MindfulBrown60,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "20% Completed",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MindfulBrown
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            LinearProgressIndicator(
                progress = { 0.20f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = MindfulBrown,
                trackColor = MindfulBrown10
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Subtitle Venue Badge & Section Title
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = venueIcon,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = mission.subtitle.ifEmpty { mission.destination },
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MindfulBrown80
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = mission.getSceneSectionTitle(),
                fontFamily = ClashGroteskFontFamily,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = MindfulBrown
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = mission.goalDescription,
                fontSize = 14.sp,
                color = MindfulBrown80
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Hero Image Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .shadow(4.dp, RoundedCornerShape(24.dp))
            ) {
                Image(
                    painter = painterResource(id = mission.resolveHeroImageRes()),
                    contentDescription = "Scene Image",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Top-left Chip
                Box(
                    modifier = Modifier
                        .padding(14.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.90f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .align(Alignment.TopStart)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(id = R.drawable.home),
                            contentDescription = null,
                            tint = MindfulBrown,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = sceneChipText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MindfulBrown
                        )
                    }
                }

                // Bottom-right Listen Scene Button
                Box(
                    modifier = Modifier
                        .padding(14.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color.White.copy(alpha = 0.95f))
                        .clickable { onListenScene() }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .align(Alignment.BottomEnd)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(id = R.drawable.speaker),
                            contentDescription = "Listen",
                            tint = MindfulBrown,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Listen Scene",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MindfulBrown
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Select Greeting Header Row with Language Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = mission.getSceneHeaderLabel(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MindfulBrown60,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "文A $langDisplay",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MindfulBrown80
                )
            }

            val scenePrompt = remember(mission) { mission.getScenePrompt() }
            if (scenePrompt.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = scenePrompt,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = MindfulBrown80
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Options List
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                options.forEach { option ->
                    val isSelected = selectedOptionId == option.id
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(if (isSelected) 4.dp else 1.dp, RoundedCornerShape(20.dp))
                            .clickable { onSelectOption(option) },
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) MindfulBrown else Color(0xFFFBF8F5)
                        ),
                        border = if (!isSelected) androidx.compose.foundation.BorderStroke(1.dp, MindfulBrown10) else null
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) Color.White.copy(alpha = 0.2f) else Color(0xFFFFE8D6)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(id = if (isSelected) R.drawable.tick else R.drawable.speaker),
                                    contentDescription = null,
                                    tint = if (isSelected) Color.White else MindfulBrown,
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = option.targetText,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else MindfulBrown
                                )
                                if (option.nativeTranslation.isNotBlank() && option.nativeTranslation != option.targetText) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = option.nativeTranslation,
                                        fontSize = 13.sp,
                                        color = if (isSelected) Color.White.copy(alpha = 0.8f) else MindfulBrown60
                                    )
                                }
                            }

                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(Color.White),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.tick),
                                        contentDescription = "Selected",
                                        tint = MindfulBrown,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Continue Button
        Button(
            onClick = onContinue,
            enabled = selectedOptionId != null,
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MindfulBrown,
                disabledContainerColor = MindfulBrown10
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Text(
                text = "Continue to Vocabulary Practice →",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

@Composable
private fun MissionPronunciationStep(
    mission: MissionData,
    places: List<PlaceItem>,
    currentIndex: Int,
    languageCode: String,
    ttsManager: TextToSpeechManager,
    speechManager: SpeechRecognizerManager,
    onRequestAudioPermission: (() -> Unit) -> Unit,
    onNextPlace: () -> Unit,
    onBackClick: () -> Unit,
) {
    val place = places.getOrNull(currentIndex) ?: PlaceItem()
    var practiceState by remember(currentIndex) { mutableStateOf(SpeechPracticeState.IDLE) }
    var spokenTranscript by remember(currentIndex) { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        // Top Header with Progress Bar
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(1.dp, MindfulBrown10, CircleShape)
                        .clickable { onBackClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.back),
                        contentDescription = "Back",
                        tint = MindfulBrown,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${currentIndex + 1} of ${places.size} places learned",
                        fontFamily = ClashGroteskFontFamily,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MindfulBrown
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { (currentIndex + 1).toFloat() / places.size.coerceAtLeast(1) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = MindfulBrown,
                        trackColor = MindfulBrown10
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Learn Local Places",
                fontFamily = ClashGroteskFontFamily,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = MindfulBrown,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Listen, practice, and explore key travel locations.",
                fontSize = 15.sp,
                color = MindfulBrown80,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Place Card (Image 3)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(8.dp, RoundedCornerShape(32.dp)),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Illustration Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFFFFF6EE)),
                    contentAlignment = Alignment.Center
                ) {
                    if (place.isVectorIcon()) {
                        Icon(
                            painter = painterResource(id = place.resolveIconRes()),
                            contentDescription = place.targetName,
                            tint = MindfulBrown,
                            modifier = Modifier.size(64.dp)
                        )
                    } else {
                        Image(
                            painter = painterResource(id = place.resolveIconRes()),
                            contentDescription = place.targetName,
                            modifier = Modifier.size(72.dp),
                            contentScale = ContentScale.Fit
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = place.targetName,
                    fontFamily = ClashGroteskFontFamily,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = MindfulBrown,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = place.nativeTranslation,
                    fontSize = 17.sp,
                    color = MindfulBrown60,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Speaker and Mic buttons
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Speaker Button
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(MindfulBrown)
                            .clickable {
                                ttsManager.speak(place.targetName, languageCode)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.speaker),
                            contentDescription = "Listen",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    // Mic Button
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(
                                when (practiceState) {
                                    SpeechPracticeState.CORRECT -> Color(0xFF2A9D8F)
                                    SpeechPracticeState.INCORRECT -> Color(0xFFE76F51)
                                    SpeechPracticeState.LISTENING -> Color(0xFFFFD166)
                                    else -> Color(0xFFFFE8D6)
                                }
                            )
                            .clickable {
                                if (practiceState == SpeechPracticeState.IDLE || practiceState == SpeechPracticeState.INCORRECT) {
                                    onRequestAudioPermission {
                                        practiceState = SpeechPracticeState.LISTENING
                                        speechManager.startListening(
                                            languageCode = languageCode,
                                            onPartialResult = { partial -> spokenTranscript = partial },
                                            onFinalResult = { finalResult ->
                                                spokenTranscript = finalResult
                                                practiceState = SpeechPracticeState.PROCESSING
                                                val isMatch = validateBeginnerSpeech(finalResult, place.targetName)
                                                practiceState = if (isMatch) SpeechPracticeState.CORRECT else SpeechPracticeState.INCORRECT
                                            },
                                            onError = { practiceState = SpeechPracticeState.INCORRECT }
                                        )
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(
                                id = if (practiceState == SpeechPracticeState.CORRECT) R.drawable.tick else R.drawable.mic
                            ),
                            contentDescription = "Speak",
                            tint = if (practiceState == SpeechPracticeState.CORRECT) Color.White else MindfulBrown,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Status text
                Text(
                    text = when (practiceState) {
                        SpeechPracticeState.LISTENING -> "Listening carefully . . ."
                        SpeechPracticeState.CORRECT -> "✓ Great pronunciation!"
                        SpeechPracticeState.INCORRECT -> "Try again. Tap the mic"
                        else -> "Tap mic to practice pronunciation"
                    },
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = when (practiceState) {
                        SpeechPracticeState.CORRECT -> Color(0xFF2D6A4F)
                        SpeechPracticeState.INCORRECT -> Color(0xFFB02A37)
                        else -> MindfulBrown80
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Continue Button
        val isAttemptFinished = practiceState == SpeechPracticeState.CORRECT || practiceState == SpeechPracticeState.INCORRECT

        Button(
            onClick = onNextPlace,
            enabled = isAttemptFinished,
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MindfulBrown,
                disabledContainerColor = MindfulBrown.copy(alpha = 0.25f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Text(
                text = if (isAttemptFinished) "Continue Learning →" else "Practice Pronunciation to Continue",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = if (isAttemptFinished) Color.White else MindfulBrown60
            )
        }
    }
}

@Composable
private fun MissionVerificationStep(
    mission: MissionData,
    items: List<PackingItem>,
    selectedIds: Set<String>,
    languageCode: String,
    ttsManager: TextToSpeechManager,
    speechManager: SpeechRecognizerManager,
    onRequestAudioPermission: (() -> Unit) -> Unit,
    onToggleItem: (PackingItem) -> Unit,
    onListenHost: () -> Unit,
    onVerifyAndContinue: () -> Unit,
    onBackClick: () -> Unit,
) {
    val scrollState = rememberScrollState()
    val requestedItemInfo = remember(items) { mission.getRequestedItemName() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(1.dp, MindfulBrown10, CircleShape)
                        .clickable { onBackClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.back),
                        contentDescription = "Back",
                        tint = MindfulBrown,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Text(
                    text = mission.title.ifEmpty { "Mission ${mission.order}: Hotel Check-In" },
                    fontFamily = ClashGroteskFontFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MindfulBrown
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Step Counter & Selected count (Image 2)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "MISSION ${mission.order} • STEP 3 OF 5",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MindfulBrown60,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "${selectedIds.size} OF 2 SELECTED",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MindfulBrown
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            LinearProgressIndicator(
                progress = { 0.60f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = MindfulBrown,
                trackColor = MindfulBrown10
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Check-In Verification",
                fontFamily = ClashGroteskFontFamily,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = MindfulBrown
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Show 2 required items to the concierge.",
                fontSize = 14.sp,
                color = MindfulBrown80
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Requested Item Card (top banner in Image 2)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(3.dp, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFDEC9)),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .background(MindfulBrown, RoundedCornerShape(2.dp))
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "REQUESTED ITEM",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MindfulBrown60,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = requestedItemInfo.first,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MindfulBrown
                        )
                        Text(
                            text = requestedItemInfo.second,
                            fontSize = 12.sp,
                            color = MindfulBrown60
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF7F3EE))
                            .clickable { ttsManager.speak(requestedItemInfo.first, languageCode) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.speaker),
                            contentDescription = "Listen",
                            tint = MindfulBrown,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 2x2 Grid of Items (Image 2)
            val displayItems = items.take(4)
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                for (rowIndex in 0 until (displayItems.size + 1) / 2) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        for (colIndex in 0..1) {
                            val itemIndex = rowIndex * 2 + colIndex
                            if (itemIndex < displayItems.size) {
                                val item = displayItems[itemIndex]
                                val isSelected = selectedIds.contains(item.id)

                                Card(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(190.dp)
                                        .shadow(if (isSelected) 5.dp else 2.dp, RoundedCornerShape(24.dp))
                                        .clickable { onToggleItem(item) },
                                    shape = RoundedCornerShape(24.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = if (isSelected) androidx.compose.foundation.BorderStroke(2.dp, MindfulBrown) else null
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        // Top row with selection circle
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.End
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isSelected) MindfulBrown else Color.Transparent)
                                                    .border(1.5.dp, if (isSelected) MindfulBrown else MindfulBrown40, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (isSelected) {
                                                    Icon(
                                                        painter = painterResource(id = R.drawable.tick),
                                                        contentDescription = "Selected",
                                                        tint = Color.White,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                }
                                            }
                                        }

                                        // Item Image
                                        Image(
                                            painter = painterResource(id = item.getResolvedImageRes()),
                                            contentDescription = item.targetName,
                                            modifier = Modifier.size(65.dp),
                                            contentScale = ContentScale.Fit
                                        )

                                        // Labels
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = item.targetName,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MindfulBrown,
                                                textAlign = TextAlign.Center
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = item.nativeTranslation,
                                                fontSize = 11.sp,
                                                color = MindfulBrown60,
                                                textAlign = TextAlign.Center
                                            )
                                        }

                                        // Speaker audio button
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFFF7F3EE))
                                                .clickable { ttsManager.speak(item.targetName, languageCode) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                painter = painterResource(id = R.drawable.speaker),
                                                contentDescription = "Listen",
                                                tint = MindfulBrown,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                    }
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Concierge / Guide Dialogue Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(2.dp, RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF6EE))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFDEC9)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.profile),
                            contentDescription = null,
                            tint = MindfulBrown,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = mission.getHostTitle(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MindfulBrown60,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = mission.getHostDialogue(),
                            fontSize = 13.sp,
                            color = MindfulBrown80,
                            lineHeight = 18.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable { onListenHost() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.speaker),
                            contentDescription = "Listen Host",
                            tint = MindfulBrown,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Verify & Continue Button
        Button(
            onClick = onVerifyAndContinue,
            enabled = selectedIds.size >= 2,
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MindfulBrown,
                disabledContainerColor = MindfulBrown10
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Text(
                text = "Verify & Continue →",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

@Composable
private fun MissionSpeakingStep(
    mission: MissionData,
    challenge: SpeakingChallenge,
    practiceState: SpeechPracticeState,
    spokenTranscript: String,
    languageCode: String,
    ttsManager: TextToSpeechManager,
    speechManager: SpeechRecognizerManager,
    onMicClick: () -> Unit,
    onSkipSpeaking: () -> Unit,
    onBackClick: () -> Unit,
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(1.dp, MindfulBrown10, CircleShape)
                        .clickable { onBackClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.back),
                        contentDescription = "Back",
                        tint = MindfulBrown,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Text(
                    text = mission.title.ifEmpty { "Mission ${mission.order}" },
                    fontFamily = ClashGroteskFontFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MindfulBrown
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Step Counter
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "STEP 4 OF 5",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MindfulBrown60,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "80% Completed",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MindfulBrown
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            LinearProgressIndicator(
                progress = { 0.80f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = MindfulBrown,
                trackColor = MindfulBrown10
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Speaking Challenge",
                fontFamily = ClashGroteskFontFamily,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = MindfulBrown,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Speak the phrase clearly to complete the mission.",
                fontSize = 14.sp,
                color = MindfulBrown80,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Challenge Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(6.dp, RoundedCornerShape(28.dp)),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(id = challenge.getResolvedImageRes()),
                        contentDescription = "Target",
                        modifier = Modifier.size(95.dp),
                        contentScale = ContentScale.Fit
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = challenge.phrase,
                        fontFamily = ClashGroteskFontFamily,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = MindfulBrown,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = challenge.translation,
                        fontSize = 15.sp,
                        color = MindfulBrown60,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Phonetic Pill
                    if (challenge.phoneticHint.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFFF7F3EE))
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    painter = painterResource(id = R.drawable.profile),
                                    contentDescription = null,
                                    tint = MindfulBrown60,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = challenge.phoneticHint,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MindfulBrown
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Model Speaker Playback Button
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF7F3EE))
                            .clickable { ttsManager.speak(challenge.phrase, languageCode) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.speaker),
                            contentDescription = "Listen",
                            tint = MindfulBrown,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Listening Status Pill
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        when (practiceState) {
                            SpeechPracticeState.CORRECT -> Color(0xFFD8F3DC)
                            SpeechPracticeState.INCORRECT -> Color(0xFFFFD8D8)
                            SpeechPracticeState.LISTENING -> Color(0xFFFFEAD9)
                            else -> Color(0xFFFFF0E6)
                        }
                    )
                    .padding(horizontal = 18.dp, vertical = 8.dp)
            ) {
                Text(
                    text = when (practiceState) {
                        SpeechPracticeState.LISTENING -> "● Listening carefully . . ."
                        SpeechPracticeState.CORRECT -> "✓ Great pronunciation!"
                        SpeechPracticeState.INCORRECT -> "Try again. Tap the microphone"
                        else -> "● Ready. Tap microphone to speak"
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = when (practiceState) {
                        SpeechPracticeState.CORRECT -> Color(0xFF2D6A4F)
                        SpeechPracticeState.INCORRECT -> Color(0xFFB02A37)
                        else -> MindfulBrown
                    }
                )
            }

            // Pronunciation Tip Card
            val tip = mission.getPronunciationTip()
            if (tip.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(2.dp, RoundedCornerShape(18.dp)),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF6EE))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFFDEC9)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.idea),
                                contentDescription = null,
                                tint = MindfulBrown,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = tip,
                            fontSize = 12.sp,
                            color = MindfulBrown80,
                            lineHeight = 17.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Mic Button & Actions
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(
                        if (practiceState == SpeechPracticeState.CORRECT) Color(0xFF2A9D8F)
                        else MindfulBrown
                    )
                    .clickable { onMicClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(
                        id = if (practiceState == SpeechPracticeState.CORRECT) R.drawable.tick
                        else R.drawable.mic
                    ),
                    contentDescription = "Record Voice",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = when (practiceState) {
                    SpeechPracticeState.LISTENING -> "Listening ... $spokenTranscript"
                    SpeechPracticeState.CORRECT -> "Tap to complete mission"
                    SpeechPracticeState.INCORRECT -> "TAP TO RETRY"
                    else -> "TAP TO SPEAK"
                },
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MindfulBrown80,
                letterSpacing = 0.5.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Can't speak right now",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = MindfulBrown80,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onSkipSpeaking() }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

// ─── STEP 1: MISSION INTRO (LEGACY) ───────────────────────────────────────────

@Composable
private fun MissionIntroStep(
    mission: MissionData,
    onStartMission: () -> Unit,
    onCancelClick: () -> Unit,
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        // Top Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(1.dp, MindfulBrown10, CircleShape)
                    .clickable { onCancelClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.back),
                    contentDescription = "Close",
                    tint = MindfulBrown,
                    modifier = Modifier.size(16.dp)
                )
            }

            Text(
                text = "Voyage",
                fontFamily = ClashGroteskFontFamily,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MindfulBrown
            )

            Spacer(modifier = Modifier.width(40.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Hero Image Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .shadow(6.dp, RoundedCornerShape(28.dp)),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Image(
                painter = painterResource(id = mission.resolveHeroImageRes()),
                contentDescription = "Airport Voyage Hero",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
                    .clip(RoundedCornerShape(20.dp)),
                contentScale = ContentScale.Crop
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Stats Row (Arrival & Reward)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Arrival Card
            Card(
                modifier = Modifier
                    .weight(1f)
                    .shadow(4.dp, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.takeoff),
                        contentDescription = "Arrival",
                        tint = MindfulBrown,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "ARRIVAL",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MindfulBrown60,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = mission.arrivalCode,
                        fontFamily = ClashGroteskFontFamily,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MindfulBrown
                    )
                }
            }

            // Reward Card
            Card(
                modifier = Modifier
                    .weight(1f)
                    .shadow(4.dp, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.coffee),
                        contentDescription = "Reward",
                        tint = MindfulBrown,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "REWARD",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MindfulBrown60,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = mission.rewardTitle,
                        fontFamily = ClashGroteskFontFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MindfulBrown,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Mission Header Text
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFFFEAD9))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(id = R.drawable.compass),
                        contentDescription = null,
                        tint = OrangeAccent,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = mission.missionNumber,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = OrangeAccent
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = mission.title,
                fontFamily = ClashGroteskFontFamily,
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MindfulBrown
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = mission.subtitle,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = MindfulBrown80
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Mission Goal Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(4.dp, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(id = R.drawable.star),
                        contentDescription = null,
                        tint = MindfulBrown,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Mission Goal",
                        fontFamily = ClashGroteskFontFamily,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MindfulBrown
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = mission.goalDescription,
                    fontSize = 14.sp,
                    color = MindfulBrown80,
                    lineHeight = 20.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "PROGRESS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MindfulBrown60,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "0%",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MindfulBrown
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { 0f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = OrangeAccent,
                    trackColor = MindfulBrown10
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Bottom CTA
        Button(
            onClick = onStartMission,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .shadow(6.dp, RoundedCornerShape(18.dp)),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MindfulBrown)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Start Mission",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    painter = painterResource(id = R.drawable.arrow_right),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

// ─── STEP 2: ESSENTIAL PACKING ───────────────────────────────────────────────

@Composable
private fun EssentialPackingStep(
    missionNumber: String,
    items: List<PackingItem>,
    selectedIds: Set<String>,
    onItemClick: (PackingItem) -> Unit,
    onSpeakerClick: (PackingItem) -> Unit,
    onReadyToFly: () -> Unit,
    onBackClick: () -> Unit,
) {
    val lastSelected = remember(selectedIds) {
        items.find { selectedIds.contains(it.id) }
    }
    val requiredSelectedCount = remember(selectedIds) {
        items.filter { it.isRequired }.count { selectedIds.contains(it.id) }
    }
    val isReady = requiredSelectedCount >= 3

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        // Header
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(1.dp, MindfulBrown10, CircleShape)
                        .clickable { onBackClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.back),
                        contentDescription = "Back",
                        tint = MindfulBrown,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Text(
                    text = "Mission 1: The Airport",
                    fontFamily = ClashGroteskFontFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MindfulBrown
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Essential Packing",
                fontFamily = ClashGroteskFontFamily,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = MindfulBrown
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Select 3 items needed for your flight.",
                fontSize = 15.sp,
                color = MindfulBrown80
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Selected Word Card Preview
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(4.dp, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = lastSelected?.targetName ?: "Tap an item below",
                        fontFamily = ClashGroteskFontFamily,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MindfulBrown
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = lastSelected?.nativeTranslation ?: "Discover essential travel items",
                        fontSize = 14.sp,
                        color = MindfulBrown60
                    )
                }

                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(MindfulBrown)
                        .clickable {
                            if (lastSelected != null) {
                                onSpeakerClick(lastSelected)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.speaker),
                        contentDescription = "Listen",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 2-Column Grid of Objects
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(items) { item ->
                val isSelected = selectedIds.contains(item.id)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .shadow(if (isSelected) 8.dp else 2.dp, RoundedCornerShape(28.dp))
                        .clip(RoundedCornerShape(28.dp))
                        .border(
                            width = if (isSelected) 2.5.dp else 1.dp,
                            color = if (isSelected) MindfulBrown else MindfulBrown10,
                            shape = RoundedCornerShape(28.dp)
                        )
                        .clickable { onItemClick(item) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) Color(0xFFFFF6EE) else Color.White
                    )
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Image(
                                painter = painterResource(id = item.getResolvedImageRes()),
                                contentDescription = item.targetName,
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(RoundedCornerShape(16.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = item.targetName,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MindfulBrown,
                                textAlign = TextAlign.Center
                            )
                        }

                        // Selected checkmark badge
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-8).dp, y = 8.dp)
                                    .clip(CircleShape)
                                    .background(MindfulBrown),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.tick),
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Ready to fly bottom CTA
        Button(
            onClick = onReadyToFly,
            enabled = isReady,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .shadow(6.dp, RoundedCornerShape(18.dp)),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MindfulBrown,
                disabledContainerColor = MindfulBrown10,
                contentColor = Color.White,
                disabledContentColor = MindfulBrown40
            )
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Ready to Fly",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    painter = painterResource(id = R.drawable.takeoff),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

// ─── STEP 3: LEARN PLACES ────────────────────────────────────────────────────

@Composable
private fun LearnPlacesStep(
    places: List<PlaceItem>,
    currentIndex: Int,
    languageCode: String,
    ttsManager: TextToSpeechManager,
    speechManager: SpeechRecognizerManager,
    onRequestAudioPermission: (() -> Unit) -> Unit,
    onNextPlace: () -> Unit,
    onBackClick: () -> Unit,
) {
    val place = places.getOrNull(currentIndex) ?: PlaceItem()
    var practiceState by remember(currentIndex) { mutableStateOf(SpeechPracticeState.IDLE) }
    var spokenTranscript by remember(currentIndex) { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        // Top Header with Progress Bar
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(1.dp, MindfulBrown10, CircleShape)
                        .clickable { onBackClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.back),
                        contentDescription = "Close",
                        tint = MindfulBrown,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${currentIndex + 1} of ${places.size} places learned",
                        fontFamily = ClashGroteskFontFamily,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MindfulBrown
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { (currentIndex + 1).toFloat() / places.size.coerceAtLeast(1) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = MindfulBrown,
                        trackColor = MindfulBrown10
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Learn Local Places",
                fontFamily = ClashGroteskFontFamily,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = MindfulBrown,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Listen, practice, and explore key travel locations.",
                fontSize = 15.sp,
                color = MindfulBrown80,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Place Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(8.dp, RoundedCornerShape(32.dp)),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Illustration Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFFFFF6EE)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = place.iconRes),
                        contentDescription = place.targetName ?: "",
                        tint = MindfulBrown,
                        modifier = Modifier.size(64.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = place.targetName ?: "",
                    fontFamily = ClashGroteskFontFamily,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = MindfulBrown,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = place.nativeTranslation ?: "",
                    fontSize = 17.sp,
                    color = MindfulBrown60,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Speaker and Mic buttons
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .shadow(4.dp, CircleShape)
                            .clip(CircleShape)
                            .background(MindfulBrown)
                            .clickable {
                                ttsManager.speak(place.targetName ?: "", languageCode)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.speaker),
                            contentDescription = "Speak Place",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .shadow(4.dp, CircleShape)
                            .clip(CircleShape)
                            .background(
                                if (practiceState == SpeechPracticeState.CORRECT) Color(0xFF2A9D8F)
                                else if (practiceState == SpeechPracticeState.LISTENING) Color(0xFFE76F51)
                                else Color(0xFFFFEAD9)
                            )
                            .clickable {
                                if (practiceState == SpeechPracticeState.IDLE || practiceState == SpeechPracticeState.INCORRECT) {
                                    onRequestAudioPermission {
                                        practiceState = SpeechPracticeState.LISTENING
                                        spokenTranscript = ""
                                        speechManager.startListening(
                                            languageCode = languageCode,
                                            onPartialResult = { partial -> spokenTranscript = partial },
                                            onFinalResult = { finalResult ->
                                                spokenTranscript = finalResult
                                                practiceState = SpeechPracticeState.PROCESSING
                                                val isMatch = validateBeginnerSpeech(finalResult, place.targetName ?: "")
                                                practiceState = if (isMatch) SpeechPracticeState.CORRECT else SpeechPracticeState.INCORRECT
                                            },
                                            onError = {
                                                practiceState = SpeechPracticeState.INCORRECT
                                            }
                                        )
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.mic),
                            contentDescription = "Practice Mic",
                            tint = if (practiceState == SpeechPracticeState.CORRECT || practiceState == SpeechPracticeState.LISTENING) Color.White else MindfulBrown,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Listening Feedback Status
                val statusText = when (practiceState) {
                    SpeechPracticeState.IDLE -> "Tap mic to practice pronunciation"
                    SpeechPracticeState.LISTENING -> "Listening ... $spokenTranscript"
                    SpeechPracticeState.PROCESSING -> "Evaluating pronunciation ..."
                    SpeechPracticeState.CORRECT -> "Great pronunciation! 🎉"
                    SpeechPracticeState.INCORRECT -> "Try again: ${place.targetName ?: ""}"
                }
                Text(
                    text = statusText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (practiceState == SpeechPracticeState.CORRECT) Color(0xFF2A9D8F) else MindfulBrown80,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Continue Learning CTA (Disabled until pronunciation is CORRECT)
        val isPronunciationCorrect = practiceState == SpeechPracticeState.CORRECT
        Button(
            onClick = {
                practiceState = SpeechPracticeState.IDLE
                onNextPlace()
            },
            enabled = isPronunciationCorrect,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .shadow(6.dp, RoundedCornerShape(18.dp)),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MindfulBrown,
                disabledContainerColor = MindfulBrown10,
                contentColor = Color.White,
                disabledContentColor = MindfulBrown40
            )
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Continue Learning",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    painter = painterResource(id = R.drawable.arrow_right),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

// ─── STEP 4: AIRPORT ANNOUNCEMENT LISTENING ──────────────────────────────────

@Composable
private fun AirportAnnouncementStep(
    question: ListeningQuestion,
    languageCode: String,
    selectedOption: String?,
    ttsManager: TextToSpeechManager,
    onSelectOption: (String) -> Unit,
    onContinue: () -> Unit,
    onBackClick: () -> Unit,
) {
    val isCorrect = selectedOption != null && selectedOption == question.correctAnswer

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(1.dp, MindfulBrown10, CircleShape)
                    .clickable { onBackClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.back),
                    contentDescription = "Back",
                    tint = MindfulBrown,
                    modifier = Modifier.size(16.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Text(
                text = "Airport Announcement",
                fontFamily = ClashGroteskFontFamily,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MindfulBrown
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Announcement Banner Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(6.dp, RoundedCornerShape(28.dp)),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "📢 Listen Carefully",
                    fontFamily = ClashGroteskFontFamily,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MindfulBrown
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Your destination country is being announced over the airport PA.",
                    fontSize = 14.sp,
                    color = MindfulBrown60,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        ttsManager.speak(question.audioText ?: "", languageCode)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(id = R.drawable.speaker),
                            contentDescription = "Play Audio",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Play Announcement",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = question.prompt ?: "Listen carefully. Which destination country was announced?",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = MindfulBrown,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 4 Destination Country Option Cards
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            (question.options ?: emptyList()).forEach { opt ->
                val isSelected = selectedOption == opt
                val isThisOptionCorrect = opt == question.correctAnswer

                val cardBg = if (isSelected) {
                    if (isThisOptionCorrect) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                } else Color.White

                val borderColor = if (isSelected) {
                    if (isThisOptionCorrect) Color(0xFF2A9D8F) else Color(0xFFE76F51)
                } else MindfulBrown10

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(if (isSelected) 6.dp else 1.dp, RoundedCornerShape(18.dp))
                        .clip(RoundedCornerShape(18.dp))
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = borderColor,
                            shape = RoundedCornerShape(18.dp)
                        )
                        .clickable { onSelectOption(opt ?: "") },
                    colors = CardDefaults.cardColors(containerColor = cardBg)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = opt ?: "",
                            fontFamily = ClashGroteskFontFamily,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MindfulBrown
                        )
                        if (isSelected) {
                            Icon(
                                painter = painterResource(id = if (isThisOptionCorrect) R.drawable.tick else R.drawable.alert),
                                contentDescription = null,
                                tint = if (isThisOptionCorrect) Color(0xFF2A9D8F) else Color(0xFFE76F51),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (selectedOption != null) {
            Text(
                text = if (isCorrect) "Correct! Destination country identified! 🎉" else "Incorrect country. Listen again and select the correct option.",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (isCorrect) Color(0xFF2A9D8F) else Color(0xFFE76F51),
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onContinue,
            enabled = isCorrect,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .shadow(6.dp, RoundedCornerShape(18.dp)),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MindfulBrown,
                disabledContainerColor = MindfulBrown10,
                contentColor = Color.White,
                disabledContentColor = MindfulBrown40
            )
        ) {
            Text(
                text = "Continue",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// ─── STEP 5: FIND COFFEE SHOP ────────────────────────────────────────────────

@Composable
private fun FindSeatStep(
    seatChallenge: SeatChallenge,
    selectedOption: String?,
    onSelectOption: (String) -> Unit,
    onContinue: () -> Unit,
    onBackClick: () -> Unit,
) {
    val isCorrect = selectedOption != null && selectedOption == seatChallenge.correctAnswer

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(1.dp, MindfulBrown10, CircleShape)
                    .clickable { onBackClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.back),
                    contentDescription = "Back",
                    tint = MindfulBrown,
                    modifier = Modifier.size(16.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Text(
                text = "Find Coffee Shop",
                fontFamily = ClashGroteskFontFamily,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MindfulBrown
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Coffee Shop Map Graphic
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(6.dp, RoundedCornerShape(28.dp)),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "AIRPORT CAFÉS & SHOPS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MindfulBrown60,
                    letterSpacing = 1.5.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = seatChallenge.boardingPassSeat ?: "Café",
                    fontFamily = ClashGroteskFontFamily,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = OrangeAccent
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Vocabulary tags
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    (seatChallenge.vocabulary ?: emptyList()).forEach { (target, native) ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = target ?: "",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MindfulBrown
                            )
                            Text(
                                text = native ?: "",
                                fontSize = 11.sp,
                                color = MindfulBrown60
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = seatChallenge.prompt ?: "You want to grab a coffee. Select the authentic Coffee Shop / Café.",
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = MindfulBrown,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Coffee Shop Choice Options
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            (seatChallenge.options ?: emptyList()).forEach { opt ->
                val isSelected = selectedOption == opt
                val isThisOptionCorrect = opt == seatChallenge.correctAnswer

                val cardBg = if (isSelected) {
                    if (isThisOptionCorrect) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                } else Color.White

                val borderColor = if (isSelected) {
                    if (isThisOptionCorrect) Color(0xFF2A9D8F) else Color(0xFFE76F51)
                } else MindfulBrown10

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(if (isSelected) 6.dp else 1.dp, RoundedCornerShape(18.dp))
                        .clip(RoundedCornerShape(18.dp))
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = borderColor,
                            shape = RoundedCornerShape(18.dp)
                        )
                        .clickable { onSelectOption(opt ?: "") },
                    colors = CardDefaults.cardColors(containerColor = cardBg)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = opt ?: "",
                            fontFamily = ClashGroteskFontFamily,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MindfulBrown
                        )
                        if (isSelected) {
                            Icon(
                                painter = painterResource(id = if (isThisOptionCorrect) R.drawable.tick else R.drawable.alert),
                                contentDescription = null,
                                tint = if (isThisOptionCorrect) Color(0xFF2A9D8F) else Color(0xFFE76F51),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (selectedOption != null) {
            Text(
                text = if (isCorrect) "Great job! You found the coffee shop! ☕" else "That's not a coffee shop! Try again.",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (isCorrect) Color(0xFF2A9D8F) else Color(0xFFE76F51),
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onContinue,
            enabled = isCorrect,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .shadow(6.dp, RoundedCornerShape(18.dp)),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MindfulBrown,
                disabledContainerColor = MindfulBrown10,
                contentColor = Color.White,
                disabledContentColor = MindfulBrown40
            )
        ) {
            Text(
                text = "Continue",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// ─── STEP 6: SPEAKING CHALLENGE ─────────────────────────────────────────────

@Composable
private fun CoffeeSpeakingStep(
    challenge: SpeakingChallenge,
    practiceState: SpeechPracticeState,
    spokenTranscript: String,
    languageCode: String,
    ttsManager: TextToSpeechManager,
    speechManager: SpeechRecognizerManager,
    onMicClick: () -> Unit,
    onSkipSpeaking: () -> Unit,
    onBackClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(1.dp, MindfulBrown10, CircleShape)
                    .clickable { onBackClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.back),
                    contentDescription = "Back",
                    tint = MindfulBrown,
                    modifier = Modifier.size(16.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Text(
                text = "Speaking Challenge",
                fontFamily = ClashGroteskFontFamily,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MindfulBrown
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Coffee Phrase Card (Matching Image 4)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(8.dp, RoundedCornerShape(32.dp)),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFFFFF6EE)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = challenge.imageRes),
                        contentDescription = "Coffee",
                        modifier = Modifier.size(140.dp),
                        contentScale = ContentScale.Fit
                    )

                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp)
                            .size(42.dp)
                            .shadow(4.dp, CircleShape)
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable { ttsManager.speak(challenge.phrase, languageCode) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.speaker),
                            contentDescription = "Play Audio",
                            tint = MindfulBrown,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "TARGET PHRASE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MindfulBrown60,
                    letterSpacing = 1.5.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = challenge.phrase ?: "",
                    fontFamily = ClashGroteskFontFamily,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MindfulBrown,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = challenge.translation ?: "",
                    fontSize = 16.sp,
                    color = MindfulBrown80,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Listening Status Prompt Text
        val statusText = when (practiceState) {
            SpeechPracticeState.IDLE -> "Tap the microphone to speak"
            SpeechPracticeState.LISTENING -> "Listening ... $spokenTranscript"
            SpeechPracticeState.PROCESSING -> "Analyzing pronunciation ..."
            SpeechPracticeState.CORRECT -> "Nice! You ordered your coffee! 🎉"
            SpeechPracticeState.INCORRECT -> "Almost! Tap to try again."
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = statusText,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = if (practiceState == SpeechPracticeState.CORRECT) Color(0xFF2A9D8F) else MindfulBrown80,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = challenge.phoneticHint,
                fontSize = 13.sp,
                color = MindfulBrown60,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Large Microphone Action Button
        Box(
            modifier = Modifier
                .size(76.dp)
                .shadow(8.dp, CircleShape)
                .clip(CircleShape)
                .background(if (practiceState == SpeechPracticeState.CORRECT) Color(0xFF2A9D8F) else MindfulBrown)
                .clickable { onMicClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = if (practiceState == SpeechPracticeState.CORRECT) R.drawable.tick else R.drawable.mic),
                contentDescription = "Mic",
                tint = Color.White,
                modifier = Modifier.size(32.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Can't speak right now",
            fontSize = 14.sp,
            color = MindfulBrown60,
            modifier = Modifier.clickable { onSkipSpeaking() }
        )
    }
}

// ─── STEP 7: MISSION COMPLETE ────────────────────────────────────────────────

@Composable
private fun MissionCompleteStep(
    summary: MissionSummary,
    onReturnHome: () -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .shadow(12.dp, RoundedCornerShape(32.dp)),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Big Checkmark Circle
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFF6EE))
                        .border(2.dp, MindfulBrown, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.tick),
                        contentDescription = null,
                        tint = MindfulBrown,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = summary.title ?: "",
                    fontFamily = ClashGroteskFontFamily,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MindfulBrown,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = summary.subtitle ?: "",
                    fontSize = 15.sp,
                    color = MindfulBrown80,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Stats Pills Row (12 WORDS, 3 PHRASES)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(80.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF6EE))
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "${summary.wordsCount}",
                                fontFamily = ClashGroteskFontFamily,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = MindfulBrown
                            )
                            Text(
                                text = "WORDS",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MindfulBrown60,
                                letterSpacing = 1.sp
                            )
                        }
                    }

                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(80.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF6EE))
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "${summary.phrasesCount}",
                                fontFamily = ClashGroteskFontFamily,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = MindfulBrown
                            )
                            Text(
                                text = "PHRASES",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MindfulBrown60,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Cultural Tip Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF6EE))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.idea),
                            contentDescription = "Tip",
                            tint = MindfulBrown,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Tip",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = MindfulBrown
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = summary.tip ?: "",
                                fontSize = 13.sp,
                                color = MindfulBrown80,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Return Home CTA Button
                Button(
                    onClick = onReturnHome,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .shadow(6.dp, RoundedCornerShape(18.dp)),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MindfulBrown)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Return Home",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            painter = painterResource(id = R.drawable.takeoff),
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

// ─── HOTEL MISSION STEPS ───────────────────────────────────────────────────────

@Composable
private fun HotelReceptionStep(
    mission: MissionData,
    hotelDetails: HotelMissionDetails,
    selectedGreetingId: String?,
    languageCode: String,
    ttsManager: TextToSpeechManager,
    onSelectGreeting: (HotelGreetingOption) -> Unit,
    onListenScene: () -> Unit,
    onConfirmDetails: () -> Unit,
    onBackClick: () -> Unit,
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(1.dp, MindfulBrown10, CircleShape)
                        .clickable { onBackClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.back),
                        contentDescription = "Back",
                        tint = MindfulBrown,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Text(
                    text = mission.title.ifEmpty { "Mission 2: Hotel Check-In" },
                    fontFamily = ClashGroteskFontFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MindfulBrown
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Step Progress Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "STEP 1 OF 4",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MindfulBrown60,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "25% Completed",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MindfulBrown
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            LinearProgressIndicator(
                progress = { 0.25f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = MindfulBrown,
                trackColor = MindfulBrown10
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Subtitle Hotel Badge & Title
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "🛏️",
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = hotelDetails.hotelName,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MindfulBrown80
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "At the Reception",
                fontFamily = ClashGroteskFontFamily,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = MindfulBrown
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Approach the front desk and check in for your stay.",
                fontSize = 14.sp,
                color = MindfulBrown80,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Hotel Reception Hero Image Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .shadow(6.dp, RoundedCornerShape(26.dp)),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.hotel),
                        contentDescription = "Hotel Front Desk",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    // Top Left Badge: Front Desk - Reception
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(14.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.90f))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painter = painterResource(id = R.drawable.home),
                                contentDescription = null,
                                tint = MindfulBrown,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Front Desk - Reception",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MindfulBrown
                            )
                        }
                    }

                    // Bottom Right Button: Listen Scene
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(14.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.95f))
                            .clickable { onListenScene() }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painter = painterResource(id = R.drawable.speaker),
                                contentDescription = "Listen",
                                tint = MindfulBrown,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Listen Scene",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MindfulBrown
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Greeting Section Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SELECT YOUR GREETING",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MindfulBrown60,
                    letterSpacing = 1.sp
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "文A",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MindfulBrown80
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = remember(languageCode) {
                            val cfg = LanguageRegistry.getByCode(languageCode)
                            "${cfg.name} (${cfg.code.uppercase()})"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MindfulBrown80
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Greeting Options List
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                hotelDetails.greetingOptions.forEach { option ->
                    val isSelected = selectedGreetingId == option.id

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(if (isSelected) 6.dp else 2.dp, RoundedCornerShape(22.dp))
                            .clip(RoundedCornerShape(22.dp))
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) MindfulBrown else MindfulBrown10,
                                shape = RoundedCornerShape(22.dp)
                            )
                            .clickable { onSelectGreeting(option) },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) MindfulBrown else Color.White
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Option Icon Box
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) Color.White.copy(alpha = 0.20f)
                                        else Color(0xFFF7F3EE)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                when (option.iconType) {
                                    "key" -> {
                                        Icon(
                                            painter = painterResource(id = R.drawable.keys),
                                            contentDescription = null,
                                            tint = if (isSelected) Color.White else MindfulBrown,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    "id" -> {
                                        Icon(
                                            painter = painterResource(id = R.drawable.passport),
                                            contentDescription = null,
                                            tint = if (isSelected) Color.White else MindfulBrown,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    else -> {
                                        Icon(
                                            painter = painterResource(id = R.drawable.headphone),
                                            contentDescription = null,
                                            tint = if (isSelected) Color.White else MindfulBrown,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = option.targetText,
                                    fontFamily = ClashGroteskFontFamily,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else MindfulBrown
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = option.nativeTranslation,
                                    fontSize = 13.sp,
                                    color = if (isSelected) Color(0xFFFFD6C0) else MindfulBrown60
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            // Checkmark or selector badge
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Color.White),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.tick),
                                        contentDescription = "Selected",
                                        tint = MindfulBrown,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFF7F3EE)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.speaker),
                                        contentDescription = "Preview",
                                        tint = MindfulBrown60,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Cultural Tip Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(3.dp, RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3EC))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFDEC9)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.idea),
                            contentDescription = null,
                            tint = MindfulBrown,
                            modifier = Modifier.size(17.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "Cultural Tip",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MindfulBrown
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = hotelDetails.culturalTip,
                            fontSize = 13.sp,
                            color = MindfulBrown80,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Confirm Details CTA Button
        Button(
            onClick = onConfirmDetails,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .shadow(6.dp, RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MindfulBrown)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Confirm Details",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    painter = painterResource(id = R.drawable.arrow_right),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun HotelVerificationStep(
    mission: MissionData,
    hotelDetails: HotelMissionDetails,
    items: List<PackingItem>,
    selectedIds: Set<String>,
    languageCode: String,
    ttsManager: TextToSpeechManager,
    speechManager: SpeechRecognizerManager,
    onRequestAudioPermission: (() -> Unit) -> Unit,
    onToggleItem: (PackingItem) -> Unit,
    onListenConcierge: () -> Unit,
    onHandOverDocuments: () -> Unit,
    onBackClick: () -> Unit,
) {
    val scrollState = rememberScrollState()
    val requestedItem = remember(items) {
        items.firstOrNull { it.isRequired } ?: items.firstOrNull()
    }
    // Pronunciation practice state for the requested item
    var pronunciationState by remember { mutableStateOf(SpeechPracticeState.IDLE) }
    var spokenTranscript by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(1.dp, MindfulBrown10, CircleShape)
                        .clickable { onBackClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.back),
                        contentDescription = "Back",
                        tint = MindfulBrown,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Text(
                    text = mission.title.ifEmpty { "Mission 2: Hotel Check-In" },
                    fontFamily = ClashGroteskFontFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MindfulBrown
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Step Counter & Selected count
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "MISSION 2 • STEP 2 OF 4",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MindfulBrown60,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "${selectedIds.size} OF 2 SELECTED",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MindfulBrown
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            LinearProgressIndicator(
                progress = { 0.50f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = MindfulBrown,
                trackColor = MindfulBrown10
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Check-In Verification",
                fontFamily = ClashGroteskFontFamily,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = MindfulBrown
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Show 2 required items to the concierge.",
                fontSize = 14.sp,
                color = MindfulBrown80
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Requested Item Card
            if (requestedItem != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(4.dp, RoundedCornerShape(24.dp)),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFFE0D0)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.passport),
                                contentDescription = null,
                                tint = MindfulBrown,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "REQUESTED ITEM",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MindfulBrown60,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = requestedItem.targetName,
                                fontFamily = ClashGroteskFontFamily,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = MindfulBrown
                            )
                            Text(
                                text = requestedItem.nativeTranslation,
                                fontSize = 13.sp,
                                color = MindfulBrown60
                            )
                        }

                        // TTS speaker button
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFF7F3EE))
                                .clickable { ttsManager.speak(requestedItem.targetName, languageCode) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.speaker),
                                contentDescription = "Listen",
                                tint = MindfulBrown,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Pronunciation mic button
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(
                                    when (pronunciationState) {
                                        SpeechPracticeState.CORRECT -> Color(0xFF2A9D8F)
                                        SpeechPracticeState.LISTENING -> Color(0xFFE76F51)
                                        else -> Color(0xFFFFEAD9)
                                    }
                                )
                                .clickable {
                                    if (pronunciationState != SpeechPracticeState.LISTENING) {
                                        onRequestAudioPermission {
                                            pronunciationState = SpeechPracticeState.LISTENING
                                            spokenTranscript = ""
                                            speechManager.startListening(
                                                languageCode = languageCode,
                                                onPartialResult = { partial -> spokenTranscript = partial },
                                                onFinalResult = { final ->
                                                    spokenTranscript = final
                                                    pronunciationState = SpeechPracticeState.PROCESSING
                                                    val match = validateBeginnerSpeech(final, requestedItem.targetName)
                                                    pronunciationState = if (match) SpeechPracticeState.CORRECT else SpeechPracticeState.INCORRECT
                                                },
                                                onError = { pronunciationState = SpeechPracticeState.INCORRECT }
                                            )
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(
                                    id = if (pronunciationState == SpeechPracticeState.CORRECT) R.drawable.tick else R.drawable.mic
                                ),
                                contentDescription = "Practice Pronunciation",
                                tint = if (pronunciationState == SpeechPracticeState.CORRECT ||
                                           pronunciationState == SpeechPracticeState.LISTENING) Color.White
                                       else MindfulBrown,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Pronunciation feedback text
            if (pronunciationState != SpeechPracticeState.IDLE) {
                Spacer(modifier = Modifier.height(8.dp))
                val feedbackText = when (pronunciationState) {
                    SpeechPracticeState.LISTENING -> "Listening … $spokenTranscript"
                    SpeechPracticeState.PROCESSING -> "Evaluating …"
                    SpeechPracticeState.CORRECT -> "Great pronunciation! 🎉"
                    SpeechPracticeState.INCORRECT -> "Try again — tap the mic"
                    else -> ""
                }
                Text(
                    text = feedbackText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (pronunciationState == SpeechPracticeState.CORRECT) Color(0xFF2A9D8F) else MindfulBrown80,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 2x2 Grid of Items
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                val chunkedItems = items.chunked(2)
                chunkedItems.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEach { item ->
                            val isSelected = selectedIds.contains(item.id)
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(165.dp)
                                    .shadow(if (isSelected) 6.dp else 2.dp, RoundedCornerShape(24.dp))
                                    .clip(RoundedCornerShape(24.dp))
                                    .border(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) MindfulBrown else MindfulBrown10,
                                        shape = RoundedCornerShape(24.dp)
                                    )
                                    .clickable { onToggleItem(item) },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) Color(0xFFFFF6EE) else Color.White
                                )
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    // Selection Checkbox/Radio in top-right
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(10.dp)
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isSelected) MindfulBrown
                                                else Color.White
                                            )
                                            .border(
                                                1.5.dp,
                                                if (isSelected) MindfulBrown else MindfulBrown60.copy(alpha = 0.4f),
                                                CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSelected) {
                                            Icon(
                                                painter = painterResource(id = R.drawable.tick),
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }

                                     Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Image(
                                            painter = painterResource(id = item.getResolvedImageRes()),
                                            contentDescription = item.targetName,
                                            modifier = Modifier
                                                .size(56.dp)
                                                .clip(RoundedCornerShape(14.dp)),
                                            contentScale = ContentScale.Crop
                                        )

                                        Spacer(modifier = Modifier.height(8.dp))

                                        Text(
                                            text = item.targetName,
                                            fontFamily = ClashGroteskFontFamily,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MindfulBrown,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                            lineHeight = 14.sp
                                        )

                                        Spacer(modifier = Modifier.height(4.dp))

                                        // Per-item TTS speaker button
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(if (isSelected) Color.White.copy(alpha = 0.25f) else Color(0xFFF7F3EE))
                                                .clickable { ttsManager.speak(item.targetName, languageCode) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                painter = painterResource(id = R.drawable.speaker),
                                                contentDescription = "Speak ${item.targetName}",
                                                tint = MindfulBrown,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Concierge Speech Bubble Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(3.dp, RoundedCornerShape(20.dp))
                    .clickable { onListenConcierge() },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF2EB))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFDEC9)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.speaker),
                            contentDescription = null,
                            tint = MindfulBrown,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Concierge says:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = MindfulBrown
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "“${hotelDetails.conciergeDialogue}”",
                            fontSize = 13.sp,
                            color = MindfulBrown80,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Hand Over Documents CTA Button
        Button(
            onClick = onHandOverDocuments,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .shadow(6.dp, RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MindfulBrown)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Hand Over Documents",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    painter = painterResource(id = R.drawable.arrow_right),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun HotelSpeakingStep(
    mission: MissionData,
    hotelDetails: HotelMissionDetails,
    challenge: SpeakingChallenge,
    practiceState: SpeechPracticeState,
    spokenTranscript: String,
    languageCode: String,
    ttsManager: TextToSpeechManager,
    speechManager: SpeechRecognizerManager,
    onMicClick: () -> Unit,
    onSkipSpeaking: () -> Unit,
    onBackClick: () -> Unit,
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(1.dp, MindfulBrown10, CircleShape)
                        .clickable { onBackClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.back),
                        contentDescription = "Back",
                        tint = MindfulBrown,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Text(
                    text = mission.title.ifEmpty { "Mission 2: Hotel Check-In" },
                    fontFamily = ClashGroteskFontFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MindfulBrown
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Step Indicator Row: MISSION 2 • HOTEL CHECK-IN & 3 indicator lines/dots
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "🛏️",
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "MISSION 2 • HOTEL CHECK-IN",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MindfulBrown80,
                        letterSpacing = 1.sp
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                        modifier = Modifier
                            .size(width = 16.dp, height = 4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(MindfulBrown)
                    )
                    Box(
                        modifier = Modifier
                            .size(width = 16.dp, height = 4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(MindfulBrown)
                    )
                    Box(
                        modifier = Modifier
                            .size(width = 8.dp, height = 4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(MindfulBrown10)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Speaking Challenge",
                fontFamily = ClashGroteskFontFamily,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = MindfulBrown
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Listen and repeat the hotel request",
                fontSize = 14.sp,
                color = MindfulBrown80
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Main Challenge Card with keys image
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(6.dp, RoundedCornerShape(28.dp)),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Image Container
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                    ) {
                        Image(
                            painter = painterResource(id = challenge.getResolvedImageRes()),
                            contentDescription = "Room Key",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)),
                            contentScale = ContentScale.Crop
                        )

                        // Top-left badge: FRONT DESK
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(14.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.90f))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    painter = painterResource(id = R.drawable.keys),
                                    contentDescription = null,
                                    tint = MindfulBrown,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "FRONT DESK",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MindfulBrown
                                )
                            }
                        }

                        // Bottom-right speaker button
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(12.dp)
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.95f))
                                .clickable { ttsManager.speak(challenge.phrase, languageCode) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.speaker),
                                contentDescription = "Listen Target Phrase",
                                tint = MindfulBrown,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "TARGET PHRASE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MindfulBrown60,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "“${challenge.phrase}”",
                        fontFamily = ClashGroteskFontFamily,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = MindfulBrown,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "“${challenge.translation}”",
                        fontSize = 16.sp,
                        color = MindfulBrown80,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Phonetic Pill
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFF7F3EE))
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = challenge.phoneticHint,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MindfulBrown
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Listening Status Pill
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        when (practiceState) {
                            SpeechPracticeState.CORRECT -> Color(0xFFD8F3DC)
                            SpeechPracticeState.INCORRECT -> Color(0xFFFFD8D8)
                            SpeechPracticeState.LISTENING -> Color(0xFFFFEAD9)
                            else -> Color(0xFFFFF0E6)
                        }
                    )
                    .padding(horizontal = 18.dp, vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    when (practiceState) {
                        SpeechPracticeState.LISTENING -> {
                            Text(
                                text = "● ● ●  Listening ...  ● ● ●",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MindfulBrown
                            )
                        }
                        SpeechPracticeState.CORRECT -> {
                            Text(
                                text = "✓  Perfect Pronunciation!",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2D6A4F)
                            )
                        }
                        SpeechPracticeState.INCORRECT -> {
                            Text(
                                text = "Try again! Tap mic to repeat",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFB02A37)
                            )
                        }
                        else -> {
                            Text(
                                text = "● ● ●  Listening  ● ● ●",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MindfulBrown60
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Pronunciation Tip Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(3.dp, RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF4EC))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFDEC9)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.idea),
                            contentDescription = null,
                            tint = MindfulBrown,
                            modifier = Modifier.size(17.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "PRONUNCIATION TIP",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MindfulBrown60,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = hotelDetails.pronunciationTip,
                            fontSize = 13.sp,
                            color = MindfulBrown80,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Mic Button & Skip Action
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(
                        if (practiceState == SpeechPracticeState.CORRECT) Color(0xFF2A9D8F)
                        else MindfulBrown
                    )
                    .clickable { onMicClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(
                        id = if (practiceState == SpeechPracticeState.CORRECT) R.drawable.tick
                        else R.drawable.mic
                    ),
                    contentDescription = "Record Voice",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = when (practiceState) {
                    SpeechPracticeState.LISTENING -> "Listening ... $spokenTranscript"
                    SpeechPracticeState.CORRECT -> "Tap to complete mission"
                    SpeechPracticeState.INCORRECT -> "Almost! Tap mic to retry"
                    else -> "Tap to record your voice"
                },
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = MindfulBrown80
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Can't speak right now",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = MindfulBrown80,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onSkipSpeaking() }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

// ─── PHARMACY MISSION STEPS ────────────────────────────────────────────────────

@Composable
private fun PharmacyCounterStep(
    mission: MissionData,
    pharmacyDetails: PharmacyMissionDetails,
    selectedSymptomId: String?,
    languageCode: String,
    ttsManager: TextToSpeechManager,
    onSelectSymptom: (PharmacySymptomOption) -> Unit,
    onListenScene: () -> Unit,
    onOrderMedicine: () -> Unit,
    onBackClick: () -> Unit,
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(1.dp, MindfulBrown10, CircleShape)
                        .clickable { onBackClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.back),
                        contentDescription = "Back",
                        tint = MindfulBrown,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Text(
                    text = mission.title.ifEmpty { "Mission 3: La Farmacia" },
                    fontFamily = ClashGroteskFontFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MindfulBrown,
                    modifier = Modifier.weight(1f)
                )

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(1.dp, MindfulBrown10, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.profile),
                        contentDescription = "Profile",
                        tint = MindfulBrown,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Step Progress Row: PASO 1 DE 3 | 33% Completado
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PASO 1 DE 3",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MindfulBrown60,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "33% Completado",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MindfulBrown
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            LinearProgressIndicator(
                progress = { 0.33f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = MindfulBrown,
                trackColor = MindfulBrown10
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Pharmacy Location Pill & Title
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFFFF2EB))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "📍", fontSize = 12.sp)
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = pharmacyDetails.pharmacyName,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MindfulBrown80
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = pharmacyDetails.counterTitle,
                fontFamily = ClashGroteskFontFamily,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = MindfulBrown
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Explain your symptoms to the pharmacist and ask for headache medicine.",
                fontSize = 14.sp,
                color = MindfulBrown80,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Pharmacy Hero Image Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .shadow(6.dp, RoundedCornerShape(26.dp)),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.pharmacy),
                        contentDescription = "Farmacia Mostrador",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    // Top Left Badge: Farmacia - Atención
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(14.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.90f))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(MindfulBrown)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Farmacia - Atención",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MindfulBrown
                            )
                        }
                    }

                    // Bottom Right Button: Escuchar Escena
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(14.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.95f))
                            .clickable { onListenScene() }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painter = painterResource(id = R.drawable.speaker),
                                contentDescription = "Escuchar Escena",
                                tint = MindfulBrown,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Escuchar Escena",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MindfulBrown
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Symptom Selection Section Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SELECT YOUR SYMPTOM EXPLANATION",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MindfulBrown60,
                    letterSpacing = 1.sp
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "文A",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MindfulBrown80
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = remember(languageCode) {
                            val cfg = LanguageRegistry.getByCode(languageCode)
                            "${cfg.name} (${cfg.code.uppercase()})"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MindfulBrown80
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Symptom Options List
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                pharmacyDetails.symptomOptions.forEach { option ->
                    val isSelected = selectedSymptomId == option.id

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(if (isSelected) 6.dp else 2.dp, RoundedCornerShape(22.dp))
                            .clip(RoundedCornerShape(22.dp))
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) MindfulBrown else MindfulBrown10,
                                shape = RoundedCornerShape(22.dp)
                            )
                            .clickable { onSelectSymptom(option) },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) MindfulBrown else Color.White
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Option Icon Box
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) Color.White.copy(alpha = 0.20f)
                                        else Color(0xFFF7F3EE)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                when (option.iconType) {
                                    "kit" -> {
                                        Icon(
                                            painter = painterResource(id = R.drawable.bags),
                                            contentDescription = null,
                                            tint = if (isSelected) Color.White else MindfulBrown,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    "bottle" -> {
                                        Icon(
                                            painter = painterResource(id = R.drawable.bottles),
                                            contentDescription = null,
                                            tint = if (isSelected) Color.White else MindfulBrown,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    else -> {
                                        Icon(
                                            painter = painterResource(id = R.drawable.star),
                                            contentDescription = null,
                                            tint = if (isSelected) Color.White else MindfulBrown,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = option.targetText,
                                    fontFamily = ClashGroteskFontFamily,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else MindfulBrown
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = option.nativeTranslation,
                                    fontSize = 13.sp,
                                    color = if (isSelected) Color(0xFFFFD6C0) else MindfulBrown60
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            // Checkmark or selector badge
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Color.White),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.tick),
                                        contentDescription = "Selected",
                                        tint = MindfulBrown,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFF7F3EE)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.profile),
                                        contentDescription = "Option",
                                        tint = MindfulBrown60,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Consejo Farmacéutico Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(3.dp, RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3EC))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFDEC9)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.idea),
                            contentDescription = null,
                            tint = MindfulBrown,
                            modifier = Modifier.size(17.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "Consejo Farmacéutico",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MindfulBrown
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = pharmacyDetails.pharmaceuticalTip,
                            fontSize = 13.sp,
                            color = MindfulBrown80,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Pedir Medicamento CTA Button
        Button(
            onClick = onOrderMedicine,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .shadow(6.dp, RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MindfulBrown)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Pedir Medicamento",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    painter = painterResource(id = R.drawable.arrow_right),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun PharmacyVerificationStep(
    mission: MissionData,
    pharmacyDetails: PharmacyMissionDetails,
    items: List<PackingItem>,
    selectedIds: Set<String>,
    languageCode: String,
    ttsManager: TextToSpeechManager,
    onToggleItem: (PackingItem) -> Unit,
    onListenRequested: () -> Unit,
    onContinueToAdvice: () -> Unit,
    onBackClick: () -> Unit,
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(1.dp, MindfulBrown10, CircleShape)
                        .clickable { onBackClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.back),
                        contentDescription = "Back",
                        tint = MindfulBrown,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Text(
                    text = mission.title.ifEmpty { "Mission 3: La Farmacia" },
                    fontFamily = ClashGroteskFontFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MindfulBrown,
                    modifier = Modifier.weight(1f)
                )

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(1.dp, MindfulBrown10, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.profile),
                        contentDescription = "Profile",
                        tint = MindfulBrown,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Step Progress Row: PASO 2 DE 3 | 2 DE 2 SELECCIONADO
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PASO 2 DE 3",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MindfulBrown60,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "${selectedIds.size} DE 2 SELECCIONADO",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MindfulBrown
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            LinearProgressIndicator(
                progress = { 0.66f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = MindfulBrown,
                trackColor = MindfulBrown10
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Verificación del Medicamento",
                fontFamily = ClashGroteskFontFamily,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = MindfulBrown
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Select the correct headache relief medicine and water bottle recommended by the pharmacist.",
                fontSize = 14.sp,
                color = MindfulBrown80
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Requested Medicine Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(4.dp, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFE0D0)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.bottles),
                            contentDescription = null,
                            tint = MindfulBrown,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "MEDICAMENTO REQUERIDO",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MindfulBrown60,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = pharmacyDetails.requestedMedicineName,
                            fontFamily = ClashGroteskFontFamily,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = MindfulBrown
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF7F3EE))
                            .clickable { onListenRequested() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.speaker),
                            contentDescription = "Listen",
                            tint = MindfulBrown,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 2x2 Grid of Medicine Items (meds, capsule, bottles, lemons)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                val chunkedItems = items.chunked(2)
                chunkedItems.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEach { item ->
                            val isSelected = selectedIds.contains(item.id)
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(165.dp)
                                    .shadow(if (isSelected) 6.dp else 2.dp, RoundedCornerShape(24.dp))
                                    .clip(RoundedCornerShape(24.dp))
                                    .border(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) MindfulBrown else MindfulBrown10,
                                        shape = RoundedCornerShape(24.dp)
                                    )
                                    .clickable { onToggleItem(item) },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) Color(0xFFFFF6EE) else Color.White
                                )
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    // Selection Checkbox/Radio in top-right
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(10.dp)
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isSelected) MindfulBrown
                                                else Color.White
                                            )
                                            .border(
                                                1.5.dp,
                                                if (isSelected) MindfulBrown else MindfulBrown60.copy(alpha = 0.4f),
                                                CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSelected) {
                                            Icon(
                                                painter = painterResource(id = R.drawable.tick),
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }

                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Image(
                                            painter = painterResource(id = item.getResolvedImageRes()),
                                            contentDescription = item.targetName,
                                            modifier = Modifier
                                                .size(70.dp)
                                                .clip(RoundedCornerShape(16.dp)),
                                            contentScale = ContentScale.Crop
                                        )

                                        Spacer(modifier = Modifier.height(10.dp))

                                        Text(
                                            text = item.targetName,
                                            fontFamily = ClashGroteskFontFamily,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MindfulBrown,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1
                                        )

                                        Spacer(modifier = Modifier.height(2.dp))

                                        Text(
                                            text = item.nativeTranslation,
                                            fontSize = 11.sp,
                                            color = MindfulBrown60,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Pharmacist Confirmation Card: ¡Perfecto!
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(3.dp, RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF2EB))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFDEC9)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.tickcircle),
                            contentDescription = null,
                            tint = MindfulBrown,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "¡Perfecto!",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MindfulBrown
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = pharmacyDetails.pharmacistFeedback,
                            fontSize = 13.sp,
                            color = MindfulBrown80,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Continuar al Consejo CTA Button
        Button(
            onClick = onContinueToAdvice,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .shadow(6.dp, RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MindfulBrown)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Continuar al Consejo",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    painter = painterResource(id = R.drawable.arrow_right),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun PharmacySpeakingStep(
    mission: MissionData,
    pharmacyDetails: PharmacyMissionDetails,
    challenge: SpeakingChallenge,
    practiceState: SpeechPracticeState,
    spokenTranscript: String,
    languageCode: String,
    ttsManager: TextToSpeechManager,
    speechManager: SpeechRecognizerManager,
    onMicClick: () -> Unit,
    onSkipSpeaking: () -> Unit,
    onBackClick: () -> Unit,
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(1.dp, MindfulBrown10, CircleShape)
                        .clickable { onBackClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.back),
                        contentDescription = "Back",
                        tint = MindfulBrown,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Text(
                    text = mission.title.ifEmpty { "Mission 3: La Farmacia" },
                    fontFamily = ClashGroteskFontFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MindfulBrown,
                    modifier = Modifier.weight(1f)
                )

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(1.dp, MindfulBrown10, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.profile),
                        contentDescription = "Profile",
                        tint = MindfulBrown,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Step Indicator Row: PASO 3 DE 3 • FARMACIA & indicator bars
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "💊", fontSize = 12.sp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "PASO 3 DE 3 • FARMACIA",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MindfulBrown80,
                        letterSpacing = 1.sp
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                        modifier = Modifier
                            .size(width = 16.dp, height = 4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(MindfulBrown)
                    )
                    Box(
                        modifier = Modifier
                            .size(width = 16.dp, height = 4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(MindfulBrown)
                    )
                    Box(
                        modifier = Modifier
                            .size(width = 16.dp, height = 4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(MindfulBrown)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Reto de Pronunciación",
                fontFamily = ClashGroteskFontFamily,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = MindfulBrown
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Listen and practice asking for the medicine dosage.",
                fontSize = 14.sp,
                color = MindfulBrown80
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Main Challenge Card with meds image
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(6.dp, RoundedCornerShape(28.dp)),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Image Container
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                    ) {
                        Image(
                            painter = painterResource(id = challenge.getResolvedImageRes()),
                            contentDescription = "Medicine",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)),
                            contentScale = ContentScale.Crop
                        )

                        // Top-left badge: FARMACIA SAN JERÓNIMO
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(14.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.90f))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    painter = painterResource(id = R.drawable.home),
                                    contentDescription = null,
                                    tint = MindfulBrown,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "FARMACIA SAN JERÓNIMO",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MindfulBrown
                                )
                            }
                        }

                        // Bottom-right speaker button
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(12.dp)
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.95f))
                                .clickable { ttsManager.speak(challenge.phrase, languageCode) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.speaker),
                                contentDescription = "Listen Target Phrase",
                                tint = MindfulBrown,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "TARGET PHRASE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MindfulBrown60,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "“${challenge.phrase}”",
                        fontFamily = ClashGroteskFontFamily,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = MindfulBrown,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "“${challenge.translation}”",
                        fontSize = 16.sp,
                        color = MindfulBrown80,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Phonetic Pill
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFF7F3EE))
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painter = painterResource(id = R.drawable.profile),
                                contentDescription = null,
                                tint = MindfulBrown60,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = challenge.phoneticHint,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MindfulBrown
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Listening Status Pill
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        when (practiceState) {
                            SpeechPracticeState.CORRECT -> Color(0xFFD8F3DC)
                            SpeechPracticeState.INCORRECT -> Color(0xFFFFD8D8)
                            SpeechPracticeState.LISTENING -> Color(0xFFFFEAD9)
                            else -> Color(0xFFFFF0E6)
                        }
                    )
                    .padding(horizontal = 18.dp, vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    when (practiceState) {
                        SpeechPracticeState.LISTENING -> {
                            Text(
                                text = "● Escuchando con atención . . .",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MindfulBrown
                            )
                        }
                        SpeechPracticeState.CORRECT -> {
                            Text(
                                text = "✓  ¡Excelente pronunciación!",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2D6A4F)
                            )
                        }
                        SpeechPracticeState.INCORRECT -> {
                            Text(
                                text = "Inténtalo de nuevo. Toca el micrófono",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFB02A37)
                            )
                        }
                        else -> {
                            Text(
                                text = "● Escuchando con atención . . .",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MindfulBrown60
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Consejo de Pronunciación Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(3.dp, RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF4EC))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFDEC9)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.idea),
                            contentDescription = null,
                            tint = MindfulBrown,
                            modifier = Modifier.size(17.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "CONSEJO DE PRONUNCIACIÓN",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MindfulBrown60,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = pharmacyDetails.pronunciationTip,
                            fontSize = 13.sp,
                            color = MindfulBrown80,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Mic Button & Skip Action
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(
                        if (practiceState == SpeechPracticeState.CORRECT) Color(0xFF2A9D8F)
                        else MindfulBrown
                    )
                    .clickable { onMicClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(
                        id = if (practiceState == SpeechPracticeState.CORRECT) R.drawable.tick
                        else R.drawable.mic
                    ),
                    contentDescription = "Record Voice",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = when (practiceState) {
                    SpeechPracticeState.LISTENING -> "Escuchando ... $spokenTranscript"
                    SpeechPracticeState.CORRECT -> "Toca para completar misión"
                    SpeechPracticeState.INCORRECT -> "TOCA PARA VOLVER A PRACTICAR"
                    else -> "TOCA PARA VOLVER A PRACTICAR"
                },
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MindfulBrown80,
                letterSpacing = 0.5.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Can't speak right now",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = MindfulBrown80,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onSkipSpeaking() }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}


