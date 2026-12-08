package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.IngredientEntity
import com.example.data.remote.BcvSyncResult
import com.example.domain.CurrencyFormatter
import com.example.ui.MigajaTab
import com.example.ui.MigajaUiState
import com.example.ui.MigajaViewModel
import com.example.ui.components.BcvRateEditDialog
import com.example.ui.components.MigajaBottomBarWithFab
import com.example.ui.components.MigajaTopBar
import com.example.ui.components.QuickActionBottomSheet
import com.example.ui.screens.AdjustStockDialog
import com.example.ui.screens.CashbookScreen
import com.example.ui.screens.HomeKitchenScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PantryScreen
import com.example.ui.screens.RecipeEditorScreen
import com.example.ui.screens.RecipeScalerScreen
import com.example.ui.screens.RecipesListScreen
import com.example.ui.screens.RecordCashDialog
import com.example.ui.screens.RestockIngredientDialog
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.EspressoBrown
import com.example.ui.theme.MigajaTheme
import com.example.ui.theme.MutedCocoa
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MigajaTheme {
                MigajaAppRoot()
            }
        }
    }
}

@Composable
fun MigajaAppRoot(
    viewModel: MigajaViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (!uiState.isReady) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(CreamBackground),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.migaja_ico),
                contentDescription = "Cargando Migaja",
                modifier = Modifier.size(84.dp)
            )
        }
        return
    }

    if (!uiState.prefs.onboardingCompleted) {
        OnboardingScreen(
            onFinish = { viewModel.completeOnboarding() }
        )
        return
    }

    MigajaMainShell(
        uiState = uiState,
        viewModel = viewModel
    )
}

