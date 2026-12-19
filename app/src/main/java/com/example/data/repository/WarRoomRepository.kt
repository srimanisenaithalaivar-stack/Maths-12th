package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.local.AttemptEntity
import com.example.data.local.ChapterEntity
import com.example.data.local.ExamSessionEntity
import com.example.data.local.FormulaEntity
import com.example.data.local.MistakeCategory
import com.example.data.local.MistakeEntity
import com.example.data.local.PreferencesManager
import com.example.data.local.QuestionEntity
import com.example.data.local.SolverHistoryEntity
import com.example.data.local.StudyTaskEntity
import com.example.data.local.SubjectEntity
import com.example.data.local.TopicEntity
import com.example.data.local.TopicStatus
import com.example.data.local.UserPreferences
import com.example.data.seed.FormulaSeedData
import com.example.data.seed.QuestionSeedData
import com.example.data.seed.SyllabusSeedData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import kotlin.math.max

data class ChapterProgress(
    val chapter: ChapterEntity,
    val totalTopics: Int,
    val masteredTopics: Int,
    val learningTopics: Int,
    val revisionTopics: Int,
    val totalAttempts: Int,
    val correctAttempts: Int,
    val unresolvedMistakes: Int
) {
    /**
     * Mastery combines actual topic mastery (60%) and real question accuracy (40%).
     * Never inflates mastery simply by opening a screen.
     */
    val masteryPercent: Int
        get() {
            val topicScore = if (totalTopics > 0) {
                ((masteredTopics * 1.0 + learningTopics * 0.45 + revisionTopics * 0.25) / totalTopics) * 100.0
            } else 0.0
            val accuracyScore = if (totalAttempts > 0) {
                (correctAttempts.toDouble() / totalAttempts) * 100.0
            } else -1.0
            return if (accuracyScore >= 0.0) {
                (topicScore * 0.6 + accuracyScore * 0.4).toInt().coerceIn(0, 100)
            } else {
                (topicScore * 0.7).toInt().coerceIn(0, 100) // capped below 100 until practiced
            }
        }

    val isCompleted: Boolean
        get() = totalTopics > 0 && masteredTopics == totalTopics && (totalAttempts == 0 || correctAttempts * 100 / max(1, totalAttempts) >= 60)

    val accuracyPercent: Int
        get() = if (totalAttempts > 0) ((correctAttempts * 100.0) / totalAttempts).toInt() else 0
}

