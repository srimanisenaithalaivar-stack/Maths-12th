package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AttemptEntity
import com.example.data.local.ChapterEntity
import com.example.data.local.ExamSessionEntity
import com.example.data.local.FormulaEntity
import com.example.data.local.MistakeCategory
import com.example.data.local.MistakeEntity
import com.example.data.local.QuestionEntity
import com.example.data.local.SolverHistoryEntity
import com.example.data.local.StudyTaskEntity
import com.example.data.local.SubjectEntity
import com.example.data.local.TopicEntity
import com.example.data.local.TopicStatus
import com.example.data.local.UserPreferences
import com.example.data.repository.ChapterProgress
import com.example.data.repository.WarRoomRepository
import com.example.solver.SolverSolution
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import kotlin.math.max

data class WarRoomUiState(
    val isReady: Boolean = false,
    val prefs: UserPreferences = UserPreferences(),
    val subjects: List<SubjectEntity> = emptyList(),
    val chapters: List<ChapterEntity> = emptyList(),
    val topics: List<TopicEntity> = emptyList(),
    val formulas: List<FormulaEntity> = emptyList(),
    val questions: List<QuestionEntity> = emptyList(),
    val attempts: List<AttemptEntity> = emptyList(),
    val mistakes: List<MistakeEntity> = emptyList(),
    val studyTasks: List<StudyTaskEntity> = emptyList(),
    val examSessions: List<ExamSessionEntity> = emptyList(),
    val solverHistory: List<SolverHistoryEntity> = emptyList()
) {
    val daysUntilExam: Long
        get() = max(0L, prefs.examDateEpochDay - LocalDate.now().toEpochDay())

    val chapterProgressList: List<ChapterProgress>
        get() {
            val topicsByCh = topics.groupBy { it.chapterId }
            val attemptsByCh = attempts.groupBy { it.chapterId }
            val mistakesByCh = mistakes.filter { !it.isResolved }.groupBy { it.chapterId }
            return chapters.map { ch ->
                val chTopics = topicsByCh[ch.id].orEmpty()
                val chAttempts = attemptsByCh[ch.id].orEmpty()
                ChapterProgress(
                    chapter = ch,
                    totalTopics = chTopics.size,
                    masteredTopics = chTopics.count { it.status == TopicStatus.MASTERED },
                    learningTopics = chTopics.count { it.status == TopicStatus.LEARNING },
                    revisionTopics = chTopics.count { it.status == TopicStatus.NEEDS_REVISION },
                    totalAttempts = chAttempts.size,
                    correctAttempts = chAttempts.count { it.isCorrect },
                    unresolvedMistakes = mistakesByCh[ch.id]?.size ?: 0
                )
            }
        }

    val part1Progress: Int
        get() {
            val list = chapterProgressList.filter { it.chapter.subjectId == 1 }
            return if (list.isEmpty()) 0 else list.map { it.masteryPercent }.average().toInt()
        }

    val part2Progress: Int
        get() {
            val list = chapterProgressList.filter { it.chapter.subjectId == 2 }
            return if (list.isEmpty()) 0 else list.map { it.masteryPercent }.average().toInt()
        }

    val completedChaptersCount: Int
        get() = chapterProgressList.count { it.isCompleted }

    val overallAccuracy: Int
        get() = if (attempts.isEmpty()) 0 else (attempts.count { it.isCorrect } * 100) / attempts.size

    val unresolvedMistakeCount: Int
        get() = mistakes.count { !it.isResolved }

    val todayTasks: List<StudyTaskEntity>
        get() {
            val today = LocalDate.now().toEpochDay()
            return studyTasks.filter { it.scheduledDateEpochDay == today }
        }

    val missedTasks: List<StudyTaskEntity>
        get() {
            val today = LocalDate.now().toEpochDay()
            return studyTasks.filter { !it.isCompleted && it.scheduledDateEpochDay < today }
        }

    val recentChapters: List<ChapterProgress>
        get() = chapterProgressList
            .filter { it.chapter.lastStudiedAt > 0L }
            .sortedByDescending { it.chapter.lastStudiedAt }
            .take(3)

    val weakChapters: List<ChapterProgress>
        get() = chapterProgressList
            .filter {
                it.chapter.id in prefs.weakChapterIds ||
                    it.unresolvedMistakes > 0 ||
                    (it.totalAttempts >= 2 && it.accuracyPercent < 60)
            }
            .sortedByDescending { it.unresolvedMistakes * 10 + (100 - it.masteryPercent) }
            .take(4)

    fun chapterTitle(chapterId: Int): String =
        chapters.firstOrNull { it.id == chapterId }?.shortTitle ?: "Chapter $chapterId"
}

