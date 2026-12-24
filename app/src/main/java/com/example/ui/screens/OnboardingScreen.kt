package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.finance.GlobalLocaleCatalog
import com.example.firebase.EmailAuthHelper
import com.example.firebase.attemptAutoSignIn
import com.example.firebase.onGoogleSignInClicked
import com.example.i18n.onboardingStringsFor
import com.example.ui.components.DecidelyBrandMark
import com.example.ui.theme.FinanceAccentSoft
import com.example.ui.theme.FinanceBgBottom
import com.example.ui.theme.FinanceBgTop
import com.example.ui.theme.FinanceCardBorder
import com.example.ui.theme.FinanceInkMuted
import com.example.ui.theme.FinanceInkPrimary
import com.example.ui.theme.FinanceLavenderPrimary
import com.example.ui.theme.FinanceSurfaceLight
import com.example.ui.theme.FinanceWarmWarnBg
import com.example.ui.theme.FinanceWarmWarnText
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

/**
 * 3-Step First-Time Onboarding Flow:
 * Step 1: Account (Google Sign-In / Guest Mode with local-storage notice / Email Sign-In & Sign-Up)
 * Step 2: Name
 * Step 3: Country (auto-suggests currency), manual Currency override, and searchable Global Language
 */
@Composable
fun OnboardingScreen(
    firebaseAvailable: Boolean,
    initialLanguageCode: String = "EN",
    initialCountryCode: String = "IN",
    initialCurrencyCode: String = "INR",
    initialStep: Int = 0,
    onLanguagePreview: (String) -> Unit = {},
    onComplete: (
        isGuest: Boolean,
        displayName: String,
        countryCode: String,
        currencyCode: String,
        languageCode: String
    ) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) {
        try {
            CredentialManager.create(context)
        } catch (_: Exception) {
            null
        }
    }

    var step by rememberSaveable { mutableIntStateOf(initialStep.coerceIn(0, 2)) }
    var isGuestChosen by rememberSaveable { mutableStateOf(!firebaseAvailable) }
    var userName by rememberSaveable { mutableStateOf("") }
    var selectedCountryCode by rememberSaveable { mutableStateOf(initialCountryCode) }
    var selectedCurrencyCode by rememberSaveable { mutableStateOf(initialCurrencyCode) }
    var selectedLanguageCode by rememberSaveable { mutableStateOf(initialLanguageCode) }
    var currencyManuallyChanged by rememberSaveable { mutableStateOf(false) }

    var showEmailForm by rememberSaveable { mutableStateOf(false) }
    var isSignUpMode by rememberSaveable { mutableStateOf(false) }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var showCountryPicker by remember { mutableStateOf(false) }
    var showCurrencyPicker by remember { mutableStateOf(false) }
    var showLanguagePicker by remember { mutableStateOf(false) }

    val t = remember(selectedLanguageCode) { onboardingStringsFor(selectedLanguageCode) }

    if (step > 0) {
        BackHandler {
            step = (step - 1).coerceAtLeast(0)
        }
    }

    // Attempt silent Google sign-in only on Step 1 when Firebase is available
    LaunchedEffect(credentialManager, firebaseAvailable) {
        if (step == 0 && firebaseAvailable && credentialManager != null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    val existing = try { Firebase.auth.currentUser?.displayName.orEmpty() } catch (_: Exception) { "" }
                    if (userName.isBlank() && existing.isNotBlank()) userName = existing
                    isGuestChosen = false
                    step = 1
                },
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    val country = remember(selectedCountryCode) { GlobalLocaleCatalog.countryByCode(selectedCountryCode) }
    val currency = remember(selectedCurrencyCode) { GlobalLocaleCatalog.currencyByCode(selectedCurrencyCode) }
    val language = remember(selectedLanguageCode) { GlobalLocaleCatalog.languageByCode(selectedLanguageCode) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(FinanceBgTop, FinanceBgBottom)))
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 540.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Brand & Progress Indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (step > 0) {
                        IconButton(
                            onClick = { step = (step - 1).coerceAtLeast(0) },
                            modifier = Modifier.testTag("onboarding_back_button")
                        ) {
                            Icon(
                                Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = t.backLabel,
                                tint = FinanceInkPrimary
                            )
                        }
                    }
                    DecidelyBrandMark(size = 34.dp)
                    Text(
                        text = "DECIDELY",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = FinanceInkPrimary
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = FinanceAccentSoft,
                    border = BorderStroke(1.dp, FinanceCardBorder)
                ) {
                    Text(
                        text = "${t.stepOf} ${step + 1} / 3",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = FinanceLavenderPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // 3-Segment Step Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(t.stepAccount, t.stepName, t.stepRegion).forEachIndexed { idx, label ->
                    val active = idx <= step
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(50))
                                .background(if (active) FinanceLavenderPrimary else FinanceCardBorder)
                        )
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (idx == step) FinanceLavenderPrimary else FinanceInkMuted,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            AnimatedContent(targetState = step, label = "onboarding_step") { currentStep ->
                when (currentStep) {
                    0 -> Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(26.dp),
                        color = FinanceSurfaceLight,
                        shadowElevation = 6.dp,
                        border = BorderStroke(1.dp, FinanceCardBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = t.welcomeHeading,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = FinanceInkPrimary,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = t.welcomeSub,
                                style = MaterialTheme.typography.bodyMedium,
                                color = FinanceInkMuted,
                                textAlign = TextAlign.Center
                            )

                            if (errorMessage != null) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color(0xFFFEE2E2)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Outlined.ErrorOutline, contentDescription = null, tint = Color(0xFFDC2626), modifier = Modifier.size(18.dp))
                                        Text(errorMessage.orEmpty(), style = MaterialTheme.typography.bodySmall, color = Color(0xFF7F1D1D))
                                    }
                                }
                            }
                            if (statusMessage != null) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color(0xFFECFDF5)
                                ) {
                                    Text(
                                        statusMessage.orEmpty(),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF065F46),
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }

                            // Option 1: Continue with Google
                            Button(
                                onClick = {
                                    val manager = credentialManager
                                    if (!firebaseAvailable || manager == null) {
                                        errorMessage = "Google Sign-In is unavailable right now. Continue as Guest or try again."
                                        return@Button
                                    }
                                    errorMessage = null
                                    statusMessage = null
                                    isLoading = true
                                    onGoogleSignInClicked(
                                        context = context,
                                        credentialManager = manager,
                                        onAuthSuccess = {
                                            isLoading = false
                                            isGuestChosen = false
                                            val gName = try { Firebase.auth.currentUser?.displayName.orEmpty() } catch (_: Exception) { "" }
                                            if (userName.isBlank() && gName.isNotBlank()) userName = gName
                                            step = 1
                                        },
                                        onAuthError = { msg ->
                                            isLoading = false
                                            errorMessage = msg
                                        },
                                        onAuthCancelled = { isLoading = false },
                                        scope = scope
                                    )
                                },
                                enabled = !isLoading,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("google_sign_in_button"),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = FinanceLavenderPrimary,
                                    contentColor = Color.White
                                )
                            ) {
                                if (isLoading && !showEmailForm) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                                    Spacer(Modifier.width(10.dp))
                                }
                                Text(t.continueWithGoogle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            }

                            // Option 2: Email Sign In / Sign Up toggle
                            OutlinedButton(
                                onClick = {
                                    showEmailForm = !showEmailForm
                                    errorMessage = null
                                    statusMessage = null
                                },
                                enabled = !isLoading,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("email_sign_in_toggle"),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, FinanceCardBorder),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = FinanceInkPrimary)
                            ) {
                                Icon(Icons.Outlined.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(t.emailSignIn, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            }

                            if (showEmailForm) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        TextButton(
                                            onClick = { isSignUpMode = false; errorMessage = null },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                t.emailSignIn,
                                                fontWeight = if (!isSignUpMode) FontWeight.Bold else FontWeight.Normal,
                                                color = if (!isSignUpMode) FinanceLavenderPrimary else FinanceInkMuted
                                            )
                                        }
                                        TextButton(
                                            onClick = { isSignUpMode = true; errorMessage = null },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                t.emailCreateAccount,
                                                fontWeight = if (isSignUpMode) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isSignUpMode) FinanceLavenderPrimary else FinanceInkMuted
                                            )
                                        }
                                    }
                                    OutlinedTextField(
                                        value = email,
                                        onValueChange = { email = it; errorMessage = null },
                                        label = { Text(t.emailLabel) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth().testTag("onboarding_email_input")
                                    )
                                    OutlinedTextField(
                                        value = password,
                                        onValueChange = { password = it; errorMessage = null },
                                        label = { Text(t.passwordLabel) },
                                        singleLine = true,
                                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                        trailingIcon = {
                                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                                Icon(
                                                    if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                                    contentDescription = "Toggle password"
                                                )
                                            }
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth().testTag("onboarding_password_input")
                                    )
                                    Button(
                                        onClick = {
                                            if (!firebaseAvailable) {
                                                errorMessage = "Email sign-in is unavailable without Firebase. Continue as Guest."
                                                return@Button
                                            }
                                            errorMessage = null
                                            statusMessage = null
                                            isLoading = true
                                            scope.launch {
                                                val res = if (isSignUpMode) {
                                                    EmailAuthHelper.signUpWithEmail(email, password)
                                                } else {
                                                    EmailAuthHelper.signInWithEmail(email, password)
                                                }
                                                isLoading = false
                                                res.onSuccess {
                                                    isGuestChosen = false
                                                    val eName = try { Firebase.auth.currentUser?.displayName.orEmpty() } catch (_: Exception) { "" }
                                                    if (userName.isBlank() && eName.isNotBlank()) userName = eName
                                                    step = 1
                                                }.onFailure { err ->
                                                    errorMessage = err.message ?: "Authentication failed."
                                                }
                                            }
                                        },
                                        enabled = !isLoading,
                                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("onboarding_email_submit"),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = FinanceLavenderPrimary)
                                    ) {
                                        if (isLoading) {
                                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                                        } else {
                                            Text(if (isSignUpMode) t.emailCreateAccount else t.emailSignIn)
                                        }
                                    }
                                    if (!isSignUpMode) {
                                        TextButton(
                                            onClick = {
                                                scope.launch {
                                                    val res = EmailAuthHelper.sendPasswordReset(email)
                                                    res.onSuccess {
                                                        statusMessage = "Password reset link sent to your email."
                                                        errorMessage = null
                                                    }.onFailure { err ->
                                                        errorMessage = err.message
                                                    }
                                                }
                                            },
                                            modifier = Modifier.align(Alignment.End)
                                        ) {
                                            Text(t.forgotPassword, style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(color = FinanceCardBorder)

                            // Option 3: Continue as Guest
                            OutlinedButton(
                                onClick = {
                                    isGuestChosen = true
                                    errorMessage = null
                                    step = 1
                                },
                                enabled = !isLoading,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("skip_sign_in_button"),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, FinanceCardBorder),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = FinanceInkPrimary)
                            ) {
                                Text(t.continueAsGuest, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            }

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = FinanceWarmWarnBg
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Outlined.Info, contentDescription = null, tint = FinanceWarmWarnText, modifier = Modifier.size(18.dp))
                                    Text(t.guestWarning, style = MaterialTheme.typography.bodySmall, color = FinanceWarmWarnText)
                                }
                            }
                        }
                    }

                    1 -> Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(26.dp),
                        color = FinanceSurfaceLight,
                        shadowElevation = 6.dp,
                        border = BorderStroke(1.dp, FinanceCardBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(FinanceAccentSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.PersonOutline, contentDescription = null, tint = FinanceLavenderPrimary, modifier = Modifier.size(28.dp))
                            }
                            Text(t.nameHeading, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = FinanceInkPrimary)
                            Text(t.nameSubtitle, style = MaterialTheme.typography.bodyMedium, color = FinanceInkMuted)
                            OutlinedTextField(
                                value = userName,
                                onValueChange = { userName = it; errorMessage = null },
                                label = { Text(t.nameLabel) },
                                singleLine = true,
                                isError = errorMessage != null,
                                supportingText = errorMessage?.let { msg -> { Text(msg) } },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth().testTag("onboarding_name_input")
                            )
                            Button(
                                onClick = {
                                    val clean = userName.trim()
                                    if (clean.isEmpty()) {
                                        errorMessage = t.nameError
                                    } else {
                                        errorMessage = null
                                        if (!isGuestChosen && firebaseAvailable) {
                                            scope.launch { EmailAuthHelper.updateCurrentUserDisplayName(clean) }
                                        }
                                        step = 2
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("onboarding_name_continue"),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = FinanceLavenderPrimary, contentColor = Color.White)
                            ) {
                                Text(t.continueLabel, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    else -> Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(26.dp),
                        color = FinanceSurfaceLight,
                        shadowElevation = 6.dp,
                        border = BorderStroke(1.dp, FinanceCardBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(t.regionHeading, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = FinanceInkPrimary)
                            Text(t.regionSubtitle, style = MaterialTheme.typography.bodyMedium, color = FinanceInkMuted)

                            // Country selector
                            PickerRowCard(
                                label = t.countryLabel,
                                value = "${country.flagEmoji}  ${country.name} (${country.code})",
                                icon = { Icon(Icons.Outlined.Public, contentDescription = null, tint = FinanceLavenderPrimary) },
                                testTag = "onboarding_country_picker",
                                onClick = { showCountryPicker = true }
                            )

                            // Currency selector
                            PickerRowCard(
                                label = t.currencyLabel,
                                value = "${currency.symbol}  ${currency.code} — ${currency.name}",
                                helper = if (!currencyManuallyChanged) t.currencyAutoNote else null,
                                icon = { Icon(Icons.Outlined.Payments, contentDescription = null, tint = FinanceLavenderPrimary) },
                                testTag = "onboarding_currency_picker",
                                onClick = { showCurrencyPicker = true }
                            )

                            // Language selector
                            PickerRowCard(
                                label = t.languageLabel,
                                value = "${language.nativeName} (${language.englishName})",
                                icon = { Icon(Icons.Outlined.Language, contentDescription = null, tint = FinanceLavenderPrimary) },
                                testTag = "onboarding_language_picker",
                                onClick = { showLanguagePicker = true }
                            )

                            Spacer(Modifier.height(6.dp))

                            Button(
                                onClick = {
                                    val finalName = userName.trim().ifBlank { if (isGuestChosen) "Guest" else "Member" }
                                    onComplete(
                                        isGuestChosen,
                                        finalName,
                                        selectedCountryCode,
                                        selectedCurrencyCode,
                                        selectedLanguageCode
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("onboarding_finish_button"),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = FinanceLavenderPrimary, contentColor = Color.White)
                            ) {
                                Text(t.finishLabel, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCountryPicker) {
        SearchablePickerDialog(
            title = t.countryLabel,
            searchHint = t.searchCountryHint,
            items = GlobalLocaleCatalog.countries,
            itemFilter = { item, q ->
                item.name.lowercase().contains(q) || item.code.lowercase().contains(q) || item.defaultCurrencyCode.lowercase().contains(q)
            },
            itemTitle = { "${it.flagEmoji}  ${it.name}" },
            itemSubtitle = { "${it.code} • ${it.defaultCurrencyCode}" },
            isSelected = { it.code == selectedCountryCode },
            onSelect = { chosen ->
                selectedCountryCode = chosen.code
                if (!currencyManuallyChanged) {
                    selectedCurrencyCode = chosen.defaultCurrencyCode
                }
                showCountryPicker = false
            },
            onDismiss = { showCountryPicker = false }
        )
    }

    if (showCurrencyPicker) {
        SearchablePickerDialog(
            title = t.currencyLabel,
            searchHint = t.searchCurrencyHint,
            items = GlobalLocaleCatalog.currencies,
            itemFilter = { item, q ->
                item.code.lowercase().contains(q) || item.name.lowercase().contains(q) || item.symbol.lowercase().contains(q)
            },
            itemTitle = { "${it.symbol}  ${it.code}" },
            itemSubtitle = { it.name },
            isSelected = { it.code == selectedCurrencyCode },
            onSelect = { chosen ->
                selectedCurrencyCode = chosen.code
                currencyManuallyChanged = true
                showCurrencyPicker = false
            },
            onDismiss = { showCurrencyPicker = false }
        )
    }

    if (showLanguagePicker) {
        SearchablePickerDialog(
            title = t.languageLabel,
            searchHint = t.searchLanguageHint,
            items = GlobalLocaleCatalog.languages,
            itemFilter = { item, q ->
                item.englishName.lowercase().contains(q) || item.nativeName.lowercase().contains(q) || item.code.lowercase().contains(q)
            },
            itemTitle = { it.nativeName },
            itemSubtitle = { "${it.englishName} (${it.code})" },
            isSelected = { it.code == selectedLanguageCode },
            onSelect = { chosen ->
                selectedLanguageCode = chosen.code
                onLanguagePreview(chosen.code)
                showLanguagePicker = false
            },
            onDismiss = { showLanguagePicker = false }
        )
    }
}

@Composable
private fun PickerRowCard(
    label: String,
    value: String,
    icon: @Composable () -> Unit,
    testTag: String,
    helper: String? = null,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(18.dp),
        color = FinanceBgTop,
        border = BorderStroke(1.dp, FinanceCardBorder)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(FinanceAccentSoft),
                contentAlignment = Alignment.Center
            ) {
                icon()
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(label, style = MaterialTheme.typography.labelMedium, color = FinanceInkMuted)
                Text(value, style = MaterialTheme.typography.titleSmall, color = FinanceInkPrimary, fontWeight = FontWeight.SemiBold)
                if (helper != null) {
                    Text(helper, style = MaterialTheme.typography.labelSmall, color = FinanceLavenderPrimary)
                }
            }
        }
    }
}

@Composable
fun <T> SearchablePickerDialog(
    title: String,
    searchHint: String,
    items: List<T>,
    itemFilter: (T, String) -> Boolean,
    itemTitle: (T) -> String,
    itemSubtitle: (T) -> String,
    isSelected: (T) -> Boolean,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(items, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) items else items.filter { itemFilter(it, q) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(searchHint) },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("picker_search_input")
                )
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(filtered) { item ->
                        val selected = isSelected(item)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) FinanceAccentSoft else Color.Transparent)
                                .clickable { onSelect(item) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(itemTitle(item), style = MaterialTheme.typography.titleSmall, color = FinanceInkPrimary)
                                Text(itemSubtitle(item), style = MaterialTheme.typography.bodySmall, color = FinanceInkMuted)
                            }
                            if (selected) {
                                Icon(Icons.Outlined.CheckCircle, contentDescription = "Selected", tint = FinanceLavenderPrimary, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
