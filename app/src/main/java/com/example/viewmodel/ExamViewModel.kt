package com.example.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.curriculum.CurriculumRepository
import com.example.data.local.PreferencesRepository
import com.example.data.model.ClassLevel
import com.example.data.model.McqQuestion
import com.example.data.model.SubjectId
import com.example.data.remote.CloudSyncRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class ExamUiState(
    val isSetup: Boolean = true,
    val isFinished: Boolean = false,
    val selectedClass: ClassLevel = ClassLevel.CLASS_9,
    val selectedSubject: SubjectId? = null,
    val selectedExamYear: Int = 2028,
    val selectedCount: Int = 15,
    val questions: List<McqQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val lockedAnswers: Map<Int, Int> = emptyMap(),
    val totalSeconds: Int = 900,
    val secondsRemaining: Int = 900,
    val syncError: String? = null
) {
    val correctCount: Int
        get() = lockedAnswers.count { (qIdx, optIdx) ->
            questions.getOrNull(qIdx)?.correctIndex == optIdx
        }

    val percentage: Double
        get() = if (questions.isEmpty()) 0.0 else (correctCount * 100.0) / questions.size
}

class ExamViewModel(
    private val cloudSyncRepo: CloudSyncRepository,
    private val prefsRepo: PreferencesRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ExamUiState())
    val state: StateFlow<ExamUiState> = _state.asStateFlow()

    private var timerJob: Job? = null

    fun setExamConfig(
        classLevel: ClassLevel = _state.value.selectedClass,
        subject: SubjectId? = _state.value.selectedSubject,
        examYear: Int = _state.value.selectedExamYear,
        count: Int = _state.value.selectedCount
    ) {
        _state.value = _state.value.copy(
            selectedClass = classLevel,
            selectedSubject = subject,
            selectedExamYear = examYear,
            selectedCount = count
        )
    }

    fun startExam() {
        val current = _state.value
        val paper = CurriculumRepository.generateExamPaper(
            classLevel = current.selectedClass,
            subjectId = current.selectedSubject,
            count = current.selectedCount
        )
        val totalSecs = paper.size * 60
        _state.value = current.copy(
            isSetup = false,
            isFinished = false,
            questions = paper,
            currentIndex = 0,
            lockedAnswers = emptyMap(),
            totalSeconds = totalSecs,
            secondsRemaining = totalSecs,
            syncError = null
        )
        startTicker()
    }

    private fun startTicker() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_state.value.secondsRemaining > 0 && !_state.value.isFinished && !_state.value.isSetup) {
                delay(1000L)
                val next = _state.value.secondsRemaining - 1
                _state.value = _state.value.copy(secondsRemaining = next)
                if (next <= 0) {
                    finishExam()
                }
            }
        }
    }

    fun selectOption(optionIndex: Int) {
        val cur = _state.value
        if (cur.isSetup || cur.isFinished) return
        val qIdx = cur.currentIndex
        if (cur.lockedAnswers.containsKey(qIdx)) return

        val updatedMap = cur.lockedAnswers + (qIdx to optionIndex)
        _state.value = cur.copy(lockedAnswers = updatedMap)
    }

    fun nextQuestion() {
        val cur = _state.value
        if (cur.currentIndex < cur.questions.lastIndex) {
            _state.value = cur.copy(currentIndex = cur.currentIndex + 1)
        }
    }

    fun previousQuestion() {
        val cur = _state.value
        if (cur.currentIndex > 0) {
            _state.value = cur.copy(currentIndex = cur.currentIndex - 1)
        }
    }

    fun jumpToQuestion(index: Int) {
        val cur = _state.value
        if (index in cur.questions.indices) {
            _state.value = cur.copy(currentIndex = index)
        }
    }

    fun finishExam() {
        timerJob?.cancel()
        val cur = _state.value
        if (cur.isFinished) return
        val elapsed = (cur.totalSeconds - cur.secondsRemaining).coerceAtLeast(1)
        val correct = cur.correctCount
        val total = cur.questions.size.coerceAtLeast(1)
        val pct = cur.percentage
        val subjectLabel = cur.selectedSubject?.let { "${it.titleHi} (${it.titleEn})" }
            ?: "पूर्ण मॉडल टेस्ट • All Subjects Mock"

        _state.value = cur.copy(isFinished = true)

        viewModelScope.launch {
            val prefs = prefsRepo.preferencesFlow.first()
            val remoteProfile = cloudSyncRepo.observeUserProfile().catch { emit(null) }.first()
            val studentName = remoteProfile?.displayName?.ifBlank { prefs.studentName } ?: prefs.studentName

            cloudSyncRepo.recordExamAttemptAndUpdateLeaderboard(
                studentName = studentName,
                classNumber = cur.selectedClass.number,
                subjectLabel = subjectLabel,
                targetExamYear = cur.selectedExamYear,
                totalQuestions = total,
                correctCount = correct,
                percentage = pct,
                durationSeconds = elapsed
            ).onFailure { err ->
                Log.e("ExamViewModel", "Failed to save exam result", err)
                _state.value = _state.value.copy(syncError = err.localizedMessage)
            }
        }
    }

    fun resetToSetup() {
        timerJob?.cancel()
        _state.value = _state.value.copy(
            isSetup = true,
            isFinished = false,
            questions = emptyList(),
            lockedAnswers = emptyMap(),
            currentIndex = 0,
            syncError = null
        )
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val appContext = context.applicationContext
                return ExamViewModel(
                    cloudSyncRepo = CloudSyncRepository(appContext),
                    prefsRepo = PreferencesRepository(appContext)
                ) as T
            }
        }
    }
}
