package com.example.data.curriculum

import com.example.data.model.ChapterContent
import com.example.data.model.ClassLevel
import com.example.data.model.McqQuestion
import com.example.data.model.SubjectId

object CurriculumRepository {

    fun getChapters(classLevel: ClassLevel, subjectId: SubjectId): List<ChapterContent> {
        return when (classLevel) {
            ClassLevel.CLASS_9 -> when (subjectId) {
                SubjectId.MATH -> MathClass9Curriculum.chapters
                SubjectId.PHYSICS -> ScienceClass9Curriculum.physicsChapters
                SubjectId.CHEMISTRY -> ScienceClass9Curriculum.chemistryChapters
                SubjectId.BIOLOGY -> ScienceClass9Curriculum.biologyChapters
                SubjectId.HISTORY -> SocialAndLangClass9Curriculum.historyChapters
                SubjectId.GEOGRAPHY -> SocialAndLangClass9Curriculum.geographyChapters
                SubjectId.CIVICS -> SocialAndLangClass9Curriculum.civicsChapters
                SubjectId.DISASTER -> SocialAndLangClass9Curriculum.disasterChapters
                SubjectId.HINDI -> SocialAndLangClass9Curriculum.hindiChapters
                SubjectId.ENGLISH -> SocialAndLangClass9Curriculum.englishChapters
                SubjectId.SANSKRIT -> SocialAndLangClass9Curriculum.sanskritChapters
            }
            ClassLevel.CLASS_10 -> Class10Curriculum.chapters.filter { it.subjectId == subjectId }
        }
    }

    fun getAllChapters(classLevel: ClassLevel): List<ChapterContent> {
        return SubjectId.entries.flatMap { getChapters(classLevel, it) }
    }

    fun getChapterById(id: String): ChapterContent? {
        return (getAllChapters(ClassLevel.CLASS_9) + getAllChapters(ClassLevel.CLASS_10))
            .firstOrNull { it.id == id }
    }

    fun chapterCount(classLevel: ClassLevel, subjectId: SubjectId): Int {
        return getChapters(classLevel, subjectId).size
    }

    /**
     * Builds a rich MCQ test paper of exactly [count] (15, 30, 50, or 100) questions.
     * Prioritizes questions from the selected [subjectId] (or all subjects if null),
     * then supplements with curated BSEB practice drills so 50 and 100 MCQ papers are complete.
     */
    fun generateExamPaper(
        classLevel: ClassLevel,
        subjectId: SubjectId?,
        count: Int
    ): List<McqQuestion> {
        val baseSubjectMcqs = if (subjectId != null) {
            getChapters(classLevel, subjectId).flatMap { it.mcqs }
        } else {
            getAllChapters(classLevel).flatMap { it.mcqs }
        }

        val allClassMcqs = getAllChapters(classLevel).flatMap { it.mcqs }
        val otherClassMcqs = getAllChapters(
            if (classLevel == ClassLevel.CLASS_9) ClassLevel.CLASS_10 else ClassLevel.CLASS_9
        ).flatMap { it.mcqs }

        val supplementalDrills = buildSupplementalBsebDrills(classLevel, subjectId)

        val combined = (baseSubjectMcqs + supplementalDrills + allClassMcqs + otherClassMcqs)
            .distinctBy { it.questionEn + it.questionHi }
            .toMutableList()

        // If still under requested count (e.g. 100 MCQs on a single subject), generate deterministic math/science practice items
        var seq = 1
        while (combined.size < count) {
            combined.add(generateProceduralDrill(classLevel, subjectId ?: SubjectId.MATH, seq++))
        }

        return combined.take(count)
    }

