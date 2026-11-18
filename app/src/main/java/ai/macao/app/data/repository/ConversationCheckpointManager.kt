package ai.macao.app.data.repository

import ai.macao.app.data.network.ConversationTarget
import ai.macao.app.home.viewmodel.ChatMessage
import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.google.gson.Gson

data class SavedHistoryItem(
    val isOwl: Boolean,
    val text: String,
    val romanization: String = "",
    val meaning: String = ""
)

data class SavedCheckpoint(
    val languageCode: String,
    val currentTurn: Int,
    val milestoneLevel: Int,
    val turnsUntilNextMilestone: Int,
    val currentTopic: String,
    val targetText: String,
    val targetRomanization: String,
    val targetMeaning: String,
    val targetId: String = "",
    val history: List<SavedHistoryItem>? = emptyList(),
    val usedSentences: List<String>? = emptyList(),
    val score: Int = 0,
    val accumulatedXp: Int = 0,
    val lastUpdatedTimestamp: Long = System.currentTimeMillis()
) {
    val safeHistory: List<SavedHistoryItem> get() = history.orEmpty()
    val safeUsedSentences: List<String> get() = usedSentences.orEmpty()
}

/**
 * Robust local persistence manager for AI conversation checkpoints.
 * Ensures that learners never lose their conversational progress across app restarts,
 * device reboots, or network disconnects, and tracks practiced phrases to prevent repetition.
 */
class ConversationCheckpointManager(context: Context) {

    companion object {
        private const val TAG = "CheckpointManager"
        private const val PREFS_NAME = "macao_conversation_checkpoints"
        private const val KEY_PREFIX = "checkpoint_"
    }

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()

    /**
     * Persists the conversation checkpoint locally.
     */
    fun saveCheckpoint(
        languageCode: String,
        currentTurn: Int,
        milestoneLevel: Int,
        turnsUntilNextMilestone: Int,
        currentTopic: String,
        target: ConversationTarget?,
        history: List<ChatMessage>,
        usedSentences: List<String> = emptyList(),
        score: Int = 0,
        accumulatedXp: Int = 0
    ) {
        try {
            val key = "$KEY_PREFIX${languageCode.lowercase()}"
            val historyItems = history.takeLast(10).map {
                SavedHistoryItem(
                    isOwl = it.isOwl,
                    text = it.text,
                    romanization = it.romanization,
                    meaning = it.meaning
                )
            }

            val savedCheckpoint = SavedCheckpoint(
                languageCode = languageCode,
                currentTurn = currentTurn,
                milestoneLevel = milestoneLevel,
                turnsUntilNextMilestone = turnsUntilNextMilestone,
                currentTopic = currentTopic,
                targetText = target?.targetText.orEmpty(),
                targetRomanization = target?.romanization.orEmpty(),
                targetMeaning = target?.meaning.orEmpty(),
                targetId = target?.id.orEmpty(),
                history = historyItems,
                usedSentences = usedSentences.takeLast(50),
                score = score,
                accumulatedXp = accumulatedXp,
                lastUpdatedTimestamp = System.currentTimeMillis()
            )

            val json = gson.toJson(savedCheckpoint)
            prefs.edit().putString(key, json).apply()
            Log.d(TAG, "Saved local conversation checkpoint for '$languageCode' at Turn $currentTurn with ${usedSentences.size} recorded sentences")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to save local checkpoint: ${e.message}", e)
        }
    }

    /**
     * Retrieves the saved checkpoint for a language, or null if none exists.
     */
    fun getCheckpoint(languageCode: String): SavedCheckpoint? {
        val key = "$KEY_PREFIX${languageCode.lowercase()}"
        val json = prefs.getString(key, null) ?: return null
        return try {
            gson.fromJson(json, SavedCheckpoint::class.java)
        } catch (e: Exception) {
            Log.e(TAG, "Error deserializing checkpoint for '$languageCode': ${e.message}", e)
            null
        }
    }

    /**
     * Clears checkpoint when the user opts to restart the conversation.
     */
    fun clearCheckpoint(languageCode: String) {
        val key = "$KEY_PREFIX${languageCode.lowercase()}"
        prefs.edit().remove(key).apply()
        Log.d(TAG, "Cleared local checkpoint for '$languageCode'")
    }
}
