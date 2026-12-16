package com.example

import com.example.data.curriculum.CurriculumRepository
import com.example.data.model.ClassLevel
import com.example.data.model.SubjectId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LinesAndAnglesCurriculumTest {

    @Test
    fun `class 9 lines and angles chapter includes complete exercise 8_2 and mcqs`() {
        val chapter = CurriculumRepository.getChapterById("c9_math_06")
        assertNotNull(chapter)
        chapter!!
        assertEquals(SubjectId.MATH, chapter.subjectId)
        assertEquals(ClassLevel.CLASS_9, chapter.classLevel)
        assertTrue(chapter.title.hi.contains("रेखाएँ और कोण"))
        assertTrue(chapter.title.hi.contains("8.2"))

        val sections = chapter.mathSections
        assertNotNull(sections)
        sections!!
        assertTrue(sections.solvedExamples.hi.contains("140°"))
        assertTrue(sections.solvedExamples.hi.contains("∠DPB = 75°"))
        assertTrue(sections.solvedExamples.hi.contains("∠BCD = 40°"))
        assertTrue(sections.solvedExamples.hi.contains("AB ∦ CD"))
        assertTrue(sections.stepByStepSolutions.hi.contains("प्रश्न 22"))
        assertTrue(sections.stepByStepSolutions.hi.contains("∠ABP + ∠CDP = ∠DPB"))
        assertTrue(sections.formulas.hi.contains("एक ही पार्श्व के अन्तःकोणों का योग 180°"))
        assertTrue(chapter.mcqs.size >= 5)
    }
}
