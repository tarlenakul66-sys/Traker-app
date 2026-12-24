package com.example

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.DecidelyRepository
import com.example.data.GuestLocalStore
import com.example.data.category.CategoryPagesCatalog
import com.example.data.finance.FinanceCacheStore
import com.example.data.finance.GlobalLocaleCatalog
import com.example.firebase.configureAppCheck
import com.example.firebase.persistDebugTokenIfPresent
import com.example.firebase.signOutUser
import com.example.model.ComparisonOption
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalDecidelyStrings
import com.example.i18n.LocalFinanceStrings
import com.example.i18n.LocalLanguageCode
import com.example.i18n.LocalOnboardingStrings
import com.example.i18n.financeStringsFor
import com.example.i18n.globalDecidelyStringsFor
import com.example.i18n.onboardingStringsFor
import com.example.model.CloudUiState
import com.example.model.HistoryEntryType
import com.example.model.PriorityFocus
import com.example.model.ThemeMode
import com.example.ui.components.DecidelyBrandMark
import com.example.ui.components.LanguageSwitcherPill
import com.example.ui.screens.CalculatorsScreen
import com.example.ui.screens.CompareScreen
import com.example.ui.screens.GuidesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SearchablePickerDialog
import com.example.ui.screens.finance.FinanceDepartmentScreen
import com.example.ui.theme.DecidelyRoyalBlue
import com.example.ui.theme.DecidelySoftSky
import com.example.ui.theme.DecidelyTheme
import com.example.ui.theme.LiveThemeBackdrop
import com.example.ui.theme.LiveThemes
import com.example.ui.theme.rememberAnimatedLivePalette
import com.example.util.ActiveCurrencyConfig
import com.example.util.LocalActiveCurrency
import com.example.viewmodel.CategoryAiViewModel
import com.example.viewmodel.DecidelyViewModel
import com.example.viewmodel.FinanceSectionState
import com.example.viewmodel.FinanceViewModel
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

enum class DecidelyTab(
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", Icons.Filled.Home, Icons.Outlined.Home),
    FINANCE("finance", Icons.Filled.AccountBalance, Icons.Outlined.AccountBalance),
    GUIDES("guides", Icons.Filled.GridView, Icons.Outlined.GridView),
    HISTORY("history", Icons.Filled.History, Icons.Outlined.History),
    PROFILE("profile", Icons.Filled.Settings, Icons.Outlined.Settings),
    COMPARE("compare", Icons.Filled.CompareArrows, Icons.Filled.CompareArrows),
    CALCULATORS("calculators", Icons.Filled.Calculate, Icons.Filled.Calculate)
}

private val PRIMARY_NAV_TABS = listOf(
    DecidelyTab.HOME,
    DecidelyTab.FINANCE,
    DecidelyTab.GUIDES,
    DecidelyTab.HISTORY,
    DecidelyTab.PROFILE
)

private data class PendingOnboardingData(
    val displayName: String,
    val countryCode: String,
    val currencyCode: String,
    val languageCode: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // REQUIRED: Initialize App Check with launch intent before UI, ViewModels, or Firebase ops.
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        setContent {
            DecidelyRoot()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        persistDebugTokenIfPresent(this, intent)
    }
}

