package com.example.data.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.model.ClassLevel
import com.example.data.model.SubjectId
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

/**
 * Live Gemini AI repository powered by Firebase AI Logic (`Firebase.ai`) and App Check.
 */
class FirebaseAiRepository : AiRepository {

    override val isLiveGeminiEnabled: Boolean = true

    private val tutorModel by lazy {
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                temperature = 0.4f
                maxOutputTokens = 2048
            }
        )
    }

    private val chapterExtractionModel by lazy {
        val schema = Schema.obj(
            properties = mapOf(
                "titleHi" to Schema.string(description = "Concise chapter or topic title in Hindi"),
                "titleEn" to Schema.string(description = "Concise chapter or topic title in English"),
                "summaryHi" to Schema.string(description = "Clear summary of the textbook page in Hindi"),
                "summaryEn" to Schema.string(description = "Clear summary of the textbook page in English"),
                "keyPointsHi" to Schema.string(description = "Bullet points of key definitions and board questions in Hindi"),
                "keyPointsEn" to Schema.string(description = "Bullet points of key definitions and board questions in English")
            )
        )
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
                temperature = 0.2f
            }
        )
    }

    override fun streamTutorReply(
        prompt: String,
        attachedImage: Bitmap?,
        classLevel: ClassLevel,
        hindiFirst: Boolean
    ): Flow<String> = flow {
        val languageDirective = if (hindiFirst) {
            "Explain clearly in simple Hindi (Devanagari) first, followed by a concise English explanation/terminology."
        } else {
            "Explain clearly in English first, followed by a concise Hindi (Devanagari) explanation."
        }
        val fullPrompt = buildString {
            appendLine("You are DK Gyan Saathi AI Teacher, an expert Bihar School Examination Board (BSEB) tutor for Class ${classLevel.number} students preparing for 2027-2031 board exams.")
            appendLine(languageDirective)
            appendLine("If an image is attached (textbook page, handwritten math problem, diagram, or question), read it carefully and provide a step-by-step board-exam-ready solution with formulas and units.")
            appendLine()
            append("Student question: ")
            append(prompt)
        }

        val scaledPhoto = attachedImage?.let { scaleBitmapDown(it, MAX_IMAGE_DIMENSION) }
        val inputContent = content {
            if (scaledPhoto != null) {
                image(scaledPhoto)
            }
            text(fullPrompt)
        }

        val accumulated = StringBuilder()
        withTimeout(REQUEST_TIMEOUT_MS) {
            tutorModel.generateContentStream(inputContent).collect { chunk ->
                val part = chunk.text.orEmpty()
                if (part.isNotEmpty()) {
                    accumulated.append(part)
                    emit(accumulated.toString())
                }
            }
        }

        if (accumulated.isBlank()) {
            throw IllegalStateException("AI मॉडल ने कोई उत्तर नहीं लौटाया। कृपया पुनः प्रयास करें।")
        }
    }.flowOn(Dispatchers.IO)

    override suspend fun extractChapterFromPhoto(
        photo: Bitmap,
        subjectId: SubjectId,
        classLevel: ClassLevel
    ): ExtractedChapterDraft = withContext(Dispatchers.IO) {
        val scaledPhoto = scaleBitmapDown(photo, MAX_IMAGE_DIMENSION)
        val prompt = """
            Analyze this Bihar Board Class ${classLevel.number} ${subjectId.titleEn} (${subjectId.titleHi}) textbook page photo.
            Extract a structured bilingual study note with titleHi, titleEn, summaryHi, summaryEn, keyPointsHi, and keyPointsEn.
        """.trimIndent()

        val inputContent = content {
            image(scaledPhoto)
            text(prompt)
        }

        try {
            val response = withTimeout(REQUEST_TIMEOUT_MS) {
                chapterExtractionModel.generateContent(inputContent)
            }
            val jsonString = response.text
                ?: throw IllegalStateException("Model returned an empty chapter response.")
            parseExtractedChapterJson(jsonString, subjectId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Firebase AI chapter extraction failed", e)
            throw e
        }
    }

    companion object {
        private const val TAG = "FirebaseAiRepository"
        const val MODEL_NAME = "gemini-3.8-flash"
        private const val REQUEST_TIMEOUT_MS = 60_000L
        private const val MAX_IMAGE_DIMENSION = 1280

        internal fun scaleBitmapDown(bitmap: Bitmap, maxDim: Int): Bitmap {
            val ratio = minOf(maxDim.toFloat() / bitmap.width, maxDim.toFloat() / bitmap.height, 1f)
            if (ratio >= 1f) return bitmap
            return Bitmap.createScaledBitmap(
                bitmap,
                (bitmap.width * ratio).toInt().coerceAtLeast(1),
                (bitmap.height * ratio).toInt().coerceAtLeast(1),
                true
            )
        }

        internal fun parseExtractedChapterJson(
            jsonString: String,
            subjectId: SubjectId
        ): ExtractedChapterDraft {
            val obj = JSONObject(jsonString)
            return ExtractedChapterDraft(
                titleHi = obj.optString("titleHi").ifBlank { "${subjectId.titleHi}: नया अध्याय" },
                titleEn = obj.optString("titleEn").ifBlank { "${subjectId.titleEn}: Extracted Chapter" },
                summaryHi = obj.optString("summaryHi"),
                summaryEn = obj.optString("summaryEn"),
                keyPointsHi = obj.optString("keyPointsHi"),
                keyPointsEn = obj.optString("keyPointsEn")
            )
        }
    }
}
