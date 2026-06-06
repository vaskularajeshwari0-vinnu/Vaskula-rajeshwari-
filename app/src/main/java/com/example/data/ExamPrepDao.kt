package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ExamPrepDao {
    // --- Study Notes ---
    @Query("SELECT * FROM study_notes ORDER BY subject, topic")
    fun getAllNotes(): Flow<List<StudyNote>>

    @Query("SELECT * FROM study_notes WHERE subject = :subject ORDER BY topic")
    fun getNotesBySubject(subject: String): Flow<List<StudyNote>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: StudyNote)

    @Query("UPDATE study_notes SET isCompleted = :isCompleted WHERE id = :id")
    suspend fun updateNoteCompleted(id: Int, isCompleted: Boolean)

    // --- Flashcards ---
    @Query("SELECT * FROM flashcards ORDER BY id DESC")
    fun getAllFlashcards(): Flow<List<Flashcard>>

    @Query("SELECT * FROM flashcards WHERE subject = :subject ORDER BY id DESC")
    fun getFlashcardsBySubject(subject: String): Flow<List<Flashcard>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFlashcard(flashcard: Flashcard)

    @Query("UPDATE flashcards SET isStarred = :isStarred WHERE id = :id")
    suspend fun updateFlashcardStarred(id: Int, isStarred: Boolean)

    @Query("DELETE FROM flashcards WHERE id = :id")
    suspend fun deleteFlashcard(id: Int)

    // --- Test Questions ---
    @Query("SELECT * FROM test_questions ORDER BY id ASC")
    fun getAllQuestions(): Flow<List<TestQuestion>>

    @Query("SELECT * FROM test_questions WHERE subject = :subject ORDER BY RANDOM()")
    suspend fun getQuestionsBySubjectOnce(subject: String): List<TestQuestion>

    @Query("SELECT * FROM test_questions WHERE subject = :subject")
    fun getQuestionsBySubjectFlow(subject: String): Flow<List<TestQuestion>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestion(question: TestQuestion)

    // --- Timer Sessions ---
    @Query("SELECT * FROM timer_sessions ORDER BY timestamp DESC")
    fun getAllSessions(): Flow<List<TimerSession>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimerSession(session: TimerSession)

    // --- Test Results ---
    @Query("SELECT * FROM test_results ORDER BY timestamp DESC")
    fun getAllResults(): Flow<List<TestResult>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTestResult(result: TestResult)
}
