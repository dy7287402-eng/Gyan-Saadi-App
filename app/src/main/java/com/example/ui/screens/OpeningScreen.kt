package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.StudentPreferences
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OpeningScreen(
    preferences: StudentPreferences,
    onPickBackgroundPhoto: (android.net.Uri) -> Unit,
    onResetBackgroundPhoto: () -> Unit,
    onCompleteOnboarding: (name: String, classNum: Int, examYear: Int, hindiFirst: Boolean) -> Unit,
    onStartLearning: () -> Unit
) {
    val context = LocalContext.current
    var showOnboardingDialog by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onPickBackgroundPhoto(uri)
        }
    }

    val customPhotoFile = preferences.openingPhotoPath?.let { File(it) }?.takeIf { it.exists() }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 700.dp
        val isCompactHeight = maxHeight < 600.dp

        // Full-bleed edge-to-edge opening photo or atmospheric royal-indigo backdrop
        if (customPhotoFile != null) {
            AsyncImage(
                model = customPhotoFile,
                contentDescription = "Custom student background photo",
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to Color(0x140F172A),
                                0.45f to Color(0x1F0F172A),
                                0.72f to Color(0x990F172A),
                                1.0f to Color(0xE60F172A)
                            )
                        )
                    )
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF03175E),
                                Color(0xFF062A93),
                                Color(0xFF0A1436)
                            )
                        )
                    )
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_opening_hero),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(0.22f)
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to Color(0x4D03154E),
                                    0.55f to Color(0x66062376),
                                    1.0f to Color(0xD9070F2B)
                                )
                            )
                        )
                )
            }
        }

        val actionCard: @Composable () -> Unit = {
            Surface(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.65f)),
                shadowElevation = 12.dp
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.School,
                                    contentDescription = "Gyan Saathi emblem",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = stringResource(R.string.bseb_badge),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "DK ज्ञान साथी AI क्लासेस",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = stringResource(R.string.brand_full_name),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.secondary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "संपूर्ण पाठ्यक्रम • 3D विज्ञान व गणित लैब • AI शिक्षक • ऑनलाइन परीक्षा (2027–2031)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            if (!preferences.onboardingCompleted) {
                                showOnboardingDialog = true
                            } else {
                                onStartLearning()
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("start_learning_button")
                    ) {
                        Text(
                            text = stringResource(R.string.start_learning),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Start learning"
                        )
                    }

                    if (preferences.onboardingCompleted) {
                        Spacer(modifier = Modifier.height(4.dp))
                        TextButton(
                            onClick = { showOnboardingDialog = true },
                            modifier = Modifier.testTag("edit_setup_button")
                        ) {
                            Text("कक्षा ${preferences.classNumber} • लक्ष्य ${preferences.targetExamYear} बदलें")
                        }
                    }
                }
            }
        }

        val topBar: @Composable () -> Unit = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (customPhotoFile != null) {
                    AssistChip(
                        onClick = onResetBackgroundPhoto,
                        label = { Text("डिफ़ॉल्ट • Reset") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "Reset background photo",
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = Color(0xCC0F172A),
                            labelColor = Color.White,
                            leadingIconContentColor = Color(0xFFFBBF24)
                        ),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                        modifier = Modifier.testTag("reset_bg_photo_chip")
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                AssistChip(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    label = { Text(stringResource(R.string.change_bg_photo)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.PhotoLibrary,
                            contentDescription = "Choose background photo",
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = Color(0xCC0F172A),
                        labelColor = Color.White,
                        leadingIconContentColor = Color(0xFFFBBF24)
                    ),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                    modifier = Modifier.testTag("change_bg_photo_chip")
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            topBar()

            if (customPhotoFile != null) {
                Spacer(modifier = Modifier.weight(1f))
                actionCard()
            } else if (isWide) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = Color.Transparent,
                            border = BorderStroke(1.5.dp, Color(0xFFFBBF24).copy(alpha = 0.55f)),
                            shadowElevation = 14.dp
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_opening_hero),
                                contentDescription = "DK Gyan Saathi opening background photo",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.aspectRatio(1f)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        actionCard()
                    }
                }
            } else if (isCompactHeight) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.5.dp, Color(0xFFFBBF24).copy(alpha = 0.55f)),
                        shadowElevation = 10.dp,
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .heightIn(max = 260.dp)
                            .aspectRatio(1f)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_opening_hero),
                            contentDescription = "DK Gyan Saathi opening background photo",
                            contentScale = ContentScale.Fit
                        )
                    }
                    actionCard()
                }
            } else {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.5.dp, Color(0xFFFBBF24).copy(alpha = 0.55f)),
                        shadowElevation = 14.dp,
                        modifier = Modifier.widthIn(max = 520.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_opening_hero),
                            contentDescription = "DK Gyan Saathi opening background photo",
                            contentScale = ContentScale.Fit
                        )
                    }
                }
                actionCard()
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Bottom subtle footer
            Text(
                text = "बिहार विद्यालय परीक्षा समिति (BSEB) पाठ्यक्रम पर आधारित",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )
        }
    }

    if (showOnboardingDialog) {
        var nameInput by remember { mutableStateOf(preferences.studentName) }
        var chosenClass by remember { mutableIntStateOf(preferences.classNumber) }
        var chosenYear by remember { mutableIntStateOf(preferences.targetExamYear) }
        var chosenHindiFirst by remember { mutableStateOf(preferences.hindiFirst) }

        AlertDialog(
            onDismissRequest = { showOnboardingDialog = false },
            title = {
                Column {
                    Text("विद्यार्थी प्रोफ़ाइल सेटअप", fontWeight = FontWeight.Bold)
                    Text(
                        "Student Onboarding • Class & Board Year",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("आपका नाम • Your Name") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_name_input")
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("कक्षा चुनें • Select Class", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(9, 10).forEach { cls ->
                            FilterChip(
                                selected = chosenClass == cls,
                                onClick = { chosenClass = cls },
                                label = { Text("Class $cls (कक्षा $cls)") },
                                modifier = Modifier.testTag("onboarding_class_$cls")
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("लक्ष्य बोर्ड वर्ष • Target Exam Year", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        (2027..2031).forEach { year ->
                            FilterChip(
                                selected = chosenYear == year,
                                onClick = { chosenYear = year },
                                label = { Text("$year") },
                                modifier = Modifier.testTag("onboarding_year_$year")
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("मेनू भाषा • Menu Language", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = chosenHindiFirst,
                            onClick = { chosenHindiFirst = true },
                            label = { Text("हिंदी प्रथम") }
                        )
                        FilterChip(
                            selected = !chosenHindiFirst,
                            onClick = { chosenHindiFirst = false },
                            label = { Text("English First") }
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCompleteOnboarding(nameInput, chosenClass, chosenYear, chosenHindiFirst)
                        showOnboardingDialog = false
                        onStartLearning()
                    },
                    modifier = Modifier.testTag("onboarding_confirm_button")
                ) {
                    Text("आगे बढ़ें • Continue")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showOnboardingDialog = false
                        onStartLearning()
                    }
                ) {
                    Text("छोड़ें • Skip")
                }
            }
        )
    }
}
