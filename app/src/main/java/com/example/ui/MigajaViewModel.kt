package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.CashEntryEntity
import com.example.data.local.CashEntryType
import com.example.data.local.IngredientEntity
import com.example.data.local.IngredientKind
import com.example.data.local.InventoryMovementEntity
import com.example.data.local.MigajaDatabase
import com.example.data.local.MovementType
import com.example.data.local.RecipeWithIngredients
import com.example.data.preferences.AppPreferencesState
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.remote.BcvSyncResult
import com.example.data.repository.MigajaRepository
import com.example.data.repository.RecipeIngredientDraft
import com.example.domain.RecipeCostBreakdown
import com.example.domain.RecipeCostCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

enum class MigajaTab(val label: String) {
    HOME("Inicio"),
    RECIPES("Recetas"),
    PANTRY("Almacén"),
    CASH("Caja")
}

sealed interface KitchenAlert {
    val title: String
    val subtitle: String
    val isCritical: Boolean

    data class LowStock(
        val ingredient: IngredientEntity,
        override val title: String,
        override val subtitle: String,
        override val isCritical: Boolean
    ) : KitchenAlert

    data class MarginWarning(
        val recipeId: Long,
        override val title: String,
        override val subtitle: String,
        override val isCritical: Boolean
    ) : KitchenAlert
}

data class TopIngredientMetric(
    val ingredientName: String,
    val totalSpentUsd: Double,
    val isEstimatedFromInventory: Boolean
)

data class PriceIncreaseMetric(
    val ingredientName: String,
    val increasePercent: Double,
    val affectedRecipeName: String?
)

data class BcvSyncUiState(
    val isSyncing: Boolean = false,
    val errorMessage: String? = null
)

data class MigajaUiState(
    val isReady: Boolean = false,
    val prefs: AppPreferencesState = AppPreferencesState(),
    val isSyncingBcv: Boolean = false,
    val bcvSyncError: String? = null,
    val ingredients: List<IngredientEntity> = emptyList(),
    val rawRecipes: List<RecipeWithIngredients> = emptyList(),
    val recipeBreakdowns: List<RecipeCostBreakdown> = emptyList(),
    val movements: List<InventoryMovementEntity> = emptyList(),
    val cashEntries: List<CashEntryEntity> = emptyList(),
    val monthlyProfitUsd: Double = 0.0,
    val monthlyIngredientSpendUsd: Double = 0.0,
    val totalInventoryValueUsd: Double = 0.0,
    val totalSalesUsd: Double = 0.0,
    val totalExpensesUsd: Double = 0.0,
    val totalIngredientCashUsd: Double = 0.0,
    val totalExtraExpensesUsd: Double = 0.0,
    val netCashProfitUsd: Double = 0.0,
    val accumulatedLaborUsd: Double = 0.0,
    val homeAlerts: List<KitchenAlert> = emptyList(),
    val mostProfitableRecipe: RecipeCostBreakdown? = null,
    val topSpentIngredient: TopIngredientMetric? = null,
    val priceIncreaseMetric: PriceIncreaseMetric? = null
)

class MigajaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MigajaRepository(
        db = MigajaDatabase.getInstance(application),
        prefs = UserPreferencesRepository(application)
    )

    private val _isSeeded = MutableStateFlow(false)
    private val _bcvSyncStatus = MutableStateFlow(BcvSyncUiState())

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _isSeeded.value = true
            syncOfficialBcvRate(force = false)
        }
    }

    val uiState: StateFlow<MigajaUiState> = combine(
        _isSeeded,
        repository.preferences,
        _bcvSyncStatus,
        repository.ingredients,
        repository.recipes,
        repository.movements,
        repository.cashEntries
    ) { array ->
        val ready = array[0] as Boolean
        val prefs = array[1] as AppPreferencesState
        val syncStatus = array[2] as BcvSyncUiState
        @Suppress("UNCHECKED_CAST")
        val ingredients = array[3] as List<IngredientEntity>
        @Suppress("UNCHECKED_CAST")
        val recipes = array[4] as List<RecipeWithIngredients>
        @Suppress("UNCHECKED_CAST")
        val movements = array[5] as List<InventoryMovementEntity>
        @Suppress("UNCHECKED_CAST")
        val cashEntries = array[6] as List<CashEntryEntity>

        buildUiState(
            ready = ready,
            prefs = prefs,
            syncStatus = syncStatus,
            ingredients = ingredients,
            recipes = recipes,
            movements = movements,
            cashEntries = cashEntries
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MigajaUiState()
    )

    private fun buildUiState(
        ready: Boolean,
        prefs: AppPreferencesState,
        syncStatus: BcvSyncUiState,
        ingredients: List<IngredientEntity>,
        recipes: List<RecipeWithIngredients>,
        movements: List<InventoryMovementEntity>,
        cashEntries: List<CashEntryEntity>
    ): MigajaUiState {
        val breakdowns = recipes.map { RecipeCostCalculator.calculate(it) }

        val monthStart = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val monthEntries = cashEntries.filter { it.timestamp >= monthStart }
        val monthSales = monthEntries.filter { it.type == CashEntryType.SALE }.sumOf { it.amountUsd }
        val monthIngSpend = monthEntries.filter { it.type == CashEntryType.INGREDIENT_PURCHASE }.sumOf { it.amountUsd }
        val monthExtra = monthEntries.filter { it.type == CashEntryType.EXTRA_EXPENSE }.sumOf { it.amountUsd }
        val monthlyProfit = monthSales - (monthIngSpend + monthExtra)

        val totalInventoryValue = ingredients.sumOf { it.currentStockBase * it.costPerBaseUnitUsd }

        val totalSales = cashEntries.filter { it.type == CashEntryType.SALE }.sumOf { it.amountUsd }
        val totalIngCash = cashEntries.filter { it.type == CashEntryType.INGREDIENT_PURCHASE }.sumOf { it.amountUsd }
        val totalExtra = cashEntries.filter { it.type == CashEntryType.EXTRA_EXPENSE }.sumOf { it.amountUsd }
        val totalExpenses = totalIngCash + totalExtra
        val netCashProfit = totalSales - totalExpenses
        val accumulatedLabor = cashEntries.filter { it.type == CashEntryType.LABOR_ACCRUAL }.sumOf { it.amountUsd }

        val lowStockAlerts = ingredients
            .filter { it.currentStockBase <= it.minStockBase }
            .sortedBy { it.currentStockBase / it.minStockBase.coerceAtLeast(1.0) }
            .map { ing ->
                val isZero = ing.currentStockBase <= 0.001
                KitchenAlert.LowStock(
                    ingredient = ing,
                    title = if (isZero) "Sin stock: ${ing.name}" else "Stock bajo: ${ing.name}",
                    subtitle = "Quedan ${com.example.domain.UnitConverter.formatBaseQuantity(ing.currentStockBase, ing.kind)}",
                    isCritical = isZero
                )
            }

        val marginAlerts = breakdowns
            .filter { it.hasLowMarginAlert }
            .map { bd ->
                KitchenAlert.MarginWarning(
                    recipeId = bd.recipeId,
                    title = "Margen ajustado: ${bd.recipeName}",
                    subtitle = if (bd.hasIngredientPriceIncrease) {
                        "Subió el costo de un insumo"
                    } else {
                        "Margen neto de ${bd.profitShareOfPricePercent.toInt()}%"
                    },
                    isCritical = bd.profitShareOfPricePercent < 12.0
                )
            }

        val combinedAlerts = (lowStockAlerts + marginAlerts).take(2)

        val mostProfitable = breakdowns.maxByOrNull { it.estimatedProfitUsd }

        val purchaseSpendsByIng = movements
            .filter { it.type == MovementType.PURCHASE && it.amountUsd > 0.0 }
            .groupBy { it.ingredientNameSnapshot }
            .mapValues { (_, list) -> list.sumOf { it.amountUsd } }

        val topSpent = if (purchaseSpendsByIng.isNotEmpty()) {
            val best = purchaseSpendsByIng.maxByOrNull { it.value }!!
            TopIngredientMetric(best.key, best.value, isEstimatedFromInventory = false)
        } else {
            ingredients.maxByOrNull { it.currentStockBase * it.costPerBaseUnitUsd }?.let { ing ->
                TopIngredientMetric(
                    ingredientName = ing.name,
                    totalSpentUsd = ing.currentStockBase * ing.costPerBaseUnitUsd,
                    isEstimatedFromInventory = true
                )
            }
        }

        val increasedIng = ingredients
            .filter { it.previousCostPerBaseUnitUsd != null && it.costPerBaseUnitUsd > it.previousCostPerBaseUnitUsd * 1.01 }
            .maxByOrNull {
                val prev = it.previousCostPerBaseUnitUsd ?: 1.0
                (it.costPerBaseUnitUsd - prev) / prev.coerceAtLeast(0.0001)
            }

        val priceIncMetric = increasedIng?.let { ing ->
            val prev = ing.previousCostPerBaseUnitUsd ?: ing.costPerBaseUnitUsd
            val pct = ((ing.costPerBaseUnitUsd - prev) / prev.coerceAtLeast(0.0001)) * 100.0
            val affectedRecipe = recipes.firstOrNull { r ->
                r.items.any { it.ingredient.id == ing.id }
            }?.recipe?.name
            PriceIncreaseMetric(
                ingredientName = ing.name,
                increasePercent = pct,
                affectedRecipeName = affectedRecipe
            )
        }

        return MigajaUiState(
            isReady = ready,
            prefs = prefs,
            isSyncingBcv = syncStatus.isSyncing,
            bcvSyncError = syncStatus.errorMessage,
            ingredients = ingredients,
            rawRecipes = recipes,
            recipeBreakdowns = breakdowns,
            movements = movements,
            cashEntries = cashEntries,
            monthlyProfitUsd = monthlyProfit,
            monthlyIngredientSpendUsd = monthIngSpend,
            totalInventoryValueUsd = totalInventoryValue,
            totalSalesUsd = totalSales,
            totalExpensesUsd = totalExpenses,
            totalIngredientCashUsd = totalIngCash,
            totalExtraExpensesUsd = totalExtra,
            netCashProfitUsd = netCashProfit,
            accumulatedLaborUsd = accumulatedLabor,
            homeAlerts = combinedAlerts,
            mostProfitableRecipe = mostProfitable,
            topSpentIngredient = topSpent,
            priceIncreaseMetric = priceIncMetric
        )
    }

    fun updateBcvRateManual(newRate: Double) {
        viewModelScope.launch {
            _bcvSyncStatus.value = _bcvSyncStatus.value.copy(errorMessage = null)
            repository.updateBcvRateManual(newRate)
        }
    }

    fun syncOfficialBcvRate(
        force: Boolean = true,
        onResult: (BcvSyncResult?) -> Unit = {}
    ) {
        viewModelScope.launch {
            _bcvSyncStatus.value = BcvSyncUiState(isSyncing = true, errorMessage = null)
            val result = repository.syncOfficialBcvRate(force = force)
            _bcvSyncStatus.value = when (result) {
                is BcvSyncResult.Error -> BcvSyncUiState(isSyncing = false, errorMessage = result.message)
                else -> BcvSyncUiState(isSyncing = false, errorMessage = null)
            }
            onResult(result)
        }
    }

    fun clearBcvSyncError() {
        _bcvSyncStatus.value = _bcvSyncStatus.value.copy(errorMessage = null)
    }

    fun completeOnboarding() {
        viewModelScope.launch { repository.completeOnboarding() }
    }

    fun dismissBackupBanner() {
        viewModelScope.launch { repository.dismissBackupBanner() }
    }

    fun createIngredient(
        name: String,
        kind: IngredientKind,
        initialStockBase: Double,
        minStockBase: Double,
        packagePriceUsd: Double,
        packageQuantityBase: Double,
        recordCash: Boolean,
        onCreated: (Long) -> Unit = {}
    ) {
        viewModelScope.launch {
            val id = repository.createIngredient(
                name = name,
                kind = kind,
                initialStockBase = initialStockBase,
                minStockBase = minStockBase,
                packagePriceUsd = packagePriceUsd,
                packageQuantityBase = packageQuantityBase,
                recordPurchaseInCash = recordCash
            )
            onCreated(id)
        }
    }

    fun restockIngredient(
        ingredientId: Long,
        addedQuantityBase: Double,
        totalPurchaseUsd: Double,
        recordCashExpense: Boolean
    ) {
        viewModelScope.launch {
            repository.restockIngredient(
                ingredientId = ingredientId,
                addedQuantityBase = addedQuantityBase,
                totalPurchaseUsd = totalPurchaseUsd,
                recordCashExpense = recordCashExpense
            )
        }
    }

    fun adjustIngredientStock(
        ingredientId: Long,
        newStockBase: Double,
        note: String
    ) {
        viewModelScope.launch {
            repository.adjustIngredientStock(ingredientId, newStockBase, note)
        }
    }

    fun saveRecipe(
        recipeId: Long?,
        name: String,
        baseYield: Int,
        yieldUnitName: String,
        laborPercent: Double,
        profitMarginPercent: Double,
        drafts: List<RecipeIngredientDraft>,
        onSaved: (Long) -> Unit = {}
    ) {
        viewModelScope.launch {
            val id = repository.saveRecipe(
                recipeId = recipeId,
                name = name,
                baseYield = baseYield,
                yieldUnitName = yieldUnitName,
                laborPercent = laborPercent,
                profitMarginPercent = profitMarginPercent,
                drafts = drafts
            )
            onSaved(id)
        }
    }

    fun updateRecipePricing(recipeId: Long, laborPercent: Double, marginPercent: Double) {
        viewModelScope.launch {
            repository.updateRecipePricingPercentages(recipeId, laborPercent, marginPercent)
        }
    }

    fun bakeBatch(
        recipeId: Long,
        targetUnits: Int,
        laborPercentOverride: Double? = null,
        onFinished: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.bakeBatch(recipeId, targetUnits, laborPercentOverride)
            onFinished()
        }
    }

    fun recordCashEntry(
        type: CashEntryType,
        title: String,
        categoryLabel: String,
        amountUsd: Double,
        recipeId: Long? = null,
        recipeNameSnapshot: String? = null
    ) {
        viewModelScope.launch {
            repository.recordCashEntry(
                type = type,
                title = title,
                categoryLabel = categoryLabel,
                amountUsd = amountUsd,
                recipeId = recipeId,
                recipeNameSnapshot = recipeNameSnapshot
            )
        }
    }

    fun deleteCashEntry(id: Long) {
        viewModelScope.launch { repository.deleteCashEntry(id) }
    }

    fun generateBackupText(onReady: (String) -> Unit) {
        viewModelScope.launch {
            val text = repository.buildShareableBackupSummary()
            onReady(text)
        }
    }
}
