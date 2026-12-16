package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ClassLevel
import com.example.data.model.SubjectId
import com.example.ui.components.ScholarlyCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.MonoFontFamily
import com.example.viewmodel.ExamUiState
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnlineExamScreen(
    state: ExamUiState,
    hindiFirst: Boolean,
    onUpdateConfig: (ClassLevel, SubjectId?, Int, Int) -> Unit,
    onStartExam: () -> Unit,
    onSelectOption: (Int) -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onJumpTo: (Int) -> Unit,
    onSubmitExam: () -> Unit,
    onResetSetup: () -> Unit,
    onOpenLeaderboard: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        when {
            state.isSetup -> {
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 840.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        SectionHeader(
                            titleHi = "ऑनलाइन बोर्ड परीक्षा (MCQ)",
                            titleEn = "Online Examination • Answer-Locking Mode",
                            hindiFirst = hindiFirst
                        )
                    }

                    item {
                        ScholarlyCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    "1. कक्षा चुनें • Select Class",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    ClassLevel.entries.forEach { cls ->
                                        FilterChip(
                                            selected = state.selectedClass == cls,
                                            onClick = { onUpdateConfig(cls, state.selectedSubject, state.selectedExamYear, state.selectedCount) },
                                            label = { Text(cls.labelHi) },
                                            modifier = Modifier.testTag("exam_class_${cls.number}")
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    "2. लक्ष्य परीक्षा वर्ष • Target Board Year",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    (2027..2031).forEach { yr ->
                                        FilterChip(
                                            selected = state.selectedExamYear == yr,
                                            onClick = { onUpdateConfig(state.selectedClass, state.selectedSubject, yr, state.selectedCount) },
                                            label = { Text("$yr") }
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    "3. प्रश्नों की संख्या • Question Count",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(15, 30, 50, 100).forEach { count ->
                                        FilterChip(
                                            selected = state.selectedCount == count,
                                            onClick = { onUpdateConfig(state.selectedClass, state.selectedSubject, state.selectedExamYear, count) },
                                            label = { Text("$count प्रश्न • $count Min") },
                                            modifier = Modifier.testTag("exam_count_$count")
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    "4. विषय चुनें • Select Subject",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilterChip(
                                        selected = state.selectedSubject == null,
                                        onClick = { onUpdateConfig(state.selectedClass, null, state.selectedExamYear, state.selectedCount) },
                                        label = { Text("सभी विषय • All Subjects") }
                                    )
                                    SubjectId.entries.forEach { subj ->
                                        FilterChip(
                                            selected = state.selectedSubject == subj,
                                            onClick = { onUpdateConfig(state.selectedClass, subj, state.selectedExamYear, state.selectedCount) },
                                            label = { Text("${subj.titleHi} (${subj.titleEn})") }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        ScholarlyCard(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = "Answer lock rule",
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        "नियम: एक बार उत्तर चुनने पर वह लॉक हो जाएगा।",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        "Rule: Selecting an option locks the answer immediately & shows explanation.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Button(
                            onClick = onStartExam,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onSecondary
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("start_exam_button")
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = "Start Exam")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "परीक्षा शुरू करें • Start ${state.selectedCount}-MCQ Test",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            state.isFinished -> {
                val pctStr = String.format(Locale.US, "%.1f%%", state.percentage)
                val points = state.correctCount * 5
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        ScholarlyCard(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.EmojiEvents,
                                    contentDescription = "Exam completed",
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(54.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "परीक्षा पूर्ण! • Exam Submitted",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "${state.correctCount} / ${state.questions.size} ($pctStr)",
                                    style = MaterialTheme.typography.displaySmall.copy(fontFamily = MonoFontFamily),
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "+$points अंक लीडरबोर्ड में जोड़े गए • +$points pts added to Leaderboard",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.tertiary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(18.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = onOpenLeaderboard,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                    ) {
                                        Text("लीडरबोर्ड देखें")
                                    }
                                    Button(
                                        onClick = onResetSetup,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("new_exam_button")
                                    ) {
                                        Text("नया टेस्ट • New Test")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                val question = state.questions.getOrNull(state.currentIndex)
                val lockedChoice = state.lockedAnswers[state.currentIndex]
                val mins = state.secondsRemaining / 60
                val secs = state.secondsRemaining % 60
                val timerText = String.format(Locale.US, "%02d:%02d", mins, secs)
                val urgent = state.secondsRemaining < 60

                Column(
                    modifier = Modifier
                        .widthIn(max = 840.dp)
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    // Top Timer & Progress Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "प्रश्न ${state.currentIndex + 1} / ${state.questions.size}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (urgent) MaterialTheme.colorScheme.errorContainer
                            else MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Timer,
                                    contentDescription = "Timer",
                                    tint = if (urgent) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = timerText,
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                                    fontWeight = FontWeight.Bold,
                                    color = if (urgent) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { state.lockedAnswers.size.toFloat() / state.questions.size.coerceAtLeast(1) },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Question Palette Strip
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        itemsIndexed(state.questions) { idx, q ->
                            val ans = state.lockedAnswers[idx]
                            val isCurrent = idx == state.currentIndex
                            val pillColor = when {
                                isCurrent -> MaterialTheme.colorScheme.secondary
                                ans == null -> MaterialTheme.colorScheme.surfaceVariant
                                ans == q.correctIndex -> MaterialTheme.colorScheme.tertiaryContainer
                                else -> MaterialTheme.colorScheme.errorContainer
                            }
                            Surface(
                                onClick = { onJumpTo(idx) },
                                shape = CircleShape,
                                color = pillColor,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${idx + 1}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isCurrent) MaterialTheme.colorScheme.onSecondary
                                        else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (question != null) {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item {
                                ScholarlyCard(modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(
                                            text = "${question.subjectId.titleHi} • ${question.chapterTitle}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.secondary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = question.questionHi,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = question.questionEn,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            itemsIndexed(question.optionsHi) { optIdx, optHi ->
                                val isLocked = lockedChoice != null
                                val isSelected = lockedChoice == optIdx
                                val isCorrect = optIdx == question.correctIndex

                                val bg = when {
                                    !isLocked -> MaterialTheme.colorScheme.surface
                                    isCorrect -> MaterialTheme.colorScheme.tertiaryContainer
                                    isSelected -> MaterialTheme.colorScheme.errorContainer
                                    else -> MaterialTheme.colorScheme.surface
                                }
                                val border = when {
                                    !isLocked -> MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
                                    isCorrect -> MaterialTheme.colorScheme.tertiary
                                    isSelected -> MaterialTheme.colorScheme.error
                                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                }

                                Surface(
                                    onClick = { onSelectOption(optIdx) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = bg,
                                    border = BorderStroke(1.5.dp, border),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("exam_option_$optIdx")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = "${'A' + optIdx}",
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(text = optHi, style = MaterialTheme.typography.bodyLarge)
                                            val optEn = question.optionsEn.getOrElse(optIdx) { "" }
                                            if (optEn != optHi) {
                                                Text(
                                                    text = optEn,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        if (isLocked && isCorrect) {
                                            Icon(
                                                imageVector = Icons.Filled.CheckCircle,
                                                contentDescription = "Correct option",
                                                tint = MaterialTheme.colorScheme.tertiary
                                            )
                                        } else if (isLocked && isSelected) {
                                            Icon(
                                                imageVector = Icons.Filled.Lock,
                                                contentDescription = "Locked wrong choice",
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            }

                            if (lockedChoice != null) {
                                item {
                                    ScholarlyCard(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Text(
                                                text = "उत्तर लॉक • व्याख्या (Explanation):",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(text = question.explanationHi, style = MaterialTheme.typography.bodyMedium)
                                            Text(
                                                text = question.explanationEn,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Bottom Navigation & Submit Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onPrev,
                            enabled = state.currentIndex > 0,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text("पिछला • Prev")
                        }
                        if (state.currentIndex < state.questions.lastIndex) {
                            Button(
                                onClick = onNext,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text("अगला • Next")
                            }
                        }
                        Button(
                            onClick = onSubmitExam,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.tertiary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("submit_exam_button")
                        ) {
                            Text("जमा करें • Submit")
                        }
                    }
                }
            }
        }
    }
}
