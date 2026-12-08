package com.example.domain

import com.example.data.local.HouseholdUnit
import com.example.data.local.IngredientEntity
import com.example.data.local.IngredientKind
import java.util.Locale
import kotlin.math.roundToInt

object UnitConverter {

    fun defaultGramsPerCup(name: String, kind: IngredientKind): Double {
        if (kind == IngredientKind.LIQUID_ML) return 240.0
        if (kind == IngredientKind.UNIT) return 1.0
        val lower = name.lowercase(Locale.getDefault())
        return when {
            lower.contains("harina") || lower.contains("maicena") -> 125.0
            lower.contains("cacao") || lower.contains("cocoa") -> 100.0
            lower.contains("azúcar") || lower.contains("azucar") -> 200.0
            lower.contains("mantequilla") || lower.contains("margarina") -> 225.0
            lower.contains("chispa") || lower.contains("chocolate") -> 170.0
            lower.contains("avena") -> 90.0
            else -> 150.0
        }
    }

    fun convertToBase(
        quantity: Double,
        unit: HouseholdUnit,
        kind: IngredientKind,
        gramsPerCup: Double
    ): Double {
        if (quantity <= 0.0) return 0.0
        return when (kind) {
            IngredientKind.SOLID_G -> when (unit) {
                HouseholdUnit.GRAMS -> quantity
                HouseholdUnit.CUP -> quantity * gramsPerCup
                HouseholdUnit.TABLESPOON -> quantity * (gramsPerCup / 16.0)
                HouseholdUnit.TEASPOON -> quantity * (gramsPerCup / 48.0)
                HouseholdUnit.MILLILITERS -> quantity
                HouseholdUnit.UNIT -> quantity * 50.0
            }
            IngredientKind.LIQUID_ML -> when (unit) {
                HouseholdUnit.MILLILITERS -> quantity
                HouseholdUnit.CUP -> quantity * 240.0
                HouseholdUnit.TABLESPOON -> quantity * 15.0
                HouseholdUnit.TEASPOON -> quantity * 5.0
                HouseholdUnit.GRAMS -> quantity
                HouseholdUnit.UNIT -> quantity * 15.0
            }
            IngredientKind.UNIT -> quantity
        }
    }

    fun convertToBase(
        quantity: Double,
        unit: HouseholdUnit,
        ingredient: IngredientEntity
    ): Double = convertToBase(quantity, unit, ingredient.kind, ingredient.gramsPerCup)

    fun availableUnitsFor(kind: IngredientKind): List<HouseholdUnit> = when (kind) {
        IngredientKind.SOLID_G -> listOf(
            HouseholdUnit.GRAMS,
            HouseholdUnit.CUP,
            HouseholdUnit.TABLESPOON,
            HouseholdUnit.TEASPOON
        )
        IngredientKind.LIQUID_ML -> listOf(
            HouseholdUnit.MILLILITERS,
            HouseholdUnit.CUP,
            HouseholdUnit.TABLESPOON,
            HouseholdUnit.TEASPOON
        )
        IngredientKind.UNIT -> listOf(HouseholdUnit.UNIT)
    }

    fun formatBaseQuantity(qty: Double, kind: IngredientKind): String {
        val clean = if (qty >= 100.0) {
            qty.roundToInt().toString()
        } else {
            val rounded = ((qty * 10.0).roundToInt() / 10.0)
            if (rounded % 1.0 == 0.0) rounded.toInt().toString()
            else String.format(Locale.US, "%.1f", rounded)
        }
        return "$clean ${kind.baseUnitShort}"
    }

    fun formatInputQuantity(qty: Double, unit: HouseholdUnit): String {
        val rounded = ((qty * 100.0).roundToInt() / 100.0)
        val numStr = if (rounded % 1.0 == 0.0) {
            rounded.toInt().toString()
        } else {
            String.format(Locale.US, "%.2f", rounded).trimEnd('0').trimEnd('.')
        }
        return "$numStr ${unit.shortLabel}"
    }
}
