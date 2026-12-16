package com.example.data.curriculum

import com.example.data.model.BilingualText
import com.example.data.model.ChapterContent
import com.example.data.model.ClassLevel
import com.example.data.model.MathTenSections
import com.example.data.model.McqQuestion
import com.example.data.model.SubjectId

object Class10Curriculum {

    private fun ch10(
        id: String,
        subject: SubjectId,
        num: String,
        titleHi: String,
        titleEn: String,
        overHi: String,
        overEn: String,
        ptsHi: String,
        ptsEn: String,
        solHi: String,
        solEn: String,
        tipHi: String,
        tipEn: String,
        mcqQHi: String,
        mcqQEn: String,
        optsHi: List<String>,
        optsEn: List<String>,
        correct: Int,
        expHi: String,
        expEn: String,
        withMathSections: Boolean = false
    ): ChapterContent {
        val ten = if (withMathSections) {
            MathTenSections(
                introduction = BilingualText(overHi, overEn),
                definitions = BilingualText(
                    "मुख्य परिभाषाएँ व प्रमेय इस अध्याय के बोर्ड प्रश्नों का आधार हैं।",
                    "Core definitions and theorems form the backbone of BSEB Matric questions."
                ),
                formulas = BilingualText(ptsHi, ptsEn),
                solvedExamples = BilingualText(solHi, solEn),
                stepByStepSolutions = BilingualText(
                    "चरण 1: दिए गए मान लिखें।\nचरण 2: उपयुक्त सूत्र लागू करें।\nचरण 3: इकाई सहित अंतिम उत्तर जाँचें।",
                    "Step 1: List given quantities.\nStep 2: Apply formula.\nStep 3: Verify units and final answer."
                ),
                practiceQuestions = BilingualText(
                    "1) पिछले 5 वर्षों के BSEB बोर्ड प्रश्न हल करें।\n2) 2-अंक व 5-अंक के दीर्घ उत्तरीय प्रश्नों का अभ्यास करें।",
                    "1) Solve last 5 years BSEB board questions.\n2) Practice 2-mark and 5-mark subjective problems."
                ),
                mcqPreview = BilingualText(
                    "प्रश्न: $mcqQHi\nविकल्प: ${optsHi.joinToString(" | ")}",
                    "Q: $mcqQEn\nOptions: ${optsEn.joinToString(" | ")}"
                ),
                hints = BilingualText(tipHi, tipEn),
                summary = BilingualText(
                    "बोर्ड परीक्षा (2027–2031) हेतु सभी मुख्य सूत्र और प्रमेय कंठस्थ करें।",
                    "Memorize key formulas and theorems for Matric Board Exams (2027–2031)."
                ),
                answerKey = BilingualText(
                    "सही विकल्प: ${optsHi[correct]} — $expHi",
                    "Correct Answer: ${optsEn[correct]} — $expEn"
                )
            )
        } else null

        return ChapterContent(
            id = id,
            subjectId = subject,
            classLevel = ClassLevel.CLASS_10,
            numberLabel = num,
            title = BilingualText(titleHi, titleEn),
            overview = BilingualText(overHi, overEn),
            keyFormulasOrPoints = BilingualText(ptsHi, ptsEn),
            solvedSample = BilingualText(solHi, solEn),
            boardTip = BilingualText(tipHi, tipEn),
            mathSections = ten,
            mcqs = listOf(
                McqQuestion(
                    id = "${id}_q1",
                    subjectId = subject,
                    classLevel = ClassLevel.CLASS_10,
                    chapterTitle = "$num $titleHi",
                    questionHi = mcqQHi,
                    questionEn = mcqQEn,
                    optionsHi = optsHi,
                    optionsEn = optsEn,
                    correctIndex = correct,
                    explanationHi = expHi,
                    explanationEn = expEn
                )
            )
        )
    }

