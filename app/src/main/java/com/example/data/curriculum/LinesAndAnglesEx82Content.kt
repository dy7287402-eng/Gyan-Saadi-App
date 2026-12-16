package com.example.data.curriculum

import com.example.data.model.BilingualText
import com.example.data.model.ClassLevel
import com.example.data.model.McqQuestion
import com.example.data.model.SubjectId

/**
 * Complete bilingual content for Class 9 Mathematics:
 * Lines and Angles (रेखाएँ और कोण) including full Bihar Board / K.C. Sinha Exercise 8.2 (अभ्यास 8.2).
 */
object LinesAndAnglesEx82Content {

    val intro = BilingualText(
        hi = "कक्षा 9 – गणित | अध्याय 6 / 8 – रेखाएँ और कोण (Lines and Angles)\n" +
            "अभ्यास 8.2 – संपूर्ण प्रश्न एवं हल (माध्यम: हिंदी)\n\n" +
            "इस अध्याय में समान्तर रेखाओं, तिर्यक रेखा (Transversal), रैखिक युग्म, शीर्षाभिमुख कोण, संगत कोण, एकांतर अन्तः व बाह्य कोण, एक ही पार्श्व के अन्तःकोण तथा लम्ब रेखाओं से संबंधित सभी अतिलघु, लघु और दीर्घ उत्तरीय प्रश्नों व प्रमेयों का संपूर्ण हल शामिल है।",
        en = "Class 9 Mathematics | Chapter 6 / 8 – Lines and Angles (including complete Exercise 8.2).\n\n" +
            "Covers linear pairs, vertically opposite angles, corresponding angles, alternate interior/exterior angles, co-interior angles, and formal geometric proofs for parallel and perpendicular lines."
    )

    val definitions = BilingualText(
        hi = "• पूरक कोण (Complementary): दो कोण जिनका योग 90° हो।\n" +
            "• सम्पूरक कोण (Supplementary): दो कोण जिनका योग 180° हो।\n" +
            "• रैखिक युग्म (Linear Pair): एक ही रेखा पर बने दो आसन्न कोण, जिनका योग 180° होता है।\n" +
            "• शीर्षाभिमुख कोण (Vertically Opposite): दो प्रतिच्छेदी रेखाओं से बने आमने-सामने के बराबर कोण।\n" +
            "• एकांतर अन्तःकोण व संगत कोण: दो समान्तर रेखाओं को तिर्यक रेखा काटने पर क्रमशः बराबर होते हैं।\n" +
            "• एक ही पार्श्व के अन्तःकोण (Co-interior): दो समान्तर रेखाओं के बीच तिर्यक रेखा के एक ही ओर बने कोण, जिनका योग 180° होता है।\n\n" +
            "भाग 2 – रिक्त स्थानों की पूर्ति (अभ्यास 8.2):\n" +
            "(i) किसी रेखाखंड पर खींचे गये सभी लम्ब आपस में समान्तर होते हैं।\n" +
            "(ii) यदि कोई तिर्यक रेखा दो रेखाओं को इस प्रकार प्रतिच्छेद करे कि एकांतर कोणों का एक युग्म समान हो, तो दोनों रेखाएँ समान्तर होती हैं।\n" +
            "(iii) एक तिर्यक रेखा दो समान्तर रेखाओं को काटती है और एक युग्म एकांतर कोण x, y बनते हैं, तो x और y बराबर होंगे।",
        en = "• Complementary: Sum = 90°  |  Supplementary: Sum = 180°.\n" +
            "• Linear Pair: Adjacent angles on a straight line summing to 180°.\n" +
            "• Vertically Opposite Angles: Equal opposite angles formed by intersecting lines.\n" +
            "• Parallel Lines + Transversal: Corresponding angles are equal, alternate interior/exterior angles are equal, and co-interior angles sum to 180°.\n" +
            "• Fill in the Blanks (Ex 8.2): (i) parallel  (ii) parallel  (iii) equal."
    )

