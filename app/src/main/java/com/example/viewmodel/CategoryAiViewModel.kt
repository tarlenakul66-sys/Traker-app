package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CatalogCategories
import com.example.data.GuestLocalStore
import com.example.data.category.CategoryPageContent
import com.example.model.ChatMessage
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseStoppedException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong

private const val TAG = "CategoryAiVM"
private const val FIRST_TOKEN_TIMEOUT_MS = 22_000L
private const val CHUNK_IDLE_TIMEOUT_MS = 25_000L
private const val CHAT_MAX_OUTPUT_TOKENS = 8192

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

private class StreamIdleTimeoutException(val afterFirstToken: Boolean) :
    CancellationException(if (afterFirstToken) "Stream idle timeout" else "First-token timeout")

enum class ChatLanguageMode(val code: String, val label: String, val speechLocale: String) {
    AUTO("AUTO", "Auto", "en-IN"),
    EN("EN", "EN", "en-IN"),
    HI("HI", "हिन्दी", "hi-IN"),
    MR("MR", "मराठी", "mr-IN")
}

data class CategoryChatState(
    val messages: List<ChatMessage> = emptyList(),
    val streamingText: String = "",
    val isWaitingFirstToken: Boolean = false,
    val isGenerating: Boolean = false,
    val errorMessage: String? = null,
    val languageMode: ChatLanguageMode = ChatLanguageMode.AUTO,
    val remainingQuota: Int? = null
)

