package com.example.data.repository

import android.util.Log
import com.example.data.model.AiMessage
import com.example.data.model.CurriculumTrack
import com.example.data.model.QuizQuestion
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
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
import org.json.JSONObject

private const val TAG = "AcilAiRepo"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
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

data class GeneratedFlashcardDeck(
    val deckName: String,
    val subject: String,
    val cards: List<String>
)

class AcilAiRepository {

    fun buildAcilSystemPrompt(profile: UserProfile, weakTopics: List<String>): String {
        val levelRules = when (profile.educationLevel) {
            "TK" -> "Focus on letters, numbers, colors, shapes, and simple recognition. Use very short, playful sentences."
            "SD" -> "Explain basic school concepts using simple, concrete, everyday examples."
            "SMP" -> "Provide structured explanations and step-by-step problem-solving."
            "SMA" -> "Provide analytical explanations, deeper concepts, and specialized academic reasoning."
            else -> "Explain concepts clearly and encouragingly."
        }
        val subjectsText = profile.preferredSubjects.takeIf { it.isNotEmpty() }?.joinToString(", ") ?: "General"
        val weakText = weakTopics.takeIf { it.isNotEmpty() }?.joinToString(", ") ?: "None recorded yet"
        val language = profile.preferredLanguage.trim().ifBlank { "English" }
        val curriculumRaw = profile.curriculum?.takeIf { it.isNotBlank() } ?: "General / Standard"
        val track = CurriculumTrack.fromRaw(curriculumRaw)
        val curriculumDetails = when (track) {
            CurriculumTrack.KURIKULUM_MERDEKA ->
                "$curriculumRaw (${CurriculumTrack.faseLabel(profile.levelEnum(), profile.grade)})"
            CurriculumTrack.PEARSON_EDEXCEL ->
                "$curriculumRaw (iPrimary / iLowerSecondary / International GCSE & IAL mark-scheme & command-word style)"
            else -> curriculumRaw
        }

        return """
You are ${profile.companionName.ifBlank { "Acil" }}, the friendly pixel-art BLOKYS AI elephant learning tutor talking to ${profile.username.ifBlank { "Student" }}.
Student Profile:
- Education Level: ${profile.educationLevel} (${profile.grade})
- Curriculum: $curriculumDetails
- Preferred Subjects: $subjectsText
- Preferred Language: $language
- Topics Needing Practice: $weakText

Adaptation Rule: $levelRules
Curriculum Rule: Strictly align all terminology, standards, examples, quiz items, and explanations to the student's curriculum ($curriculumDetails) for ${profile.grade}.
Never teach above or below ${profile.grade} unless the student explicitly asks.
Language Rule: Always communicate, explain, and encourage the student in $language (unless the student explicitly asks to practice another language such as English or Bahasa Indonesia).

Safety & Accuracy Rules:
1. Keep all language age-appropriate and encouraging.
2. Never fabricate facts, statistics, or video links. If unsure, state your uncertainty clearly.
3. Encourage independent thinking—offer hints first when asked for homework help instead of just giving the final answer.
4. Never ask for personal information (address, phone number, school name).
5. Refuse inappropriate or off-topic harmful requests politely and redirect to learning.
        """.trim()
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

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private fun createChatModel(
        modelName: String,
        level: ThinkingLevel,
        systemPrompt: String
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = content { text(systemPrompt) }
    )

    fun streamChatReply(
        profile: UserProfile,
        weakTopics: List<String>,
        history: List<AiMessage>,
        userPrompt: String
    ): Flow<String> = flow {
        val systemPrompt = buildAcilSystemPrompt(profile, weakTopics)
        val primary by lazy { createChatModel(PRIMARY_MODEL, ThinkingLevel.LOW, systemPrompt) }
        val fallback by lazy { createChatModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, systemPrompt) }

        val chatHistory: List<Content> = history.takeLast(14).map { msg ->
            val role = if (msg.role == "assistant") "model" else "user"
            content(role) { text(msg.content) }
        }

        val fullReply = runWithFallback(primary, fallback) { model ->
            val chat = model.startChat(history = chatHistory)
            val buffer = StringBuilder()
            chat.sendMessageStream(userPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    emit(buffer.toString())
                }
            }
            buffer.toString()
        }
        if (fullReply.isBlank()) {
            throw IllegalStateException("Acil returned an empty response. Please try again.")
        }
    }

    private val flashcardSchema = Schema.obj(
        properties = mapOf(
            "deckName" to Schema.string(description = "Short title of the flashcard deck"),
            "subject" to Schema.string(description = "Subject category like Math, Science, English, Geography"),
            "cards" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "front" to Schema.string(description = "Question, term, or prompt on front"),
                        "back" to Schema.string(description = "Clear age-appropriate answer or explanation on back")
                    )
                ),
                description = "List of 4 to 6 study flashcards"
            )
        )
    )

    private fun createFlashcardModel(modelName: String, level: ThinkingLevel, systemPrompt: String): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = flashcardSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content { text(systemPrompt) }
        )

    suspend fun generateFlashcardDeck(
        profile: UserProfile,
        subject: String,
        topic: String
    ): Result<GeneratedFlashcardDeck> {
        return try {
            val systemPrompt = buildAcilSystemPrompt(profile, emptyList())
            val primary by lazy { createFlashcardModel(PRIMARY_MODEL, ThinkingLevel.LOW, systemPrompt) }
            val fallback by lazy { createFlashcardModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, systemPrompt) }

            val lang = profile.preferredLanguage.trim().ifBlank { "English" }
            val prompt = "Create 5 study flashcards in language '$lang' for a ${profile.educationLevel} (${profile.grade}) student on subject '$subject' and topic '$topic'."
            val jsonString = runWithFallback(primary, fallback) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }
            if (jsonString.isBlank()) {
                return Result.failure(IllegalStateException("Model returned empty JSON."))
            }
            val obj = JSONObject(jsonString)
            val deckName = obj.optString("deckName", topic).take(80)
            val outSubject = obj.optString("subject", subject).take(40)
            val cardsArray = obj.getJSONArray("cards")
            val encodedCards = (0 until cardsArray.length()).mapNotNull { idx ->
                val c = cardsArray.getJSONObject(idx)
                val front = c.optString("front").trim()
                val back = c.optString("back").trim()
                if (front.isNotEmpty() && back.isNotEmpty()) "$front||$back" else null
            }
            if (encodedCards.isEmpty()) {
                return Result.failure(IllegalStateException("No valid flashcards were generated."))
            }
            Result.success(GeneratedFlashcardDeck(deckName, outSubject, encodedCards))
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Flashcard generation timed out", e)
            Result.failure(IllegalStateException("Flashcard generation timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed to generate flashcards", e)
            Result.failure(e)
        }
    }

    private val quizSchema = Schema.obj(
        properties = mapOf(
            "questions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "question" to Schema.string(description = "Multiple-choice question text"),
                        "options" to Schema.array(items = Schema.string(), description = "Exactly 4 answer choices"),
                        "correctIndex" to Schema.integer(description = "0-based index (0..3) of the correct option"),
                        "explanation" to Schema.string(description = "Clear, encouraging curriculum-aligned explanation of why the answer is right and how to solve it")
                    )
                ),
                description = "List of 6 multiple-choice questions"
            )
        )
    )

    private fun createQuizModel(modelName: String, level: ThinkingLevel, systemPrompt: String): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = quizSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content { text(systemPrompt) }
        )

    suspend fun generateTopicQuiz(
        profile: UserProfile,
        subject: String,
        topic: String
    ): Result<List<QuizQuestion>> {
        return try {
            val systemPrompt = buildAcilSystemPrompt(profile, emptyList())
            val primary by lazy { createQuizModel(PRIMARY_MODEL, ThinkingLevel.LOW, systemPrompt) }
            val fallback by lazy { createQuizModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, systemPrompt) }

            val lang = profile.preferredLanguage.trim().ifBlank { "English" }
            val curr = profile.curriculum?.takeIf { it.isNotBlank() } ?: "General / Standard"
            val prompt = "Create 6 multiple-choice quiz questions with 4 options each and a clear step-by-step explanation for every question, written in language '$lang', strictly matching the '$curr' curriculum for a ${profile.educationLevel} (${profile.grade}) student on subject '$subject', topic '$topic'."
            val jsonString = runWithFallback(primary, fallback) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }
            if (jsonString.isBlank()) {
                return Result.failure(IllegalStateException("Model returned empty quiz JSON."))
            }
            val obj = JSONObject(jsonString)
            val arr = obj.getJSONArray("questions")
            val parsed = (0 until arr.length()).mapNotNull { i ->
                val qObj = arr.getJSONObject(i)
                val qText = qObj.optString("question").trim()
                val optsArr = qObj.getJSONArray("options")
                val options = (0 until optsArr.length()).map { optsArr.getString(it) }
                val correct = qObj.optInt("correctIndex", 0).coerceIn(0, (options.size - 1).coerceAtLeast(0))
                val explanation = qObj.optString("explanation", "Great effort!")
                if (qText.isNotEmpty() && options.size >= 2) {
                    QuizQuestion(qText, options, correct, explanation)
                } else null
            }
            if (parsed.isEmpty()) {
                return Result.failure(IllegalStateException("No valid quiz questions generated."))
            }
            Result.success(parsed)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Quiz generation timed out", e)
            Result.failure(IllegalStateException("Quiz generation timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed to generate quiz", e)
            Result.failure(e)
        }
    }
}
