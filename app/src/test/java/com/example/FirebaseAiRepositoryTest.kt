package com.example

import com.example.data.ai.FirebaseAiRepository
import com.example.data.model.SubjectId
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FirebaseAiRepositoryTest {

    @Test
    fun `parseExtractedChapterJson parses structured gemini output`() {
        val rawJson = """
            {
              "titleHi": "अध्याय 1: दो बैलों की कथा",
              "titleEn": "Chapter 1: Story of Two Oxen",
              "summaryHi": "हीरा और मोती की मित्रता और स्वतंत्रता संग्राम की कहानी।",
              "summaryEn": "Story of friendship between Heera and Moti symbolizing freedom.",
              "keyPointsHi": "• सच्ची मित्रता\n• संघर्ष और स्वतंत्रता",
              "keyPointsEn": "• True friendship\n• Struggle for freedom"
            }
        """.trimIndent()

        val draft = FirebaseAiRepository.parseExtractedChapterJson(rawJson, SubjectId.HINDI)
        assertEquals("अध्याय 1: दो बैलों की कथा", draft.titleHi)
        assertEquals("Chapter 1: Story of Two Oxen", draft.titleEn)
        assertEquals("हीरा और मोती की मित्रता और स्वतंत्रता संग्राम की कहानी।", draft.summaryHi)
        assertEquals("• True friendship\n• Struggle for freedom", draft.keyPointsEn)
    }

    @Test
    fun `parseExtractedChapterJson provides safe fallback titles when blank`() {
        val rawJson = """
            {
              "titleHi": "",
              "titleEn": "",
              "summaryHi": "सारांश",
              "summaryEn": "Summary",
              "keyPointsHi": "बिंदु",
              "keyPointsEn": "Points"
            }
        """.trimIndent()

        val draft = FirebaseAiRepository.parseExtractedChapterJson(rawJson, SubjectId.SANSKRIT)
        assertEquals("संस्कृत: नया अध्याय", draft.titleHi)
        assertEquals("Sanskrit: Extracted Chapter", draft.titleEn)
    }
}