    val formulas = BilingualText(
        hi = "महत्वपूर्ण सूत्र एवं प्रमेय (अभ्यास 8.2):\n" +
            "1. एक रेखीय युग्म के कोणों का योग 180° होता है।\n" +
            "2. शीर्षाभिमुख कोण बराबर होते हैं।\n" +
            "3. दो समान्तर रेखाओं को तिर्यक रेखा काटे, तो एकांतर अन्तःकोण बराबर होते हैं।\n" +
            "4. समान्तर रेखाओं में संगत कोण बराबर होते हैं।\n" +
            "5. एक ही पार्श्व के अन्तःकोणों का योग 180° होता है।\n" +
            "6. एक ही रेखा के समान्तर दो रेखाएँ आपस में भी समान्तर होती हैं (l ∥ k, m ∥ k ⇒ l ∥ m)।\n" +
            "7. एक ही रेखा पर लम्ब दो अलग-अलग रेखाएँ समान्तर होती हैं (p ⊥ l, q ⊥ l ⇒ p ∥ q)।\n" +
            "8. त्रिभुज के तीनों अन्तःकोणों का योग = 180°।",
        en = "Key Theorems & Formulas (Ex 8.2):\n" +
            "1. Sum of angles in a linear pair = 180°.\n" +
            "2. Vertically opposite angles are equal.\n" +
            "3. Alternate interior angles formed by a transversal on parallel lines are equal.\n" +
            "4. Corresponding angles on parallel lines are equal.\n" +
            "5. Co-interior (same-side interior) angles are supplementary (sum = 180°).\n" +
            "6. Lines parallel to the same line are parallel to each other.\n" +
            "7. Distinct lines perpendicular to the same line are parallel."
    )

