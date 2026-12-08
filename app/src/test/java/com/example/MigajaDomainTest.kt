package com.example

import com.example.data.local.HouseholdUnit
import com.example.data.local.IngredientEntity
import com.example.data.local.IngredientKind
import com.example.data.local.RecipeEntity
import com.example.data.local.RecipeIngredientEntity
import com.example.data.local.RecipeIngredientWithDetails
import com.example.data.local.RecipeWithIngredients
import com.example.domain.CurrencyFormatter
import com.example.domain.RecipeCostCalculator
import com.example.domain.UnitConverter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MigajaDomainTest {

    @Test
    fun unitConverter_convertsSolidsAndLiquidsAccurately() {
        val flour = IngredientEntity(
            id = 1L,
            name = "Harina todo uso",
            kind = IngredientKind.SOLID_G,
            currentStockBase = 1000.0,
            minStockBase = 200.0,
            capacityBase = 1500.0,
            costPerBaseUnitUsd = 0.002,
            gramsPerCup = 125.0
        )
        val vanilla = IngredientEntity(
            id = 2L,
            name = "Esencia de vainilla",
            kind = IngredientKind.LIQUID_ML,
            currentStockBase = 100.0,
            minStockBase = 20.0,
            capacityBase = 200.0,
            costPerBaseUnitUsd = 0.015,
            gramsPerCup = 240.0
        )

        assertEquals(250.0, UnitConverter.convertToBase(2.0, HouseholdUnit.CUP, flour), 0.01)
        assertEquals(15.0, UnitConverter.convertToBase(1.0, HouseholdUnit.TABLESPOON, vanilla), 0.01)
        assertEquals(5.0, UnitConverter.convertToBase(1.0, HouseholdUnit.TEASPOON, vanilla), 0.01)
    }

    @Test
    fun recipeCalculator_scalesAndSeparatesLaborFromProfit() {
        val sugar = IngredientEntity(
            id = 1L,
            name = "Azúcar",
            kind = IngredientKind.SOLID_G,
            currentStockBase = 200.0,
            minStockBase = 100.0,
            capacityBase = 500.0,
            costPerBaseUnitUsd = 0.01, // $1.00 per 100g
            gramsPerCup = 200.0
        )
        val recipe = RecipeEntity(
            id = 10L,
            name = "Galletas",
            baseYield = 10,
            yieldUnitName = "galletas",
            laborPercent = 30.0,
            profitMarginPercent = 50.0
        )
        val full = RecipeWithIngredients(
            recipe = recipe,
            items = listOf(
                RecipeIngredientWithDetails(
                    recipeIngredient = RecipeIngredientEntity(
                        id = 1L,
                        recipeId = 10L,
                        ingredientId = 1L,
                        inputQuantity = 0.75,
                        inputUnit = HouseholdUnit.CUP,
                        baseQuantity = 150.0
                    ),
                    ingredient = sugar
                )
            )
        )

        // Scale x2 -> 20 cookies -> needs 300g sugar (stock is 200g -> missing 100g)
        val bd = RecipeCostCalculator.calculate(full, targetUnits = 20)
        assertEquals(2.0, bd.scaleFactor, 0.001)
        assertEquals(3.0, bd.ingredientsCostUsd, 0.001) // 300g * $0.01
        assertEquals(0.90, bd.laborCostUsd, 0.001) // 30% of $3.00
        assertEquals(3.90, bd.totalProductionCostUsd, 0.001)
        assertEquals(5.85, bd.suggestedBatchPriceUsd, 0.001) // +50% margin
        assertEquals(1, bd.missingLines.size)
        assertEquals(100.0, bd.missingLines.first().missingBaseQuantity, 0.01)
        assertTrue(CurrencyFormatter.formatUsd(bd.suggestedBatchPriceUsd) == "$5.85")
    }

    @Test
    fun bcvRateClient_extractsValidRateWithFallbacks() {
        val primary = com.example.data.remote.DolarApiOficialResponse(
            fuente = "oficial",
            nombre = "Oficial",
            promedio = 54.82,
            fechaActualizacion = "2026-12-08T12:00:00.000Z"
        )
        assertEquals(54.82, com.example.data.remote.BcvRateClient.extractValidRate(primary)!!, 0.001)

        val fallback = com.example.data.remote.DolarApiOficialResponse(
            promedio = 0.0,
            valor = 55.10
        )
        assertEquals(55.10, com.example.data.remote.BcvRateClient.extractValidRate(fallback)!!, 0.001)

        val invalid = com.example.data.remote.DolarApiOficialResponse(promedio = -1.0, valor = 0.0)
        assertEquals(null, com.example.data.remote.BcvRateClient.extractValidRate(invalid))
    }
}
