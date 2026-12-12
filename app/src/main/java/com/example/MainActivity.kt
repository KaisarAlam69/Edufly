package com.example

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DynamicFeed
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.outlined.DynamicFeed
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AiTutorRepository
import com.example.data.EduFlyRepository
import com.example.data.SampleCurriculum
import com.example.firebase.configureAppCheck
import com.example.model.Chapter
import com.example.model.OWNER_ADMIN_EMAIL
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOutUser
import com.example.ui.screens.AiTutorAndHomeworkScreen
import com.example.ui.screens.AnnouncementsDialog
import com.example.ui.screens.ChapterDetailScreen
import com.example.ui.screens.ExperimentAndCodingScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.OwnerAdminScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RedstoneScreen
import com.example.ui.screens.SpinWheelDialog
import com.example.ui.theme.DarkChocolateBrown
import com.example.ui.theme.DeepGolden
import com.example.ui.theme.EduFlyTheme
import com.example.ui.theme.GoldenYellow
import com.example.ui.theme.WarmButter
import com.example.viewmodel.EduFlyViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Context.dataStore by preferencesDataStore(name = "edufly_prefs")
private val KEY_ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Mandatory Firebase App Check wiring before any Compose UI or ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            EduFlyRootApp()
        }
    }
}

private enum class MainTab(val label: String, val tag: String) {
    HOME("Home", "nav_home"),
    LEARN("Learn", "nav_learn"),
    LAB("Lab", "nav_lab"),
    REDSTONE("Redstone", "nav_redstone"),
    PROFILE("Profile", "nav_profile")
}

private sealed interface SubScreen {
    data object None : SubScreen
    data class ChapterDetail(val chapter: Chapter) : SubScreen
    data object AiTutor : SubScreen
    data object OwnerAdmin : SubScreen
}

@Composable
fun EduFlyRootApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val onboardingDone by remember {
        context.dataStore.data.map { prefs -> prefs[KEY_ONBOARDING_DONE] ?: false }
    }.collectAsStateWithLifecycle(initialValue = true)

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    if (!onboardingDone) {
        EduFlyTheme(darkTheme = false) {
            OnboardingScreen(
                onFinish = {
                    scope.launch {
                        context.dataStore.edit { it[KEY_ONBOARDING_DONE] = true }
                    }
                }
            )
        }
        return
    }

    val user = currentUser
    if (user == null) {
        EduFlyTheme(darkTheme = false) {
            AuthScreen(
                onAuthSuccess = {
                    currentUser = Firebase.auth.currentUser
                }
            )
        }
    } else {
        key(user.uid) {
            AuthenticatedEduFlyShell(
                currentUserId = user.uid,
                userEmail = user.email.orEmpty(),
                userDisplayName = user.displayName.orEmpty()
            )
        }
    }
}

