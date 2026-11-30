package ai.macao.app.home.viewmodel

import ai.macao.app.data.network.*
import ai.macao.app.data.repository.LearningRepository
import ai.macao.app.home.data.SpeechPracticeState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface LevelsUiState {
    object Loading : LevelsUiState
    data class Success(val levels: List<LevelResponse>) : LevelsUiState
    data class Error(val message: String) : LevelsUiState
}

sealed interface LessonUiState {
    object Idle : LessonUiState
    object Loading : LessonUiState
    data class Content(
        val lesson: LessonContentResponse,
        val currentIndex: Int = 0,
        val practiceState: SpeechPracticeState = SpeechPracticeState.IDLE
    ) : LessonUiState
    data class Completed(
        val xpEarned: Int,
        val accuracy: Double,
        val isSaving: Boolean = false,
        val error: String? = null,
        val languageCode: String = "",
        val isSituationMission: Boolean = false
    ) : LessonUiState
    data class Error(val message: String) : LessonUiState
}

class LearningViewModel(
    private val repository: LearningRepository = LearningRepository()
) : ViewModel() {

    private val _levelsState = MutableStateFlow<LevelsUiState>(LevelsUiState.Loading)
    val levelsState: StateFlow<LevelsUiState> = _levelsState.asStateFlow()

    private val _lessonState = MutableStateFlow<LessonUiState>(LessonUiState.Idle)
    val lessonState: StateFlow<LessonUiState> = _lessonState.asStateFlow()

    private var activeLanguageCode: String = "ja"
    private var activeLevelId: String = ""
    private var activeLessonId: String = ""
    private var lessonMistakes: Int = 0

    private val _missionDataState = MutableStateFlow<ai.macao.app.home.data.MissionData?>(null)
    val missionDataState: StateFlow<ai.macao.app.home.data.MissionData?> = _missionDataState.asStateFlow()

    private val _completedMissions = MutableStateFlow<Set<String>>(emptySet())
    val completedMissions: StateFlow<Set<String>> = _completedMissions.asStateFlow()

    /**
     * Loads the levels list for the specified language and synchronizes completed missions.
     */
    fun loadLevels(languageCode: String) {
        activeLanguageCode = languageCode
        viewModelScope.launch {
            _levelsState.value = LevelsUiState.Loading
            repository.getLevels(languageCode)
                .onSuccess { list ->
                    _levelsState.value = LevelsUiState.Success(list)
                }
                .onFailure { err ->
                    _levelsState.value = LevelsUiState.Error(err.localizedMessage ?: "Failed to load levels.")
                }
        }

        viewModelScope.launch {
            repository.getUserCompletedMissions(languageCode)
                .onSuccess { res ->
                    _completedMissions.value = res.completedMissions.map { it.missionId }.toSet()
                }
        }
    }

    /**
     * Loads the items for a single lesson or situation mission and starts it.
     */
    fun startLesson(lessonId: String, languageCode: String, levelId: String) {
        activeLanguageCode = languageCode
        activeLevelId = levelId
        activeLessonId = lessonId
        lessonMistakes = 0

        if (lessonId == "mission_airport_01" || levelId == "level_1_situation" || lessonId.contains("airport") ||
            lessonId == "mission_hotel_02" || levelId == "level_2_situation" || lessonId.contains("hotel") ||
            lessonId == "mission_pharmacy_03" || levelId == "level_3_situation" || lessonId.contains("pharmacy")) {
            viewModelScope.launch {
                _lessonState.value = LessonUiState.Loading
                repository.getSituationMissionById(lessonId, languageCode)
                    .onSuccess { mission ->
                        _missionDataState.value = mission
                        val dummyLesson = LessonContentResponse(
                            id = mission.id,
                            levelId = levelId,
                            unitId = "unit_1",
                            languageCode = languageCode,
                            title = mission.title,
                            description = mission.subtitle,
                            order = mission.order,
                            category = "Situation Mission",
                            items = emptyList()
                        )
                        _lessonState.value = LessonUiState.Content(lesson = dummyLesson)
                    }
                    .onFailure {
                        val fallback = ai.macao.app.home.data.MissionRepository.getMissionById(lessonId, languageCode)
                        _missionDataState.value = fallback
                        val dummyLesson = LessonContentResponse(
                            id = fallback.id,
                            levelId = levelId,
                            unitId = "unit_1",
                            languageCode = languageCode,
                            title = fallback.title,
                            description = fallback.subtitle,
                            order = fallback.order,
                            category = "Situation Mission",
                            items = emptyList()
                        )
                        _lessonState.value = LessonUiState.Content(lesson = dummyLesson)
                    }
            }
            return
        }

        viewModelScope.launch {
            _lessonState.value = LessonUiState.Loading
            repository.getLessonById(lessonId, languageCode, levelId)
                .onSuccess { lesson ->
                    _lessonState.value = LessonUiState.Content(lesson = lesson)
                }
                .onFailure { err ->
                    _lessonState.value = LessonUiState.Error(err.localizedMessage ?: "Failed to load lesson.")
                }
        }
    }

    /**
     * Completes a situation-based mission and transitions to completion state.
     */
    fun completeSituationMission(xpEarned: Int, accuracy: Double) {
        val currentMissionId = activeLessonId.ifEmpty { "mission_airport_01" }
        _completedMissions.value = _completedMissions.value + currentMissionId

        _lessonState.value = LessonUiState.Completed(
            xpEarned = xpEarned,
            accuracy = accuracy,
            languageCode = activeLanguageCode,
            isSituationMission = true
        )
    }

    /**
     * Simulates speech interaction practice step (tap mic action).
     */
    fun startSpeechPractice() {
        val currentState = _lessonState.value
        if (currentState !is LessonUiState.Content) return

        if (currentState.practiceState != SpeechPracticeState.IDLE &&
            currentState.practiceState != SpeechPracticeState.INCORRECT) return

        viewModelScope.launch {
            // Update to Listening
            _lessonState.value = currentState.copy(practiceState = SpeechPracticeState.LISTENING)
            delay(2000)

            // Update to Processing
            _lessonState.value = currentState.copy(practiceState = SpeechPracticeState.PROCESSING)
            delay(1200)

            // Update to Correct
            _lessonState.value = currentState.copy(practiceState = SpeechPracticeState.CORRECT)
        }
    }

    /**
     * Records a mistake made during practice cards.
     */
    fun recordLessonMistake() {
        lessonMistakes++
    }

    /**
     * Advances to the next card, or triggers lesson completion if on the last card.
     */
    fun advanceOrComplete() {
        val currentState = _lessonState.value
        if (currentState !is LessonUiState.Content) return

        val items = currentState.lesson.items
        if (currentState.currentIndex < items.lastIndex) {
            // Move to next card
            _lessonState.value = currentState.copy(
                currentIndex = currentState.currentIndex + 1,
                practiceState = SpeechPracticeState.IDLE
            )
        } else {
            // Lesson completed: 90 XP for flawless completion (0 mistakes), strictly less than 90 if mistakes made
            val accuracy = if (lessonMistakes == 0) 100.0 else (100.0 - lessonMistakes * 10.0).coerceIn(50.0, 85.0)
            val xp = if (lessonMistakes == 0) 90 else (90 - lessonMistakes * 10).coerceIn(30, 80)
            _lessonState.value = LessonUiState.Completed(
                xpEarned = xp,
                accuracy = accuracy,
                languageCode = currentState.lesson.languageCode.ifEmpty { activeLanguageCode },
                isSituationMission = false
            )
        }
    }

    /**
     * Saves progress to the Render API and evaluates subsequent level unlocks.
     */
    fun saveProgressAndUnlock(onComplete: () -> Unit) {
        val completedState = _lessonState.value
        if (completedState !is LessonUiState.Completed) return

        _lessonState.value = completedState.copy(isSaving = true, error = null)

        viewModelScope.launch {
            try {
                if (completedState.isSituationMission) {
                    val currentMissionId = activeLessonId.ifEmpty { "mission_airport_01" }
                    repository.completeSituationMission(
                        missionId = currentMissionId,
                        languageCode = activeLanguageCode,
                        score = completedState.accuracy.toInt(),
                        accuracy = completedState.accuracy,
                        timeSpentSeconds = 120
                    ).getOrThrow()
                } else {
                    // 1. Save lesson progress
                    repository.saveProgress(
                        languageCode = activeLanguageCode,
                        levelId = activeLevelId,
                        lessonId = activeLessonId,
                        score = completedState.accuracy.toInt(),
                        accuracy = completedState.accuracy,
                        completed = true,
                        timeSpentSeconds = 60
                    ).getOrThrow()

                    // 2. Evaluates unlocks for next level
                    repository.unlockLevel(
                        languageCode = activeLanguageCode,
                        levelId = activeLevelId
                    )
                }

                // 3. Reload levels to refresh map
                loadLevels(activeLanguageCode)

                // Reset lesson state and return
                _lessonState.value = LessonUiState.Idle
                onComplete()
            } catch (e: Exception) {
                _lessonState.value = completedState.copy(
                    isSaving = false,
                    error = e.localizedMessage ?: "Failed to save progress. Please try again."
                )
            }
        }
    }

    /**
     * Resets active lesson state back to idle.
     */
    fun cancelLesson() {
        _lessonState.value = LessonUiState.Idle
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return LearningViewModel() as T
            }
        }
    }
}
