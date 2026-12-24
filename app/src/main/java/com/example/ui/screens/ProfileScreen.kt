package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalDecidelyStrings
import com.example.model.AppLanguage
import com.example.model.DecisionHistoryEntry
import com.example.model.FavoriteOption
import com.example.model.PriorityFocus
import com.example.model.SavedComparison
import com.example.model.ThemeMode
import com.example.model.UserProfile
import com.example.util.InrFormatter

@Composable
fun ProfileScreen(
    isGuestMode: Boolean,
    displayName: String,
    email: String,
    photoUrl: String?,
    profile: UserProfile?,
    savedComparisons: List<SavedComparison>,
    historyEntries: List<DecisionHistoryEntry>,
    favorites: List<FavoriteOption>,
    currentTheme: ThemeMode,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectTheme: (ThemeMode) -> Unit,
    onUpdateBudget: (Double) -> Unit,
    onUpdatePriority: (PriorityFocus) -> Unit,
    onDeleteSaved: (String) -> Unit,
    onDeleteHistory: (String) -> Unit,
    onRemoveFavorite: (FavoriteOption) -> Unit,
    onOpenSavedComparison: (String) -> Unit,
    onRequestSignIn: () -> Unit,
    onSignOut: () -> Unit,
    initialTab: Int = 0,
    historyFocus: Boolean = false
) {
    val strings = LocalDecidelyStrings.current
    val language = LocalAppLanguage.current
    var activeTab by remember(initialTab, historyFocus) { mutableIntStateOf(initialTab) }
    var budgetText by remember(profile?.monthlyBudgetInr) {
        mutableStateOf((profile?.monthlyBudgetInr ?: 50000.0).toLong().toString())
    }
    val activePriority = PriorityFocus.fromCode(profile?.defaultPriority)

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 820.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // User Header Card (shown first in Settings mode)
            if (!historyFocus) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        if (!photoUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = photoUrl,
                                contentDescription = "User avatar",
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Outlined.Person,
                                    contentDescription = "User avatar",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isGuestMode) "Guest Mode" else displayName.ifBlank { profile?.displayName ?: "DECIDELY Member" },
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = if (isGuestMode) "Local session • Not synced to cloud" else email.ifBlank { profile?.email ?: "" },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (isGuestMode) {
                            Button(
                                onClick = onRequestSignIn,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("profile_sign_in_button")
                            ) {
                                Text(strings.signInWithGoogle, maxLines = 1)
                            }
                        } else {
                            OutlinedButton(
                                onClick = onSignOut,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("sign_out_button")
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Outlined.Logout,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(strings.signOut, maxLines = 1)
                            }
                        }
                    }
                }
            }

            // Preferences Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Currency", style = MaterialTheme.typography.titleSmall)
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "₹ INR",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }
                        Text(strings.languageLabel, style = MaterialTheme.typography.titleSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AppLanguage.entries.forEach { lang ->
                                FilterChip(
                                    selected = language == lang,
                                    onClick = { onSelectLanguage(lang) },
                                    label = { Text(lang.displayName) }
                                )
                            }
                        }

                        Text(strings.appearanceLabel, style = MaterialTheme.typography.titleSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ThemeMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = currentTheme == mode,
                                    onClick = { onSelectTheme(mode) },
                                    label = { Text(mode.name.lowercase().replaceFirstChar { it.uppercase() }) }
                                )
                            }
                        }

                        Text(strings.defaultPriorityLabel, style = MaterialTheme.typography.titleSmall)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(PriorityFocus.entries) { focus ->
                                FilterChip(
                                    selected = activePriority == focus,
                                    onClick = { onUpdatePriority(focus) },
                                    label = { Text(focus.name.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() }) }
                                )
                            }
                        }

                        Text(strings.monthlyBudgetLabel, style = MaterialTheme.typography.titleSmall)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = budgetText,
                                onValueChange = { budgetText = it },
                                label = { Text("Budget (₹)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    budgetText.toDoubleOrNull()?.let { onUpdateBudget(it) }
                                },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Save")
                            }
                        }
                    }
                }
            }
            } else {
                item {
                    Text(
                        text = strings.navHistory,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            // Tabbed Cloud Collections
            item {
                SecondaryTabRow(selectedTabIndex = activeTab) {
                    Tab(
                        selected = activeTab == 0,
                        onClick = { activeTab = 0 },
                        text = { Text("${strings.savedTab} (${savedComparisons.size})") }
                    )
                    Tab(
                        selected = activeTab == 1,
                        onClick = { activeTab = 1 },
                        text = { Text("${strings.historyTab} (${historyEntries.size})") }
                    )
                    Tab(
                        selected = activeTab == 2,
                        onClick = { activeTab = 2 },
                        text = { Text("${strings.favoritesTab} (${favorites.size})") }
                    )
                }
            }

            when (activeTab) {
                0 -> {
                    if (savedComparisons.isEmpty()) {
                        item { EmptyStateCard(Icons.Outlined.BookmarkBorder, strings.emptySaved) }
                    } else {
                        items(savedComparisons, key = { it.id }) { cmp ->
                            Surface(
                                onClick = { onOpenSavedComparison(cmp.templateId) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(cmp.title, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            "Winner: ${cmp.winnerName} (${cmp.winnerScore.toInt()}/100)",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.secondary,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            cmp.weightsSummary,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { onDeleteSaved(cmp.id) }) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete saved comparison")
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    if (historyEntries.isEmpty()) {
                        item { EmptyStateCard(Icons.Outlined.History, strings.emptyHistory) }
                    } else {
                        items(historyEntries, key = { it.id }) { entry ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(entry.entryType, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                        Text(entry.title, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            entry.summary,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 3
                                        )
                                    }
                                    IconButton(onClick = { onDeleteHistory(entry.id) }) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete history entry")
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    if (favorites.isEmpty()) {
                        item { EmptyStateCard(Icons.Outlined.FavoriteBorder, strings.emptyFavorites) }
                    } else {
                        items(favorites, key = { it.id }) { fav ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(fav.name, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            "${InrFormatter.format(fav.priceInr)} • ${fav.sourceLabel}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    IconButton(onClick = { onRemoveFavorite(fav) }) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Remove favorite")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(10.dp)) }
        }
    }
}

@Composable
private fun EmptyStateCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    message: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(32.dp))
            Text(message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