@Composable
private fun DecidelyRoot() {
    val context = LocalContext.current
    val guestStore = remember(context) { GuestLocalStore(context) }
    val firebaseAvailable = remember(context) {
        try {
            FirebaseApp.getApps(context).isNotEmpty() || FirebaseApp.initializeApp(context) != null
        } catch (e: Exception) {
            Log.e("DecidelyStartup", "Firebase unavailable on startup; continuing in Guest Mode", e)
            false
        }
    }

    var currentUser by remember(firebaseAvailable) {
        mutableStateOf(
            if (firebaseAvailable) {
                try {
                    Firebase.auth.currentUser
                } catch (e: Exception) {
                    Log.e("DecidelyStartup", "Failed reading initial auth user", e)
                    null
                }
            } else null
        )
    }
    var isGuestMode by rememberSaveable(firebaseAvailable) {
        mutableStateOf(!firebaseAvailable || (currentUser == null && guestStore.isOnboardingCompleted()))
    }
    var onboardingDone by rememberSaveable { mutableStateOf(guestStore.isOnboardingCompleted()) }
    var onboardingInitialStep by rememberSaveable { mutableStateOf(0) }
    var pendingOnboarding by remember { mutableStateOf<PendingOnboardingData?>(null) }

    DisposableEffect(firebaseAvailable) {
        if (!firebaseAvailable) {
            return@DisposableEffect onDispose { }
        }
        val auth = try {
            Firebase.auth
        } catch (e: Exception) {
            Log.e("DecidelyStartup", "Failed obtaining FirebaseAuth", e)
            isGuestMode = true
            return@DisposableEffect onDispose { }
        }
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
            if (firebaseAuth.currentUser != null) {
                isGuestMode = false
            }
        }
        auth.addAuthStateListener(listener)
        onDispose {
            try {
                auth.removeAuthStateListener(listener)
            } catch (e: Exception) {
                Log.w("DecidelyStartup", "Failed removing auth listener", e)
            }
        }
    }

    val openOnboardingAtAccount: () -> Unit = {
        onboardingInitialStep = 0
        onboardingDone = false
    }

    if (!onboardingDone) {
        val initialLang = remember { guestStore.getSelectedLanguageCode() }
        val initialCountry = remember { guestStore.getSelectedCountryCode() }
        val initialCurrency = remember { guestStore.getSelectedCurrencyCode() }
        DecidelyTheme(themeMode = ThemeMode.LIGHT) {
            Surface(modifier = Modifier.fillMaxSize()) {
                OnboardingScreen(
                    firebaseAvailable = firebaseAvailable,
                    initialLanguageCode = initialLang,
                    initialCountryCode = initialCountry,
                    initialCurrencyCode = initialCurrency,
                    initialStep = if (currentUser != null && onboardingInitialStep == 0) 1 else onboardingInitialStep,
                    onLanguagePreview = { code -> guestStore.setSelectedLanguageCode(code) },
                    onComplete = { choseGuest, name, country, currency, lang ->
                        guestStore.setSelectedCountryCode(country)
                        guestStore.setSelectedCurrencyCode(currency)
                        guestStore.setSelectedLanguageCode(lang)
                        guestStore.setOnboardingCompleted(true)
                        currentUser = if (firebaseAvailable) {
                            try { Firebase.auth.currentUser } catch (_: Exception) { null }
                        } else null
                        isGuestMode = choseGuest || currentUser == null
                        pendingOnboarding = PendingOnboardingData(
                            displayName = name,
                            countryCode = country,
                            currencyCode = currency,
                            languageCode = lang
                        )
                        onboardingDone = true
                    }
                )
            }
        }
    } else if (currentUser != null) {
        val uid = currentUser!!.uid
        key(uid) {
            DecidelyAppShell(
                currentUserId = uid,
                isGuestMode = false,
                firebaseAvailable = firebaseAvailable,
                displayName = pendingOnboarding?.displayName?.ifBlank { currentUser?.displayName.orEmpty() }
                    ?: currentUser?.displayName.orEmpty(),
                email = currentUser?.email.orEmpty(),
                photoUrl = currentUser?.photoUrl?.toString(),
                pendingOnboarding = pendingOnboarding,
                onPendingOnboardingConsumed = { pendingOnboarding = null },
                onRequestSignIn = openOnboardingAtAccount
            )
        }
    } else {
        key("guest_session") {
            DecidelyAppShell(
                currentUserId = "guest",
                isGuestMode = true,
                firebaseAvailable = firebaseAvailable,
                displayName = pendingOnboarding?.displayName?.ifBlank { "Guest" }
                    ?: guestStore.loadSnapshot().profile.displayName.ifBlank { "Guest" },
                email = "",
                photoUrl = null,
                pendingOnboarding = pendingOnboarding,
                onPendingOnboardingConsumed = { pendingOnboarding = null },
                onRequestSignIn = openOnboardingAtAccount
            )
        }
    }
}

