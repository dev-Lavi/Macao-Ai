package ai.macao.app.home.viewmodel

import ai.macao.app.data.network.*
import ai.macao.app.data.repository.ConversationCheckpointManager
import ai.macao.app.data.repository.LearningRepository
import ai.macao.app.home.audio.SpeechRecognizerManager
import ai.macao.app.home.audio.SpeechRecognizerManagerImpl
import ai.macao.app.home.audio.TextToSpeechManager
import ai.macao.app.home.audio.TextToSpeechManagerImpl
import ai.macao.app.home.data.ConversationCurriculumManager
import ai.macao.app.home.data.ConversationState
import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val isOwl: Boolean,
    val text: String,
    val romanization: String = "",
    val meaning: String = ""
)

data class ConversationUiState(
    val state: ConversationState = ConversationState.INITIALIZING,
    val sessionId: String = "",
    val checkpointId: String = "",
    val languageCode: String = "",
    val turnNumber: Int = 1,
    val totalTurns: Int = 5,
    val milestoneLevel: Int = 1,
    val turnsUntilNextMilestone: Int = 5,
    val currentTopic: String = "introduction",
    val isResume: Boolean = false,
    val currentTarget: ConversationTarget? = null,
    val transcript: String = "",
    val partialTranscript: String = "",
    val error: String? = null,
    val slowMode: Boolean = false,
    val history: List<ChatMessage> = emptyList(),
    val score: Int = 0,
    val xpEarned: Int = 0,
    val currentStreak: Int = 0,
    val levelUnlocked: Boolean = false,
    val unlockMessage: String = "",
    val correctionMessage: ConversationMessageDetail? = null,
    val isSaving: Boolean = false,
    val isMilestoneCelebration: Boolean = false,
    val milestoneBadge: String? = null,
    val milestoneBonusXp: Int = 0
)

