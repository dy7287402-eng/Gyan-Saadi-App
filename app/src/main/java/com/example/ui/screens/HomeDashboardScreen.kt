package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.CurriculumRepository
import com.example.data.local.StudentPreferences
import com.example.data.model.ClassLevel
import com.example.data.remote.ExamAttemptRemote
import com.example.data.remote.HomeworkRemote
import com.example.ui.components.AppRoutes
import com.example.ui.components.ScholarlyCard
import com.example.ui.components.SectionHeader

private data class HubDestination(
    val route: String,
    val titleHi: String,
    val titleEn: String,
    val subtitle: String,
    val icon: ImageVector,
    val accentIndex: Int
)

@Composable
fun HomeDashboardScreen(
    preferences: StudentPreferences,
    completedCount: Int,
    examAttempts: List<ExamAttemptRemote>,
    homeworkList: List<HomeworkRemote>,
    savedNotesCount: Int,
    onSwitchClass: (Int) -> Unit,
    onNavigate: (String) -> Unit
) {
    val classLevel = if (preferences.classNumber == 10) ClassLevel.CLASS_10 else ClassLevel.CLASS_9
    val totalChapters = CurriculumRepository.getAllChapters(classLevel).size.coerceAtLeast(1)
    val progressFraction = (completedCount.toFloat() / totalChapters).coerceIn(0f, 1f)
    val pendingHw = homeworkList.count { !it.completed }
    val avgScore = if (examAttempts.isEmpty()) 0 else examAttempts.map { it.percentage }.average().toInt()
    val hindiFirst = preferences.hindiFirst

    val hubItems = listOf(
        HubDestination(AppRoutes.HOME, "होम डैशबोर्ड", "Home Overview", "कक्षा ${preferences.classNumber} • ${preferences.targetExamYear}", Icons.Filled.Home, 0),
        HubDestination(AppRoutes.CLASSES, "मेरी कक्षाएँ", "My Classes (11 Subjects)", "सभी विषय व अध्याय", Icons.AutoMirrored.Filled.MenuBook, 0),
        HubDestination(AppRoutes.ONLINE_TEST, "ऑनलाइन परीक्षा", "Online Test", "15 / 30 / 50 / 100 MCQ", Icons.Filled.Quiz, 1),
        HubDestination(AppRoutes.AI_TEACHER, "AI शिक्षक", "AI Teacher", "बोलें, लिखें या फ़ोटो पूछें", Icons.Filled.Psychology, 1),
        HubDestination(AppRoutes.DIGITAL_LIBRARY, "डिजिटल लाइब्रेरी", "Digital Library", "$savedNotesCount नोट्स • PDF निर्यात", Icons.Filled.FolderCopy, 0),
        HubDestination(AppRoutes.SCIENCE_LAB, "3D विज्ञान लैब", "Science Lab", "भौतिकी, रसायन, जीव विज्ञान", Icons.Filled.Science, 2),
        HubDestination(AppRoutes.MATHS_LAB, "3D गणित लैब", "Maths Lab", "3D ठोस, ग्राफ, प्रायिकता", Icons.Filled.Calculate, 2),
        HubDestination(AppRoutes.MY_RESULTS, "मेरे परिणाम", "My Results", "${examAttempts.size} परीक्षाएँ • $avgScore%", Icons.Filled.BarChart, 0),
        HubDestination(AppRoutes.HOMEWORK, "गृहकार्य", "Homework", "$pendingHw लंबित • Pending", Icons.AutoMirrored.Filled.Assignment, 1),
        HubDestination(AppRoutes.LEADERBOARD, "लीडरबोर्ड", "Leaderboard", "शीर्ष बिहार छात्र रैंक", Icons.Filled.EmojiEvents, 1),
        HubDestination(AppRoutes.PROFILE, "मेरी प्रोफ़ाइल", "My Profile", "कक्षा, वर्ष व थीम", Icons.Filled.Person, 0)
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val columns = when {
            maxWidth >= 840.dp -> 4
            maxWidth >= 600.dp -> 3
            else -> 2
        }

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .widthIn(max = 960.dp)
                    .fillMaxSize()
            ) {
                // Hero Greeting & Class Switcher Banner
                item(span = { GridItemSpan(columns) }) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.primary,
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.82f),
                                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.85f)
                                        )
                                    )
                                )
                                .padding(20.dp)
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "नमस्ते, ${preferences.studentName}",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "Bihar Board Target ${preferences.targetExamYear} • BSEB Prep",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color.White.copy(alpha = 0.9f)
                                        )
                                    }

                                    Box(contentAlignment = Alignment.Center) {
                                        CircularProgressIndicator(
                                            progress = { progressFraction },
                                            modifier = Modifier.size(56.dp),
                                            color = Color(0xFFFBBF24),
                                            trackColor = Color.White.copy(alpha = 0.25f),
                                            strokeWidth = 5.dp
                                        )
                                        Text(
                                            text = "${(progressFraction * 100).toInt()}%",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    listOf(9, 10).forEach { cls ->
                                        val selected = preferences.classNumber == cls
                                        FilterChip(
                                            selected = selected,
                                            onClick = { onSwitchClass(cls) },
                                            label = {
                                                Text(
                                                    "कक्षा $cls • Class $cls",
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = Color(0xFFFBBF24),
                                                selectedLabelColor = Color(0xFF451A03),
                                                containerColor = Color.White.copy(alpha = 0.16f),
                                                labelColor = Color.White
                                            ),
                                            border = FilterChipDefaults.filterChipBorder(
                                                enabled = true,
                                                selected = selected,
                                                borderColor = Color.White.copy(alpha = 0.35f)
                                            ),
                                            modifier = Modifier.testTag("home_class_chip_$cls")
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Quick KPI Strip
                item(span = { GridItemSpan(columns) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickStatPill(
                            value = "$completedCount/$totalChapters",
                            label = if (hindiFirst) "अध्याय पूर्ण" else "Chapters",
                            modifier = Modifier.weight(1f)
                        )
                        QuickStatPill(
                            value = "${examAttempts.size}",
                            label = if (hindiFirst) "टेस्ट दिए" else "Tests",
                            modifier = Modifier.weight(1f)
                        )
                        QuickStatPill(
                            value = "$avgScore%",
                            label = if (hindiFirst) "औसत अंक" else "Avg Score",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item(span = { GridItemSpan(columns) }) {
                    SectionHeader(
                        titleHi = "सभी 10 प्रमुख अनुभाग एवं लीडरबोर्ड",
                        titleEn = "All 10 Study Hubs & Leaderboard",
                        hindiFirst = hindiFirst
                    )
                }

                // Hub Cards
                items(hubItems.drop(1), key = { it.route }) { item ->
                    val accentColor = when (item.accentIndex) {
                        1 -> MaterialTheme.colorScheme.secondary
                        2 -> MaterialTheme.colorScheme.tertiary
                        else -> MaterialTheme.colorScheme.primary
                    }
                    val containerTint = accentColor.copy(alpha = 0.12f)
                    ScholarlyCard(
                        onClick = { onNavigate(item.route) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("hub_card_${item.route}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Surface(
                                shape = CircleShape,
                                color = containerTint,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.titleEn,
                                        tint = accentColor,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = if (hindiFirst) item.titleHi else item.titleEn,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (hindiFirst) item.titleEn else item.titleHi,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                            ) {
                                Text(
                                    text = item.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickStatPill(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    ScholarlyCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
