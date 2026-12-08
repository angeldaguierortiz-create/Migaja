package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.CashEntryEntity
import com.example.data.local.CashEntryType
import com.example.data.local.HouseholdUnit
import com.example.data.local.IngredientEntity
import com.example.data.local.IngredientKind
import com.example.data.local.InventoryMovementEntity
import com.example.data.local.MigajaDatabase
import com.example.data.local.MovementType
import com.example.data.local.RecipeEntity
import com.example.data.local.RecipeIngredientEntity
import com.example.data.local.RecipeWithIngredients
import com.example.data.preferences.AppPreferencesState
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.remote.BcvRateClient
import com.example.data.remote.BcvSyncResult
import com.example.domain.RecipeCostCalculator
import com.example.domain.UnitConverter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlin.math.max

data class RecipeIngredientDraft(
    val ingredientId: Long,
    val inputQuantity: Double,
    val inputUnit: HouseholdUnit
)

class MigajaRepository(
    private val db: MigajaDatabase,
    private val prefs: UserPreferencesRepository
) {
    private val dao = db.migajaDao()

    val preferences: Flow<AppPreferencesState> = prefs.preferencesFlow
    val ingredients: Flow<List<IngredientEntity>> = dao.observeIngredients()
    val recipes: Flow<List<RecipeWithIngredients>> = dao.observeRecipesWithIngredients()
    val movements: Flow<List<InventoryMovementEntity>> = dao.observeInventoryMovements()
    val cashEntries: Flow<List<CashEntryEntity>> = dao.observeCashEntries()

    fun observeRecipe(recipeId: Long): Flow<RecipeWithIngredients?> = dao.observeRecipeById(recipeId)

    suspend fun ensureSeeded() {
        val currentPrefs = prefs.preferencesFlow.first()
        if (currentPrefs.hasSeededInitialData) return
        if (dao.countRecipes() > 0 || dao.countIngredients() > 0) {
            prefs.markSeeded()
            return
        }

        val now = System.currentTimeMillis()
        db.withTransaction {
            val harinaId = dao.insertIngredient(
                IngredientEntity(
                    name = "Harina todo uso",
                    kind = IngredientKind.SOLID_G,
                    currentStockBase = 1000.0,
                    minStockBase = 300.0,
                    capacityBase = 1500.0,
                    costPerBaseUnitUsd = 0.0018, // $1.80 / kg
                    gramsPerCup = 125.0,
                    updatedAt = now
                )
            )
            val mantequillaId = dao.insertIngredient(
                IngredientEntity(
                    name = "Mantequilla",
                    kind = IngredientKind.SOLID_G,
                    currentStockBase = 500.0,
                    minStockBase = 150.0,
                    capacityBase = 1000.0,
                    costPerBaseUnitUsd = 0.0085, // $4.25 / 500g
                    gramsPerCup = 225.0,
                    updatedAt = now
                )
            )
            val azucarId = dao.insertIngredient(
                IngredientEntity(
                    name = "Azúcar",
                    kind = IngredientKind.SOLID_G,
                    currentStockBase = 1000.0,
                    minStockBase = 250.0,
                    capacityBase = 1500.0,
                    costPerBaseUnitUsd = 0.0016, // $1.60 / kg
                    gramsPerCup = 200.0,
                    updatedAt = now
                )
            )
            val chispasId = dao.insertIngredient(
                IngredientEntity(
                    name = "Chispas de chocolate",
                    kind = IngredientKind.SOLID_G,
                    currentStockBase = 400.0,
                    minStockBase = 150.0,
                    capacityBase = 800.0,
                    costPerBaseUnitUsd = 0.012, // $6.00 / 500g
                    gramsPerCup = 170.0,
                    updatedAt = now
                )
            )
            val vainillaId = dao.insertIngredient(
                IngredientEntity(
                    name = "Esencia de vainilla",
                    kind = IngredientKind.LIQUID_ML,
                    currentStockBase = 120.0,
                    minStockBase = 30.0,
                    capacityBase = 250.0,
                    costPerBaseUnitUsd = 0.015, // $3.75 / 250ml
                    gramsPerCup = 240.0,
                    updatedAt = now
                )
            )

            val recipeId = dao.insertRecipe(
                RecipeEntity(
                    name = "Galletas con chispas de chocolate",
                    baseYield = 12,
                    yieldUnitName = "galletas",
                    laborPercent = 30.0,
                    profitMarginPercent = 45.0,
                    createdAt = now
                )
            )

            val recipeItems = listOf(
                RecipeIngredientEntity(
                    recipeId = recipeId,
                    ingredientId = harinaId,
                    inputQuantity = 2.0,
                    inputUnit = HouseholdUnit.CUP,
                    baseQuantity = 250.0
                ),
                RecipeIngredientEntity(
                    recipeId = recipeId,
                    ingredientId = mantequillaId,
                    inputQuantity = 115.0,
                    inputUnit = HouseholdUnit.GRAMS,
                    baseQuantity = 115.0
                ),
                RecipeIngredientEntity(
                    recipeId = recipeId,
                    ingredientId = azucarId,
                    inputQuantity = 0.75,
                    inputUnit = HouseholdUnit.CUP,
                    baseQuantity = 150.0
                ),
                RecipeIngredientEntity(
                    recipeId = recipeId,
                    ingredientId = chispasId,
                    inputQuantity = 1.0,
                    inputUnit = HouseholdUnit.CUP,
                    baseQuantity = 170.0
                ),
                RecipeIngredientEntity(
                    recipeId = recipeId,
                    ingredientId = vainillaId,
                    inputQuantity = 1.0,
                    inputUnit = HouseholdUnit.TEASPOON,
                    baseQuantity = 5.0
                )
            )
            dao.insertRecipeIngredients(recipeItems)
        }
        prefs.markSeeded()
    }

    suspend fun updateBcvRateManual(rate: Double) = prefs.updateBcvRateManual(rate)

    suspend fun syncOfficialBcvRate(force: Boolean = false): BcvSyncResult? {
        val currentPrefs = prefs.preferencesFlow.first()
        if (!force && currentPrefs.isManualRateOverride) {
            return null
        }
        val result = BcvRateClient.fetchOfficialRate()
        if (result is BcvSyncResult.Success) {
            prefs.applyOfficialBcvRate(
                newRate = result.rate,
                sourceDateIso = result.sourceDateIso
            )
        }
        return result
    }

    suspend fun completeOnboarding() = prefs.setOnboardingCompleted()
    suspend fun dismissBackupBanner() = prefs.dismissBackupBanner()

    suspend fun createIngredient(
        name: String,
        kind: IngredientKind,
        initialStockBase: Double,
        minStockBase: Double,
        packagePriceUsd: Double,
        packageQuantityBase: Double,
        recordPurchaseInCash: Boolean = false
    ): Long {
        val safeQty = max(1.0, packageQuantityBase)
        val unitCost = if (packagePriceUsd > 0.0) packagePriceUsd / safeQty else 0.0
        val now = System.currentTimeMillis()
        val rate = prefs.preferencesFlow.first().bcvRate
        val capacity = max(max(initialStockBase, minStockBase * 3.0), safeQty)

        val newId = db.withTransaction {
            val id = dao.insertIngredient(
                IngredientEntity(
                    name = name.trim(),
                    kind = kind,
                    currentStockBase = max(0.0, initialStockBase),
                    minStockBase = max(0.0, minStockBase),
                    capacityBase = capacity,
                    costPerBaseUnitUsd = unitCost,
                    gramsPerCup = UnitConverter.defaultGramsPerCup(name, kind),
                    updatedAt = now
                )
            )
            if (initialStockBase > 0.0) {
                val valueUsd = initialStockBase * unitCost
                dao.insertInventoryMovement(
                    InventoryMovementEntity(
                        ingredientId = id,
                        ingredientNameSnapshot = name.trim(),
                        type = MovementType.PURCHASE,
                        quantityDeltaBase = initialStockBase,
                        unitLabel = kind.baseUnitShort,
                        amountUsd = valueUsd,
                        bcvRateSnapshot = rate,
                        note = "Stock inicial de insumo",
                        timestamp = now
                    )
                )
                if (recordPurchaseInCash && valueUsd > 0.0) {
                    dao.insertCashEntry(
                        CashEntryEntity(
                            type = CashEntryType.INGREDIENT_PURCHASE,
                            title = "Compra: ${name.trim()}",
                            categoryLabel = "Insumos",
                            amountUsd = valueUsd,
                            bcvRateSnapshot = rate,
                            ingredientId = id,
                            timestamp = now
                        )
                    )
                }
            }
            id
        }
        prefs.markUserActivity()
        return newId
    }

    suspend fun restockIngredient(
        ingredientId: Long,
        addedQuantityBase: Double,
        totalPurchaseUsd: Double,
        recordCashExpense: Boolean
    ) {
        if (addedQuantityBase <= 0.0) return
        val now = System.currentTimeMillis()
        val rate = prefs.preferencesFlow.first().bcvRate

        db.withTransaction {
            val current = dao.getIngredientById(ingredientId) ?: return@withTransaction
            val newUnitCost = if (totalPurchaseUsd > 0.0) {
                totalPurchaseUsd / addedQuantityBase
            } else {
                current.costPerBaseUnitUsd
            }
            val newStock = current.currentStockBase + addedQuantityBase
            val updated = current.copy(
                currentStockBase = newStock,
                capacityBase = max(current.capacityBase, newStock),
                previousCostPerBaseUnitUsd = if (totalPurchaseUsd > 0.0) current.costPerBaseUnitUsd else current.previousCostPerBaseUnitUsd,
                costPerBaseUnitUsd = newUnitCost,
                updatedAt = now
            )
            dao.updateIngredient(updated)

            dao.insertInventoryMovement(
                InventoryMovementEntity(
                    ingredientId = current.id,
                    ingredientNameSnapshot = current.name,
                    type = MovementType.PURCHASE,
                    quantityDeltaBase = addedQuantityBase,
                    unitLabel = current.kind.baseUnitShort,
                    amountUsd = totalPurchaseUsd,
                    bcvRateSnapshot = rate,
                    note = "Reposición de almacén",
                    timestamp = now
                )
            )

            if (recordCashExpense && totalPurchaseUsd > 0.0) {
                dao.insertCashEntry(
                    CashEntryEntity(
                        type = CashEntryType.INGREDIENT_PURCHASE,
                        title = "Compra: ${current.name}",
                        categoryLabel = "Insumos",
                        amountUsd = totalPurchaseUsd,
                        bcvRateSnapshot = rate,
                        ingredientId = current.id,
                        timestamp = now
                    )
                )
            }
        }
        prefs.markUserActivity()
    }

    suspend fun adjustIngredientStock(
        ingredientId: Long,
        newStockBase: Double,
        note: String
    ) {
        val now = System.currentTimeMillis()
        val rate = prefs.preferencesFlow.first().bcvRate
        val safeStock = max(0.0, newStockBase)

        db.withTransaction {
            val current = dao.getIngredientById(ingredientId) ?: return@withTransaction
            val delta = safeStock - current.currentStockBase
            dao.updateIngredient(
                current.copy(
                    currentStockBase = safeStock,
                    capacityBase = max(current.capacityBase, safeStock),
                    updatedAt = now
                )
            )
            dao.insertInventoryMovement(
                InventoryMovementEntity(
                    ingredientId = current.id,
                    ingredientNameSnapshot = current.name,
                    type = MovementType.ADJUSTMENT,
                    quantityDeltaBase = delta,
                    unitLabel = current.kind.baseUnitShort,
                    amountUsd = kotlin.math.abs(delta) * current.costPerBaseUnitUsd,
                    bcvRateSnapshot = rate,
                    note = note.ifBlank { "Ajuste manual de stock" },
                    timestamp = now
                )
            )
        }
        prefs.markUserActivity()
    }

    suspend fun saveRecipe(
        recipeId: Long?,
        name: String,
        baseYield: Int,
        yieldUnitName: String,
        laborPercent: Double,
        profitMarginPercent: Double,
        drafts: List<RecipeIngredientDraft>
    ): Long {
        val now = System.currentTimeMillis()
        val savedId = db.withTransaction {
            val resolvedId = if (recipeId == null || recipeId == 0L) {
                dao.insertRecipe(
                    RecipeEntity(
                        name = name.trim(),
                        baseYield = max(1, baseYield),
                        yieldUnitName = yieldUnitName.trim().ifBlank { "unidades" },
                        laborPercent = max(0.0, laborPercent),
                        profitMarginPercent = max(0.0, profitMarginPercent),
                        createdAt = now
                    )
                )
            } else {
                val existing = dao.getRecipeWithIngredients(recipeId)?.recipe
                dao.updateRecipe(
                    RecipeEntity(
                        id = recipeId,
                        name = name.trim(),
                        baseYield = max(1, baseYield),
                        yieldUnitName = yieldUnitName.trim().ifBlank { "unidades" },
                        laborPercent = max(0.0, laborPercent),
                        profitMarginPercent = max(0.0, profitMarginPercent),
                        customSellingPriceUsd = existing?.customSellingPriceUsd,
                        createdAt = existing?.createdAt ?: now,
                        lastBakedAt = existing?.lastBakedAt
                    )
                )
                dao.deleteRecipeIngredientsForRecipe(recipeId)
                recipeId
            }

            val entities = drafts.mapNotNull { draft ->
                val ing = dao.getIngredientById(draft.ingredientId) ?: return@mapNotNull null
                val baseQty = UnitConverter.convertToBase(draft.inputQuantity, draft.inputUnit, ing)
                RecipeIngredientEntity(
                    recipeId = resolvedId,
                    ingredientId = ing.id,
                    inputQuantity = draft.inputQuantity,
                    inputUnit = draft.inputUnit,
                    baseQuantity = baseQty
                )
            }
            dao.insertRecipeIngredients(entities)
            resolvedId
        }
        prefs.markUserActivity()
        return savedId
    }

    suspend fun updateRecipePricingPercentages(
        recipeId: Long,
        laborPercent: Double,
        profitMarginPercent: Double
    ) {
        val existing = dao.getRecipeWithIngredients(recipeId)?.recipe ?: return
        dao.updateRecipe(
            existing.copy(
                laborPercent = max(0.0, laborPercent),
                profitMarginPercent = max(0.0, profitMarginPercent)
            )
        )
    }

    suspend fun bakeBatch(
        recipeId: Long,
        targetUnits: Int,
        laborPercentOverride: Double? = null
    ) {
        val now = System.currentTimeMillis()
        val rate = prefs.preferencesFlow.first().bcvRate

        db.withTransaction {
            val fullRecipe = dao.getRecipeWithIngredients(recipeId) ?: return@withTransaction
            val breakdown = RecipeCostCalculator.calculate(
                recipeWithIngredients = fullRecipe,
                targetUnits = targetUnits,
                overrideLaborPercent = laborPercentOverride
            )

            breakdown.lines.forEach { line ->
                val ing = dao.getIngredientById(line.ingredient.id) ?: return@forEach
                val deducted = kotlin.math.min(ing.currentStockBase, line.requiredBaseQuantity)
                val remaining = max(0.0, ing.currentStockBase - line.requiredBaseQuantity)
                dao.updateIngredient(
                    ing.copy(
                        currentStockBase = remaining,
                        updatedAt = now
                    )
                )
                dao.insertInventoryMovement(
                    InventoryMovementEntity(
                        ingredientId = ing.id,
                        ingredientNameSnapshot = ing.name,
                        recipeId = fullRecipe.recipe.id,
                        recipeNameSnapshot = fullRecipe.recipe.name,
                        type = MovementType.BAKE,
                        quantityDeltaBase = -deducted,
                        unitLabel = ing.kind.baseUnitShort,
                        amountUsd = line.lineCostUsd,
                        bcvRateSnapshot = rate,
                        note = "Horneado: ${breakdown.targetUnits} ${breakdown.yieldUnitName}",
                        timestamp = now
                    )
                )
            }

            if (breakdown.laborCostUsd > 0.0) {
                dao.insertCashEntry(
                    CashEntryEntity(
                        type = CashEntryType.LABOR_ACCRUAL,
                        title = "Mano de obra: ${fullRecipe.recipe.name}",
                        categoryLabel = "Mano de obra (${breakdown.targetUnits} ${breakdown.yieldUnitName})",
                        amountUsd = breakdown.laborCostUsd,
                        bcvRateSnapshot = rate,
                        recipeId = fullRecipe.recipe.id,
                        recipeNameSnapshot = fullRecipe.recipe.name,
                        timestamp = now
                    )
                )
            }

            dao.updateRecipe(fullRecipe.recipe.copy(lastBakedAt = now))
        }
        prefs.markUserActivity()
    }

    suspend fun recordCashEntry(
        type: CashEntryType,
        title: String,
        categoryLabel: String,
        amountUsd: Double,
        recipeId: Long? = null,
        recipeNameSnapshot: String? = null
    ) {
        if (amountUsd <= 0.0) return
        val now = System.currentTimeMillis()
        val rate = prefs.preferencesFlow.first().bcvRate
        dao.insertCashEntry(
            CashEntryEntity(
                type = type,
                title = title.trim(),
                categoryLabel = categoryLabel.trim(),
                amountUsd = amountUsd,
                bcvRateSnapshot = rate,
                recipeId = recipeId,
                recipeNameSnapshot = recipeNameSnapshot,
                timestamp = now
            )
        )
        prefs.markUserActivity()
    }

    suspend fun deleteCashEntry(id: Long) = dao.deleteCashEntry(id)

    suspend fun buildShareableBackupSummary(): String {
        val allIngredients = ingredients.first()
        val allRecipes = recipes.first()
        val allCash = cashEntries.first()
        val rate = preferences.first().bcvRate

        return buildString {
            appendLine("=== RESPALDO MIGAJA (Desserts Factory) ===")
            appendLine("Tasa BCV actual: Bs. $rate")
            appendLine()
            appendLine("RECETAS (${allRecipes.size}):")
            allRecipes.forEach { r ->
                val bd = RecipeCostCalculator.calculate(r)
                appendLine("- ${r.recipe.name} (${r.recipe.baseYield} ${r.recipe.yieldUnitName}) | Costo: $${"%.2f".format(bd.totalProductionCostUsd)} | Sugerido: $${"%.2f".format(bd.suggestedBatchPriceUsd)}")
            }
            appendLine()
            appendLine("ALMACÉN (${allIngredients.size} insumos):")
            allIngredients.forEach { i ->
                appendLine("- ${i.name}: ${UnitConverter.formatBaseQuantity(i.currentStockBase, i.kind)}")
            }
            appendLine()
            appendLine("MOVIMIENTOS DE CAJA (${allCash.size}):")
            allCash.take(20).forEach { c ->
                appendLine("- [${c.type.labelEs}] ${c.title}: $${"%.2f".format(c.amountUsd)} (BCV ${c.bcvRateSnapshot})")
            }
        }
    }
}
