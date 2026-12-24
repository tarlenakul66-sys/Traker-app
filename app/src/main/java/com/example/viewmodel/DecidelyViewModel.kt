package com.example.viewmodel

import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DecidelyRepository
import com.example.data.GuestLocalStore
import com.example.data.GuestSnapshot
import com.example.firebase.reauthenticateWithGoogle
import com.example.model.AppLanguage
import com.example.model.BudgetExpense
import com.example.model.CloudUiState
import com.example.model.DecisionHistoryEntry
import com.example.model.ExpenseBucket
import com.example.model.FavoriteOption
import com.example.model.HistoryEntryType
import com.example.model.PriorityFocus
import com.example.model.SavedComparison
import com.example.model.ThemeMode
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.UUID

class DecidelyViewModel(
    private val repository: DecidelyRepository?,
    private val guestStore: GuestLocalStore? = null
) : ViewModel() {

    val isGuestMode: Boolean = repository == null

    private val initialGuestSnapshot: GuestSnapshot =
        if (repository == null && guestStore != null) guestStore.loadSnapshot()
        else GuestSnapshot()

    private val _languageCode = MutableStateFlow(
        guestStore?.getSelectedLanguageCode() ?: initialGuestSnapshot.profile.language.ifBlank { "EN" }
    )
    val languageCode: StateFlow<String> = _languageCode.asStateFlow()

    private val _language = MutableStateFlow(AppLanguage.fromCode(_languageCode.value))
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _countryCode = MutableStateFlow(
        guestStore?.getSelectedCountryCode() ?: initialGuestSnapshot.profile.countryCode.ifBlank { "IN" }
    )
    val countryCode: StateFlow<String> = _countryCode.asStateFlow()

    private val _currencyCode = MutableStateFlow(
        guestStore?.getSelectedCurrencyCode() ?: initialGuestSnapshot.profile.currencyCode.ifBlank { "INR" }
    )
    val currencyCode: StateFlow<String> = _currencyCode.asStateFlow()

    private val _themeMode = MutableStateFlow(ThemeMode.fromCode(initialGuestSnapshot.profile.themeMode))
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    private val _pendingGuestCount = MutableStateFlow(
        if (repository != null && guestStore != null) guestStore.loadSnapshot().itemCount else 0
    )
    val pendingGuestCount: StateFlow<Int> = _pendingGuestCount.asStateFlow()

    private val _isDeletingAccount = MutableStateFlow(false)
    val isDeletingAccount: StateFlow<Boolean> = _isDeletingAccount.asStateFlow()

    private val _isMigratingGuest = MutableStateFlow(false)
    val isMigratingGuest: StateFlow<Boolean> = _isMigratingGuest.asStateFlow()

    // Local persistent backing stores used in Guest Mode (never written to Firestore while unauthenticated)
    private val _guestProfile = MutableStateFlow(initialGuestSnapshot.profile)
    private val _guestSaved = MutableStateFlow(initialGuestSnapshot.savedComparisons)
    private val _guestHistory = MutableStateFlow(initialGuestSnapshot.history)
    private val _guestFavorites = MutableStateFlow(initialGuestSnapshot.favorites)
    private val _guestExpenses = MutableStateFlow(initialGuestSnapshot.expenses)

    val profileState: StateFlow<CloudUiState<UserProfile?>> =
        if (repository == null) {
            _guestProfile
                .map<UserProfile?, CloudUiState<UserProfile?>> { CloudUiState.Success(it) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CloudUiState.Success(_guestProfile.value))
        } else {
            repository.observeProfile()
                .map<UserProfile?, CloudUiState<UserProfile?>> { profile ->
                    if (profile != null) {
                        val langCode = profile.language.uppercase().ifBlank { "EN" }
                        _languageCode.value = langCode
                        _language.value = AppLanguage.fromCode(langCode)
                        _countryCode.value = profile.countryCode.uppercase().ifBlank { "IN" }
                        _currencyCode.value = profile.currencyCode.uppercase().ifBlank { "INR" }
                        _themeMode.value = ThemeMode.fromCode(profile.themeMode)
                        guestStore?.setSelectedLanguageCode(langCode)
                        guestStore?.setSelectedCountryCode(_countryCode.value)
                        guestStore?.setSelectedCurrencyCode(_currencyCode.value)
                        if (profile.onboardingCompleted) {
                            guestStore?.setOnboardingCompleted(true)
                        }
                    }
                    CloudUiState.Success(profile)
                }
                .catch { error -> emitUnwrappedError(error, "Unable to load profile") }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CloudUiState.Loading)
        }

    val savedComparisonsState: StateFlow<CloudUiState<List<SavedComparison>>> =
        if (repository == null) {
            _guestSaved
                .map<List<SavedComparison>, CloudUiState<List<SavedComparison>>> { CloudUiState.Success(it) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CloudUiState.Success(_guestSaved.value))
        } else {
            repository.observeSavedComparisons()
                .map<List<SavedComparison>, CloudUiState<List<SavedComparison>>> { CloudUiState.Success(it) }
                .catch { error -> emitUnwrappedError(error, "Unable to load saved comparisons") }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CloudUiState.Loading)
        }

    val historyState: StateFlow<CloudUiState<List<DecisionHistoryEntry>>> =
        if (repository == null) {
            _guestHistory
                .map<List<DecisionHistoryEntry>, CloudUiState<List<DecisionHistoryEntry>>> { CloudUiState.Success(it) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CloudUiState.Success(_guestHistory.value))
        } else {
            repository.observeHistory()
                .map<List<DecisionHistoryEntry>, CloudUiState<List<DecisionHistoryEntry>>> { CloudUiState.Success(it) }
                .catch { error -> emitUnwrappedError(error, "Unable to load decision history") }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CloudUiState.Loading)
        }

    val favoritesState: StateFlow<CloudUiState<List<FavoriteOption>>> =
        if (repository == null) {
            _guestFavorites
                .map<List<FavoriteOption>, CloudUiState<List<FavoriteOption>>> { CloudUiState.Success(it) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CloudUiState.Success(_guestFavorites.value))
        } else {
            repository.observeFavorites()
                .map<List<FavoriteOption>, CloudUiState<List<FavoriteOption>>> { CloudUiState.Success(it) }
                .catch { error -> emitUnwrappedError(error, "Unable to load favorites") }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CloudUiState.Loading)
        }

    val expensesState: StateFlow<CloudUiState<List<BudgetExpense>>> =
        if (repository == null) {
            _guestExpenses
                .map<List<BudgetExpense>, CloudUiState<List<BudgetExpense>>> { CloudUiState.Success(it) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CloudUiState.Success(_guestExpenses.value))
        } else {
            repository.observeExpenses()
                .map<List<BudgetExpense>, CloudUiState<List<BudgetExpense>>> { CloudUiState.Success(it) }
                .catch { error -> emitUnwrappedError(error, "Unable to load expenses") }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CloudUiState.Loading)
        }

    init {
        if (repository != null) {
            viewModelScope.launch {
                repository.ensureProfileExists()
                    .onFailure { _toastMessage.tryEmit(friendlyCloudError(it, "Unable to sync your profile")) }
            }
        }
    }

    private fun persistGuestSnapshot() {
        val store = guestStore ?: return
        val existing = store.loadSnapshot()
        store.saveSnapshot(
            existing.copy(
                profile = _guestProfile.value,
                savedComparisons = _guestSaved.value,
                history = _guestHistory.value,
                favorites = _guestFavorites.value,
                expenses = _guestExpenses.value
            )
        )
    }

    fun migrateGuestDataToCloud() {
        val repo = repository ?: return
        val store = guestStore ?: return
        if (_isMigratingGuest.value) return
        val snapshot = store.loadSnapshot()
        if (!snapshot.hasMigratableData) {
            _pendingGuestCount.value = 0
            return
        }
        _isMigratingGuest.value = true
        viewModelScope.launch {
            repo.migrateGuestData(snapshot)
                .onSuccess { count ->
                    store.clearGuestCollections()
                    _pendingGuestCount.value = 0
                    val msg = if (count > 0) {
                        "Imported $count item${if (count == 1) "" else "s"} from Guest Mode"
                    } else {
                        "All local items are already synced"
                    }
                    _toastMessage.tryEmit(msg)
                }
                .onFailure { err ->
                    _toastMessage.tryEmit(friendlyCloudError(err, "Could not import local guest data"))
                }
            _isMigratingGuest.value = false
        }
    }

    fun dismissGuestMigration() {
        guestStore?.clearGuestCollections()
        _pendingGuestCount.value = 0
    }

    fun deleteAccount(
        context: Context,
        credentialManager: CredentialManager?,
        onAccountDeleted: () -> Unit
    ) {
        val repo = repository ?: return
        if (_isDeletingAccount.value) return
        val user = try {
            Firebase.auth.currentUser
        } catch (_: Exception) {
            null
        }
        if (user == null) {
            _toastMessage.tryEmit("Please sign in again to delete your account.")
            return
        }
        _isDeletingAccount.value = true
        viewModelScope.launch {
            try {
                // Re-authenticate proactively if session is older than 4 minutes so we avoid partial deletion
                val lastSignIn = user.metadata?.lastSignInTimestamp ?: 0L
                val needsReauthFirst = lastSignIn > 0L && (System.currentTimeMillis() - lastSignIn) > 4 * 60_000L
                if (needsReauthFirst && credentialManager != null) {
                    val reauth = reauthenticateWithGoogle(context, credentialManager)
                    if (reauth.isFailure) {
                        _toastMessage.tryEmit("Identity verification cancelled. Account was not deleted.")
                        return@launch
                    }
                }

                // Step 1: Delete all Firestore user documents across subcollections
                val dataResult = repo.deleteAllUserData()
                if (dataResult.isFailure) {
                    _toastMessage.tryEmit(
                        friendlyCloudError(
                            dataResult.exceptionOrNull() ?: IllegalStateException("Delete failed"),
                            "Failed to delete cloud data. Please try again."
                        )
                    )
                    return@launch
                }

                // Step 2: Delete Firebase Auth user (retry once after Google re-auth if required)
                try {
                    user.delete().await()
                } catch (_: FirebaseAuthRecentLoginRequiredException) {
                    if (credentialManager == null) {
                        _toastMessage.tryEmit("Please sign out, sign in again, and retry account deletion.")
                        return@launch
                    }
                    val reauth = reauthenticateWithGoogle(context, credentialManager)
                    if (reauth.isFailure) {
                        _toastMessage.tryEmit("Re-authentication required to finish deleting your account.")
                        return@launch
                    }
                    user.delete().await()
                }

                withContext(NonCancellable) {
                    try {
                        credentialManager?.clearCredentialState(ClearCredentialStateRequest())
                    } catch (_: Exception) {
                        // Ignore credential state clearing failure after account deletion
                    }
                    guestStore?.clearGuestCollections()
                    try {
                        Firebase.auth.signOut()
                    } catch (_: Exception) {
                        // Already deleted
                    }
                }
                _toastMessage.tryEmit("Your account and cloud data have been deleted.")
                onAccountDeleted()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _toastMessage.tryEmit(friendlyCloudError(e, "Unable to delete account right now. Please try again."))
            } finally {
                _isDeletingAccount.value = false
            }
        }
    }

    fun setLanguage(lang: AppLanguage) {
        setGlobalLanguage(lang.code)
    }

    fun setGlobalLanguage(code: String) {
        val clean = code.trim().uppercase().ifBlank { "EN" }
        _languageCode.value = clean
        _language.value = AppLanguage.fromCode(clean)
        guestStore?.setSelectedLanguageCode(clean)
        if (repository == null) {
            _guestProfile.value = _guestProfile.value.copy(language = clean)
            persistGuestSnapshot()
            return
        }
        viewModelScope.launch {
            repository.updateProfilePreferences(languageCode = clean)
                .onFailure { _toastMessage.tryEmit(friendlyCloudError(it, "Failed to sync language")) }
        }
    }

    fun setLocaleSelection(countryCode: String, currencyCode: String, languageCode: String) {
        val cCode = countryCode.trim().uppercase().ifBlank { "IN" }
        val curCode = currencyCode.trim().uppercase().ifBlank { "INR" }
        val lCode = languageCode.trim().uppercase().ifBlank { "EN" }
        _countryCode.value = cCode
        _currencyCode.value = curCode
        _languageCode.value = lCode
        _language.value = AppLanguage.fromCode(lCode)
        guestStore?.setSelectedCountryCode(cCode)
        guestStore?.setSelectedCurrencyCode(curCode)
        guestStore?.setSelectedLanguageCode(lCode)
        if (repository == null) {
            _guestProfile.value = _guestProfile.value.copy(
                countryCode = cCode,
                currencyCode = curCode,
                language = lCode
            )
            persistGuestSnapshot()
            return
        }
        viewModelScope.launch {
            repository.updateProfilePreferences(
                countryCode = cCode,
                currencyCode = curCode,
                languageCode = lCode
            ).onFailure { _toastMessage.tryEmit(friendlyCloudError(it, "Failed to sync region settings")) }
        }
    }

    fun completeOnboarding(
        displayName: String,
        countryCode: String,
        currencyCode: String,
        languageCode: String
    ) {
        val safeName = displayName.trim().take(100).ifBlank { if (isGuestMode) "Guest" else "Member" }
        val cCode = countryCode.trim().uppercase().ifBlank { "IN" }
        val curCode = currencyCode.trim().uppercase().ifBlank { "INR" }
        val lCode = languageCode.trim().uppercase().ifBlank { "EN" }
        _countryCode.value = cCode
        _currencyCode.value = curCode
        _languageCode.value = lCode
        _language.value = AppLanguage.fromCode(lCode)
        guestStore?.setSelectedCountryCode(cCode)
        guestStore?.setSelectedCurrencyCode(curCode)
        guestStore?.setSelectedLanguageCode(lCode)
        guestStore?.setOnboardingCompleted(true)
        if (repository == null) {
            _guestProfile.value = _guestProfile.value.copy(
                displayName = safeName,
                countryCode = cCode,
                currencyCode = curCode,
                language = lCode,
                onboardingCompleted = true
            )
            persistGuestSnapshot()
            return
        }
        viewModelScope.launch {
            repository.updateProfilePreferences(
                displayName = safeName,
                countryCode = cCode,
                currencyCode = curCode,
                languageCode = lCode,
                onboardingCompleted = true
            ).onFailure { _toastMessage.tryEmit(friendlyCloudError(it, "Failed to save onboarding settings")) }
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
        if (repository == null) {
            _guestProfile.value = _guestProfile.value.copy(themeMode = mode.code)
            persistGuestSnapshot()
            return
        }
        viewModelScope.launch {
            repository.updateProfilePreferences(themeMode = mode)
                .onFailure { _toastMessage.tryEmit(friendlyCloudError(it, "Failed to sync theme")) }
        }
    }

    fun updateMonthlyBudget(amountInr: Double) {
        val safe = amountInr.coerceIn(0.0, 100_000_000.0)
        if (repository == null) {
            _guestProfile.value = _guestProfile.value.copy(monthlyBudgetInr = safe)
            persistGuestSnapshot()
            _toastMessage.tryEmit("Budget saved on this device")
            return
        }
        viewModelScope.launch {
            repository.updateProfilePreferences(monthlyBudgetInr = safe)
                .onSuccess { _toastMessage.tryEmit("Budget preference updated") }
                .onFailure { _toastMessage.tryEmit(friendlyCloudError(it, "Failed to update budget")) }
        }
    }

    fun updateDefaultPriority(focus: PriorityFocus) {
        if (repository == null) {
            _guestProfile.value = _guestProfile.value.copy(defaultPriority = focus.code)
            persistGuestSnapshot()
            _toastMessage.tryEmit("Default priority saved on this device")
            return
        }
        viewModelScope.launch {
            repository.updateProfilePreferences(defaultPriority = focus)
                .onSuccess { _toastMessage.tryEmit("Default priority updated") }
                .onFailure { _toastMessage.tryEmit(friendlyCloudError(it, "Failed to update priority")) }
        }
    }

    fun saveComparison(
        templateId: String,
        title: String,
        categoryId: String,
        winnerName: String,
        winnerScore: Double,
        optionNames: List<String>,
        weightsSummary: String,
        notes: String? = null
    ) {
        if (repository == null) {
            val now = Timestamp.now()
            val item = SavedComparison(
                id = UUID.randomUUID().toString(),
                templateId = templateId,
                title = title,
                categoryId = categoryId,
                winnerName = winnerName,
                winnerScore = winnerScore,
                optionNames = optionNames,
                weightsSummary = weightsSummary,
                notes = notes,
                createdAt = now,
                updatedAt = now
            )
            _guestSaved.value = listOf(item) + _guestSaved.value
            val entry = DecisionHistoryEntry(
                id = UUID.randomUUID().toString(),
                entryType = HistoryEntryType.COMPARISON.code,
                title = title,
                summary = "Top pick: $winnerName (${winnerScore.toInt()}/100) • $weightsSummary",
                categoryId = categoryId,
                detailKey = templateId,
                createdAt = now
            )
            _guestHistory.value = (listOf(entry) + _guestHistory.value).take(50)
            persistGuestSnapshot()
            _toastMessage.tryEmit("Comparison saved locally (sign in to sync)")
            return
        }
        viewModelScope.launch {
            repository.saveComparison(
                templateId = templateId,
                title = title,
                categoryId = categoryId,
                winnerName = winnerName,
                winnerScore = winnerScore,
                optionNames = optionNames,
                weightsSummary = weightsSummary,
                notes = notes
            ).onSuccess {
                _toastMessage.tryEmit("Comparison saved to cloud")
            }.onFailure {
                _toastMessage.tryEmit(friendlyCloudError(it, "Failed to save comparison"))
            }
        }
    }

    fun deleteSavedComparison(comparisonId: String) {
        if (repository == null) {
            _guestSaved.value = _guestSaved.value.filterNot { it.id == comparisonId }
            persistGuestSnapshot()
            return
        }
        viewModelScope.launch {
            repository.deleteSavedComparison(comparisonId)
                .onFailure { _toastMessage.tryEmit(friendlyCloudError(it, "Failed to delete")) }
        }
    }

    fun logHistory(
        type: HistoryEntryType,
        title: String,
        summary: String,
        categoryId: String,
        detailKey: String? = null
    ) {
        if (repository == null) {
            val entry = DecisionHistoryEntry(
                id = UUID.randomUUID().toString(),
                entryType = type.code,
                title = title,
                summary = summary,
                categoryId = categoryId,
                detailKey = detailKey,
                createdAt = Timestamp.now()
            )
            _guestHistory.value = (listOf(entry) + _guestHistory.value).take(50)
            persistGuestSnapshot()
            _toastMessage.tryEmit("Saved locally (sign in to sync)")
            return
        }
        viewModelScope.launch {
            repository.addHistoryEntry(type, title, summary, categoryId, detailKey)
                .onSuccess { _toastMessage.tryEmit("Saved to Decision History") }
                .onFailure { _toastMessage.tryEmit(friendlyCloudError(it, "Failed to save history")) }
        }
    }

    fun deleteHistoryEntry(entryId: String) {
        if (repository == null) {
            _guestHistory.value = _guestHistory.value.filterNot { it.id == entryId }
            persistGuestSnapshot()
            return
        }
        viewModelScope.launch {
            repository.deleteHistoryEntry(entryId)
                .onFailure { _toastMessage.tryEmit(friendlyCloudError(it, "Failed to delete history")) }
        }
    }

    fun toggleFavorite(
        optionKey: String,
        name: String,
        categoryId: String,
        priceInr: Double,
        sourceLabel: String,
        existingFavId: String?
    ) {
        if (repository == null) {
            val matchesExisting = !existingFavId.isNullOrBlank() ||
                _guestFavorites.value.any { it.optionKey == optionKey }
            if (matchesExisting) {
                _guestFavorites.value = _guestFavorites.value.filterNot {
                    it.id == existingFavId || it.optionKey == optionKey
                }
                persistGuestSnapshot()
                _toastMessage.tryEmit("Removed from Favorites")
            } else {
                val fav = FavoriteOption(
                    id = optionKey,
                    optionKey = optionKey,
                    name = name,
                    categoryId = categoryId,
                    priceInr = priceInr,
                    sourceLabel = sourceLabel,
                    createdAt = Timestamp.now()
                )
                _guestFavorites.value = listOf(fav) + _guestFavorites.value
                persistGuestSnapshot()
                _toastMessage.tryEmit("Added to Favorites (saved locally)")
            }
            return
        }
        viewModelScope.launch {
            repository.toggleFavorite(optionKey, name, categoryId, priceInr, sourceLabel, existingFavId)
                .onSuccess { added ->
                    _toastMessage.tryEmit(if (added) "Added to Favorites" else "Removed from Favorites")
                }
                .onFailure { _toastMessage.tryEmit(friendlyCloudError(it, "Failed to update favorite")) }
        }
    }

    fun addExpense(title: String, bucket: ExpenseBucket, amountInr: Double, note: String? = null) {
        if (repository == null) {
            val now = Timestamp.now()
            val exp = BudgetExpense(
                id = UUID.randomUUID().toString(),
                title = title,
                bucket = bucket.code,
                amountInr = amountInr,
                note = note,
                createdAt = now,
                updatedAt = now
            )
            _guestExpenses.value = listOf(exp) + _guestExpenses.value
            persistGuestSnapshot()
            _toastMessage.tryEmit("Expense saved locally")
            return
        }
        viewModelScope.launch {
            repository.addExpense(title, bucket, amountInr, note)
                .onSuccess { _toastMessage.tryEmit("Expense logged") }
                .onFailure { _toastMessage.tryEmit(friendlyCloudError(it, "Failed to add expense")) }
        }
    }

    fun deleteExpense(expenseId: String) {
        if (repository == null) {
            _guestExpenses.value = _guestExpenses.value.filterNot { it.id == expenseId }
            persistGuestSnapshot()
            return
        }
        viewModelScope.launch {
            repository.deleteExpense(expenseId)
                .onFailure { _toastMessage.tryEmit(friendlyCloudError(it, "Failed to delete expense")) }
        }
    }

    private suspend fun <T> kotlinx.coroutines.flow.FlowCollector<CloudUiState<T>>.emitUnwrappedError(
        error: Throwable,
        fallback: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        emit(CloudUiState.Error(friendlyCloudError(error, fallback)))
    }

    companion object {
        internal fun friendlyCloudError(error: Throwable, fallback: String): String {
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            return when (firestoreError?.code) {
                FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                    "Cloud permission denied. Please sign in again with Google or switch to Guest Mode."
                FirebaseFirestoreException.Code.UNAUTHENTICATED ->
                    "Your session expired. Please sign in again with Google."
                FirebaseFirestoreException.Code.UNAVAILABLE ->
                    "Network unavailable. Check your connection and try again."
                FirebaseFirestoreException.Code.DEADLINE_EXCEEDED ->
                    "Request timed out. Please try again in a moment."
                else -> fallback
            }
        }
    }
}