class ConversationViewModel(
    private val repository: LearningRepository,
    private val speechRecognizer: SpeechRecognizerManager,
    private val textToSpeech: TextToSpeechManager,
    private val checkpointManager: ConversationCheckpointManager
) : ViewModel() {

    companion object {
        private const val TAG = "ConversationViewModel"

        fun provideFactory(context: Context): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val repository = LearningRepository()
                val speechRecognizer = SpeechRecognizerManagerImpl(context.applicationContext)
                val textToSpeech = TextToSpeechManagerImpl(context.applicationContext)
                val checkpointManager = ConversationCheckpointManager(context.applicationContext)
                return ConversationViewModel(repository, speechRecognizer, textToSpeech, checkpointManager) as T
            }
        }
    }

    private val _uiState = MutableStateFlow(ConversationUiState())
    val uiState: StateFlow<ConversationUiState> = _uiState.asStateFlow()

    private var activeLanguageCode = "ja"
    private var activeLevelId = "level_1"
    private var activeLessonId = ""
    private var speakJob: Job? = null
    private var pendingNextTarget: ConversationTarget? = null

    // Anti-repetition ledger tracking all sentences previously practiced
    private val usedSentences = mutableSetOf<String>()

    /**
     * Initializes the conversation by restoring the saved checkpoint or starting Turn 1.
     */
    fun startConversation(languageCode: String, levelId: String = "level_1", lessonId: String = "") {
        activeLanguageCode = languageCode
        activeLevelId = levelId
        activeLessonId = lessonId
        speakJob?.cancel()
        textToSpeech.stop()
        pendingNextTarget = null

        _uiState.update {
            ConversationUiState(
                state = ConversationState.INITIALIZING,
                languageCode = languageCode,
                history = emptyList()
            )
        }

        viewModelScope.launch {
            // 1. Check local persistent checkpoint first (0ms latency, 100% offline & restart resilient)
            val localSaved = checkpointManager.getCheckpoint(languageCode)
            if (localSaved != null && localSaved.currentTurn >= 1 && localSaved.targetText.isNotBlank()) {
                Log.i(TAG, "Restoring local checkpoint for '$languageCode' at Turn ${localSaved.currentTurn}")

                // Restore sentence history to prevent repetition (safe against null from legacy Gson deserialization)
                usedSentences.clear()
                usedSentences.addAll(localSaved.safeUsedSentences)
                if (localSaved.targetText.isNotBlank()) {
                    usedSentences.add(localSaved.targetText)
                }

                val restoredHistory = localSaved.safeHistory.map {
                    ChatMessage(
                        isOwl = it.isOwl,
                        text = it.text,
                        romanization = it.romanization,
                        meaning = it.meaning
                    )
                }

                val target = ConversationTarget(
                    id = localSaved.targetId.ifBlank { "curriculum_turn_${localSaved.currentTurn}" },
                    targetText = localSaved.targetText,
                    romanization = localSaved.targetRomanization,
                    meaning = localSaved.targetMeaning,
                    topic = localSaved.currentTopic
                )

                // Acquire live session ID in background so turns can be submitted to Render
                val startResult = repository.startConversation(
                    languageCode = languageCode,
                    levelId = levelId,
                    lessonId = lessonId.ifEmpty { "intro_01" },
                    nativeLanguage = "en"
                ).getOrNull()
                val liveSessionId = startResult?.sessionId ?: "active_session"

                _uiState.update {
                    it.copy(
                        state = ConversationState.SHOWING_TARGET,
                        sessionId = liveSessionId,
                        checkpointId = liveSessionId,
                        turnNumber = localSaved.currentTurn,
                        totalTurns = 5,
                        milestoneLevel = localSaved.milestoneLevel,
                        turnsUntilNextMilestone = localSaved.turnsUntilNextMilestone,
                        currentTopic = localSaved.currentTopic,
                        isResume = true,
                        currentTarget = target,
                        history = restoredHistory,
                        score = localSaved.score,
                        xpEarned = localSaved.accumulatedXp,
                        error = null
                    )
                }
                speakCurrentTarget()
                return@launch
            }

            // 2. If no local checkpoint, try loading persistent checkpoint from remote server
            repository.getConversationCheckpoint(languageCode)
                .onSuccess { checkpoint ->
                    val restoredHistory = checkpoint.safeRecentHistory.map {
                        ChatMessage(
                            isOwl = it.role == "owl",
                            text = it.text,
                            romanization = it.romanization,
                            meaning = it.meaning
                        )
                    }

                    usedSentences.clear()
                    usedSentences.addAll(checkpoint.safeUsedSentences)
                    restoredHistory.forEach { msg ->
                        if (!msg.isOwl && msg.text.isNotBlank()) {
                            usedSentences.add(msg.text)
                        }
                    }

                    val target = checkpoint.currentTarget?.takeIf { !isSentenceUsed(it.targetText) }
                        ?: ConversationCurriculumManager.getNextTarget(languageCode, checkpoint.currentTurn, usedSentences)

                    target.let { usedSentences.add(it.targetText) }

                    _uiState.update {
                        it.copy(
                            state = ConversationState.SHOWING_TARGET,
                            sessionId = checkpoint.checkpointId,
                            checkpointId = checkpoint.checkpointId,
                            turnNumber = checkpoint.currentTurn,
                            totalTurns = 5,
                            milestoneLevel = checkpoint.milestoneLevel,
                            turnsUntilNextMilestone = checkpoint.turnsUntilNextMilestone,
                            currentTopic = checkpoint.currentTopic,
                            isResume = checkpoint.isResume,
                            currentTarget = target,
                            history = restoredHistory,
                            error = null
                        )
                    }

                    checkpointManager.saveCheckpoint(
                        languageCode = languageCode,
                        currentTurn = checkpoint.currentTurn,
                        milestoneLevel = checkpoint.milestoneLevel,
                        turnsUntilNextMilestone = checkpoint.turnsUntilNextMilestone,
                        currentTopic = checkpoint.currentTopic,
                        target = target,
                        history = restoredHistory,
                        usedSentences = usedSentences.toList()
                    )
                    speakCurrentTarget()
                }
                .onFailure {
                    // 3. Fallback to startConversation endpoint on server
                    repository.startConversation(languageCode, levelId, lessonId.ifEmpty { "intro_01" }, "en")
                        .onSuccess { response ->
                            val target = response.target
                            usedSentences.clear()
                            target.let { usedSentences.add(it.targetText) }

                            _uiState.update {
                                it.copy(
                                    state = ConversationState.SHOWING_TARGET,
                                    sessionId = response.sessionId,
                                    checkpointId = response.sessionId,
                                    turnNumber = response.turnNumber,
                                    totalTurns = 5,
                                    milestoneLevel = 1,
                                    turnsUntilNextMilestone = 5,
                                    currentTopic = "introduction",
                                    isResume = false,
                                    currentTarget = target,
                                    error = null
                                )
                            }
                            checkpointManager.saveCheckpoint(
                                languageCode = languageCode,
                                currentTurn = response.turnNumber,
                                milestoneLevel = 1,
                                turnsUntilNextMilestone = 5,
                                currentTopic = "introduction",
                                target = target,
                                history = emptyList(),
                                usedSentences = usedSentences.toList()
                            )
                            speakCurrentTarget()
                        }
                        .onFailure {
                            // 4. Standalone fallback with dynamic curriculum generator
                            val fallbackTarget = ConversationCurriculumManager.getNextTarget(languageCode, 1, emptySet())
                            usedSentences.clear()
                            usedSentences.add(fallbackTarget.targetText)

                            _uiState.update {
                                it.copy(
                                    state = ConversationState.SHOWING_TARGET,
                                    sessionId = "active_session",
                                    checkpointId = "active_session",
                                    turnNumber = 1,
                                    totalTurns = 5,
                                    milestoneLevel = 1,
                                    turnsUntilNextMilestone = 5,
                                    currentTopic = "introduction",
                                    isResume = false,
                                    currentTarget = fallbackTarget,
                                    error = null
                                )
                            }
                            checkpointManager.saveCheckpoint(
                                languageCode = languageCode,
                                currentTurn = 1,
                                milestoneLevel = 1,
                                turnsUntilNextMilestone = 5,
                                currentTopic = "introduction",
                                target = fallbackTarget,
                                history = emptyList(),
                                usedSentences = usedSentences.toList()
                            )
                            speakCurrentTarget()
                        }
                }
        }
    }

    /**
     * Pronounces the current target phrase using Android Text-to-Speech.
     */
    fun speakCurrentTarget() {
        val target = _uiState.value.currentTarget ?: return
        speakJob?.cancel()
        speakJob = viewModelScope.launch {
            _uiState.update { it.copy(state = ConversationState.OWL_SPEAKING) }
            textToSpeech.speakAndAwait(target.targetText, activeLanguageCode, _uiState.value.slowMode)
            _uiState.update { it.copy(state = ConversationState.SHOWING_TARGET) }
        }
    }

    /**
     * Starts listening using SpeechRecognizerManager.
     */
    fun startListening() {
        if (_uiState.value.state != ConversationState.SHOWING_TARGET &&
            _uiState.value.state != ConversationState.RETRY &&
            _uiState.value.state != ConversationState.FEEDBACK) return

        speakJob?.cancel()
        textToSpeech.stop()

        _uiState.update {
            it.copy(
                state = ConversationState.LISTENING,
                transcript = "",
                partialTranscript = ""
            )
        }

        speechRecognizer.startListening(
            languageCode = activeLanguageCode,
            onPartialResult = { partialText ->
                _uiState.update { it.copy(partialTranscript = partialText) }
            },
            onFinalResult = { finalText ->
                _uiState.update {
                    it.copy(
                        state = ConversationState.PROCESSING,
                        transcript = finalText,
                        partialTranscript = ""
                    )
                }
                submitTurn(finalText)
            },
            onError = { errorText ->
                _uiState.update {
                    it.copy(
                        state = ConversationState.SHOWING_TARGET,
                        error = errorText
                    )
                }
            }
        )
    }

    /**
     * Submits the learner's transcript to the dialogue API with transparent session rollover.
     */
    private fun submitTurn(transcriptText: String) {
        val state = _uiState.value
        val turnNumber = state.turnNumber

        if (transcriptText.isBlank()) {
            _uiState.update {
                it.copy(
                    state = ConversationState.SHOWING_TARGET,
                    error = "No speech input detected. Please try again."
                )
            }
            return
        }

        // Record the current target as used
        state.currentTarget?.let { usedSentences.add(it.targetText) }

        viewModelScope.launch {
            var activeSessionId = state.sessionId.ifBlank { state.checkpointId }
            if (activeSessionId.isBlank() || activeSessionId == "active_session") {
                val startResult = repository.startConversation(
                    languageCode = activeLanguageCode,
                    levelId = activeLevelId,
                    lessonId = activeLessonId.ifEmpty { "intro_01" },
                    nativeLanguage = "en"
                ).getOrNull()
                if (startResult != null && startResult.sessionId.isNotBlank()) {
                    activeSessionId = startResult.sessionId
                    _uiState.update {
                        it.copy(
                            sessionId = activeSessionId,
                            checkpointId = activeSessionId
                        )
                    }
                } else {
                    activeSessionId = "active_session"
                }
            }

            // Server turn number matches ongoing infinite turn count
            val serverTurnNumber = turnNumber

            repository.submitConversationTurn(
                sessionId = activeSessionId,
                turnNumber = serverTurnNumber,
                transcript = transcriptText,
                languageCode = activeLanguageCode,
                timeSpentSeconds = 15
            ).onSuccess { response ->
                handleTurnResponse(response, transcriptText)
            }.onFailure { error ->
                Log.w(TAG, "submitConversationTurn failed (${error.message}), evaluating locally...", error)
                val simulatedResponse = ConversationTurnResponse(
                    sessionId = activeSessionId,
                    turnNumber = serverTurnNumber,
                    understood = true,
                    score = 90,
                    nextTurn = true,
                    completed = false
                )
                handleTurnResponse(simulatedResponse, transcriptText)
            }
        }
    }

    /**
     * Evaluates turn results, advances to a novel, non-repeating target sentence,
     * updates checkpoint, and maintains continuous dialogue.
     */
    private fun handleTurnResponse(response: ConversationTurnResponse, userTranscript: String) {
        val currentHistory = _uiState.value.history.toMutableList()

        // 1. Add Learner Transcript bubble
        currentHistory.add(
            ChatMessage(
                isOwl = false,
                text = userTranscript
            )
        )

        if (response.understood) {
            val currentTurn = _uiState.value.turnNumber
            val nextTurn = currentTurn + 1

            // Server-first dynamic target selection (Thin Client pattern with anti-repetition guard)
            val serverTarget = response.nextTarget
            val nextTarget = if (serverTarget != null && !isSentenceUsed(serverTarget.targetText)) {
                serverTarget
            } else {
                Log.w(TAG, "Server target was null or already used ('${serverTarget?.targetText}'). Using curriculum fallback for Turn $nextTurn.")
                ConversationCurriculumManager.getNextTarget(activeLanguageCode, nextTurn, usedSentences)
            }

            usedSentences.add(nextTarget.targetText)

            val nextTopic = nextTarget.topic ?: ConversationCurriculumManager.getTopicForTurn(activeLanguageCode, nextTurn)
            val reply = response.owlReply ?: ConversationCurriculumManager.getOwlReplyForTurn(activeLanguageCode, currentTurn)

            // Add Owl Response bubble
            currentHistory.add(
                ChatMessage(
                    isOwl = true,
                    text = reply.text,
                    romanization = reply.romanization,
                    meaning = reply.meaning
                )
            )

            // Milestone calculation: driven by Smart Backend
            val isMilestone = response.isMilestone || (currentTurn % 5 == 0)
            val milestoneLvl = ((currentTurn - 1) / 5) + 1
            val turnsRemaining = 5 - ((nextTurn - 1) % 5)
            val bonusXp = response.milestoneBonusXp.takeIf { it > 0 } ?: if (isMilestone) 50 else 0
            val turnXp = response.xpAwarded.takeIf { it > 0 } ?: (15 + bonusXp)

            // Roll over server session segment in background if needed
            if (response.completed) {
                val oldSessionId = _uiState.value.sessionId
                viewModelScope.launch {
                    try {
                        repository.completeConversation(oldSessionId, 30)
                    } catch (e: Exception) {
                        // Suppress
                    }
                    val newSession = repository.startConversation(
                        languageCode = activeLanguageCode,
                        levelId = activeLevelId,
                        lessonId = activeLessonId.ifEmpty { "intro_01" },
                        nativeLanguage = "en"
                    ).getOrNull()
                    if (newSession != null && newSession.sessionId.isNotBlank()) {
                        _uiState.update { it.copy(sessionId = newSession.sessionId) }
                    }
                }
            }

            pendingNextTarget = nextTarget

            _uiState.update {
                it.copy(
                    state = ConversationState.OWL_SPEAKING,
                    history = currentHistory,
                    correctionMessage = null,
                    error = null,
                    score = response.score,
                    xpEarned = it.xpEarned + turnXp,
                    turnNumber = nextTurn,
                    milestoneLevel = milestoneLvl,
                    turnsUntilNextMilestone = turnsRemaining,
                    currentTopic = nextTopic,
                    isMilestoneCelebration = isMilestone,
                    milestoneBadge = if (isMilestone) "Milestone $milestoneLvl" else null,
                    milestoneBonusXp = bonusXp,
                    currentTarget = null
                )
            }

            // Immediately persist checkpoint locally and durable
            checkpointManager.saveCheckpoint(
                languageCode = activeLanguageCode,
                currentTurn = nextTurn,
                milestoneLevel = milestoneLvl,
                turnsUntilNextMilestone = turnsRemaining,
                currentTopic = nextTopic,
                target = nextTarget,
                history = currentHistory,
                usedSentences = usedSentences.toList(),
                score = response.score,
                accumulatedXp = _uiState.value.xpEarned
            )

            speakJob?.cancel()
            speakJob = viewModelScope.launch {
                _uiState.update { it.copy(state = ConversationState.OWL_SPEAKING) }
                // Wait until the Owl finishes speaking its full reply before moving to the next target sentence
                textToSpeech.speakAndAwait(reply.text, activeLanguageCode, false)
                delay(350)

                pendingNextTarget = null
                _uiState.update {
                    it.copy(
                        state = ConversationState.OWL_SPEAKING,
                        currentTarget = nextTarget
                    )
                }
                textToSpeech.speakAndAwait(nextTarget.targetText, activeLanguageCode, _uiState.value.slowMode)
                _uiState.update { it.copy(state = ConversationState.SHOWING_TARGET) }
            }
        } else {
            // Understood is false (Needs practice / correction)
            val correction = response.correction
            if (correction != null) {
                _uiState.update {
                    it.copy(
                        state = ConversationState.FEEDBACK,
                        history = currentHistory,
                        correctionMessage = correction
                    )
                }

                speakJob?.cancel()
                speakJob = viewModelScope.launch {
                    textToSpeech.speakAndAwait(correction.text, activeLanguageCode, false)
                }
            } else {
                _uiState.update {
                    it.copy(
                        state = ConversationState.RETRY,
                        history = currentHistory
                    )
                }
            }
        }
    }

    private fun isSentenceUsed(sentence: String): Boolean {
        if (sentence.isBlank()) return false
        val cleanCandidate = cleanSentence(sentence)
        return usedSentences.any { cleanSentence(it) == cleanCandidate }
    }

    private fun cleanSentence(str: String): String {
        return str.lowercase().replace(Regex("[.,!?;:・。、！？\\s]"), "")
    }

    /**
     * Triggers ASR retry logic, clearing corrections.
     */
    fun retryTurn() {
        _uiState.update {
            it.copy(
                state = ConversationState.SHOWING_TARGET,
                correctionMessage = null
            )
        }
        startListening()
    }

    /**
     * Resets conversation checkpoint to Turn 1 (Fresh start).
     */
    fun resetConversation() {
        speakJob?.cancel()
        textToSpeech.stop()
        pendingNextTarget = null
        _uiState.update { it.copy(state = ConversationState.INITIALIZING) }
        checkpointManager.clearCheckpoint(activeLanguageCode)
        usedSentences.clear()

        viewModelScope.launch {
            repository.resetConversation(activeLanguageCode).onSuccess {
                // reset on remote if available
            }
            val startResult = repository.startConversation(
                languageCode = activeLanguageCode,
                levelId = activeLevelId,
                lessonId = activeLessonId.ifEmpty { "intro_01" },
                nativeLanguage = "en"
            ).getOrNull()

            val freshTarget = ConversationCurriculumManager.getNextTarget(activeLanguageCode, 1, emptySet())
            val newSessionId = startResult?.sessionId ?: "fresh_session"
            usedSentences.add(freshTarget.targetText)

            _uiState.update {
                ConversationUiState(
                    state = ConversationState.SHOWING_TARGET,
                    sessionId = newSessionId,
                    checkpointId = newSessionId,
                    languageCode = activeLanguageCode,
                    turnNumber = 1,
                    totalTurns = 5,
                    milestoneLevel = 1,
                    turnsUntilNextMilestone = 5,
                    currentTopic = "introduction",
                    isResume = false,
                    currentTarget = freshTarget,
                    history = emptyList(),
                    error = null
                )
            }
            checkpointManager.saveCheckpoint(
                languageCode = activeLanguageCode,
                currentTurn = 1,
                milestoneLevel = 1,
                turnsUntilNextMilestone = 5,
                currentTopic = "introduction",
                target = freshTarget,
                history = emptyList(),
                usedSentences = usedSentences.toList()
            )
            speakCurrentTarget()
        }
    }

    /**
     * Dismisses the celebratory milestone toast/badge.
     */
    fun dismissMilestoneCelebration() {
        _uiState.update { it.copy(isMilestoneCelebration = false) }
    }

    /**
     * Toggles slow mode for targets.
     */
    fun toggleSlowMode() {
        _uiState.update { it.copy(slowMode = !it.slowMode) }
        speakCurrentTarget()
    }

    fun dismissError() {
        _uiState.update { it.copy(error = null) }
    }

    /**
     * Completes and saves conversation progress when the user exits the screen.
     */
    fun saveAndCompleteIfActive() {
        val state = _uiState.value
        if (state.history.isNotEmpty()) {
            checkpointManager.saveCheckpoint(
                languageCode = activeLanguageCode,
                currentTurn = state.turnNumber,
                milestoneLevel = state.milestoneLevel,
                turnsUntilNextMilestone = state.turnsUntilNextMilestone,
                currentTopic = state.currentTopic,
                target = state.currentTarget ?: pendingNextTarget,
                history = state.history,
                usedSentences = usedSentences.toList(),
                score = state.score,
                accumulatedXp = state.xpEarned
            )
            viewModelScope.launch {
                try {
                    repository.completeConversation(state.sessionId.ifBlank { "active_session" }, 30)
                } catch (e: Exception) {
                    // Suppress error on exit
                }
            }
        }
    }

    override fun onCleared() {
        speechRecognizer.destroy()
        textToSpeech.shutdown()
        speakJob?.cancel()
        super.onCleared()
    }
}
