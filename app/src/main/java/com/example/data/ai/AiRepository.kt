package com.example.data.ai

import android.graphics.Bitmap
import com.example.data.model.ClassLevel
import com.example.data.model.SubjectId
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

data class ExtractedChapterDraft(
    val titleHi: String,
    val titleEn: String,
    val summaryHi: String,
    val summaryEn: String,
    val keyPointsHi: String,
    val keyPointsEn: String
)

interface AiRepository {
    val isLiveGeminiEnabled: Boolean
    fun streamTutorReply(
        prompt: String,
        attachedImage: Bitmap?,
        classLevel: ClassLevel,
        hindiFirst: Boolean
    ): Flow<String>

    suspend fun extractChapterFromPhoto(
        photo: Bitmap,
        subjectId: SubjectId,
        classLevel: ClassLevel
    ): ExtractedChapterDraft
}

/**
 * Placeholder implementation used when Firebase setup was declined.
 * Clearly labels every output as a sample placeholder response and informs the user
 * that live Gemini AI features require enabling Firebase AI Logic.
 */
class PlaceholderAiRepository : AiRepository {
    override val isLiveGeminiEnabled: Boolean = false

    override fun streamTutorReply(
        prompt: String,
        attachedImage: Bitmap?,
        classLevel: ClassLevel,
        hindiFirst: Boolean
    ): Flow<String> = flow {
        val photoNote = if (attachedImage != null) {
            "📷 [फ़ोटो संलग्न प्राप्त हुई • Photo attached (${attachedImage.width}×${attachedImage.height})]\n\n"
        } else ""

        val reply = buildString {
            append("[नमूना उत्तर • Sample Placeholder Response — Firebase AI आवश्यक है]\n\n")
            append(photoNote)
            val lower = prompt.lowercase()
            when {
                lower.contains("math") || lower.contains("गणित") || lower.contains("step") || lower.contains("समीकरण") -> {
                    append("📘 हिंदी व्याख्या (कक्षा ${classLevel.number}):\n")
                    append("• प्रश्न को पहले मानक रूप (जैसे ax² + bx + c = 0 या रैखिक रूप) में लिखें।\n")
                    append("• चरण 1: ज्ञात मान और सूत्र स्पष्ट लिखें।\n")
                    append("• चरण 2: मान रखकर क्रमशः सरल करें और इकाई (cm, m², °) लिखना न भूलें।\n\n")
                    append("📗 English Explanation:\n")
                    append("• Rewrite the problem into standard form first.\n")
                    append("• Step 1: Identify given values & relevant BSEB formula.\n")
                    append("• Step 2: Substitute carefully and verify units at the end.")
                }
                lower.contains("science") || lower.contains("विज्ञान") || lower.contains("न्यूटन") || lower.contains("newton") || lower.contains("cell") -> {
                    append("🔬 विज्ञान मार्गदर्शन (कक्षा ${classLevel.number}):\n")
                    append("• परिभाषा के साथ एक स्वच्छ नामांकित चित्र (Labelled Diagram) और SI मात्रक अवश्य लिखें।\n")
                    append("• उदाहरण: बल F = m × a (मात्रक: न्यूटन), तथा कोशिका का ऊर्जा घर माइटोकॉन्ड्रिया (ATP) है।\n\n")
                    append("🧪 English Summary:\n")
                    append("• Include a neat labelled diagram and exact SI units in Bihar Board answers.\n")
                    append("• Example: Force F = m × a (Newton), and Mitochondria produces ATP energy.")
                }
                else -> {
                    append("👩‍🏫 ज्ञान साथी नमूना शिक्षक उत्तर (कक्षा ${classLevel.number}):\n")
                    append("आपका प्रश्न: \"${prompt.take(120)}\"\n")
                    append("• मुख्य बिंदु 1: बिहार बोर्ड (BSEB) परीक्षा में उत्तर हमेशा बिंदुवार (Point-wise) लिखें।\n")
                    append("• मुख्य बिंदु 2: हिंदी के साथ प्रमुख वैज्ञानिक/तकनीकी शब्द कोष्ठक में लिखने से पूरे अंक मिलते हैं।\n\n")
                    append("💡 English Key Points:\n")
                    append("• Structure your answer with clear headings, formulas, and one solved example.\n")
                    append("• Note: Live Gemini AI answers require enabling Firebase AI Logic.")
                }
            }
        }

        // Stream in natural word chunks so the UI typing experience feels smooth
        val words = reply.split(" ")
        val sb = StringBuilder()
        for (i in words.indices) {
            if (i > 0) sb.append(' ')
            sb.append(words[i])
            if (i % 4 == 0 || i == words.lastIndex) {
                emit(sb.toString())
                delay(35L)
            }
        }
    }

    override suspend fun extractChapterFromPhoto(
        photo: Bitmap,
        subjectId: SubjectId,
        classLevel: ClassLevel
    ): ExtractedChapterDraft {
        delay(450L)
        return ExtractedChapterDraft(
            titleHi = "${subjectId.titleHi}: स्कैन किया गया पाठ (नमूना)",
            titleEn = "${subjectId.titleEn}: Digitized Textbook Page (Sample Placeholder)",
            summaryHi = "[नमूना सारांश — लाइव OCR के लिए Firebase AI आवश्यक]\n" +
                "आपके द्वारा अपलोड किए गए पृष्ठ (${photo.width}×${photo.height}px) से मुख्य विषय-वस्तु, कठिन शब्दों के अर्थ और संभावित बोर्ड प्रश्न यहाँ सहेजे गए हैं।",
            summaryEn = "[Sample Placeholder Summary — Live Gemini OCR requires Firebase]\n" +
                "Digitized study notes from your uploaded textbook photo (${photo.width}×${photo.height}px), structured for Class ${classLevel.number} revision.",
            keyPointsHi = "• मुख्य भाव: पाठ के मूल संदेश को 3 बिंदुओं में समझें।\n• शब्दार्थ व व्याकरण: संधि, समास एवं मुख्य पात्र याद रखें।\n• अभ्यास: 2 लघु उत्तरीय प्रश्न स्वयं लिखें।",
            keyPointsEn = "• Core Theme: Review the central idea in 3 concise points.\n• Vocabulary & Grammar: Note key terms and usage.\n• Practice: Write 2 short answers in your notebook."
        )
    }
}
