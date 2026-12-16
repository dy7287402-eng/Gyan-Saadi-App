package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.CurriculumRepository
import com.example.data.model.BilingualText
import com.example.data.model.ChapterContent
import com.example.ui.components.BilingualBlock
import com.example.ui.components.ScholarlyCard
import com.example.ui.theme.MonoFontFamily

@Composable
fun ChapterDetailScreen(
    chapterId: String,
    isCompleted: Boolean,
    onToggleCompleted: (ChapterContent) -> Unit,
    onSaveNote: (ChapterContent) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val chapter = CurriculumRepository.getChapterById(chapterId)
    if (chapter == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("अध्याय नहीं मिला • Chapter not found")
                Spacer(modifier = Modifier.height(12.dp))
                Button(onClick = onBack) { Text("वापस जाएँ • Back") }
            }
        }
        return
    }

    var selectedMathTab by remember { mutableIntStateOf(0) }
    val lockedQuickMcqOptions = remember(chapter.id) { mutableStateMapOf<Int, Int>() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("chapter_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to classes"
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${chapter.subjectId.titleHi} • ${chapter.numberLabel}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = chapter.title.hi,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = chapter.title.en,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Action Buttons (Complete + Save Note to Digital Library)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { onToggleCompleted(chapter) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isCompleted) MaterialTheme.colorScheme.tertiary
                            else MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("toggle_complete_button")
                    ) {
                        Icon(
                            imageVector = if (isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                            contentDescription = "Mark chapter complete",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isCompleted) "पूर्ण • Completed" else "पूर्ण चिह्नित करें")
                    }

                    OutlinedButton(
                        onClick = { onSaveNote(chapter) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("save_to_library_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.BookmarkAdd,
                            contentDescription = "Save note to library",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("लाइब्रेरी में सहेजें")
                    }
                }
            }

            // Math 10-section structured tabs + accordions (Hindi always first, English below)
            val mathSec = chapter.mathSections
            if (mathSec != null) {
                val tabs = listOf(
                    "1. परिचय • Intro" to mathSec.introduction,
                    "2. परिभाषाएँ • Definitions" to mathSec.definitions,
                    "3. सूत्र • Formulas" to mathSec.formulas,
                    "4. हल उदाहरण • Examples" to mathSec.solvedExamples,
                    "5. चरणबद्ध हल • Steps" to mathSec.stepByStepSolutions,
                    "6. अभ्यास • Practice" to mathSec.practiceQuestions,
                    "7. MCQ पूर्वावलोकन" to mathSec.mcqPreview,
                    "8. संकेत • Hints" to mathSec.hints,
                    "9. सारांश • Summary" to mathSec.summary,
                    "10. उत्तर कुंजी • Key" to mathSec.answerKey
                )

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(tabs) { idx, pair ->
                            FilterChip(
                                selected = selectedMathTab == idx,
                                onClick = { selectedMathTab = idx },
                                label = { Text(pair.first) },
                                modifier = Modifier.testTag("math_tab_$idx")
                            )
                        }
                    }
                }

                // Active Selected Section Card
                item {
                    val active = tabs[selectedMathTab]
                    ScholarlyCard(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = active.first,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            if (selectedMathTab == 2) {
                                // Monospace highlight for mathematical formulas
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = active.second.hi,
                                            style = MaterialTheme.typography.bodyLarge.copy(fontFamily = MonoFontFamily),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = active.second.en,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = MonoFontFamily),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            } else {
                                BilingualBlock(text = active.second, alwaysHindiFirst = true)
                            }
                        }
                    }
                }

                // Accordion overview of all 10 sections
                itemsIndexed(tabs) { idx, pair ->
                    ExpandableSectionCard(
                        title = pair.first,
                        content = pair.second,
                        initiallyExpanded = false
                    )
                }
            } else {
                // Non-Math Chapter Structured Bilingual Cards (Hindi first, English below)
                item {
                    ExpandableSectionCard(
                        title = "अध्याय परिचय • Chapter Overview",
                        content = chapter.overview,
                        initiallyExpanded = true
                    )
                }
                item {
                    ExpandableSectionCard(
                        title = "मुख्य बिंदु एवं सूत्र • Key Points & Formulas",
                        content = chapter.keyFormulasOrPoints,
                        initiallyExpanded = true
                    )
                }
                item {
                    ExpandableSectionCard(
                        title = "हल उदाहरण / व्याख्या • Solved Sample & Notes",
                        content = chapter.solvedSample,
                        initiallyExpanded = true
                    )
                }
                item {
                    ExpandableSectionCard(
                        title = "बिहार बोर्ड परीक्षा टिप • BSEB Exam Tip",
                        content = chapter.boardTip,
                        initiallyExpanded = true
                    )
                }
            }

            // Chapter Practice MCQs (with independent 1-tap answer locking)
            if (chapter.mcqs.isNotEmpty()) {
                itemsIndexed(chapter.mcqs, key = { _, mcq -> mcq.id }) { qIdx, quickMcq ->
                    val chosenOption = lockedQuickMcqOptions[qIdx]
                    ScholarlyCard(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "अध्याय अभ्यास प्रश्न ${qIdx + 1}/${chapter.mcqs.size} • Chapter MCQ",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = quickMcq.questionHi,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = quickMcq.questionEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            quickMcq.optionsHi.forEachIndexed { optIdx, optHi ->
                                val locked = chosenOption != null
                                val isChosen = chosenOption == optIdx
                                val isCorrect = optIdx == quickMcq.correctIndex
                                val bgColor = when {
                                    !locked -> MaterialTheme.colorScheme.surface
                                    isCorrect -> MaterialTheme.colorScheme.tertiaryContainer
                                    isChosen -> MaterialTheme.colorScheme.errorContainer
                                    else -> MaterialTheme.colorScheme.surface
                                }
                                val borderColor = when {
                                    !locked -> MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                                    isCorrect -> MaterialTheme.colorScheme.tertiary
                                    isChosen -> MaterialTheme.colorScheme.error
                                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                }

                                Surface(
                                    onClick = { if (!locked) lockedQuickMcqOptions[qIdx] = optIdx },
                                    shape = RoundedCornerShape(12.dp),
                                    color = bgColor,
                                    border = BorderStroke(1.2.dp, borderColor),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .testTag("chapter_mcq_${qIdx}_opt_$optIdx")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${'A' + optIdx}.",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(text = optHi, style = MaterialTheme.typography.bodyMedium)
                                            val optEn = quickMcq.optionsEn.getOrElse(optIdx) { "" }
                                            if (optEn != optHi) {
                                                Text(
                                                    text = optEn,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (chosenOption != null) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = "व्याख्या: ${quickMcq.explanationHi}",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = "Explanation: ${quickMcq.explanationEn}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpandableSectionCard(
    title: String,
    content: BilingualText,
    initiallyExpanded: Boolean
) {
    var expanded by remember { mutableStateOf(initiallyExpanded) }
    ScholarlyCard(
        onClick = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand"
                )
            }
            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 10.dp)) {
                    BilingualBlock(text = content, alwaysHindiFirst = true)
                }
            }
        }
    }
}
