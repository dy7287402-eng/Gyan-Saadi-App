package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.CurriculumRepository
import com.example.data.local.StudentPreferences
import com.example.data.model.ChapterContent
import com.example.data.model.ClassLevel
import com.example.data.model.SubjectId
import com.example.data.remote.CustomChapterRemote
import com.example.ui.components.AiFirebaseNoticeBanner
import com.example.ui.components.ScholarlyCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.subjectAccent
import com.example.ui.components.subjectIcon

@Composable
fun ClassesScreen(
    preferences: StudentPreferences,
    completedIds: Set<String>,
    customChapters: List<CustomChapterRemote>,
    isExtractingChapter: Boolean,
    onSwitchClass: (Int) -> Unit,
    onOpenChapter: (String) -> Unit,
    onAddChapterFromPhoto: (Uri, SubjectId, ClassLevel) -> Unit,
    onDeleteCustomChapter: (String) -> Unit
) {
    val classLevel = if (preferences.classNumber == 10) ClassLevel.CLASS_10 else ClassLevel.CLASS_9
    var selectedSubjectName by rememberSaveable { mutableStateOf(SubjectId.MATH.name) }
    val selectedSubject = SubjectId.entries.firstOrNull { it.name == selectedSubjectName } ?: SubjectId.MATH

    val chapters = CurriculumRepository.getChapters(classLevel, selectedSubject)
    val subjectCustomChapters = customChapters.filter {
        it.classNumber == classLevel.number && it.subjectIdName == selectedSubject.name
    }

    val canAddPhotoChapter = selectedSubject.supportsPhotoChapter || classLevel == ClassLevel.CLASS_10

    val photoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onAddChapterFromPhoto(uri, selectedSubject, classLevel)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isWide = maxWidth >= 800.dp

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .widthIn(max = 980.dp)
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                SectionHeader(
                    titleHi = "मेरी कक्षाएँ (11 विषय)",
                    titleEn = "My Classes • All 11 BSEB Subjects",
                    hindiFirst = preferences.hindiFirst,
                    trailing = {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(9, 10).forEach { cls ->
                                FilterChip(
                                    selected = preferences.classNumber == cls,
                                    onClick = { onSwitchClass(cls) },
                                    label = { Text("कक्षा $cls") },
                                    modifier = Modifier.testTag("classes_filter_$cls")
                                )
                            }
                        }
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        SubjectListColumn(
                            classLevel = classLevel,
                            selectedSubject = selectedSubject,
                            onSelect = { selectedSubjectName = it.name },
                            modifier = Modifier
                                .width(320.dp)
                                .fillMaxHeight()
                        )
                        ChapterListPane(
                            classLevel = classLevel,
                            subject = selectedSubject,
                            chapters = chapters,
                            customChapters = subjectCustomChapters,
                            completedIds = completedIds,
                            canAddPhotoChapter = canAddPhotoChapter,
                            isExtractingChapter = isExtractingChapter,
                            onOpenChapter = onOpenChapter,
                            onLaunchPhotoPicker = {
                                photoLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            onDeleteCustomChapter = onDeleteCustomChapter,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                } else {
                    // Compact: Horizontal 11-subject cards strip + vertical chapters list
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        items(SubjectId.entries, key = { it.name }) { subj ->
                            val isSelected = subj == selectedSubject
                            val accent = subjectAccent(subj)
                            val count = CurriculumRepository.chapterCount(classLevel, subj)
                            Surface(
                                onClick = { selectedSubjectName = subj.name },
                                shape = RoundedCornerShape(16.dp),
                                color = if (isSelected) accent else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    width = if (isSelected) 0.dp else 1.dp,
                                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                                ),
                                shadowElevation = if (isSelected) 4.dp else 1.dp,
                                modifier = Modifier
                                    .width(148.dp)
                                    .testTag("subject_tab_${subj.name}")
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(
                                            imageVector = subjectIcon(subj),
                                            contentDescription = subj.titleEn,
                                            tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else accent,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Text(
                                            text = "$count Ch",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                                            else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = subj.titleHi,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                        else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = subj.titleEn,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    ChapterListPane(
                        classLevel = classLevel,
                        subject = selectedSubject,
                        chapters = chapters,
                        customChapters = subjectCustomChapters,
                        completedIds = completedIds,
                        canAddPhotoChapter = canAddPhotoChapter,
                        isExtractingChapter = isExtractingChapter,
                        onOpenChapter = onOpenChapter,
                        onLaunchPhotoPicker = {
                            photoLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        onDeleteCustomChapter = onDeleteCustomChapter,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

@Composable
private fun SubjectListColumn(
    classLevel: ClassLevel,
    selectedSubject: SubjectId,
    onSelect: (SubjectId) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        items(SubjectId.entries, key = { it.name }) { subj ->
            val selected = subj == selectedSubject
            val accent = subjectAccent(subj)
            val count = CurriculumRepository.chapterCount(classLevel, subj)
            ScholarlyCard(
                onClick = { onSelect(subj) },
                containerColor = if (selected) accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("subject_row_${subj.name}")
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = accent.copy(alpha = 0.16f),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = subjectIcon(subj),
                                contentDescription = subj.titleEn,
                                tint = accent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${subj.titleHi} • ${subj.titleEn}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${subj.bookTag} • $count अध्याय",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChapterListPane(
    classLevel: ClassLevel,
    subject: SubjectId,
    chapters: List<ChapterContent>,
    customChapters: List<CustomChapterRemote>,
    completedIds: Set<String>,
    canAddPhotoChapter: Boolean,
    isExtractingChapter: Boolean,
    onOpenChapter: (String) -> Unit,
    onLaunchPhotoPicker: () -> Unit,
    onDeleteCustomChapter: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            ScholarlyCard(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "${subject.titleHi} (${subject.titleEn}) — कक्षा ${classLevel.number}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "पुस्तक: ${subject.bookTag} • ${chapters.size} सत्यापित अध्याय",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                    )
                    if (canAddPhotoChapter) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = onLaunchPhotoPicker,
                            enabled = !isExtractingChapter,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onSecondary
                            ),
                            modifier = Modifier.testTag("add_chapter_photo_button")
                        ) {
                            if (isExtractingChapter) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onSecondary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("पाठ पढ़ा जा रहा है...")
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.AddAPhoto,
                                    contentDescription = "Add chapter from textbook photo",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("पाठ्यपुस्तक फ़ोटो से अध्याय जोड़ें • Add from Photo")
                            }
                        }
                    }
                }
            }
        }

        if (customChapters.isNotEmpty()) {
            item {
                AiFirebaseNoticeBanner()
            }
            items(customChapters, key = { "custom_${it.id}" }) { custom ->
                ScholarlyCard(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = custom.titleHi,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = custom.titleEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onDeleteCustomChapter(custom.id) }) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = "Delete custom chapter"
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = custom.summaryHi, style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = custom.summaryEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = custom.keyPointsHi,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        items(chapters, key = { it.id }) { chapter ->
            val isDone = completedIds.contains(chapter.id)
            ScholarlyCard(
                onClick = { onOpenChapter(chapter.id) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("chapter_card_${chapter.id}")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isDone) MaterialTheme.colorScheme.tertiaryContainer
                        else MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isDone) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Completed",
                                    tint = MaterialTheme.colorScheme.tertiary
                                )
                            } else {
                                Text(
                                    text = chapter.numberLabel.takeLast(3).trim(),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${chapter.numberLabel}: ${chapter.title.hi}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = chapter.title.en,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (chapter.mathSections != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "10 संरचित अनुभाग • 10 Structured Sections",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Open chapter",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
