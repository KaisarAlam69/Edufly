package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.speech.tts.TextToSpeech
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AiResponseState
import com.example.model.ALL_BOARDS
import com.example.model.ALL_CLASSES
import com.example.model.ALL_SUBJECTS
import com.example.model.Chapter
import com.example.model.Quiz
import com.example.model.UserProfile
import com.example.ui.components.ButteryTipBanner
import com.example.ui.components.GoldenGradientButton
import com.example.ui.theme.ButterErrorBg
import com.example.ui.theme.ButterSuccess
import com.example.ui.theme.ButterSuccessBg
import com.example.ui.theme.DarkChocolateBrown
import com.example.ui.theme.DeepGolden
import com.example.ui.theme.GoldenYellow
import com.example.ui.theme.SoftOrange
import com.example.ui.theme.WarmButter
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun LearnScreen(
    profile: UserProfile,
    chapters: List<Chapter>,
    initialSubject: String?,
    onOpenChapter: (Chapter) -> Unit,
    onOpenAiTutor: () -> Unit
) {
    var selectedClass by remember { mutableIntStateOf(profile.studentClass) }
    var selectedBoard by remember { mutableStateOf("All") }
    var selectedSubject by remember(initialSubject) { mutableStateOf(initialSubject ?: "All") }
    var showAllClasses by remember { mutableStateOf(true) }

    val filtered = remember(chapters, selectedClass, selectedBoard, selectedSubject, showAllClasses) {
        chapters.filter { ch ->
            (showAllClasses || ch.studentClass == selectedClass) &&
                (selectedBoard == "All" || ch.board.equals(selectedBoard, ignoreCase = true)) &&
                (selectedSubject == "All" || ch.subject.equals(selectedSubject, ignoreCase = true))
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("1-Hour Mastery Library", style = MaterialTheme.typography.headlineMedium)
                    Text("Class 6 to 12 • Understand fast by logic", style = MaterialTheme.typography.bodySmall)
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = GoldenYellow,
                    modifier = Modifier.clickable(onClick = onOpenAiTutor)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = DarkChocolateBrown, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("AI Tutor", style = MaterialTheme.typography.labelMedium, color = DarkChocolateBrown, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Class selector
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = showAllClasses,
                    onClick = { showAllClasses = true },
                    label = { Text("All Classes") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldenYellow)
                )
                ALL_CLASSES.forEach { cls ->
                    FilterChip(
                        selected = !showAllClasses && selectedClass == cls,
                        onClick = {
                            showAllClasses = false
                            selectedClass = cls
                        },
                        label = { Text("Class $cls") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldenYellow)
                    )
                }
            }
        }

        // Board chips
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                (listOf("All") + ALL_BOARDS).forEach { board ->
                    FilterChip(
                        selected = selectedBoard == board,
                        onClick = { selectedBoard = board },
                        label = { Text(board) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = WarmButter)
                    )
                }
            }
        }

        // Subject chips
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                (listOf("All") + ALL_SUBJECTS).forEach { subject ->
                    FilterChip(
                        selected = selectedSubject == subject,
                        onClick = { selectedSubject = subject },
                        label = { Text(subject) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldenYellow)
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                ButteryTipBanner("No chapters match this filter yet! Try tapping 'All Classes' or ask Buttery AI Tutor about any topic.")
            }
        } else {
            items(filtered, key = { it.id }) { ch ->
                val done = ch.id in profile.completedChapters
                val bookmarked = ch.id in profile.bookmarkedChapters
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenChapter(ch) }
                        .testTag("chapter_card_${ch.id}")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = WarmButter
                            ) {
                                Text(
                                    "Class ${ch.studentClass} • ${ch.subject} • ${ch.board}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DarkChocolateBrown,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (done) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = "Completed", tint = ButterSuccess)
                                }
                                if (bookmarked) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(Icons.Filled.Bookmark, contentDescription = "Bookmarked", tint = SoftOrange)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(ch.title, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(ch.topicSummary, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ChapterDetailScreen(
    chapter: Chapter,
    quiz: Quiz?,
    profile: UserProfile,
    simplerAiState: AiResponseState,
    onToggleBookmark: () -> Unit,
    onMarkComplete: () -> Unit,
    onSubmitQuiz: (Quiz, Int) -> Unit,
    onAskSimplerAi: (String, String, String) -> Unit,
    onClearSimplerAi: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Story", "Learn", "Experiment", "Practice", "Coding", "Notes")
    val isBookmarked = chapter.id in profile.bookmarkedChapters
    val isCompleted = chapter.id in profile.completedChapters
    var showCertificate by remember { mutableStateOf(false) }

    // Android TextToSpeech for Voice Read Aloud (zero permissions)
    var ttsReady by remember { mutableStateOf(false) }
    var isSpeaking by remember { mutableStateOf(false) }
    val tts = remember {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engine?.language = Locale.US
                ttsReady = true
            }
        }
        engine
    }
    DisposableEffect(Unit) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    if (showCertificate) {
        GoldenCertificateDialog(
            studentName = profile.displayName.ifBlank { "Golden Student" },
            chapterTitle = chapter.title,
            studentClass = chapter.studentClass,
            onDismiss = { showCertificate = false }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(chapter.title, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                        Text(
                            "Class ${chapter.studentClass} • ${chapter.subject}",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        if (isSpeaking) {
                            tts.stop()
                            isSpeaking = false
                        } else if (ttsReady) {
                            val textToRead = "${chapter.title}. ${chapter.magicStory}. ${chapter.visualConcept}"
                            tts.speak(textToRead, TextToSpeech.QUEUE_FLUSH, null, "edufly_read")
                            isSpeaking = true
                        }
                    }) {
                        Icon(
                            if (isSpeaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Read Chapter Aloud"
                        )
                    }
                    IconButton(onClick = onToggleBookmark) {
                        Icon(
                            if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = "Bookmark Chapter",
                            tint = if (isBookmarked) SoftOrange else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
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
                        text = { Text(title, style = MaterialTheme.typography.labelLarge) }
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        ButteryTipBanner("Step 1: 2-Minute Magic Story! Sit back and imagine the scene.")
                        SectionCard("Magic Story", chapter.magicStory)
                    }
                    1 -> {
                        ButteryTipBanner("Step 2 & 3: Visual Concept + Logic Builder! See WHY it works.")
                        SectionCard("5-Min Visual Concept", chapter.visualConcept)
                        SectionCard("10-Min Logic Builder", chapter.logicBuilder)
                        if (chapter.videoUrl.isNotBlank()) {
                            OutlinedButton(
                                onClick = {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(chapter.videoUrl))
                                    context.startActivity(intent)
                                },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Filled.PlayCircle, contentDescription = null, tint = SoftOrange)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Watch Concept Video")
                            }
                        }
                    }
                    2 -> {
                        ButteryTipBanner("Step 4: 15-Minute Hands-On Experiment! Try safely with parent permission.")
                        SectionCard(chapter.experimentTitle, chapter.experimentSteps)
                    }
                    3 -> {
                        if (quiz != null) {
                            InteractiveQuizSection(
                                chapterTitle = chapter.title,
                                quiz = quiz,
                                simplerAiState = simplerAiState,
                                onQuizCompleted = { score -> onSubmitQuiz(quiz, score) },
                                onAskSimpler = onAskSimplerAi,
                                onClearSimpler = onClearSimplerAi
                            )
                        } else {
                            ButteryTipBanner("No quiz linked yet — check back soon!")
                        }
                    }
                    4 -> {
                        ButteryTipBanner("Step 6: 10-Minute Coding Corner! See how code models this concept.")
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = DarkChocolateBrown),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = chapter.codingCorner.ifBlank { "print('Learning ${chapter.subject} with EduFly!')" },
                                fontFamily = FontFamily.Monospace,
                                color = WarmButter,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                    5 -> {
                        ButteryTipBanner("Step 7: 3-Minute Golden Revision, Mind Map & PYQ!")
                        SectionCard("One-Page Golden Revision", chapter.goldenRevision)
                        if (chapter.mindMapNodes.isNotEmpty()) {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("Chapter Mind Map", style = MaterialTheme.typography.titleSmall)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        chapter.mindMapNodes.forEach { node ->
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = WarmButter,
                                                border = BorderStroke(1.dp, DeepGolden)
                                            ) {
                                                Text(
                                                    text = node,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = DarkChocolateBrown,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        if (chapter.notesContent.isNotBlank()) {
                            SectionCard("Downloadable Study Notes", chapter.notesContent)
                        }
                        if (chapter.pyqQuestion.isNotBlank()) {
                            SectionCard(
                                "Previous Year Exam Question",
                                "Q: ${chapter.pyqQuestion}\n\nGolden Solution: ${chapter.pyqSolution}"
                            )
                        }
                    }
                }

                // Bottom Completion & Certificate Bar
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GoldenGradientButton(
                        text = if (isCompleted) "Chapter Mastered ✓" else "Complete Chapter (+100 XP)",
                        enabled = !isCompleted,
                        onClick = onMarkComplete,
                        modifier = Modifier.weight(1f),
                        testTag = "complete_chapter_button"
                    )
                    if (isCompleted) {
                        Button(
                            onClick = { showCertificate = true },
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DarkChocolateBrown,
                                contentColor = GoldenYellow
                            ),
                            modifier = Modifier.height(50.dp)
                        ) {
                            Icon(Icons.Filled.EmojiEvents, contentDescription = "Certificate")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Certificate")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionCard(title: String, body: String) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = SoftOrange)
            Spacer(modifier = Modifier.height(8.dp))
            Text(body, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun InteractiveQuizSection(
    chapterTitle: String,
    quiz: Quiz,
    simplerAiState: AiResponseState,
    onQuizCompleted: (Int) -> Unit,
    onAskSimpler: (String, String, String) -> Unit,
    onClearSimpler: () -> Unit
) {
    var qIndex by remember(quiz.id) { mutableIntStateOf(0) }
    var selectedOpt by remember(quiz.id) { mutableIntStateOf(-1) }
    var answered by remember(quiz.id) { mutableStateOf(false) }
    var correctCount by remember(quiz.id) { mutableIntStateOf(0) }
    var finished by remember(quiz.id) { mutableStateOf(false) }
    var secondsLeft by remember(quiz.id) { mutableIntStateOf(180) }

    LaunchedEffect(quiz.id, finished) {
        while (!finished && secondsLeft > 0) {
            delay(1000L)
            secondsLeft--
        }
    }

    if (finished) {
        val total = quiz.questions.size.coerceAtLeast(1)
        val pct = (correctCount * 100) / total
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(2.dp, GoldenYellow),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = DeepGolden, modifier = Modifier.size(52.dp))
                Spacer(modifier = Modifier.height(8.dp))
                Text("Golden Test Complete!", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Score: $correctCount / $total ($pct%)",
                    style = MaterialTheme.typography.titleLarge,
                    color = SoftOrange
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    if (pct >= 70) "Amazing job! Negative marking is OFF — you shined golden!"
                    else "Great effort! Review Buttery's simpler examples and try again!",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(14.dp))
                GoldenGradientButton(
                    text = "Try Quiz Again",
                    onClick = {
                        qIndex = 0
                        selectedOpt = -1
                        answered = false
                        correctCount = 0
                        finished = false
                        secondsLeft = 180
                        onClearSimpler()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        return
    }

    val currentQ = quiz.questions[qIndex]
    val isRight = answered && selectedOpt == currentQ.correctIndex

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Quiz, contentDescription = null, tint = SoftOrange)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Q${qIndex + 1}/${quiz.questions.size} • ${currentQ.questionType}", style = MaterialTheme.typography.labelLarge)
                }
                Surface(shape = RoundedCornerShape(10.dp), color = WarmButter) {
                    Text(
                        "${secondsLeft / 60}:${(secondsLeft % 60).toString().padStart(2, '0')}",
                        style = MaterialTheme.typography.labelMedium,
                        color = DarkChocolateBrown,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text(currentQ.prompt, style = MaterialTheme.typography.titleMedium)

            currentQ.options.forEachIndexed { idx, opt ->
                val bg = when {
                    !answered && selectedOpt == idx -> WarmButter
                    answered && idx == currentQ.correctIndex -> ButterSuccessBg
                    answered && selectedOpt == idx && idx != currentQ.correctIndex -> ButterErrorBg
                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = bg,
                    border = if (selectedOpt == idx) BorderStroke(1.5.dp, DeepGolden) else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !answered) { selectedOpt = idx }
                ) {
                    Text(
                        text = opt,
                        style = MaterialTheme.typography.bodyLarge,
                        color = DarkChocolateBrown,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            if (!answered) {
                GoldenGradientButton(
                    text = "Check Answer",
                    enabled = selectedOpt >= 0,
                    onClick = {
                        answered = true
                        if (selectedOpt == currentQ.correctIndex) correctCount++
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isRight) ButterSuccessBg else ButterErrorBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            if (isRight) "Golden Correct! ⭐" else "Not quite — zero negative marks!",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (isRight) ButterSuccess else DarkChocolateBrown
                        )
                        Text(currentQ.explanation, style = MaterialTheme.typography.bodySmall, color = DarkChocolateBrown)
                    }
                }

                if (!isRight) {
                    OutlinedButton(
                        onClick = {
                            val correctLabel = currentQ.options.getOrElse(currentQ.correctIndex) { "" }
                            onAskSimpler(chapterTitle, currentQ.prompt, correctLabel)
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = SoftOrange)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Explain Even Simpler with AI Buttery!")
                    }
                    AiStateCard(simplerAiState)
                }

                Button(
                    onClick = {
                        onClearSimpler()
                        if (qIndex < quiz.questions.lastIndex) {
                            qIndex++
                            selectedOpt = -1
                            answered = false
                        } else {
                            finished = true
                            onQuizCompleted(correctCount)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldenYellow, contentColor = DarkChocolateBrown),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (qIndex < quiz.questions.lastIndex) "Next Question" else "Finish & Claim Rewards",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
