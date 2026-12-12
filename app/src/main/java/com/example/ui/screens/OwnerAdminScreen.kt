package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.model.ALL_BOARDS
import com.example.model.ALL_CLASSES
import com.example.model.ALL_SUBJECTS
import com.example.model.Announcement
import com.example.model.Chapter
import com.example.model.OWNER_ADMIN_EMAIL
import com.example.model.OWNER_DISPLAY_NAME
import com.example.model.Quiz
import com.example.model.QuizQuestion
import com.example.model.RedstonePost
import com.example.model.UserProfile
import com.example.ui.components.GoldenGradientButton
import com.example.ui.theme.ButterError
import com.example.ui.theme.ButterErrorBg
import com.example.ui.theme.ButterSuccess
import com.example.ui.theme.ButterSuccessBg
import com.example.ui.theme.DarkChocolateBrown
import com.example.ui.theme.DeepGolden
import com.example.ui.theme.GoldenYellow
import com.example.ui.theme.SoftOrange
import com.example.ui.theme.WarmButter
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnerAdminScreen(
    profile: UserProfile,
    allUsers: List<UserProfile>,
    chapters: List<Chapter>,
    quizzes: List<Quiz>,
    redstonePosts: List<RedstonePost>,
    announcements: List<Announcement>,
    onSaveChapter: (Chapter) -> Unit,
    onDeleteChapter: (String) -> Unit,
    onSaveQuiz: (Quiz) -> Unit,
    onDeleteQuiz: (String) -> Unit,
    onModeratePost: (String, String, Boolean, Boolean) -> Unit,
    onDeletePost: (String) -> Unit,
    onSetUserBanned: (String, Boolean) -> Unit,
    onPublishAnnouncement: (String, String, String, String, String) -> Unit,
    onDeleteAnnouncement: (String) -> Unit,
    onBack: () -> Unit
) {
    val authEmail = Firebase.auth.currentUser?.email
    val isVerifiedOwner = profile.email.equals(OWNER_ADMIN_EMAIL, ignoreCase = true) &&
        authEmail.equals(OWNER_ADMIN_EMAIL, ignoreCase = true)

    if (!isVerifiedOwner) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Restricted Area") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(shape = RoundedCornerShape(24.dp)) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = ButterError, modifier = Modifier.size(56.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Owner Super Admin Only", style = MaterialTheme.typography.titleLarge)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "Only $OWNER_ADMIN_EMAIL can access the EduFly Owner Admin Panel.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Analytics", "Curriculum", "Quizzes", "Redstone", "Users & Alerts")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.img_golden_crown),
                            contentDescription = "Owner Crown",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Owner Super Admin", style = MaterialTheme.typography.titleMedium, color = GoldenYellow)
                            Text(OWNER_DISPLAY_NAME, style = MaterialTheme.typography.labelSmall, color = WarmButter)
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = GoldenYellow)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkChocolateBrown)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = DarkChocolateBrown,
                edgePadding = 12.dp
            ) {
                tabs.forEachIndexed { idx, title ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(title, style = MaterialTheme.typography.labelLarge) },
                        modifier = Modifier.testTag("admin_tab_$idx")
                    )
                }
            }

            when (selectedTab) {
                0 -> AdminAnalyticsTab(allUsers, chapters, quizzes, redstonePosts)
                1 -> AdminChaptersTab(chapters, onSaveChapter, onDeleteChapter)
                2 -> AdminQuizzesTab(chapters, quizzes, onSaveQuiz, onDeleteQuiz)
                3 -> AdminRedstoneModerationTab(redstonePosts, onModeratePost, onDeletePost)
                4 -> AdminUsersAndAnnouncementsTab(
                    users = allUsers,
                    announcements = announcements,
                    onSetUserBanned = onSetUserBanned,
                    onPublishAnnouncement = onPublishAnnouncement,
                    onDeleteAnnouncement = onDeleteAnnouncement
                )
            }
        }
    }
}

