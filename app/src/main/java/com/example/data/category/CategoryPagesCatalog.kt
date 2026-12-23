package com.example.data.category

object CategoryPagesCatalog {
    val all: List<CategoryPageContent> = listOf(
        CategoryPagesA.products,
        CategoryPagesA.money,
        CategoryPagesA.vehicles,
        CategoryPagesB.solar,
        CategoryPagesB.home,
        CategoryPagesB.technology,
        CategoryPagesC.lifestyle,
        CategoryPagesC.education,
        CategoryPagesC.business
    )

    fun byId(categoryId: String): CategoryPageContent =
        all.firstOrNull { it.categoryId == categoryId } ?: CategoryPagesA.products

    fun searchMatchingCategoryIds(query: String): List<CategoryPageContent> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return all
        return all.filter { page ->
            page.categoryId.lowercase().contains(q) ||
                page.heroSubtitle.lowercase().contains(q) ||
                page.education.introduction.lowercase().contains(q) ||
                page.education.keyTerms.any { (k, v) -> k.lowercase().contains(q) || v.lowercase().contains(q) } ||
                page.optionTypes.any { it.name.lowercase().contains(q) || it.whatItIs.lowercase().contains(q) } ||
                page.comparisons.any { it.title.lowercase().contains(q) } ||
                page.topWebsites.any { it.name.lowercase().contains(q) || it.domain.lowercase().contains(q) } ||
                page.aiTitle.lowercase().contains(q)
        }
    }
}