    val solvedExamples = BilingualText(
        hi = """अभ्यास 8.2 — भाग 1: अतिलघु उत्तरीय प्रश्न (प्रश्न 1: i से viii) एवं भाग 2 (प्रश्न 2 से 8)

भाग 1 – प्रश्न 1 (i):
यदि कोई तिर्यक रेखा दो समान्तर रेखाओं को इस प्रकार काटे कि एक ही पार्श्व के अन्तःकोणों में 2 : 7 का अनुपात हो, तो बड़े कोण का मान अंशों में क्या होगा?
हल: माना दोनों कोण 2x और 7x हैं। एक ही पार्श्व के अन्तःकोणों का योग 180° होता है।
2x + 7x = 180° ⇒ 9x = 180° ⇒ x = 20°।
बड़ा कोण = 7x = 7 × 20° = 140°। (उत्तर: 140°)

(ii) दो समान्तर रेखाओं को यदि एक तिर्यक रेखा प्रतिच्छेद करे, तो एकांतर कोणों में कौन-सा संबंध होगा?
हल: एकांतर अन्तःकोण बराबर होते हैं (∠1 = ∠2)।

(iii) यदि दो सरल रेखाओं में प्रत्येक किसी तीसरी सरल रेखा के समान्तर हो, तो उनके बीच आपस में कौन-सा संबंध होता है?
हल: माना दो रेखाएँ l और m किसी तीसरी रेखा के समान्तर हैं, अतः l ∥ m। (दोनों रेखाएँ आपस में समान्तर होंगी।)

(iv) किसी रेखाखंड पर खींचे गए सभी लम्ब आपस में कितने अंश के कोण पर झुके होते हैं?
हल: एक ही रेखा पर खींचे गए सभी लम्ब समान्तर होते हैं, अतः दिशा के अनुसार उनके बीच का कोण 0° या 180° होता है।

(v) यदि l कोई रेखा हो और P ऐसा बिन्दु हो जो l पर स्थित न हो, तो P से होती हुई l के समान्तर कितनी रेखाएँ खींची जा सकती हैं?
हल: यूक्लिड के समान्तर रेखा अभिगृहीत के अनुसार केवल एक रेखा खींची जा सकती है।

(vi) यदि कोई तिर्यक रेखा दो रेखाओं को प्रतिच्छेद करे, तो उन दोनों रेखाओं के समान्तर होने की किन्हीं दो शर्तों को लिखें।
हल: (1) एकांतर अन्तःकोणों का एक युग्म बराबर हो। (2) संगत कोणों का एक युग्म बराबर हो।

(vii) यदि कोई तिर्यक रेखा दो रेखाओं l और m को इस प्रकार काटे कि संगत कोण समान हों, तो l और m में क्या संबंध है?
हल: संगत कोण बराबर होने पर l ∥ m (l और m समान्तर रेखाएँ हैं)।

(viii) यदि किन्हीं दो कोणों की भुजाएँ समान्तर हों, तो उन दोनों कोणों के बीच क्या संबंध है?
हल: दोनों कोण बराबर हो सकते हैं या दोनों का योग 180° (सम्पूरक) हो सकता है।

────────────────────────
भाग 2 – प्रश्न 2:
AB तथा CD दो समान्तर रेखाओं के बीच P कोई बिन्दु है। यदि ∠ABP = 30°, ∠CDP = 45° तो ∠DPB का मान बतायें।
हल: AB ∥ CD; P से होकर AB और CD के समान्तर रेखा खींचने पर एकांतर अन्तःकोणों से ∠ABP = 30° और ∠CDP = 45° के बराबर भाग बनते हैं।
अतः ∠DPB = ∠ABP + ∠CDP = 30° + 45° = 75°। (उत्तर: ∠DPB = 75°)

प्रश्न 3:
नोट: उपलब्ध पुस्तक की तस्वीरों में प्रश्न संख्या 3 का पूरा प्रश्न दिखाई नहीं दे रहा है। इसलिए उसका प्रश्न या उत्तर अनुमान से नहीं जोड़ा गया है।

प्रश्न 4:
नीचे की आकृति में यदि AB ∥ DE, ∠ABC = 100°, ∠CDE = 120° हो तो ∠BCD का मान निकालें।
हल: C से होकर AB और DE के समान्तर रेखा PCQ खींचते हैं।
AB ∥ PCQ ⇒ ∠BCP = 180° − 100° = 80°।
PCQ ∥ DE ⇒ ∠PCD = 180° − 120° = 60°।
अब ∠BCD = 120° − 80° = 40°। (उत्तर: ∠BCD = 40°)

प्रश्न 5:
नीचे की आकृति में यदि ∠1 = 130° और ∠6 = 60° तो क्या AB ∥ CD है?
हल: शीर्षाभिमुख कोणों से ∠3 = ∠1 = 130°।
अतः ∠3 + ∠6 = 130° + 60° = 190° ≠ 180°।
चूँकि एक ही पार्श्व के अन्तःकोणों का योग 180° नहीं है, अतः नहीं, AB ∦ CD है।

प्रश्न 6:
m ∥ n तथा ∠2 : ∠3 = 2 : 3 है, तो कोण 1 से 8 ज्ञात करें।
हल: माना ∠2 = 2x, ∠3 = 3x। रैखिक युग्म से 2x + 3x = 180° ⇒ 5x = 180° ⇒ x = 36°।
∠2 = 72°, ∠3 = 108°।
शीर्षाभिमुख कोण: ∠1 = ∠3 = 108°, ∠4 = ∠2 = 72°।
संगत कोण: ∠5 = ∠1 = 108°, ∠6 = ∠2 = 72°, ∠7 = ∠3 = 108°, ∠8 = ∠4 = 72°।

प्रश्न 7: प्रत्येक चित्र में x, y के मान ज्ञात करें (AB ∥ CD):
(i) दिया कोण = 65° ⇒ शीर्षाभिमुख से x = 65°; अन्तःकोण: x + y = 180° ⇒ y = 115°।
(ii) दिया कोण = 105° ⇒ एकांतर अन्तःकोण x = 105°; रैखिक युग्म: 105° + y = 180° ⇒ y = 75°।
(iii) दिया कोण = 55° ⇒ रैखिक युग्म: y + 55° = 180° ⇒ y = 125°; एकांतर अन्तःकोण x = y = 125°।
(iv) दिया कोण = 85° ⇒ रैखिक युग्म: x + 85° = 180° ⇒ x = 95°; एकांतर बाह्य कोण y = 85°।

प्रश्न 8: समान्तर रेखा युग्म लिखें:
(i) l, m, n तथा तिर्यक रेखा p में केवल 60° ज्ञात है और अन्य x, y हैं; अतिरिक्त संबंध बिना निश्चित युग्म नहीं बताया जा सकता।
(ii) एक कोण 100° तथा अन्य x, y हैं; कोणों की समानता या सम्पूरकता की अतिरिक्त जानकारी आवश्यक है।
(iii) ∠A = 115°, ∠B = 65°, ∠C = 115°, ∠D = 65°।
∠A + ∠D = 115° + 65° = 180° ⇒ AB ∥ DC।
∠B + ∠C = 65° + 115° = 180° ⇒ AD ∥ BC। (उत्तर: AB ∥ DC तथा AD ∥ BC)""",
        en = "Summary of Ex 8.2 (Part 1 & Part 2, Q1–Q8):\n" +
            "• Q1(i): Co-interior ratio 2:7 -> 2x + 7x = 180° -> x = 20°, larger angle = 140°.\n" +
            "• Q1(ii–viii): Alternate interior angles equal; lines parallel to same line are parallel; perpendiculars make 0° or 180°; unique parallel through external point; parallel conditions.\n" +
            "• Q2: ∠DPB = 30° + 45° = 75°.  • Q3: Question image incomplete in source.\n" +
            "• Q4: ∠BCD = 40°.  • Q5: 130° + 60° = 190° ≠ 180°, so AB ∦ CD.\n" +
            "• Q6: ∠1,∠3,∠5,∠7 = 108° and ∠2,∠4,∠6,∠8 = 72°.\n" +
            "• Q7: (i) 65°, 115°  (ii) 105°, 75°  (iii) 125°, 125°  (iv) 95°, 85°.\n" +
            "• Q8(iii): ∠A + ∠D = 180° ⇒ AB ∥ DC; ∠B + ∠C = 180° ⇒ AD ∥ BC."
    )

