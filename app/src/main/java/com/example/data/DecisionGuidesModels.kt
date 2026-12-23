package com.example.data

data class OfficialLink(
    val name: String,
    val subtitle: String,
    val url: String,
    val isApp: Boolean = false
)

data class GuideTopic(
    val id: String,
    val categoryId: String,
    val title: String,
    val summary: String,
    val badge: String,
    val keyFacts: List<Pair<String, String>>,
    val highlights: List<String>,
    val checklist: List<String>,
    val officialLinks: List<OfficialLink> = emptyList(),
    val linkedCalculatorId: String? = null,
    val linkedComparisonId: String? = null,
    val isDemoBenchmark: Boolean = false
)
