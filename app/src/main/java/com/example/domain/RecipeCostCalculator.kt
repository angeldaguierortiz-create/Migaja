package com.example.domain

import com.example.data.local.IngredientEntity
import com.example.data.local.RecipeWithIngredients
import kotlin.math.max

data class ScaledIngredientLine(
    val ingredient: IngredientEntity,
    val inputQuantityScaled: Double,
    val inputUnitLabel: String,
    val requiredBaseQuantity: Double,
    val availableBaseQuantity: Double,
    val missingBaseQuantity: Double,
    val lineCostUsd: Double,
    val hasPriceIncrease: Boolean
)

data class RecipeCostBreakdown(
    val recipeId: Long,
    val recipeName: String,
    val baseYield: Int,
    val targetUnits: Int,
    val scaleFactor: Double,
    val yieldUnitName: String,
    val lines: List<ScaledIngredientLine>,
    val ingredientsCostUsd: Double,
    val laborPercent: Double,
    val laborCostUsd: Double,
    val totalProductionCostUsd: Double,
    val profitMarginPercent: Double,
    val suggestedBatchPriceUsd: Double,
    val suggestedUnitPriceUsd: Double,
    val effectiveBatchPriceUsd: Double,
    val effectiveUnitPriceUsd: Double,
    val estimatedProfitUsd: Double,
    val profitShareOfPricePercent: Double,
    val costPerUnitUsd: Double,
    val missingLines: List<ScaledIngredientLine>,
    val hasLowMarginAlert: Boolean,
    val hasIngredientPriceIncrease: Boolean
)

object RecipeCostCalculator {

    fun calculate(
        recipeWithIngredients: RecipeWithIngredients,
        targetUnits: Int = recipeWithIngredients.recipe.baseYield,
        overrideLaborPercent: Double? = null,
        overrideMarginPercent: Double? = null
    ): RecipeCostBreakdown {
        val recipe = recipeWithIngredients.recipe
        val safeBaseYield = max(1, recipe.baseYield)
        val safeTargetUnits = max(1, targetUnits)
        val scaleFactor = safeTargetUnits.toDouble() / safeBaseYield.toDouble()

        val laborPct = (overrideLaborPercent ?: recipe.laborPercent).coerceAtLeast(0.0)
        val marginPct = (overrideMarginPercent ?: recipe.profitMarginPercent).coerceAtLeast(0.0)

        val lines = recipeWithIngredients.items.map { item ->
            val ing = item.ingredient
            val reqBase = item.recipeIngredient.baseQuantity * scaleFactor
            val avail = max(0.0, ing.currentStockBase)
            val missing = max(0.0, reqBase - avail)
            val lineCost = reqBase * ing.costPerBaseUnitUsd
            val increased = ing.previousCostPerBaseUnitUsd != null &&
                ing.costPerBaseUnitUsd > ing.previousCostPerBaseUnitUsd * 1.01

            ScaledIngredientLine(
                ingredient = ing,
                inputQuantityScaled = item.recipeIngredient.inputQuantity * scaleFactor,
                inputUnitLabel = item.recipeIngredient.inputUnit.shortLabel,
                requiredBaseQuantity = reqBase,
                availableBaseQuantity = avail,
                missingBaseQuantity = missing,
                lineCostUsd = lineCost,
                hasPriceIncrease = increased
            )
        }

        val ingredientsCost = lines.sumOf { it.lineCostUsd }
        val laborCost = ingredientsCost * (laborPct / 100.0)
        val totalProductionCost = ingredientsCost + laborCost
        val suggestedBatchPrice = totalProductionCost * (1.0 + marginPct / 100.0)
        val suggestedUnitPrice = suggestedBatchPrice / safeTargetUnits.toDouble()

        val effectiveBatchPrice = recipe.customSellingPriceUsd?.let { it * scaleFactor } ?: suggestedBatchPrice
        val effectiveUnitPrice = effectiveBatchPrice / safeTargetUnits.toDouble()
        val estimatedProfit = effectiveBatchPrice - totalProductionCost
        val profitSharePercent = if (effectiveBatchPrice > 0.0) {
            (estimatedProfit / effectiveBatchPrice) * 100.0
        } else 0.0

        val costPerUnit = totalProductionCost / safeTargetUnits.toDouble()
        val missingLines = lines.filter { it.missingBaseQuantity > 0.001 }
        val hasPriceIncrease = lines.any { it.hasPriceIncrease }
        val lowMargin = profitSharePercent < 15.0 || hasPriceIncrease

        return RecipeCostBreakdown(
            recipeId = recipe.id,
            recipeName = recipe.name,
            baseYield = safeBaseYield,
            targetUnits = safeTargetUnits,
            scaleFactor = scaleFactor,
            yieldUnitName = recipe.yieldUnitName,
            lines = lines,
            ingredientsCostUsd = ingredientsCost,
            laborPercent = laborPct,
            laborCostUsd = laborCost,
            totalProductionCostUsd = totalProductionCost,
            profitMarginPercent = marginPct,
            suggestedBatchPriceUsd = suggestedBatchPrice,
            suggestedUnitPriceUsd = suggestedUnitPrice,
            effectiveBatchPriceUsd = effectiveBatchPrice,
            effectiveUnitPriceUsd = effectiveUnitPrice,
            estimatedProfitUsd = estimatedProfit,
            profitShareOfPricePercent = profitSharePercent,
            costPerUnitUsd = costPerUnit,
            missingLines = missingLines,
            hasLowMarginAlert = lowMargin,
            hasIngredientPriceIncrease = hasPriceIncrease
        )
    }
}
