package com.example.data.remote

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfileRemote(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "बिहार विद्यार्थी (Student)",
    val classNumber: Int = 9,
    val targetExamYear: Int = 2028,
    val hindiFirst: Boolean = true,
    val onboardingCompleted: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CompletedChapterRemote(
    @DocumentId val id: String = "",
    val userId: String = "",
    val chapterId: String = "",
    val subjectName: String = "",
    @ServerTimestamp val completedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedNoteRemote(
    @DocumentId val id: String = "",
    val userId: String = "",
    val chapterId: String = "",
    val subjectName: String = "",
    val titleHi: String = "",
    val titleEn: String = "",
    val contentHi: String = "",
    val contentEn: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val createdAtMillis: Long
        get() = createdAt?.toDate()?.time ?: System.currentTimeMillis()
}

@Keep
@IgnoreExtraProperties
data class HomeworkRemote(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val subjectName: String = "",
    val dueDateLabel: String = "",
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val createdAtMillis: Long
        get() = createdAt?.toDate()?.time ?: System.currentTimeMillis()
}

@Keep
@IgnoreExtraProperties
data class CustomChapterRemote(
    @DocumentId val id: String = "",
    val userId: String = "",
    val classNumber: Int = 9,
    val subjectIdName: String = "",
    val titleHi: String = "",
    val titleEn: String = "",
    val summaryHi: String = "",
    val summaryEn: String = "",
    val keyPointsHi: String = "",
    val keyPointsEn: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ExamAttemptRemote(
    @DocumentId val id: String = "",
    val userId: String = "",
    val classNumber: Int = 9,
    val subjectLabel: String = "",
    val targetExamYear: Int = 2028,
    val totalQuestions: Int = 15,
    val correctCount: Int = 0,
    val percentage: Double = 0.0,
    val durationSeconds: Int = 60,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    val createdAtMillis: Long
        get() = createdAt?.toDate()?.time ?: System.currentTimeMillis()
}

@Keep
@IgnoreExtraProperties
data class LeaderboardEntryRemote(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentName: String = "",
    val district: String = "बिहार • Cloud Rank",
    val classNumber: Int = 9,
    val examYear: Int = 2028,
    val totalPoints: Int = 0,
    val testsCompleted: Int = 0,
    val averagePercentage: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
