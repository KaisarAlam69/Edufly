package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val OWNER_ADMIN_EMAIL = "alamkaisar.yt69@gmail.com"
const val OWNER_DISPLAY_NAME = "Sarwar Alam (Alam Kaisar)"

val ALL_CLASSES = listOf(6, 7, 8, 9, 10, 11, 12)
val ALL_BOARDS = listOf("CBSE", "ICSE", "State Board", "NCERT")
val ALL_SUBJECTS = listOf(
    "Maths",
    "Science",
    "English",
    "Hindi / Urdu / Bengali",
    "Social Science",
    "Computer Science",
    "Logical Reasoning",
    "General Knowledge",
    "Moral Values"
)

val BUTTER_AVATARS = listOf(
    "buttery_classic" to "Classic Buttery",
    "buttery_scholar" to "Scholar Buttery",
    "buttery_rocket" to "Rocket Buttery",
    "buttery_scientist" to "Lab Buttery",
    "buttery_coder" to "Coder Buttery",
    "buttery_crown" to "Royal Buttery"
)

fun computeLevelTitle(xp: Int): String = when {
    xp >= 5000 -> "Edu Legend"
    xp >= 2500 -> "Diamond Scholar"
    xp >= 1200 -> "Golden Flyer"
    xp >= 400 -> "Butter Star"
    else -> "Butter Baby"
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val role: String = "student",
    val studentClass: Int = 6,
    val board: String = "CBSE",
    val schoolName: String = "",
    val avatarId: String = "buttery_classic",
    val age: Int = 12,
    val xp: Int = 0,
    val coins: Int = 100,
    val streak: Int = 1,
    val levelTitle: String = "Butter Baby",
    val badges: List<String> = emptyList(),
    val completedChapters: List<String> = emptyList(),
    val bookmarkedChapters: List<String> = emptyList(),
    val referralCode: String = "",
    val dailyChallengeDate: String = "",
    val dailySpinDate: String = "",
    val banned: Boolean = false,
    val hinglishMode: Boolean = false,
    val darkMode: Boolean = false,
    val parentTimeLimitMinutes: Int = 90,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun ownerAdmin(): Boolean =
        role == "owner" || email.equals(OWNER_ADMIN_EMAIL, ignoreCase = true)
}

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val avatarId: String = "buttery_classic",
    val studentClass: Int = 6,
    val schoolName: String = "",
    val xp: Int = 0,
    val coins: Int = 0,
    val streak: Int = 1,
    val completedCount: Int = 0,
    val badges: List<String> = emptyList(),
    val ownerAccount: Boolean = false,
    val publicProfile: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Chapter(
    @DocumentId val id: String = "",
    val title: String = "",
    val studentClass: Int = 6,
    val board: String = "CBSE",
    val subject: String = "Science",
    val topicSummary: String = "",
    val magicStory: String = "",
    val visualConcept: String = "",
    val logicBuilder: String = "",
    val experimentTitle: String = "",
    val experimentSteps: String = "",
    val codingCorner: String = "",
    val goldenRevision: String = "",
    val mindMapNodes: List<String> = emptyList(),
    val videoUrl: String = "",
    val notesContent: String = "",
    val pyqQuestion: String = "",
    val pyqSolution: String = "",
    val published: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuizQuestion(
    val prompt: String = "",
    val questionType: String = "MCQ", // MCQ, True/False, Fill Blank
    val options: List<String> = emptyList(),
    val correctIndex: Int = 0,
    val explanation: String = ""
)

@Keep
@IgnoreExtraProperties
data class Quiz(
    @DocumentId val id: String = "",
    val chapterId: String = "",
    val title: String = "",
    val studentClass: Int = 6,
    val subject: String = "Science",
    val quizType: String = "chapter", // chapter, unit, board_mock, daily
    val questions: List<QuizQuestion> = emptyList(),
    val published: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Experiment(
    @DocumentId val id: String = "",
    val title: String = "",
    val category: String = "Physics",
    val studentClass: Int = 6,
    val aim: String = "",
    val materials: List<String> = emptyList(),
    val steps: List<String> = emptyList(),
    val observation: String = "",
    val conclusion: String = "",
    val safetyWarning: String = "",
    val simulationType: String = "volcano",
    val published: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RedstonePost(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorAvatar: String = "buttery_classic",
    val authorClass: Int = 6,
    val title: String = "",
    val description: String = "",
    val postType: String = "experiment", // photo, experiment, code, text, drawing
    val codeSnippet: String = "",
    val codeLanguage: String = "",
    val imageUri: String = "",
    val status: String = "pending", // pending, approved, rejected
    val pinned: Boolean = false,
    val featured: Boolean = false,
    val likesCount: Int = 0,
    val likedBy: List<String> = emptyList(),
    val commentsCount: Int = 0,
    val reportCount: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PostComment(
    @DocumentId val id: String = "",
    val postId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorAvatar: String = "buttery_classic",
    val text: String = "",
    val approved: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuizResult(
    @DocumentId val id: String = "",
    val userId: String = "",
    val quizId: String = "",
    val quizTitle: String = "",
    val score: Int = 0,
    val totalQuestions: Int = 1,
    val xpEarned: Int = 0,
    val coinsEarned: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Announcement(
    @DocumentId val id: String = "",
    val title: String = "",
    val message: String = "",
    val kind: String = "announcement", // announcement, live_class, banner
    val scheduleTime: String = "",
    val subject: String = "",
    val active: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CodingProject(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val title: String = "",
    val language: String = "Python",
    val code: String = "",
    val outputPreview: String = "",
    val likesCount: Int = 0,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