class WarRoomRepository(
    private val db: AppDatabase,
    private val prefs: PreferencesManager
) {
    private val syllabusDao = db.syllabusDao()
    private val formulaDao = db.formulaDao()
    private val practiceDao = db.practiceDao()
    private val studyPlanDao = db.studyPlanDao()

    val userPreferences: Flow<UserPreferences> = prefs.preferences
    val subjects: Flow<List<SubjectEntity>> = syllabusDao.getAllSubjects()
    val chapters: Flow<List<ChapterEntity>> = syllabusDao.getAllChapters()
    val topics: Flow<List<TopicEntity>> = syllabusDao.getAllTopics()
    val formulas: Flow<List<FormulaEntity>> = formulaDao.getAllFormulas()
    val questions: Flow<List<QuestionEntity>> = practiceDao.getAllQuestions()
    val attempts: Flow<List<AttemptEntity>> = practiceDao.getAllAttempts()
    val mistakes: Flow<List<MistakeEntity>> = practiceDao.getAllMistakes()
    val studyTasks: Flow<List<StudyTaskEntity>> = studyPlanDao.getAllTasks()
    val examSessions: Flow<List<ExamSessionEntity>> = studyPlanDao.getAllExamSessions()
    val solverHistory: Flow<List<SolverHistoryEntity>> = studyPlanDao.getSolverHistory()

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (syllabusDao.countChapters() == 0) {
            syllabusDao.insertSubjects(SyllabusSeedData.subjects)
            syllabusDao.insertChapters(SyllabusSeedData.chapters)
            syllabusDao.insertTopics(SyllabusSeedData.topics)
        }
        if (formulaDao.countFormulas() == 0) {
            formulaDao.insertFormulas(FormulaSeedData.formulas)
        }
        if (practiceDao.countQuestions() == 0) {
            practiceDao.insertQuestions(QuestionSeedData.questions)
        }
    }

    suspend fun saveSetup(
        studentName: String,
        examDateEpochDay: Long,
        dailyStudyHours: Float,
        sessionMinutes: Int,
        targetMarks: Int,
        weakChapterIds: Set<Int>
    ) {
        prefs.saveSetup(
            studentName, examDateEpochDay, dailyStudyHours, sessionMinutes, targetMarks, weakChapterIds
        )
        generateSmartStudyPlan(examDateEpochDay, dailyStudyHours, sessionMinutes, weakChapterIds)
    }

    suspend fun markChapterOpened(chapterId: Int) = withContext(Dispatchers.IO) {
        syllabusDao.markChapterOpened(chapterId, System.currentTimeMillis())
        prefs.setLastOpenedChapter(chapterId)
    }

    suspend fun updateTopicStatus(topicId: Int, status: String) = withContext(Dispatchers.IO) {
        syllabusDao.updateTopicStatus(topicId, status, System.currentTimeMillis())
        prefs.recordDailyActivity()
    }

    suspend fun toggleFormulaBookmark(formulaId: Int, bookmarked: Boolean) = withContext(Dispatchers.IO) {
        formulaDao.setBookmarked(formulaId, bookmarked)
    }

    suspend fun toggleFormulaDifficult(formulaId: Int, difficult: Boolean) = withContext(Dispatchers.IO) {
        formulaDao.setDifficult(formulaId, difficult)
    }

    suspend fun recordFormulaReview(formulaId: Int) = withContext(Dispatchers.IO) {
        formulaDao.incrementReview(formulaId)
        prefs.recordDailyActivity()
    }

    suspend fun toggleQuestionBookmark(questionId: Int, bookmarked: Boolean) = withContext(Dispatchers.IO) {
        practiceDao.setQuestionBookmarked(questionId, bookmarked)
    }

    suspend fun recordAttempt(
        question: QuestionEntity,
        submittedAnswer: String,
        isCorrect: Boolean,
        marksAwarded: Int,
        mistakeCategory: String = MistakeCategory.CONCEPTUAL_ERROR
    ) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        practiceDao.insertAttempt(
            AttemptEntity(
                questionId = question.id,
                chapterId = question.chapterId,
                submittedAnswer = submittedAnswer.trim(),
                isCorrect = isCorrect,
                marksAwarded = marksAwarded,
                maxMarks = question.marks,
                attemptedAt = now
            )
        )
        if (!isCorrect) {
            val existing = practiceDao.findOpenMistakeForQuestion(question.id)
            if (existing != null) {
                practiceDao.updateMistake(
                    existing.copy(
                        submittedAnswer = submittedAnswer.trim(),
                        attemptCount = existing.attemptCount + 1,
                        lastOccurredAt = now,
                        category = mistakeCategory
                    )
                )
            } else {
                practiceDao.insertMistake(
                    MistakeEntity(
                        questionId = question.id,
                        chapterId = question.chapterId,
                        topicTitle = question.sourceNote,
                        originalPrompt = question.prompt,
                        submittedAnswer = submittedAnswer.trim(),
                        correctAnswer = question.correctAnswer,
                        solutionSteps = question.solutionSteps,
                        category = mistakeCategory,
                        attemptCount = 1,
                        isResolved = false,
                        lastOccurredAt = now
                    )
                )
            }
        }
        prefs.recordDailyActivity()
    }

    suspend fun setMistakeResolved(mistakeId: Long, resolved: Boolean) = withContext(Dispatchers.IO) {
        practiceDao.setMistakeResolved(mistakeId, resolved)
    }

    suspend fun updateMistakeCategory(mistakeId: Long, category: String) = withContext(Dispatchers.IO) {
        practiceDao.updateMistakeCategory(mistakeId, category)
    }

    suspend fun toggleTaskCompleted(taskId: Long, completed: Boolean) = withContext(Dispatchers.IO) {
        studyPlanDao.setTaskCompleted(taskId, completed, if (completed) System.currentTimeMillis() else 0L)
        if (completed) prefs.recordDailyActivity()
    }

    suspend fun rescheduleMissedTasks() = withContext(Dispatchers.IO) {
        val today = LocalDate.now().toEpochDay()
        val tasks = studyPlanDao.getAllTasksOnce()
        tasks.filter { !it.isCompleted && it.scheduledDateEpochDay < today }.forEach {
            studyPlanDao.rescheduleTask(it.id, today)
        }
    }

    suspend fun rescheduleTask(taskId: Long, newEpochDay: Long) = withContext(Dispatchers.IO) {
        studyPlanDao.rescheduleTask(taskId, newEpochDay)
    }

    suspend fun deleteTask(taskId: Long) = withContext(Dispatchers.IO) {
        studyPlanDao.deleteTask(taskId)
    }

    suspend fun addCustomTask(chapterId: Int, title: String, dayOffset: Int, durationMinutes: Int, taskType: String) =
        withContext(Dispatchers.IO) {
            val today = LocalDate.now().toEpochDay()
            studyPlanDao.insertTasks(
                listOf(
                    StudyTaskEntity(
                        chapterId = chapterId,
                        title = title.trim(),
                        dayOffset = dayOffset,
                        scheduledDateEpochDay = today + dayOffset,
                        durationMinutes = durationMinutes.coerceIn(10, 180),
                        taskType = taskType,
                        priorityScore = 80
                    )
                )
            )
        }

    /**
     * Generates a realistic, prioritized daily study plan considering:
     * - Days remaining until exam
     * - Student's weak chapter selections
     * - Actual topic mastery & unresolved mistakes
     * - Official MSBSHSE chapter weightage
     * - Available daily hours & preferred session length
     */
    suspend fun generateSmartStudyPlan(
        examDateEpochDay: Long,
        dailyHours: Float,
        sessionMinutes: Int,
        weakChapterIds: Set<Int>
    ) = withContext(Dispatchers.IO) {
        ensureSeeded()
        val today = LocalDate.now().toEpochDay()
        val daysRemaining = (examDateEpochDay - today).coerceIn(1, 14) // schedule next 14 days concretely
        val chapters = syllabusDao.getAllChaptersOnce()
        val topics = syllabusDao.getAllTopicsOnce().groupBy { it.chapterId }
        val attempts = practiceDao.getAllAttemptsOnce().groupBy { it.chapterId }
        val mistakes = practiceDao.getAllMistakesOnce().filter { !it.isResolved }.groupBy { it.chapterId }

        val rankedChapters = chapters.map { ch ->
            val chTopics = topics[ch.id].orEmpty()
            val mastered = chTopics.count { it.status == TopicStatus.MASTERED }
            val revision = chTopics.count { it.status == TopicStatus.NEEDS_REVISION }
            val masteryFrac = if (chTopics.isNotEmpty()) mastered.toFloat() / chTopics.size else 0f
            val openMistakes = mistakes[ch.id]?.sumOf { it.attemptCount } ?: 0
            val weakBonus = if (ch.id in weakChapterIds) 30 else 0
            val weightBonus = ch.marksWithOptions * 4
            val urgencyBonus = ((1f - masteryFrac) * 35).toInt()
            val mistakeBonus = (openMistakes * 8).coerceAtMost(32)
            val revBonus = revision * 6
            val priority = weightBonus + urgencyBonus + weakBonus + mistakeBonus + revBonus
            val taskType = when {
                openMistakes > 0 -> "REVISION"
                masteryFrac >= 0.75f -> "PRACTICE"
                revision > 0 -> "REVISION"
                else -> "LEARN"
            }
            Triple(ch, priority, taskType)
        }.sortedByDescending { it.second }

        val sessionsPerDay = ((dailyHours * 60f) / sessionMinutes.coerceAtLeast(20)).toInt().coerceIn(1, 5)
        val generated = mutableListOf<StudyTaskEntity>()

        for (day in 0 until daysRemaining.toInt().coerceAtMost(7)) {
            for (slot in 0 until sessionsPerDay) {
                val pickIndex = (day * sessionsPerDay + slot) % rankedChapters.size
                val (ch, priority, type) = rankedChapters[pickIndex]
                val title = when {
                    day == 6 && slot == sessionsPerDay - 1 -> "Timed Mock Paper Check (${if (ch.subjectId == 1) "Part I" else "Part II"})"
                    type == "REVISION" -> "Revise ${ch.shortTitle} formulas & mistakes"
                    type == "PRACTICE" -> "Solve ${ch.shortTitle} board-level questions"
                    else -> "Study ${ch.shortTitle} concepts & examples"
                }
                generated.add(
                    StudyTaskEntity(
                        chapterId = ch.id,
                        title = title,
                        dayOffset = day,
                        scheduledDateEpochDay = today + day,
                        durationMinutes = sessionMinutes,
                        taskType = if (day == 6 && slot == sessionsPerDay - 1) "MOCK" else type,
                        priorityScore = priority
                    )
                )
            }
        }

        studyPlanDao.clearIncompleteTasks()
        studyPlanDao.insertTasks(generated)
    }

    suspend fun saveExamSession(session: ExamSessionEntity) = withContext(Dispatchers.IO) {
        studyPlanDao.insertExamSession(session)
        prefs.recordDailyActivity()
    }

    suspend fun recordSolverHistory(module: String, inputSummary: String, finalAnswer: String) =
        withContext(Dispatchers.IO) {
            studyPlanDao.insertSolverHistory(
                SolverHistoryEntity(
                    module = module,
                    inputSummary = inputSummary.take(100),
                    finalAnswer = finalAnswer.take(120)
                )
            )
        }

    suspend fun exportBackupJson(): String = withContext(Dispatchers.IO) {
        val root = JSONObject()
        root.put("app", "Maths War Room")
        root.put("version", 1)
        root.put("exportedAt", System.currentTimeMillis())

        val topicStatuses = JSONArray()
        syllabusDao.getAllTopicsOnce().filter { it.status != TopicStatus.NOT_STARTED }.forEach {
            topicStatuses.put(JSONObject().apply {
                put("id", it.id); put("status", it.status); put("updatedAt", it.updatedAt)
            })
        }
        root.put("topicStatuses", topicStatuses)

        val formulaFlags = JSONArray()
        formulaDao.getAllFormulasOnce().filter { it.isBookmarked || it.isDifficult || it.reviewCount > 0 }.forEach {
            formulaFlags.put(JSONObject().apply {
                put("id", it.id); put("bookmarked", it.isBookmarked)
                put("difficult", it.isDifficult); put("reviewCount", it.reviewCount)
            })
        }
        root.put("formulaFlags", formulaFlags)

        val attemptArr = JSONArray()
        practiceDao.getAllAttemptsOnce().forEach {
            attemptArr.put(JSONObject().apply {
                put("questionId", it.questionId); put("chapterId", it.chapterId)
                put("submittedAnswer", it.submittedAnswer); put("isCorrect", it.isCorrect)
                put("marksAwarded", it.marksAwarded); put("maxMarks", it.maxMarks)
                put("attemptedAt", it.attemptedAt)
            })
        }
        root.put("attempts", attemptArr)

        val sessionArr = JSONArray()
        studyPlanDao.getAllExamSessionsOnce().forEach {
            sessionArr.put(JSONObject().apply {
                put("title", it.title); put("paperScope", it.paperScope)
                put("totalMarks", it.totalMarks); put("marksObtained", it.marksObtained)
                put("durationSeconds", it.durationSeconds); put("timeTakenSeconds", it.timeTakenSeconds)
                put("questionsCount", it.questionsCount); put("correctCount", it.correctCount)
                put("completedAt", it.completedAt)
            })
        }
        root.put("examSessions", sessionArr)
        root.toString(2)
    }

    suspend fun importBackupJson(jsonString: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val root = JSONObject(jsonString)
            if (root.optString("app") != "Maths War Room") {
                return@withContext Result.failure(IllegalArgumentException("Not a valid Maths War Room backup file."))
            }
            var restoredCount = 0
            root.optJSONArray("topicStatuses")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    syllabusDao.updateTopicStatus(obj.getInt("id"), obj.getString("status"), obj.optLong("updatedAt", System.currentTimeMillis()))
                    restoredCount++
                }
            }
            root.optJSONArray("formulaFlags")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    formulaDao.setBookmarked(obj.getInt("id"), obj.optBoolean("bookmarked", false))
                    formulaDao.setDifficult(obj.getInt("id"), obj.optBoolean("difficult", false))
                    restoredCount++
                }
            }
            root.optJSONArray("attempts")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    practiceDao.insertAttempt(
                        AttemptEntity(
                            questionId = obj.getInt("questionId"),
                            chapterId = obj.getInt("chapterId"),
                            submittedAnswer = obj.optString("submittedAnswer"),
                            isCorrect = obj.getBoolean("isCorrect"),
                            marksAwarded = obj.getInt("marksAwarded"),
                            maxMarks = obj.getInt("maxMarks"),
                            attemptedAt = obj.optLong("attemptedAt", System.currentTimeMillis())
                        )
                    )
                    restoredCount++
                }
            }
            root.optJSONArray("examSessions")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    studyPlanDao.insertExamSession(
                        ExamSessionEntity(
                            title = obj.optString("title", "Mock Exam"),
                            paperScope = obj.optString("paperScope", "QUICK"),
                            totalMarks = obj.getInt("totalMarks"),
                            marksObtained = obj.getInt("marksObtained"),
                            durationSeconds = obj.getInt("durationSeconds"),
                            timeTakenSeconds = obj.getInt("timeTakenSeconds"),
                            questionsCount = obj.getInt("questionsCount"),
                            correctCount = obj.getInt("correctCount"),
                            completedAt = obj.optLong("completedAt", System.currentTimeMillis())
                        )
                    )
                    restoredCount++
                }
            }
            Result.success("Restored $restoredCount records successfully.")
        } catch (e: Exception) {
            Result.failure(IllegalArgumentException("Could not parse backup JSON: ${e.message}"))
        }
    }

    suspend fun resetAllProgress() = withContext(Dispatchers.IO) {
        practiceDao.clearAttempts()
        practiceDao.clearMistakes()
        studyPlanDao.clearAllTasks()
        studyPlanDao.clearExamSessions()
        studyPlanDao.clearSolverHistory()
        syllabusDao.getAllTopicsOnce().forEach {
            syllabusDao.updateTopicStatus(it.id, TopicStatus.NOT_STARTED, 0L)
        }
        formulaDao.getAllFormulasOnce().forEach {
            formulaDao.setBookmarked(it.id, false)
            formulaDao.setDifficult(it.id, false)
        }
        prefs.resetAll()
    }
}
