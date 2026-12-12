package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.data.KidSafetyFilter
import com.example.model.PostComment
import com.example.model.RedstonePost
import com.example.model.UserProfile
import com.example.ui.components.AvatarBadge
import com.example.ui.components.ButteryTipBanner
import com.example.ui.theme.DarkChocolateBrown
import com.example.ui.theme.DeepGolden
import com.example.ui.theme.GoldenYellow
import com.example.ui.theme.SoftOrange
import com.example.ui.theme.WarmButter

@Composable
fun RedstoneScreen(
    profile: UserProfile,
    posts: List<RedstonePost>,
    activeComments: List<PostComment>,
    onSelectPostComments: (String?) -> Unit,
    onPublishPost: (String, String, String, String, String, String) -> Unit,
    onToggleLike: (RedstonePost) -> Unit,
    onAddComment: (RedstonePost, String) -> Unit,
    onReportPost: (RedstonePost) -> Unit
) {
    val context = LocalContext.current
    var filter by remember { mutableStateOf("All") }
    var showCreateDialog by remember { mutableStateOf(false) }
    var commentingPost by remember { mutableStateOf<RedstonePost?>(null) }

    val visiblePosts = remember(posts, filter, profile.userId) {
        val base = when (filter) {
            "Trending" -> posts.filter { it.status == "approved" }.sortedByDescending { it.likesCount }
            "Experiments" -> posts.filter { it.status == "approved" && it.postType == "experiment" }
            "Code" -> posts.filter { it.status == "approved" && it.postType == "code" }
            "My Posts" -> posts.filter { it.authorId == profile.userId }
            else -> posts.filter { it.status == "approved" || it.authorId == profile.userId }
        }
        base
    }

    if (showCreateDialog) {
        CreateRedstonePostDialog(
            onDismiss = { showCreateDialog = false },
            onPublish = { title, desc, type, code, lang, imgUri ->
                onPublishPost(title, desc, type, code, lang, imgUri)
                showCreateDialog = false
            }
        )
    }

    if (commentingPost != null) {
        CommentsDialog(
            post = commentingPost!!,
            comments = activeComments,
            onDismiss = {
                commentingPost = null
                onSelectPostComments(null)
            },
            onSendComment = { txt -> onAddComment(commentingPost!!, txt) }
        )
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = GoldenYellow,
                contentColor = DarkChocolateBrown,
                modifier = Modifier.testTag("redstone_create_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Create Redstone Post")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Redstone Showcase", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "100% Kid-Safe • Auto-filtered comments • Zero stranger DMs",
                    style = MaterialTheme.typography.bodySmall,
                    color = SoftOrange
                )
            }

            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("All", "Trending", "Experiments", "Code", "My Posts").forEach { tab ->
                        FilterChip(
                            selected = filter == tab,
                            onClick = { filter = tab },
                            label = { Text(tab) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldenYellow)
                        )
                    }
                }
            }

            if (visiblePosts.isEmpty()) {
                item {
                    ButteryTipBanner("Be the first to share an experiment, drawing, or coding project with EduFly!")
                }
            } else {
                items(visiblePosts, key = { it.id }) { post ->
                    val isLiked = profile.userId in post.likedBy
                    val isGoldenCreator = post.likesCount >= 100
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = if (post.pinned || post.featured) BorderStroke(1.5.dp, GoldenYellow) else null,
                        elevation = CardDefaults.cardElevation(2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    AvatarBadge(post.authorAvatar, false, Modifier.size(40.dp))
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(post.authorName, style = MaterialTheme.typography.titleSmall)
                                            if (isGoldenCreator) {
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Icon(
                                                    Icons.Filled.Verified,
                                                    contentDescription = "Golden Creator",
                                                    tint = DeepGolden,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            "Class ${post.authorClass} • ${post.postType.uppercase()}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SoftOrange
                                        )
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    if (post.pinned) {
                                        Surface(shape = RoundedCornerShape(10.dp), color = GoldenYellow) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(Icons.Filled.PushPin, contentDescription = null, tint = DarkChocolateBrown, modifier = Modifier.size(12.dp))
                                                Spacer(modifier = Modifier.width(2.dp))
                                                Text("Pinned", style = MaterialTheme.typography.labelSmall, color = DarkChocolateBrown)
                                            }
                                        }
                                    }
                                    if (post.status == "pending") {
                                        Surface(shape = RoundedCornerShape(10.dp), color = WarmButter) {
                                            Text(
                                                "Pending Approval",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = DarkChocolateBrown,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Text(post.title, style = MaterialTheme.typography.titleMedium)
                            Text(post.description, style = MaterialTheme.typography.bodyMedium)

                            if (post.imageUri.isNotBlank()) {
                                AsyncImage(
                                    model = Uri.parse(post.imageUri),
                                    contentDescription = post.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                )
                            }

                            if (post.codeSnippet.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = DarkChocolateBrown,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = post.codeSnippet,
                                        fontFamily = FontFamily.Monospace,
                                        color = WarmButter,
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }

                            if (isGoldenCreator) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = DeepGolden, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Golden Creator (100+ Likes!)", style = MaterialTheme.typography.labelSmall, color = DeepGolden)
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { onToggleLike(post) }) {
                                        Icon(
                                            if (isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                            contentDescription = "Like Post",
                                            tint = if (isLiked) SoftOrange else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Text("${post.likesCount}", style = MaterialTheme.typography.labelLarge)

                                    Spacer(modifier = Modifier.width(10.dp))
                                    IconButton(onClick = {
                                        onSelectPostComments(post.id)
                                        commentingPost = post
                                    }) {
                                        Icon(Icons.AutoMirrored.Filled.Comment, contentDescription = "Comments")
                                    }
                                    Text("${post.commentsCount}", style = MaterialTheme.typography.labelLarge)
                                }

                                Row {
                                    IconButton(onClick = {
                                        val share = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, "Check out '${post.title}' on EduFly Redstone! ${post.description}")
                                        }
                                        context.startActivity(Intent.createChooser(share, "Share Project"))
                                    }) {
                                        Icon(Icons.Filled.Share, contentDescription = "Share")
                                    }
                                    IconButton(onClick = { onReportPost(post) }) {
                                        Icon(Icons.Filled.Flag, contentDescription = "Report", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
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
private fun CreateRedstonePostDialog(
    onDismiss: () -> Unit,
    onPublish: (String, String, String, String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var postType by remember { mutableStateOf("experiment") }
    var codeSnippet by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf("") }
    var filterWarning by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) selectedImageUri = uri.toString()
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Share on Redstone", style = MaterialTheme.typography.titleLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("experiment", "code", "photo", "drawing", "text").forEach { t ->
                        FilterChip(
                            selected = postType == t,
                            onClick = { postType = t },
                            label = { Text(t.replaceFirstChar { it.uppercase() }) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldenYellow)
                        )
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; filterWarning = null },
                    label = { Text("Project Title") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it; filterWarning = null },
                    label = { Text("What did you build or learn?") },
                    shape = RoundedCornerShape(14.dp),
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                if (postType == "code") {
                    OutlinedTextField(
                        value = codeSnippet,
                        onValueChange = { codeSnippet = it },
                        label = { Text("Code Snippet (Optional)") },
                        shape = RoundedCornerShape(14.dp),
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                OutlinedButton(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (selectedImageUri.isBlank()) "Attach Photo (Zero Permission)" else "Photo Attached ✓")
                }

                if (filterWarning != null) {
                    Text(filterWarning!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Cancel") }
                    Button(
                        onClick = {
                            val check = KidSafetyFilter.checkText("$title $desc")
                            if (!check.isClean) {
                                filterWarning = check.friendlyMessage
                            } else {
                                onPublish(title, desc, postType, codeSnippet, "Python", selectedImageUri)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldenYellow, contentColor = DarkChocolateBrown),
                        modifier = Modifier.weight(1f)
                    ) { Text("Post", fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
private fun CommentsDialog(
    post: RedstonePost,
    comments: List<PostComment>,
    onDismiss: () -> Unit,
    onSendComment: (String) -> Unit
) {
    var text by remember { mutableStateOf("") }
    var safetyMsg by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Comments on ${post.title}", style = MaterialTheme.typography.titleMedium)
                if (comments.isEmpty()) {
                    Text("No comments yet — leave a kind word!", style = MaterialTheme.typography.bodySmall)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        comments.take(10).forEach { c ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(c.authorName, style = MaterialTheme.typography.labelMedium, color = SoftOrange)
                                    Text(c.text, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it; safetyMsg = null },
                    label = { Text("Write a kind comment...") },
                    shape = RoundedCornerShape(14.dp),
                    trailingIcon = {
                        IconButton(onClick = {
                            val check = KidSafetyFilter.checkText(text)
                            if (!check.isClean) {
                                safetyMsg = check.friendlyMessage
                            } else {
                                onSendComment(text)
                                text = ""
                            }
                        }) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send comment", tint = SoftOrange)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                if (safetyMsg != null) {
                    Text(safetyMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                OutlinedButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                    Text("Close")
                }
            }
        }
    }
}
