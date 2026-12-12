package com.example.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiResponseState
import com.example.data.AiTutorRepository
import com.example.data.EduFlyRepository
import com.example.data.KidSafetyFilter
import com.example.data.SampleCurriculum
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
import com.example.model.UiState
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "EduFlyVM"
private const val STOP_TIMEOUT_MS = 5000L

class EduFlyViewModel(
    private val repository: EduFlyRepository,
    private val aiTutor: AiTutorRepository,
    private val currentUserId: String
) : ViewModel() {

    private val isOwnerAccount: Boolean = run {
        val u = Firebase.auth.currentUser
        u?.email.equals(OWNER_ADMIN_EMAIL, ignoreCase = true) && (u?.isEmailVerified == true)
    }

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastMessage = _toastMessage.asSharedFlow()

    private fun emitMessage(msg: String) {
        _toastMessage.tryEmit(msg)
    }

    init {
        viewModelScope.launch {
            val user = Firebase.auth.currentUser
            if (user != null && user.uid == currentUserId) {
                repository.ensureUserProfile(user).onFailure { err ->
                    Log.w(TAG, "Profile bootstrap failed: ${err.message}")
                }
            }
        }
    }

    private fun <T> Flow<T>.toUiState(label: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load $label"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val userProfileState: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId)
            .toUiState("profile")

    val chaptersState: StateFlow<UiState<List<Chapter>>> =
        repository.observePublishedChapters(isOwnerAccount)
            .map { remote -> mergeById(SampleCurriculum.chapters, remote) }
            .toUiState("chapters")

    val quizzesState: StateFlow<UiState<List<Quiz>>> =
        repository.observePublishedQuizzes(isOwnerAccount)
            .map { remote -> mergeById(SampleCurriculum.quizzes, remote) }
            .toUiState("quizzes")

    val experimentsState: StateFlow<UiState<List<Experiment>>> =
        repository.observePublishedExperiments(isOwnerAccount)
            .map { remote -> mergeById(SampleCurriculum.experiments, remote) }
            .toUiState("experiments")

    val redstonePostsState: StateFlow<UiState<List<RedstonePost>>> =
        combine(
            repository.observeRedstoneApprovedPosts(isOwnerAccount),
            repository.observeMyRedstonePosts(currentUserId)
        ) { feed, mine ->
            val combined = mergeById(SampleCurriculum.sampleRedstonePosts, feed + mine)
            combined.sortedWith(
                compareByDescending<RedstonePost> { it.pinned }
                    .thenByDescending { it.featured }
                    .thenByDescending { it.likesCount }
            )
        }.toUiState("redstoneFeed")

    val leaderboardState: StateFlow<UiState<List<LeaderboardEntry>>> =
        repository.observeLeaderboard()
            .map { list -> list.sortedByDescending { it.xp } }
            .toUiState("leaderboard")

    val announcementsState: StateFlow<UiState<List<Announcement>>> =
        repository.observeAnnouncements(isOwnerAccount)
            .map { remote -> mergeById(SampleCurriculum.sampleAnnouncements, remote) }
            .toUiState("announcements")

    val codingProjectsState: StateFlow<UiState<List<CodingProject>>> =
        repository.observeCodingProjects()
            .map { remote -> mergeById(SampleCurriculum.codingLessons, remote) }
            .toUiState("codingProjects")

    val quizResultsState: StateFlow<UiState<List<QuizResult>>> =
        repository.observeQuizResults(currentUserId)
            .toUiState("quizResults")

    val allUsersForOwnerState: StateFlow<UiState<List<UserProfile>>> =
        if (isOwnerAccount) {
            repository.observeAllUsersForOwner().toUiState("allUsers")
        } else {
            MutableStateFlow<UiState<List<UserProfile>>>(UiState.Success(emptyList())).asStateFlow()
        }

    // Selected post comments stream
    private val _activeCommentPostId = MutableStateFlow<String?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val activePostCommentsState: StateFlow<List<PostComment>> =
        _activeCommentPostId.flatMapLatest { postId ->
            if (postId.isNullOrBlank() || postId.startsWith("sample_")) {
                flowOf(emptyList())
            } else {
                repository.observePostComments(postId, isOwnerAccount)
                    .catch { emit(emptyList()) }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    fun selectPostForComments(postId: String?) {
        _activeCommentPostId.value = postId
    }

    // AI States
    private val _aiDoubtState = MutableStateFlow<AiResponseState>(AiResponseState.Idle)
    val aiDoubtState: StateFlow<AiResponseState> = _aiDoubtState.asStateFlow()

    private val _aiSimplerState = MutableStateFlow<AiResponseState>(AiResponseState.Idle)
    val aiSimplerState: StateFlow<AiResponseState> = _aiSimplerState.asStateFlow()

    private val _aiHomeworkState = MutableStateFlow<AiResponseState>(AiResponseState.Idle)
    val aiHomeworkState: StateFlow<AiResponseState> = _aiHomeworkState.asStateFlow()

    fun askAiDoubt(question: String, studentClass: Int, hinglishMode: Boolean) {
        val safety = KidSafetyFilter.checkText(question, allowCodeUrls = false)
        if (!safety.isClean) {
            _aiDoubtState.value = AiResponseState.Error(safety.friendlyMessage)
            return
        }
        viewModelScope.launch {
            aiTutor.streamDoubtAnswer(question, studentClass, hinglishMode).collect {
                _aiDoubtState.value = it
            }
        }
    }

    fun explainQuizSimpler(topicTitle: String, questionPrompt: String, correctAnswer: String) {
        viewModelScope.launch {
            aiTutor.explainSimplerOnWrongAnswer(topicTitle, questionPrompt, correctAnswer).collect {
                _aiSimplerState.value = it
            }
        }
    }

    fun clearSimplerExplanation() {
        _aiSimplerState.value = AiResponseState.Idle
    }

    fun solveHomeworkFromBitmap(bitmap: Bitmap, note: String) {
        if (note.isNotBlank()) {
            val safety = KidSafetyFilter.checkText(note, allowCodeUrls = false)
            if (!safety.isClean) {
                _aiHomeworkState.value = AiResponseState.Error(safety.friendlyMessage)
                return
            }
        }
        viewModelScope.launch {
            aiTutor.solveHomeworkPhoto(bitmap, note).collect {
                _aiHomeworkState.value = it
            }
        }
    }

    // --- STUDENT ACTIONS ---

    fun updateProfile(
        name: String,
        studentClass: Int,
        board: String,
        school: String,
        avatarId: String,
        age: Int
    ) {
        val safety = KidSafetyFilter.checkText(name)
        if (!safety.isClean) {
            emitMessage(safety.friendlyMessage)
            return
        }
        viewModelScope.launch {
            repository.updateStudentProfile(name, studentClass, board, school, avatarId, age)
                .onSuccess { emitMessage("Golden Profile updated!") }
                .onFailure { emitMessage(it.message ?: "Failed to update profile") }
        }
    }

    fun togglePreferences(hinglishMode: Boolean, darkMode: Boolean, parentLimitMinutes: Int) {
        viewModelScope.launch {
            repository.togglePreferences(hinglishMode, darkMode, parentLimitMinutes)
                .onFailure { emitMessage(it.message ?: "Could not save settings") }
        }
    }

    fun toggleBookmark(profile: UserProfile, chapterId: String) {
        viewModelScope.launch {
            repository.toggleBookmark(profile, chapterId)
                .onSuccess {
                    val saved = chapterId !in profile.bookmarkedChapters
                    emitMessage(if (saved) "Chapter saved for quick revision!" else "Bookmark removed")
                }
                .onFailure { emitMessage(it.message ?: "Could not update bookmark") }
        }
    }

    fun markChapterComplete(profile: UserProfile, chapterId: String) {
        viewModelScope.launch {
            repository.completeChapter(profile, chapterId)
                .onSuccess { emitMessage("+100 XP & +40 Golden Coins earned!") }
                .onFailure { emitMessage(it.message ?: "Could not mark chapter complete") }
        }
    }

    fun submitQuizResult(profile: UserProfile, quiz: Quiz, correctCount: Int) {
        val total = quiz.questions.size.coerceAtLeast(1)
        val percent = ((correctCount * 100f) / total).toInt().coerceIn(0, 100)
        val xp = 40 + correctCount * 20
        val coins = 20 + correctCount * 10
        viewModelScope.launch {
            repository.recordQuizResult(profile, quiz, percent, xp, coins)
                .onSuccess { emitMessage("Quiz saved! +$xp XP & +$coins Coins!") }
                .onFailure { emitMessage(it.message ?: "Could not save quiz score") }
        }
    }

    fun claimDailyChallenge(profile: UserProfile, dateKey: String, isCorrect: Boolean) {
        if (!isCorrect) {
            emitMessage("Nice try! Read Buttery's hint and try again!")
            return
        }
        if (profile.dailyChallengeDate == dateKey) {
            emitMessage("You already claimed today's 50 Golden Coins!")
            return
        }
        viewModelScope.launch {
            repository.claimDailyReward(profile, dateKey, isSpin = false, rewardCoins = 50)
                .onSuccess { emitMessage("Awesome! +50 Golden Coins & +1 Day Streak!") }
                .onFailure { emitMessage(it.message ?: "Could not claim challenge") }
        }
    }

    fun claimSpinWheel(profile: UserProfile, dateKey: String, rewardCoins: Int) {
        if (profile.dailySpinDate == dateKey) {
            emitMessage("Come back tomorrow for your next Golden Spin!")
            return
        }
        viewModelScope.launch {
            repository.claimDailyReward(profile, dateKey, isSpin = true, rewardCoins = rewardCoins)
                .onSuccess { emitMessage("Golden Wheel landed on +$rewardCoins Coins!") }
                .onFailure { emitMessage(it.message ?: "Could not save spin reward") }
        }
    }

    // --- REDSTONE SOCIAL ACTIONS ---

    fun publishRedstonePost(
        profile: UserProfile,
        title: String,
        description: String,
        postType: String,
        codeSnippet: String = "",
        codeLanguage: String = "",
        imageUri: String = ""
    ) {
        val tCheck = KidSafetyFilter.checkText(title, allowCodeUrls = false)
        if (!tCheck.isClean) {
            emitMessage(tCheck.friendlyMessage)
            return
        }
        val dCheck = KidSafetyFilter.checkText(description, allowCodeUrls = false)
        if (!dCheck.isClean) {
            emitMessage(dCheck.friendlyMessage)
            return
        }
        if (codeSnippet.isNotBlank()) {
            val cCheck = KidSafetyFilter.checkText(codeSnippet, allowCodeUrls = true)
            if (!cCheck.isClean) {
                emitMessage(cCheck.friendlyMessage)
                return
            }
        }
        viewModelScope.launch {
            repository.createRedstonePost(
                profile = profile,
                title = title,
                description = description,
                postType = postType,
                codeSnippet = codeSnippet,
                codeLanguage = codeLanguage,
                imageUri = imageUri
            ).onSuccess {
                val msg = if (profile.ownerAdmin()) {
                    "Post published live on Redstone!"
                } else {
                    "Submitted! Owner will approve your project shortly."
                }
                emitMessage(msg)
            }.onFailure {
                emitMessage(it.message ?: "Could not publish post")
            }
        }
    }

    fun toggleLikePost(post: RedstonePost) {
        viewModelScope.launch {
            repository.toggleLikePost(post)
                .onFailure { emitMessage(it.message ?: "Could not update like") }
        }
    }

    fun addComment(profile: UserProfile, post: RedstonePost, text: String) {
        val check = KidSafetyFilter.checkText(text, allowCodeUrls = false)
        if (!check.isClean) {
            emitMessage(check.friendlyMessage)
            return
        }
        viewModelScope.launch {
            repository.addPostComment(profile, post, text)
                .onSuccess { emitMessage("Comment posted!") }
                .onFailure { emitMessage(it.message ?: "Could not post comment") }
        }
    }

    fun reportPost(post: RedstonePost) {
        viewModelScope.launch {
            repository.reportPost(post)
                .onSuccess { emitMessage("Thank you! Post flagged for Owner review.") }
                .onFailure { emitMessage(it.message ?: "Could not report post") }
        }
    }

    fun saveCodingProject(profile: UserProfile, title: String, language: String, code: String, output: String) {
        val check = KidSafetyFilter.checkText(title, allowCodeUrls = false)
        if (!check.isClean) {
            emitMessage(check.friendlyMessage)
            return
        }
        viewModelScope.launch {
            repository.saveCodingProject(profile, title, language, code, output)
                .onSuccess { emitMessage("Project saved to Coding Corner!") }
                .onFailure { emitMessage(it.message ?: "Could not save project") }
        }
    }

    // --- OWNER ADMIN ACTIONS ---

    fun adminSaveChapter(chapter: Chapter) {
        viewModelScope.launch {
            repository.adminSaveChapter(chapter)
                .onSuccess { emitMessage("Chapter saved & synced live!") }
                .onFailure { emitMessage(it.message ?: "Failed to save chapter") }
        }
    }

    fun adminDeleteChapter(chapterId: String) {
        viewModelScope.launch {
            repository.adminDeleteChapter(chapterId)
                .onSuccess { emitMessage("Chapter deleted") }
                .onFailure { emitMessage(it.message ?: "Delete failed") }
        }
    }

    fun adminSaveQuiz(quiz: Quiz) {
        viewModelScope.launch {
            repository.adminSaveQuiz(quiz)
                .onSuccess { emitMessage("Quiz saved & synced live!") }
                .onFailure { emitMessage(it.message ?: "Failed to save quiz") }
        }
    }

    fun adminDeleteQuiz(quizId: String) {
        viewModelScope.launch {
            repository.adminDeleteQuiz(quizId)
                .onSuccess { emitMessage("Quiz deleted") }
                .onFailure { emitMessage(it.message ?: "Delete failed") }
        }
    }

    fun adminModeratePost(postId: String, status: String, pinned: Boolean, featured: Boolean) {
        viewModelScope.launch {
            repository.adminModeratePost(postId, status, pinned, featured)
                .onSuccess { emitMessage("Post status updated: $status") }
                .onFailure { emitMessage(it.message ?: "Moderation failed") }
        }
    }

    fun adminDeletePost(postId: String) {
        viewModelScope.launch {
            repository.adminDeletePost(postId)
                .onSuccess { emitMessage("Post removed") }
                .onFailure { emitMessage(it.message ?: "Delete failed") }
        }
    }

    fun adminSetUserBanned(userId: String, banned: Boolean) {
        viewModelScope.launch {
            repository.adminSetUserBanned(userId, banned)
                .onSuccess { emitMessage(if (banned) "User suspended" else "User restored") }
                .onFailure { emitMessage(it.message ?: "Action failed") }
        }
    }

    fun adminPublishAnnouncement(
        title: String,
        message: String,
        kind: String,
        scheduleTime: String,
        subject: String
    ) {
        viewModelScope.launch {
            repository.adminPublishAnnouncement(title, message, kind, scheduleTime, subject)
                .onSuccess { emitMessage("Announcement published to all students!") }
                .onFailure { emitMessage(it.message ?: "Publish failed") }
        }
    }

    fun adminDeleteAnnouncement(id: String) {
        viewModelScope.launch {
            repository.adminDeleteAnnouncement(id)
                .onSuccess { emitMessage("Announcement removed") }
                .onFailure { emitMessage(it.message ?: "Delete failed") }
        }
    }

    private fun <T> mergeById(defaults: List<T>, remote: List<T>): List<T> {
        val getId: (T) -> String = { item ->
            when (item) {
                is Chapter -> item.id
                is Quiz -> item.id
                is Experiment -> item.id
                is RedstonePost -> item.id
                is Announcement -> item.id
                is CodingProject -> item.id
                else -> item.hashCode().toString()
            }
        }
        val map = LinkedHashMap<String, T>()
        defaults.forEach { map[getId(it)] = it }
        remote.forEach { map[getId(it)] = it }
        return map.values.toList()
    }
}