@Composable
private fun MigajaMainShell(
    uiState: MigajaUiState,
    viewModel: MigajaViewModel
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var currentTab by remember { mutableStateOf(MigajaTab.HOME) }
    var selectedRecipeId by remember { mutableStateOf<Long?>(null) }
    var editingRecipeId by remember { mutableStateOf<Long?>(null) }
    var isCreatingRecipe by remember { mutableStateOf(false) }

    var showBcvDialog by remember { mutableStateOf(false) }
    var showQuickActions by remember { mutableStateOf(false) }
    var showBakePickerDialog by remember { mutableStateOf(false) }
    var restockTarget by remember { mutableStateOf<IngredientEntity?>(null) }
    var showRestockAny by remember { mutableStateOf(false) }
    var adjustTarget by remember { mutableStateOf<IngredientEntity?>(null) }
    var cashDialogInitialSale by remember { mutableStateOf<Boolean?>(null) }

    fun showToast(msg: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp),
            containerColor = CreamBackground,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            },
            topBar = {
                MigajaTopBar(
                    bcvRate = uiState.prefs.bcvRate,
                    isSyncingBcv = uiState.isSyncingBcv,
                    isManualOverride = uiState.prefs.isManualRateOverride,
                    onEditBcvClick = {
                        viewModel.clearBcvSyncError()
                        showBcvDialog = true
                    }
                )
            },
            bottomBar = {
                if (!isCreatingRecipe && editingRecipeId == null && selectedRecipeId == null) {
                    MigajaBottomBarWithFab(
                        currentTab = currentTab,
                        onTabSelected = { tab ->
                            currentTab = tab
                            selectedRecipeId = null
                            editingRecipeId = null
                            isCreatingRecipe = false
                        },
                        onCenterFabClick = { showQuickActions = true }
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when {
                    isCreatingRecipe || editingRecipeId != null -> {
                        val existing = editingRecipeId?.let { id ->
                            uiState.rawRecipes.find { it.recipe.id == id }
                        }
                        RecipeEditorScreen(
                            existingRecipe = existing,
                            allIngredients = uiState.ingredients,
                            onBack = {
                                isCreatingRecipe = false
                                editingRecipeId = null
                            },
                            onCreateIngredientOnFly = { name, kind, stock, minStock, pkgPrice, pkgQty, onCreated ->
                                viewModel.createIngredient(
                                    name = name,
                                    kind = kind,
                                    initialStockBase = stock,
                                    minStockBase = minStock,
                                    packagePriceUsd = pkgPrice,
                                    packageQuantityBase = pkgQty,
                                    recordCash = false,
                                    onCreated = onCreated
                                )
                            },
                            onSaveRecipe = { recipeId, name, baseYield, yieldUnit, laborPct, marginPct, drafts ->
                                viewModel.saveRecipe(
                                    recipeId = recipeId,
                                    name = name,
                                    baseYield = baseYield,
                                    yieldUnitName = yieldUnit,
                                    laborPercent = laborPct,
                                    profitMarginPercent = marginPct,
                                    drafts = drafts
                                ) { savedId ->
                                    isCreatingRecipe = false
                                    editingRecipeId = null
                                    currentTab = MigajaTab.RECIPES
                                    selectedRecipeId = savedId
                                    showToast("Receta guardada")
                                }
                            }
                        )
                    }

                    selectedRecipeId != null -> {
                        val recipe = uiState.rawRecipes.find { it.recipe.id == selectedRecipeId }
                        if (recipe == null) {
                            selectedRecipeId = null
                        } else {
                            RecipeScalerScreen(
                                recipeWithIngredients = recipe,
                                bcvRate = uiState.prefs.bcvRate,
                                onBack = { selectedRecipeId = null },
                                onEditRecipe = { id -> editingRecipeId = id },
                                onUpdatePricing = { laborPct, marginPct ->
                                    viewModel.updateRecipePricing(recipe.recipe.id, laborPct, marginPct)
                                },
                                onBakeBatch = { targetUnits, laborPct ->
                                    viewModel.bakeBatch(
                                        recipeId = recipe.recipe.id,
                                        targetUnits = targetUnits,
                                        laborPercentOverride = laborPct
                                    ) {
                                        showToast("¡Tanda horneada! Stock e historial actualizados")
                                    }
                                }
                            )
                        }
                    }

                    currentTab == MigajaTab.HOME -> {
                        HomeKitchenScreen(
                            uiState = uiState,
                            onOpenRecipe = { recipeId ->
                                currentTab = MigajaTab.RECIPES
                                selectedRecipeId = recipeId
                            },
                            onGoToRecipes = { currentTab = MigajaTab.RECIPES },
                            onRestockIngredient = { ing -> restockTarget = ing },
                            onShareBackup = {
                                viewModel.generateBackupText { backupText ->
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, "Respaldo Migaja")
                                        putExtra(Intent.EXTRA_TEXT, backupText)
                                    }
                                    context.startActivity(
                                        Intent.createChooser(sendIntent, "Guardar o compartir respaldo")
                                    )
                                }
                            },
                            onDismissBackupBanner = { viewModel.dismissBackupBanner() }
                        )
                    }

                    currentTab == MigajaTab.RECIPES -> {
                        RecipesListScreen(
                            uiState = uiState,
                            onOpenRecipe = { id -> selectedRecipeId = id },
                            onCreateRecipe = { isCreatingRecipe = true }
                        )
                    }

                    currentTab == MigajaTab.PANTRY -> {
                        PantryScreen(
                            uiState = uiState,
                            onCreateIngredient = { name, kind, stock, minStock, pkgPrice, pkgQty, recordCash ->
                                viewModel.createIngredient(
                                    name = name,
                                    kind = kind,
                                    initialStockBase = stock,
                                    minStockBase = minStock,
                                    packagePriceUsd = pkgPrice,
                                    packageQuantityBase = pkgQty,
                                    recordCash = recordCash
                                )
                                showToast("Insumo agregado al almacén")
                            },
                            onRestockIngredient = { ing -> restockTarget = ing },
                            onAdjustIngredient = { ing -> adjustTarget = ing }
                        )
                    }

                    currentTab == MigajaTab.CASH -> {
                        CashbookScreen(
                            uiState = uiState,
                            onOpenRecordSale = { cashDialogInitialSale = true },
                            onOpenRecordExpense = { cashDialogInitialSale = false },
                            onDeleteEntry = { id ->
                                viewModel.deleteCashEntry(id)
                                showToast("Movimiento eliminado")
                            }
                        )
                    }
                }
            }
        }
    }

    if (showBcvDialog) {
        BcvRateEditDialog(
            currentRate = uiState.prefs.bcvRate,
            isManualOverride = uiState.prefs.isManualRateOverride,
            lastSyncTimestamp = uiState.prefs.lastBcvSyncTimestamp,
            isSyncing = uiState.isSyncingBcv,
            syncError = uiState.bcvSyncError,
            onSyncOfficial = {
                viewModel.syncOfficialBcvRate(force = true) { result ->
                    if (result is BcvSyncResult.Success) {
                        showBcvDialog = false
                        showToast("Tasa BCV oficial: ${CurrencyFormatter.formatBcvRate(result.rate)}")
                    }
                }
            },
            onDismiss = { showBcvDialog = false },
            onConfirmManual = { newRate ->
                viewModel.updateBcvRateManual(newRate)
                showBcvDialog = false
                showToast("Tasa manual guardada")
            }
        )
    }

    if (showQuickActions) {
        QuickActionBottomSheet(
            onDismiss = { showQuickActions = false },
            onBakeBatch = {
                when {
                    uiState.rawRecipes.isEmpty() -> {
                        currentTab = MigajaTab.RECIPES
                        isCreatingRecipe = true
                    }
                    uiState.rawRecipes.size == 1 -> {
                        currentTab = MigajaTab.RECIPES
                        selectedRecipeId = uiState.rawRecipes.first().recipe.id
                    }
                    else -> showBakePickerDialog = true
                }
            },
            onBuyIngredient = { showRestockAny = true },
            onRecordCash = { cashDialogInitialSale = true }
        )
    }

    if (showBakePickerDialog) {
        AlertDialog(
            onDismissRequest = { showBakePickerDialog = false },
            containerColor = CreamBackground,
            title = { Text("¿Qué receta vas a hornear?", color = EspressoBrown) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    uiState.rawRecipes.forEach { r ->
                        OutlinedButton(
                            onClick = {
                                showBakePickerDialog = false
                                currentTab = MigajaTab.RECIPES
                                selectedRecipeId = r.recipe.id
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("${r.recipe.name} (${r.recipe.baseYield} ${r.recipe.yieldUnitName})", color = EspressoBrown)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showBakePickerDialog = false }) {
                    Text("Cerrar", color = MutedCocoa)
                }
            }
        )
    }

    if (restockTarget != null || showRestockAny) {
        RestockIngredientDialog(
            ingredients = uiState.ingredients,
            initialIngredient = restockTarget,
            bcvRate = uiState.prefs.bcvRate,
            onDismiss = {
                restockTarget = null
                showRestockAny = false
            },
            onConfirm = { ingredientId, addedQtyBase, totalPurchaseUsd, recordCashExpense ->
                viewModel.restockIngredient(
                    ingredientId = ingredientId,
                    addedQuantityBase = addedQtyBase,
                    totalPurchaseUsd = totalPurchaseUsd,
                    recordCashExpense = recordCashExpense
                )
                restockTarget = null
                showRestockAny = false
                showToast("Compra registrada en almacén")
            }
        )
    }

    adjustTarget?.let { target ->
        AdjustStockDialog(
            ingredient = target,
            onDismiss = { adjustTarget = null },
            onConfirm = { newStockBase, note ->
                viewModel.adjustIngredientStock(target.id, newStockBase, note)
                adjustTarget = null
                showToast("Stock ajustado")
            }
        )
    }

    cashDialogInitialSale?.let { initialSale ->
        RecordCashDialog(
            initialIsSale = initialSale,
            recipes = uiState.recipeBreakdowns,
            bcvRate = uiState.prefs.bcvRate,
            onDismiss = { cashDialogInitialSale = null },
            onConfirm = { type, title, category, amountUsd, recipeId, recipeName ->
                viewModel.recordCashEntry(
                    type = type,
                    title = title,
                    categoryLabel = category,
                    amountUsd = amountUsd,
                    recipeId = recipeId,
                    recipeNameSnapshot = recipeName
                )
                cashDialogInitialSale = null
                showToast("Movimiento guardado en caja")
            }
        )
    }
}
