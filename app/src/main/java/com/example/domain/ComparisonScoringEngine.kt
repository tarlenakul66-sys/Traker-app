package com.example.domain

import com.example.model.ComparisonOption
import com.example.model.PriorityWeights
import com.example.model.ScoredOption

object ComparisonScoringEngine {

    /**
     * Scores options from 0..100 transparently based on user-selected priority weights.
     * Lower price, lower running cost, and lower maintenance earn HIGHER normalized scores,
     * so the most expensive product is never automatically declared the winner.
     */
    fun scoreOptions(
        options: List<ComparisonOption>,
        weights: PriorityWeights,
        horizonYears: Int = 5
    ): List<ScoredOption> {
        if (options.isEmpty()) return emptyList()
        val w = weights.normalized()

        val maxPrice = options.maxOf { it.priceInr }.coerceAtLeast(1.0)
        val minPrice = options.minOf { it.priceInr }.coerceAtLeast(0.0)
        val priceSpan = (maxPrice - minPrice).coerceAtLeast(1.0)

        val maxRun = options.maxOf { it.annualRunningCostInr }.coerceAtLeast(1.0)
        val minRun = options.minOf { it.annualRunningCostInr }.coerceAtLeast(0.0)
        val runSpan = (maxRun - minRun).coerceAtLeast(1.0)

        val maxMaint = options.maxOf { it.annualMaintenanceInr }.coerceAtLeast(1.0)
        val minMaint = options.minOf { it.annualMaintenanceInr }.coerceAtLeast(0.0)
        val maintSpan = (maxMaint - minMaint).coerceAtLeast(1.0)

        val maxWarranty = options.maxOf { it.warrantyYears }.coerceAtLeast(1.0)

        return options.map { opt ->
            val priceNorm = if (maxPrice == minPrice) 80.0 else 40.0 + 60.0 * (1.0 - (opt.priceInr - minPrice) / priceSpan)
            val runNorm = if (maxRun == minRun) 80.0 else 40.0 + 60.0 * (1.0 - (opt.annualRunningCostInr - minRun) / runSpan)
            val maintNorm = if (maxMaint == minMaint) 80.0 else 40.0 + 60.0 * (1.0 - (opt.annualMaintenanceInr - minMaint) / maintSpan)
            val warrantyNorm = (opt.warrantyYears / maxWarranty) * 100.0
            val qualityNorm = (opt.qualityScore.coerceIn(0.0, 10.0)) * 10.0
            val perfNorm = (opt.performanceScore.coerceIn(0.0, 10.0)) * 10.0

            val total = (
                priceNorm * w.price +
                    qualityNorm * w.quality +
                    perfNorm * w.performance +
                    maintNorm * w.maintenance +
                    warrantyNorm * w.warranty +
                    runNorm * w.runningCost
                ).coerceIn(0.0, 100.0)

            val tco = opt.priceInr + (opt.annualRunningCostInr + opt.annualMaintenanceInr) * horizonYears

            ScoredOption(
                option = opt,
                totalScore = total,
                fiveYearTcoInr = tco,
                subScores = mapOf(
                    "Price" to priceNorm,
                    "Quality" to qualityNorm,
                    "Performance" to perfNorm,
                    "Maintenance" to maintNorm,
                    "Warranty" to warrantyNorm,
                    "Running Cost" to runNorm
                )
            )
        }.sortedByDescending { it.totalScore }
    }
}