    val stepByStepSolutions = BilingualText(
        hi = """अभ्यास 8.2 — भाग 5 (प्रश्न 9–10), भाग 6 दीर्घ उत्तरीय (प्रश्न 11–18) एवं भाग 7 (प्रश्न 19–22)

भाग 5 – प्रश्न 9:
रेखाओं m तथा n का तिर्यक रेखा p है; ∠1 = 60° तथा ∠2 एक समकोण का 2/3 है। साबित करें कि m ∥ n।
हल: एक समकोण = 90° ⇒ ∠2 = (2/3) × 90° = 60°।
अतः ∠1 = ∠2 = 60°। चूँकि एकांतर बाह्य कोण बराबर हैं, इसलिए m ∥ n। इति सिद्धम्।

प्रश्न 10:
m ∥ n और p ∥ q, यदि ∠1 = 75°, तो साबित करें कि ∠2 = ∠1 + एक समकोण का 1/3।
हल: एक समकोण का 1/3 = 90°/3 = 30°।
समान्तर रेखाओं के गुण से ∠2 + 75° = 180° ⇒ ∠2 = 180° − 75° = 105°।
दायाँ पक्ष: ∠1 + 30° = 75° + 30° = 105°।
अतः ∠2 = ∠1 + एक समकोण का 1/3 (105° = 105°)। इति सिद्धम्।

────────────────────────
भाग 6 – दीर्घ उत्तरीय प्रश्न (प्रश्न 11 से 18):

प्रश्न 11: यदि x = y और a = b तो साबित करें कि r ∥ n।
प्रमाण: संगत कोण x = y ⇒ r ∥ m ...(1)। संगत कोण a = b ⇒ m ∥ n ...(2)।
समीकरण (1) और (2) से r ∥ m तथा m ∥ n ⇒ r ∥ n। इति सिद्धम्।

प्रश्न 12: यदि p ∥ m और n ⊥ p, साबित करें कि n ⊥ m।
प्रमाण: यदि कोई रेखा दो समान्तर रेखाओं में से किसी एक पर लम्ब हो, तो वह दूसरी रेखा पर भी लम्ब होती है।
चूँकि p ∥ m और n ⊥ p, अतः n ⊥ m। इति सिद्धम्।

प्रश्न 13: दो रेखाएँ किन-किन दशाओं में समान्तर होती हैं? किसी एक को सिद्ध करें।
हल: समान्तर होने की 4 शर्तें: (1) संगत कोण बराबर, (2) एकांतर अन्तःकोण बराबर, (3) एकांतर बाह्य कोण बराबर, (4) एक ही पार्श्व के अन्तःकोणों का योग 180°।
प्रमाण: माना तिर्यक रेखा के एकांतर अन्तःकोण ∠1 = ∠2 हैं। अतः प्रमेय अनुसार दोनों रेखाएँ l ∥ m होंगी। इति सिद्धम्।

प्रश्न 14: l और m दो प्रतिच्छेदी रेखाएँ हैं तथा p ∥ l और q ∥ m हैं। साबित करें कि p तथा q भी प्रतिच्छेदी हैं।
प्रमाण (विरोधाभास विधि): माना p ∥ q। चूँकि p ∥ l, अतः q ∥ l। और q ∥ m दिया है, जिससे l ∥ m होना चाहिए। पर l और m प्रतिच्छेदी हैं। यह विरोधाभास है, अतः p और q प्रतिच्छेदी रेखाएँ हैं। इति सिद्धम्।

प्रश्न 15: यदि एक रेखा दो समान्तर रेखाओं में से किसी एक पर लम्ब हो, तो वह दूसरी पर भी लम्ब होगी।
प्रमाण: l ∥ m और p ⊥ l ⇒ p और l के बीच कोण 90°। संगत कोण बराबर होने से p और m का संगत कोण भी 90° होगा, अतः p ⊥ m। इति सिद्धम्।

प्रश्न 16: यदि AB ∥ CD तथा AD ∥ BC हों, तो सिद्ध करें कि ∠DAB = ∠DCB।
प्रमाण: AB ∥ CD और तिर्यक BC ⇒ ∠ABC + ∠DCB = 180° ...(1)।
AD ∥ BC और तिर्यक AB ⇒ ∠DAB + ∠ABC = 180° ...(2)।
(1) और (2) से ∠ABC + ∠DCB = ∠DAB + ∠ABC ⇒ ∠DAB = ∠DCB। इति सिद्धम्।

प्रश्न 17: एक तिर्यक रेखा m और n को इस प्रकार काटती है कि एक ही ओर के अन्तःकोण समान हैं (∠1 = ∠2)। क्या हमेशा m ∥ n है?
हल: नहीं, हमेशा m ∥ n नहीं होगा। m ∥ n होने के लिए ∠1 + ∠2 = 180° आवश्यक है।
∠1 = ∠2 रखने पर 2∠1 = 180° ⇒ ∠1 = ∠2 = 90°।
अतः m ∥ n तभी होगा जब तिर्यक रेखा m तथा n दोनों पर लम्ब हो।

प्रश्न 18: यदि दो रेखाएँ क्रमशः दो प्रतिच्छेदी रेखाओं पर लम्ब हों (MN ⊥ AB, PQ ⊥ CD), तो सिद्ध करें कि MN और PQ प्रतिच्छेदी होंगी।
प्रमाण: माना MN ∥ PQ। चूँकि MN ⊥ AB ⇒ PQ ⊥ AB। साथ ही PQ ⊥ CD दिया है, अतः AB ∥ CD होना चाहिए। पर AB और CD प्रतिच्छेदी हैं (विरोधाभास)। इसलिए MN और PQ परस्पर प्रतिच्छेदी हैं। इति सिद्धम्।

────────────────────────
भाग 7 – अतिरिक्त दीर्घ उत्तरीय प्रश्न (प्रश्न 19 से 22):

प्रश्न 19: AB ∥ CD और बीच में कोई बिन्दु P है। सिद्ध करें कि ∠ABP + ∠CDP = ∠DPB।
प्रमाण: P से होकर PM ∥ AB खींचें; चूँकि AB ∥ CD, अतः PM ∥ CD।
एकांतर अन्तःकोण: ∠ABP = ∠MPB ...(1) तथा ∠CDP = ∠DPM ...(2)।
(1) + (2) ⇒ ∠ABP + ∠CDP = ∠MPB + ∠DPM = ∠DPB। इति सिद्धम्।

प्रश्न 20: यदि एकांतर कोणों के समद्विभाजक समान्तर हों (PX ∥ QY), तो वे रेखाएँ समान्तर होंगी।
प्रमाण: PX और QY क्रमशः ∠1 और ∠2 के समद्विभाजक हैं। PX ∥ QY से एकांतर कोण बराबर होंगे:
∠1/2 = ∠2/2 ⇒ ∠1 = ∠2। चूँकि एकांतर अन्तःकोण बराबर हैं, अतः l ∥ m। इति सिद्धम्।

प्रश्न 21: दो समान्तर रेखाओं (l ∥ m) पर दो रेखाएँ क्रमशः लम्ब हों (p ⊥ l, q ⊥ m), तो सिद्ध करें कि p ∥ q।
प्रमाण: l ∥ m और p ⊥ l ⇒ p ⊥ m। साथ ही q ⊥ m दिया है। एक ही रेखा m पर लम्ब दो रेखाएँ आपस में समान्तर होती हैं, अतः p ∥ q। इति सिद्धम्।

प्रश्न 22: सिद्ध करें कि दिए हुए बिन्दु P से दी हुई रेखा l पर एक और केवल एक ही लम्ब खींचा जा सकता है।
प्रमाण: माना P से l पर दो अलग-अलग लम्ब PM और PN खींचे गए हैं (PM ⊥ l, PN ⊥ l)।
अतः PM ∥ PN होना चाहिए। पर दोनों एक ही बिन्दु P से गुजरती हैं, जो समान्तर रेखाओं के लिए असंभव है। अतः केवल एक ही लम्ब खींचा जा सकता है। इति सिद्धम्।""",
        en = "Complete Proofs Summary (Ex 8.2 Q9–Q22):\n" +
            "• Q9: ∠2 = 2/3 × 90° = 60° = ∠1 (alternate exterior) ⇒ m ∥ n.\n" +
            "• Q10: ∠2 = 180° − 75° = 105° = ∠1 + 30°.\n" +
            "• Q11: Corresponding angles x=y and a=b give r ∥ m and m ∥ n ⇒ r ∥ n.\n" +
            "• Q12 & Q15: A line perpendicular to one of two parallels is perpendicular to the other.\n" +
            "• Q14, Q18, Q22: Proved cleanly via contradiction.\n" +
            "• Q16: Both ∠ABC+∠DCB and ∠DAB+∠ABC equal 180°, so ∠DAB = ∠DCB.\n" +
            "• Q17: Equal co-interior angles make lines parallel only when each angle is 90°.\n" +
            "• Q19: Draw PM ∥ AB through P to sum alternate angles: ∠ABP + ∠CDP = ∠DPB.\n" +
            "• Q20: Parallel bisectors give ∠1/2 = ∠2/2 ⇒ ∠1 = ∠2 ⇒ l ∥ m.\n" +
            "• Q21: Both p and q are perpendicular to m, hence p ∥ q."
    )