    private fun buildSupplementalBsebDrills(
        classLevel: ClassLevel,
        subjectId: SubjectId?
    ): List<McqQuestion> {
        val list = listOf(
            McqQuestion(
                "sup_m1", SubjectId.MATH, classLevel, "BSEB Practice Set",
                "यदि x + 1/x = 2 है, तो x² + 1/x² का मान क्या होगा?",
                "If x + 1/x = 2, find x² + 1/x²:",
                listOf("2", "4", "0", "1"), listOf("2", "4", "0", "1"), 0,
                "(x + 1/x)² - 2 = 2² - 2 = 2।", "(x + 1/x)² - 2 = 4 - 2 = 2."
            ),
            McqQuestion(
                "sup_m2", SubjectId.MATH, classLevel, "BSEB Practice Set",
                "सबसे छोटी अभाज्य संख्या और सबसे छोटी भाज्य संख्या का गुणनफल क्या है?",
                "Product of smallest prime and smallest composite number:",
                listOf("2", "4", "6", "8"), listOf("2", "4", "6", "8"), 3,
                "सबसे छोटी अभाज्य = 2, सबसे छोटी भाज्य = 4; 2 × 4 = 8।",
                "Smallest prime = 2, smallest composite = 4; 2 × 4 = 8."
            ),
            McqQuestion(
                "sup_m3", SubjectId.MATH, classLevel, "BSEB Practice Set",
                "एक वृत्त की परिधि 44 cm है, तो उसकी त्रिज्या क्या होगी? (π = 22/7)",
                "Circumference of a circle is 44 cm. Find its radius:",
                listOf("3.5 cm", "7 cm", "14 cm", "21 cm"), listOf("3.5 cm", "7 cm", "14 cm", "21 cm"), 1,
                "2 × (22/7) × r = 44 => r = 7 cm।", "2πr = 44 => r = 7 cm."
            ),
            McqQuestion(
                "sup_p1", SubjectId.PHYSICS, classLevel, "BSEB Science Drill",
                "विद्युत धारा का SI मात्रक क्या है?", "SI unit of electric current:",
                listOf("वोल्ट", "एम्पियर", "ओम", "जूल"), listOf("Volt", "Ampere", "Ohm", "Joule"), 1,
                "आवेश प्रवाह की दर (धारा) को एम्पियर (A) में मापते हैं।", "Electric current is measured in Ampere (A)."
            ),
            McqQuestion(
                "sup_p2", SubjectId.PHYSICS, classLevel, "BSEB Science Drill",
                "समतल दर्पण द्वारा बना प्रतिबिंब कैसा होता है?", "Image formed by a plane mirror is:",
                listOf("वास्तविक और उल्टा", "आभासी और सीधा", "आभासी और उल्टा", "वास्तविक और छोटा"),
                listOf("Real & inverted", "Virtual & erect", "Virtual & inverted", "Real & diminished"), 1,
                "समतल दर्पण हमेशा वस्तु के बराबर, आभासी और सीधा प्रतिबिंब बनाता है।",
                "Plane mirrors always form virtual, erect, same-sized images."
            ),
            McqQuestion(
                "sup_c1", SubjectId.CHEMISTRY, classLevel, "BSEB Chemistry Drill",
                "सोने (Gold) का रासायनिक प्रतीक क्या है?", "Chemical symbol of Gold:",
                listOf("Ag", "Au", "Gd", "Go"), listOf("Ag", "Au", "Gd", "Go"), 1,
                "लैटिन नाम Aurum से सोने का प्रतीक Au है।", "Derived from Latin 'Aurum', symbol is Au."
            ),
            McqQuestion(
                "sup_c2", SubjectId.CHEMISTRY, classLevel, "BSEB Chemistry Drill",
                "नींबू के रस में कौन-सा अम्ल पाया जाता है?", "Acid present in lemon juice:",
                listOf("एसिटिक अम्ल", "सिट्रिक अम्ल", "टार्टरिक अम्ल", "लैक्टिक अम्ल"),
                listOf("Acetic acid", "Citric acid", "Tartaric acid", "Lactic acid"), 1,
                "नींबू और संतरे में सिट्रिक अम्ल पाया जाता है।", "Citrus fruits contain citric acid."
            ),
            McqQuestion(
                "sup_b1", SubjectId.BIOLOGY, classLevel, "BSEB Biology Drill",
                "मनुष्य के शरीर की सबसे बड़ी ग्रंथि कौन-सी है?", "Largest gland in the human body:",
                listOf("अग्न्याशय", "यकृत (Liver)", "पीयूष ग्रंथि", "थायरॉयड"),
                listOf("Pancreas", "Liver", "Pituitary", "Thyroid"), 1,
                "यकृत (Liver) शरीर की सबसे बड़ी ग्रंथि है जो पित्त रस बनाती है।",
                "Liver is the largest gland producing bile juice."
            ),
            McqQuestion(
                "sup_b2", SubjectId.BIOLOGY, classLevel, "BSEB Biology Drill",
                "पत्ती में गैसों का आदान-प्रदान मुख्यतः किसके द्वारा होता है?", "Gas exchange in leaves occurs through:",
                listOf("रंध्र (Stomata)", "जाइलम", "मूल रोम", "छाल"),
                listOf("Stomata", "Xylem", "Root hair", "Bark"), 0,
                "पत्तियों की सतह पर स्थित सूक्ष्म रंध्र (Stomata) श्वसन व वाष्पोत्सर्जन करते हैं।",
                "Tiny pores called stomata regulate gas exchange."
            ),
            McqQuestion(
                "sup_h1", SubjectId.HISTORY, classLevel, "BSEB History Drill",
                "पटना का प्राचीन नाम क्या था?", "Ancient name of Patna:",
                listOf("वैशाली", "पाटलिपुत्र", "राजगृह", "चंपा"),
                listOf("Vaishali", "Pataliputra", "Rajgriha", "Champa"), 1,
                "मौर्य और गुप्त काल में पटना को पाटलिपुत्र के नाम से जाना जाता था।",
                "Patna was historically renowned as Pataliputra."
            ),
            McqQuestion(
                "sup_g1", SubjectId.GEOGRAPHY, classLevel, "BSEB Geography Drill",
                "बिहार की शोक नदी किसे कहा जाता है?", "Which river is Bihar's sorrow?",
                listOf("गंगा", "कोसी", "सोन", "फल्गु"), listOf("Ganga", "Kosi", "Son", "Falgu"), 1,
                "कोसी नदी अपनी धारा बदलने और बाढ़ के लिए प्रसिद्ध है।", "River Kosi causes recurring floods."
            ),
            McqQuestion(
                "sup_civ1", SubjectId.CIVICS, classLevel, "BSEB Civics Drill",
                "भारत का संविधान कब लागू हुआ था?", "When did the Indian Constitution come into force?",
                listOf("15 अगस्त 1947", "26 नवंबर 1949", "26 जनवरी 1950", "2 अक्टूबर 1950"),
                listOf("15 Aug 1947", "26 Nov 1949", "26 Jan 1950", "2 Oct 1950"), 2,
                "26 जनवरी 1950 को भारत गणतंत्र बना और संविधान लागू हुआ।", "Enforced on 26 January 1950."
            ),
            McqQuestion(
                "sup_hi1", SubjectId.HINDI, classLevel, "BSEB Hindi Grammar",
                "'विद्या + आलय' की संधि से कौन-सा शब्द बनेगा?", "Sandhi of 'Vidya + Alaya':",
                listOf("विद्याल", "विद्यालय", "विद्यलय", "विद्यायल"),
                listOf("Vidyal", "Vidyalaya", "Vidyalay", "Vidyayal"), 1,
                "आ + आ = आ (दीर्घ स्वर संधि) से 'विद्यालय' बनता है।", "Dirgha Swara Sandhi forms Vidyalaya."
            ),
            McqQuestion(
                "sup_en1", SubjectId.ENGLISH, classLevel, "BSEB English Grammar",
                "Choose the correct passive voice: 'She writes a letter.'",
                "Choose the correct passive voice: 'She writes a letter.'",
                listOf("A letter is written by her.", "A letter was written by her.", "A letter writes her.", "She is writing a letter."),
                listOf("A letter is written by her.", "A letter was written by her.", "A letter writes her.", "She is writing a letter."),
                0,
                "Simple Present Passive = Object + is/am/are + V3 + by + Agent.",
                "Present simple passive uses 'is + past participle'."
            ),
            McqQuestion(
                "sup_sa1", SubjectId.SANSKRIT, classLevel, "BSEB Sanskrit Grammar",
                "'पठति' किस लकार (काल) का रूप है?", "'Pathati' belongs to which Lakara (tense)?",
                listOf("लङ् लकार", "लट् लकार", "लृट् लकार", "लोट् लकार"),
                listOf("Lang (Past)", "Lat (Present)", "Lrit (Future)", "Lot (Imperative)"), 1,
                "'पठति' वर्तमान काल अर्थात् लट् लकार (प्रथम पुरुष एकवचन) है।",
                "Pathati is Lat Lakara (present tense, 3rd person singular)."
            )
        )
        return if (subjectId == null) list else list.filter { it.subjectId == subjectId } + list.filter { it.subjectId != subjectId }
    }

