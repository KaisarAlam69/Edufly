package com.example.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.AiResponseState
import com.example.model.Announcement
import com.example.model.UserProfile
import com.example.ui.components.ButteryTipBanner
import com.example.ui.components.GoldenGradientButton
import com.example.ui.theme.DarkChocolateBrown
import com.example.ui.theme.DeepGolden
import com.example.ui.theme.GoldenYellow
import com.example.ui.theme.LightButterCream
import com.example.ui.theme.SoftOrange
import com.example.ui.theme.WarmButter

@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    var page by remember { mutableIntStateOf(0) }
    val slides = listOf(
        Triple(
            "1. Learn Any Topic in 1 Hour",
            "Start with a funny 2-minute Magic Story, see visual diagrams, and understand the REAL logic—no boring memorizing!",
            R.drawable.img_hero_learn
        ),
        Triple(
            "2. Play, Experiment & Code",
            "Run virtual science experiments, test kitchen labs safely with parents, and build Python & Scratch projects!",
            R.drawable.img_lab_banner
        ),
        Triple(
            "3. Become a Golden Topper",
            "Earn XP, Golden Coins, Streak Flames, and Certificates. Share projects on kid-safe Redstone!",
            R.drawable.img_golden_crown
        )
    )
    val (title, body, imgRes) = slides[page]

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(LightButterCream, WarmButter.copy(alpha = 0.5f)))
            )
            .systemBarsPadding()
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                OutlinedButton(
                    onClick = onFinish,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.testTag("onboarding_skip")
                ) {
                    Text("Skip")
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                ) {
                    Image(
                        painter = painterResource(id = imgRes),
                        contentDescription = title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = DarkChocolateBrown,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyLarge,
                    color = DarkChocolateBrown.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(slides.size) { idx ->
                        Box(
                            modifier = Modifier
                                .size(width = if (idx == page) 26.dp else 10.dp, height = 10.dp)
                                .clip(CircleShape)
                                .background(if (idx == page) DeepGolden else WarmButter)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
                GoldenGradientButton(
                    text = if (page < slides.lastIndex) "Next Magic Step" else "Let's Shine Golden!",
                    onClick = {
                        if (page < slides.lastIndex) page++ else onFinish()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "onboarding_next"
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiTutorAndHomeworkScreen(
    profile: UserProfile,
    doubtState: AiResponseState,
    homeworkState: AiResponseState,
    onAskDoubt: (String) -> Unit,
    onSolveHomeworkBitmap: (Bitmap, String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var tab by remember { mutableIntStateOf(0) } // 0 = Doubt Solver, 1 = Homework Photo Helper
    var questionText by remember { mutableStateOf("") }
    var homeworkNote by remember { mutableStateOf("") }
    var pickedBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            pickedBitmap = loadScaledBitmap(context, uri)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Buttery AI Tutor", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ModePill("AI Doubt Solver", selected = tab == 0, modifier = Modifier.weight(1f)) {
                    tab = 0
                }
                ModePill("Homework Helper", selected = tab == 1, modifier = Modifier.weight(1f)) {
                    tab = 1
                }
            }

            if (tab == 0) {
                ButteryTipBanner(
                    "Ask me any Class ${profile.studentClass} question! I'll explain with a real-life butter example and simple steps."
                )

                OutlinedTextField(
                    value = questionText,
                    onValueChange = { questionText = it },
                    label = { Text("Type your doubt (e.g. Why is sky blue?)") },
                    shape = RoundedCornerShape(18.dp),
                    minLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_doubt_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Why does ice float?", "How does (a+b)² work?", "What is Ohm's Law?").forEach { quick ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    questionText = quick
                                    onAskDoubt(quick)
                                }
                        ) {
                            Text(
                                text = quick,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(8.dp),
                                maxLines = 2
                            )
                        }
                    }
                }

                Button(
                    onClick = { if (questionText.isNotBlank()) onAskDoubt(questionText) },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldenYellow,
                        contentColor = DarkChocolateBrown
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("ask_ai_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Ask Buttery Now", fontWeight = FontWeight.Bold)
                }

                AiStateCard(doubtState)
            } else {
                ButteryTipBanner(
                    "Pick a photo of your homework problem! I'll guide you step-by-step so YOU become a genius solver."
                )

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                        .testTag("pick_homework_photo")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val bmp = pickedBitmap
                        if (bmp != null) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "Selected homework photo",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(8.dp)
                            )
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    Icons.Filled.AddPhotoAlternate,
                                    contentDescription = "Choose Homework Photo",
                                    tint = DeepGolden,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    "Tap to Pick Homework Photo",
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = homeworkNote,
                    onValueChange = { homeworkNote = it },
                    label = { Text("Optional hint or question number") },
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        pickedBitmap?.let { onSolveHomeworkBitmap(it, homeworkNote) }
                    },
                    enabled = pickedBitmap != null,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldenYellow,
                        contentColor = DarkChocolateBrown
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("solve_homework_button")
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Show Step-by-Step Guide", fontWeight = FontWeight.Bold)
                }

                AiStateCard(homeworkState)
            }
        }
    }
}