@Composable
private fun AdminAnalyticsTab(
    users: List<UserProfile>,
    chapters: List<Chapter>,
    quizzes: List<Quiz>,
    posts: List<RedstonePost>
) {
    val totalStudents = users.count { !it.ownerAdmin() }
    val activeLearners = users.count { it.xp > 50 }
    val pendingPosts = posts.count { it.status == "pending" }
    val totalXp = users.sumOf { it.xp }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Analytics, contentDescription = null, tint = SoftOrange)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Live Platform Analytics", style = MaterialTheme.typography.titleLarge)
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                AdminMetricCard("Total Students", "$totalStudents", Modifier.weight(1f))
                AdminMetricCard("Active Today", "$activeLearners", Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                AdminMetricCard("Chapters Live", "${chapters.size}", Modifier.weight(1f))
                AdminMetricCard("Quizzes Live", "${quizzes.size}", Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                AdminMetricCard("Pending Posts", "$pendingPosts", Modifier.weight(1f))
                AdminMetricCard("Platform XP", "$totalXp", Modifier.weight(1f))
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Curriculum Coverage by Class (6–12)", style = MaterialTheme.typography.titleMedium)
                    ALL_CLASSES.forEach { cls ->
                        val count = chapters.count { it.studentClass == cls }
                        val ratio = (count.toFloat() / chapters.size.coerceAtLeast(1)).coerceIn(0.05f, 1f)
                        Column {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Class $cls", style = MaterialTheme.typography.labelMedium)
                                Text("$count chapters", style = MaterialTheme.typography.labelSmall)
                            }
                            LinearProgressIndicator(
                                progress = { ratio },
                                color = GoldenYellow,
                                trackColor = WarmButter.copy(alpha = 0.4f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminMetricCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, WarmButter),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(value, style = MaterialTheme.typography.headlineMedium, color = SoftOrange)
            Text(title, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun AdminChaptersTab(
    chapters: List<Chapter>,
    onSaveChapter: (Chapter) -> Unit,
    onDeleteChapter: (String) -> Unit
) {
    var editingChapter by remember { mutableStateOf<Chapter?>(null) }
    var showCreate by remember { mutableStateOf(false) }

    if (showCreate || editingChapter != null) {
        ChapterEditorDialog(
            initial = editingChapter ?: Chapter(),
            onDismiss = { showCreate = false; editingChapter = null },
            onSave = { ch ->
                onSaveChapter(ch)
                showCreate = false
                editingChapter = null
            }
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            GoldenGradientButton(
                text = "+ Add New 1-Hour Mastery Chapter",
                onClick = { showCreate = true },
                modifier = Modifier.fillMaxWidth(),
                testTag = "admin_add_chapter_button"
            )
        }
        items(chapters, key = { it.id }) { ch ->
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.MenuBook, contentDescription = null, tint = DeepGolden)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(ch.title, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Class ${ch.studentClass} • ${ch.subject} • ${ch.board}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    IconButton(onClick = { editingChapter = ch }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit Chapter")
                    }
                    if (!ch.id.startsWith("ch_")) {
                        IconButton(onClick = { onDeleteChapter(ch.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete Chapter", tint = ButterError)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChapterEditorDialog(
    initial: Chapter,
    onDismiss: () -> Unit,
    onSave: (Chapter) -> Unit
) {
    var title by remember { mutableStateOf(initial.title) }
    var studentClass by remember { mutableIntStateOf(initial.studentClass) }
    var board by remember { mutableStateOf(initial.board) }
    var subject by remember { mutableStateOf(initial.subject) }
    var summary by remember { mutableStateOf(initial.topicSummary) }
    var story by remember { mutableStateOf(initial.magicStory) }
    var concept by remember { mutableStateOf(initial.visualConcept) }
    var logic by remember { mutableStateOf(initial.logicBuilder) }
    var expTitle by remember { mutableStateOf(initial.experimentTitle) }
    var expSteps by remember { mutableStateOf(initial.experimentSteps) }
    var coding by remember { mutableStateOf(initial.codingCorner) }
    var revision by remember { mutableStateOf(initial.goldenRevision) }
    var videoUrl by remember { mutableStateOf(initial.videoUrl) }
    var notes by remember { mutableStateOf(initial.notesContent) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    if (initial.id.isBlank()) "Add Chapter" else "Edit Chapter",
                    style = MaterialTheme.typography.titleLarge
                )
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Chapter Title") }, modifier = Modifier.fillMaxWidth())

                Text("Class", style = MaterialTheme.typography.labelMedium)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ALL_CLASSES.forEach { cls ->
                        FilterChip(
                            selected = studentClass == cls,
                            onClick = { studentClass = cls },
                            label = { Text("$cls") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldenYellow)
                        )
                    }
                }

                Text("Board", style = MaterialTheme.typography.labelMedium)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ALL_BOARDS.forEach { b ->
                        FilterChip(
                            selected = board == b,
                            onClick = { board = b },
                            label = { Text(b) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldenYellow)
                        )
                    }
                }

                Text("Subject", style = MaterialTheme.typography.labelMedium)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ALL_SUBJECTS.forEach { sub ->
                        FilterChip(
                            selected = subject == sub,
                            onClick = { subject = sub },
                            label = { Text(sub) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldenYellow)
                        )
                    }
                }

                OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("Topic Summary") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = story, onValueChange = { story = it }, label = { Text("Step 1: 2-Min Magic Story") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = concept, onValueChange = { concept = it }, label = { Text("Step 2: Visual Concept") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = logic, onValueChange = { logic = it }, label = { Text("Step 3: Logic Builder") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = expTitle, onValueChange = { expTitle = it }, label = { Text("Step 4: Experiment Title") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = expSteps, onValueChange = { expSteps = it }, label = { Text("Experiment Steps") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = coding, onValueChange = { coding = it }, label = { Text("Coding Corner Snippet") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = revision, onValueChange = { revision = it }, label = { Text("Golden Revision Notes") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = videoUrl, onValueChange = { videoUrl = it }, label = { Text("Video URL (YouTube/Stream)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("PDF / Study Notes Text") }, minLines = 2, modifier = Modifier.fillMaxWidth())

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Cancel") }
                    Button(
                        onClick = {
                            if (title.isNotBlank() && story.length >= 5) {
                                onSave(
                                    initial.copy(
                                        title = title,
                                        studentClass = studentClass,
                                        board = board,
                                        subject = subject,
                                        topicSummary = summary.ifBlank { title },
                                        magicStory = story,
                                        visualConcept = concept.ifBlank { summary },
                                        logicBuilder = logic.ifBlank { concept.ifBlank { story } },
                                        experimentTitle = expTitle.ifBlank { "$title Lab" },
                                        experimentSteps = expSteps.ifBlank { "Observe and test safely." },
                                        codingCorner = coding,
                                        goldenRevision = revision.ifBlank { summary.ifBlank { title } },
                                        videoUrl = videoUrl,
                                        notesContent = notes,
                                        published = true
                                    )
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldenYellow, contentColor = DarkChocolateBrown),
                        modifier = Modifier.weight(1f)
                    ) { Text("Save Chapter", fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
private fun AdminQuizzesTab(
    chapters: List<Chapter>,
    quizzes: List<Quiz>,
    onSaveQuiz: (Quiz) -> Unit,
    onDeleteQuiz: (String) -> Unit
) {
    var showCreate by remember { mutableStateOf(false) }

    if (showCreate) {
        QuizCreatorDialog(
            chapters = chapters,
            onDismiss = { showCreate = false },
            onSave = { q ->
                onSaveQuiz(q)
                showCreate = false
            }
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            GoldenGradientButton(
                text = "+ Create New Quiz / Live Test",
                onClick = { showCreate = true },
                modifier = Modifier.fillMaxWidth(),
                testTag = "admin_add_quiz_button"
            )
        }
        items(quizzes, key = { it.id }) { q ->
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Quiz, contentDescription = null, tint = SoftOrange)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(q.title, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Class ${q.studentClass} • ${q.subject} • ${q.questions.size} Qs (${q.quizType})",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    if (!q.id.startsWith("quiz_ch_")) {
                        IconButton(onClick = { onDeleteQuiz(q.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete Quiz", tint = ButterError)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizCreatorDialog(
    chapters: List<Chapter>,
    onDismiss: () -> Unit,
    onSave: (Quiz) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var studentClass by remember { mutableIntStateOf(6) }
    var subject by remember { mutableStateOf("Science") }
    var quizType by remember { mutableStateOf("chapter") }
    var selectedChapterId by remember { mutableStateOf(chapters.firstOrNull()?.id ?: "general") }

    val addedQuestions = remember { mutableStateListOf<QuizQuestion>() }
    var qPrompt by remember { mutableStateOf("") }
    var opt1 by remember { mutableStateOf("") }
    var opt2 by remember { mutableStateOf("") }
    var opt3 by remember { mutableStateOf("") }
    var opt4 by remember { mutableStateOf("") }
    var correctIdx by remember { mutableIntStateOf(0) }
    var explanation by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Create Quiz / Mock Test", style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Quiz Title") }, modifier = Modifier.fillMaxWidth())

                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("chapter", "unit", "board_mock", "daily").forEach { t ->
                        FilterChip(
                            selected = quizType == t,
                            onClick = { quizType = t },
                            label = { Text(t) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldenYellow)
                        )
                    }
                }

                Text("Link Chapter", style = MaterialTheme.typography.labelMedium)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    chapters.take(10).forEach { ch ->
                        FilterChip(
                            selected = selectedChapterId == ch.id,
                            onClick = {
                                selectedChapterId = ch.id
                                studentClass = ch.studentClass
                                subject = ch.subject
                            },
                            label = { Text(ch.title.take(18)) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = WarmButter)
                        )
                    }
                }

                Text("Added Questions: ${addedQuestions.size}", style = MaterialTheme.typography.titleSmall, color = SoftOrange)
                OutlinedTextField(value = qPrompt, onValueChange = { qPrompt = it }, label = { Text("Question Prompt") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = opt1, onValueChange = { opt1 = it }, label = { Text("Option 1") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = opt2, onValueChange = { opt2 = it }, label = { Text("Option 2") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = opt3, onValueChange = { opt3 = it }, label = { Text("Option 3 (Optional)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = opt4, onValueChange = { opt4 = it }, label = { Text("Option 4 (Optional)") }, modifier = Modifier.fillMaxWidth())

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (0..3).forEach { i ->
                        FilterChip(
                            selected = correctIdx == i,
                            onClick = { correctIdx = i },
                            label = { Text("Ans ${i + 1}") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldenYellow)
                        )
                    }
                }
                OutlinedTextField(value = explanation, onValueChange = { explanation = it }, label = { Text("Instant Explanation") }, modifier = Modifier.fillMaxWidth())

                OutlinedButton(
                    onClick = {
                        val opts = listOf(opt1, opt2, opt3, opt4).map { it.trim() }.filter { it.isNotEmpty() }
                        if (qPrompt.isNotBlank() && opts.size >= 2) {
                            addedQuestions.add(
                                QuizQuestion(
                                    prompt = qPrompt.trim(),
                                    questionType = "MCQ",
                                    options = opts,
                                    correctIndex = correctIdx.coerceIn(0, opts.lastIndex),
                                    explanation = explanation.ifBlank { "Great job!" }
                                )
                            )
                            qPrompt = ""; opt1 = ""; opt2 = ""; opt3 = ""; opt4 = ""; explanation = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add Question to Quiz")
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Cancel") }
                    Button(
                        onClick = {
                            if (title.isNotBlank() && addedQuestions.isNotEmpty()) {
                                onSave(
                                    Quiz(
                                        chapterId = selectedChapterId,
                                        title = title,
                                        studentClass = studentClass,
                                        subject = subject,
                                        quizType = quizType,
                                        questions = addedQuestions.toList(),
                                        published = true
                                    )
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldenYellow, contentColor = DarkChocolateBrown),
                        modifier = Modifier.weight(1f)
                    ) { Text("Publish Quiz", fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
private fun AdminRedstoneModerationTab(
    posts: List<RedstonePost>,
    onModerate: (String, String, Boolean, Boolean) -> Unit,
    onDeletePost: (String) -> Unit
) {
    var filter by remember { mutableStateOf("pending") }
    val filtered = remember(posts, filter) {
        when (filter) {
            "pending" -> posts.filter { it.status == "pending" }
            "reported" -> posts.filter { it.reportCount > 0 }
            "approved" -> posts.filter { it.status == "approved" }
            else -> posts
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("pending" to "Pending", "reported" to "Reported", "approved" to "Approved", "all" to "All").forEach { (key, label) ->
                    FilterChip(
                        selected = filter == key,
                        onClick = { filter = key },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldenYellow)
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Text("No posts in '$filter' queue right now!", style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            items(filtered, key = { it.id }) { post ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${post.authorName} (Class ${post.authorClass})", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${post.status.uppercase()} • ${post.reportCount} reports",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (post.reportCount > 0) ButterError else SoftOrange
                            )
                        }
                        Text(post.title, style = MaterialTheme.typography.titleMedium)
                        Text(post.description, style = MaterialTheme.typography.bodySmall)

                        if (!post.id.startsWith("sample_")) {
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Button(
                                    onClick = { onModerate(post.id, "approved", post.pinned, post.featured) },
                                    colors = ButtonDefaults.buttonColors(containerColor = ButterSuccessBg, contentColor = ButterSuccess)
                                ) {
                                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Approve")
                                }
                                Button(
                                    onClick = { onModerate(post.id, "rejected", false, false) },
                                    colors = ButtonDefaults.buttonColors(containerColor = ButterErrorBg, contentColor = ButterError)
                                ) {
                                    Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Reject")
                                }
                                OutlinedButton(onClick = { onModerate(post.id, "approved", !post.pinned, post.featured) }) {
                                    Icon(Icons.Filled.PushPin, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (post.pinned) "Unpin" else "Pin")
                                }
                                OutlinedButton(onClick = { onModerate(post.id, "approved", post.pinned, !post.featured) }) {
                                    Icon(Icons.Filled.Star, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (post.featured) "Unfeature" else "Feature")
                                }
                                IconButton(onClick = { onDeletePost(post.id) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete Post", tint = ButterError)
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
private fun AdminUsersAndAnnouncementsTab(
    users: List<UserProfile>,
    announcements: List<Announcement>,
    onSetUserBanned: (String, Boolean) -> Unit,
    onPublishAnnouncement: (String, String, String, String, String) -> Unit,
    onDeleteAnnouncement: (String) -> Unit
) {
    var annTitle by remember { mutableStateOf("") }
    var annMessage by remember { mutableStateOf("") }
    var annKind by remember { mutableStateOf("announcement") }
    var annSchedule by remember { mutableStateOf("") }
    var annSubject by remember { mutableStateOf("All Subjects") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Campaign, contentDescription = null, tint = SoftOrange)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Post Announcement / Live Class / Banner", style = MaterialTheme.typography.titleMedium)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("announcement", "live_class", "banner").forEach { k ->
                            FilterChip(
                                selected = annKind == k,
                                onClick = { annKind = k },
                                label = { Text(k.replace("_", " ")) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldenYellow)
                            )
                        }
                    }
                    OutlinedTextField(value = annTitle, onValueChange = { annTitle = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = annMessage, onValueChange = { annMessage = it }, label = { Text("Message to All Students") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = annSchedule, onValueChange = { annSchedule = it }, label = { Text("Schedule Time (optional)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = annSubject, onValueChange = { annSubject = it }, label = { Text("Subject") }, modifier = Modifier.fillMaxWidth())

                    GoldenGradientButton(
                        text = "Publish Live Now",
                        onClick = {
                            if (annTitle.isNotBlank() && annMessage.isNotBlank()) {
                                onPublishAnnouncement(annTitle, annMessage, annKind, annSchedule, annSubject)
                                annTitle = ""; annMessage = ""; annSchedule = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "admin_publish_announcement"
                    )
                }
            }
        }

        items(announcements.filter { !it.id.startsWith("ann_") }, key = { it.id }) { ann ->
            Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(ann.title, style = MaterialTheme.typography.titleSmall)
                        Text("${ann.kind} • ${ann.message}", style = MaterialTheme.typography.bodySmall)
                    }
                    IconButton(onClick = { onDeleteAnnouncement(ann.id) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = ButterError)
                    }
                }
            }
        }

        item {
            Text("Manage Registered Users (${users.size})", style = MaterialTheme.typography.titleMedium)
        }

        items(users, key = { it.userId }) { u ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(u.displayName, style = MaterialTheme.typography.titleSmall)
                            if (u.ownerAdmin()) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(Icons.Filled.EmojiEvents, contentDescription = "Owner", tint = DeepGolden, modifier = Modifier.size(16.dp))
                            }
                        }
                        Text(u.email, style = MaterialTheme.typography.bodySmall)
                        Text("Class ${u.studentClass} • ${u.xp} XP • ${u.coins} Coins", style = MaterialTheme.typography.labelSmall, color = SoftOrange)
                    }
                    if (!u.ownerAdmin()) {
                        OutlinedButton(
                            onClick = { onSetUserBanned(u.userId, !u.banned) },
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = if (u.banned) ButterSuccess else ButterError
                            )
                        ) {
                            Icon(Icons.Filled.Block, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (u.banned) "Restore" else "Ban")
                        }
                    }
                }
            }
        }
    }
}