@Composable
private fun AuthenticatedEduFlyShell(
    currentUserId: String,
    userEmail: String,
    userDisplayName: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val viewModel: EduFlyViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val dbId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                EduFlyViewModel(
                    repository = EduFlyRepository(db),
                    aiTutor = AiTutorRepository(),
                    currentUserId = currentUserId
                )
            }
        }
    )

    val profileState by viewModel.userProfileState.collectAsStateWithLifecycle()
    val chaptersState by viewModel.chaptersState.collectAsStateWithLifecycle()
    val quizzesState by viewModel.quizzesState.collectAsStateWithLifecycle()
    val experimentsState by viewModel.experimentsState.collectAsStateWithLifecycle()
    val redstoneState by viewModel.redstonePostsState.collectAsStateWithLifecycle()
    val leaderboardState by viewModel.leaderboardState.collectAsStateWithLifecycle()
    val announcementsState by viewModel.announcementsState.collectAsStateWithLifecycle()
    val codingState by viewModel.codingProjectsState.collectAsStateWithLifecycle()
    val quizResultsState by viewModel.quizResultsState.collectAsStateWithLifecycle()
    val allUsersState by viewModel.allUsersForOwnerState.collectAsStateWithLifecycle()
    val activeComments by viewModel.activePostCommentsState.collectAsStateWithLifecycle()

    val aiDoubtState by viewModel.aiDoubtState.collectAsStateWithLifecycle()
    val aiSimplerState by viewModel.aiSimplerState.collectAsStateWithLifecycle()
    val aiHomeworkState by viewModel.aiHomeworkState.collectAsStateWithLifecycle()

    val fallbackProfile = remember(currentUserId, userEmail, userDisplayName) {
        UserProfile(
            userId = currentUserId,
            displayName = userDisplayName.ifBlank { "Golden Learner" },
            email = userEmail,
            role = if (userEmail.equals(OWNER_ADMIN_EMAIL, ignoreCase = true)) "owner" else "student"
        )
    }

    val profile = (profileState as? UiState.Success)?.data ?: fallbackProfile
    val chapters = (chaptersState as? UiState.Success)?.data ?: SampleCurriculum.chapters
    val quizzes = (quizzesState as? UiState.Success)?.data ?: SampleCurriculum.quizzes
    val experiments = (experimentsState as? UiState.Success)?.data ?: SampleCurriculum.experiments
    val posts = (redstoneState as? UiState.Success)?.data ?: SampleCurriculum.sampleRedstonePosts
    val leaderboard = (leaderboardState as? UiState.Success)?.data ?: emptyList()
    val announcements = (announcementsState as? UiState.Success)?.data ?: SampleCurriculum.sampleAnnouncements
    val codingProjects = (codingState as? UiState.Success)?.data ?: SampleCurriculum.codingLessons
    val quizResults = (quizResultsState as? UiState.Success)?.data ?: emptyList()
    val allUsers = (allUsersState as? UiState.Success)?.data ?: emptyList()

    var selectedTab by remember { mutableStateOf(MainTab.HOME) }
    var subScreen by remember { mutableStateOf<SubScreen>(SubScreen.None) }
    var learnSubjectFilter by remember { mutableStateOf<String?>(null) }
    var labInitialMode by remember { mutableIntStateOf(0) }
    var showSpinWheel by remember { mutableStateOf(false) }
    var showAnnouncements by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) {
        viewModel.toastMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val todayKey = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    val isWideScreen = LocalConfiguration.current.screenWidthDp >= 600

    EduFlyTheme(darkTheme = profile.darkMode) {
        if (profile.banned) {
            Surface(modifier = Modifier.fillMaxSize()) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(24.dp)) {
                    Text(
                        "Your EduFly account is currently paused by the Owner Admin. Please contact your school or parent.",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
            return@EduFlyTheme
        }

        if (showSpinWheel) {
            SpinWheelDialog(
                alreadySpunToday = profile.dailySpinDate == todayKey,
                onSpinClaim = { reward -> viewModel.claimSpinWheel(profile, todayKey, reward) },
                onDismiss = { showSpinWheel = false }
            )
        }

        if (showAnnouncements) {
            AnnouncementsDialog(
                announcements = announcements,
                onDismiss = { showAnnouncements = false }
            )
        }

        if (subScreen != SubScreen.None) {
            BackHandler { subScreen = SubScreen.None }
            when (val current = subScreen) {
                is SubScreen.ChapterDetail -> {
                    val linkedQuiz = quizzes.firstOrNull { it.chapterId == current.chapter.id }
                        ?: quizzes.firstOrNull()
                    ChapterDetailScreen(
                        chapter = current.chapter,
                        quiz = linkedQuiz,
                        profile = profile,
                        simplerAiState = aiSimplerState,
                        onToggleBookmark = { viewModel.toggleBookmark(profile, current.chapter.id) },
                        onMarkComplete = { viewModel.markChapterComplete(profile, current.chapter.id) },
                        onSubmitQuiz = { q, correct -> viewModel.submitQuizResult(profile, q, correct) },
                        onAskSimplerAi = { topic, prompt, ans -> viewModel.explainQuizSimpler(topic, prompt, ans) },
                        onClearSimplerAi = { viewModel.clearSimplerExplanation() },
                        onBack = { subScreen = SubScreen.None }
                    )
                }
                SubScreen.AiTutor -> {
                    AiTutorAndHomeworkScreen(
                        profile = profile,
                        doubtState = aiDoubtState,
                        homeworkState = aiHomeworkState,
                        onAskDoubt = { q -> viewModel.askAiDoubt(q, profile.studentClass, profile.hinglishMode) },
                        onSolveHomeworkBitmap = { bmp, note -> viewModel.solveHomeworkFromBitmap(bmp, note) },
                        onBack = { subScreen = SubScreen.None }
                    )
                }
                SubScreen.OwnerAdmin -> {
                    OwnerAdminScreen(
                        profile = profile,
                        allUsers = allUsers,
                        chapters = chapters,
                        quizzes = quizzes,
                        redstonePosts = posts,
                        announcements = announcements,
                        onSaveChapter = { viewModel.adminSaveChapter(it) },
                        onDeleteChapter = { viewModel.adminDeleteChapter(it) },
                        onSaveQuiz = { viewModel.adminSaveQuiz(it) },
                        onDeleteQuiz = { viewModel.adminDeleteQuiz(it) },
                        onModeratePost = { id, status, pin, feat -> viewModel.adminModeratePost(id, status, pin, feat) },
                        onDeletePost = { viewModel.adminDeletePost(it) },
                        onSetUserBanned = { uid, ban -> viewModel.adminSetUserBanned(uid, ban) },
                        onPublishAnnouncement = { t, m, k, s, sub -> viewModel.adminPublishAnnouncement(t, m, k, s, sub) },
                        onDeleteAnnouncement = { viewModel.adminDeleteAnnouncement(it) },
                        onBack = { subScreen = SubScreen.None }
                    )
                }
                SubScreen.None -> Unit
            }
            return@EduFlyTheme
        }

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (!isWideScreen) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 8.dp
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { selectedTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = DarkChocolateBrown,
                                    selectedTextColor = DarkChocolateBrown,
                                    indicatorColor = GoldenYellow,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(tab.tag)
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
                if (isWideScreen) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { selectedTab = tab },
                                icon = { Icon(tabIcon(tab, selected), contentDescription = tab.label) },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = DarkChocolateBrown,
                                    indicatorColor = GoldenYellow
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    if (profileState is UiState.Loading && chaptersState is UiState.Loading) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = DeepGolden)
                        }
                    } else {
                        when (selectedTab) {
                            MainTab.HOME -> HomeScreen(
                                profile = profile,
                                chapters = chapters,
                                leaderboard = leaderboard,
                                redstonePosts = posts,
                                announcements = announcements,
                                onOpenChapter = { ch -> subScreen = SubScreen.ChapterDetail(ch) },
                                onSelectCategorySubject = { sub ->
                                    learnSubjectFilter = sub
                                    selectedTab = MainTab.LEARN
                                },
                                onOpenLabs = {
                                    labInitialMode = 0
                                    selectedTab = MainTab.LAB
                                },
                                onOpenCoding = {
                                    labInitialMode = 1
                                    selectedTab = MainTab.LAB
                                },
                                onOpenAiTutor = { subScreen = SubScreen.AiTutor },
                                onOpenRedstone = { selectedTab = MainTab.REDSTONE },
                                onOpenSpinWheel = { showSpinWheel = true },
                                onOpenAnnouncements = { showAnnouncements = true },
                                onOpenOwnerAdmin = { subScreen = SubScreen.OwnerAdmin },
                                onClaimDailyChallenge = { dKey, ok -> viewModel.claimDailyChallenge(profile, dKey, ok) }
                            )
                            MainTab.LEARN -> LearnScreen(
                                profile = profile,
                                chapters = chapters,
                                initialSubject = learnSubjectFilter,
                                onOpenChapter = { ch -> subScreen = SubScreen.ChapterDetail(ch) },
                                onOpenAiTutor = { subScreen = SubScreen.AiTutor }
                            )
                            MainTab.LAB -> ExperimentAndCodingScreen(
                                profile = profile,
                                experiments = experiments,
                                codingProjects = codingProjects,
                                initialMode = labInitialMode,
                                onUploadExperimentToRedstone = { title, steps ->
                                    viewModel.publishRedstonePost(profile, title, steps, "experiment")
                                },
                                onSaveCodingProject = { title, lang, code, out ->
                                    viewModel.saveCodingProject(profile, title, lang, code, out)
                                },
                                onShareCodeToRedstone = { title, lang, code ->
                                    viewModel.publishRedstonePost(
                                        profile = profile,
                                        title = title,
                                        description = "Built this $lang project in EduFly Coding Corner!",
                                        postType = "code",
                                        codeSnippet = code,
                                        codeLanguage = lang
                                    )
                                }
                            )
                            MainTab.REDSTONE -> RedstoneScreen(
                                profile = profile,
                                posts = posts,
                                activeComments = activeComments,
                                onSelectPostComments = { id -> viewModel.selectPostForComments(id) },
                                onPublishPost = { t, d, type, code, lang, img ->
                                    viewModel.publishRedstonePost(profile, t, d, type, code, lang, img)
                                },
                                onToggleLike = { post -> viewModel.toggleLikePost(post) },
                                onAddComment = { post, txt -> viewModel.addComment(profile, post, txt) },
                                onReportPost = { post -> viewModel.reportPost(post) }
                            )
                            MainTab.PROFILE -> ProfileScreen(
                                profile = profile,
                                quizResults = quizResults,
                                onUpdateProfile = { name, cls, board, school, avatar, age ->
                                    viewModel.updateProfile(name, cls, board, school, avatar, age)
                                },
                                onTogglePreferences = { h, d, limit ->
                                    viewModel.togglePreferences(h, d, limit)
                                },
                                onOpenOwnerAdmin = { subScreen = SubScreen.OwnerAdmin },
                                onSignOut = {
                                    signOutUser(credentialManager, scope)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun tabIcon(tab: MainTab, selected: Boolean) = when (tab) {
    MainTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
    MainTab.LEARN -> if (selected) Icons.Filled.MenuBook else Icons.Outlined.MenuBook
    MainTab.LAB -> if (selected) Icons.Filled.Science else Icons.Outlined.Science
    MainTab.REDSTONE -> if (selected) Icons.Filled.DynamicFeed else Icons.Outlined.DynamicFeed
    MainTab.PROFILE -> if (selected) Icons.Filled.Person else Icons.Outlined.Person
}
