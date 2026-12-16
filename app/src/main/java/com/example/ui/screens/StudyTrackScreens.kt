package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.CurriculumRepository
import com.example.data.local.StudentPreferences
import com.example.data.model.ClassLevel
import com.example.data.model.SubjectId
import com.example.data.remote.ExamAttemptRemote
import com.example.data.remote.HomeworkRemote
import com.example.data.remote.LeaderboardEntryRemote
import com.example.ui.components.ScholarlyCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.MonoFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeworkScreen(
    hindiFirst: Boolean,
    homeworkList: List<HomeworkRemote>,
    onAddHomework: (title: String, subjectName: String, dueDate: String) -> Unit,
    onToggleHomework: (HomeworkRemote) -> Unit,
    onDeleteHomework: (String) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    val pendingCount = homeworkList.count { !it.completed }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .widthIn(max = 880.dp)
                .fillMaxSize()
        ) {
            item {
                SectionHeader(
                    titleHi = "दैनिक गृहकार्य एवं अभ्यास",
                    titleEn = "Daily Homework & Study Tasks ($pendingCount pending)",
                    hindiFirst = hindiFirst,
                    trailing = {
                        Button(
                            onClick = { showAddDialog = true },
                            modifier = Modifier.testTag("add_homework_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = "Add homework",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("जोड़ें")
                        }
                    }
                )
            }

            if (homeworkList.isEmpty()) {
                item {
                    ScholarlyCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Assignment,
                                contentDescription = "No homework tasks",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "कोई गृहकार्य नहीं जोड़ा गया है",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "अध्याय अभ्यास, सूत्र याद करने या मॉडल पेपर हल करने के लिए कार्य जोड़ें।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(homeworkList, key = { it.id }) { item ->
                    ScholarlyCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("homework_card_${item.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = item.completed,
                                onCheckedChange = { onToggleHomework(item) },
                                modifier = Modifier.testTag("homework_check_${item.id}")
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    textDecoration = if (item.completed) TextDecoration.LineThrough else null,
                                    color = if (item.completed) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "${item.subjectName} • ${item.dueDateLabel}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            IconButton(
                                onClick = { onDeleteHomework(item.id) },
                                modifier = Modifier.testTag("homework_delete_${item.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = "Delete homework",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var dueDate by remember { mutableStateOf("कल तक • Tomorrow") }
        var selectedSubject by remember { mutableStateOf(SubjectId.MATH) }
        var expanded by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("नया गृहकार्य • Add Homework", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("कार्य का विवरण • Task Description*") },
                        placeholder = { Text("उदा. प्रश्नावली 1.1 प्रश्न 1–4 हल करें") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("homework_title_input")
                    )
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value = "${selectedSubject.titleHi} (${selectedSubject.titleEn})",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("विषय • Subject") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            SubjectId.entries.forEach { subj ->
                                DropdownMenuItem(
                                    text = { Text("${subj.titleHi} (${subj.titleEn})") },
                                    onClick = {
                                        selectedSubject = subj
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = dueDate,
                        onValueChange = { dueDate = it },
                        label = { Text("अंतिम तिथि • Due Date") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = title.isNotBlank(),
                    onClick = {
                        onAddHomework(title, "${selectedSubject.titleHi} (${selectedSubject.titleEn})", dueDate)
                        showAddDialog = false
                    },
                    modifier = Modifier.testTag("homework_save_button")
                ) {
                    Text("जोड़ें • Add")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("रद्द करें") }
            }
        )
    }
}

@Composable
fun MyResultsScreen(
    preferences: StudentPreferences,
    completedIds: Set<String>,
    examAttempts: List<ExamAttemptRemote>,
    onStartExam: () -> Unit
) {
    val classLevel = if (preferences.classNumber == 10) ClassLevel.CLASS_10 else ClassLevel.CLASS_9
    val totalChapters = CurriculumRepository.getAllChapters(classLevel).size.coerceAtLeast(1)
    val avgPct = if (examAttempts.isEmpty()) 0.0 else examAttempts.map { it.percentage }.average()
    val dateFormat = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .widthIn(max = 880.dp)
                .fillMaxSize()
        ) {
            item {
                SectionHeader(
                    titleHi = "मेरे परीक्षा परिणाम एवं प्रगति",
                    titleEn = "My Results & Chapter Mastery",
                    hindiFirst = preferences.hindiFirst
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ScholarlyCard(modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "${examAttempts.size}",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text("पूर्ण परीक्षाएँ • Tests", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    ScholarlyCard(modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "${String.format(Locale.US, "%.1f", avgPct)}%",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                            Text("औसत प्रतिशत • Avg", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    ScholarlyCard(modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "${completedIds.size}/$totalChapters",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text("अध्याय पूर्ण • Done", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            item {
                ScholarlyCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "कक्षा ${preferences.classNumber} पाठ्यक्रम प्रगति • Syllabus Coverage",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { (completedIds.size.toFloat() / totalChapters).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                        )
                    }
                }
            }

            if (examAttempts.isEmpty()) {
                item {
                    ScholarlyCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(26.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Filled.BarChart,
                                contentDescription = "No exam attempts yet",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "अभी कोई ऑनलाइन परीक्षा नहीं दी गई है",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedButton(
                                onClick = onStartExam,
                                modifier = Modifier.testTag("results_start_test_button")
                            ) {
                                Text("ऑनलाइन परीक्षा दें • Take Online Test")
                            }
                        }
                    }
                }
            } else {
                items(examAttempts, key = { it.id }) { attempt ->
                    ScholarlyCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = attempt.subjectLabel,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Class ${attempt.classNumber} • Target ${attempt.targetExamYear} • ${dateFormat.format(Date(attempt.createdAtMillis))}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (attempt.percentage >= 60.0) {
                                        MaterialTheme.colorScheme.tertiaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.secondaryContainer
                                    }
                                ) {
                                    Text(
                                        text = "${attempt.correctCount}/${attempt.totalQuestions} (${attempt.percentage.toInt()}%)",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "समय लिया गया: ${attempt.durationSeconds / 60}m ${attempt.durationSeconds % 60}s",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LeaderboardScreen(
    hindiFirst: Boolean,
    currentUserId: String,
    entries: List<LeaderboardEntryRemote>
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .widthIn(max = 880.dp)
                .fillMaxSize()
        ) {
            item {
                SectionHeader(
                    titleHi = "बिहार बोर्ड छात्र लीडरबोर्ड",
                    titleEn = "Student Leaderboard (Live Cloud Rank)",
                    hindiFirst = hindiFirst
                )
            }

            item {
                ScholarlyCard(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = "Leaderboard trophy",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "ऑनलाइन परीक्षा में प्रत्येक सही उत्तर पर +5 अंक मिलते हैं और आपकी रैंक यहाँ तुरंत अपडेट होती है।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            itemsIndexed(entries, key = { _, item -> item.id }) { index, entry ->
                val rank = index + 1
                val isCurrentUser = entry.userId == currentUserId || entry.id == currentUserId
                val medalColor = when (rank) {
                    1 -> Color(0xFFD97706)
                    2 -> Color(0xFF64748B)
                    3 -> Color(0xFFB45309)
                    else -> MaterialTheme.colorScheme.primary
                }
                val bg = if (isCurrentUser) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                } else {
                    MaterialTheme.colorScheme.surface
                }

                ScholarlyCard(
                    containerColor = bg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("leaderboard_row_$rank")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = medalColor.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, medalColor.copy(alpha = 0.6f)),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "#$rank",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = medalColor
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = entry.studentName + if (isCurrentUser) " (आप • You)" else "",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${entry.district} • Class ${entry.classNumber} (${entry.examYear})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${entry.totalPoints} pts",
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "${entry.testsCompleted} tests • ${entry.averagePercentage.toInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