    val chapters: List<ChapterContent> = listOf(
        // Math Class 10
        ch10(
            "c10_math_01", SubjectId.MATH, "अध्याय 1",
            "वास्तविक संख्याएँ", "Real Numbers",
            "यूक्लिड विभाजन प्रमेयिका, अंकगणित की आधारभूत प्रमेय (HCF × LCM = a × b) तथा अपरिमेयता सिद्ध करना।",
            "Euclid's division lemma, Fundamental Theorem of Arithmetic (HCF × LCM = a × b), and irrational proofs.",
            "a = bq + r (0 ≤ r < b)\nHCF(a,b) × LCM(a,b) = a × b\nशांत दशमलव: हर के अभाज्य गुणनखंड 2ⁿ × 5ᵐ रूप के हों।",
            "a = bq + r (0 ≤ r < b)\nHCF × LCM = Product of numbers\nTerminating decimal iff denominator = 2ⁿ·5ᵐ.",
            "उदाहरण: यदि HCF(306, 657) = 9, तो LCM = (306 × 657) / 9 = 22338।",
            "Example: Given HCF(306, 657) = 9, LCM = (306 × 657)/9 = 22338.",
            "मैट्रिक टिप: √2, √3 या 3+2√5 को अपरिमेय सिद्ध करने का प्रश्न लगभग हर वर्ष आता है।",
            "Matric Tip: Proving √2 or √5 irrational is a high-frequency 2/3-mark board question.",
            "दो संख्याओं 12 और 18 का HCF × LCM क्या होगा?", "What is HCF × LCM of 12 and 18?",
            listOf("36", "72", "216", "108"), listOf("36", "72", "216", "108"), 2,
            "HCF × LCM = 12 × 18 = 216।", "Product = 12 × 18 = 216.",
            withMathSections = true
        ),
        ch10(
            "c10_math_02", SubjectId.MATH, "अध्याय 4",
            "द्विघात समीकरण", "Quadratic Equations",
            "ax² + bx + c = 0 (a ≠ 0) के मूल गुणनखंड व श्रीधराचार्य (द्विघाती) सूत्र द्वारा ज्ञात करना।",
            "Solving ax² + bx + c = 0 via factorization and quadratic formula; nature of roots via discriminant.",
            "विविक्तकर D = b² - 4ac\nx = [-b ± √(b² - 4ac)] / 2a\nD > 0: दो वास्तविक भिन्न मूल, D = 0: समान मूल",
            "Discriminant D = b² - 4ac\nx = [-b ± √D] / 2a\nD > 0: distinct real roots; D = 0: equal roots.",
            "उदाहरण: x² - 5x + 6 = 0 => (x-2)(x-3) = 0 => x = 2, 3।",
            "Example: x² - 5x + 6 = 0 => (x-2)(x-3) = 0 => x = 2, 3.",
            "मैट्रिक टिप: मूलों के समान होने पर हमेशा b² - 4ac = 0 लागू करें।",
            "Matric Tip: Set b² - 4ac = 0 whenever roots are given as real and equal.",
            "द्विघात समीकरण x² - 4x + 4 = 0 के मूलों की प्रकृति कैसी होगी?", "Nature of roots of x² - 4x + 4 = 0:",
            listOf("वास्तविक और भिन्न", "वास्तविक और समान", "कोई वास्तविक मूल नहीं", "अपरिमेय"),
            listOf("Real & distinct", "Real & equal", "No real roots", "Irrational"), 1,
            "D = (-4)² - 4(1)(4) = 16 - 16 = 0, अतः मूल वास्तविक और समान हैं।",
            "D = 16 - 16 = 0, so roots are real and equal.",
            withMathSections = true
        ),
        ch10(
            "c10_math_03", SubjectId.MATH, "अध्याय 5",
            "समांतर श्रेढ़ियाँ (AP)", "Arithmetic Progressions",
            "प्रथम पद a व सार्व अंतर d वाली समांतर श्रेढ़ी का nवाँ पद तथा n पदों का योगफल।",
            "Arithmetic Progression with first term a, common difference d, nth term, and sum of n terms.",
            "aₙ = a + (n - 1)d\nSₙ = (n/2)[2a + (n - 1)d] = (n/2)(a + l)",
            "aₙ = a + (n - 1)d\nSₙ = (n/2)[2a + (n - 1)d] = (n/2)(a + l)",
            "उदाहरण: AP 2, 7, 12, ... का 10वाँ पद = 2 + (10 - 1)×5 = 47।",
            "Example: 10th term of AP 2, 7, 12, ... is 2 + 9×5 = 47.",
            "मैट्रिक टिप: सार्व अंतर d = a₂ - a₁ धनात्मक, ऋणात्मक या शून्य हो सकता है।",
            "Matric Tip: Common difference d can be positive, negative, or zero.",
            "AP 4, 10, 16, 22, ... का सार्व अंतर (d) क्या है?", "Common difference d of AP 4, 10, 16, 22, ...:",
            listOf("4", "6", "8", "-6"), listOf("4", "6", "8", "-6"), 1,
            "d = 10 - 4 = 6।", "d = 10 - 4 = 6.",
            withMathSections = true
        ),
        ch10(
            "c10_math_04", SubjectId.MATH, "अध्याय 8",
            "त्रिकोणमिति का परिचय", "Introduction to Trigonometry",
            "समकोण त्रिभुज की भुजाओं के अनुपात (sin, cos, tan, cosec, sec, cot) और त्रिकोणमितीय सर्वसमिकाएँ।",
            "Trigonometric ratios of acute angles in a right triangle and fundamental identities.",
            "sin²θ + cos²θ = 1\n1 + tan²θ = sec²θ\n1 + cot²θ = cosec²θ\nsin(90°-θ) = cosθ",
            "sin²θ + cos²θ = 1\n1 + tan²θ = sec²θ\n1 + cot²θ = cosec²θ\nsin(90°-θ) = cosθ",
            "उदाहरण: यदि sinA = 3/5 तो cosA = √(1 - 9/25) = 4/5 और tanA = 3/4।",
            "Example: If sinA = 3/5, then cosA = 4/5 and tanA = 3/4.",
            "मैट्रिक टिप: 0°, 30°, 45°, 60°, 90° मान तालिका से सीधे 10+ अंक के MCQ आते हैं।",
            "Matric Tip: Standard angle table values directly fetch 10+ MCQ marks in BSEB.",
            "tan 45° + cot 45° का मान कितना होता है?", "Value of tan 45° + cot 45°:",
            listOf("0", "1", "2", "√2"), listOf("0", "1", "2", "√2"), 2,
            "tan 45° = 1 तथा cot 45° = 1, अतः 1 + 1 = 2।", "1 + 1 = 2.",
            withMathSections = true
        ),
        ch10(
            "c10_math_05", SubjectId.MATH, "अध्याय 7",
            "निर्देशांक ज्यामिति (दूरी व विभाजन)", "Coordinate Geometry (Distance & Section)",
            "दो बिंदुओं के बीच की दूरी सूत्र, विभाजन सूत्र, मध्य-बिंदु और त्रिभुज का क्षेत्रफल।",
            "Distance formula, Section formula, Midpoint, and Area of triangle on Cartesian plane.",
            "दूरी d = √[(x₂ - x₁)² + (y₂ - y₁)²]\nमध्य-बिंदु = ((x₁+x₂)/2, (y₁+y₂)/2)",
            "Distance = √[(x₂ - x₁)² + (y₂ - y₁)²]\nMidpoint = ((x₁+x₂)/2, (y₁+y₂)/2)",
            "उदाहरण: (0,0) और (3,4) के बीच की दूरी = √(3² + 4²) = 5 इकाई।",
            "Example: Distance between (0,0) and (3,4) = √(9 + 16) = 5 units.",
            "मैट्रिक टिप: तीन बिंदुओं के संरेख होने पर त्रिभुज का क्षेत्रफल 0 होता है।",
            "Matric Tip: Three points are collinear iff triangle area = 0.",
            "बिंदु (2, 3) और (6, 3) के बीच की दूरी क्या है?", "Distance between (2, 3) and (6, 3):",
            listOf("2", "4", "6", "8"), listOf("2", "4", "6", "8"), 1,
            "√[(6-2)² + (3-3)²] = √16 = 4।", "√[(6-2)² + 0] = 4."
            , withMathSections = true
        ),
        // Physics Class 10
        ch10(
            "c10_phy_01", SubjectId.PHYSICS, "अध्याय 1",
            "प्रकाश — परावर्तन तथा अपवर्तन", "Light — Reflection and Refraction",
            "समतल व गोलीय दर्पण (अवतल/उत्तल), लेंस सूत्र, अपवर्तनांक और स्नेल का नियम।",
            "Plane and spherical mirrors, mirror & lens formulas, refractive index, and Snell's law.",
            "दर्पण सूत्र: 1/f = 1/v + 1/u\nलेंस सूत्र: 1/f = 1/v - 1/u\nलेंस क्षमता P = 1/f (मीटर में) मात्रक: डायोप्टर (D)",
            "Mirror: 1/f = 1/v + 1/u\nLens: 1/f = 1/v - 1/u\nPower P = 1/f(m) in Dioptre (D)",
            "उदाहरण: 50 cm फोकस दूरी वाले उत्तल लेंस की क्षमता P = 1 / 0.5 = +2 D।",
            "Example: Convex lens of f = 50 cm = 0.5 m has power P = +2 D.",
            "मैट्रिक टिप: अवतल दर्पण का उपयोग दाढ़ी बनाने, टॉर्च और सौर भट्टी में होता है।",
            "Matric Tip: Concave mirrors are used in headlights, solar furnaces, and dentist mirrors.",
            "लेंस की क्षमता का SI मात्रक क्या है?", "SI unit of power of a lens:",
            listOf("मीटर", "डायोप्टर (D)", "वाट", "हर्ट्ज़"), listOf("Metre", "Dioptre (D)", "Watt", "Hertz"), 1,
            "लेंस की क्षमता डायोप्टर (m⁻¹) में मापी जाती है।", "Power of a lens is measured in Dioptre."
        ),
        ch10(
            "c10_phy_02", SubjectId.PHYSICS, "अध्याय 3",
            "विद्युत (Electricity)", "Electricity",
            "विद्युत धारा, विभवांतर, ओम का नियम, प्रतिरोधों का श्रेणी व समांतर संयोजन और जूल तापन।",
            "Electric current, potential difference, Ohm's law, series/parallel resistors, and Joule heating.",
            "V = I × R\nश्रेणी क्रम: R = R₁ + R₂\nसमांतर क्रम: 1/R = 1/R₁ + 1/R₂\nऊष्मा H = I²Rt, शक्ति P = V × I",
            "V = I·R\nSeries: R = R₁ + R₂\nParallel: 1/R = 1/R₁ + 1/R₂\nHeat H = I²Rt, Power P = V·I",
            "उदाहरण: 220 V पर 100 W बल्ब में धारा I = P/V = 100/220 ≈ 0.45 A।",
            "Example: Current in 100 W, 220 V bulb: I = 100/220 ≈ 0.45 A.",
            "मैट्रिक टिप: घरों के परिपथ समांतर क्रम में जोड़े जाते हैं ताकि सभी को समान 220 V मिले।",
            "Matric Tip: Domestic wiring is parallel so every appliance gets full voltage.",
            "प्रतिरोध (Resistance) का SI मात्रक क्या है?", "SI unit of electrical resistance:",
            listOf("एम्पियर", "वोल्ट", "ओम (Ω)", "कूलॉम"), listOf("Ampere", "Volt", "Ohm (Ω)", "Coulomb"), 2,
            "जॉर्ज साइमन ओम के सम्मान में मात्रक ओम (Ω) है।", "Resistance is measured in Ohms (Ω)."
        ),
        // Chemistry Class 10
        ch10(
            "c10_chem_01", SubjectId.CHEMISTRY, "अध्याय 1",
            "रासायनिक अभिक्रियाएँ एवं समीकरण", "Chemical Reactions and Equations",
            "संतुलित रासायनिक समीकरण, संयोजन, वियोजन, विस्थापन, द्विविस्थापन तथा उपचयन-अपचयन (Redox)।",
            "Balanced equations, combination, decomposition, displacement, double displacement, and redox.",
            "Zn + H₂SO₄ → ZnSO₄ + H₂↑\nCaCO₃ → CaO + CO₂ (ऊष्मीय वियोजन)\nFe + CuSO₄ → FeSO₄ + Cu",
            "Zn + H₂SO₄ → ZnSO₄ + H₂↑\nCaCO₃ → CaO + CO₂\nFe + CuSO₄ → FeSO₄ + Cu",
            "उदाहरण: श्वसन एक ऊष्माक्षेपी (Exothermic) अभिक्रिया है क्योंकि इसमें ऊर्जा मुक्त होती है।",
            "Example: Respiration is exothermic because it releases energy.",
            "मैट्रिक टिप: चिप्स के पैकेट में उपचयन (विकृतगंधिता) रोकने को नाइट्रोजन गैस भरी जाती है।",
            "Matric Tip: Nitrogen gas prevents rancidity in snack packets.",
            "अभिक्रिया Fe + CuSO₄ → FeSO₄ + Cu किस प्रकार की है?", "Type of reaction Fe + CuSO₄ → FeSO₄ + Cu:",
            listOf("संयोजन", "वियोजन", "विस्थापन", "उदासीनीकरण"),
            listOf("Combination", "Decomposition", "Displacement", "Neutralization"), 2,
            "अधिक क्रियाशील लोहा (Fe) कम क्रियाशील कॉपर (Cu) को विस्थापित करता है।",
            "More reactive Iron displaces Copper from copper sulphate."
        ),
        ch10(
            "c10_chem_02", SubjectId.CHEMISTRY, "अध्याय 2",
            "अम्ल, क्षारक एवं लवण", "Acids, Bases and Salts",
            "pH स्केल (0–14), सूचक (लिटमस, फिनॉल्फथेलीन), बेकिंग सोडा, धोने का सोडा व प्लास्टर ऑफ पेरिस।",
            "pH scale (0–14), indicators, baking soda, washing soda, bleaching powder, and Plaster of Paris.",
            "• उदासीन जल pH = 7, अम्ल < 7, क्षार > 7\n• CaSO₄·½H₂O (POP)\n• NaHCO₃ (बेकिंग सोडा)",
            "• Neutral pH = 7, Acid < 7, Base > 7\n• POP: CaSO₄·½H₂O\n• Baking soda: NaHCO₃",
            "उदाहरण: दाँतों का क्षय तब शुरू होता है जब मुँह का pH 5.5 से कम हो जाए।",
            "Example: Tooth decay starts when mouth pH drops below 5.5.",
            "मैट्रिक टिप: विरंजक चूर्ण (CaOCl₂) व POP के सूत्र हर परीक्षा में आते हैं।",
            "Matric Tip: Memorize formulas of Bleaching Powder (CaOCl₂) and POP.",
            "शुद्ध उदासीन जल का pH मान कितना होता है?", "pH value of pure neutral water:",
            listOf("0", "5", "7", "14"), listOf("0", "5", "7", "14"), 2,
            "25°C पर शुद्ध जल का pH मान ठीक 7 होता है।", "Pure water has pH = 7."
        ),
        // Biology Class 10
        ch10(
            "c10_bio_01", SubjectId.BIOLOGY, "अध्याय 1",
            "जैव प्रक्रम (Life Processes)", "Life Processes",
            "पोषण (प्रकाश संश्लेषण), श्वसन (वायवीय/अवायवीय), परिवहन (हृदय, रक्त, जाइलम) और उत्सर्जन (नेफ्रॉन)।",
            "Nutrition (photosynthesis), respiration, circulation (heart, xylem/phloem), and excretion (nephron).",
            "6CO₂ + 12H₂O → C₆H₁₂O₆ + 6O₂ + 6H₂O (क्लोरोफिल व सूर्यप्रकाश में)\nरक्त दाब सामान्य: 120/80 mmHg",
            "6CO₂ + 12H₂O → C₆H₁₂O₆ + 6O₂ + 6H₂O\nNormal BP: 120/80 mmHg",
            "उदाहरण: वृक्क की संरचनात्मक व क्रियात्मक इकाई नेफ्रॉन (वृक्काणु) है।",
            "Example: Nephron is the structural and functional unit of the kidney.",
            "मैट्रिक टिप: मानव हृदय में 4 कोष्ठक (2 आलिंद, 2 निलय) होते हैं।",
            "Matric Tip: Human heart has 4 chambers ensuring separation of oxygenated blood.",
            "पौधों में प्रकाश संश्लेषण के लिए कौन-सी गैस आवश्यक है?", "Gas required by plants for photosynthesis:",
            listOf("ऑक्सीजन", "नाइट्रोजन", "कार्बन डाइऑक्साइड (CO₂)", "हाइड्रोजन"),
            listOf("Oxygen", "Nitrogen", "Carbon Dioxide (CO₂)", "Hydrogen"), 2,
            "पौधे रंध्रों द्वारा CO₂ लेकर ग्लूकोज बनाते हैं और O₂ छोड़ते हैं।", "Plants absorb CO₂ through stomata."
        ),
        // History Class 10
        ch10(
            "c10_his_01", SubjectId.HISTORY, "अध्याय 4",
            "भारत में राष्ट्रवाद", "Nationalism in India",
            "चंपारण 1917, असहयोग आंदोलन (1920), सविनय अवज्ञा / दांडी यात्रा (1930) व भारत छोड़ो (1942)।",
            "Champaran 1917, Non-Cooperation (1920), Civil Disobedience / Dandi March (1930), Quit India (1942).",
            "• 13 अप्रैल 1919: जलियाँवाला बाग हत्याकांड\n• 12 मार्च 1930: दांडी मार्च\n• 1942: 'करो या मरो'",
            "• 13 Apr 1919: Jallianwala Bagh\n• 12 Mar 1930: Dandi March\n• 1942: Quit India",
            "उदाहरण: 1929 के लाहौर अधिवेशन (अध्यक्ष पं. नेहरू) में पूर्ण स्वराज का लक्ष्य रखा गया।",
            "Example: 1929 Lahore Congress Session adopted Purna Swaraj.",
            "मैट्रिक टिप: बिहार के प्रमुख नेताओं (डॉ. राजेंद्र प्रसाद, जे.पी., वीर कुँवर सिंह) पर विशेष ध्यान दें।",
            "Matric Tip: Study Bihar's role in the national movement thoroughly.",
            "जलियाँवाला बाग हत्याकांड किस वर्ष हुआ था?", "In which year did Jallianwala Bagh massacre occur?",
            listOf("1917", "1919", "1922", "1930"), listOf("1917", "1919", "1922", "1930"), 1,
            "13 अप्रैल 1919 को अमृतसर में जलियाँवाला बाग हत्याकांड हुआ।", "Occurred on 13 April 1919."
        ),
        // Geography Class 10
        ch10(
            "c10_geo_01", SubjectId.GEOGRAPHY, "अध्याय 1",
            "भारत: संसाधन एवं उपयोग (बिहार विशेष)", "Resources & Development (Bihar Focus)",
            "नवीकरणीय/अनवीकरणीय संसाधन, मृदा संरक्षण, बहुउद्देशीय नदी परियोजनाएँ व बिहार की खनिज-कृषि संपदा।",
            "Renewable/non-renewable resources, soil conservation, river projects, and Bihar agriculture.",
            "• 'संसाधन होते नहीं, बनते हैं' — जिम्मरमैन\n• भाखड़ा नांगल (सतलज), कोसी परियोजना (बिहार)\n• काली मिट्टी कपास के लिए सर्वोत्तम",
            "• 'Resources are not, they become' — Zimmermann\n• Black soil (Regur) ideal for cotton",
            "उदाहरण: सौर ऊर्जा और पवन ऊर्जा नवीकरणीय संसाधन हैं।",
            "Example: Solar and wind energy are renewable resources.",
            "मैट्रिक टिप: चिपको आंदोलन (सुंदरलाल बहुगुणा) व नर्मदा बचाओ आंदोलन (मेधा पाटकर) याद रखें।",
            "Matric Tip: Remember Chipko Movement and Narmada Bachao Andolan.",
            "काली मिट्टी (रेगुर) किस फसल की खेती के लिए सर्वाधिक उपयुक्त है?", "Black soil is best suited for:",
            listOf("चावल", "कपास", "चाय", "जूट"), listOf("Rice", "Cotton", "Tea", "Jute"), 1,
            "काली कपास मिट्टी नमी धारण करने में उत्तम होती है।", "Black soil retains moisture ideal for cotton."
        ),
        // Civics Class 10
        ch10(
            "c10_civ_01", SubjectId.CIVICS, "अध्याय 1",
            "लोकतंत्र में सत्ता की साझेदारी एवं संघवाद", "Power Sharing & Federalism",
            "सत्ता का क्षैतिज व ऊर्ध्वाधर वितरण, ग्राम पंचायत (73वाँ संशोधन) व बिहार में स्थानीय स्वशासन।",
            "Horizontal & vertical power sharing, Panchayati Raj (73rd Amendment), and Bihar local governance.",
            "• 73वाँ संशोधन: पंचायती राज (बिहार में महिलाओं को 50% आरक्षण)\n• संघ सूची, राज्य सूची, समवर्ती सूची",
            "• 73rd Amendment: Panchayati Raj (50% women's reservation in Bihar)\n• Union, State, Concurrent Lists",
            "उदाहरण: ग्राम कचहरी का प्रधान सरपंच तथा ग्राम पंचायत का प्रधान मुखिया होता है।",
            "Example: Mukhiya heads Gram Panchayat; Sarpanch heads Gram Kutchery in Bihar.",
            "मैट्रिक टिप: बिहार पंचायती राज अधिनियम 2006 बोर्ड का प्रमुख प्रश्न है।",
            "Matric Tip: Bihar Panchayati Raj 50% reservation for women is frequently tested.",
            "बिहार में पंचायती राज संस्थाओं में महिलाओं के लिए कितना आरक्षण है?", "Women's reservation in Bihar Panchayati Raj:",
            listOf("33%", "50%", "25%", "40%"), listOf("33%", "50%", "25%", "40%"), 1,
            "बिहार देश का पहला राज्य था जिसने पंचायतों में 50% महिला आरक्षण लागू किया।",
            "Bihar implemented 50% reservation for women in Panchayats."
        ),
        // Disaster Class 10
        ch10(
            "c10_dis_01", SubjectId.DISASTER, "अध्याय 1",
            "प्राकृतिक आपदा एवं प्रबंधन (बाढ़, सुखाड़, भूकंप)", "Natural Disasters & Management",
            "बिहार में बाढ़ व सूखा नियंत्रण, भूकंपरोधी भवन निर्माण तथा सुनामी से बचाव के उपाय।",
            "Flood & drought mitigation in Bihar, earthquake-resistant buildings, and tsunami preparedness.",
            "• सुनामी: समुद्र तल पर भूकंप से उत्पन्न विनाशकारी लहरें\n• भूकंपरोधी घर: आयताकार नक्शा व हल्की छत",
            "• Tsunami: Undersea earthquake waves\n• Quake-safe buildings: Rectangular plan, light roofs",
            "उदाहरण: सुखाड़ से बचाव के लिए वर्षा जल संचयन और सूक्ष्म सिंचाई (ड्रिप) प्रभावी हैं।",
            "Example: Rainwater harvesting and drip irrigation mitigate drought.",
            "मैट्रिक टिप: 'सुनामी' जापानी भाषा का शब्द है।",
            "Matric Tip: 'Tsunami' is a Japanese word meaning harbour wave.",
            "सुनामी किस स्थान पर आती है?", "Where does a tsunami occur?",
            listOf("स्थल पर", "समुद्र में", "आसमान में", "रेगिस्तान में"), listOf("Land", "Ocean/Sea", "Sky", "Desert"), 1,
            "सुनामी समुद्र के तल में भूकंप या ज्वालामुखी से उत्पन्न होती है।", "Tsunamis originate in oceans."
        ),
        // Hindi Class 10
        ch10(
            "c10_hin_01", SubjectId.HINDI, "गोधूलि 1",
            "श्रम विभाजन और जाति प्रथा (भीमराव अंबेडकर)", "Shram Vibhajan aur Jati Pratha",
            "डॉ. बी.आर. अंबेडकर का निबंध जो आदर्श समाज (स्वतंत्रता, समता, भ्रातृत्व) की कल्पना प्रस्तुत करता है।",
            "Essay by Dr. B.R. Ambedkar advocating an ideal society built on liberty, equality, and fraternity.",
            "• मूल भाषण: Annihilation of Caste (1936)\n• संदेश: कार्य कुशलता के लिए रुचि आधारित पेशा चुनने की स्वतंत्रता",
            "• Source: Annihilation of Caste\n• Ideal society = Liberty, Equality, Fraternity",
            "सारांश: जाति प्रथा केवल श्रम विभाजन नहीं, बल्कि श्रमिकों का अस्वाभाविक विभाजन भी है।",
            "Summary: Caste restricts individual choice and economic efficiency.",
            "मैट्रिक टिप: गोधूलि भाग-2 व वर्णिका भाग-2 के सभी पाठों के लेखक अवश्य याद करें।",
            "Matric Tip: Memorize all Godhuli Part 2 & Varnika Part 2 authors.",
            "'श्रम विभाजन और जाति प्रथा' के लेखक कौन हैं?", "Author of 'Shram Vibhajan aur Jati Pratha':",
            listOf("महात्मा गांधी", "भीमराव अंबेडकर", "नलिन विलोचन शर्मा", "गुणाकर मुले"),
            listOf("Mahatma Gandhi", "B.R. Ambedkar", "Nalin Vilochan Sharma", "Gunakar Mule"), 1,
            "यह निबंध डॉ. भीमराव अंबेडकर द्वारा रचित है।", "Written by Dr. B.R. Ambedkar."
        ),
        // English Class 10
        ch10(
            "c10_eng_01", SubjectId.ENGLISH, "Panorama 2",
            "The Pace for Living (R.C. Hutchinson)", "The Pace for Living (R.C. Hutchinson)",
            "आधुनिक जीवन की अत्यधिक तेज़ रफ़्तार और मानसिक शांति के बीच संतुलन पर व्यंग्यात्मक निबंध।",
            "R.C. Hutchinson's essay contrasting modern fast-paced life with slow thinkers' quiet reflection.",
            "• Setting: Play seen in Dublin\n• Irony: Corn merchant complains his heart is too slow for aeroplanes at 1000 mph.",
            "• Author: R.C. Hutchinson\n• Theme: Fast vs slow thinkers in modern life.",
            "Comprehension Tip: Focus on vocabulary, synonyms, and precise 2-sentence answers.",
            "Comprehension Tip: Answer directly from text with clean tense consistency.",
            "Matric Tip: Practice Letter Writing & Unseen Passage alongside Panorama Part 2.",
            "Matric Tip: Letter writing and grammar carry 30+ marks in BSEB English.",
            "Who is the author of 'The Pace for Living'?", "Who wrote 'The Pace for Living'?",
            listOf("महादेवी वर्मा", "आर.सी. हचिंसन", "लियो टॉल्स्टॉय", "टोनी मॉरिसन"),
            listOf("Mahadevi Verma", "R.C. Hutchinson", "Leo Tolstoy", "Toni Morrison"), 1,
            "R.C. Hutchinson ने 'The Pace for Living' लिखा है।", "Written by R.C. Hutchinson."
        ),
        // Sanskrit Class 10
        ch10(
            "c10_san_01", SubjectId.SANSKRIT, "पीयूषम् 2",
            "मंगलम् एवं पाटलिपुत्रवैभवम्", "Mangalam & Pataliputravaibhavam",
            "सत्य की विजय ('सत्यमेव जयते') तथा पटना (पाटलिपुत्र) के गौरवशाली ऐतिहासिक वैभव का वर्णन।",
            "Hymn 'Satyameva Jayate' and the glorious cultural history of Patna (Pataliputra).",
            "• 'सत्यमेव जयते नानृतम्' — मुण्डकोपनिषद्\n• पाटलिपुत्र में मेगस्थनीज, फाहियान, ह्वेनसांग आए।",
            "• 'Satyameva Jayate' — Mundaka Upanishad\n• Megasthenes visited Pataliputra.",
            "अर्थ: सत्य की ही जीत होती है, असत्य की नहीं। पाटलिपुत्र गंगा तट पर स्थित प्राचीन नगर है।",
            "Meaning: Truth alone triumphs; Pataliputra flourished on the banks of Ganga.",
            "मैट्रिक टिप: संस्कृत अनुच्छेद (जैसे 'मम ग्रामः', 'अस्माकं देशः') का अभ्यास करें।",
            "Matric Tip: Practice 7-sentence Sanskrit paragraphs for subjective section.",
            "'सत्यमेव जयते' किस उपनिषद् से लिया गया है?", "From which Upanishad is 'Satyameva Jayate' taken?",
            listOf("ईशावास्य", "मुण्डकोपनिषद्", "कठोपनिषद्", "श्वेताश्वतर"),
            listOf("Ishavasya", "Mundaka Upanishad", "Katha", "Shvetashvatara"), 1,
            "यह आदर्श वाक्य मुण्डकोपनिषद् से संकलित है।", "Taken from Mundaka Upanishad."
        )
    )
}
