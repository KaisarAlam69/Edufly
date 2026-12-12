package com.example.data

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "AiTutorRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

sealed interface AiResponseState {
    data object Idle : AiResponseState
    data object Loading : AiResponseState
    data class Streaming(val text: String) : AiResponseState
    data class Success(val text: String) : AiResponseState
    data class Error(val message: String) : AiResponseState
}

class AiTutorRepository {

    private val tutorSystemInstruction = content {
        text(
            "You are Buttery, the friendly Golden Butter Drop mascot tutor in EduFly for students in Classes 6 to 12. " +
                "Always explain like you are teaching a curious 10-to-15-year-old using logic, fun everyday examples, and clear steps—never rote memorization. " +
                "Keep every reply 100% kid-safe, encouraging, positive, and completely free of profanity, violence, or adult topics."
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = tutorSystemInstruction
        )

    private val primaryModel: GenerativeModel by lazy {
        createModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackModel: GenerativeModel by lazy {
        createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; failing over to gemini-3.5-flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model transient error; failing over to gemini-3.5-flash-lite", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    fun streamDoubtAnswer(
        question: String,
        studentClass: Int,
        hinglishMode: Boolean
    ): Flow<AiResponseState> = flow {
        emit(AiResponseState.Loading)
        val langNote = if (hinglishMode) {
            "Use friendly simple English mixed with easy Hinglish phrases so an Indian student connects quickly."
        } else {
            "Use crisp, simple, friendly English."
        }
        val promptText = """
            Student Class: Class $studentClass
            Style: $langNote
            Question: $question

            Give:
            1. Quick 1-sentence Golden Answer
            2. Real-life Butter/Everyday Example
            3. Step-by-step Logic (3 short bullet points)
        """.trimIndent()

        try {
            val accumulated = StringBuilder()
            runWithFallback { model ->
                accumulated.clear()
                model.generateContentStream(promptText).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        accumulated.append(delta)
                    }
                }
            }
            val result = accumulated.toString().trim()
            if (result.isNotBlank()) {
                emit(AiResponseState.Success(result))
            } else {
                emit(AiResponseState.Error("Buttery didn't receive an answer. Please try again!"))
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Doubt solver timed out", e)
            emit(AiResponseState.Error("Request timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Doubt solver error", e)
            emit(AiResponseState.Error(e.localizedMessage ?: "Failed to reach AI Tutor."))
        }
    }

    fun explainSimplerOnWrongAnswer(
        topicTitle: String,
        questionPrompt: String,
        correctAnswer: String
    ): Flow<AiResponseState> = flow {
        emit(AiResponseState.Loading)
        val prompt = """
            A student got a quiz question wrong and needs a super simple, encouraging explanation!
            Topic: $topicTitle
            Question: $questionPrompt
            Correct Answer: $correctAnswer

            Explain WHY this answer is right in 3 short, friendly sentences using a completely fresh real-life example (not technical jargon).
        """.trimIndent()

        try {
            val text = runWithFallback { model ->
                val sb = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    chunk.text?.let { sb.append(it) }
                }
                sb.toString().trim()
            }
            if (text.isNotBlank()) emit(AiResponseState.Success(text))
            else emit(AiResponseState.Error("Could not generate simpler explanation."))
        } catch (e: TimeoutCancellationException) {
            emit(AiResponseState.Error("Explanation timed out. Please retry."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Simpler explanation failed", e)
            emit(AiResponseState.Error(e.localizedMessage ?: "AI explanation unavailable."))
        }
    }

    fun solveHomeworkPhoto(bitmap: Bitmap, extraNote: String): Flow<AiResponseState> = flow {
        emit(AiResponseState.Loading)
        val prompt = content {
            image(bitmap)
            text(
                "Help this student understand the homework problem in the image. " +
                    "Do NOT just dump a raw final answer — teach the Logic Step-by-Step so they learn how to solve similar questions themselves. " +
                    (if (extraNote.isNotBlank()) "Student note: $extraNote" else "")
            )
        }
        try {
            val text = runWithFallback { model ->
                val sb = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    chunk.text?.let { sb.append(it) }
                }
                sb.toString().trim()
            }
            if (text.isNotBlank()) emit(AiResponseState.Success(text))
            else emit(AiResponseState.Error("Could not read the homework image clearly."))
        } catch (e: TimeoutCancellationException) {
            emit(AiResponseState.Error("Homework helper timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Homework photo helper error", e)
            emit(AiResponseState.Error(e.localizedMessage ?: "Homework helper failed."))
        }
    }
}