    private fun generateProceduralDrill(
        classLevel: ClassLevel,
        subjectId: SubjectId,
        index: Int
    ): McqQuestion {
        val a = (index * 3 + 5) % 25 + 2
        val b = (index * 7 + 4) % 19 + 3
        return when (index % 4) {
            0 -> {
                val ans = a * b
                McqQuestion(
                    id = "proc_${subjectId.name}_$index",
                    subjectId = subjectId,
                    classLevel = classLevel,
                    chapterTitle = "अभ्यास सेट $index • Drill $index",
                    questionHi = "यदि आयत की लंबाई $a cm और चौड़ाई $b cm हो, तो क्षेत्रफल कितना होगा?",
                    questionEn = "If a rectangle has length $a cm and breadth $b cm, what is its area?",
                    optionsHi = listOf("${ans - 4} cm²", "$ans cm²", "${2 * (a + b)} cm²", "${ans + 6} cm²"),
                    optionsEn = listOf("${ans - 4} cm²", "$ans cm²", "${2 * (a + b)} cm²", "${ans + 6} cm²"),
                    correctIndex = 1,
                    explanationHi = "आयत का क्षेत्रफल = लंबाई × चौड़ाई = $a × $b = $ans cm²।",
                    explanationEn = "Area = l × b = $a × $b = $ans cm²."
                )
            }
            1 -> {
                val sum = a + b
                val third = 180 - sum * 2
                val safeA = (index * 5 + 30) % 70 + 20
                val safeB = (index * 3 + 40) % 50 + 20
                val ans = 180 - (safeA + safeB)
                McqQuestion(
                    id = "proc_${subjectId.name}_$index",
                    subjectId = subjectId,
                    classLevel = classLevel,
                    chapterTitle = "अभ्यास सेट $index • Drill $index",
                    questionHi = "एक त्रिभुज के दो कोण $safeA° और $safeB° हैं। तीसरा कोण क्या होगा?",
                    questionEn = "Two angles of a triangle are $safeA° and $safeB°. Find the third angle.",
                    optionsHi = listOf("${ans - 10}°", "${ans + 10}°", "$ans°", "${180 - ans}°"),
                    optionsEn = listOf("${ans - 10}°", "${ans + 10}°", "$ans°", "${180 - ans}°"),
                    correctIndex = 2,
                    explanationHi = "तीसरा कोण = 180° - ($safeA° + $safeB°) = $ans°।",
                    explanationEn = "Third angle = 180° - ($safeA° + $safeB°) = $ans°."
                )
            }
            2 -> {
                val mass = (index % 8) + 2
                val acc = (index % 5) + 2
                val force = mass * acc
                McqQuestion(
                    id = "proc_${subjectId.name}_$index",
                    subjectId = subjectId,
                    classLevel = classLevel,
                    chapterTitle = "विज्ञान अभ्यास $index • Science Drill $index",
                    questionHi = "$mass kg द्रव्यमान की वस्तु में $acc m/s² त्वरण उत्पन्न करने के लिए आवश्यक बल:",
                    questionEn = "Force required to accelerate a $mass kg mass at $acc m/s²:",
                    optionsHi = listOf("$force N", "${force + 4} N", "${mass + acc} N", "${force * 2} N"),
                    optionsEn = listOf("$force N", "${force + 4} N", "${mass + acc} N", "${force * 2} N"),
                    correctIndex = 0,
                    explanationHi = "न्यूटन के दूसरे नियम से F = m × a = $mass × $acc = $force N।",
                    explanationEn = "By Newton's 2nd law, F = m × a = $mass × $acc = $force N."
                )
            }
            else -> {
                val c = (index * 5) % 80 + 10
                val k = c + 273
                McqQuestion(
                    id = "proc_${subjectId.name}_$index",
                    subjectId = subjectId,
                    classLevel = classLevel,
                    chapterTitle = "रसायन अभ्यास $index • Chemistry Drill $index",
                    questionHi = "$c°C तापमान का केल्विन (K) पैमाने पर मान कितना होगा?",
                    questionEn = "Convert $c°C to the Kelvin scale:",
                    optionsHi = listOf("${k - 10} K", "${k + 15} K", "$k K", "${c + 100} K"),
                    optionsEn = listOf("${k - 10} K", "${k + 15} K", "$k K", "${c + 100} K"),
                    correctIndex = 2,
                    explanationHi = "K = °C + 273 = $c + 273 = $k K।",
                    explanationEn = "K = °C + 273 = $c + 273 = $k K."
                )
            }
        }
    }
}