    val practiceQuestions = BilingualText(
        hi = "अभ्यास प्रश्न (अभ्यास 8.2 स्वयं जाँचें):\n" +
            "1) एक ही पार्श्व के अन्तःकोणों का अनुपात 2 : 7 है तो बड़ा कोण निकालें।\n" +
            "2) AB ∥ CD, ∠ABP = 30°, ∠CDP = 45° हो तो ∠DPB ज्ञात करें।\n" +
            "3) यदि ∠1 = 130°, ∠6 = 60° हो तो जाँचें कि AB ∥ CD है या नहीं।\n" +
            "4) m ∥ n और ∠2 : ∠3 = 2 : 3 हो तो सभी आठ कोण (∠1 से ∠8) ज्ञात करें।\n" +
            "5) सिद्ध करें कि AB ∥ CD और AD ∥ BC होने पर ∠DAB = ∠DCB होता है।\n" +
            "6) सिद्ध करें कि एक बिन्दु से किसी रेखा पर केवल एक लम्ब खींचा जा सकता है।",
        en = "Practice Exercises (Ex 8.2 Self-Test):\n" +
            "1) Co-interior angles ratio 2:7 — find the larger angle.\n" +
            "2) Given AB ∥ CD, ∠ABP = 30°, ∠CDP = 45°, find ∠DPB.\n" +
            "3) Test whether AB ∥ CD if ∠1 = 130° and ∠6 = 60°.\n" +
            "4) If m ∥ n and ∠2 : ∠3 = 2 : 3, determine all 8 angles ∠1..∠8.\n" +
            "5) Prove ∠DAB = ∠DCB when AB ∥ CD and AD ∥ BC.\n" +
            "6) Prove only one perpendicular can be drawn from a point to a line."
    )

