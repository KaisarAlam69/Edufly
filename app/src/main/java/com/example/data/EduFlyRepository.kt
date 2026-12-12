package com.example.data

import android.content.Context
import android.util.Log
import com.example.R
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.example.model.Announcement
import com.example.model.Chapter
import com.example.model.CodingProject
import com.example.model.Experiment
import com.example.model.LeaderboardEntry
import com.example.model.OWNER_ADMIN_EMAIL
import com.example.model.PostComment
import com.example.model.Quiz
import com.example.model.QuizResult
import com.example.model.RedstonePost
import com.example.model.UserProfile
import com.example.model.computeLevelTitle
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class EduFlyRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to continue.")

    private fun isCurrentUserOwnerAdmin(): Boolean {
        val u = auth.currentUser ?: return false
        return u.email.equals(OWNER_ADMIN_EMAIL, ignoreCase = true) && u.isEmailVerified
    }

    private fun <T> Flow<T>.handleStreamErrors(op: OperationType, path: String, uid: String): Flow<T> =
        catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val toLog = firestoreError ?: (error as? Exception)
            if (toLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(toLog, op, path)
            }
            throw error
        }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        require(userId.isNotBlank())
        val path = "users/$userId"
        db.collection("users").document(userId)
            .snapshots()
            .map { snap -> snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .handleStreamErrors(OperationType.GET, path, userId)
            .collect { emit(it) }
    }

    fun observePublishedChapters(isOwner: Boolean): Flow<List<Chapter>> = flow {
        val uid = requireUserId()
        val query = if (isOwner) db.collection("chapters")
        else db.collection("chapters").whereEqualTo("published", true)
        query.snapshots()
            .map { it.toObjects(Chapter::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .handleStreamErrors(OperationType.LIST, "chapters", uid)
            .collect { emit(it) }
    }

    fun observePublishedQuizzes(isOwner: Boolean): Flow<List<Quiz>> = flow {
        val uid = requireUserId()
        val query = if (isOwner) db.collection("quizzes")
        else db.collection("quizzes").whereEqualTo("published", true)
        query.snapshots()
            .map { it.toObjects(Quiz::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .handleStreamErrors(OperationType.LIST, "quizzes", uid)
            .collect { emit(it) }
    }

    fun observePublishedExperiments(isOwner: Boolean): Flow<List<Experiment>> = flow {
        val uid = requireUserId()
        val query = if (isOwner) db.collection("experiments")
        else db.collection("experiments").whereEqualTo("published", true)
        query.snapshots()
            .map { it.toObjects(Experiment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .handleStreamErrors(OperationType.LIST, "experiments", uid)
            .collect { emit(it) }
    }

    fun observeRedstoneApprovedPosts(isOwner: Boolean): Flow<List<RedstonePost>> = flow {
        val uid = requireUserId()
        val query = if (isOwner) db.collection("redstonePosts")
        else db.collection("redstonePosts").whereEqualTo("status", "approved")
        query.snapshots()
            .map { it.toObjects(RedstonePost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .handleStreamErrors(OperationType.LIST, "redstonePosts", uid)
            .collect { emit(it) }
    }

    fun observeMyRedstonePosts(userId: String): Flow<List<RedstonePost>> = flow {
        require(userId.isNotBlank())
        db.collection("redstonePosts")
            .whereEqualTo("authorId", userId)
            .snapshots()
            .map { it.toObjects(RedstonePost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .handleStreamErrors(OperationType.LIST, "redstonePosts", userId)
            .collect { emit(it) }
    }

    fun observePostComments(postId: String, isOwner: Boolean): Flow<List<PostComment>> = flow {
        val uid = requireUserId()
        val base = db.collection("redstonePosts").document(postId).collection("comments")
        val query = if (isOwner) base else base.whereEqualTo("approved", true)
        query.snapshots()
            .map { it.toObjects(PostComment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .handleStreamErrors(OperationType.LIST, "redstonePosts/$postId/comments", uid)
            .collect { emit(it) }
    }

    fun observeLeaderboard(): Flow<List<LeaderboardEntry>> = flow {
        val uid = requireUserId()
        db.collection("leaderboard")
            .whereEqualTo("publicProfile", true)
            .snapshots()
            .map { it.toObjects(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .handleStreamErrors(OperationType.LIST, "leaderboard", uid)
            .collect { emit(it) }
    }

    fun observeAnnouncements(isOwner: Boolean): Flow<List<Announcement>> = flow {
        val uid = requireUserId()
        val query = if (isOwner) db.collection("announcements")
        else db.collection("announcements").whereEqualTo("active", true)
        query.snapshots()
            .map { it.toObjects(Announcement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .handleStreamErrors(OperationType.LIST, "announcements", uid)
            .collect { emit(it) }
    }

    fun observeCodingProjects(): Flow<List<CodingProject>> = flow {
        val uid = requireUserId()
        db.collection("codingProjects")
            .whereEqualTo("published", true)
            .snapshots()
            .map { it.toObjects(CodingProject::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .handleStreamErrors(OperationType.LIST, "codingProjects", uid)
            .collect { emit(it) }
    }

    fun observeQuizResults(userId: String): Flow<List<QuizResult>> = flow {
        require(userId.isNotBlank())
        db.collection("users").document(userId).collection("quizResults")
            .snapshots()
            .map { it.toObjects(QuizResult::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .handleStreamErrors(OperationType.LIST, "users/$userId/quizResults", userId)
            .collect { emit(it) }
    }

    fun observeAllUsersForOwner(): Flow<List<UserProfile>> = flow {
        val uid = requireUserId()
        if (!isCurrentUserOwnerAdmin()) {
            emit(emptyList())
            return@flow
        }
        db.collection("users")
            .snapshots()
            .map { it.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .handleStreamErrors(OperationType.LIST, "users", uid)
            .collect { emit(it) }
    }

    // --- USER PROFILE & GAMIFICATION ---

    suspend fun ensureUserProfile(firebaseUser: FirebaseUser): Result<UserProfile> {
        val path = "users/${firebaseUser.uid}"
        return try {
            val uid = firebaseUser.uid
            val userRef = db.collection("users").document(uid)
            val snap = userRef.get().await()
            if (snap.exists()) {
                val existing = snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                if (existing != null) return Result.success(existing)
            }

            val email = firebaseUser.email ?: "student@edufly.app"
            val isOwner = email.equals(OWNER_ADMIN_EMAIL, ignoreCase = true) && firebaseUser.isEmailVerified
            val role = if (isOwner) "owner" else "student"
            val name = (firebaseUser.displayName?.takeIf { it.isNotBlank() }
                ?: if (isOwner) "Sarwar Alam" else "Golden Learner").take(60)
            val referral = "EDU-${uid.take(6).uppercase()}"

            val payload = mapOf(
                "userId" to uid,
                "displayName" to name,
                "email" to email.take(120),
                "role" to role,
                "studentClass" to 6,
                "board" to "CBSE",
                "schoolName" to if (isOwner) "EduFly Academy" else "",
                "avatarId" to if (isOwner) "buttery_crown" else "buttery_classic",
                "age" to 12,
                "xp" to 50,
                "coins" to 100,
                "streak" to 1,
                "levelTitle" to "Butter Baby",
                "badges" to listOf("Welcome to EduFly"),
                "completedChapters" to emptyList<String>(),
                "bookmarkedChapters" to emptyList<String>(),
                "referralCode" to referral,
                "dailyChallengeDate" to "",
                "dailySpinDate" to "",
                "banned" to false,
                "hinglishMode" to false,
                "darkMode" to false,
                "parentTimeLimitMinutes" to 90,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            userRef.set(payload).await()

            val lbPayload = mapOf(
                "userId" to uid,
                "displayName" to name,
                "avatarId" to if (isOwner) "buttery_crown" else "buttery_classic",
                "studentClass" to 6,
                "schoolName" to if (isOwner) "EduFly Academy" else "",
                "xp" to 50,
                "coins" to 100,
                "streak" to 1,
                "completedCount" to 0,
                "badges" to listOf("Welcome to EduFly"),
                "ownerAccount" to isOwner,
                "publicProfile" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("leaderboard").document(uid).set(lbPayload).await()

            val created = userRef.get().await()
                .toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: UserProfile(userId = uid, displayName = name, email = email, role = role)
            Result.success(created)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateStudentProfile(
        displayName: String,
        studentClass: Int,
        board: String,
        schoolName: String,
        avatarId: String,
        age: Int
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val cleanName = displayName.trim().take(60).ifBlank { "Golden Learner" }
            val cleanClass = studentClass.coerceIn(6, 12)
            val cleanBoard = if (board in listOf("CBSE", "ICSE", "State Board", "NCERT")) board else "CBSE"
            val cleanSchool = schoolName.trim().take(100)
            val cleanAge = age.coerceIn(6, 99)

            db.collection("users").document(uid).update(
                mapOf(
                    "displayName" to cleanName,
                    "studentClass" to cleanClass,
                    "board" to cleanBoard,
                    "schoolName" to cleanSchool,
                    "avatarId" to avatarId.take(40),
                    "age" to cleanAge,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            db.collection("leaderboard").document(uid).update(
                mapOf(
                    "displayName" to cleanName,
                    "studentClass" to cleanClass,
                    "schoolName" to cleanSchool,
                    "avatarId" to avatarId.take(40),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun togglePreferences(hinglishMode: Boolean, darkMode: Boolean, parentLimitMinutes: Int): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            db.collection("users").document(uid).update(
                mapOf(
                    "hinglishMode" to hinglishMode,
                    "darkMode" to darkMode,
                    "parentTimeLimitMinutes" to parentLimitMinutes.coerceIn(15, 480),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleBookmark(profile: UserProfile, chapterId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val updated = if (chapterId in profile.bookmarkedChapters) {
                profile.bookmarkedChapters - chapterId
            } else {
                (profile.bookmarkedChapters + chapterId).distinct().take(200)
            }
            db.collection("users").document(uid).update(
                mapOf(
                    "bookmarkedChapters" to updated,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun completeChapter(profile: UserProfile, chapterId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            if (chapterId in profile.completedChapters) return Result.success(Unit)
            val newCompleted = (profile.completedChapters + chapterId).distinct().take(200)
            val newXp = profile.xp + 100
            val newCoins = profile.coins + 40
            val newLevel = computeLevelTitle(newXp)
            val newBadges = (profile.badges + "Chapter Finisher").distinct().take(30)

            db.collection("users").document(uid).update(
                mapOf(
                    "completedChapters" to newCompleted,
                    "xp" to newXp,
                    "coins" to newCoins,
                    "levelTitle" to newLevel,
                    "badges" to newBadges,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            db.collection("leaderboard").document(uid).update(
                mapOf(
                    "xp" to newXp,
                    "coins" to newCoins,
                    "completedCount" to newCompleted.size,
                    "badges" to newBadges,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordQuizResult(
        profile: UserProfile,
        quiz: Quiz,
        scorePercent: Int,
        xpEarned: Int,
        coinsEarned: Int
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val resultId = "res_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val path = "users/$uid/quizResults/$resultId"
        return try {
            db.collection("users").document(uid).collection("quizResults").document(resultId).set(
                mapOf(
                    "userId" to uid,
                    "quizId" to quiz.id.take(128),
                    "quizTitle" to quiz.title.take(120),
                    "score" to scorePercent.coerceIn(0, 100),
                    "totalQuestions" to quiz.questions.size.coerceIn(1, 50),
                    "xpEarned" to xpEarned.coerceIn(0, 5000),
                    "coinsEarned" to coinsEarned.coerceIn(0, 5000),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val newXp = profile.xp + xpEarned
            val newCoins = profile.coins + coinsEarned
            val newLevel = computeLevelTitle(newXp)
            val newBadges = (profile.badges + "First Quiz").distinct().take(30)

            db.collection("users").document(uid).update(
                mapOf(
                    "xp" to newXp,
                    "coins" to newCoins,
                    "levelTitle" to newLevel,
                    "badges" to newBadges,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            db.collection("leaderboard").document(uid).update(
                mapOf(
                    "xp" to newXp,
                    "coins" to newCoins,
                    "badges" to newBadges,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun claimDailyReward(profile: UserProfile, dateKey: String, isSpin: Boolean, rewardCoins: Int): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val newCoins = profile.coins + rewardCoins
            val newXp = profile.xp + 25
            val updates = mutableMapOf<String, Any>(
                "coins" to newCoins,
                "xp" to newXp,
                "levelTitle" to computeLevelTitle(newXp),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isSpin) {
                updates["dailySpinDate"] = dateKey.take(20)
            } else {
                updates["dailyChallengeDate"] = dateKey.take(20)
                updates["streak"] = (profile.streak + 1).coerceAtMost(3650)
            }
            db.collection("users").document(uid).update(updates).await()
            db.collection("leaderboard").document(uid).update(
                mapOf(
                    "xp" to newXp,
                    "coins" to newCoins,
                    "streak" to (updates["streak"] ?: profile.streak),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- REDSTONE SOCIAL FEED ---

    suspend fun createRedstonePost(
        profile: UserProfile,
        title: String,
        description: String,
        postType: String,
        codeSnippet: String = "",
        codeLanguage: String = "",
        imageUri: String = ""
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val postId = "post_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val path = "redstonePosts/$postId"
        return try {
            val cleanTitle = title.trim().take(120)
            val cleanDesc = description.trim().take(2000)
            require(cleanTitle.length >= 2) { "Title must be at least 2 characters." }
            require(cleanDesc.length >= 2) { "Description must be at least 2 characters." }

            val isOwner = isCurrentUserOwnerAdmin()
            val payload = mapOf(
                "authorId" to uid,
                "authorName" to profile.displayName.ifBlank { "Golden Learner" }.take(60),
                "authorAvatar" to profile.avatarId.ifBlank { "buttery_classic" }.take(40),
                "authorClass" to profile.studentClass.coerceIn(6, 12),
                "title" to cleanTitle,
                "description" to cleanDesc,
                "postType" to if (postType in listOf("photo", "experiment", "code", "text", "drawing")) postType else "text",
                "codeSnippet" to codeSnippet.take(4000),
                "codeLanguage" to codeLanguage.take(30),
                "imageUri" to imageUri.take(500),
                "status" to if (isOwner) "approved" else "pending",
                "pinned" to false,
                "featured" to false,
                "likesCount" to 0,
                "likedBy" to emptyList<String>(),
                "commentsCount" to 0,
                "reportCount" to 0,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("redstonePosts").document(postId).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleLikePost(post: RedstonePost): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        if (post.id.startsWith("sample_")) return Result.success(Unit)
        val path = "redstonePosts/${post.id}"
        return try {
            val alreadyLiked = uid in post.likedBy
            val nextLikedBy = if (alreadyLiked) {
                post.likedBy - uid
            } else {
                (post.likedBy + uid).distinct().take(200)
            }
            val nextCount = if (alreadyLiked) (post.likesCount - 1).coerceAtLeast(0) else post.likesCount + 1
            db.collection("redstonePosts").document(post.id).update(
                mapOf(
                    "likesCount" to nextCount,
                    "likedBy" to nextLikedBy,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addPostComment(profile: UserProfile, post: RedstonePost, text: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        if (post.id.startsWith("sample_")) return Result.success(Unit)
        val commentId = "cmt_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val path = "redstonePosts/${post.id}/comments/$commentId"
        return try {
            val cleanText = text.trim().take(500)
            require(cleanText.isNotEmpty()) { "Comment cannot be empty." }
            db.collection("redstonePosts").document(post.id)
                .collection("comments").document(commentId)
                .set(
                    mapOf(
                        "postId" to post.id,
                        "authorId" to uid,
                        "authorName" to profile.displayName.ifBlank { "Golden Learner" }.take(60),
                        "authorAvatar" to profile.avatarId.ifBlank { "buttery_classic" }.take(40),
                        "text" to cleanText,
                        "approved" to true,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()

            db.collection("redstonePosts").document(post.id).update(
                mapOf(
                    "commentsCount" to (post.commentsCount + 1),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun reportPost(post: RedstonePost): Result<Unit> {
        if (post.id.startsWith("sample_")) return Result.success(Unit)
        val path = "redstonePosts/${post.id}"
        return try {
            requireUserId()
            db.collection("redstonePosts").document(post.id).update(
                mapOf(
                    "reportCount" to (post.reportCount + 1),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- CODING PROJECTS ---

    suspend fun saveCodingProject(
        profile: UserProfile,
        title: String,
        language: String,
        code: String,
        outputPreview: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val projectId = "code_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val path = "codingProjects/$projectId"
        return try {
            db.collection("codingProjects").document(projectId).set(
                mapOf(
                    "authorId" to uid,
                    "authorName" to profile.displayName.ifBlank { "Coder" }.take(60),
                    "title" to title.trim().take(120).ifBlank { "My Golden Code" },
                    "language" to language.take(30),
                    "code" to code.take(6000),
                    "outputPreview" to outputPreview.take(2000),
                    "likesCount" to 0,
                    "published" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- OWNER SUPER ADMIN OPERATIONS (alamkaisar.yt69@gmail.com ONLY) ---

    suspend fun adminSaveChapter(chapter: Chapter): Result<Unit> {
        val uid = requireUserId()
        if (!isCurrentUserOwnerAdmin()) {
            return Result.failure(SecurityException("Only Owner Admin can manage curriculum."))
        }
        val isNew = chapter.id.isBlank()
        val id = if (isNew) "ch_${UUID.randomUUID().toString().replace("-", "").take(16)}" else chapter.id
        val path = "chapters/$id"
        return try {
            val docRef = db.collection("chapters").document(id)
            val shouldCreate = isNew || !docRef.get().await().exists()
            if (shouldCreate) {
                docRef.set(
                    mapOf(
                        "title" to chapter.title.trim().take(120),
                        "studentClass" to chapter.studentClass.coerceIn(6, 12),
                        "board" to chapter.board.take(30),
                        "subject" to chapter.subject.take(40),
                        "topicSummary" to chapter.topicSummary.trim().take(400),
                        "magicStory" to chapter.magicStory.trim().take(5000),
                        "visualConcept" to chapter.visualConcept.trim().take(5000),
                        "logicBuilder" to chapter.logicBuilder.trim().take(5000),
                        "experimentTitle" to chapter.experimentTitle.trim().take(150),
                        "experimentSteps" to chapter.experimentSteps.trim().take(3000),
                        "codingCorner" to chapter.codingCorner.trim().take(4000),
                        "goldenRevision" to chapter.goldenRevision.trim().take(4000),
                        "mindMapNodes" to chapter.mindMapNodes.take(20),
                        "videoUrl" to chapter.videoUrl.trim().take(300),
                        "notesContent" to chapter.notesContent.trim().take(6000),
                        "pyqQuestion" to chapter.pyqQuestion.trim().take(1000),
                        "pyqSolution" to chapter.pyqSolution.trim().take(2000),
                        "published" to chapter.published,
                        "createdBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "title" to chapter.title.trim().take(120),
                        "studentClass" to chapter.studentClass.coerceIn(6, 12),
                        "board" to chapter.board.take(30),
                        "subject" to chapter.subject.take(40),
                        "topicSummary" to chapter.topicSummary.trim().take(400),
                        "magicStory" to chapter.magicStory.trim().take(5000),
                        "visualConcept" to chapter.visualConcept.trim().take(5000),
                        "logicBuilder" to chapter.logicBuilder.trim().take(5000),
                        "experimentTitle" to chapter.experimentTitle.trim().take(150),
                        "experimentSteps" to chapter.experimentSteps.trim().take(3000),
                        "codingCorner" to chapter.codingCorner.trim().take(4000),
                        "goldenRevision" to chapter.goldenRevision.trim().take(4000),
                        "mindMapNodes" to chapter.mindMapNodes.take(20),
                        "videoUrl" to chapter.videoUrl.trim().take(300),
                        "notesContent" to chapter.notesContent.trim().take(6000),
                        "pyqQuestion" to chapter.pyqQuestion.trim().take(1000),
                        "pyqSolution" to chapter.pyqSolution.trim().take(2000),
                        "published" to chapter.published,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteChapter(chapterId: String): Result<Unit> {
        if (!isCurrentUserOwnerAdmin()) return Result.failure(SecurityException("Owner Admin only"))
        val path = "chapters/$chapterId"
        return try {
            db.collection("chapters").document(chapterId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSaveQuiz(quiz: Quiz): Result<Unit> {
        val uid = requireUserId()
        if (!isCurrentUserOwnerAdmin()) return Result.failure(SecurityException("Owner Admin only"))
        val isNew = quiz.id.isBlank()
        val id = if (isNew) "quiz_${UUID.randomUUID().toString().replace("-", "").take(16)}" else quiz.id
        val path = "quizzes/$id"
        return try {
            val questionMaps = quiz.questions.take(25).map { q ->
                mapOf(
                    "prompt" to q.prompt.trim(),
                    "questionType" to q.questionType,
                    "options" to q.options,
                    "correctIndex" to q.correctIndex,
                    "explanation" to q.explanation.trim()
                )
            }
            require(questionMaps.isNotEmpty()) { "Quiz needs at least 1 question." }
            val docRef = db.collection("quizzes").document(id)
            val shouldCreate = isNew || !docRef.get().await().exists()
            if (shouldCreate) {
                docRef.set(
                    mapOf(
                        "chapterId" to quiz.chapterId.ifBlank { "general" }.take(128),
                        "title" to quiz.title.trim().take(120),
                        "studentClass" to quiz.studentClass.coerceIn(6, 12),
                        "subject" to quiz.subject.take(40),
                        "quizType" to if (quiz.quizType in listOf("chapter", "unit", "board_mock", "daily")) quiz.quizType else "chapter",
                        "questions" to questionMaps,
                        "published" to quiz.published,
                        "createdBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "chapterId" to quiz.chapterId.ifBlank { "general" }.take(128),
                        "title" to quiz.title.trim().take(120),
                        "studentClass" to quiz.studentClass.coerceIn(6, 12),
                        "subject" to quiz.subject.take(40),
                        "quizType" to if (quiz.quizType in listOf("chapter", "unit", "board_mock", "daily")) quiz.quizType else "chapter",
                        "questions" to questionMaps,
                        "published" to quiz.published,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteQuiz(quizId: String): Result<Unit> {
        if (!isCurrentUserOwnerAdmin()) return Result.failure(SecurityException("Owner Admin only"))
        val path = "quizzes/$quizId"
        return try {
            db.collection("quizzes").document(quizId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun adminModeratePost(
        postId: String,
        status: String,
        pinned: Boolean,
        featured: Boolean
    ): Result<Unit> {
        if (!isCurrentUserOwnerAdmin()) return Result.failure(SecurityException("Owner Admin only"))
        val path = "redstonePosts/$postId"
        return try {
            db.collection("redstonePosts").document(postId).update(
                mapOf(
                    "status" to status,
                    "pinned" to pinned,
                    "featured" to featured,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminDeletePost(postId: String): Result<Unit> {
        if (!isCurrentUserOwnerAdmin()) return Result.failure(SecurityException("Owner Admin only"))
        val path = "redstonePosts/$postId"
        return try {
            db.collection("redstonePosts").document(postId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSetUserBanned(targetUserId: String, banned: Boolean): Result<Unit> {
        if (!isCurrentUserOwnerAdmin()) return Result.failure(SecurityException("Owner Admin only"))
        val path = "users/$targetUserId"
        return try {
            db.collection("users").document(targetUserId).update(
                mapOf(
                    "banned" to banned,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminPublishAnnouncement(
        title: String,
        message: String,
        kind: String,
        scheduleTime: String,
        subject: String
    ): Result<Unit> {
        val uid = requireUserId()
        if (!isCurrentUserOwnerAdmin()) return Result.failure(SecurityException("Owner Admin only"))
        val id = "ann_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val path = "announcements/$id"
        return try {
            db.collection("announcements").document(id).set(
                mapOf(
                    "title" to title.trim().take(120),
                    "message" to message.trim().take(1000),
                    "kind" to if (kind in listOf("announcement", "live_class", "banner")) kind else "announcement",
                    "scheduleTime" to scheduleTime.trim().take(100),
                    "subject" to subject.trim().take(40),
                    "active" to true,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteAnnouncement(announcementId: String): Result<Unit> {
        if (!isCurrentUserOwnerAdmin()) return Result.failure(SecurityException("Owner Admin only"))
        val path = "announcements/$announcementId"
        return try {
            db.collection("announcements").document(announcementId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
