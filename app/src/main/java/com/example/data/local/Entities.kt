package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

object TopicStatus {
    const val NOT_STARTED = "NOT_STARTED"
    const val LEARNING = "LEARNING"
    const val NEEDS_REVISION = "NEEDS_REVISION"
    const val MASTERED = "MASTERED"
}

object DifficultyLevel {
    const val BEGINNER = "BEGINNER"
    const val INTERMEDIATE = "INTERMEDIATE"
    const val BOARD = "BOARD"
}

object QuestionFormat {
    const val MCQ = "MCQ"
    const val TRUE_FALSE = "TRUE_FALSE"
    const val FILL_BLANK = "FILL_BLANK"
    const val NUMERICAL = "NUMERICAL"
    const val SUBJECTIVE = "SUBJECTIVE"
}

object QuestionSource {
    const val PRACTICE = "PRACTICE"
    const val TEXTBOOK_STYLE = "TEXTBOOK_STYLE"
    const val PRELIM_STYLE = "PRELIM_STYLE"
}

object MistakeCategory {
    const val FORMULA_FORGOTTEN = "Formula forgotten"
    const val CALCULATION_ERROR = "Calculation error"
    const val CONCEPTUAL_ERROR = "Conceptual error"
    const val INCORRECT_SUBSTITUTION = "Incorrect substitution"
    const val INCOMPLETE_SOLUTION = "Incomplete solution"
    const val INCORRECT_METHOD = "Incorrect method"

    val ALL = listOf(
        FORMULA_FORGOTTEN,
        CALCULATION_ERROR,
        CONCEPTUAL_ERROR,
        INCORRECT_SUBSTITUTION,
        INCOMPLETE_SOLUTION,
        INCORRECT_METHOD
    )
}

@Entity(tableName = "subjects")
data class SubjectEntity(
    @PrimaryKey val id: Int,
    val code: String,
    val title: String,
    val subtitle: String,
    val totalMarksWithoutOptions: Int,
    val totalMarksWithOptions: Int
)

@Entity(
    tableName = "chapters",
    indices = [Index("subjectId")]
)
data class ChapterEntity(
    @PrimaryKey val id: Int,
    val subjectId: Int,
    val chapterNumber: Int,
    val title: String,
    val shortTitle: String,
    val marksWithoutOptions: Int,
    val marksWithOptions: Int,
    val introduction: String,
    val keyDefinitions: String,
    val importantQuestionTypes: String,
    val difficultyRating: Int, // 1..3
    val lastStudiedAt: Long = 0L
)

@Entity(
    tableName = "topics",
    indices = [Index("chapterId")]
)
data class TopicEntity(
    @PrimaryKey val id: Int,
    val chapterId: Int,
    val orderIndex: Int,
    val title: String,
    val level: String, // BEGINNER, INTERMEDIATE, BOARD
    val beginnerExplanation: String,
    val keyPoint: String,
    val solvedExample: String,
    val status: String = TopicStatus.NOT_STARTED,
    val updatedAt: Long = 0L
)

@Entity(
    tableName = "formulas",
    indices = [Index("chapterId")]
)
data class FormulaEntity(
    @PrimaryKey val id: Int,
    val chapterId: Int,
    val title: String,
    val expression: String,
    val explanation: String,
    val symbolMeanings: String,
    val whenToUse: String,
    val workedExample: String,
    val isBookmarked: Boolean = false,
    val isDifficult: Boolean = false,
    val reviewCount: Int = 0
)

@Entity(
    tableName = "questions",
    indices = [Index("chapterId"), Index("difficulty")]
)
data class QuestionEntity(
    @PrimaryKey val id: Int,
    val chapterId: Int,
    val topicId: Int,
    val prompt: String,
    val format: String, // MCQ, TRUE_FALSE, FILL_BLANK, NUMERICAL, SUBJECTIVE
    val optionsJson: String, // pipe-separated options for MCQ/TF
    val correctAnswer: String,
    val solutionSteps: String,
    val marks: Int,
    val difficulty: String, // BEGINNER, INTERMEDIATE, BOARD
    val sourceType: String, // PRACTICE, TEXTBOOK_STYLE, PRELIM_STYLE
    val sourceNote: String,
    val isBookmarked: Boolean = false
)

@Entity(
    tableName = "attempts",
    indices = [Index("questionId"), Index("chapterId")]
)
data class AttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val questionId: Int,
    val chapterId: Int,
    val submittedAnswer: String,
    val isCorrect: Boolean,
    val marksAwarded: Int,
    val maxMarks: Int,
    val attemptedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "mistakes",
    indices = [Index("questionId"), Index("chapterId"), Index("isResolved")]
)
data class MistakeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val questionId: Int,
    val chapterId: Int,
    val topicTitle: String,
    val originalPrompt: String,
    val submittedAnswer: String,
    val correctAnswer: String,
    val solutionSteps: String,
    val category: String,
    val attemptCount: Int = 1,
    val isResolved: Boolean = false,
    val lastOccurredAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "study_tasks")
data class StudyTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val chapterId: Int,
    val title: String,
    val dayOffset: Int, // 0 = today, 1 = tomorrow, ...
    val scheduledDateEpochDay: Long,
    val durationMinutes: Int,
    val taskType: String, // LEARN, PRACTICE, REVISION, MOCK
    val priorityScore: Int,
    val isCompleted: Boolean = false,
    val completedAt: Long = 0L
)

@Entity(tableName = "exam_sessions")
data class ExamSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val paperScope: String, // FULL, PART1, PART2, QUICK
    val totalMarks: Int,
    val marksObtained: Int,
    val durationSeconds: Int,
    val timeTakenSeconds: Int,
    val questionsCount: Int,
    val correctCount: Int,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "solver_history")
data class SolverHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val module: String,
    val inputSummary: String,
    val finalAnswer: String,
    val createdAt: Long = System.currentTimeMillis()
)
