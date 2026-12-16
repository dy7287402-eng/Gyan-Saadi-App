package com.example.data.model

data class BilingualText(
    val hi: String,
    val en: String
) {
    fun primary(hindiFirst: Boolean): String = if (hindiFirst) hi else en
    fun secondary(hindiFirst: Boolean): String = if (hindiFirst) en else hi
}

enum class ClassLevel(val number: Int, val labelHi: String, val labelEn: String) {
    CLASS_9(9, "कक्षा 9 (Class 9)", "Class 9 (BSEB)"),
    CLASS_10(10, "कक्षा 10 (Matric 2027–2031)", "Class 10 (Matric Board)")
}

enum class SubjectId(
    val titleHi: String,
    val titleEn: String,
    val bookTag: String,
    val supportsPhotoChapter: Boolean = false
) {
    HINDI("हिंदी", "Hindi", "गोधूलि / वर्णिका", supportsPhotoChapter = true),
    ENGLISH("अंग्रेजी", "English", "Panorama & Reader", supportsPhotoChapter = true),
    MATH("गणित", "Mathematics", "BSEB Ganit", supportsPhotoChapter = false),
    PHYSICS("भौतिक विज्ञान", "Physics", "विज्ञान • Physics", supportsPhotoChapter = false),
    CHEMISTRY("रसायन विज्ञान", "Chemistry", "विज्ञान • Chemistry", supportsPhotoChapter = false),
    BIOLOGY("जीव विज्ञान", "Biology", "विज्ञान • Biology", supportsPhotoChapter = false),
    HISTORY("इतिहास", "History", "इतिहास की दुनिया", supportsPhotoChapter = false),
    GEOGRAPHY("भूगोल", "Geography", "भारत: भूमि एवं लोग", supportsPhotoChapter = false),
    CIVICS("नागरिक शास्त्र", "Civics", "लोकतांत्रिक राजनीति", supportsPhotoChapter = false),
    DISASTER("आपदा प्रबंधन", "Disaster Management", "आपदा एवं सुरक्षा", supportsPhotoChapter = false),
    SANSKRIT("संस्कृत", "Sanskrit", "पीयूषम्", supportsPhotoChapter = true)
}

data class MathTenSections(
    val introduction: BilingualText,
    val definitions: BilingualText,
    val formulas: BilingualText,
    val solvedExamples: BilingualText,
    val stepByStepSolutions: BilingualText,
    val practiceQuestions: BilingualText,
    val mcqPreview: BilingualText,
    val hints: BilingualText,
    val summary: BilingualText,
    val answerKey: BilingualText
)

data class McqQuestion(
    val id: String,
    val subjectId: SubjectId,
    val classLevel: ClassLevel,
    val chapterTitle: String,
    val questionHi: String,
    val questionEn: String,
    val optionsHi: List<String>,
    val optionsEn: List<String>,
    val correctIndex: Int,
    val explanationHi: String,
    val explanationEn: String
)

data class ChapterContent(
    val id: String,
    val subjectId: SubjectId,
    val classLevel: ClassLevel,
    val numberLabel: String,
    val title: BilingualText,
    val overview: BilingualText,
    val keyFormulasOrPoints: BilingualText,
    val solvedSample: BilingualText,
    val boardTip: BilingualText,
    val mathSections: MathTenSections? = null,
    val mcqs: List<McqQuestion> = emptyList(),
    val isCustom: Boolean = false
)
