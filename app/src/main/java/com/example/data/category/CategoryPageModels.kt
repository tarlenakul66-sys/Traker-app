package com.example.data.category

enum class WebsiteType(val label: String) {
    OFFICIAL("Official"),
    MARKETPLACE("Marketplace"),
    COMPARISON("Comparison Platform"),
    INDEPENDENT_GUIDE("Independent Guide")
}

data class TopicFaq(
    val question: String,
    val answer: String
)

data class TopicEducationSection(
    val introduction: String,
    val whatItMeansAndHowItWorks: String,
    val whyItMatters: String,
    val keyTerms: List<Pair<String, String>>,
    val classifications: List<String>,
    val howToChoose: String,
    val decisionFactors: List<String>,
    val costConsiderations: String,
    val shortVsLongTerm: String,
    val realLifeExamples: List<String>,
    val commonMistakes: List<String>,
    val faqs: List<TopicFaq>
)

data class OptionTypeCard(
    val name: String,
    val whatItIs: String,
    val howItWorks: String,
    val benefits: List<String>,
    val limitations: List<String>,
    val suitableFor: String
)

data class ComparisonTableBlock(
    val title: String,
    val headers: List<String>,
    val rows: List<List<String>>,
    val simpleExplanation: String,
    val isEstimatedDemo: Boolean = false
)

data class ProsConsEntry(
    val optionName: String,
    val advantages: List<String>,
    val disadvantages: List<String>,
    val whoBenefits: String,
    val whoShouldAvoid: String
)

data class ImportantThingsToKnow(
    val hiddenCosts: List<String>,
    val maintenanceCosts: List<String>,
    val warrantyInfo: List<String>,
    val safetyConsiderations: List<String>,
    val purchasingMistakes: List<String>,
    val importantDocuments: List<String>,
    val financialRisks: List<String>,
    val longTermExpenses: List<String>,
    val preDecisionChecks: List<String>
)

data class DecisionStep(
    val stepNumber: Int,
    val title: String,
    val guidance: String
)

data class RecommendedWebsite(
    val name: String,
    val monogram: String,
    val domain: String,
    val type: WebsiteType,
    val description: String,
    val whatYouCanDo: String,
    val whyWeRecommend: String,
    val url: String
)

data class CategoryPageContent(
    val categoryId: String,
    val heroSubtitle: String,
    val dataLabel: String,
    val lastUpdated: String,
    val sourceReferences: List<String>,
    // Section 1: Complete Topic Information
    val education: TopicEducationSection,
    // Section 2: Types and Available Options
    val optionTypes: List<OptionTypeCard>,
    // Section 3: Difference and Comparison
    val comparisons: List<ComparisonTableBlock>,
    // Section 4: Advantages and Disadvantages
    val prosCons: List<ProsConsEntry>,
    // Section 5: Important Things to Know
    val importantToKnow: ImportantThingsToKnow,
    // Section 6: How to Make the Right Decision
    val decisionSteps: List<DecisionStep>,
    // Section 7: Calculators and Interactive Tools
    val calculatorIds: List<String>,
    val linkedComparisonIds: List<String>,
    // Section 8: Top 5 Recommended Websites (Strictly AFTER Sections 1–7)
    val topWebsites: List<RecommendedWebsite>,
    val websiteDisclaimer: String,
    // Section 9: Category-Specific AI Chat Assistant
    val aiTitle: String,
    val aiScopeSummary: String,
    val aiGroundFacts: String,
    val aiStarterPrompts: List<String>
)