@Composable
private fun ModePill(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (selected) GoldenYellow else MaterialTheme.colorScheme.surface,
        border = if (selected) null else androidx.compose.foundation.BorderStroke(1.dp, DeepGolden.copy(alpha = 0.4f)),
        modifier = modifier
            .height(48.dp)
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = DarkChocolateBrown,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

@Composable
fun AiStateCard(state: AiResponseState) {
    when (state) {
        AiResponseState.Idle -> Unit
        AiResponseState.Loading -> {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(color = DeepGolden, modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Buttery is thinking with golden logic...")
                }
            }
        }
        is AiResponseState.Streaming -> {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = state.text,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
        is AiResponseState.Success -> {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, GoldenYellow),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = SoftOrange)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "Buttery's Golden Explanation",
                            style = MaterialTheme.typography.titleSmall,
                            color = SoftOrange
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = state.text,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
        is AiResponseState.Error -> {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = state.message,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }
    }
}

@Composable
fun SpinWheelDialog(
    alreadySpunToday: Boolean,
    onSpinClaim: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val prizes = listOf(20, 35, 50, 75, 100, 150)
    var spunReward by remember { mutableStateOf<Int?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Daily Golden Spin", style = MaterialTheme.typography.titleLarge)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close")
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = CircleShape,
                    color = GoldenYellow.copy(alpha = 0.25f),
                    modifier = Modifier
                        .size(120.dp)
                        .border(4.dp, GoldenYellow, CircleShape)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (spunReward != null) {
                            Text(
                                text = "+$spunReward\nCoins!",
                                style = MaterialTheme.typography.titleLarge,
                                color = SoftOrange,
                                textAlign = TextAlign.Center
                            )
                        } else {
                            Icon(
                                Icons.Filled.Casino,
                                contentDescription = null,
                                tint = DeepGolden,
                                modifier = Modifier.size(56.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                if (alreadySpunToday && spunReward == null) {
                    Text(
                        "You already spun the Golden Wheel today! Come back tomorrow.",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else if (spunReward == null) {
                    GoldenGradientButton(
                        text = "Spin for Golden Coins!",
                        onClick = {
                            val reward = prizes.random()
                            spunReward = reward
                            onSpinClaim(reward)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "spin_wheel_button"
                    )
                } else {
                    Text(
                        "Yay! +$spunReward Golden Coins added to your wallet!",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleSmall,
                        color = SoftOrange
                    )
                }
            }
        }
    }
}

@Composable
fun AnnouncementsDialog(
    announcements: List<Announcement>,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = SoftOrange)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Announcements & Live", style = MaterialTheme.typography.titleLarge)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close")
                    }
                }

                announcements.forEach { ann ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = ann.kind.replace("_", " ").uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SoftOrange,
                                    fontWeight = FontWeight.Bold
                                )
                                if (ann.scheduleTime.isNotBlank()) {
                                    Text(
                                        text = ann.scheduleTime,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(ann.title, style = MaterialTheme.typography.titleSmall)
                            Text(ann.message, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GoldenCertificateDialog(
    studentName: String,
    chapterTitle: String,
    studentClass: Int,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = LightButterCream),
            border = androidx.compose.foundation.BorderStroke(3.dp, GoldenYellow),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_golden_crown),
                    contentDescription = "Golden Certificate Badge",
                    modifier = Modifier
                        .size(88.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    "CERTIFICATE OF GOLDEN MASTERY",
                    style = MaterialTheme.typography.labelLarge,
                    color = SoftOrange,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Awarded Proudly To",
                    style = MaterialTheme.typography.bodySmall,
                    color = DarkChocolateBrown
                )
                Text(
                    studentName,
                    style = MaterialTheme.typography.headlineMedium,
                    color = DarkChocolateBrown,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "For 100% mastering Class $studentClass chapter:",
                    style = MaterialTheme.typography.bodySmall,
                    color = DarkChocolateBrown.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center
                )
                Text(
                    "\"$chapterTitle\"",
                    style = MaterialTheme.typography.titleMedium,
                    color = DarkChocolateBrown,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = DeepGolden)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("EduFly • The Golden Butter", style = MaterialTheme.typography.labelMedium, color = DarkChocolateBrown)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.Filled.School, contentDescription = null, tint = DeepGolden)
                }
                Spacer(modifier = Modifier.height(14.dp))
                GoldenGradientButton(
                    text = "Awesome! Keep Shining",
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

private fun loadScaledBitmap(context: Context, uri: Uri): Bitmap? {
    return try {
        val raw = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                decoder.isMutableRequired = true
            }
        } else {
            @Suppress("DEPRECATION")
            MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
        }
        val maxDim = 1024
        val scale = minOf(maxDim.toFloat() / raw.width, maxDim.toFloat() / raw.height, 1f)
        if (scale < 1f) {
            Bitmap.createScaledBitmap(
                raw,
                (raw.width * scale).toInt().coerceAtLeast(1),
                (raw.height * scale).toInt().coerceAtLeast(1),
                true
            )
        } else raw
    } catch (_: Exception) {
        null
    }
}
