package com.example.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiRepository
import com.example.data.ai.FirebaseAiRepository
import com.example.data.local.PreferencesRepository
import com.example.data.local.StudentPreferences
import com.example.data.model.ChapterContent
import com.example.data.model.ClassLevel
import com.example.data.model.SubjectId
import com.example.data.remote.CloudSyncRepository
import com.example.data.remote.CustomChapterRemote
import com.example.data.remote.ExamAttemptRemote
import com.example.data.remote.HomeworkRemote
import com.example.data.remote.LeaderboardEntryRemote
import com.example.data.remote.SavedNoteRemote
import com.example.data.remote.UserProfileRemote
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class MainViewModel(
    val currentUserId: String,
    private val cloudSyncRepo: CloudSyncRepository,
    private val prefsRepo: PreferencesRepository,
    private val aiRepository: AiRepository,
    private val filesDir: File
) : ViewModel() {

    private fun <T> Flow<T>.safeStateIn(
        initialValue: T,
        fallbackErrorMessage: String
    ): StateFlow<T> = this
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.e(TAG, fallbackErrorMessage, root)
            if (Firebase.auth.currentUser?.uid == currentUserId) {
                _statusMessage.value = root.localizedMessage ?: fallbackErrorMessage
            }
            emit(initialValue)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), initialValue)

    private val remoteProfile: StateFlow<UserProfileRemote?> = cloudSyncRepo.observeUserProfile()
        .safeStateIn(null, "Failed to sync student profile")

    val preferences: StateFlow<StudentPreferences> = combine(
        prefsRepo.preferencesFlow,
        remoteProfile
    ) { localPrefs, cloud ->
        if (cloud == null) localPrefs
        else localPrefs.copy(
            studentName = cloud.displayName.ifBlank { localPrefs.studentName },
            classNumber = if (cloud.classNumber == 10) 10 else 9,
            targetExamYear = cloud.targetExamYear.coerceIn(2027, 2031),
            hindiFirst = cloud.hindiFirst,
            onboardingCompleted = cloud.onboardingCompleted
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), StudentPreferences())

    val completedIds: StateFlow<Set<String>> = cloudSyncRepo.observeCompletedChapters()
        .map { list -> list.map { it.chapterId.ifBlank { it.id } }.toSet() }
        .safeStateIn(emptySet(), "Failed to sync completed chapters")

    val savedNotes: StateFlow<List<SavedNoteRemote>> = cloudSyncRepo.observeNotes()
        .safeStateIn(emptyList(), "Failed to sync saved notes")

    val homeworkList: StateFlow<List<HomeworkRemote>> = cloudSyncRepo.observeHomework()
        .safeStateIn(emptyList(), "Failed to sync homework")

    val customChapters: StateFlow<List<CustomChapterRemote>> = cloudSyncRepo.observeCustomChapters()
        .safeStateIn(emptyList(), "Failed to sync custom chapters")

    val examAttempts: StateFlow<List<ExamAttemptRemote>> = cloudSyncRepo.observeExamAttempts()
        .safeStateIn(emptyList(), "Failed to sync exam attempts")

    val leaderboard: StateFlow<List<LeaderboardEntryRemote>> = cloudSyncRepo.observeLeaderboard()
        .safeStateIn(emptyList(), "Failed to sync leaderboard")

    private val _isExtractingChapter = MutableStateFlow(false)
    val isExtractingChapter: StateFlow<Boolean> = _isExtractingChapter.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    init {
        ensureInitialCloudRecords()
    }

    private fun ensureInitialCloudRecords() {
        viewModelScope.launch {
            val local = prefsRepo.preferencesFlow.first()
            val currentAuthUser = Firebase.auth.currentUser
            val googleDisplayName = currentAuthUser?.displayName?.trim().orEmpty()
            val phoneSuffix = currentAuthUser?.phoneNumber?.takeLast(4).orEmpty()
            val resolvedName = when {
                local.studentName != "बिहार विद्यार्थी (Student)" -> local.studentName
                googleDisplayName.isNotEmpty() -> googleDisplayName
                phoneSuffix.isNotEmpty() -> "विद्यार्थी ($phoneSuffix)"
                else -> local.studentName
            }
            val profile = cloudSyncRepo.observeUserProfile().catch { emit(null) }.first()
            if (profile == null) {
                cloudSyncRepo.upsertUserProfile(
                    displayName = resolvedName,
                    classNumber = local.classNumber,
                    targetExamYear = local.targetExamYear,
                    hindiFirst = local.hindiFirst,
                    onboardingCompleted = local.onboardingCompleted
                )
            }
            cloudSyncRepo.upsertLeaderboardEntry(
                studentName = profile?.displayName ?: resolvedName,
                classNumber = profile?.classNumber ?: local.classNumber,
                examYear = profile?.targetExamYear ?: local.targetExamYear
            )
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun saveProfile(name: String, classNumber: Int, examYear: Int, hindiFirst: Boolean) {
        viewModelScope.launch {
            val safeName = name.trim().ifEmpty { "बिहार विद्यार्थी (Student)" }
            prefsRepo.saveProfile(safeName, classNumber, examYear, hindiFirst)
            cloudSyncRepo.upsertUserProfile(
                displayName = safeName,
                classNumber = classNumber,
                targetExamYear = examYear,
                hindiFirst = hindiFirst,
                onboardingCompleted = true
            ).onFailure { err ->
                _statusMessage.value = err.localizedMessage ?: "प्रोफ़ाइल सिंक करने में त्रुटि"
            }
            cloudSyncRepo.upsertLeaderboardEntry(
                studentName = safeName,
                classNumber = classNumber,
                examYear = examYear
            )
        }
    }

    fun setClassNumber(classNumber: Int) {
        viewModelScope.launch {
            prefsRepo.setClassNumber(classNumber)
            val p = preferences.value
            cloudSyncRepo.upsertUserProfile(
                displayName = p.studentName,
                classNumber = classNumber,
                targetExamYear = p.targetExamYear,
                hindiFirst = p.hindiFirst,
                onboardingCompleted = p.onboardingCompleted
            )
            cloudSyncRepo.upsertLeaderboardEntry(
                studentName = p.studentName,
                classNumber = classNumber,
                examYear = p.targetExamYear
            )
        }
    }

    fun setTargetExamYear(year: Int) {
        viewModelScope.launch {
            prefsRepo.setTargetExamYear(year)
            val p = preferences.value
            cloudSyncRepo.upsertUserProfile(
                displayName = p.studentName,
                classNumber = p.classNumber,
                targetExamYear = year,
                hindiFirst = p.hindiFirst,
                onboardingCompleted = p.onboardingCompleted
            )
            cloudSyncRepo.upsertLeaderboardEntry(
                studentName = p.studentName,
                classNumber = p.classNumber,
                examYear = year
            )
        }
    }

    fun setHindiFirst(hindiFirst: Boolean) {
        viewModelScope.launch {
            prefsRepo.setHindiFirst(hindiFirst)
            val p = preferences.value
            cloudSyncRepo.upsertUserProfile(
                displayName = p.studentName,
                classNumber = p.classNumber,
                targetExamYear = p.targetExamYear,
                hindiFirst = hindiFirst,
                onboardingCompleted = p.onboardingCompleted
            )
        }
    }

    fun setDarkTheme(darkTheme: Boolean) {
        viewModelScope.launch { prefsRepo.setDarkTheme(darkTheme) }
    }

    fun saveOpeningBackgroundPhoto(context: Context, uri: Uri) {
        viewModelScope.launch {
            val savedPath = saveOpeningBackgroundPhotoToFiles(context, uri, filesDir)
            if (savedPath != null) {
                prefsRepo.setOpeningPhotoPath(savedPath)
                _statusMessage.value = "पृष्ठभूमि फ़ोटो अपडेट हो गई! • Background photo updated!"
            } else {
                _statusMessage.value = "फ़ोटो लोड नहीं हो सकी • Could not save photo"
            }
        }
    }

    fun resetOpeningBackgroundPhoto() {
        viewModelScope.launch {
            resetOpeningBackgroundPhotoFiles(filesDir)
            prefsRepo.setOpeningPhotoPath(null)
            _statusMessage.value = "डिफ़ॉल्ट पृष्ठभूमि बहाल • Default artwork restored"
        }
    }

    fun toggleChapterCompleted(chapter: ChapterContent) {
        viewModelScope.launch {
            val result = if (completedIds.value.contains(chapter.id)) {
                cloudSyncRepo.unmarkChapterCompleted(chapter.id)
            } else {
                cloudSyncRepo.markChapterCompleted(chapter.id, chapter.subjectId.titleEn)
            }
            result.onFailure { err ->
                _statusMessage.value = err.localizedMessage ?: "अध्याय प्रगति अपडेट करने में त्रुटि"
            }
        }
    }

    fun saveChapterNote(chapter: ChapterContent) {
        viewModelScope.launch {
            cloudSyncRepo.addNote(
                chapterId = chapter.id,
                subjectName = "${chapter.subjectId.titleHi} (${chapter.subjectId.titleEn})",
                titleHi = "${chapter.numberLabel}: ${chapter.title.hi}",
                titleEn = chapter.title.en,
                contentHi = "${chapter.overview.hi}\n\nमुख्य सूत्र/बिंदु:\n${chapter.keyFormulasOrPoints.hi}",
                contentEn = "${chapter.overview.en}\n\nKey Formulas/Points:\n${chapter.keyFormulasOrPoints.en}"
            ).onSuccess {
                _statusMessage.value = "Digital Library में सहेजा गया! • Saved to Digital Library!"
            }.onFailure { err ->
                _statusMessage.value = err.localizedMessage ?: "नोट सहेजने में त्रुटि"
            }
        }
    }

    fun saveCustomTextNote(
        subjectName: String,
        titleHi: String,
        titleEn: String,
        bodyHi: String,
        bodyEn: String
    ) {
        viewModelScope.launch {
            cloudSyncRepo.addNote(
                chapterId = "custom_${System.currentTimeMillis()}",
                subjectName = subjectName,
                titleHi = titleHi,
                titleEn = titleEn,
                contentHi = bodyHi,
                contentEn = bodyEn
            ).onSuccess {
                _statusMessage.value = "नोट सहेजा गया! • Note saved to Digital Library!"
            }.onFailure { err ->
                _statusMessage.value = err.localizedMessage ?: "नोट सहेजने में त्रुटि"
            }
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            cloudSyncRepo.deleteNote(noteId).onFailure { err ->
                _statusMessage.value = err.localizedMessage ?: "नोट हटाने में त्रुटि"
            }
        }
    }

    fun addHomework(title: String, subjectName: String, dueDate: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            cloudSyncRepo.addHomework(
                title = title.trim(),
                subjectName = subjectName,
                dueDateLabel = dueDate.ifBlank { "कल तक • Tomorrow" }
            ).onFailure { err ->
                _statusMessage.value = err.localizedMessage ?: "गृहकार्य जोड़ने में त्रुटि"
            }
        }
    }

    fun toggleHomework(item: HomeworkRemote) {
        viewModelScope.launch {
            cloudSyncRepo.setHomeworkCompleted(item.id, !item.completed).onFailure { err ->
                _statusMessage.value = err.localizedMessage ?: "गृहकार्य अपडेट करने में त्रुटि"
            }
        }
    }

    fun deleteHomework(homeworkId: String) {
        viewModelScope.launch {
            cloudSyncRepo.deleteHomework(homeworkId).onFailure { err ->
                _statusMessage.value = err.localizedMessage ?: "गृहकार्य हटाने में त्रुटि"
            }
        }
    }

    fun extractAndSaveCustomChapter(
        context: Context,
        uri: Uri,
        subjectId: SubjectId,
        classLevel: ClassLevel
    ) {
        viewModelScope.launch {
            _isExtractingChapter.value = true
            try {
                val decoded = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        val raw = BitmapFactory.decodeStream(stream)
                        raw?.let { scaleBitmapIfNeeded(it, 1024) }
                    }
                }
                if (decoded != null) {
                    val draft = aiRepository.extractChapterFromPhoto(decoded, subjectId, classLevel)
                    cloudSyncRepo.addCustomChapter(
                        classNumber = classLevel.number,
                        subjectIdName = subjectId.name,
                        titleHi = draft.titleHi,
                        titleEn = draft.titleEn,
                        summaryHi = draft.summaryHi,
                        summaryEn = draft.summaryEn,
                        keyPointsHi = draft.keyPointsHi,
                        keyPointsEn = draft.keyPointsEn
                    ).onSuccess {
                        _statusMessage.value = "पाठ्यपुस्तक पृष्ठ जोड़ा गया! • Chapter extracted & saved!"
                    }.onFailure { err ->
                        _statusMessage.value = err.localizedMessage ?: "क्लाउड में अध्याय सहेजने में त्रुटि"
                    }
                } else {
                    _statusMessage.value = "फ़ोटो पढ़ी नहीं जा सकी • Unable to read image"
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Chapter extraction failed", e)
                _statusMessage.value = e.localizedMessage ?: "अध्याय पढ़ने में त्रुटि • Failed to extract chapter"
            } finally {
                _isExtractingChapter.value = false
            }
        }
    }

    fun deleteCustomChapter(customChapterId: String) {
        viewModelScope.launch {
            cloudSyncRepo.deleteCustomChapter(customChapterId).onFailure { err ->
                _statusMessage.value = err.localizedMessage ?: "कस्टम अध्याय हटाने में त्रुटि"
            }
        }
    }

    private fun scaleBitmapIfNeeded(bitmap: Bitmap, maxDim: Int): Bitmap {
        val ratio = minOf(maxDim.toFloat() / bitmap.width, maxDim.toFloat() / bitmap.height, 1f)
        if (ratio >= 1f) return bitmap
        return Bitmap.createScaledBitmap(
            bitmap,
            (bitmap.width * ratio).toInt().coerceAtLeast(1),
            (bitmap.height * ratio).toInt().coerceAtLeast(1),
            true
        )
    }

    companion object {
        private const val TAG = "MainViewModel"

        fun factory(context: Context, userId: String): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val appContext = context.applicationContext
                    return MainViewModel(
                        currentUserId = userId,
                        cloudSyncRepo = CloudSyncRepository(appContext),
                        prefsRepo = PreferencesRepository(appContext),
                        aiRepository = FirebaseAiRepository(),
                        filesDir = appContext.filesDir
                    ) as T
                }
            }
    }
}

suspend fun saveOpeningBackgroundPhotoToFiles(
    context: Context,
    uri: Uri,
    filesDir: File
): String? = withContext(Dispatchers.IO) {
    try {
        val destFile = File(filesDir, "opening_bg_${System.currentTimeMillis()}.jpg")
        filesDir.listFiles()?.filter { it.name.startsWith("opening_bg_") }?.forEach { it.delete() }
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(destFile).use { output ->
                input.copyTo(output)
            }
        }
        destFile.absolutePath
    } catch (_: Exception) {
        null
    }
}

suspend fun resetOpeningBackgroundPhotoFiles(filesDir: File) = withContext(Dispatchers.IO) {
    filesDir.listFiles()?.filter { it.name.startsWith("opening_bg_") }?.forEach { it.delete() }
}
