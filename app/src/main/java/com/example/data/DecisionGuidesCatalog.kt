package com.example.data

object DecisionGuidesCatalog {
    val all: List<GuideTopic> = DecisionGuidesPart1.items + DecisionGuidesPart2.items

    fun byCategory(categoryId: String): List<GuideTopic> =
        all.filter { it.categoryId == categoryId }

    fun search(query: String, categoryId: String = "all"): List<GuideTopic> {
        val base = if (categoryId == "all") all else byCategory(categoryId)
        val q = query.trim().lowercase()
        if (q.isEmpty()) return base
        return base.filter { topic ->
            topic.title.lowercase().contains(q) ||
                topic.summary.lowercase().contains(q) ||
                topic.badge.lowercase().contains(q) ||
                topic.highlights.any { it.lowercase().contains(q) } ||
                topic.checklist.any { it.lowercase().contains(q) } ||
                topic.keyFacts.any { (k, v) -> k.lowercase().contains(q) || v.lowercase().contains(q) } ||
                topic.officialLinks.any { it.name.lowercase().contains(q) || it.subtitle.lowercase().contains(q) }
        }
    }
}
