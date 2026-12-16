package com.example.data.remote

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CloudSyncRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Google Sign-In required before accessing Firestore.")
    }

    private fun validateDocId(rawId: String): String {
        val clean = rawId.trim()
        require(clean.isNotEmpty() && clean.length <= 128 && VALID_ID_REGEX.matches(clean)) {
            "Invalid document identifier: $rawId"
        }
        return clean
    }

    private fun <T> Flow<T>.handleSnapshotErrors(
        uid: String,
        operationType: OperationType,
        path: String
    ): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
        throw error
    }

    fun observeUserProfile(): Flow<UserProfileRemote?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(
                        UserProfileRemote::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .handleSnapshotErrors(uid, OperationType.GET, path)
        )
    }

    fun observeCompletedChapters(): Flow<List<CompletedChapterRemote>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/completedChapters"
        emitAll(
            db.collection("users").document(uid).collection("completedChapters")
                .orderBy("completedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CompletedChapterRemote::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .handleSnapshotErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeNotes(): Flow<List<SavedNoteRemote>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/notes"
        emitAll(
            db.collection("users").document(uid).collection("notes")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        SavedNoteRemote::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .handleSnapshotErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeHomework(): Flow<List<HomeworkRemote>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/homework"
        emitAll(
            db.collection("users").document(uid).collection("homework")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        HomeworkRemote::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.completed }
                }
                .handleSnapshotErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeCustomChapters(): Flow<List<CustomChapterRemote>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/customChapters"
        emitAll(
            db.collection("users").document(uid).collection("customChapters")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CustomChapterRemote::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .handleSnapshotErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeExamAttempts(): Flow<List<ExamAttemptRemote>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/examAttempts"
        emitAll(
            db.collection("users").document(uid).collection("examAttempts")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        ExamAttemptRemote::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .handleSnapshotErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeLeaderboard(): Flow<List<LeaderboardEntryRemote>> = flow {
        val uid = requireUserId()
        val path = "leaderboard"
        emitAll(
            db.collection("leaderboard")
                .orderBy("totalPoints", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        LeaderboardEntryRemote::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .handleSnapshotErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun upsertUserProfile(
        displayName: String,
        classNumber: Int,
        targetExamYear: Int,
        hindiFirst: Boolean,
        onboardingCompleted: Boolean
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = validateDocId(requireUserId())
            val safeName = displayName.trim().ifEmpty { "बिहार विद्यार्थी (Student)" }.take(80)
            val safeClass = if (classNumber == 10) 10 else 9
            val safeYear = targetExamYear.coerceIn(2027, 2031)
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path

            val existing = docRef.get().await()
            if (!existing.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "classNumber" to safeClass,
                    "targetExamYear" to safeYear,
                    "hindiFirst" to hindiFirst,
                    "onboardingCompleted" to onboardingCompleted,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                val updates = mapOf(
                    "displayName" to safeName,
                    "classNumber" to safeClass,
                    "targetExamYear" to safeYear,
                    "hindiFirst" to hindiFirst,
                    "onboardingCompleted" to onboardingCompleted,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun markChapterCompleted(chapterId: String, subjectName: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/completedChapters/$chapterId"
        return try {
            val uid = validateDocId(requireUserId())
            val validChapterId = validateDocId(chapterId)
            val safeSubject = subjectName.trim().ifEmpty { "Subject" }.take(100)
            val docRef = db.collection("users").document(uid)
                .collection("completedChapters").document(validChapterId)
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "chapterId" to validChapterId,
                    "subjectName" to safeSubject,
                    "completedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun unmarkChapterCompleted(chapterId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/completedChapters/$chapterId"
        return try {
            val uid = validateDocId(requireUserId())
            val validChapterId = validateDocId(chapterId)
            val docRef = db.collection("users").document(uid)
                .collection("completedChapters").document(validChapterId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addNote(
        chapterId: String,
        subjectName: String,
        titleHi: String,
        titleEn: String,
        contentHi: String,
        contentEn: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/notes"
        return try {
            val uid = validateDocId(requireUserId())
            val docRef = db.collection("users").document(uid).collection("notes").document()
            docPath = docRef.path
            val safeTitleHi = titleHi.trim().ifEmpty { "नोट" }.take(200)
            val safeTitleEn = titleEn.trim().ifEmpty { safeTitleHi }.take(200)
            val safeContentHi = contentHi.trim().ifEmpty { safeTitleHi }.take(15000)
            val safeContentEn = contentEn.trim().ifEmpty { safeTitleEn }.take(15000)
            val payload = mapOf(
                "userId" to uid,
                "chapterId" to chapterId.trim().ifEmpty { "custom" }.take(128),
                "subjectName" to subjectName.trim().ifEmpty { "सामान्य • General" }.take(100),
                "titleHi" to safeTitleHi,
                "titleEn" to safeTitleEn,
                "contentHi" to safeContentHi,
                "contentEn" to safeContentEn,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteNote(noteId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/notes/$noteId"
        return try {
            val uid = validateDocId(requireUserId())
            val validId = validateDocId(noteId)
            val docRef = db.collection("users").document(uid).collection("notes").document(validId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addHomework(
        title: String,
        subjectName: String,
        dueDateLabel: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/homework"
        return try {
            val uid = validateDocId(requireUserId())
            val safeTitle = title.trim().take(300)
            require(safeTitle.isNotEmpty()) { "Homework title cannot be blank" }
            val docRef = db.collection("users").document(uid).collection("homework").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "title" to safeTitle,
                "subjectName" to subjectName.trim().ifEmpty { "गणित (Mathematics)" }.take(100),
                "dueDateLabel" to dueDateLabel.trim().ifEmpty { "कल तक • Tomorrow" }.take(100),
                "completed" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun setHomeworkCompleted(homeworkId: String, completed: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/homework/$homeworkId"
        return try {
            val uid = validateDocId(requireUserId())
            val validId = validateDocId(homeworkId)
            val docRef = db.collection("users").document(uid).collection("homework").document(validId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "completed" to completed,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteHomework(homeworkId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/homework/$homeworkId"
        return try {
            val uid = validateDocId(requireUserId())
            val validId = validateDocId(homeworkId)
            val docRef = db.collection("users").document(uid).collection("homework").document(validId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addCustomChapter(
        classNumber: Int,
        subjectIdName: String,
        titleHi: String,
        titleEn: String,
        summaryHi: String,
        summaryEn: String,
        keyPointsHi: String,
        keyPointsEn: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/customChapters"
        return try {
            val uid = validateDocId(requireUserId())
            val docRef = db.collection("users").document(uid).collection("customChapters").document()
            docPath = docRef.path
            val safeTitleHi = titleHi.trim().ifEmpty { "नया अध्याय" }.take(250)
            val safeTitleEn = titleEn.trim().ifEmpty { safeTitleHi }.take(250)
            val payload = mapOf(
                "userId" to uid,
                "classNumber" to if (classNumber == 10) 10 else 9,
                "subjectIdName" to subjectIdName.trim().ifEmpty { "MATH" }.take(40),
                "titleHi" to safeTitleHi,
                "titleEn" to safeTitleEn,
                "summaryHi" to summaryHi.trim().ifEmpty { safeTitleHi }.take(15000),
                "summaryEn" to summaryEn.trim().ifEmpty { safeTitleEn }.take(15000),
                "keyPointsHi" to keyPointsHi.trim().ifEmpty { safeTitleHi }.take(15000),
                "keyPointsEn" to keyPointsEn.trim().ifEmpty { safeTitleEn }.take(15000),
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCustomChapter(customChapterId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/customChapters/$customChapterId"
        return try {
            val uid = validateDocId(requireUserId())
            val validId = validateDocId(customChapterId)
            val docRef = db.collection("users").document(uid).collection("customChapters").document(validId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordExamAttemptAndUpdateLeaderboard(
        studentName: String,
        classNumber: Int,
        subjectLabel: String,
        targetExamYear: Int,
        totalQuestions: Int,
        correctCount: Int,
        percentage: Double,
        durationSeconds: Int
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/examAttempts"
        return try {
            val uid = validateDocId(requireUserId())
            val safeClass = if (classNumber == 10) 10 else 9
            val safeYear = targetExamYear.coerceIn(2027, 2031)
            val safeTotal = totalQuestions.coerceIn(1, 200)
            val safeCorrect = correctCount.coerceIn(0, safeTotal)
            val safePct = percentage.coerceIn(0.0, 100.0)
            val safeDuration = durationSeconds.coerceIn(1, 20000)
            val safeSubject = subjectLabel.trim().ifEmpty { "Online Mock Test" }.take(150)

            val attemptRef = db.collection("users").document(uid).collection("examAttempts").document()
            docPath = attemptRef.path
            attemptRef.set(
                mapOf(
                    "userId" to uid,
                    "classNumber" to safeClass,
                    "subjectLabel" to safeSubject,
                    "targetExamYear" to safeYear,
                    "totalQuestions" to safeTotal,
                    "correctCount" to safeCorrect,
                    "percentage" to safePct,
                    "durationSeconds" to safeDuration,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val allSnap = db.collection("users").document(uid).collection("examAttempts").get().await()
            val allAttempts = allSnap.toObjects(
                ExamAttemptRemote::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
            val totalPoints = allAttempts.sumOf { it.correctCount * 5 }.coerceIn(0, 1000000)
            val avgPct = if (allAttempts.isEmpty()) safePct else allAttempts.map { it.percentage }.average()

            upsertLeaderboardEntry(
                studentName = studentName,
                classNumber = safeClass,
                examYear = safeYear,
                totalPoints = totalPoints,
                testsCompleted = allAttempts.size,
                averagePercentage = avgPct
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun upsertLeaderboardEntry(
        studentName: String,
        classNumber: Int,
        examYear: Int,
        totalPoints: Int? = null,
        testsCompleted: Int? = null,
        averagePercentage: Double? = null
    ): Result<Unit> {
        var docPath = "leaderboard/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = validateDocId(requireUserId())
            val safeName = studentName.trim().ifEmpty { "बिहार विद्यार्थी (Student)" }.take(80)
            val safeClass = if (classNumber == 10) 10 else 9
            val safeYear = examYear.coerceIn(2027, 2031)
            val docRef = db.collection("leaderboard").document(uid)
            docPath = docRef.path

            val existing = docRef.get().await()
            if (!existing.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "studentName" to safeName,
                    "district" to "बिहार • Cloud Rank",
                    "classNumber" to safeClass,
                    "examYear" to safeYear,
                    "totalPoints" to (totalPoints ?: 0).coerceIn(0, 1000000),
                    "testsCompleted" to (testsCompleted ?: 0).coerceIn(0, 10000),
                    "averagePercentage" to (averagePercentage ?: 0.0).coerceIn(0.0, 100.0),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                val existingEntry = existing.toObject(
                    LeaderboardEntryRemote::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
                val updates = mapOf(
                    "studentName" to safeName,
                    "district" to (existingEntry?.district ?: "बिहार • Cloud Rank").take(80),
                    "classNumber" to safeClass,
                    "examYear" to safeYear,
                    "totalPoints" to (totalPoints ?: existingEntry?.totalPoints ?: 0).coerceIn(0, 1000000),
                    "testsCompleted" to (testsCompleted ?: existingEntry?.testsCompleted ?: 0).coerceIn(0, 10000),
                    "averagePercentage" to (averagePercentage ?: existingEntry?.averagePercentage ?: 0.0).coerceIn(0.0, 100.0),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    companion object {
        private val VALID_ID_REGEX = Regex("^[a-zA-Z0-9_\\-]+$")
    }
}
