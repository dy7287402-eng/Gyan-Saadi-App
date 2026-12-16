package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BilingualText
import com.example.data.model.SubjectId

object AppRoutes {
    const val OPENING = "opening"
    const val HOME = "home"
    const val CLASSES = "classes"
    const val CHAPTER_DETAIL = "chapter/{chapterId}"
    const val AI_TEACHER = "ai_teacher"
    const val ONLINE_TEST = "online_test"
    const val DIGITAL_LIBRARY = "library"
    const val SCIENCE_LAB = "science_lab"
    const val MATHS_LAB = "maths_lab"
    const val MY_RESULTS = "results"
    const val HOMEWORK = "homework"
    const val LEADERBOARD = "leaderboard"
    const val PROFILE = "profile"

    fun chapterDetail(chapterId: String) = "chapter/$chapterId"
}

@Composable
fun BilingualBlock(
    text: BilingualText,
    modifier: Modifier = Modifier,
    alwaysHindiFirst: Boolean = true,
    hindiFirst: Boolean = true,
    primaryBold: Boolean = false
) {
    val firstHi = if (alwaysHindiFirst) true else hindiFirst
    Column(modifier = modifier) {
        Text(
            text = text.primary(firstHi),
            style = if (primaryBold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = text.secondary(firstHi),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun AiFirebaseNoticeBanner(
    modifier: Modifier = Modifier,
    isLiveConfigured: Boolean = true
) {
    val containerColor = if (isLiveConfigured) {
        MaterialTheme.colorScheme.tertiaryContainer
    } else {
        MaterialTheme.colorScheme.secondaryContainer
    }
    val contentColor = if (isLiveConfigured) {
        MaterialTheme.colorScheme.onTertiaryContainer
    } else {
        MaterialTheme.colorScheme.onSecondaryContainer
    }
    val accentColor = if (isLiveConfigured) {
        MaterialTheme.colorScheme.tertiary
    } else {
        MaterialTheme.colorScheme.secondary
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = if (isLiveConfigured) Icons.Filled.CheckCircle else Icons.Filled.Info,
                contentDescription = "Gemini AI Status",
                tint = accentColor,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = stringResource(
                        if (isLiveConfigured) R.string.ai_gemini_active_hi else R.string.ai_firebase_notice_hi
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    color = contentColor
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(
                        if (isLiveConfigured) R.string.ai_gemini_active else R.string.ai_firebase_notice
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = contentColor.copy(alpha = 0.88f)
                )
            }
        }
    }
}

@Composable
fun ScholarlyCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable () -> Unit
) {
    val border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
    val colors = CardDefaults.cardColors(containerColor = containerColor)
    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = modifier,
            shape = MaterialTheme.shapes.medium,
            colors = colors,
            border = border,
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            content()
        }
    } else {
        Card(
            modifier = modifier,
            shape = MaterialTheme.shapes.medium,
            colors = colors,
            border = border,
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            content()
        }
    }
}

@Composable
fun SectionHeader(
    titleHi: String,
    titleEn: String,
    hindiFirst: Boolean = true,
    modifier: Modifier = Modifier,
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (hindiFirst) titleHi else titleEn,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = if (hindiFirst) titleEn else titleHi,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (trailing != null) {
            trailing()
        }
    }
}

fun subjectIcon(subjectId: SubjectId): ImageVector = when (subjectId) {
    SubjectId.HINDI -> Icons.AutoMirrored.Filled.MenuBook
    SubjectId.ENGLISH -> Icons.Filled.AutoStories
    SubjectId.MATH -> Icons.Filled.Calculate
    SubjectId.PHYSICS -> Icons.Filled.ElectricBolt
    SubjectId.CHEMISTRY -> Icons.Filled.Science
    SubjectId.BIOLOGY -> Icons.Filled.Biotech
    SubjectId.HISTORY -> Icons.Filled.HistoryEdu
    SubjectId.GEOGRAPHY -> Icons.Filled.Public
    SubjectId.CIVICS -> Icons.Filled.AccountBalance
    SubjectId.DISASTER -> Icons.Filled.WarningAmber
    SubjectId.SANSKRIT -> Icons.Filled.Translate
}

@Composable
fun subjectAccent(subjectId: SubjectId): Color = when (subjectId) {
    SubjectId.MATH -> MaterialTheme.colorScheme.primary
    SubjectId.PHYSICS, SubjectId.CHEMISTRY, SubjectId.BIOLOGY -> MaterialTheme.colorScheme.tertiary
    SubjectId.HINDI, SubjectId.ENGLISH, SubjectId.SANSKRIT -> MaterialTheme.colorScheme.secondary
    SubjectId.HISTORY, SubjectId.GEOGRAPHY, SubjectId.CIVICS -> MaterialTheme.colorScheme.primary
    SubjectId.DISASTER -> MaterialTheme.colorScheme.error
}
