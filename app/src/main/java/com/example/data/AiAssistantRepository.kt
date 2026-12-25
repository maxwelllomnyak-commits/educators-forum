package com.example.data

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
import kotlinx.coroutines.withTimeout

private const val TAG = "AiAssistantRepo"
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
    "deadline exceeded",
)

data class AiGeneratorRequest(
    val toolType: String,
    val educationLevel: String,
    val grade: String,
    val learningArea: String,
    val strand: String,
    val subStrand: String,
    val term: String,
    val outcomes: String,
    val extraNotes: String
)

class AiAssistantRepository {
    private val systemPrompt = content {
        text(
            "You are an expert Kenyan Competency-Based Education (CBE/CBC) curriculum design assistant for Educators Forum. " +
                "Generate well-structured, practical, classroom-ready drafts tailored to Kenyan teachers and learners. " +
                "Never claim official KICD or TSC approval or endorsement. Always include a clear header noting it is an AI-Assisted Draft requiring teacher review for curriculum accuracy. " +
                "Avoid asking for or inventing any learner personal data."
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = systemPrompt
        )

    private val primaryModel by lazy {
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    suspend fun generateDraftStream(
        request: AiGeneratorRequest,
        onChunk: (String) -> Unit
    ): String {
        val prompt = buildString {
            appendLine("Create a complete, structured Kenyan CBE **${request.toolType}** draft.")
            appendLine("Education Level: ${request.educationLevel}")
            appendLine("Grade: ${request.grade}")
            appendLine("Learning Area: ${request.learningArea}")
            appendLine("Term: ${request.term}")
            if (request.strand.isNotBlank()) appendLine("Strand: ${request.strand}")
            if (request.subStrand.isNotBlank()) appendLine("Sub-strand: ${request.subStrand}")
            if (request.outcomes.isNotBlank()) appendLine("Specific Learning Outcomes: ${request.outcomes}")
            if (request.extraNotes.isNotBlank()) appendLine("Additional Teacher Requirements: ${request.extraNotes}")
            appendLine()
            appendLine("Format cleanly using clear headings, numbered steps, tables (plain text formatted), core competencies, values, PCIs, learning resources, and assessment rubric/checks where relevant.")
            appendLine("Start with: [AI-ASSISTED DRAFT — REVIEW FOR CURRICULUM ACCURACY BEFORE CLASSROOM USE]")
        }

        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) {
                streamFromModel(primaryModel, prompt, onChunk)
            }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; failing over to gemini-3.5-flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; failing over to gemini-3.5-flash-lite", e)
        }

        return withTimeout(FALLBACK_TIMEOUT_MS) {
            streamFromModel(fallbackModel, prompt, onChunk)
        }
    }

    private suspend fun streamFromModel(
        model: GenerativeModel,
        prompt: String,
        onChunk: (String) -> Unit
    ): String {
        val buffer = StringBuilder()
        model.generateContentStream(prompt).collect { chunk ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) {
                buffer.append(delta)
                onChunk(buffer.toString())
            }
        }
        return buffer.toString()
    }
}