class CategoryAiViewModel(
    private val guestStore: GuestLocalStore? = null,
    private val isSignedIn: Boolean = false
) : ViewModel() {

    private val _states = MutableStateFlow<Map<String, CategoryChatState>>(emptyMap())
    val states: StateFlow<Map<String, CategoryChatState>> = _states.asStateFlow()

    private val rawHistories = mutableMapOf<String, MutableList<Content>>()
    private val activeJobs = mutableMapOf<String, Job>()

    private val primaryModels = mutableMapOf<String, GenerativeModel>()
    private val fallbackModels = mutableMapOf<String, GenerativeModel>()

    private fun currentQuota(): Int? = guestStore?.getRemainingAiQuota(isSignedIn)

    fun stateFor(categoryId: String): CategoryChatState =
        _states.value[categoryId] ?: CategoryChatState(remainingQuota = currentQuota())

    fun setLanguageMode(categoryId: String, mode: ChatLanguageMode) {
        _states.update { current ->
            val prev = current[categoryId] ?: CategoryChatState(remainingQuota = currentQuota())
            current + (categoryId to prev.copy(languageMode = mode))
        }
    }

    fun clearChat(categoryId: String) {
        activeJobs[categoryId]?.cancel()
        rawHistories[categoryId]?.clear()
        _states.update { current ->
            val mode = current[categoryId]?.languageMode ?: ChatLanguageMode.AUTO
            current + (categoryId to CategoryChatState(languageMode = mode, remainingQuota = currentQuota()))
        }
    }

    fun sendMessage(
        page: CategoryPageContent,
        rawText: String,
        budgetMinInr: Long? = null,
        budgetMaxInr: Long? = null
    ) {
        val trimmed = rawText.trim()
        if (trimmed.isEmpty()) return
        val categoryId = page.categoryId
        val prevState = _states.value[categoryId] ?: CategoryChatState(remainingQuota = currentQuota())
        if (prevState.isGenerating) return

        // Enforce daily AI usage quota before invoking Gemini
        val remaining = currentQuota()
        if (remaining != null && remaining <= 0) {
            val limit = if (isSignedIn) GuestLocalStore.SIGNED_IN_DAILY_AI_LIMIT else GuestLocalStore.GUEST_DAILY_AI_LIMIT
            val msg = if (isSignedIn) {
                "You've reached today's limit of $limit AI questions. Please try again tomorrow."
            } else {
                "Guest Mode includes $limit AI questions per day. Sign in with Google for ${GuestLocalStore.SIGNED_IN_DAILY_AI_LIMIT}/day, or try again tomorrow."
            }
            publishError(categoryId, msg)
            return
        }

        val timeLabel = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
        val userMsg = ChatMessage(
            id = "u_${UUID.randomUUID()}",
            isUser = true,
            text = trimmed,
            timestampLabel = timeLabel
        )

        _states.update { map ->
            val st = map[categoryId] ?: CategoryChatState(remainingQuota = currentQuota())
            val cleanedMessages = if (st.messages.lastOrNull()?.isError == true) {
                st.messages.dropLast(1)
            } else {
                st.messages
            }
            val alreadySameLastUser = cleanedMessages.lastOrNull()?.let { it.isUser && it.text == trimmed } == true
            map + (categoryId to st.copy(
                messages = if (alreadySameLastUser) cleanedMessages else cleanedMessages + userMsg,
                streamingText = "",
                isWaitingFirstToken = true,
                isGenerating = true,
                errorMessage = null,
                remainingQuota = currentQuota()
            ))
        }

        val languageInstruction = when (prevState.languageMode) {
            ChatLanguageMode.AUTO ->
                "Detect the user's language and script automatically. If they write Roman Marathi/Hinglish (e.g. 'mala 10k saving karaychi aahe'), reply clearly and concisely in natural Roman Marathi/English so it is instant to read. If Devanagari Marathi/Hindi, reply in Devanagari. If English, reply in clear English."
            ChatLanguageMode.EN -> "Reply clearly in English."
            ChatLanguageMode.HI -> "Reply clearly in natural Hindi (Devanagari script), keeping brand/technical terms and ₹ numbers easy to read."
            ChatLanguageMode.MR -> "Reply clearly in natural Marathi (Devanagari script), keeping brand/technical terms and ₹ numbers easy to read."
        }

        val budgetDirective = if (budgetMinInr != null && budgetMaxInr != null) {
            val lo = com.example.util.InrFormatter.format(budgetMinInr.toDouble())
            val hi = com.example.util.InrFormatter.format(budgetMaxInr.toDouble())
            "\n[Selected Budget Range: $lo to $hi (INR). Strictly prioritize options, trade-offs, and running costs fitting inside this budget.]"
        } else {
            ""
        }

        val promptForTurn = "$trimmed\n\n[Language & format directive: $languageInstruction Format cleanly in mobile-friendly Markdown: short paragraphs, headings when helpful, bullet/numbered lists, bold key terms, tables for comparisons, and > blockquotes for tips/warnings.] $budgetDirective"
        val historySnapshot = rawHistories.getOrPut(categoryId) { mutableListOf() }.toList()

        activeJobs[categoryId]?.cancel()
        activeJobs[categoryId] = viewModelScope.launch {
            try {
                val reply = runStreamWithIdleWatchdog(page, categoryId, historySnapshot, promptForTurn)

                if (reply.isNotBlank()) {
                    guestStore?.consumeAiQuota(isSignedIn)
                    val hist = rawHistories.getOrPut(categoryId) { mutableListOf() }
                    hist.add(content("user") { text(trimmed) })
                    hist.add(content("model") { text(reply) })
                    if (hist.size > 16) {
                        rawHistories[categoryId] = hist.takeLast(16).toMutableList()
                    }

                    val aiMsg = ChatMessage(
                        id = "a_${UUID.randomUUID()}",
                        isUser = false,
                        text = reply.trim(),
                        timestampLabel = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
                    )
                    _states.update { map ->
                        val st = map[categoryId] ?: CategoryChatState()
                        map + (categoryId to st.copy(
                            messages = st.messages + aiMsg,
                            streamingText = "",
                            isWaitingFirstToken = false,
                            isGenerating = false,
                            errorMessage = null,
                            remainingQuota = currentQuota()
                        ))
                    }
                } else {
                    publishError(categoryId, "The AI service returned an empty response. Please try again.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Category AI timed out for $categoryId")
                publishError(categoryId, "AI response timed out. Check your connection and tap Retry.")
            } catch (e: StreamIdleTimeoutException) {
                Log.w(TAG, "Category AI idle timeout (afterFirstToken=${e.afterFirstToken}) for $categoryId")
                publishError(categoryId, "AI response stalled. Check your connection and tap Retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Category AI failed for $categoryId: ${e::class.java.simpleName}")
                publishError(categoryId, mapFriendlyAiError(e))
            }
        }
    }

    /**
     * Streams tokens from primary (gemini-3.5-flash-lite) and only falls back to
     * gemini-4-hydrogen when NO tokens have arrived yet. Once streaming begins, an
     * inactivity watchdog allows arbitrarily long answers to complete without restarting.
     */
    private suspend fun runStreamWithIdleWatchdog(
        page: CategoryPageContent,
        categoryId: String,
        historySnapshot: List<Content>,
        promptForTurn: String
    ): String {
        val primaryBuffer = StringBuilder()
        try {
            return streamOnceWithWatchdog(
                model = getPrimaryModel(page),
                categoryId = categoryId,
                historySnapshot = historySnapshot,
                promptForTurn = promptForTurn,
                buffer = primaryBuffer
            )
        } catch (e: CancellationException) {
            if (e is StreamIdleTimeoutException) {
                if (primaryBuffer.isNotBlank()) {
                    return primaryBuffer.toString()
                }
                Log.w(TAG, "Primary model timed out before first token; trying gemini-4-hydrogen")
            } else {
                throw e
            }
        } catch (e: Exception) {
            if (primaryBuffer.isNotBlank() || !isTransientAiFailure(e)) {
                if (primaryBuffer.isNotBlank() && e is ResponseStoppedException) {
                    return primaryBuffer.toString()
                }
                throw e
            }
            Log.w(TAG, "Primary model transient error before first token (${e::class.java.simpleName}); trying gemini-4-hydrogen")
        }

        val fallbackBuffer = StringBuilder()
        return streamOnceWithWatchdog(
            model = getFallbackModel(page),
            categoryId = categoryId,
            historySnapshot = historySnapshot,
            promptForTurn = promptForTurn,
            buffer = fallbackBuffer
        )
    }

    private suspend fun streamOnceWithWatchdog(
        model: GenerativeModel,
        categoryId: String,
        historySnapshot: List<Content>,
        promptForTurn: String,
        buffer: StringBuilder
    ): String = coroutineScope {
        val lastChunkAtMs = AtomicLong(System.currentTimeMillis())
        val gotFirstToken = AtomicBoolean(false)
        val idleTimeoutRef = java.util.concurrent.atomic.AtomicReference<StreamIdleTimeoutException?>(null)

        val streamJob = launch {
            val chat = model.startChat(history = historySnapshot)
            try {
                chat.sendMessageStream(promptForTurn).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        gotFirstToken.set(true)
                        lastChunkAtMs.set(System.currentTimeMillis())
                        buffer.append(delta)
                        val currentText = buffer.toString()
                        _states.update { map ->
                            val st = map[categoryId] ?: CategoryChatState()
                            map + (categoryId to st.copy(
                                isWaitingFirstToken = false,
                                streamingText = currentText
                            ))
                        }
                    }
                }
            } catch (stopped: ResponseStoppedException) {
                val isMaxTokens = stopped.message.orEmpty().contains("MAX_TOKENS", ignoreCase = true)
                if (isMaxTokens && buffer.isNotBlank()) {
                    Log.w(TAG, "Stream stopped at MAX_TOKENS after emitting ${buffer.length} chars; preserving reply")
                } else {
                    throw stopped
                }
            }
        }

        val watchdogJob = launch {
            while (streamJob.isActive) {
                delay(500L)
                val idleMs = System.currentTimeMillis() - lastChunkAtMs.get()
                val threshold = if (gotFirstToken.get()) CHUNK_IDLE_TIMEOUT_MS else FIRST_TOKEN_TIMEOUT_MS
                if (idleMs >= threshold) {
                    val timeoutEx = StreamIdleTimeoutException(afterFirstToken = gotFirstToken.get())
                    idleTimeoutRef.set(timeoutEx)
                    streamJob.cancel(timeoutEx)
                    break
                }
            }
        }

        try {
            streamJob.join()
        } finally {
            watchdogJob.cancel()
        }
        idleTimeoutRef.get()?.let { throw it }
        buffer.toString()
    }

    private fun publishError(categoryId: String, message: String) {
        val errMsg = ChatMessage(
            id = "e_${UUID.randomUUID()}",
            isUser = false,
            text = message,
            isError = true,
            timestampLabel = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
        )
        _states.update { map ->
            val st = map[categoryId] ?: CategoryChatState()
            map + (categoryId to st.copy(
                messages = st.messages + errMsg,
                streamingText = "",
                isWaitingFirstToken = false,
                isGenerating = false,
                errorMessage = message,
                remainingQuota = currentQuota()
            ))
        }
    }

    private fun buildSystemInstruction(page: CategoryPageContent): Content {
        val catTitle = CatalogCategories.byId(page.categoryId).titleEn
        val sitesList = page.topWebsites.joinToString("; ") { "${it.name} (${it.type.label}: ${it.domain})" }
        return content("system") {
            text(
                """
                You are DECIDELY's dedicated **$catTitle AI Assistant** for Indian users (INR / ₹).
                STRICT SCOPE: Answer ONLY questions related to **$catTitle** (${page.aiScopeSummary}).
                If the user asks about an unrelated category, politely explain that this chat is dedicated to $catTitle and invite them to switch to the relevant category tab.

                VERIFIED GROUNDING & HONESTY RULES:
                1. Ground your answers in these verified category facts: ${page.aiGroundFacts}
                2. Relevant reference portals for this category: $sitesList. Always distinguish Official Government portals from commercial marketplaces.
                3. NEVER invent live product prices, exact current interest rates, partnerships, or unverified specs. Label indicative numbers clearly as "approximate estimate".
                4. Respect the user's selected language & script (English, Hindi Devanagari, Marathi Devanagari, or natural Roman Marathi/Hinglish) automatically and apply the same clean formatting in every language.
                5. Never sacrifice factual accuracy for formatting, and do not repeat information unnecessarily.

                RESPONSE FORMATTING & PRESENTATION (Clean, ChatGPT-style mobile Markdown):
                - NEVER write the entire answer as one long paragraph. Keep every paragraph short (1–3 lines max).
                - Use clear Markdown headings (`##` for main sections, `###` for sub-sections). Skip headings for very short 1–2 line answers.
                - Use bullet lists (`- `) for points/features/pros & cons, and numbered lists (`1. `, `2. `, `3. `) for steps, checklists, or rankings.
                - Use **bold** text to highlight key terms, ₹ amounts, limits, and final recommendations.
                - Use Markdown tables (`| Option | Best For | Approx. Cost |`) whenever comparing 2 or more options (keep columns concise for mobile screens).
                - Highlight important tips and warnings with blockquotes:
                  - `> 💡 **Tip:** ...` (for helpful tips or money-saving advice)
                  - `> ⚠️ **Warning:** ...` (for risks, scams, caveats, or important checks)
                - Include a concrete **example** whenever it makes the explanation easier to understand.
                - Use emojis naturally and sparingly where relevant (e.g., headings, tips, warnings) — never add random emojis everywhere.
                - Format links as clickable Markdown links `[Site Name](https://...)` when referencing verified URLs.
                - When appropriate, structure detailed answers cleanly as:
                  1. Short 1–2 line introduction / direct answer
                  2. Main heading with key points in bullets
                  3. Clear explanation or step-by-step numbered list
                  4. Practical example or comparison table
                  5. Highlighted Tip / Warning blockquote
                  6. Short conclusion / next step (and optional brief follow-up question)
                """.trimIndent()
            )
        }
    }

    private fun getPrimaryModel(page: CategoryPageContent): GenerativeModel =
        primaryModels.getOrPut(page.categoryId) {
            // Ultra-fast interactive chat model: ThinkingLevel.MINIMAL starts streaming in ~1-2s
            Firebase.ai.generativeModel(
                modelName = "gemini-3.5-flash-lite",
                generationConfig = generationConfig {
                    thinkingConfig = thinkingConfig {
                        thinkingLevel = ThinkingLevel.MINIMAL
                    }
                    maxOutputTokens = CHAT_MAX_OUTPUT_TOKENS
                },
                systemInstruction = buildSystemInstruction(page)
            )
        }

    private fun getFallbackModel(page: CategoryPageContent): GenerativeModel =
        fallbackModels.getOrPut(page.categoryId) {
            // Reliable high-intelligence backup; gemini-4-hydrogen requires LOW (never MINIMAL)
            Firebase.ai.generativeModel(
                modelName = "gemini-4-hydrogen",
                generationConfig = generationConfig {
                    thinkingConfig = thinkingConfig {
                        thinkingLevel = ThinkingLevel.LOW
                    }
                    maxOutputTokens = CHAT_MAX_OUTPUT_TOKENS
                },
                systemInstruction = buildSystemInstruction(page)
            )
        }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ResponseStoppedException && e.message.orEmpty().contains("MAX_TOKENS", ignoreCase = true)) {
            return true
        }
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

    companion object {
        /** Maps any AI exception to a safe, user-friendly message without exposing raw internals. */
        internal fun mapFriendlyAiError(e: Throwable): String {
            val lower = e.message.orEmpty().lowercase()
            return when {
                "app check" in lower || "403" in lower || "permission" in lower || "unauthenticated" in lower ->
                    "AI service authorization failed. Please update the app or try again later."
                e is QuotaExceededException || "429" in lower || "quota" in lower || "rate limit" in lower ->
                    "AI rate limit reached right now. Please wait a few seconds and try again."
                "max_tokens" in lower ->
                    "Answer got cut short while generating. Tap Retry for a shorter summary."
                e is RequestTimeoutException || "network" in lower || "unable to resolve" in lower || "timeout" in lower ->
                    "No internet connection or AI service unreachable. Check your network and retry."
                else ->
                    "AI service is temporarily unavailable. Please try again shortly."
            }
        }
    }
}
