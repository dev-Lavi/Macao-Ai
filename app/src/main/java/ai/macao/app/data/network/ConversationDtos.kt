package ai.macao.app.data.network

data class StartConversationRequest(
    val languageCode: String,
    val levelId: String,
    val lessonId: String,
    val nativeLanguage: String = "en"
)

data class StartConversationResponse(
    val sessionId: String,
    val languageCode: String,
    val levelId: String,
    val lessonId: String,
    val turnNumber: Int,
    val totalTurns: Int,
    val target: ConversationTarget
)

data class ConversationTarget(
    val id: String = "",
    val targetText: String = "",
    val romanization: String = "",
    val meaning: String = "",
    val topic: String? = null
)

data class ConversationTurnRequest(
    val turnNumber: Int,
    val transcript: String,
    val languageCode: String? = null,
    val timeSpentSeconds: Int? = null
)

data class ConversationTurnResponse(
    val sessionId: String = "",
    val checkpointId: String? = null,
    val turnNumber: Int = 1,
    val nextTurnNumber: Int? = null,
    val understood: Boolean = false,
    val score: Int = 0,
    val shouldRetry: Boolean = false,
    val correction: ConversationMessageDetail? = null,
    val owlReply: ConversationMessageDetail? = null,
    val nextTurn: Boolean = false,
    val completed: Boolean = false,
    val nextTarget: ConversationTarget? = null,
    val isMilestone: Boolean = false,
    val milestoneBonusXp: Int = 0,
    val milestoneBadge: String? = null,
    val xpAwarded: Int = 0,
    val checkpointSaved: Boolean = true
)

data class ConversationMessageDetail(
    val text: String = "",
    val romanization: String = "",
    val meaning: String = ""
)

data class CompleteConversationRequest(
    val timeSpentSeconds: Int
)

data class CompleteConversationResponse(
    val sessionId: String,
    val averageScore: Int,
    val xpEarned: Int,
    val totalXp: Int,
    val streak: StreakResponse,
    val completedLessonsCount: Int,
    val levelUnlocked: Boolean,
    val unlockMessage: String
)

data class ConversationCheckpointResponse(
    val isResume: Boolean = false,
    val checkpointId: String = "",
    val languageCode: String = "",
    val currentTurn: Int = 1,
    val milestoneLevel: Int = 1,
    val turnsUntilNextMilestone: Int = 5,
    val currentTopic: String = "introduction",
    val currentTarget: ConversationTarget? = null,
    val recentHistory: List<ConversationHistoryItemDto>? = emptyList(),
    val usedSentences: List<String>? = emptyList(),
    val accumulatedXp: Int = 0,
    val userMemory: Map<String, Any>? = null
) {
    val safeRecentHistory: List<ConversationHistoryItemDto> get() = recentHistory.orEmpty()
    val safeUsedSentences: List<String> get() = usedSentences.orEmpty()
}

data class ConversationHistoryItemDto(
    val role: String = "",
    val text: String = "",
    val romanization: String = "",
    val meaning: String = ""
)

data class ResetConversationRequest(
    val languageCode: String,
    val nativeLanguage: String = "en"
)
