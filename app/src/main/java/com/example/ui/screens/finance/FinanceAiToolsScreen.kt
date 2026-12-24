package com.example.ui.screens.finance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.GuestLocalStore
import com.example.i18n.LocalLanguageCode
import com.example.model.ChatMessage
import com.example.ui.components.MarkdownContent
import com.example.ui.theme.Finance3DCard
import com.example.ui.theme.FinanceAccentSoft
import com.example.ui.theme.FinanceInkMuted
import com.example.ui.theme.FinanceInkPrimary
import com.example.ui.theme.FinanceLavenderPrimary
import com.example.ui.theme.FinanceNegativeBg
import com.example.ui.theme.FinanceNegativeText
import com.example.ui.theme.FinancePillBadge
import com.example.util.LocalActiveCurrency
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.launch
import java.util.UUID

private val aiModes = listOf(
    "ai_assistant" to "AI Assistant",
    "ai_invest_compare" to "Compare Invest.",
    "ai_sip_lumpsum" to "SIP vs Lumpsum",
    "ai_loan_cash" to "Loan vs Cash",
    "ai_budget_analysis" to "Budget Analysis",
    "ai_goal_planning" to "Goal Planning",
    "ai_what_if" to "What-If Sim"
)

private fun presetPromptFor(mode: String, currencyCode: String): List<String> = when (mode) {
    "ai_sip_lumpsum" -> listOf(
        "Compare investing 120000 $currencyCode as SIP vs Lumpsum over 10 years.",
        "When is SIP safer than lumpsum for a beginner?"
    )
    "ai_loan_cash" -> listOf(
        "Should I pay cash or take a 12% loan for a purchase if savings earn 7%?",
        "Explain opportunity cost with a simple example."
    )
    "ai_budget_analysis" -> listOf(
        "Review a 50/30/20 budget for monthly income of 60000 $currencyCode.",
        "How can I cut recurring wants without stress?"
    )
    "ai_goal_planning" -> listOf(
        "Build a step-by-step plan to save for an emergency fund in 12 months.",
        "How do I plan for a 5-year major purchase safely?"
    )
    "ai_what_if" -> listOf(
        "What happens to a 20-year home loan if interest rates jump by 1.5%?",
        "What if I delay starting my monthly SIP by 5 years?"
    )
    "ai_invest_compare" -> listOf(
        "Compare FD, PPF, Gold, and Index SIP for a 7-year goal (risk, liquidity, tax).",
        "Distinguish guaranteed rates vs market-linked returns clearly."
    )
    else -> listOf(
        "Explain Rule of 72 and real return in simple terms.",
        "How should a beginner split savings across emergency cash, FD, and SIP?"
    )
}

