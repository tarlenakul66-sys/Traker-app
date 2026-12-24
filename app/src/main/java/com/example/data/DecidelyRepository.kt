package com.example.data

import android.content.Context
import com.example.R
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.example.model.AppLanguage
import com.example.model.BudgetExpense
import com.example.model.DecisionHistoryEntry
import com.example.model.ExpenseBucket
import com.example.model.FavoriteOption
import com.example.model.HistoryEntryType
import com.example.model.PriorityFocus
import com.example.model.SavedComparison
import com.example.model.ThemeMode
import com.example.data.finance.NetWorthEntry
import com.example.data.finance.PortfolioHolding
import com.example.data.finance.PriceAlertItem
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot.ServerTimestampBehavior
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class DecidelyRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    fun observeProfile(): Flow<UserProfile?> = flow {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
        if (uid == null) {
            emit(null)
            return@flow
        }
        val path = "users/$uid/profile/main"
        emitAll(
            userDoc(uid).collection("profile").document("main")
                .snapshots()
                .map { snap ->
                    if (snap.exists()) snap.toObject(UserProfile::class.java, ServerTimestampBehavior.ESTIMATE)
                    else null
                }
                .catch { error -> logFlowError(error, uid, OperationType.GET, path) }
        )
    }

    suspend fun ensureProfileExists(): Result<Unit> {
        val currentUser = auth.currentUser ?: return Result.failure(IllegalStateException("Not signed in"))
        val uid = currentUser.uid
        val docPath = "users/$uid/profile/main"
        return try {
            val ref = userDoc(uid).collection("profile").document("main")
            val snap = ref.get().await()
            if (!snap.exists()) {
                val safeName = (currentUser.displayName?.trim().takeUnless { it.isNullOrBlank() } ?: "DECIDELY User")
                    .take(100)
                val safeEmail = (currentUser.email ?: "").take(200)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "language" to AppLanguage.EN.code,
                    "themeMode" to ThemeMode.SYSTEM.code,
                    "monthlyBudgetInr" to 50000.0,
                    "defaultPriority" to PriorityFocus.BALANCED.code,
                    "countryCode" to "IN",
                    "currencyCode" to "INR",
                    "onboardingCompleted" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateProfilePreferences(
        language: AppLanguage? = null,
        languageCode: String? = null,
        themeMode: ThemeMode? = null,
        monthlyBudgetInr: Double? = null,
        defaultPriority: PriorityFocus? = null,
        displayName: String? = null,
        countryCode: String? = null,
        currencyCode: String? = null,
        onboardingCompleted: Boolean? = null
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/profile/main"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("profile").document("main")
            docPath = ref.path
            val resolvedLang = (languageCode ?: language?.code)
                ?.trim()?.uppercase()?.take(5)?.takeIf { it.matches(Regex("^[A-Z]{2,5}$")) }
            val resolvedCountry = countryCode?.trim()?.uppercase()?.take(2)?.takeIf { it.matches(Regex("^[A-Z]{2}$")) }
            val resolvedCurrency = currencyCode?.trim()?.uppercase()?.take(3)?.takeIf { it.matches(Regex("^[A-Z]{3}$")) }
            val resolvedName = displayName?.trim()?.take(100)?.takeIf { it.isNotEmpty() }

            val snap = ref.get().await()
            if (!snap.exists()) {
                val currentUser = auth.currentUser
                val safeName = resolvedName
                    ?: (currentUser?.displayName?.trim().takeUnless { it.isNullOrBlank() } ?: "DECIDELY User").take(100)
                val safeEmail = (currentUser?.email ?: "").take(200)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "language" to (resolvedLang ?: AppLanguage.EN.code),
                    "themeMode" to (themeMode?.code ?: ThemeMode.SYSTEM.code),
                    "monthlyBudgetInr" to (monthlyBudgetInr?.coerceIn(0.0, 100_000_000.0) ?: 50000.0),
                    "defaultPriority" to (defaultPriority?.code ?: PriorityFocus.BALANCED.code),
                    "countryCode" to (resolvedCountry ?: "IN"),
                    "currencyCode" to (resolvedCurrency ?: "INR"),
                    "onboardingCompleted" to (onboardingCompleted ?: false),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                resolvedLang?.let { updates["language"] = it }
                themeMode?.let { updates["themeMode"] = it.code }
                monthlyBudgetInr?.let { updates["monthlyBudgetInr"] = it.coerceIn(0.0, 100_000_000.0) }
                defaultPriority?.let { updates["defaultPriority"] = it.code }
                resolvedName?.let { updates["displayName"] = it }
                resolvedCountry?.let { updates["countryCode"] = it }
                resolvedCurrency?.let { updates["currencyCode"] = it }
                onboardingCompleted?.let { updates["onboardingCompleted"] = it }
                ref.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeSavedComparisons(): Flow<List<SavedComparison>> = flow {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
        if (uid == null) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$uid/saved"
        emitAll(
            userDoc(uid).collection("saved")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { it.toObjects(SavedComparison::class.java, ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> logFlowError(error, uid, OperationType.LIST, path) }
        )
    }

    suspend fun saveComparison(
        templateId: String,
        title: String,
        categoryId: String,
        winnerName: String,
        winnerScore: Double,
        optionNames: List<String>,
        weightsSummary: String,
        notes: String? = null
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saved"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("saved").document()
            docPath = ref.path
            val cleanOptions = optionNames.map { it.trim().take(120) }.filter { it.isNotEmpty() }.take(6)
            require(cleanOptions.isNotEmpty()) { "At least one option is required" }
            val payload = mapOf(
                "userId" to uid,
                "templateId" to templateId.trim().take(80).ifEmpty { "custom" },
                "title" to title.trim().take(160).ifEmpty { "Comparison" },
                "categoryId" to categoryId.trim().take(40).ifEmpty { "products" },
                "winnerName" to winnerName.trim().take(120).ifEmpty { cleanOptions.first() },
                "winnerScore" to winnerScore.coerceIn(0.0, 100.0),
                "optionNames" to cleanOptions,
                "weightsSummary" to weightsSummary.trim().take(240),
                "notes" to notes?.trim()?.take(500)?.takeIf { it.isNotEmpty() },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            ref.set(payload).await()
            addHistoryEntry(
                type = HistoryEntryType.COMPARISON,
                title = title,
                summary = "Top pick: $winnerName (${winnerScore.toInt()}/100) • $weightsSummary",
                categoryId = categoryId,
                detailKey = templateId
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteSavedComparison(comparisonId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saved/$comparisonId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("saved").document(comparisonId)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeHistory(): Flow<List<DecisionHistoryEntry>> = flow {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
        if (uid == null) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$uid/history"
        emitAll(
            userDoc(uid).collection("history")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { it.toObjects(DecisionHistoryEntry::class.java, ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> logFlowError(error, uid, OperationType.LIST, path) }
        )
    }

    suspend fun addHistoryEntry(
        type: HistoryEntryType,
        title: String,
        summary: String,
        categoryId: String,
        detailKey: String? = null
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/history"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("history").document()
            docPath = ref.path
            val payload = mapOf(
                "userId" to uid,
                "entryType" to type.code,
                "title" to title.trim().take(160).ifEmpty { "Decision" },
                "summary" to summary.trim().take(600),
                "categoryId" to categoryId.trim().take(40).ifEmpty { "general" },
                "detailKey" to detailKey?.trim()?.take(120)?.takeIf { it.isNotEmpty() },
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteHistoryEntry(entryId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/history/$entryId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("history").document(entryId)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeFavorites(): Flow<List<FavoriteOption>> = flow {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
        if (uid == null) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$uid/favorites"
        emitAll(
            userDoc(uid).collection("favorites")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { it.toObjects(FavoriteOption::class.java, ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> logFlowError(error, uid, OperationType.LIST, path) }
        )
    }

    suspend fun toggleFavorite(
        optionKey: String,
        name: String,
        categoryId: String,
        priceInr: Double,
        sourceLabel: String,
        existingFavId: String?
    ): Result<Boolean> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/favorites"
        return try {
            val uid = requireUserId()
            if (!existingFavId.isNullOrBlank()) {
                val ref = userDoc(uid).collection("favorites").document(existingFavId)
                docPath = ref.path
                ref.delete().await()
                Result.success(false)
            } else {
                val safeKey = optionKey.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(80).ifEmpty { "opt" }
                val ref = userDoc(uid).collection("favorites").document(safeKey)
                docPath = ref.path
                val existingSnap = ref.get().await()
                if (!existingSnap.exists()) {
                    val payload = mapOf(
                        "userId" to uid,
                        "optionKey" to safeKey,
                        "name" to name.trim().take(120).ifEmpty { "Option" },
                        "categoryId" to categoryId.trim().take(40).ifEmpty { "products" },
                        "priceInr" to priceInr.coerceIn(0.0, 1_000_000_000.0),
                        "sourceLabel" to sourceLabel.trim().take(80).ifEmpty { "Benchmark" },
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                    ref.set(payload).await()
                }
                Result.success(true)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observeExpenses(): Flow<List<BudgetExpense>> = flow {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
        if (uid == null) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$uid/expenses"
        emitAll(
            userDoc(uid).collection("expenses")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { it.toObjects(BudgetExpense::class.java, ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> logFlowError(error, uid, OperationType.LIST, path) }
        )
    }

    suspend fun addExpense(
        title: String,
        bucket: ExpenseBucket,
        amountInr: Double,
        note: String? = null
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/expenses"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("expenses").document()
            docPath = ref.path
            val safeTitle = title.trim().take(120)
            require(safeTitle.isNotEmpty()) { "Title cannot be empty" }
            val payload = mapOf(
                "userId" to uid,
                "title" to safeTitle,
                "bucket" to bucket.code,
                "amountInr" to amountInr.coerceIn(0.0, 100_000_000.0),
                "note" to note?.trim()?.take(240)?.takeIf { it.isNotEmpty() },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteExpense(expenseId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/expenses/$expenseId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("expenses").document(expenseId)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    /**
     * Safely migrates locally stored guest records into the signed-in user's Firestore collections,
     * deduplicating against existing cloud entries so repeated imports never create duplicates.
     */
    suspend fun migrateGuestData(snapshot: GuestSnapshot): Result<Int> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            var importedCount = 0

            val existingSaved = userDoc(uid).collection("saved").get().await()
                .toObjects(SavedComparison::class.java)
                .map { "${it.templateId}|${it.winnerName}|${it.optionNames.joinToString(",")}".lowercase() }
                .toMutableSet()

            for (s in snapshot.savedComparisons) {
                val key = "${s.templateId}|${s.winnerName}|${s.optionNames.joinToString(",")}".lowercase()
                if (key in existingSaved) continue
                val cleanOpts = s.optionNames.map { it.trim().take(120) }.filter { it.isNotEmpty() }.take(6)
                if (cleanOpts.isEmpty()) continue
                val ref = userDoc(uid).collection("saved").document()
                docPath = ref.path
                val payload = mapOf(
                    "userId" to uid,
                    "templateId" to s.templateId.trim().take(80).ifEmpty { "custom" },
                    "title" to s.title.trim().take(160).ifEmpty { "Comparison" },
                    "categoryId" to s.categoryId.trim().take(40).ifEmpty { "products" },
                    "winnerName" to s.winnerName.trim().take(120).ifEmpty { cleanOpts.first() },
                    "winnerScore" to s.winnerScore.coerceIn(0.0, 100.0),
                    "optionNames" to cleanOpts,
                    "weightsSummary" to s.weightsSummary.trim().take(240),
                    "notes" to s.notes?.trim()?.take(500)?.takeIf { it.isNotEmpty() },
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.set(payload).await()
                existingSaved.add(key)
                importedCount++
            }

            val existingFavs = userDoc(uid).collection("favorites").get().await()
                .toObjects(FavoriteOption::class.java)
                .map { it.optionKey.lowercase() }
                .toMutableSet()

            for (f in snapshot.favorites) {
                val safeKey = f.optionKey.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(80).ifEmpty { "opt" }
                if (safeKey.lowercase() in existingFavs) continue
                val ref = userDoc(uid).collection("favorites").document(safeKey)
                docPath = ref.path
                val payload = mapOf(
                    "userId" to uid,
                    "optionKey" to safeKey,
                    "name" to f.name.trim().take(120).ifEmpty { "Option" },
                    "categoryId" to f.categoryId.trim().take(40).ifEmpty { "products" },
                    "priceInr" to f.priceInr.coerceIn(0.0, 1_000_000_000.0),
                    "sourceLabel" to f.sourceLabel.trim().take(80).ifEmpty { "Benchmark" },
                    "createdAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
                existingFavs.add(safeKey.lowercase())
                importedCount++
            }

            val existingHistory = userDoc(uid).collection("history").get().await()
                .toObjects(DecisionHistoryEntry::class.java)
                .map { "${it.entryType}|${it.title}|${it.summary}".lowercase() }
                .toMutableSet()

            for (h in snapshot.history.take(50)) {
                val key = "${h.entryType}|${h.title}|${h.summary}".lowercase()
                if (key in existingHistory) continue
                val ref = userDoc(uid).collection("history").document()
                docPath = ref.path
                val safeType = HistoryEntryType.fromCode(h.entryType).code
                val payload = mapOf(
                    "userId" to uid,
                    "entryType" to safeType,
                    "title" to h.title.trim().take(160).ifEmpty { "Decision" },
                    "summary" to h.summary.trim().take(600),
                    "categoryId" to h.categoryId.trim().take(40).ifEmpty { "general" },
                    "detailKey" to h.detailKey?.trim()?.take(120)?.takeIf { it.isNotEmpty() },
                    "createdAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.set(payload).await()
                existingHistory.add(key)
                importedCount++
            }

            val existingExpenses = userDoc(uid).collection("expenses").get().await()
                .toObjects(BudgetExpense::class.java)
                .map { "${it.title}|${it.bucket}|${it.amountInr.toLong()}".lowercase() }
                .toMutableSet()

            for (e in snapshot.expenses) {
                val safeTitle = e.title.trim().take(120)
                if (safeTitle.isEmpty()) continue
                val key = "$safeTitle|${e.bucket}|${e.amountInr.toLong()}".lowercase()
                if (key in existingExpenses) continue
                val ref = userDoc(uid).collection("expenses").document()
                docPath = ref.path
                val safeBucket = ExpenseBucket.fromCode(e.bucket).code
                val payload = mapOf(
                    "userId" to uid,
                    "title" to safeTitle,
                    "bucket" to safeBucket,
                    "amountInr" to e.amountInr.coerceIn(0.0, 100_000_000.0),
                    "note" to e.note?.trim()?.take(240)?.takeIf { it.isNotEmpty() },
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.set(payload).await()
                existingExpenses.add(key)
                importedCount++
            }

            val existingPortfolio = userDoc(uid).collection("portfolio").get().await()
                .toObjects(PortfolioHolding::class.java)
                .map { "${it.symbol}|${it.assetType}|${it.quantity}".lowercase() }
                .toMutableSet()

            for (p in snapshot.portfolio) {
                val safeSym = p.symbol.trim().take(40).ifEmpty { continue }
                val key = "$safeSym|${p.assetType}|${p.quantity}".lowercase()
                if (key in existingPortfolio) continue
                val ref = userDoc(uid).collection("portfolio").document()
                docPath = ref.path
                val payload = mapOf(
                    "userId" to uid,
                    "symbol" to safeSym,
                    "name" to p.name.trim().take(120).ifEmpty { safeSym },
                    "assetType" to p.assetType.takeIf { it in setOf("STOCK", "MUTUAL_FUND", "ETF", "GOLD", "FD", "CRYPTO") }.orEmpty().ifEmpty { "STOCK" },
                    "quantity" to p.quantity.coerceIn(0.0001, 100_000_000.0),
                    "avgBuyPrice" to p.avgBuyPrice.coerceIn(0.0, 1_000_000_000.0),
                    "currency" to p.currency.trim().uppercase().take(3).ifEmpty { "INR" },
                    "currentPrice" to p.currentPrice.coerceIn(0.0, 1_000_000_000.0),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
                existingPortfolio.add(key)
                importedCount++
            }

            val existingAlerts = userDoc(uid).collection("price_alerts").get().await()
                .toObjects(PriceAlertItem::class.java)
                .map { "${it.symbol}|${it.condition}|${it.targetPrice}".lowercase() }
                .toMutableSet()

            for (a in snapshot.priceAlerts) {
                val safeSym = a.symbol.trim().take(40).ifEmpty { continue }
                val key = "$safeSym|${a.condition}|${a.targetPrice}".lowercase()
                if (key in existingAlerts) continue
                val ref = userDoc(uid).collection("price_alerts").document()
                docPath = ref.path
                val payload = mapOf(
                    "userId" to uid,
                    "symbol" to safeSym,
                    "label" to a.label.trim().take(120).ifEmpty { safeSym },
                    "assetType" to a.assetType.takeIf { it in setOf("INDEX", "STOCK", "GOLD", "SILVER", "FX", "CRYPTO") }.orEmpty().ifEmpty { "INDEX" },
                    "condition" to if (a.condition == "BELOW") "BELOW" else "ABOVE",
                    "targetPrice" to a.targetPrice.coerceIn(0.0001, 1_000_000_000.0),
                    "currency" to a.currency.trim().uppercase().take(3).ifEmpty { "INR" },
                    "isActive" to a.isActive,
                    "lastTriggeredAtMs" to a.lastTriggeredAtMs.coerceAtLeast(0L),
                    "createdAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
                existingAlerts.add(key)
                importedCount++
            }

            val existingNw = userDoc(uid).collection("net_worth").get().await()
                .toObjects(NetWorthEntry::class.java)
                .map { "${it.title}|${it.kind}|${it.category}".lowercase() }
                .toMutableSet()

            for (n in snapshot.netWorth) {
                val safeTitle = n.title.trim().take(120).ifEmpty { continue }
                val key = "$safeTitle|${n.kind}|${n.category}".lowercase()
                if (key in existingNw) continue
                val ref = userDoc(uid).collection("net_worth").document()
                docPath = ref.path
                val payload = mapOf(
                    "userId" to uid,
                    "title" to safeTitle,
                    "kind" to if (n.kind == "LIABILITY") "LIABILITY" else "ASSET",
                    "category" to n.category.trim().take(60).ifEmpty { "Cash & Bank" },
                    "amount" to n.amount.coerceIn(0.0, 10_000_000_000.0),
                    "currency" to n.currency.trim().uppercase().take(3).ifEmpty { "INR" },
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
                existingNw.add(key)
                importedCount++
            }

            Result.success(importedCount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    // ---- Finance Department Trackers (Portfolio, Price Alerts, Net Worth) ----

    fun observePortfolio(): Flow<List<PortfolioHolding>> = flow {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
        if (uid == null) { emit(emptyList()); return@flow }
        val path = "users/$uid/portfolio"
        emitAll(
            userDoc(uid).collection("portfolio")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { it.toObjects(PortfolioHolding::class.java, ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> logFlowError(error, uid, OperationType.LIST, path) }
        )
    }

    suspend fun upsertPortfolioHolding(holding: PortfolioHolding): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/portfolio"
        return try {
            val uid = requireUserId()
            val ref = if (holding.id.isNotBlank()) userDoc(uid).collection("portfolio").document(holding.id)
            else userDoc(uid).collection("portfolio").document()
            docPath = ref.path
            val safeSym = holding.symbol.trim().take(40).ifEmpty { "HOLDING" }
            val payload = mapOf(
                "userId" to uid,
                "symbol" to safeSym,
                "name" to holding.name.trim().take(120).ifEmpty { safeSym },
                "assetType" to holding.assetType.takeIf { it in setOf("STOCK", "MUTUAL_FUND", "ETF", "GOLD", "FD", "CRYPTO") }.orEmpty().ifEmpty { "STOCK" },
                "quantity" to holding.quantity.coerceIn(0.0001, 100_000_000.0),
                "avgBuyPrice" to holding.avgBuyPrice.coerceIn(0.0, 1_000_000_000.0),
                "currency" to holding.currency.trim().uppercase().take(3).ifEmpty { "INR" },
                "currentPrice" to holding.currentPrice.coerceIn(0.0, 1_000_000_000.0),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deletePortfolioHolding(holdingId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/portfolio/$holdingId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("portfolio").document(holdingId)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observePriceAlerts(): Flow<List<PriceAlertItem>> = flow {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
        if (uid == null) { emit(emptyList()); return@flow }
        val path = "users/$uid/price_alerts"
        emitAll(
            userDoc(uid).collection("price_alerts")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { it.toObjects(PriceAlertItem::class.java, ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> logFlowError(error, uid, OperationType.LIST, path) }
        )
    }

    suspend fun upsertPriceAlert(alert: PriceAlertItem): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/price_alerts"
        return try {
            val uid = requireUserId()
            val ref = if (alert.id.isNotBlank()) userDoc(uid).collection("price_alerts").document(alert.id)
            else userDoc(uid).collection("price_alerts").document()
            docPath = ref.path
            val safeSym = alert.symbol.trim().take(40).ifEmpty { "ALERT" }
            val payload = mapOf(
                "userId" to uid,
                "symbol" to safeSym,
                "label" to alert.label.trim().take(120).ifEmpty { safeSym },
                "assetType" to alert.assetType.takeIf { it in setOf("INDEX", "STOCK", "GOLD", "SILVER", "FX", "CRYPTO") }.orEmpty().ifEmpty { "INDEX" },
                "condition" to if (alert.condition == "BELOW") "BELOW" else "ABOVE",
                "targetPrice" to alert.targetPrice.coerceIn(0.0001, 1_000_000_000.0),
                "currency" to alert.currency.trim().uppercase().take(3).ifEmpty { "INR" },
                "isActive" to alert.isActive,
                "lastTriggeredAtMs" to alert.lastTriggeredAtMs.coerceAtLeast(0L),
                "createdAt" to (alert.createdAt ?: FieldValue.serverTimestamp())
            )
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deletePriceAlert(alertId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/price_alerts/$alertId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("price_alerts").document(alertId)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeNetWorth(): Flow<List<NetWorthEntry>> = flow {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
        if (uid == null) { emit(emptyList()); return@flow }
        val path = "users/$uid/net_worth"
        emitAll(
            userDoc(uid).collection("net_worth")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { it.toObjects(NetWorthEntry::class.java, ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> logFlowError(error, uid, OperationType.LIST, path) }
        )
    }

    suspend fun upsertNetWorthEntry(entry: NetWorthEntry): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/net_worth"
        return try {
            val uid = requireUserId()
            val ref = if (entry.id.isNotBlank()) userDoc(uid).collection("net_worth").document(entry.id)
            else userDoc(uid).collection("net_worth").document()
            docPath = ref.path
            val safeTitle = entry.title.trim().take(120).ifEmpty { "Entry" }
            val payload = mapOf(
                "userId" to uid,
                "title" to safeTitle,
                "kind" to if (entry.kind == "LIABILITY") "LIABILITY" else "ASSET",
                "category" to entry.category.trim().take(60).ifEmpty { "Cash & Bank" },
                "amount" to entry.amount.coerceIn(0.0, 10_000_000_000.0),
                "currency" to entry.currency.trim().uppercase().take(3).ifEmpty { "INR" },
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteNetWorthEntry(entryId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/net_worth/$entryId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("net_worth").document(entryId)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    /**
     * Permanently deletes all user-owned Firestore documents across every subcollection.
     * Call before deleting the Firebase Auth account (per Google Play Account Deletion policy).
     */
    suspend fun deleteAllUserData(): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val collections = listOf("saved", "history", "favorites", "expenses", "portfolio", "price_alerts", "net_worth", "profile")
            for (colName in collections) {
                docPath = "users/$uid/$colName"
                val snap = userDoc(uid).collection(colName).get().await()
                val chunks = snap.documents.chunked(400)
                for (chunk in chunks) {
                    val batch = db.batch()
                    chunk.forEach { batch.delete(it.reference) }
                    batch.commit().await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    private suspend fun logFlowError(
        error: Throwable,
        uid: String,
        operationType: OperationType,
        path: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
        throw error
    }
}