    val hints = BilingualText(
        hi = "• मध्य-बिन्दु प्रश्न (जैसे Q2, Q4, Q19): हमेशा बीच के बिन्दु P या C से एक सहायक समान्तर रेखा खींचें।\n" +
            "• अनन्यता/प्रतिच्छेदन सिद्ध करने (Q14, Q18, Q22): विरोधाभास विधि (Proof by Contradiction) का उपयोग करें।\n" +
            "• समान्तर जाँच (Q5): शीर्षाभिमुख कोण निकालकर एक ही पार्श्व के अन्तःकोणों का योग 180° जाँचें।",
        en = "• Mid-point bends (Q2, Q4, Q19): Draw a helper line through the vertex parallel to the given parallels.\n" +
            "• Uniqueness & intersection proofs (Q14, Q18, Q22): Assume the opposite and derive a contradiction.\n" +
            "• Parallel test (Q5): Check whether the co-interior angle sum equals 180°."
    )

    val summary = BilingualText(
        hi = "अध्याय सारांश (महत्वपूर्ण सूत्र व प्रमेय):\n" +
            "1) रैखिक युग्म का योग = 180°  |  2) शीर्षाभिमुख कोण बराबर।\n" +
            "3) समान्तर रेखाओं में संगत व एकांतर कोण बराबर तथा अन्तःकोणों का योग 180°।\n" +
            "4) एक ही रेखा के समान्तर रेखाएँ परस्पर समान्तर; एक ही रेखा पर लम्ब रेखाएँ भी समान्तर।",
        en = "Summary: Linear pairs sum to 180°; vertically opposite angles are equal; for parallels, corresponding and alternate angles match while co-interior angles sum to 180°."
    )

