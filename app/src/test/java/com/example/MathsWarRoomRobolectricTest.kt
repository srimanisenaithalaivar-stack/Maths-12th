package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.MistakeCategory
import com.example.data.local.PreferencesManager
import com.example.data.local.TopicStatus
import com.example.data.repository.WarRoomRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MathsWarRoomRobolectricTest {

    private lateinit var db: AppDatabase
    private lateinit var prefs: PreferencesManager
    private lateinit var repository: WarRoomRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = AppDatabase.createInMemory(context)
        prefs = PreferencesManager(context)
        repository = WarRoomRepository(db, prefs)
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun databaseSeedsAll16ChaptersFormulasAndQuestions() = runTest {
        repository.ensureSeeded()
        val chapters = repository.chapters.first()
        val formulas = repository.formulas.first()
        val questions = repository.questions.first()
        assertEquals(16, chapters.size)
        assertEquals(8, chapters.count { it.subjectId == 1 })
        assertEquals(8, chapters.count { it.subjectId == 2 })
        assertTrue("Expected comprehensive formula vault", formulas.size >= 50)
        assertTrue("Expected curated question bank", questions.size >= 55)
    }

    @Test
    fun incorrectAttemptLogsMistakeAndIncrementsOnRepeat() = runTest {
        repository.ensureSeeded()
        val q = repository.questions.first().first()
        repository.recordAttempt(q, "Wrong 1", isCorrect = false, marksAwarded = 0, mistakeCategory = MistakeCategory.FORMULA_FORGOTTEN)
        repository.recordAttempt(q, "Wrong 2", isCorrect = false, marksAwarded = 0, mistakeCategory = MistakeCategory.CALCULATION_ERROR)
        val mistakes = repository.mistakes.first()
        assertEquals(1, mistakes.size)
        assertEquals(2, mistakes.first().attemptCount)
        assertEquals(MistakeCategory.CALCULATION_ERROR, mistakes.first().category)
    }

    @Test
    fun openingChapterDoesNotMarkTopicsMastered() = runTest {
        repository.ensureSeeded()
        repository.markChapterOpened(1)
        val ch1Topics = repository.topics.first().filter { it.chapterId == 1 }
        assertTrue(ch1Topics.all { it.status == TopicStatus.NOT_STARTED })
    }

    @Test
    fun studyPlanGeneratorCreatesPrioritizedSchedule() = runTest {
        repository.ensureSeeded()
        val examDay = LocalDate.now().plusDays(10).toEpochDay()
        repository.generateSmartStudyPlan(
            examDateEpochDay = examDay,
            dailyHours = 3.0f,
            sessionMinutes = 45,
            weakChapterIds = setOf(16) // Probability Distributions
        )
        val tasks = repository.studyTasks.first()
        assertTrue(tasks.isNotEmpty())
        assertTrue(tasks.any { it.chapterId == 16 })
    }

    @Test
    fun backupExportContainsValidAppHeaderAndRoundTrips() = runTest {
        repository.ensureSeeded()
        repository.updateTopicStatus(101, TopicStatus.MASTERED)
        val json = repository.exportBackupJson()
        assertTrue(json.contains("\"Maths War Room\""))
        assertTrue(json.contains("MASTERED"))

        val res = repository.importBackupJson(json)
        assertTrue(res.isSuccess)
    }
}