data class StudyTimerState(
    val totalSeconds: Int = 45 * 60,
    val remainingSeconds: Int = 45 * 60,
    val isRunning: Boolean = false,
    val label: String = "Focused Study Session"
)

class WarRoomViewModel(
    private val repository: WarRoomRepository
) : ViewModel() {

    private val _isSeeded = MutableStateFlow(false)
    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage

    private val _timerState = MutableStateFlow(StudyTimerState())
    val timerState: StateFlow<StudyTimerState> = _timerState
    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _isSeeded.value = true
        }
    }

    @Suppress("UNCHECKED_CAST")
    val uiState: StateFlow<WarRoomUiState> = combine(
        _isSeeded,
        repository.userPreferences,
        repository.subjects,
        repository.chapters,
        repository.topics,
        repository.formulas,
        repository.questions,
        repository.attempts,
        repository.mistakes,
        repository.studyTasks,
        repository.examSessions,
        repository.solverHistory
    ) { arr: Array<Any?> ->
        val seeded = arr[0] as Boolean
        WarRoomUiState(
            isReady = seeded,
            prefs = arr[1] as UserPreferences,
            subjects = arr[2] as List<SubjectEntity>,
            chapters = arr[3] as List<ChapterEntity>,
            topics = arr[4] as List<TopicEntity>,
            formulas = arr[5] as List<FormulaEntity>,
            questions = arr[6] as List<QuestionEntity>,
            attempts = arr[7] as List<AttemptEntity>,
            mistakes = arr[8] as List<MistakeEntity>,
            studyTasks = arr[9] as List<StudyTaskEntity>,
            examSessions = arr[10] as List<ExamSessionEntity>,
            solverHistory = arr[11] as List<SolverHistoryEntity>
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WarRoomUiState()
    )

    fun clearToast() {
        _toastMessage.value = null
    }

    private fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun saveSetup(
        studentName: String,
        examDateEpochDay: Long,
        dailyStudyHours: Float,
        sessionMinutes: Int,
        targetMarks: Int,
        weakChapterIds: Set<Int>
    ) {
        viewModelScope.launch {
            repository.saveSetup(
                studentName, examDateEpochDay, dailyStudyHours, sessionMinutes, targetMarks, weakChapterIds
            )
            _timerState.value = StudyTimerState(
                totalSeconds = sessionMinutes * 60,
                remainingSeconds = sessionMinutes * 60
            )
            showToast("War Room plan ready.")
        }
    }

    fun markChapterOpened(chapterId: Int) {
        viewModelScope.launch { repository.markChapterOpened(chapterId) }
    }

    fun updateTopicStatus(topicId: Int, status: String) {
        viewModelScope.launch { repository.updateTopicStatus(topicId, status) }
    }

    fun toggleFormulaBookmark(formulaId: Int, current: Boolean) {
        viewModelScope.launch { repository.toggleFormulaBookmark(formulaId, !current) }
    }

    fun toggleFormulaDifficult(formulaId: Int, current: Boolean) {
        viewModelScope.launch { repository.toggleFormulaDifficult(formulaId, !current) }
    }

    fun recordFormulaReview(formulaId: Int) {
        viewModelScope.launch { repository.recordFormulaReview(formulaId) }
    }

    fun toggleQuestionBookmark(questionId: Int, current: Boolean) {
        viewModelScope.launch { repository.toggleQuestionBookmark(questionId, !current) }
    }

    fun submitAnswer(
        question: QuestionEntity,
        submitted: String,
        isCorrect: Boolean,
        marksAwarded: Int,
        mistakeCategory: String = MistakeCategory.CONCEPTUAL_ERROR
    ) {
        viewModelScope.launch {
            repository.recordAttempt(question, submitted, isCorrect, marksAwarded, mistakeCategory)
        }
    }

    fun setMistakeResolved(mistakeId: Long, resolved: Boolean) {
        viewModelScope.launch { repository.setMistakeResolved(mistakeId, resolved) }
    }

    fun updateMistakeCategory(mistakeId: Long, category: String) {
        viewModelScope.launch { repository.updateMistakeCategory(mistakeId, category) }
    }

    fun toggleTaskCompleted(taskId: Long, completed: Boolean) {
        viewModelScope.launch { repository.toggleTaskCompleted(taskId, completed) }
    }

    fun regeneratePlan(examDateEpochDay: Long, dailyHours: Float, sessionMinutes: Int, weakChapterIds: Set<Int>) {
        viewModelScope.launch {
            repository.saveSetup(
                uiState.value.prefs.studentName,
                examDateEpochDay,
                dailyHours,
                sessionMinutes,
                uiState.value.prefs.targetMarks,
                weakChapterIds
            )
            showToast("Updated daily study schedule.")
        }
    }

    fun rescheduleMissedTasks() {
        viewModelScope.launch {
            repository.rescheduleMissedTasks()
            showToast("Missed tasks moved to today.")
        }
    }

    fun addCustomTask(chapterId: Int, title: String, dayOffset: Int, durationMinutes: Int, taskType: String) {
        viewModelScope.launch {
            repository.addCustomTask(chapterId, title, dayOffset, durationMinutes, taskType)
            showToast("Added study task.")
        }
    }

    fun deleteTask(taskId: Long) {
        viewModelScope.launch { repository.deleteTask(taskId) }
    }

    fun saveExamSession(session: ExamSessionEntity) {
        viewModelScope.launch {
            repository.saveExamSession(session)
            showToast("Mock exam result saved.")
        }
    }

    fun logSolverSolution(module: String, solution: SolverSolution) {
        if (!solution.isSuccess) return
        viewModelScope.launch {
            repository.recordSolverHistory(module, solution.given.replace("\n", " "), solution.finalAnswer.replace("\n", " "))
        }
    }

    suspend fun exportBackupJson(): String = repository.exportBackupJson()

    fun importBackupJson(json: String) {
        viewModelScope.launch {
            val res = repository.importBackupJson(json)
            showToast(res.getOrElse { it.message ?: "Import failed." })
        }
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            repository.resetAllProgress()
            showToast("All progress reset.")
        }
    }

    // Study session timer controls
    fun setTimerPreset(minutes: Int, label: String = "Focused Study Session") {
        timerJob?.cancel()
        _timerState.value = StudyTimerState(
            totalSeconds = minutes * 60,
            remainingSeconds = minutes * 60,
            isRunning = false,
            label = label
        )
    }

    fun toggleTimer() {
        val current = _timerState.value
        if (current.isRunning) {
            timerJob?.cancel()
            _timerState.value = current.copy(isRunning = false)
        } else {
            if (current.remainingSeconds <= 0) {
                _timerState.value = current.copy(remainingSeconds = current.totalSeconds, isRunning = true)
            } else {
                _timerState.value = current.copy(isRunning = true)
            }
            timerJob?.cancel()
            timerJob = viewModelScope.launch {
                while (_timerState.value.remainingSeconds > 0 && _timerState.value.isRunning) {
                    delay(1000L)
                    _timerState.value = _timerState.value.copy(
                        remainingSeconds = (_timerState.value.remainingSeconds - 1).coerceAtLeast(0)
                    )
                }
                if (_timerState.value.remainingSeconds == 0) {
                    _timerState.value = _timerState.value.copy(isRunning = false)
                    showToast("Study session complete! Take a short break.")
                }
            }
        }
    }

    fun resetTimer() {
        timerJob?.cancel()
        _timerState.value = _timerState.value.copy(
            remainingSeconds = _timerState.value.totalSeconds,
            isRunning = false
        )
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }

    class Factory(private val repository: WarRoomRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return WarRoomViewModel(repository) as T
        }
    }
}
