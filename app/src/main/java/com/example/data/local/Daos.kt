package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SyllabusDao {
    @Query("SELECT * FROM subjects ORDER BY id ASC")
    fun getAllSubjects(): Flow<List<SubjectEntity>>

    @Query("SELECT * FROM chapters ORDER BY subjectId ASC, chapterNumber ASC")
    fun getAllChapters(): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters WHERE id = :chapterId LIMIT 1")
    fun observeChapter(chapterId: Int): Flow<ChapterEntity?>

    @Query("SELECT * FROM chapters WHERE id = :chapterId LIMIT 1")
    suspend fun getChapterOnce(chapterId: Int): ChapterEntity?

    @Query("SELECT COUNT(*) FROM chapters")
    suspend fun countChapters(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSubjects(items: List<SubjectEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertChapters(items: List<ChapterEntity>)

    @Query("UPDATE chapters SET lastStudiedAt = :timestamp WHERE id = :chapterId")
    suspend fun markChapterOpened(chapterId: Int, timestamp: Long)

    @Query("SELECT * FROM topics ORDER BY chapterId ASC, orderIndex ASC")
    fun getAllTopics(): Flow<List<TopicEntity>>

    @Query("SELECT * FROM topics WHERE chapterId = :chapterId ORDER BY orderIndex ASC")
    fun getTopicsForChapter(chapterId: Int): Flow<List<TopicEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTopics(items: List<TopicEntity>)

    @Query("UPDATE topics SET status = :status, updatedAt = :timestamp WHERE id = :topicId")
    suspend fun updateTopicStatus(topicId: Int, status: String, timestamp: Long)

    @Query("SELECT * FROM topics")
    suspend fun getAllTopicsOnce(): List<TopicEntity>

    @Query("SELECT * FROM chapters")
    suspend fun getAllChaptersOnce(): List<ChapterEntity>
}

@Dao
interface FormulaDao {
    @Query("SELECT * FROM formulas ORDER BY chapterId ASC, id ASC")
    fun getAllFormulas(): Flow<List<FormulaEntity>>

    @Query("SELECT * FROM formulas WHERE chapterId = :chapterId ORDER BY id ASC")
    fun getFormulasForChapter(chapterId: Int): Flow<List<FormulaEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFormulas(items: List<FormulaEntity>)

    @Query("UPDATE formulas SET isBookmarked = :bookmarked WHERE id = :formulaId")
    suspend fun setBookmarked(formulaId: Int, bookmarked: Boolean)

    @Query("UPDATE formulas SET isDifficult = :difficult WHERE id = :formulaId")
    suspend fun setDifficult(formulaId: Int, difficult: Boolean)

    @Query("UPDATE formulas SET reviewCount = reviewCount + 1 WHERE id = :formulaId")
    suspend fun incrementReview(formulaId: Int)

    @Query("SELECT COUNT(*) FROM formulas")
    suspend fun countFormulas(): Int

    @Query("SELECT * FROM formulas")
    suspend fun getAllFormulasOnce(): List<FormulaEntity>
}

@Dao
interface PracticeDao {
    @Query("SELECT * FROM questions ORDER BY chapterId ASC, id ASC")
    fun getAllQuestions(): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM questions WHERE chapterId = :chapterId ORDER BY id ASC")
    fun getQuestionsForChapter(chapterId: Int): Flow<List<QuestionEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertQuestions(items: List<QuestionEntity>)

    @Query("UPDATE questions SET isBookmarked = :bookmarked WHERE id = :questionId")
    suspend fun setQuestionBookmarked(questionId: Int, bookmarked: Boolean)

    @Query("SELECT COUNT(*) FROM questions")
    suspend fun countQuestions(): Int

    @Query("SELECT * FROM attempts ORDER BY attemptedAt DESC")
    fun getAllAttempts(): Flow<List<AttemptEntity>>

    @Insert
    suspend fun insertAttempt(attempt: AttemptEntity): Long

    @Query("SELECT * FROM attempts")
    suspend fun getAllAttemptsOnce(): List<AttemptEntity>

    @Query("DELETE FROM attempts")
    suspend fun clearAttempts()

    @Query("SELECT * FROM mistakes ORDER BY isResolved ASC, attemptCount DESC, lastOccurredAt DESC")
    fun getAllMistakes(): Flow<List<MistakeEntity>>

    @Query("SELECT * FROM mistakes WHERE questionId = :questionId AND isResolved = 0 LIMIT 1")
    suspend fun findOpenMistakeForQuestion(questionId: Int): MistakeEntity?

    @Insert
    suspend fun insertMistake(mistake: MistakeEntity): Long

    @Update
    suspend fun updateMistake(mistake: MistakeEntity)

    @Query("UPDATE mistakes SET isResolved = :resolved WHERE id = :mistakeId")
    suspend fun setMistakeResolved(mistakeId: Long, resolved: Boolean)

    @Query("UPDATE mistakes SET category = :category WHERE id = :mistakeId")
    suspend fun updateMistakeCategory(mistakeId: Long, category: String)

    @Query("SELECT * FROM mistakes")
    suspend fun getAllMistakesOnce(): List<MistakeEntity>

    @Query("DELETE FROM mistakes")
    suspend fun clearMistakes()
}

@Dao
interface StudyPlanDao {
    @Query("SELECT * FROM study_tasks ORDER BY scheduledDateEpochDay ASC, priorityScore DESC, id ASC")
    fun getAllTasks(): Flow<List<StudyTaskEntity>>

    @Insert
    suspend fun insertTasks(tasks: List<StudyTaskEntity>)

    @Query("UPDATE study_tasks SET isCompleted = :completed, completedAt = :completedAt WHERE id = :taskId")
    suspend fun setTaskCompleted(taskId: Long, completed: Boolean, completedAt: Long)

    @Query("UPDATE study_tasks SET scheduledDateEpochDay = :newDay WHERE id = :taskId")
    suspend fun rescheduleTask(taskId: Long, newDay: Long)

    @Query("DELETE FROM study_tasks WHERE id = :taskId")
    suspend fun deleteTask(taskId: Long)

    @Query("DELETE FROM study_tasks WHERE isCompleted = 0")
    suspend fun clearIncompleteTasks()

    @Query("DELETE FROM study_tasks")
    suspend fun clearAllTasks()

    @Query("SELECT * FROM study_tasks")
    suspend fun getAllTasksOnce(): List<StudyTaskEntity>

    @Query("SELECT * FROM exam_sessions ORDER BY completedAt DESC")
    fun getAllExamSessions(): Flow<List<ExamSessionEntity>>

    @Insert
    suspend fun insertExamSession(session: ExamSessionEntity): Long

    @Query("SELECT * FROM exam_sessions")
    suspend fun getAllExamSessionsOnce(): List<ExamSessionEntity>

    @Query("DELETE FROM exam_sessions")
    suspend fun clearExamSessions()

    @Query("SELECT * FROM solver_history ORDER BY createdAt DESC LIMIT 20")
    fun getSolverHistory(): Flow<List<SolverHistoryEntity>>

    @Insert
    suspend fun insertSolverHistory(item: SolverHistoryEntity)

    @Query("DELETE FROM solver_history")
    suspend fun clearSolverHistory()
}
