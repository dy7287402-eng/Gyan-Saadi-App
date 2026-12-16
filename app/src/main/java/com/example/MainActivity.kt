package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.PreferencesRepository
import com.example.data.local.StudentPreferences
import com.example.ui.auth.AuthGateScreen
import com.example.ui.auth.signOut
import com.example.ui.navigation.GyanSaathiApp
import com.example.ui.theme.GyanSaathiTheme
import com.example.viewmodel.AiTeacherViewModel
import com.example.viewmodel.ExamViewModel
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.resetOpeningBackgroundPhotoFiles
import com.example.viewmodel.saveOpeningBackgroundPhotoToFiles
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            GyanSaathiRoot()
        }
    }
}

@Composable
private fun GyanSaathiRoot() {
    val context = LocalContext.current
    val appContext = remember(context) { context.applicationContext }
    val prefsRepo = remember(appContext) { PreferencesRepository(appContext) }
    val localPrefs by prefsRepo.preferencesFlow.collectAsStateWithLifecycle(initialValue = StudentPreferences())

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var allowAutoSignIn by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose {
            Firebase.auth.removeAuthStateListener(listener)
        }
    }

    GyanSaathiTheme(darkTheme = localPrefs.darkTheme) {
        val signedInUser = currentUser
        if (signedInUser == null) {
            AuthGateScreen(
                preferences = localPrefs,
                allowAutoSignIn = allowAutoSignIn,
                onPickBackgroundPhoto = { uri ->
                    scope.launch {
                        val saved = saveOpeningBackgroundPhotoToFiles(appContext, uri, appContext.filesDir)
                        if (saved != null) {
                            prefsRepo.setOpeningPhotoPath(saved)
                        }
                    }
                },
                onResetBackgroundPhoto = {
                    scope.launch {
                        resetOpeningBackgroundPhotoFiles(appContext.filesDir)
                        prefsRepo.setOpeningPhotoPath(null)
                    }
                },
                onAuthSuccess = {
                    currentUser = Firebase.auth.currentUser
                }
            )
        } else {
            val uid = signedInUser.uid
            key(uid) {
                val mainViewModel: MainViewModel = viewModel(
                    key = "main_$uid",
                    factory = MainViewModel.factory(appContext, uid)
                )
                val aiTeacherViewModel: AiTeacherViewModel = viewModel(
                    key = "ai_$uid",
                    factory = AiTeacherViewModel.factory()
                )
                val examViewModel: ExamViewModel = viewModel(
                    key = "exam_$uid",
                    factory = ExamViewModel.factory(appContext)
                )
                val cloudPrefs by mainViewModel.preferences.collectAsStateWithLifecycle()

                GyanSaathiTheme(darkTheme = cloudPrefs.darkTheme) {
                    GyanSaathiApp(
                        currentUserId = uid,
                        userEmail = signedInUser.phoneNumber?.takeIf { it.isNotBlank() } ?: signedInUser.email,
                        mainViewModel = mainViewModel,
                        aiTeacherViewModel = aiTeacherViewModel,
                        examViewModel = examViewModel,
                        onSignOut = {
                            allowAutoSignIn = false
                            signOut(
                                credentialManager = credentialManager,
                                scope = scope,
                                onSignOutComplete = {
                                    currentUser = null
                                }
                            )
                        }
                    )
                }
            }
        }
    }
}
