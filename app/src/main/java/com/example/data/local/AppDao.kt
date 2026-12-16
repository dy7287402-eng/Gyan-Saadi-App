package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // Completed Chapters
    @Query("SELECT * FROM completed_chapters ORDER BY completedAt DESC")
    fun observeCompletedChapters(): Flow<List<CompletedChapterEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markChapterCompleted(item: CompletedChapterEntity)

    @Query("DELETE FROM completed_chapters WHERE chapterId = :chapterId")
    suspend fun unmarkChapterCompleted(chapterId: String)

    // Saved Notes
    @Query("SELECT * FROM saved_notes ORDER BY createdAt DESC")
    fun observeSavedNotes(): Flow<List<SavedNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: SavedNoteEntity)

    @Query("DELETE FROM saved_notes WHERE id = :id")
    suspend fun deleteNoteById(id: Long)

    // Homework
    @Query("SELECT * FROM homework_items ORDER BY isCompleted ASC, createdAt DESC")
    fun observeHomework(): Flow<List<HomeworkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHomework(hw: HomeworkEntity)

    @Query("UPDATE homework_items SET isCompleted = :completed WHERE id = :id")
    suspend fun setHomeworkCompleted(id: Long, completed: Boolean)

    @Query("DELETE FROM homework_items WHERE id = :id")
    suspend fun deleteHomeworkById(id: Long)

    // Custom Chapters
    @Query("SELECT * FROM custom_chapters ORDER BY createdAt DESC")
    fun observeCustomChapters(): Flow<List<CustomChapterEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomChapter(chapter: CustomChapterEntity)

    @Query("DELETE FROM custom_chapters WHERE id = :id")
    suspend fun deleteCustomChapterById(id: Long)

    // Exam Attempts
    @Query("SELECT * FROM exam_attempts ORDER BY createdAt DESC")
    fun observeExamAttempts(): Flow<List<ExamAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExamAttempt(attempt: ExamAttemptEntity)

    // Leaderboard
    @Query("SELECT * FROM leaderboard_entries ORDER BY totalPoints DESC, averagePercentage DESC")
    fun observeLeaderboard(): Flow<List<LeaderboardEntryEntity>>

    @Query("SELECT COUNT(*) FROM leaderboard_entries")
    suspend fun leaderboardCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLeaderboardEntries(entries: List<LeaderboardEntryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLeaderboardEntry(entry: LeaderboardEntryEntity)
}
