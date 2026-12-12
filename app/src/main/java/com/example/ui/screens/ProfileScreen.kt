package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.model.ALL_BOARDS
import com.example.model.ALL_CLASSES
import com.example.model.BUTTER_AVATARS
import com.example.model.QuizResult
import com.example.model.UserProfile
import com.example.ui.components.AvatarBadge
import com.example.ui.components.GoldenGradientButton
import com.example.ui.theme.DarkChocolateBrown
import com.example.ui.theme.DeepGolden
import com.example.ui.theme.GoldenYellow
import com.example.ui.theme.SoftOrange
import com.example.ui.theme.WarmButter

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    profile: UserProfile,
    quizResults: List<QuizResult>,
    onUpdateProfile: (String, Int, String, String, String, Int) -> Unit,
    onTogglePreferences: (Boolean, Boolean, Int) -> Unit,
    onOpenOwnerAdmin: () -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    var showEditDialog by remember { mutableStateOf(false) }
    var parentLimit by remember(profile.parentTimeLimitMinutes) {
        mutableFloatStateOf(profile.parentTimeLimitMinutes.toFloat())
    }

    if (showEditDialog) {
        EditProfileDialog(
            profile = profile,
            onDismiss = { showEditDialog = false },
            onSave = { name, cls, board, school, avatar, age ->
                onUpdateProfile(name, cls, board, school, avatar, age)
                showEditDialog = false
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AvatarBadge(profile.avatarId, profile.ownerAdmin(), Modifier.size(64.dp))
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(profile.displayName.ifBlank { "Student" }, style = MaterialTheme.typography.titleLarge)
                            Text(
                                if (profile.ownerAdmin()) "Super Admin Owner • Crown Badge"
                                else "Class ${profile.studentClass} • ${profile.board} • ${profile.levelTitle}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SoftOrange
                            )
                            if (profile.schoolName.isNotBlank()) {
                                Text(profile.schoolName, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        OutlinedButton(
                            onClick = { showEditDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("edit_profile_button")
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit Profile", modifier = Modifier.size(16.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ProfileStat("XP", "${profile.xp}")
                        ProfileStat("Coins", "${profile.coins}")
                        ProfileStat("Streak", "${profile.streak}d")
                        ProfileStat("Chapters", "${profile.completedChapters.size}")
                    }
                }
            }
        }

        if (profile.ownerAdmin()) {
            item {
                GoldenGradientButton(
                    text = "Open Owner Super Admin Panel",
                    onClick = onOpenOwnerAdmin,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "profile_owner_admin_button"
                )
            }
        }

        // Badges
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = DeepGolden)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Golden Badges", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        (profile.badges.ifEmpty { listOf("Welcome to EduFly") }).forEach { badge ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = WarmButter,
                                border = BorderStroke(1.dp, DeepGolden)
                            ) {
                                Text(
                                    text = "⭐ $badge",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = DarkChocolateBrown,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Refer & Earn
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Refer & Earn 200 Golden Coins!", style = MaterialTheme.typography.titleMedium, color = DarkChocolateBrown)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Your Golden Code: ${profile.referralCode.ifBlank { "EDU-GOLDEN" }}",
                        style = MaterialTheme.typography.titleSmall,
                        color = SoftOrange
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            val share = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "Join EduFly - The Golden Butter! Learn Class 6-12 with 1-Hour Mastery, Virtual Science Lab & AI Buttery. Use my code ${profile.referralCode}!"
                                )
                            }
                            context.startActivity(Intent.createChooser(share, "Invite Friends to EduFly"))
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DarkChocolateBrown, contentColor = GoldenYellow),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share EduFly & Invite Friends")
                    }
                }
            }
        }

        // Learning & Parent Controls
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.FamilyRestroom, contentDescription = null, tint = SoftOrange)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Language, Theme & Parent Mode", style = MaterialTheme.typography.titleMedium)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Hinglish Easy Mode", style = MaterialTheme.typography.titleSmall)
                            Text("AI Buttery mixes friendly Hindi + English", style = MaterialTheme.typography.bodySmall)
                        }
                        Switch(
                            checked = profile.hinglishMode,
                            onCheckedChange = { onTogglePreferences(it, profile.darkMode, parentLimit.toInt()) }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Golden Dark Mode", style = MaterialTheme.typography.titleSmall)
                            Text("Warm cocoa theme for evening study", style = MaterialTheme.typography.bodySmall)
                        }
                        Switch(
                            checked = profile.darkMode,
                            onCheckedChange = { onTogglePreferences(profile.hinglishMode, it, parentLimit.toInt()) }
                        )
                    }

                    Text(
                        "Parent Daily Screen Limit: ${parentLimit.toInt()} mins",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Slider(
                        value = parentLimit,
                        onValueChange = { parentLimit = it },
                        onValueChangeFinished = {
                            onTogglePreferences(profile.hinglishMode, profile.darkMode, parentLimit.toInt())
                        },
                        valueRange = 30f..240f,
                        colors = SliderDefaults.colors(thumbColor = GoldenYellow, activeTrackColor = GoldenYellow)
                    )
                    Text(
                        "Weekly Parent Summary: ${profile.completedChapters.size} chapters mastered, ${quizResults.size} quizzes completed, ${profile.streak}-day streak.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Recent Quiz Results
        if (quizResults.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Recent Quiz Scores", style = MaterialTheme.typography.titleMedium)
                        quizResults.take(5).forEach { res ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(res.quizTitle, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                Text("${res.score}% (+${res.xpEarned} XP)", style = MaterialTheme.typography.labelLarge, color = SoftOrange)
                            }
                        }
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onSignOut,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Sign Out")
            }
        }
    }
}

@Composable
private fun ProfileStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, color = SoftOrange)
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun EditProfileDialog(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (String, Int, String, String, String, Int) -> Unit
) {
    var name by remember { mutableStateOf(profile.displayName) }
    var studentClass by remember { mutableIntStateOf(profile.studentClass) }
    var board by remember { mutableStateOf(profile.board) }
    var school by remember { mutableStateOf(profile.schoolName) }
    var avatar by remember { mutableStateOf(profile.avatarId) }
    var ageText by remember { mutableStateOf(profile.age.toString()) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Student Profile & Avatar", style = MaterialTheme.typography.titleLarge)

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = school,
                    onValueChange = { school = it },
                    label = { Text("School Name") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = ageText,
                    onValueChange = { ageText = it.filter { ch -> ch.isDigit() }.take(2) },
                    label = { Text("Age") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Class", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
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
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ALL_BOARDS.forEach { b ->
                        FilterChip(
                            selected = board == b,
                            onClick = { board = b },
                            label = { Text(b) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldenYellow)
                        )
                    }
                }

                Text("Pick Cute Butter Avatar", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BUTTER_AVATARS.forEach { (id, label) ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (avatar == id) GoldenYellow else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.clickable { avatar = id }
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = DarkChocolateBrown,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Cancel") }
                    Button(
                        onClick = {
                            onSave(name, studentClass, board, school, avatar, ageText.toIntOrNull() ?: 12)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldenYellow, contentColor = DarkChocolateBrown),
                        modifier = Modifier.weight(1f)
                    ) { Text("Save", fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}
