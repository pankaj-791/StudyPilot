package com.studypilot.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SubjectDao {
    @Query("SELECT * FROM subjects ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<Subject>>

    @Query("SELECT * FROM subjects WHERE id = :id")
    fun observeById(id: Long): Flow<Subject?>

    @Insert
    suspend fun insert(subject: Subject): Long

    @Update
    suspend fun update(subject: Subject)

    @Delete
    suspend fun delete(subject: Subject)
}

@Dao
interface ChapterDao {
    @Query("SELECT * FROM chapters WHERE subjectId = :subjectId ORDER BY createdAt")
    fun observeForSubject(subjectId: Long): Flow<List<Chapter>>
    @Query("SELECT * FROM chapters") fun observeAll(): Flow<List<Chapter>>

    @Insert
    suspend fun insert(chapter: Chapter): Long

    @Update
    suspend fun update(chapter: Chapter)

    @Delete
    suspend fun delete(chapter: Chapter)
}

@Dao
interface TopicDao {
    @Query("SELECT * FROM topics WHERE chapterId = :chapterId ORDER BY createdAt")
    fun observeForChapter(chapterId: Long): Flow<List<Topic>>
    @Query("SELECT * FROM topics") fun observeAll(): Flow<List<Topic>>

    @Query("SELECT topics.* FROM topics INNER JOIN chapters ON topics.chapterId = chapters.id WHERE chapters.subjectId = :subjectId ORDER BY topics.createdAt")
    fun observeForSubject(subjectId: Long): Flow<List<Topic>>

    @Insert
    suspend fun insert(topic: Topic): Long

    @Update
    suspend fun update(topic: Topic)

    @Delete
    suspend fun delete(topic: Topic)
}

@Dao
interface ExamDao {
    @Query("SELECT * FROM exams WHERE subjectId = :subjectId ORDER BY dateEpochDay")
    fun observeForSubject(subjectId: Long): Flow<List<Exam>>

    @Query("SELECT * FROM exams ORDER BY dateEpochDay")
    fun observeAll(): Flow<List<Exam>>

    @Insert
    suspend fun insert(exam: Exam): Long

    @Update
    suspend fun update(exam: Exam)

    @Delete
    suspend fun delete(exam: Exam)
}

@Dao
interface SessionDao {
    @Query("SELECT * FROM study_sessions ORDER BY dateEpochDay, id")
    fun observeAll(): Flow<List<StudySession>>

    @Query("SELECT * FROM study_sessions WHERE dateEpochDay = :day ORDER BY id")
    fun observeForDay(day: Long): Flow<List<StudySession>>

    @Query("DELETE FROM study_sessions WHERE status = 0 AND dateEpochDay >= :fromDay")
    suspend fun deletePlannedFrom(fromDay: Long)

    @Insert
    suspend fun insertAll(sessions: List<StudySession>)

    @Insert
    suspend fun insert(session: StudySession): Long

    @Update
    suspend fun update(session: StudySession)

    @Delete
    suspend fun delete(session: StudySession)
}

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<Note>>

    @Query("SELECT * FROM notes WHERE id = :id")
    suspend fun getById(id: Long): Note?

    @Insert
    suspend fun insert(note: Note): Long

    @Update
    suspend fun update(note: Note)

    @Delete
    suspend fun delete(note: Note)
}

@Dao
interface AttachmentDao {
    @Query("SELECT * FROM attachments WHERE noteId = :noteId ORDER BY createdAt")
    fun observeForNote(noteId: Long): Flow<List<Attachment>>

    @Query("SELECT * FROM attachments WHERE noteId = :noteId")
    suspend fun getForNote(noteId: Long): List<Attachment>

    @Insert
    suspend fun insert(attachment: Attachment): Long

    @Delete
    suspend fun delete(attachment: Attachment)
}

@Dao
interface FlashcardDao {
    @Query("SELECT * FROM flashcards ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<Flashcard>>

    @Query("SELECT * FROM flashcards")
    suspend fun getAll(): List<Flashcard>

    @Insert
    suspend fun insert(card: Flashcard): Long

    @Update
    suspend fun update(card: Flashcard)

    @Delete
    suspend fun delete(card: Flashcard)
}

data class QuizCount(val quizId: Long, val questionCount: Int)

@Dao
interface QuizDao {
    @Query("SELECT * FROM quizzes ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<Quiz>>

    @Query("SELECT * FROM quizzes WHERE id = :id")
    fun observeById(id: Long): Flow<Quiz?>

    @Insert
    suspend fun insert(quiz: Quiz): Long

    @Delete
    suspend fun delete(quiz: Quiz)

    @Query("SELECT quizId, COUNT(*) AS questionCount FROM quiz_questions GROUP BY quizId")
    fun observeQuestionCounts(): Flow<List<QuizCount>>

    @Query("SELECT * FROM quiz_questions WHERE quizId = :quizId ORDER BY id")
    fun observeQuestions(quizId: Long): Flow<List<QuizQuestion>>

    @Query("SELECT * FROM quiz_questions WHERE quizId = :quizId")
    suspend fun getQuestions(quizId: Long): List<QuizQuestion>

    @Insert
    suspend fun insertQuestion(question: QuizQuestion): Long

    @Update
    suspend fun updateQuestion(question: QuizQuestion)

    @Delete
    suspend fun deleteQuestion(question: QuizQuestion)

    @Query("SELECT * FROM quiz_attempts ORDER BY takenAt DESC")
    fun observeAllAttempts(): Flow<List<QuizAttempt>>

    @Query("SELECT * FROM quiz_attempts WHERE quizId = :quizId ORDER BY takenAt DESC")
    fun observeAttempts(quizId: Long): Flow<List<QuizAttempt>>

    @Insert
    suspend fun insertAttempt(attempt: QuizAttempt): Long
}

@Dao
interface FormulaDao {
    @Query("SELECT * FROM formulas ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<Formula>>

    @Insert
    suspend fun insert(formula: Formula): Long

    @Insert
    suspend fun insertAll(formulas: List<Formula>)

    @Update
    suspend fun update(formula: Formula)

    @Delete
    suspend fun delete(formula: Formula)
}

@Dao
interface FocusDao {
    @Query("SELECT * FROM focus_sessions ORDER BY startedAt DESC")
    fun observeAll(): Flow<List<FocusSession>>

    @Insert
    suspend fun insert(session: FocusSession): Long

    @Query("DELETE FROM focus_sessions")
    suspend fun deleteAll()
}
