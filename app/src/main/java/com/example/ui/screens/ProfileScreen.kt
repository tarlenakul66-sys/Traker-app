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
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.runtime.remember
import com.example.data.finance.GlobalLocaleCatalog
import com.example.ui.components.parseEditableNumber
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
    historyFocus: Boolean = false,
    pendingGuestCount: Int = 0,
    isMigratingGuest: Boolean = false,
    onMigrateGuestData: () -> Unit = {},
    onDismissGuestMigration: () -> Unit = {},
    isDeletingAccount: Boolean = false,
    onDeleteAccount: () -> Unit = {},
    countryCode: String = "IN",
    currencyCode: String = "INR",
    languageCode: String = "EN",
    onUpdateLocale: (countryCode: String, currencyCode: String, languageCode: String) -> Unit = { _, _, _ -> }
) {
    val strings = LocalDecidelyStrings.current
    val language = LocalAppLanguage.current
    var activeTab by rememberSaveable(historyFocus) { mutableIntStateOf(initialTab) }
    var budgetText by rememberSaveable {
        mutableStateOf((profile?.monthlyBudgetInr ?: 50000.0).toLong().toString())
    }
    var lastSyncedBudget by rememberSaveable {
        mutableStateOf((profile?.monthlyBudgetInr ?: -1.0).toLong())
    }
    var budgetError by rememberSaveable { mutableStateOf(false) }
    var showDeleteAccountDialog by rememberSaveable { mutableStateOf(false) }
    var showCountryPicker by remember { mutableStateOf(false) }
    var showCurrencyPicker by remember { mutableStateOf(false) }
    var showLanguagePicker by remember { mutableStateOf(false) }
    val activeCountry = remember(countryCode) { GlobalLocaleCatalog.countryByCode(countryCode) }
    val activeCurrencyInfo = remember(currencyCode) { GlobalLocaleCatalog.currencyByCode(currencyCode) }
    val activeLanguageInfo = remember(languageCode) { GlobalLocaleCatalog.languageByCode(languageCode) }

    LaunchedEffect(profile?.monthlyBudgetInr) {
        val remote = profile?.monthlyBudgetInr?.toLong() ?: return@LaunchedEffect
        if (remote != lastSyncedBudget) {
            budgetText = remote.toString()
            lastSyncedBudget = remote
            budgetError = false
        }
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
            // Guest Data Migration Banner (when signed in and local guest items exist)
            if (!isGuestMode && pendingGuestCount > 0) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("guest_migration_banner"),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.CloudUpload,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "${strings.guestMigrationTitle} ($pendingGuestCount)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = strings.guestMigrationBody,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = onMigrateGuestData,
                                    enabled = !isMigratingGuest,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.testTag("guest_migration_import_button")
                                ) {
                                    if (isMigratingGuest) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Text(strings.guestImportButton)
                                    }
                                }
                                TextButton(
                                    onClick = onDismissGuestMigration,
                                    enabled = !isMigratingGuest
                                ) {
                                    Text(strings.dismissLabel)
                                }
                            }
                        }
                    }
                }
            }

            // User Header & Settings Cards (shown in Profile/Settings mode)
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
                                    text = if (isGuestMode) strings.guestModeTitle else displayName.ifBlank { profile?.displayName ?: "DECIDELY Member" },
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = if (isGuestMode) strings.guestModeSubtitle else email.ifBlank { profile?.email ?: "" },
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
                                Text("Country & Region", style = MaterialTheme.typography.titleSmall)
                                OutlinedButton(
                                    onClick = { showCountryPicker = true },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.testTag("profile_country_button")
                                ) {
                                    Icon(Icons.Outlined.Public, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("${activeCountry.flagEmoji} ${activeCountry.name}", maxLines = 1)
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(strings.currencyLabel, style = MaterialTheme.typography.titleSmall)
                                Surface(
                                    onClick = { showCurrencyPicker = true },
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.testTag("profile_currency_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(Icons.Outlined.Payments, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                                        Text(
                                            text = "${activeCurrencyInfo.symbol} ${activeCurrencyInfo.code}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(strings.languageLabel, style = MaterialTheme.typography.titleSmall)
                                OutlinedButton(
                                    onClick = { showLanguagePicker = true },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.testTag("profile_language_button")
                                ) {
                                    Icon(Icons.Outlined.Language, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("${activeLanguageInfo.nativeName} (${activeLanguageInfo.code})", maxLines = 1)
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                AppLanguage.entries.forEach { lang ->
                                    FilterChip(
                                        selected = languageCode.equals(lang.code, ignoreCase = true),
                                        onClick = {
                                            onSelectLanguage(lang)
                                            onUpdateLocale(countryCode, currencyCode, lang.code)
                                        },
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
                                        label = { Text(strings.themeLabels[mode] ?: mode.name) }
                                    )
                                }
                            }

                            Text(strings.defaultPriorityLabel, style = MaterialTheme.typography.titleSmall)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(PriorityFocus.entries) { focus ->
                                    FilterChip(
                                        selected = activePriority == focus,
                                        onClick = { onUpdatePriority(focus) },
                                        label = { Text(strings.priorityLabels[focus] ?: focus.name) }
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
                                    onValueChange = {
                                        budgetText = it
                                        budgetError = false
                                    },
                                    label = { Text(strings.budgetRangeChip) },
                                    isError = budgetError,
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("profile_budget_input")
                                )
                                Button(
                                    onClick = {
                                        val parsed = parseEditableNumber(budgetText)
                                        if (parsed != null && parsed > 0.0) {
                                            budgetError = false
                                            onUpdateBudget(parsed)
                                        } else {
                                            budgetError = true
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.testTag("profile_budget_save_button")
                                ) {
                                    Text(strings.saveLabel)
                                }
                            }
                            if (budgetError) {
                                Text(
                                    text = strings.invalidBudgetError,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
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

            // Tabbed Collections (Saved / History / Favorites)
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
                                            "${strings.winnerPrefix}: ${cmp.winnerName} (${InrFormatter.formatDecimal(cmp.winnerScore, 1).removeSuffix(".0")}/100)",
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
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = strings.deleteLabel)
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
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = strings.deleteLabel)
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
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = strings.removeFromFavoritesLabel)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Account Deletion (Google Play policy compliance, signed-in accounts only)
            if (!historyFocus && !isGuestMode) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("delete_account_section"),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.DeleteForever,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error
                                )
                                Text(
                                    text = strings.deleteAccountTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            Text(
                                text = strings.deleteAccountSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedButton(
                                onClick = { showDeleteAccountDialog = true },
                                enabled = !isDeletingAccount,
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("delete_account_button")
                            ) {
                                if (isDeletingAccount) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(strings.deletingAccountLabel)
                                } else {
                                    Text(strings.deleteAccountButton)
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(10.dp)) }
        }
    }

    if (showDeleteAccountDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAccountDialog = false },
            title = { Text(strings.deleteAccountDialogTitle) },
            text = { Text(strings.deleteAccountDialogBody) },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteAccountDialog = false
                        onDeleteAccount()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier.testTag("confirm_delete_account_button")
                ) {
                    Text(strings.deleteAccountConfirm)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAccountDialog = false }) {
                    Text(strings.cancelLabel)
                }
            }
        )
    }

    if (showCountryPicker) {
        SearchablePickerDialog(
            title = "Select Country",
            searchHint = "Search countries...",
            items = GlobalLocaleCatalog.countries,
            itemFilter = { c, q -> c.name.lowercase().contains(q) || c.code.lowercase().contains(q) || c.defaultCurrencyCode.lowercase().contains(q) },
            itemTitle = { "${it.flagEmoji} ${it.name}" },
            itemSubtitle = { "${it.code} • Default currency: ${it.defaultCurrencyCode}" },
            isSelected = { it.code.equals(countryCode, ignoreCase = true) },
            onSelect = { c ->
                onUpdateLocale(c.code, c.defaultCurrencyCode, languageCode)
                showCountryPicker = false
            },
            onDismiss = { showCountryPicker = false }
        )
    }

    if (showCurrencyPicker) {
        SearchablePickerDialog(
            title = "Select Currency",
            searchHint = "Search currency (INR, USD, EUR...)",
            items = GlobalLocaleCatalog.currencies,
            itemFilter = { c, q -> c.code.lowercase().contains(q) || c.name.lowercase().contains(q) || c.symbol.lowercase().contains(q) },
            itemTitle = { "${it.symbol} ${it.code}" },
            itemSubtitle = { it.name },
            isSelected = { it.code.equals(currencyCode, ignoreCase = true) },
            onSelect = { cur ->
                onUpdateLocale(countryCode, cur.code, languageCode)
                showCurrencyPicker = false
            },
            onDismiss = { showCurrencyPicker = false }
        )
    }

    if (showLanguagePicker) {
        SearchablePickerDialog(
            title = "Select Language",
            searchHint = "Search global languages...",
            items = GlobalLocaleCatalog.languages,
            itemFilter = { l, q -> l.englishName.lowercase().contains(q) || l.nativeName.lowercase().contains(q) || l.code.lowercase().contains(q) },
            itemTitle = { it.nativeName },
            itemSubtitle = { "${it.englishName} (${it.code})" },
            isSelected = { it.code.equals(languageCode, ignoreCase = true) },
            onSelect = { l ->
                onUpdateLocale(countryCode, currencyCode, l.code)
                showLanguagePicker = false
            },
            onDismiss = { showLanguagePicker = false }
        )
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