    val answerKey = BilingualText(
        hi = "अभ्यास 8.2 संपूर्ण उत्तर कुंजी:\n" +
            "भाग 1 Q1: (i) 140°  (ii) एकांतर अन्तःकोण बराबर  (iii) समान्तर (l ∥ m)  (iv) 0° या 180°  (v) केवल एक रेखा  (vi) एकांतर/संगत कोण बराबर  (vii) l ∥ m  (viii) बराबर या सम्पूरक।\n" +
            "भाग 2 रिक्त स्थान: (i) समान्तर  (ii) समान्तर  (iii) बराबर।\n" +
            "Q2: ∠DPB = 75° | Q3: प्रश्न चित्र अपूर्ण | Q4: ∠BCD = 40° | Q5: नहीं, AB ∦ CD।\n" +
            "Q6: ∠1=∠3=∠5=∠7=108°, ∠2=∠4=∠6=∠8=72°।\n" +
            "Q7: (i) x=65°, y=115° | (ii) x=105°, y=75° | (iii) x=125°, y=125° | (iv) x=95°, y=85°।\n" +
            "Q8: (i)-(ii) अतिरिक्त शर्त आवश्यक | (iii) AB ∥ DC तथा AD ∥ BC।\n" +
            "Q9–Q16, Q18–Q22: इति सिद्धम् | Q17: नहीं; तभी जब तिर्यक रेखा दोनों पर लम्ब (90°) हो।",
        en = "Ex 8.2 Key: Q1(i) 140°; Blanks: parallel, parallel, equal; Q2: 75°; Q4: 40°; Q5: No; Q6: 108° & 72°; Q7: (65°,115°), (105°,75°), (125°,125°), (95°,85°); Q8(iii): AB∥DC, AD∥BC; Q17: Only at 90°."
    )