@Composable
private fun DecidelyAppShell(
    currentUserId: String,
    isGuestMode: Boolean,
    firebaseAvailable: Boolean,
    displayName: String,
    email: String,
    photoUrl: String?,
    pendingOnboarding: PendingOnboardingData?,
    onPendingOnboardingConsumed: () -> Unit,
    onRequestSignIn: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) {
        try {
            CredentialManager.create(context)
        } catch (e: Exception) {
            Log.w("DecidelyStartup", "CredentialManager unavailable on device", e)
            null
        }
    }

    val repository = remember(context, isGuestMode, firebaseAvailable) {
        if (isGuestMode || !firebaseAvailable) {
            null
        } else {
            try {
                DecidelyRepository(context)
            } catch (e: Exception) {
                Log.e("DecidelyStartup", "Failed initializing Firestore repository; using local mode", e)
                null
            }
        }
    }
    val effectiveGuestMode = isGuestMode || repository == null

    val guestStore = remember(context) { GuestLocalStore(context) }
    val financeCacheStore = remember(context) { FinanceCacheStore(context) }

    val mainVm: DecidelyViewModel = viewModel(
        key = "${currentUserId}_${effectiveGuestMode}",
        factory = viewModelFactory {
            initializer {
                DecidelyViewModel(repository, guestStore)
            }
        }
    )

    val financeVm: FinanceViewModel = viewModel(
        key = "finance_${currentUserId}_${effectiveGuestMode}",
        factory = viewModelFactory {
            initializer {
                FinanceViewModel(repository, guestStore, financeCacheStore)
            }
        }
    )

    val categoryAiVm: CategoryAiViewModel = viewModel(
        key = "cat_ai_${currentUserId}_${effectiveGuestMode}",
        factory = viewModelFactory {
            initializer {
                CategoryAiViewModel(
                    guestStore = guestStore,
                    isSignedIn = !effectiveGuestMode
                )
            }
        }
    )

    LaunchedEffect(pendingOnboarding) {
        val data = pendingOnboarding ?: return@LaunchedEffect
        mainVm.completeOnboarding(
            displayName = data.displayName,
            countryCode = data.countryCode,
            currencyCode = data.currencyCode,
            languageCode = data.languageCode
        )
        onPendingOnboardingConsumed()
    }

    val language by mainVm.language.collectAsStateWithLifecycle()
    val languageCode by mainVm.languageCode.collectAsStateWithLifecycle()
    val countryCode by mainVm.countryCode.collectAsStateWithLifecycle()
    val currencyCode by mainVm.currencyCode.collectAsStateWithLifecycle()
    val themeMode by mainVm.themeMode.collectAsStateWithLifecycle()
    val profileState by mainVm.profileState.collectAsStateWithLifecycle()
    val savedState by mainVm.savedComparisonsState.collectAsStateWithLifecycle()
    val historyState by mainVm.historyState.collectAsStateWithLifecycle()
    val favoritesState by mainVm.favoritesState.collectAsStateWithLifecycle()
    val expensesState by mainVm.expensesState.collectAsStateWithLifecycle()
    val pendingGuestCount by mainVm.pendingGuestCount.collectAsStateWithLifecycle()
    val isMigratingGuest by mainVm.isMigratingGuest.collectAsStateWithLifecycle()
    val isDeletingAccount by mainVm.isDeletingAccount.collectAsStateWithLifecycle()
    val categoryAiStates by categoryAiVm.states.collectAsStateWithLifecycle()
    val fxState by financeVm.fxState.collectAsStateWithLifecycle()

    val profile = (profileState as? CloudUiState.Success)?.data
    val savedList = (savedState as? CloudUiState.Success)?.data.orEmpty()
    val historyList = (historyState as? CloudUiState.Success)?.data.orEmpty()
    val favoritesList = (favoritesState as? CloudUiState.Success)?.data.orEmpty()
    val expensesList = (expensesState as? CloudUiState.Success)?.data.orEmpty()

    var currentTab by rememberSaveable { mutableStateOf(DecidelyTab.HOME) }
    var selectedTemplateId by rememberSaveable { mutableStateOf("ac_vs_cooler") }
    var selectedCalculatorId by rememberSaveable { mutableStateOf("emi") }
    var selectedGuideCategoryId by rememberSaveable { mutableStateOf("all") }
    var selectedGuideQuery by rememberSaveable { mutableStateOf("") }
    var pendingAiPrompt by rememberSaveable { mutableStateOf("") }
    var customOptionsByTemplate by remember { mutableStateOf<Map<String, List<ComparisonOption>>>(emptyMap()) }

    var showCurrencyPicker by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        mainVm.toastMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }
    LaunchedEffect(financeVm) {
        financeVm.toast.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }
    LaunchedEffect(firebaseAvailable) {
        if (!firebaseAvailable) {
            snackbarHostState.showSnackbar("Cloud sync is unavailable in this build. Continuing in Guest Mode.")
        }
    }

    if (currentTab != DecidelyTab.HOME) {
        BackHandler { currentTab = DecidelyTab.HOME }
    }

    val localizedStrings = remember(languageCode) { globalDecidelyStringsFor(languageCode) }
    val financeStrings = remember(languageCode) { financeStringsFor(languageCode) }
    val onboardingStrings = remember(languageCode) { onboardingStringsFor(languageCode) }
    val langInfo = remember(languageCode) { GlobalLocaleCatalog.languageByCode(languageCode) }
    val activeCurrencyInfo = remember(currencyCode) { GlobalLocaleCatalog.currencyByCode(currencyCode) }
    val activeCurrencyConfig = remember(currencyCode, fxState) {
        val fxRate = if (currencyCode.equals("INR", ignoreCase = true)) {
            1.0
        } else {
            (fxState as? FinanceSectionState.Data)?.value?.rates?.get(currencyCode.uppercase())
        }
        ActiveCurrencyConfig(
            code = activeCurrencyInfo.code,
            symbol = activeCurrencyInfo.symbol,
            inrToTargetRate = fxRate
        )
    }

    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val livePalette = rememberAnimatedLivePalette(
        LiveThemes.forScreen(
            tabRoute = currentTab.route,
            categoryId = selectedGuideCategoryId,
            useDark = useDark
        )
    )

    DecidelyTheme(themeMode = themeMode, livePalette = livePalette) {
        CompositionLocalProvider(
            LocalDecidelyStrings provides localizedStrings,
            LocalAppLanguage provides language,
            LocalFinanceStrings provides financeStrings,
            LocalOnboardingStrings provides onboardingStrings,
            LocalLanguageCode provides languageCode,
            LocalActiveCurrency provides activeCurrencyConfig,
            LocalLayoutDirection provides if (langInfo.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
        ) {
            LiveThemeBackdrop(palette = livePalette, useDark = useDark) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 700.dp

                val tabLabels = mapOf(
                    DecidelyTab.HOME to localizedStrings.navHome,
                    DecidelyTab.FINANCE to financeStrings.navFinance,
                    DecidelyTab.GUIDES to localizedStrings.navCategories,
                    DecidelyTab.HISTORY to localizedStrings.navHistory,
                    DecidelyTab.PROFILE to localizedStrings.navSettings,
                    DecidelyTab.COMPARE to localizedStrings.navCompare,
                    DecidelyTab.CALCULATORS to localizedStrings.navCalculators
                )

                val contentBlock: @Composable (Modifier) -> Unit = { mod ->
                    Surface(
                        modifier = mod.fillMaxSize(),
                        color = Color.Transparent
                    ) {
                        when (currentTab) {
                            DecidelyTab.HOME -> HomeScreen(
                                historyEntries = historyList,
                                themeMode = themeMode,
                                onSelectLanguage = mainVm::setLanguage,
                                onToggleTheme = {
                                    val next = if (themeMode == ThemeMode.DARK) ThemeMode.LIGHT else ThemeMode.DARK
                                    mainVm.setThemeMode(next)
                                },
                                onOpenComparison = { id ->
                                    selectedTemplateId = id
                                    currentTab = DecidelyTab.COMPARE
                                },
                                onOpenCalculator = { id ->
                                    selectedCalculatorId = id
                                    currentTab = DecidelyTab.CALCULATORS
                                },
                                onOpenGuides = { categoryId, query ->
                                    selectedGuideCategoryId = categoryId
                                    selectedGuideQuery = query
                                    currentTab = DecidelyTab.GUIDES
                                },
                                onAskAi = { question ->
                                    val trimmed = question.trim()
                                    val matchedCat = if (trimmed.isNotEmpty()) {
                                        CategoryPagesCatalog.searchMatchingCategoryIds(trimmed).firstOrNull()?.categoryId
                                    } else null
                                    selectedGuideCategoryId = matchedCat ?: "products"
                                    selectedGuideQuery = ""
                                    pendingAiPrompt = trimmed.ifEmpty { "__OPEN_AI__" }
                                    currentTab = DecidelyTab.GUIDES
                                },
                                onOpenHistory = { currentTab = DecidelyTab.HISTORY },
                                onOpenFinance = { currentTab = DecidelyTab.FINANCE },
                                onExploreAllCompare = { currentTab = DecidelyTab.COMPARE },
                                onExploreAllCalculators = { currentTab = DecidelyTab.CALCULATORS }
                            )
                            DecidelyTab.FINANCE -> FinanceDepartmentScreen(
                                financeVm = financeVm,
                                guestStore = guestStore,
                                isSignedIn = !effectiveGuestMode,
                                onOpenCurrencyPicker = { showCurrencyPicker = true }
                            )
                            DecidelyTab.COMPARE -> CompareScreen(
                                selectedTemplateId = selectedTemplateId,
                                defaultPriority = PriorityFocus.fromCode(profile?.defaultPriority),
                                favorites = favoritesList,
                                onSelectTemplate = { selectedTemplateId = it },
                                onSaveComparison = { templateId, title, catId, winner, score, optNames, wSummary ->
                                    mainVm.saveComparison(
                                        templateId, title, catId, winner, score, optNames, wSummary
                                    )
                                },
                                onToggleFavorite = { opt, catId, existingId ->
                                    mainVm.toggleFavorite(
                                        optionKey = opt.id,
                                        name = opt.name,
                                        categoryId = catId,
                                        priceInr = opt.priceInr,
                                        sourceLabel = opt.sourceMeta.sourceLabel,
                                        existingFavId = existingId
                                    )
                                },
                                onOpenGuide = { categoryId ->
                                    selectedGuideCategoryId = categoryId
                                    selectedGuideQuery = ""
                                    currentTab = DecidelyTab.GUIDES
                                },
                                customOptionsByTemplate = customOptionsByTemplate,
                                onAddCustomOption = { templateId, newOpt ->
                                    val updated = customOptionsByTemplate[templateId].orEmpty() + newOpt
                                    customOptionsByTemplate = customOptionsByTemplate + (templateId to updated)
                                },
                                onRemoveCustomOption = { templateId, optId ->
                                    val updated = customOptionsByTemplate[templateId].orEmpty().filterNot { it.id == optId }
                                    customOptionsByTemplate = customOptionsByTemplate + (templateId to updated)
                                }
                            )
                            DecidelyTab.CALCULATORS -> CalculatorsScreen(
                                selectedCalculatorId = selectedCalculatorId,
                                defaultBudgetInr = profile?.monthlyBudgetInr ?: 50000.0,
                                expenses = expensesList,
                                onSelectCalculator = { selectedCalculatorId = it },
                                onSaveHistory = { title, summary, catId, calcId ->
                                    mainVm.logHistory(HistoryEntryType.CALCULATOR, title, summary, catId, calcId)
                                },
                                onAddExpense = { title, bucket, amt ->
                                    mainVm.addExpense(title, bucket, amt)
                                },
                                onDeleteExpense = mainVm::deleteExpense
                            )
                            DecidelyTab.GUIDES -> GuidesScreen(
                                selectedCategoryId = selectedGuideCategoryId,
                                initialSearchQuery = selectedGuideQuery,
                                aiStates = categoryAiStates,
                                onSelectCategory = { selectedGuideCategoryId = it },
                                onSearchQueryConsumed = { selectedGuideQuery = "" },
                                onOpenCalculator = { calcId ->
                                    selectedCalculatorId = calcId
                                    currentTab = DecidelyTab.CALCULATORS
                                },
                                onOpenComparison = { cmpId ->
                                    selectedTemplateId = cmpId
                                    currentTab = DecidelyTab.COMPARE
                                },
                                onAiLanguageModeChange = categoryAiVm::setLanguageMode,
                                onAiSendMessage = { catId, msg, minInr, maxInr ->
                                    categoryAiVm.sendMessage(
                                        page = CategoryPagesCatalog.byId(catId),
                                        rawText = msg,
                                        budgetMinInr = minInr,
                                        budgetMaxInr = maxInr
                                    )
                                },
                                onAiClearChat = categoryAiVm::clearChat,
                                pendingAiPrompt = pendingAiPrompt,
                                onAiPromptConsumed = { pendingAiPrompt = "" }
                            )
                            DecidelyTab.HISTORY -> ProfileScreen(
                                isGuestMode = effectiveGuestMode,
                                displayName = displayName,
                                email = email,
                                photoUrl = photoUrl,
                                profile = profile,
                                savedComparisons = savedList,
                                historyEntries = historyList,
                                favorites = favoritesList,
                                currentTheme = themeMode,
                                onSelectLanguage = mainVm::setLanguage,
                                onSelectTheme = mainVm::setThemeMode,
                                onUpdateBudget = mainVm::updateMonthlyBudget,
                                onUpdatePriority = mainVm::updateDefaultPriority,
                                onDeleteSaved = mainVm::deleteSavedComparison,
                                onDeleteHistory = mainVm::deleteHistoryEntry,
                                onRemoveFavorite = { fav ->
                                    mainVm.toggleFavorite(
                                        optionKey = fav.optionKey,
                                        name = fav.name,
                                        categoryId = fav.categoryId,
                                        priceInr = fav.priceInr,
                                        sourceLabel = fav.sourceLabel,
                                        existingFavId = fav.id
                                    )
                                },
                                onOpenSavedComparison = { tmplId ->
                                    selectedTemplateId = tmplId
                                    currentTab = DecidelyTab.COMPARE
                                },
                                onRequestSignIn = onRequestSignIn,
                                onSignOut = {
                                    signOutUser(credentialManager, scope)
                                },
                                initialTab = 1,
                                historyFocus = true,
                                pendingGuestCount = pendingGuestCount,
                                isMigratingGuest = isMigratingGuest,
                                onMigrateGuestData = mainVm::migrateGuestDataToCloud,
                                onDismissGuestMigration = mainVm::dismissGuestMigration,
                                countryCode = countryCode,
                                currencyCode = currencyCode,
                                languageCode = languageCode,
                                onUpdateLocale = mainVm::setLocaleSelection
                            )
                            DecidelyTab.PROFILE -> ProfileScreen(
                                isGuestMode = effectiveGuestMode,
                                displayName = displayName,
                                email = email,
                                photoUrl = photoUrl,
                                profile = profile,
                                savedComparisons = savedList,
                                historyEntries = historyList,
                                favorites = favoritesList,
                                currentTheme = themeMode,
                                onSelectLanguage = mainVm::setLanguage,
                                onSelectTheme = mainVm::setThemeMode,
                                onUpdateBudget = mainVm::updateMonthlyBudget,
                                onUpdatePriority = mainVm::updateDefaultPriority,
                                onDeleteSaved = mainVm::deleteSavedComparison,
                                onDeleteHistory = mainVm::deleteHistoryEntry,
                                onRemoveFavorite = { fav ->
                                    mainVm.toggleFavorite(
                                        optionKey = fav.optionKey,
                                        name = fav.name,
                                        categoryId = fav.categoryId,
                                        priceInr = fav.priceInr,
                                        sourceLabel = fav.sourceLabel,
                                        existingFavId = fav.id
                                    )
                                },
                                onOpenSavedComparison = { tmplId ->
                                    selectedTemplateId = tmplId
                                    currentTab = DecidelyTab.COMPARE
                                },
                                onRequestSignIn = onRequestSignIn,
                                onSignOut = {
                                    signOutUser(credentialManager, scope)
                                },
                                initialTab = 0,
                                historyFocus = false,
                                pendingGuestCount = pendingGuestCount,
                                isMigratingGuest = isMigratingGuest,
                                onMigrateGuestData = mainVm::migrateGuestDataToCloud,
                                onDismissGuestMigration = mainVm::dismissGuestMigration,
                                isDeletingAccount = isDeletingAccount,
                                onDeleteAccount = {
                                    mainVm.deleteAccount(
                                        context = context,
                                        credentialManager = credentialManager,
                                        onAccountDeleted = {
                                            currentTab = DecidelyTab.HOME
                                        }
                                    )
                                },
                                countryCode = countryCode,
                                currencyCode = currencyCode,
                                languageCode = languageCode,
                                onUpdateLocale = mainVm::setLocaleSelection
                            )
                        }
                    }
                }

                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .windowInsetsPadding(WindowInsets.statusBars),
                            color = if (useDark) MaterialTheme.colorScheme.surface.copy(alpha = 0.92f) else Color.White.copy(alpha = 0.96f)
                        ) {
                            androidx.compose.foundation.layout.Column {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(9.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        DecidelyBrandMark(size = 30.dp)
                                        Text(
                                            text = localizedStrings.appName,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            onClick = { showCurrencyPicker = true },
                                            shape = RoundedCornerShape(50),
                                            color = if (useDark) Color(0xFF15243A) else DecidelySoftSky,
                                            modifier = Modifier.testTag("top_currency_badge")
                                        ) {
                                            Text(
                                                text = "${activeCurrencyInfo.symbol} ${activeCurrencyInfo.code}",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (useDark) Color(0xFF7CB2FF) else DecidelyRoyalBlue,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                maxLines = 1
                                            )
                                        }
                                        LanguageSwitcherPill(
                                            current = language,
                                            onSelect = mainVm::setLanguage
                                        )
                                        IconButton(
                                            onClick = { currentTab = DecidelyTab.PROFILE },
                                            modifier = Modifier.testTag("top_settings_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Settings,
                                                contentDescription = localizedStrings.navSettings,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                                HorizontalDivider(
                                    color = if (useDark) MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                    else Color(0xFFEEF2F8)
                                )
                            }
                        }
                    },
                    bottomBar = {
                        if (!useRail) {
                            Surface(
                                color = if (useDark) MaterialTheme.colorScheme.surface else Color.White,
                                shadowElevation = if (useDark) 0.dp else 8.dp
                            ) {
                                NavigationBar(
                                    windowInsets = WindowInsets.navigationBars,
                                    containerColor = if (useDark) MaterialTheme.colorScheme.surface else Color.White
                                ) {
                                    PRIMARY_NAV_TABS.forEach { tab ->
                                        val selected = currentTab == tab
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { currentTab = tab },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = tabLabels[tab]
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = tabLabels[tab].orEmpty(),
                                                    maxLines = 1,
                                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                                )
                                            },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = if (useDark) Color(0xFF7CB2FF) else DecidelyRoyalBlue,
                                                selectedTextColor = if (useDark) Color(0xFF7CB2FF) else DecidelyRoyalBlue,
                                                indicatorColor = if (useDark) Color(0xFF15243A) else DecidelySoftSky,
                                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                            ),
                                            modifier = Modifier.testTag("nav_${tab.route}")
                                        )
                                    }
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    if (useRail) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            NavigationRail(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .windowInsetsPadding(WindowInsets.navigationBars),
                                containerColor = if (useDark) MaterialTheme.colorScheme.surface else Color.White
                            ) {
                                PRIMARY_NAV_TABS.forEach { tab ->
                                    val selected = currentTab == tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { currentTab = tab },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tabLabels[tab]
                                            )
                                        },
                                        label = { Text(tabLabels[tab].orEmpty(), maxLines = 1) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = if (useDark) Color(0xFF7CB2FF) else DecidelyRoyalBlue,
                                            selectedTextColor = if (useDark) Color(0xFF7CB2FF) else DecidelyRoyalBlue,
                                            indicatorColor = if (useDark) Color(0xFF15243A) else DecidelySoftSky,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        modifier = Modifier.testTag("nav_${tab.route}")
                                    )
                                }
                            }
                            contentBlock(Modifier.weight(1f))
                        }
                    } else {
                        contentBlock(Modifier.padding(innerPadding))
                    }
                }

                if (showCurrencyPicker) {
                    SearchablePickerDialog(
                        title = "Select Currency",
                        searchHint = "Search currency (INR, USD, EUR...)",
                        items = GlobalLocaleCatalog.currencies,
                        itemFilter = { c, q ->
                            c.code.lowercase().contains(q) ||
                                c.name.lowercase().contains(q) ||
                                c.symbol.lowercase().contains(q)
                        },
                        itemTitle = { "${it.symbol} ${it.code}" },
                        itemSubtitle = { it.name },
                        isSelected = { it.code.equals(currencyCode, ignoreCase = true) },
                        onSelect = { cur ->
                            mainVm.setLocaleSelection(countryCode, cur.code, languageCode)
                            showCurrencyPicker = false
                        },
                        onDismiss = { showCurrencyPicker = false }
                    )
                }
            }
            }
        }
    }
}
