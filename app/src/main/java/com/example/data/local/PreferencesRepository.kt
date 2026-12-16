package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "gyan_saathi_prefs")

data class StudentPreferences(
    val studentName: String = "बिहार विद्यार्थी (Student)",
    val classNumber: Int = 9,
    val targetExamYear: Int = 2028,
    val hindiFirst: Boolean = true,
    val darkTheme: Boolean = false,
    val openingPhotoPath: String? = null,
    val onboardingCompleted: Boolean = false
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val STUDENT_NAME = stringPreferencesKey("student_name")
        val CLASS_NUMBER = intPreferencesKey("class_number")
        val TARGET_EXAM_YEAR = intPreferencesKey("target_exam_year")
        val HINDI_FIRST = booleanPreferencesKey("hindi_first")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val OPENING_PHOTO_PATH = stringPreferencesKey("opening_photo_path")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    }

    val preferencesFlow: Flow<StudentPreferences> = context.dataStore.data.map { prefs ->
        StudentPreferences(
            studentName = prefs[Keys.STUDENT_NAME] ?: "बिहार विद्यार्थी (Student)",
            classNumber = prefs[Keys.CLASS_NUMBER] ?: 9,
            targetExamYear = prefs[Keys.TARGET_EXAM_YEAR] ?: 2028,
            hindiFirst = prefs[Keys.HINDI_FIRST] ?: true,
            darkTheme = prefs[Keys.DARK_THEME] ?: false,
            openingPhotoPath = prefs[Keys.OPENING_PHOTO_PATH],
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false
        )
    }

    suspend fun saveProfile(
        studentName: String,
        classNumber: Int,
        targetExamYear: Int,
        hindiFirst: Boolean
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.STUDENT_NAME] = studentName.trim().ifEmpty { "बिहार विद्यार्थी (Student)" }
            prefs[Keys.CLASS_NUMBER] = classNumber
            prefs[Keys.TARGET_EXAM_YEAR] = targetExamYear.coerceIn(2027, 2031)
            prefs[Keys.HINDI_FIRST] = hindiFirst
            prefs[Keys.ONBOARDING_COMPLETED] = true
        }
    }

    suspend fun setClassNumber(classNumber: Int) {
        context.dataStore.edit { it[Keys.CLASS_NUMBER] = classNumber }
    }

    suspend fun setTargetExamYear(year: Int) {
        context.dataStore.edit { it[Keys.TARGET_EXAM_YEAR] = year.coerceIn(2027, 2031) }
    }

    suspend fun setHindiFirst(hindiFirst: Boolean) {
        context.dataStore.edit { it[Keys.HINDI_FIRST] = hindiFirst }
    }

    suspend fun setDarkTheme(darkTheme: Boolean) {
        context.dataStore.edit { it[Keys.DARK_THEME] = darkTheme }
    }

    suspend fun setOpeningPhotoPath(path: String?) {
        context.dataStore.edit { prefs ->
            if (path.isNullOrBlank()) prefs.remove(Keys.OPENING_PHOTO_PATH)
            else prefs[Keys.OPENING_PHOTO_PATH] = path
        }
    }
}