@Composable
fun FinanceAiToolsScreen(
    initialMode: String,
    guestStore: GuestLocalStore?,
    isSignedIn: Boolean,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val cur = LocalActiveCurrency.current
    val langCode = LocalLanguageCode.current
    var activeMode by rememberSaveable { mutableStateOf(initialMode.takeIf { id -> aiModes.any { it.first == id } } ?: "ai_assistant") }
    var inputText by rememberSaveable { mutableStateOf("") }
    var messages by remember { mutableStateOf<List<ChatMessage>>(emptyList()) }
    var isGenerating by remember { mutableStateOf(false) }
    var remainingQuota by remember { mutableStateOf(guestStore?.getRemainingAiQuota(isSignedIn)) }

    val sendPrompt: (String) -> Unit = { raw ->
        val prompt = raw.trim()
        if (prompt.isNotEmpty() && !isGenerating) {
            val rem = guestStore?.getRemainingAiQuota(isSignedIn)
            if (rem != null && rem <= 0) {
                messages = messages + ChatMessage(UUID.randomUUID().toString(), false, "Daily AI limit reached. Try again tomorrow or sign in for a higher quota.", isError = true)
            } else {
                inputText = ""
                messages = messages + ChatMessage(UUID.randomUUID().toString(), true, prompt)
                isGenerating = true
                scope.launch {
                    val sys = content("system") {
                        text(
                            """
                            You are DECIDELY's Global Finance AI Assistant.
                            Active user currency: ${cur.code} (${cur.symbol}). Preferred language code: $langCode.
                            RULES:
                            - Format cleanly in mobile-friendly Markdown: short paragraphs, headings (##), bullet lists, bold numbers, comparison tables, and > tips/warnings.
                            - ALWAYS distinguish guaranteed government/bank rates from estimated market-linked returns. NEVER guarantee profits.
                            - Do not invent exact live market prices or tax rulings; mark estimates clearly and advise verifying on official portals (NSE/BSE/AMFI/RBI/central bank).
                            - Keep explanations beginner-friendly with concrete examples.
                            """.trimIndent()
                        )
                    }
                    val fullPrompt = "[Mode: $activeMode | Currency: ${cur.code} | Language: $langCode]\n$prompt"
                    val reply = try {
                        val primary = Firebase.ai.generativeModel(
                            modelName = "gemini-3.5-flash-lite",
                            generationConfig = generationConfig {
                                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.MINIMAL }
                                maxOutputTokens = 4096
                            },
                            systemInstruction = sys
                        )
                        primary.generateContent(fullPrompt).text.orEmpty()
                    } catch (_: Exception) {
                        try {
                            val fallback = Firebase.ai.generativeModel(
                                modelName = "gemini-4-hydrogen",
                                generationConfig = generationConfig {
                                    thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.LOW }
                                    maxOutputTokens = 4096
                                },
                                systemInstruction = sys
                            )
                            fallback.generateContent(fullPrompt).text.orEmpty()
                        } catch (_: Exception) {
                            ""
                        }
                    }
                    isGenerating = false
                    if (reply.isNotBlank()) {
                        guestStore?.consumeAiQuota(isSignedIn)
                        remainingQuota = guestStore?.getRemainingAiQuota(isSignedIn)
                        messages = messages + ChatMessage(UUID.randomUUID().toString(), false, reply.trim())
                    } else {
                        messages = messages + ChatMessage(
                            UUID.randomUUID().toString(), false,
                            "AI service is temporarily unavailable or offline. Please check your connection and retry.",
                            isError = true
                        )
                    }
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier.fillMaxSize().widthIn(max = 840.dp).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FinanceSubHeader(
                title = "AI Finance Tools",
                subtitle = remainingQuota?.let { "$it AI questions left today • ${cur.code}" } ?: "Global AI money guide • ${cur.code}",
                onBack = onBack
            ) {
                if (messages.isNotEmpty()) {
                    IconButton(onClick = { messages = emptyList() }) {
                        Icon(Icons.Outlined.DeleteSweep, contentDescription = "Clear chat", tint = FinanceInkMuted)
                    }
                }
            }

            // Mode selector chips
            androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(aiModes) { (id, label) ->
                    FilterChip(
                        selected = activeMode == id,
                        onClick = { activeMode = id },
                        label = { Text(label, maxLines = 1) }
                    )
                }
            }

            // Chat / Prompt List
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (messages.isEmpty()) {
                    item {
                        Finance3DCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = FinanceLavenderPrimary)
                                    Text("Try a smart finance prompt", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = FinanceInkPrimary)
                                }
                                presetPromptFor(activeMode, cur.code).forEach { p ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = FinanceAccentSoft,
                                        onClick = { sendPrompt(p) },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(p, style = MaterialTheme.typography.bodySmall, color = FinanceInkPrimary, modifier = Modifier.padding(12.dp))
                                    }
                                }
                            }
                        }
                    }
                }
                items(messages, key = { it.id }) { msg ->
                    if (msg.isUser) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            Surface(
                                shape = RoundedCornerShape(18.dp, 18.dp, 4.dp, 18.dp),
                                color = FinanceLavenderPrimary
                            ) {
                                Text(msg.text, style = MaterialTheme.typography.bodyMedium, color = Color.White, modifier = Modifier.padding(12.dp).widthIn(max = 300.dp))
                            }
                        }
                    } else {
                        Finance3DCard(
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = if (msg.isError) FinanceNegativeBg else Color.White
                        ) {
                            Box(modifier = Modifier.padding(14.dp)) {
                                if (msg.isError) {
                                    Text(msg.text, style = MaterialTheme.typography.bodySmall, color = FinanceNegativeText)
                                } else {
                                    MarkdownContent(text = msg.text)
                                }
                            }
                        }
                    }
                }
                if (isGenerating) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(8.dp)) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = FinanceLavenderPrimary)
                            Text("Thinking...", style = MaterialTheme.typography.bodySmall, color = FinanceInkMuted)
                        }
                    }
                }
            }

            FinancePillBadge("Educational guidance only — not licensed investment advice.", FinanceAccentSoft, FinanceInkMuted)

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("Ask about SIP, loans, taxes, budgeting...") },
                    modifier = Modifier.weight(1f).testTag("finance_ai_input"),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp)
                )
                Surface(
                    onClick = { sendPrompt(inputText) },
                    enabled = !isGenerating && inputText.isNotBlank(),
                    shape = RoundedCornerShape(16.dp),
                    color = FinanceLavenderPrimary,
                    modifier = Modifier.size(52.dp).testTag("finance_ai_send")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}
