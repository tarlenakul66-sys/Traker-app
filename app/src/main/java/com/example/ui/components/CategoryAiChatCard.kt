package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.StopCircle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import androidx.core.content.ContextCompat
import com.example.data.category.CategoryPageContent
import com.example.model.ChatMessage
import com.example.viewmodel.CategoryChatState
import com.example.viewmodel.ChatLanguageMode

@Composable
fun CategoryAiChatCard(
    page: CategoryPageContent,
    chatState: CategoryChatState,
    onSelectLanguageMode: (ChatLanguageMode) -> Unit,
    onSendMessage: (String) -> Unit,
    onClearChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val voice = rememberVoiceAssistantController()
    var inputText by remember(page.categoryId) { mutableStateOf("") }
    var lastUserPrompt by remember(page.categoryId) { mutableStateOf("") }

    val startVoiceCapture: () -> Unit = {
        val localeTag = when (chatState.languageMode) {
            ChatLanguageMode.MR -> "mr-IN"
            ChatLanguageMode.HI -> "hi-IN"
            else -> "en-IN"
        }
        voice.startListening(localeTag) { transcript, _ ->
            inputText = transcript
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startVoiceCapture()
        } else {
            voice.reportPermissionDenied()
        }
    }

    val handleMicClick: () -> Unit = {
        if (voice.isListening) {
            voice.stopListening()
        } else {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                startVoiceCapture()
            } else {
                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("category_ai_card_${page.categoryId}"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = page.aiTitle,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "9. ${page.aiTitle}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (chatState.remainingQuota != null) {
                                "Live AI • Auto EN / हिन्दी / मराठी • ${chatState.remainingQuota} left today"
                            } else {
                                "Live AI • Auto EN / हिन्दी / मराठी"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
                if (chatState.messages.isNotEmpty()) {
                    IconButton(
                        onClick = {
                            voice.stopSpeaking()
                            onClearChat()
                        },
                        modifier = Modifier.testTag("cat_ai_clear_${page.categoryId}")
                    ) {
                        Icon(
                            Icons.Outlined.DeleteSweep,
                            contentDescription = "Clear conversation",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Text(
                text = "Context locked to: ${page.aiScopeSummary}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Language Mode Switcher (Auto / EN / HI / MR)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ChatLanguageMode.entries) { mode ->
                    FilterChip(
                        selected = chatState.languageMode == mode,
                        onClick = { onSelectLanguageMode(mode) },
                        label = { Text(mode.label, style = MaterialTheme.typography.labelMedium) },
                        modifier = Modifier.testTag("cat_ai_lang_${mode.code}")
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            // Starter Prompts when empty
            if (chatState.messages.isEmpty() && !chatState.isGenerating) {
                Text(
                    text = "Ask in English, हिन्दी, मराठी, or mixed language:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    page.aiStarterPrompts.forEach { prompt ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    lastUserPrompt = prompt
                                    onSendMessage(prompt)
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                        ) {
                            Text(
                                text = prompt,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }

            // Messages Thread
            if (chatState.messages.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    chatState.messages.forEach { msg ->
                        CategoryChatBubble(
                            msg = msg,
                            isSpeakingThis = voice.isSpeaking && voice.speakingMessageId == msg.id,
                            onToggleSpeak = {
                                val pref = if (chatState.languageMode == ChatLanguageMode.AUTO) "AUTO"
                                else chatState.languageMode.speechLocale
                                voice.speak(msg.id, msg.text, pref)
                            },
                            onRetry = if (msg.isError && lastUserPrompt.isNotBlank()) {
                                { onSendMessage(lastUserPrompt) }
                            } else null
                        )
                    }
                }
            }

            // Immediate Typing Indicator
            AnimatedVisibility(visible = chatState.isWaitingFirstToken) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                        Text(
                            text = "Thinking in ${page.aiTitle} context...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Streaming Response Bubble (rendered live with Markdown)
            AnimatedVisibility(visible = chatState.streamingText.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(
                        topStart = 18.dp,
                        topEnd = 18.dp,
                        bottomStart = 4.dp,
                        bottomEnd = 18.dp
                    ),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.85f)
                    ),
                    modifier = Modifier.fillMaxWidth(0.96f)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        MarkdownContent(
                            text = chatState.streamingText,
                            textColor = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(12.dp),
                                strokeWidth = 1.6.dp
                            )
                            Text(
                                text = "Writing...",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // Voice status / error notice
            if (voice.isListening) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Listening (${chatState.languageMode.label})... speak now",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        TextButton(onClick = { voice.stopListening() }) {
                            Text("Stop")
                        }
                    }
                }
            }
            voice.voiceError?.let { vErr ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Outlined.ErrorOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = vErr,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { voice.clearError() }) { Text("OK") }
                }
            }

            // Composer Row with Mic + Text + Send
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(
                    onClick = handleMicClick,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (voice.isListening) MaterialTheme.colorScheme.errorContainer
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .testTag("cat_ai_mic_${page.categoryId}")
                ) {
                    Icon(
                        imageVector = if (voice.isListening) Icons.Outlined.StopCircle else Icons.Outlined.Mic,
                        contentDescription = if (voice.isListening) "Stop listening" else "Voice input",
                        tint = if (voice.isListening) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.primary
                    )
                }

                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = {
                        Text(
                            text = "Ask in EN / हिन्दी / मराठी...",
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1
                        )
                    },
                    maxLines = 3,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("cat_ai_input_${page.categoryId}"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    )
                )

                IconButton(
                    onClick = {
                        val toSend = inputText.trim()
                        if (toSend.isNotEmpty() && !chatState.isGenerating) {
                            lastUserPrompt = toSend
                            inputText = ""
                            voice.stopListening()
                            onSendMessage(toSend)
                        }
                    },
                    enabled = inputText.isNotBlank() && !chatState.isGenerating,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (inputText.isNotBlank() && !chatState.isGenerating)
                                MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .testTag("cat_ai_send_${page.categoryId}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send question",
                        tint = if (inputText.isNotBlank() && !chatState.isGenerating)
                            MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = "Connected live via Firebase AI Logic (Gemini). Responses are informational—verify live prices, taxes & official rules before purchasing.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Suppress("DEPRECATION")
@Composable
private fun CategoryChatBubble(
    msg: ChatMessage,
    isSpeakingThis: Boolean,
    onToggleSpeak: () -> Unit,
    onRetry: (() -> Unit)?
) {
    val clipboard = LocalClipboardManager.current
    var copied by remember(msg.id) { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1800)
            copied = false
        }
    }

    val isFormattedAi = !msg.isUser && !msg.isError

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(if (isFormattedAi) 0.96f else 0.88f),
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (msg.isUser) 18.dp else 4.dp,
                bottomEnd = if (msg.isUser) 4.dp else 18.dp
            ),
            color = when {
                msg.isError -> MaterialTheme.colorScheme.errorContainer
                msg.isUser -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.surface
            },
            border = if (isFormattedAi) {
                BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.85f))
            } else {
                null
            },
            tonalElevation = if (isFormattedAi) 1.dp else 0.dp
        ) {
            Column(
                modifier = Modifier.padding(
                    horizontal = if (isFormattedAi) 14.dp else 12.dp,
                    vertical = if (isFormattedAi) 12.dp else 10.dp
                ),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (isFormattedAi) {
                    MarkdownContent(
                        text = msg.text,
                        textColor = MaterialTheme.colorScheme.onSurface
                    )
                } else {
                    Text(
                        text = msg.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (msg.isError) MaterialTheme.colorScheme.onErrorContainer
                        else MaterialTheme.colorScheme.onPrimary
                    )
                }

                if (isFormattedAi) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                        thickness = 0.5.dp
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = msg.timestampLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (msg.isUser) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f)
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (isFormattedAi) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(msg.text))
                                    copied = true
                                }
                            ) {
                                Icon(
                                    imageVector = if (copied) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                                    contentDescription = if (copied) "Copied" else "Copy response",
                                    tint = if (copied) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(onClick = onToggleSpeak) {
                                Icon(
                                    imageVector = if (isSpeakingThis) Icons.Outlined.StopCircle
                                    else Icons.AutoMirrored.Outlined.VolumeUp,
                                    contentDescription = if (isSpeakingThis) "Stop reading" else "Read aloud",
                                    tint = if (isSpeakingThis) MaterialTheme.colorScheme.error
                                    else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    } else if (msg.isError && onRetry != null) {
                        TextButton(onClick = onRetry) {
                            Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Retry")
                        }
                    }
                }
            }
        }
    }
}