    val extraMcqs: List<McqQuestion> = listOf(
        McqQuestion(
            id = "c9_math_06_q2",
            subjectId = SubjectId.MATH,
            classLevel = ClassLevel.CLASS_9,
            chapterTitle = "अध्याय 8 (अभ्यास 8.2) रेखाएँ और कोण",
            questionHi = "यदि दो समान्तर रेखाओं को तिर्यक रेखा काटने पर एक ही पार्श्व के अन्तःकोण 2 : 7 के अनुपात में हों, तो बड़ा कोण होगा:",
            questionEn = "Two co-interior angles between parallel lines are in ratio 2 : 7. Find the larger angle:",
            optionsHi = listOf("40°", "120°", "140°", "160°"),
            optionsEn = listOf("40°", "120°", "140°", "160°"),
            correctIndex = 2,
            explanationHi = "2x + 7x = 180° ⇒ 9x = 180° ⇒ x = 20°, अतः बड़ा कोण = 7 × 20° = 140°।",
            explanationEn = "2x + 7x = 180° ⇒ x = 20°, so larger angle = 7 × 20° = 140°."
        ),
        McqQuestion(
            id = "c9_math_06_q3",
            subjectId = SubjectId.MATH,
            classLevel = ClassLevel.CLASS_9,
            chapterTitle = "अध्याय 8 (अभ्यास 8.2) रेखाएँ और कोण",
            questionHi = "AB ∥ CD के बीच स्थित बिन्दु P के लिए यदि ∠ABP = 30° और ∠CDP = 45° हो, तो ∠DPB का मान है:",
            questionEn = "If P lies between AB ∥ CD with ∠ABP = 30° and ∠CDP = 45°, find ∠DPB:",
            optionsHi = listOf("15°", "60°", "75°", "105°"),
            optionsEn = listOf("15°", "60°", "75°", "105°"),
            correctIndex = 2,
            explanationHi = "अभ्यास 8.2 प्रमेय (प्रश्न 2 व 19) से ∠DPB = ∠ABP + ∠CDP = 30° + 45° = 75°।",
            explanationEn = "By Exercise 8.2 theorem, ∠DPB = 30° + 45° = 75°."
        ),
        McqQuestion(
            id = "c9_math_06_q4",
            subjectId = SubjectId.MATH,
            classLevel = ClassLevel.CLASS_9,
            chapterTitle = "अध्याय 8 (अभ्यास 8.2) रेखाएँ और कोण",
            questionHi = "यदि m ∥ n और रैखिक युग्म ∠2 : ∠3 = 2 : 3 हो, तो ∠1 का मान क्या होगा?",
            questionEn = "If m ∥ n and linear pair ∠2 : ∠3 = 2 : 3, find ∠1 (vertically opposite to ∠3):",
            optionsHi = listOf("36°", "72°", "108°", "144°"),
            optionsEn = listOf("36°", "72°", "108°", "144°"),
            correctIndex = 2,
            explanationHi = "2x + 3x = 180° ⇒ x = 36° ⇒ ∠3 = 108°, अतः शीर्षाभिमुख ∠1 = 108°।",
            explanationEn = "5x = 180° ⇒ x = 36° ⇒ ∠3 = 108°, hence vertically opposite ∠1 = 108°."
        ),
        McqQuestion(
            id = "c9_math_06_q5",
            subjectId = SubjectId.MATH,
            classLevel = ClassLevel.CLASS_9,
            chapterTitle = "अध्याय 8 (अभ्यास 8.2) रेखाएँ और कोण",
            questionHi = "यदि तिर्यक रेखा दो रेखाओं को काटे और एक ही ओर के समान अन्तःकोणों पर दोनों रेखाएँ समान्तर हों, तो प्रत्येक कोण होगा:",
            questionEn = "If a transversal makes equal co-interior angles and the lines are parallel, each angle equals:",
            optionsHi = listOf("45°", "60°", "90°", "180°"),
            optionsEn = listOf("45°", "60°", "90°", "180°"),
            correctIndex = 2,
            explanationHi = "∠1 = ∠2 तथा ∠1 + ∠2 = 180° ⇒ 2∠1 = 180° ⇒ ∠1 = 90°।",
            explanationEn = "∠1 = ∠2 and ∠1 + ∠2 = 180° implies each angle is 90°."
        )
    )
}
