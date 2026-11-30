package ai.macao.app.data.repository

import ai.macao.app.data.network.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException

/**
 * Repository handling learning data, levels, lessons content, and progress tracking.
 * Connects directly to the Render REST API via [MacaoApiClient].
 */
class LearningRepository {

    private val api = MacaoApiClient.apiService

    /**
     * Fetches the complete list of levels with units and lessons for a target language.
     */
    suspend fun getLevels(languageCode: String): Result<List<LevelResponse>> = withContext(Dispatchers.IO) {
        runCatching {
            val response = api.getLevels(languageCode)
            if (response.success && response.data != null) {
                response.data
            } else {
                throw Exception(response.error?.message ?: "Failed to load levels.")
            }
        }
    }

    /**
     * Fetches the complete lesson content (items array) for a specific lesson.
     */
    suspend fun getLessonById(
        lessonId: String,
        languageCode: String,
        levelId: String
    ): Result<LessonContentResponse> = withContext(Dispatchers.IO) {
        runCatching {
            val response = api.getLessonById(lessonId, languageCode, levelId)
            if (response.success && response.data != null) {
                response.data
            } else {
                throw Exception(response.error?.message ?: "Failed to load lesson content.")
            }
        }
    }

    /**
     * Saves user lesson progress (XP, score, accuracy, completion state).
     */
    suspend fun saveProgress(
        languageCode: String,
        levelId: String,
        lessonId: String,
        score: Int,
        accuracy: Double,
        completed: Boolean,
        timeSpentSeconds: Int
    ): Result<ProgressSaveResultResponse> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = mapOf(
                "languageCode" to languageCode,
                "levelId" to levelId,
                "lessonId" to lessonId,
                "score" to score,
                "accuracy" to accuracy,
                "completed" to completed,
                "timeSpentSeconds" to timeSpentSeconds
            )
            val response = api.saveProgress(payload)
            if (response.success && response.data != null) {
                response.data
            } else {
                throw Exception(response.error?.message ?: "Failed to save lesson progress.")
            }
        }
    }

    /**
     * Checks requirements and unlocks the subsequent level on the server.
     */
    suspend fun unlockLevel(languageCode: String, levelId: String): Result<UnlockLevelResponse> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = mapOf(
                "languageCode" to languageCode,
                "levelId" to levelId
            )
            val response = api.unlockLevel(payload)
            if (response.success && response.data != null) {
                response.data
            } else {
                throw Exception(response.error?.message ?: "Failed to unlock level.")
            }
        }
    }

    /**
     * Retrieves overall user progress statistics for a language.
     */
    suspend fun getProgress(languageCode: String): Result<ProgressResponse> = withContext(Dispatchers.IO) {
        runCatching {
            val response = api.getProgress(languageCode)
            if (response.success && response.data != null) {
                response.data
            } else {
                throw Exception(response.error?.message ?: "Failed to fetch user progress.")
            }
        }
    }

    /**
     * Retrieves the active conversation checkpoint for a language or initializes Turn 1.
     */
    suspend fun getConversationCheckpoint(
        languageCode: String,
        nativeLanguage: String = "en"
    ): Result<ConversationCheckpointResponse> = withContext(Dispatchers.IO) {
        runCatching {
            val response = api.getConversationCheckpoint(languageCode, nativeLanguage)
            if (response.success && response.data != null) {
                response.data
            } else {
                throw Exception(response.error?.message ?: "Failed to load conversation checkpoint.")
            }
        }
    }

    /**
     * Submits a conversation turn with transcript to the continuous dialogue engine.
     * Uses session ID in the URL path (/api/v1/conversation/:sessionId/turn) to ensure 100%
     * compatibility with the live production Render backend, with transparent fallback.
     */
    suspend fun submitConversationTurn(
        sessionId: String,
        turnNumber: Int,
        transcript: String,
        languageCode: String? = null,
        timeSpentSeconds: Int = 15
    ): Result<ConversationTurnResponse> = withContext(Dispatchers.IO) {
        runCatching {
            val validSessionId = sessionId.trim().ifEmpty { "active_session" }
            val request = ConversationTurnRequest(
                turnNumber = turnNumber,
                transcript = transcript,
                languageCode = languageCode,
                timeSpentSeconds = timeSpentSeconds
            )
            val response = try {
                api.submitTurn(validSessionId, request)
            } catch (e: HttpException) {
                if (e.code() == 404) {
                    api.submitConversationTurn(request)
                } else {
                    throw e
                }
            }
            if (response.success && response.data != null) {
                response.data
            } else {
                throw Exception(response.error?.message ?: "Failed to submit turn.")
            }
        }
    }

    /**
     * Overload for backward compatibility without explicit sessionId.
     */
    suspend fun submitConversationTurn(
        turnNumber: Int,
        transcript: String,
        languageCode: String? = null,
        timeSpentSeconds: Int = 15
    ): Result<ConversationTurnResponse> = submitConversationTurn(
        sessionId = "active_session",
        turnNumber = turnNumber,
        transcript = transcript,
        languageCode = languageCode,
        timeSpentSeconds = timeSpentSeconds
    )

    /**
     * Resets the conversation checkpoint, archiving the previous thread and starting fresh.
     */
    suspend fun resetConversation(
        languageCode: String,
        nativeLanguage: String = "en"
    ): Result<ConversationCheckpointResponse> = withContext(Dispatchers.IO) {
        runCatching {
            val response = api.resetConversation(
                ResetConversationRequest(languageCode, nativeLanguage)
            )
            if (response.success && response.data != null) {
                response.data
            } else {
                throw Exception(response.error?.message ?: "Failed to reset conversation.")
            }
        }
    }

    /**
     * Starts a conversation session on the server.
     */
    suspend fun startConversation(
        languageCode: String,
        levelId: String,
        lessonId: String,
        nativeLanguage: String
    ): Result<StartConversationResponse> = withContext(Dispatchers.IO) {
        runCatching {
            val response = api.startConversation(
                StartConversationRequest(languageCode, levelId, lessonId, nativeLanguage)
            )
            if (response.success && response.data != null) {
                response.data
            } else {
                throw Exception(response.error?.message ?: "Failed to start conversation.")
            }
        }
    }

    /**
     * Submits a conversation turn with transcript (delegates to submitConversationTurn).
     */
    suspend fun submitTurn(
        sessionId: String,
        turnNumber: Int,
        transcript: String
    ): Result<ConversationTurnResponse> = submitConversationTurn(
        sessionId = sessionId,
        turnNumber = turnNumber,
        transcript = transcript
    )

    /**
     * Completes the conversation session on the server and retrieves stats/level unlocks.
     */
    suspend fun completeConversation(
        sessionId: String,
        timeSpentSeconds: Int
    ): Result<CompleteConversationResponse> = withContext(Dispatchers.IO) {
        runCatching {
            val response = api.completeConversation(
                sessionId,
                CompleteConversationRequest(timeSpentSeconds)
            )
            if (response.success && response.data != null) {
                response.data
            } else {
                throw Exception(response.error?.message ?: "Failed to complete conversation.")
            }
        }
    }

    /**
     * Fetches situation missions for a language and level from backend API.
     */
    suspend fun getSituationMissions(
        languageCode: String,
        levelId: String = "level_1"
    ): Result<List<ai.macao.app.home.data.MissionData>> = withContext(Dispatchers.IO) {
        runCatching {
            val response = api.getSituationMissions(languageCode, levelId)
            if (response.success && response.data != null) {
                response.data
            } else {
                throw Exception(response.error?.message ?: "Failed to load situation missions.")
            }
        }
    }

    /**
     * Fetches full mission details & activities for a single mission.
     *
     * The local MissionRepository is used as the authoritative content source because it is
     * fully localized per languageCode. Firestore data can contain stale or wrong-language
     * entries (e.g. Spanish content returned for a Japanese session). We still call the backend
     * for future server-driven overrides, but always fall back to the local provider.
     */
    suspend fun getSituationMissionById(
        missionId: String,
        languageCode: String
    ): Result<ai.macao.app.home.data.MissionData> = withContext(Dispatchers.IO) {
        // Primary: always use the fully-localized local repository
        val localMission = runCatching {
            ai.macao.app.home.data.MissionRepository.getMissionById(missionId, languageCode)
        }.getOrNull()

        if (localMission != null) {
            // Fire-and-forget API call so server metrics still work, but ignore the response
            runCatching { api.getSituationMissionById(missionId, languageCode) }
            return@withContext Result.success(localMission)
        }

        // Fallback: try the backend if local lookup somehow failed
        runCatching {
            val response = api.getSituationMissionById(missionId, languageCode)
            if (response.success && response.data != null) {
                response.data
            } else {
                ai.macao.app.home.data.MissionRepository.getMissionById(missionId, languageCode)
            }
        }.recover {
            ai.macao.app.home.data.MissionRepository.getMissionById(missionId, languageCode)
        }
    }

    /**
     * Submits an activity answer attempt to the backend API for server-side validation.
     */
    suspend fun submitActivityAttempt(
        activityId: String,
        answer: String,
        languageCode: String
    ): Result<ActivityAttemptResponse> = withContext(Dispatchers.IO) {
        runCatching {
            val response = api.submitActivityAttempt(activityId, ActivityAttemptRequest(answer, languageCode))
            if (response.success && response.data != null) {
                response.data
            } else {
                throw Exception(response.error?.message ?: "Failed to submit activity attempt.")
            }
        }
    }

    /**
     * Records mission completion on the backend API and receives XP rewards & level unlocks.
     */
    suspend fun completeSituationMission(
        missionId: String,
        languageCode: String,
        score: Int = 100,
        accuracy: Double = 100.0,
        timeSpentSeconds: Int = 120
    ): Result<SituationMissionCompleteResponse> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = SituationMissionCompleteRequest(languageCode, score, accuracy, timeSpentSeconds)
            val response = api.completeSituationMission(missionId, payload)
            if (response.success && response.data != null) {
                response.data
            } else {
                throw Exception(response.error?.message ?: "Failed to complete mission on backend.")
            }
        }
    }

    /**
     * Fetches user completed situation missions and summary statistics.
     */
    suspend fun getUserCompletedMissions(
        languageCode: String
    ): Result<ai.macao.app.data.network.UserCompletedMissionsResponse> = withContext(Dispatchers.IO) {
        runCatching {
            val response = api.getUserCompletedMissions(languageCode)
            if (response.success && response.data != null) {
                response.data
            } else {
                throw Exception(response.error?.message ?: "Failed to fetch completed missions.")
            }
        }
    }

    /**
     * Fetches completion status and score for a specific situation mission.
     */
    suspend fun getMissionStatus(
        missionId: String,
        languageCode: String
    ): Result<ai.macao.app.data.network.MissionStatusResponse> = withContext(Dispatchers.IO) {
        runCatching {
            val response = api.getMissionStatus(missionId, languageCode)
            if (response.success && response.data != null) {
                response.data
            } else {
                throw Exception(response.error?.message ?: "Failed to fetch mission status.")
            }
        }
    }
}
