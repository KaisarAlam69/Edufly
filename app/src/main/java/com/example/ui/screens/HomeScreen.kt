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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SampleCurriculum
import com.example.model.Announcement
import com.example.model.Chapter
import com.example.model.LeaderboardEntry
import com.example.model.RedstonePost
import com.example.model.UserProfile
import com.example.ui.components.AvatarBadge
import com.example.ui.components.GoldenGradientButton
import com.example.ui.components.TopStudentHeader
import com.example.ui.theme.ButterSuccess
import com.example.ui.theme.ButterSuccessBg
import com.example.ui.theme.DarkChocolateBrown
import com.example.ui.theme.DeepGolden
import com.example.ui.theme.GoldenYellow
import com.example.ui.theme.SoftOrange
import com.example.ui.theme.WarmButter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    profile: UserProfile,
    chapters: List<Chapter>,
    leaderboard: List<LeaderboardEntry>,
    redstonePosts: List<RedstonePost>,
    announcements: List<Announcement>,
    onOpenChapter: (Chapter) -> Unit,
    onSelectCategorySubject: (String) -> Unit,
    onOpenLabs: () -> Unit,
    onOpenCoding: () -> Unit,
    onOpenAiTutor: () -> Unit,
    onOpenRedstone: () -> Unit,
    onOpenSpinWheel: () -> Unit,
    onOpenAnnouncements: () -> Unit,
    onOpenOwnerAdmin: () -> Unit,
    onClaimDailyChallenge: (String, Boolean) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val todayKey = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    val dailyChallenge = remember(todayKey) { SampleCurriculum.todaysChallenge(todayKey) }
    var selectedChallengeOption by remember { mutableIntStateOf(-1) }
    var challengeSubmitted by remember { mutableStateOf(false) }

    val matchingChapters = remember(searchQuery, chapters) {
        if (searchQuery.isBlank()) emptyList()
        else chapters.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                it.subject.contains(searchQuery, ignoreCase = true) ||
                it.topicSummary.contains(searchQuery, ignoreCase = true)
        }.take(6)
    }

    val continueChapter = remember(profile.completedChapters, profile.studentClass, chapters) {
        chapters.firstOrNull { it.studentClass == profile.studentClass && it.id !in profile.completedChapters }
            ?: chapters.firstOrNull { it.id !in profile.completedChapters }
            ?: chapters.firstOrNull()
    }

    val banner = announcements.firstOrNull { it.kind == "banner" } ?: announcements.firstOrNull()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            TopStudentHeader(
                displayName = profile.displayName.ifBlank { "Student" },
                isOwner = profile.ownerAdmin(),
                streak = profile.streak,
                coins = profile.coins,
                onNotificationClick = onOpenAnnouncements,
                onOwnerClick = onOpenOwnerAdmin
            )
        }

        if (profile.ownerAdmin()) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkChocolateBrown),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable(onClick = onOpenOwnerAdmin)
                        .testTag("home_owner_admin_card")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.AdminPanelSettings,
                            contentDescription = "Owner Admin Panel",
                            tint = GoldenYellow,
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Owner Super Admin Panel",
                                style = MaterialTheme.typography.titleMedium,
                                color = GoldenYellow
                            )
                            Text(
                                "Add chapters, manage quizzes, view analytics & moderate Redstone",
                                style = MaterialTheme.typography.bodySmall,
                                color = WarmButter
                            )
                        }
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = GoldenYellow)
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search any topic, e.g. Photosynthesis, Algebra...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = DeepGolden) },
                singleLine = true,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("home_search_bar")
            )
        }

        if (matchingChapters.isNotEmpty()) {
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Search Results", style = MaterialTheme.typography.titleSmall)
                    matchingChapters.forEach { ch ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenChapter(ch) }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ch.title, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "Class ${ch.studentClass} • ${ch.subject} • ${ch.board}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(Icons.Filled.PlayArrow, contentDescription = "Open", tint = DeepGolden)
                            }
                        }
                    }
                }
            }
        }

        // Hero Banner + Continue Learning
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(GoldenYellow, WarmButter)
                            )
                        )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_learn),
                            contentDescription = "EduFly Learning Adventure",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(115.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        if (banner != null) {
                            Text(
                                text = banner.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = DarkChocolateBrown
                            )
                        }
                        if (continueChapter != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            val pct = (profile.completedChapters.size.toFloat() / chapters.size.coerceAtLeast(1)).coerceIn(0f, 1f)
                            Text(
                                text = "Continue: ${continueChapter.title}",
                                style = MaterialTheme.typography.titleSmall,
                                color = DarkChocolateBrown,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { pct.coerceAtLeast(0.15f) },
                                color = DarkChocolateBrown,
                                trackColor = Color.White.copy(alpha = 0.6f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = DarkChocolateBrown,
                                modifier = Modifier
                                    .clickable { onOpenChapter(continueChapter) }
                                    .testTag("continue_learning_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "1-Hour Mastery Mode",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = GoldenYellow
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = GoldenYellow)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Golden Categories
        item {
            Column {
                Text(
                    "Golden Categories",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CategoryTile("Maths", Icons.Filled.Calculate, GoldenYellow) { onSelectCategorySubject("Maths") }
                    CategoryTile("Science", Icons.Filled.Science, SoftOrange) { onSelectCategorySubject("Science") }
                    CategoryTile("Experiments", Icons.Filled.Science, DeepGolden) { onOpenLabs() }
                    CategoryTile("Coding", Icons.Filled.Code, GoldenYellow) { onOpenCoding() }
                    CategoryTile("AI Doubt", Icons.Filled.AutoAwesome, SoftOrange) { onOpenAiTutor() }
                    CategoryTile("Homework", Icons.Filled.CameraAlt, DeepGolden) { onOpenAiTutor() }
                    CategoryTile("Spin Wheel", Icons.Filled.Casino, GoldenYellow) { onOpenSpinWheel() }
                }
            }
        }

        // Daily Golden Challenge
        item {
            val claimedToday = profile.dailyChallengeDate == todayKey
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, GoldenYellow),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Quiz, contentDescription = null, tint = SoftOrange)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Daily Golden Challenge", style = MaterialTheme.typography.titleMedium)
                        }
                        Surface(shape = RoundedCornerShape(12.dp), color = WarmButter) {
                            Text(
                                if (claimedToday) "Claimed ✓" else "+50 Coins",
                                style = MaterialTheme.typography.labelMedium,
                                color = DarkChocolateBrown,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(dailyChallenge.question, style = MaterialTheme.typography.bodyLarge)
                    Spacer(modifier = Modifier.height(10.dp))
                    dailyChallenge.options.forEachIndexed { idx, opt ->
                        val isSelected = selectedChallengeOption == idx
                        val bg = when {
                            challengeSubmitted && idx == dailyChallenge.correctIndex -> ButterSuccessBg
                            isSelected -> WarmButter
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = bg,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable(enabled = !claimedToday) { selectedChallengeOption = idx }
                        ) {
                            Text(
                                text = opt,
                                style = MaterialTheme.typography.bodyMedium,
                                color = DarkChocolateBrown,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                    if (!claimedToday) {
                        Spacer(modifier = Modifier.height(8.dp))
                        GoldenGradientButton(
                            text = "Submit Daily Answer",
                            enabled = selectedChallengeOption >= 0,
                            onClick = {
                                challengeSubmitted = true
                                val ok = selectedChallengeOption == dailyChallenge.correctIndex
                                onClaimDailyChallenge(todayKey, ok)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "daily_challenge_submit"
                        )
                    }
                    if (challengeSubmitted || claimedToday) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = dailyChallenge.explanation,
                            style = MaterialTheme.typography.bodySmall,
                            color = ButterSuccess
                        )
                    }
                }
            }
        }

        // Topper Leaderboard Preview
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Golden Toppers", style = MaterialTheme.typography.titleMedium)
                    Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = DeepGolden)
                }
                Spacer(modifier = Modifier.height(8.dp))
                if (leaderboard.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "Complete chapters & quizzes to claim the #1 Golden Topper spot!",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                } else {
                    leaderboard.take(3).forEachIndexed { idx, entry ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "#${idx + 1}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SoftOrange,
                                    modifier = Modifier.width(34.dp)
                                )
                                AvatarBadge(entry.avatarId, entry.ownerAccount, Modifier.size(40.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(entry.displayName, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "Class ${entry.studentClass} • ${entry.streak}d streak",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                Text(
                                    "${entry.xp} XP",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = DeepGolden
                                )
                            }
                        }
                    }
                }
            }
        }

        // Redstone Feed Preview
        item {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Redstone Spotlight", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "View All",
                        style = MaterialTheme.typography.labelLarge,
                        color = SoftOrange,
                        modifier = Modifier.clickable(onClick = onOpenRedstone)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(redstonePosts.filter { it.status == "approved" }.take(5), key = { it.id }) { post ->
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(2.dp),
                            modifier = Modifier
                                .width(240.dp)
                                .clickable(onClick = onOpenRedstone)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    post.postType.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SoftOrange
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    post.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    post.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Filled.Favorite,
                                        contentDescription = null,
                                        tint = SoftOrange,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("${post.likesCount} • ${post.authorName}", style = MaterialTheme.typography.labelSmall)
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
private fun CategoryTile(
    title: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier
            .width(102.dp)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = accent.copy(alpha = 0.2f),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = title, tint = DarkChocolateBrown)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
