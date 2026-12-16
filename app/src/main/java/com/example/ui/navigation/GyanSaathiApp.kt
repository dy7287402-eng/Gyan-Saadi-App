package com.example.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.model.ClassLevel
import com.example.ui.components.AppRoutes
import com.example.ui.screens.AiTeacherScreen
import com.example.ui.screens.ChapterDetailScreen
import com.example.ui.screens.ClassesScreen
import com.example.ui.screens.DigitalLibraryScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.HomeworkScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.MathsLabScreen
import com.example.ui.screens.MyProfileScreen
import com.example.ui.screens.MyResultsScreen
import com.example.ui.screens.OnlineExamScreen
import com.example.ui.screens.OpeningScreen
import com.example.ui.screens.ScienceLabScreen
import com.example.viewmodel.AiTeacherViewModel
import com.example.viewmodel.ExamViewModel
import com.example.viewmodel.MainViewModel
import kotlinx.coroutines.launch

private data class PrimaryNavItem(
    val route: String,
    val labelHi: String,
    val labelEn: String,
    val icon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GyanSaathiApp(
    currentUserId: String,
    userEmail: String?,
    mainViewModel: MainViewModel,
    aiTeacherViewModel: AiTeacherViewModel,
    examViewModel: ExamViewModel,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AppRoutes.OPENING

    val preferences by mainViewModel.preferences.collectAsStateWithLifecycle()
    val completedIds by mainViewModel.completedIds.collectAsStateWithLifecycle()
    val savedNotes by mainViewModel.savedNotes.collectAsStateWithLifecycle()
    val homeworkList by mainViewModel.homeworkList.collectAsStateWithLifecycle()
    val customChapters by mainViewModel.customChapters.collectAsStateWithLifecycle()
    val examAttempts by mainViewModel.examAttempts.collectAsStateWithLifecycle()
    val leaderboard by mainViewModel.leaderboard.collectAsStateWithLifecycle()
    val isExtractingChapter by mainViewModel.isExtractingChapter.collectAsStateWithLifecycle()
    val statusMessage by mainViewModel.statusMessage.collectAsStateWithLifecycle()

    val aiMessages by aiTeacherViewModel.messages.collectAsStateWithLifecycle()
    val aiAttachedImage by aiTeacherViewModel.attachedImage.collectAsStateWithLifecycle()
    val aiIsSending by aiTeacherViewModel.isSending.collectAsStateWithLifecycle()
    val examState by examViewModel.state.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(statusMessage) {
        val msg = statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            mainViewModel.clearStatusMessage()
        }
    }

    val primaryItems = remember {
        listOf(
            PrimaryNavItem(AppRoutes.HOME, "होम", "Home", Icons.Filled.Home),
            PrimaryNavItem(AppRoutes.CLASSES, "कक्षाएँ", "Classes", Icons.AutoMirrored.Filled.MenuBook),
            PrimaryNavItem(AppRoutes.AI_TEACHER, "AI शिक्षक", "AI Tutor", Icons.Filled.Psychology),
            PrimaryNavItem(AppRoutes.ONLINE_TEST, "परीक्षा", "Test", Icons.Filled.Quiz),
            PrimaryNavItem(AppRoutes.PROFILE, "प्रोफ़ाइल", "Profile", Icons.Filled.Person)
        )
    }

    val isOpening = currentRoute == AppRoutes.OPENING
    val isChapterDetail = currentRoute.startsWith("chapter/")
    val secondaryTitle = when (currentRoute) {
        AppRoutes.DIGITAL_LIBRARY -> if (preferences.hindiFirst) "डिजिटल लाइब्रेरी" else "Digital Library"
        AppRoutes.SCIENCE_LAB -> if (preferences.hindiFirst) "3D विज्ञान लैब" else "3D Science Lab"
        AppRoutes.MATHS_LAB -> if (preferences.hindiFirst) "3D गणित लैब" else "3D Maths Lab"
        AppRoutes.MY_RESULTS -> if (preferences.hindiFirst) "मेरे परिणाम" else "My Results"
        AppRoutes.HOMEWORK -> if (preferences.hindiFirst) "गृहकार्य" else "Homework"
        AppRoutes.LEADERBOARD -> if (preferences.hindiFirst) "लीडरबोर्ड" else "Leaderboard"
        else -> null
    }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp
        val showPrimaryChrome = !isOpening && !isChapterDetail

        Scaffold(
            contentWindowInsets = if (isOpening) WindowInsets(0, 0, 0, 0) else WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                if (secondaryTitle != null) {
                    TopAppBar(
                        title = {
                            Text(
                                text = secondaryTitle,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        navigationIcon = {
                            IconButton(
                                onClick = { navController.popBackStack() },
                                modifier = Modifier.testTag("secondary_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back"
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                }
            },
            bottomBar = {
                if (showPrimaryChrome && !useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        primaryItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.labelEn
                                    )
                                },
                                label = {
                                    Text(
                                        text = if (preferences.hindiFirst) item.labelHi else item.labelEn,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag("bottom_nav_${item.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showPrimaryChrome && useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        primaryItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.labelEn
                                    )
                                },
                                label = {
                                    Text(
                                        text = if (preferences.hindiFirst) item.labelHi else item.labelEn,
                                        maxLines = 1
                                    )
                                },
                                modifier = Modifier.testTag("rail_nav_${item.route}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = AppRoutes.OPENING
                    ) {
                        composable(AppRoutes.OPENING) {
                            OpeningScreen(
                                preferences = preferences,
                                onPickBackgroundPhoto = { uri ->
                                    mainViewModel.saveOpeningBackgroundPhoto(context, uri)
                                },
                                onResetBackgroundPhoto = {
                                    mainViewModel.resetOpeningBackgroundPhoto()
                                },
                                onCompleteOnboarding = { name, cls, year, hindiFirst ->
                                    mainViewModel.saveProfile(name, cls, year, hindiFirst)
                                },
                                onStartLearning = {
                                    navController.navigate(AppRoutes.HOME) {
                                        popUpTo(AppRoutes.OPENING) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }

                        composable(AppRoutes.HOME) {
                            HomeDashboardScreen(
                                preferences = preferences,
                                completedCount = completedIds.size,
                                examAttempts = examAttempts,
                                homeworkList = homeworkList,
                                savedNotesCount = savedNotes.size,
                                onSwitchClass = { cls -> mainViewModel.setClassNumber(cls) },
                                onNavigate = { targetRoute ->
                                    if (targetRoute in primaryItems.map { it.route }) {
                                        navigateTopLevel(targetRoute)
                                    } else {
                                        navController.navigate(targetRoute) {
                                            launchSingleTop = true
                                        }
                                    }
                                }
                            )
                        }

                        composable(AppRoutes.CLASSES) {
                            ClassesScreen(
                                preferences = preferences,
                                completedIds = completedIds,
                                customChapters = customChapters,
                                isExtractingChapter = isExtractingChapter,
                                onSwitchClass = { cls -> mainViewModel.setClassNumber(cls) },
                                onOpenChapter = { chapterId ->
                                    navController.navigate(AppRoutes.chapterDetail(chapterId))
                                },
                                onAddChapterFromPhoto = { uri, subj, cls ->
                                    mainViewModel.extractAndSaveCustomChapter(context, uri, subj, cls)
                                },
                                onDeleteCustomChapter = { id ->
                                    mainViewModel.deleteCustomChapter(id)
                                }
                            )
                        }

                        composable(
                            route = AppRoutes.CHAPTER_DETAIL,
                            arguments = listOf(navArgument("chapterId") { type = NavType.StringType })
                        ) { entry ->
                            val chapterId = entry.arguments?.getString("chapterId").orEmpty()
                            ChapterDetailScreen(
                                chapterId = chapterId,
                                isCompleted = completedIds.contains(chapterId),
                                onToggleCompleted = { ch -> mainViewModel.toggleChapterCompleted(ch) },
                                onSaveNote = { ch -> mainViewModel.saveChapterNote(ch) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(AppRoutes.AI_TEACHER) {
                            val clsLevel = if (preferences.classNumber == 10) ClassLevel.CLASS_10 else ClassLevel.CLASS_9
                            AiTeacherScreen(
                                preferences = preferences,
                                messages = aiMessages,
                                attachedImage = aiAttachedImage,
                                isSending = aiIsSending,
                                onAttachPhoto = { uri -> aiTeacherViewModel.attachPhotoFromUri(context, uri) },
                                onClearPhoto = { aiTeacherViewModel.clearAttachedPhoto() },
                                onSendMessage = { prompt ->
                                    aiTeacherViewModel.sendMessage(prompt, clsLevel, preferences.hindiFirst)
                                }
                            )
                        }

                        composable(AppRoutes.ONLINE_TEST) {
                            OnlineExamScreen(
                                state = examState,
                                hindiFirst = preferences.hindiFirst,
                                onUpdateConfig = { cls, subj, year, count ->
                                    examViewModel.setExamConfig(cls, subj, year, count)
                                },
                                onStartExam = { examViewModel.startExam() },
                                onSelectOption = { idx -> examViewModel.selectOption(idx) },
                                onNext = { examViewModel.nextQuestion() },
                                onPrev = { examViewModel.previousQuestion() },
                                onJumpTo = { idx -> examViewModel.jumpToQuestion(idx) },
                                onSubmitExam = { examViewModel.finishExam() },
                                onResetSetup = { examViewModel.resetToSetup() },
                                onOpenLeaderboard = {
                                    navController.navigate(AppRoutes.LEADERBOARD) {
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }

                        composable(AppRoutes.DIGITAL_LIBRARY) {
                            DigitalLibraryScreen(
                                preferences = preferences,
                                savedNotes = savedNotes,
                                onAddCustomNote = { subj, tHi, tEn, bHi, bEn ->
                                    mainViewModel.saveCustomTextNote(subj, tHi, tEn, bHi, bEn)
                                },
                                onDeleteNote = { id -> mainViewModel.deleteNote(id) },
                                onShowMessage = { msg ->
                                    scope.launch { snackbarHostState.showSnackbar(msg) }
                                }
                            )
                        }

                        composable(AppRoutes.SCIENCE_LAB) {
                            ScienceLabScreen(hindiFirst = preferences.hindiFirst)
                        }

                        composable(AppRoutes.MATHS_LAB) {
                            MathsLabScreen(hindiFirst = preferences.hindiFirst)
                        }

                        composable(AppRoutes.MY_RESULTS) {
                            MyResultsScreen(
                                preferences = preferences,
                                completedIds = completedIds,
                                examAttempts = examAttempts,
                                onStartExam = { navigateTopLevel(AppRoutes.ONLINE_TEST) }
                            )
                        }

                        composable(AppRoutes.HOMEWORK) {
                            HomeworkScreen(
                                hindiFirst = preferences.hindiFirst,
                                homeworkList = homeworkList,
                                onAddHomework = { title, subj, due ->
                                    mainViewModel.addHomework(title, subj, due)
                                },
                                onToggleHomework = { item -> mainViewModel.toggleHomework(item) },
                                onDeleteHomework = { id -> mainViewModel.deleteHomework(id) }
                            )
                        }

                        composable(AppRoutes.LEADERBOARD) {
                            LeaderboardScreen(
                                hindiFirst = preferences.hindiFirst,
                                currentUserId = currentUserId,
                                entries = leaderboard
                            )
                        }

                        composable(AppRoutes.PROFILE) {
                            MyProfileScreen(
                                preferences = preferences,
                                userEmail = userEmail,
                                onSaveName = { newName ->
                                    mainViewModel.saveProfile(
                                        newName,
                                        preferences.classNumber,
                                        preferences.targetExamYear,
                                        preferences.hindiFirst
                                    )
                                    scope.launch {
                                        snackbarHostState.showSnackbar("नाम अपडेट हो गया! • Name updated!")
                                    }
                                },
                                onSelectClass = { cls -> mainViewModel.setClassNumber(cls) },
                                onSelectExamYear = { year -> mainViewModel.setTargetExamYear(year) },
                                onToggleHindiFirst = { enabled -> mainViewModel.setHindiFirst(enabled) },
                                onToggleDarkTheme = { enabled -> mainViewModel.setDarkTheme(enabled) },
                                onPickOpeningPhoto = { uri ->
                                    mainViewModel.saveOpeningBackgroundPhoto(context, uri)
                                },
                                onResetOpeningPhoto = {
                                    mainViewModel.resetOpeningBackgroundPhoto()
                                },
                                onOpenWelcomeScreen = {
                                    navController.navigate(AppRoutes.OPENING) {
                                        launchSingleTop = true
                                    }
                                },
                                onSignOut = onSignOut
                            )
                        }
                    }
                }
            }
        }
    }
}
