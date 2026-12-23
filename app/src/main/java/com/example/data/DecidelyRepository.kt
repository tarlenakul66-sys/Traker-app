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
        themeMode: ThemeMode? = null,
        monthlyBudgetInr: Double? = null,
        defaultPriority: PriorityFocus? = null
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/profile/main"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("profile").document("main")
            docPath = ref.path
            val snap = ref.get().await()
            if (!snap.exists()) {
                val currentUser = auth.currentUser
                val safeName = (currentUser?.displayName?.trim().takeUnless { it.isNullOrBlank() } ?: "DECIDELY User")
                    .take(100)
                val safeEmail = (currentUser?.email ?: "").take(200)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "language" to (language?.code ?: AppLanguage.EN.code),
                    "themeMode" to (themeMode?.code ?: ThemeMode.SYSTEM.code),
                    "monthlyBudgetInr" to (monthlyBudgetInr?.coerceIn(0.0, 100_000_000.0) ?: 50000.0),
                    "defaultPriority" to (defaultPriority?.code ?: PriorityFocus.BALANCED.code),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                language?.let { updates["language"] = it.code }
                themeMode?.let { updates["themeMode"] = it.code }
                monthlyBudgetInr?.let { updates["monthlyBudgetInr"] = it.coerceIn(0.0, 100_000_000.0) }
                defaultPriority?.let { updates["defaultPriority"] = it.code }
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
