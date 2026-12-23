package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DecidelyRepository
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
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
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

import java.util.UUID

class DecidelyViewModel(
    private val repository: DecidelyRepository?
) : ViewModel() {

    val isGuestMode: Boolean = repository == null

    private val _language = MutableStateFlow(AppLanguage.EN)
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _themeMode = MutableStateFlow(ThemeMode.SYSTEM)
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    // In-memory backing stores used ONLY in Guest Mode (never written to Firestore while unauthenticated)
    private val _guestProfile = MutableStateFlow(
        UserProfile(
            displayName = "Guest",
            email = "Not signed in • Local session",
            language = AppLanguage.EN.code,
            themeMode = ThemeMode.SYSTEM.code,
            monthlyBudgetInr = 50000.0,
            defaultPriority = PriorityFocus.BALANCED.code
        )
    )
    private val _guestSaved = MutableStateFlow<List<SavedComparison>>(emptyList())
    private val _guestHistory = MutableStateFlow<List<DecisionHistoryEntry>>(emptyList())
    private val _guestFavorites = MutableStateFlow<List<FavoriteOption>>(emptyList())
    private val _guestExpenses = MutableStateFlow<List<BudgetExpense>>(emptyList())

    val profileState: StateFlow<CloudUiState<UserProfile?>> =
        if (repository == null) {
            _guestProfile
                .map<UserProfile?, CloudUiState<UserProfile?>> { CloudUiState.Success(it) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CloudUiState.Success(_guestProfile.value))
        } else {
            repository.observeProfile()
                .map<UserProfile?, CloudUiState<UserProfile?>> { profile ->
                    if (profile != null) {
                        _language.value = AppLanguage.fromCode(profile.language)
                        _themeMode.value = ThemeMode.fromCode(profile.themeMode)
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
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CloudUiState.Success(emptyList()))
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
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CloudUiState.Success(emptyList()))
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
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CloudUiState.Success(emptyList()))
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
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CloudUiState.Success(emptyList()))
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

    fun setLanguage(lang: AppLanguage) {
        _language.value = lang
        if (repository == null) {
            _guestProfile.value = _guestProfile.value.copy(language = lang.code)
            return
        }
        viewModelScope.launch {
            repository.updateProfilePreferences(language = lang)
                .onFailure { _toastMessage.tryEmit(friendlyCloudError(it, "Failed to sync language")) }
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
        if (repository == null) {
            _guestProfile.value = _guestProfile.value.copy(themeMode = mode.code)
            return
        }
        viewModelScope.launch {
            repository.updateProfilePreferences(themeMode = mode)
                .onFailure { _toastMessage.tryEmit(friendlyCloudError(it, "Failed to sync theme")) }
        }
    }

    fun updateMonthlyBudget(amountInr: Double) {
        if (repository == null) {
            _guestProfile.value = _guestProfile.value.copy(monthlyBudgetInr = amountInr.coerceIn(0.0, 100_000_000.0))
            _toastMessage.tryEmit("Budget updated for this session")
            return
        }
        viewModelScope.launch {
            repository.updateProfilePreferences(monthlyBudgetInr = amountInr)
                .onSuccess { _toastMessage.tryEmit("Budget preference updated") }
                .onFailure { _toastMessage.tryEmit(friendlyCloudError(it, "Failed to update budget")) }
        }
    }

    fun updateDefaultPriority(focus: PriorityFocus) {
        if (repository == null) {
            _guestProfile.value = _guestProfile.value.copy(defaultPriority = focus.code)
            _toastMessage.tryEmit("Default priority updated for this session")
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
            val item = SavedComparison(
                id = UUID.randomUUID().toString(),
                templateId = templateId,
                title = title,
                categoryId = categoryId,
                winnerName = winnerName,
                winnerScore = winnerScore,
                optionNames = optionNames,
                weightsSummary = weightsSummary,
                notes = notes
            )
            _guestSaved.value = listOf(item) + _guestSaved.value
            logHistory(
                HistoryEntryType.COMPARISON,
                title,
                "Top pick: $winnerName (${winnerScore.toInt()}/100) • $weightsSummary",
                categoryId,
                templateId
            )
            _toastMessage.tryEmit("Saved locally (sign in to sync)")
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
                detailKey = detailKey
            )
            _guestHistory.value = (listOf(entry) + _guestHistory.value).take(50)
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
            if (!existingFavId.isNullOrBlank()) {
                _guestFavorites.value = _guestFavorites.value.filterNot { it.id == existingFavId }
                _toastMessage.tryEmit("Removed from Favorites")
            } else {
                val fav = FavoriteOption(
                    id = optionKey,
                    optionKey = optionKey,
                    name = name,
                    categoryId = categoryId,
                    priceInr = priceInr,
                    sourceLabel = sourceLabel
                )
                _guestFavorites.value = listOf(fav) + _guestFavorites.value.filterNot { it.optionKey == optionKey }
                _toastMessage.tryEmit("Added to Favorites (local session)")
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
            val exp = BudgetExpense(
                id = UUID.randomUUID().toString(),
                title = title,
                bucket = bucket.code,
                amountInr = amountInr,
                note = note
            )
            _guestExpenses.value = listOf(exp) + _guestExpenses.value
            _toastMessage.tryEmit("Expense logged locally")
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
            return
        }
        viewModelScope.launch {
            repository.deleteExpense(expenseId)
                .onFailure { _toastMessage.tryEmit(friendlyCloudError(it, "Failed to delete expense")) }
        }
    }

    private fun friendlyCloudError(error: Throwable, fallback: String): String {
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
            else -> {
                val msg = (firestoreError ?: error).localizedMessage
                if (!msg.isNullOrBlank()) msg else fallback
            }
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
}
