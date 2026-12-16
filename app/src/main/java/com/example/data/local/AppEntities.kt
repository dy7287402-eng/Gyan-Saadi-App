package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "completed_chapters")
data class CompletedChapterEntity(
    @PrimaryKey val chapterId: String,
    val subjectName: String,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_notes")
data class SavedNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val chapterId: String,
    val subjectName: String,
    val titleHi: String,
    val titleEn: String,
    val contentHi: String,
    val contentEn: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "homework_items")
data class HomeworkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subjectName: String,
    val dueDateLabel: String,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_chapters")
data class CustomChapterEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val classNumber: Int,
    val subjectIdName: String,
    val titleHi: String,
    val titleEn: String,
    val summaryHi: String,
    val summaryEn: String,
    val keyPointsHi: String,
    val keyPointsEn: String,
    val photoPath: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "exam_attempts")
data class ExamAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val classNumber: Int,
    val subjectLabel: String,
    val targetExamYear: Int,
    val totalQuestions: Int,
    val correctCount: Int,
    val percentage: Double,
    val durationSeconds: Int,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "leaderboard_entries")
data class LeaderboardEntryEntity(
    @PrimaryKey val id: String,
    val studentName: String,
    val district: String,
    val classNumber: Int,
    val examYear: Int,
    val totalPoints: Int,
    val testsCompleted: Int,
    val averagePercentage: Double,
    val isCurrentUser: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)
