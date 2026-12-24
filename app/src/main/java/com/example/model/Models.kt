package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AppLanguage(val code: String, val shortLabel: String, val displayName: String) {
    EN("EN", "EN", "English"),
    HI("HI", "हि", "हिन्दी"),
    MR("MR", "म", "मराठी");

    companion object {
        fun fromCode(raw: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: EN
    }
}

enum class ThemeMode(val code: String) {
    SYSTEM("SYSTEM"),
    LIGHT("LIGHT"),
    DARK("DARK");

    companion object {
        fun fromCode(raw: String?): ThemeMode =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: SYSTEM
    }
}

enum class PriorityFocus(val code: String) {
    BALANCED("BALANCED"),
    VALUE("VALUE"),
    PERFORMANCE("PERFORMANCE"),
    RUNNING_COST("RUNNING_COST");

    companion object {
        fun fromCode(raw: String?): PriorityFocus =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: BALANCED
    }
}

enum class DataSourceType(val badge: String) {
    DEMO_BENCHMARK("DEMO DATA"),
    USER_VERIFIED("USER VERIFIED"),
    OFFICIAL_SPEC("OFFICIAL SPEC"),
    API_READY("API READY")
}

data class DataSourceMeta(
    val type: DataSourceType,
    val sourceLabel: String,
    val referenceUrl: String,
    val lastUpdated: String
)

enum class ExpenseBucket(val code: String) {
    NEEDS("NEEDS"),
    WANTS("WANTS"),
    SAVINGS("SAVINGS");

    companion object {
        fun fromCode(raw: String?): ExpenseBucket =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: NEEDS
    }
}

enum class HistoryEntryType(val code: String) {
    COMPARISON("COMPARISON"),
    CALCULATOR("CALCULATOR"),
    AI_DECISION("AI_DECISION");

    companion object {
        fun fromCode(raw: String?): HistoryEntryType =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: COMPARISON
    }
}

// Firestore Cloud Models (no-arg defaults, @Keep, @IgnoreExtraProperties, @DocumentId)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val language: String = AppLanguage.EN.code,
    val themeMode: String = ThemeMode.SYSTEM.code,
    val monthlyBudgetInr: Double = 50000.0,
    val defaultPriority: String = PriorityFocus.BALANCED.code,
    val countryCode: String = "IN",
    val currencyCode: String = "INR",
    val onboardingCompleted: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedComparison(
    @DocumentId val id: String = "",
    val userId: String = "",
    val templateId: String = "",
    val title: String = "",
    val categoryId: String = "",
    val winnerName: String = "",
    val winnerScore: Double = 0.0,
    val optionNames: List<String> = emptyList(),
    val weightsSummary: String = "",
    val notes: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DecisionHistoryEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val entryType: String = HistoryEntryType.COMPARISON.code,
    val title: String = "",
    val summary: String = "",
    val categoryId: String = "",
    val detailKey: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FavoriteOption(
    @DocumentId val id: String = "",
    val userId: String = "",
    val optionKey: String = "",
    val name: String = "",
    val categoryId: String = "",
    val priceInr: Double = 0.0,
    val sourceLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BudgetExpense(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val bucket: String = ExpenseBucket.NEEDS.code,
    val amountInr: Double = 0.0,
    val note: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

// Domain Catalog Models

data class DecisionCategory(
    val id: String,
    val titleEn: String,
    val titleHi: String,
    val titleMr: String,
    val subtopics: List<String>,
    val defaultCalculatorId: String,
    val samplePrompt: String
) {
    fun titleFor(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> titleEn
        AppLanguage.HI -> titleHi
        AppLanguage.MR -> titleMr
    }
}

data class ComparisonOption(
    val id: String,
    val name: String,
    val subtitle: String,
    val priceInr: Double,
    val annualRunningCostInr: Double,
    val annualMaintenanceInr: Double,
    val warrantyYears: Double,
    val qualityScore: Double,      // 0..10
    val performanceScore: Double,  // 0..10
    val keySpecs: List<Pair<String, String>>,
    val pros: List<String>,
    val cons: List<String>,
    val sourceMeta: DataSourceMeta
)

data class ComparisonTemplate(
    val id: String,
    val categoryId: String,
    val title: String,
    val subtitle: String,
    val popular: Boolean = false,
    val trending: Boolean = false,
    val horizonYears: Int = 5,
    val options: List<ComparisonOption>
)

data class PriorityWeights(
    val price: Float = 0.28f,
    val quality: Float = 0.18f,
    val performance: Float = 0.18f,
    val maintenance: Float = 0.12f,
    val warranty: Float = 0.08f,
    val runningCost: Float = 0.16f
) {
    fun normalized(): PriorityWeights {
        val sum = (price + quality + performance + maintenance + warranty + runningCost).coerceAtLeast(0.01f)
        return PriorityWeights(
            price = price / sum,
            quality = quality / sum,
            performance = performance / sum,
            maintenance = maintenance / sum,
            warranty = warranty / sum,
            runningCost = runningCost / sum
        )
    }

    companion object {
        fun forFocus(focus: PriorityFocus): PriorityWeights = when (focus) {
            PriorityFocus.BALANCED -> PriorityWeights(0.25f, 0.18f, 0.18f, 0.13f, 0.10f, 0.16f)
            PriorityFocus.VALUE -> PriorityWeights(0.38f, 0.16f, 0.12f, 0.12f, 0.08f, 0.14f)
            PriorityFocus.PERFORMANCE -> PriorityWeights(0.12f, 0.22f, 0.40f, 0.08f, 0.08f, 0.10f)
            PriorityFocus.RUNNING_COST -> PriorityWeights(0.16f, 0.14f, 0.12f, 0.18f, 0.10f, 0.30f)
        }
    }
}

data class ScoredOption(
    val option: ComparisonOption,
    val totalScore: Double,        // 0..100
    val fiveYearTcoInr: Double,
    val subScores: Map<String, Double>
)

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val isError: Boolean = false,
    val timestampLabel: String = ""
)

sealed interface CloudUiState<out T> {
    data object Loading : CloudUiState<Nothing>
    data class Success<T>(val data: T) : CloudUiState<T>
    data class Error(val message: String) : CloudUiState<Nothing>
}
