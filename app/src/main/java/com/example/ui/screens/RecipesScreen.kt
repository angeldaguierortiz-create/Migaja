package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cookie
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.RecipeWithIngredients
import com.example.domain.RecipeCostBreakdown
import com.example.domain.RecipeCostCalculator
import com.example.domain.UnitConverter
import com.example.ui.MigajaUiState
import com.example.ui.components.CookieEmptyState
import com.example.ui.components.DualCurrencyAmount
import com.example.ui.components.MigajaCard
import com.example.ui.theme.AlertAmber
import com.example.ui.theme.AlertAmberContainer
import com.example.ui.theme.CaramelAccent
import com.example.ui.theme.CookieGold
import com.example.ui.theme.DangerRed
import com.example.ui.theme.EspressoBrown
import com.example.ui.theme.HealthyGreen
import com.example.ui.theme.HealthyGreenContainer
import com.example.ui.theme.MutedCocoa
import com.example.ui.theme.SoftCreamSurface
import com.example.ui.theme.WarmSandBorder
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun RecipesListScreen(
    uiState: MigajaUiState,
    onOpenRecipe: (Long) -> Unit,
    onCreateRecipe: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bcvRate = uiState.prefs.bcvRate

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Recetas y Escalador",
                        style = MaterialTheme.typography.headlineMedium,
                        color = EspressoBrown
                    )
                    Text(
                        text = "Toca una receta para calcular tandas y hornear",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedCocoa
                    )
                }
                Button(
                    onClick = onCreateRecipe,
                    colors = ButtonDefaults.buttonColors(containerColor = EspressoBrown),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier.testTag("recipes_new_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Nueva")
                }
            }
        }

        if (uiState.recipeBreakdowns.isEmpty()) {
            item {
                CookieEmptyState(
                    title = "Tu recetario está vacío",
                    subtitle = "Agrega tu primera receta de galletas o postres usando tazas, cucharadas o gramos.",
                    actionLabel = "Crear primera receta",
                    onActionClick = onCreateRecipe
                )
            }
        } else {
            items(uiState.recipeBreakdowns, key = { it.recipeId }) { bd ->
                RecipeSummaryCard(
                    breakdown = bd,
                    bcvRate = bcvRate,
                    onClick = { onOpenRecipe(bd.recipeId) }
                )
            }
        }
    }
}

@Composable
private fun RecipeSummaryCard(
    breakdown: RecipeCostBreakdown,
    bcvRate: Double,
    onClick: () -> Unit
) {
    MigajaCard(
        onClick = onClick,
        modifier = Modifier.testTag("recipe_item_${breakdown.recipeId}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(CookieGold.copy(alpha = 0.35f))
                        .border(1.5.dp, EspressoBrown, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Cookie,
                        contentDescription = null,
                        tint = EspressoBrown
                    )
                }
                Column {
                    Text(
                        text = breakdown.recipeName,
                        style = MaterialTheme.typography.titleMedium,
                        color = EspressoBrown,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Tanda base: ${breakdown.baseYield} ${breakdown.yieldUnitName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedCocoa
                    )
                }
            }

            if (breakdown.hasLowMarginAlert) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = AlertAmberContainer,
                    border = BorderStroke(1.dp, AlertAmber)
                ) {
                    Text(
                        text = if (breakdown.hasIngredientPriceIncrease) "Insumo subió" else "Margen bajo",
                        style = MaterialTheme.typography.labelSmall,
                        color = EspressoBrown,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = WarmSandBorder)
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Costo tanda",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedCocoa
                )
                DualCurrencyAmount(
                    amountUsd = breakdown.totalProductionCostUsd,
                    bcvRate = bcvRate,
                    usdFontSize = 15.sp,
                    bsFontSize = 11.sp
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Costo / und",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedCocoa
                )
                DualCurrencyAmount(
                    amountUsd = breakdown.costPerUnitUsd,
                    bcvRate = bcvRate,
                    usdFontSize = 15.sp,
                    bsFontSize = 11.sp,
                    horizontalAlignment = Alignment.CenterHorizontally
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "Precio sug. / und",
                    style = MaterialTheme.typography.labelSmall,
                    color = CaramelAccent,
                    fontWeight = FontWeight.Bold
                )
                DualCurrencyAmount(
                    amountUsd = breakdown.suggestedUnitPriceUsd,
                    bcvRate = bcvRate,
                    usdFontSize = 16.sp,
                    bsFontSize = 11.sp,
                    usdColor = HealthyGreen,
                    horizontalAlignment = Alignment.End
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecipeScalerScreen(
    recipeWithIngredients: RecipeWithIngredients,
    bcvRate: Double,
    onBack: () -> Unit,
    onEditRecipe: (Long) -> Unit,
    onUpdatePricing: (Double, Double) -> Unit,
    onBakeBatch: (targetUnits: Int, laborPercent: Double) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val baseYield = max(1, recipeWithIngredients.recipe.baseYield)
    var targetUnitsText by remember(recipeWithIngredients.recipe.id) {
        mutableStateOf(baseYield.toString())
    }
    var laborPercentText by remember(recipeWithIngredients.recipe.id, recipeWithIngredients.recipe.laborPercent) {
        mutableStateOf(recipeWithIngredients.recipe.laborPercent.roundToInt().toString())
    }
    var marginPercentText by remember(recipeWithIngredients.recipe.id, recipeWithIngredients.recipe.profitMarginPercent) {
        mutableStateOf(recipeWithIngredients.recipe.profitMarginPercent.roundToInt().toString())
    }
    var showMissingStockDialog by remember { mutableStateOf(false) }

    val targetUnits = (targetUnitsText.toIntOrNull() ?: baseYield).coerceIn(1, 5000)
    val laborPct = (laborPercentText.replace(',', '.').toDoubleOrNull() ?: recipeWithIngredients.recipe.laborPercent).coerceIn(0.0, 300.0)
    val marginPct = (marginPercentText.replace(',', '.').toDoubleOrNull() ?: recipeWithIngredients.recipe.profitMarginPercent).coerceIn(0.0, 500.0)

    val breakdown = remember(recipeWithIngredients, targetUnits, laborPct, marginPct) {
        RecipeCostCalculator.calculate(
            recipeWithIngredients = recipeWithIngredients,
            targetUnits = targetUnits,
            overrideLaborPercent = laborPct,
            overrideMarginPercent = marginPct
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("scaler_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver a recetas",
                            tint = EspressoBrown
                        )
                    }
                    Column {
                        Text(
                            text = breakdown.recipeName,
                            style = MaterialTheme.typography.headlineSmall,
                            color = EspressoBrown,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Receta base: $baseYield ${breakdown.yieldUnitName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedCocoa
                        )
                    }
                }
                OutlinedButton(
                    onClick = { onEditRecipe(recipeWithIngredients.recipe.id) },
                    border = BorderStroke(1.5.dp, EspressoBrown),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("scaler_edit_recipe_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = null,
                        tint = EspressoBrown,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Editar", color = EspressoBrown)
                }
            }
        }

        // Escalador interactivo
        item {
            MigajaCard(containerColor = SoftCreamSurface) {
                Text(
                    text = "¿Cuántas ${breakdown.yieldUnitName} quieres hacer hoy?",
                    style = MaterialTheme.typography.titleMedium,
                    color = EspressoBrown
                )
                Spacer(modifier = Modifier.height(10.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "x0.5" to max(1, (baseYield * 0.5).roundToInt()),
                        "x1" to baseYield,
                        "x2" to baseYield * 2,
                        "x3" to baseYield * 3
                    ).forEach { (label, unitsValue) ->
                        val selected = targetUnits == unitsValue
                        FilterChip(
                            selected = selected,
                            onClick = { targetUnitsText = unitsValue.toString() },
                            label = {
                                Text(
                                    text = "$label ($unitsValue)",
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EspressoBrown,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                containerColor = MaterialTheme.colorScheme.surface,
                                labelColor = EspressoBrown
                            ),
                            modifier = Modifier.testTag("scale_chip_$label")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = targetUnitsText,
                    onValueChange = { value ->
                        if (value.all { it.isDigit() } && value.length <= 4) {
                            targetUnitsText = value
                        }
                    },
                    label = { Text("Cantidad exacta de ${breakdown.yieldUnitName}") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("scaler_units_input")
                )
            }
        }

        // Resumen financiero en vivo (Insumos, Mano de Obra separada, Ganancia y Precio sugerido)
        item {
            MigajaCard {
                Text(
                    text = "Costos y ganancia de esta tanda",
                    style = MaterialTheme.typography.titleMedium,
                    color = EspressoBrown
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Insumos", style = MaterialTheme.typography.labelSmall, color = MutedCocoa)
                        DualCurrencyAmount(
                            amountUsd = breakdown.ingredientsCostUsd,
                            bcvRate = bcvRate,
                            usdFontSize = 17.sp,
                            bsFontSize = 11.sp
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "Mano de obra (${laborPct.roundToInt()}%)",
                            style = MaterialTheme.typography.labelSmall,
                            color = CaramelAccent
                        )
                        DualCurrencyAmount(
                            amountUsd = breakdown.laborCostUsd,
                            bcvRate = bcvRate,
                            usdFontSize = 17.sp,
                            bsFontSize = 11.sp,
                            usdColor = CaramelAccent,
                            horizontalAlignment = Alignment.CenterHorizontally
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Ganancia est.", style = MaterialTheme.typography.labelSmall, color = HealthyGreen)
                        DualCurrencyAmount(
                            amountUsd = breakdown.estimatedProfitUsd,
                            bcvRate = bcvRate,
                            usdFontSize = 17.sp,
                            bsFontSize = 11.sp,
                            usdColor = HealthyGreen,
                            horizontalAlignment = Alignment.End
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = WarmSandBorder)
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = laborPercentText,
                        onValueChange = { v ->
                            if (v.length <= 3 && v.all { it.isDigit() }) {
                                laborPercentText = v
                                v.toDoubleOrNull()?.let { onUpdatePricing(it, marginPct) }
                            }
                        },
                        label = { Text("% Mano obra") },
                        suffix = { Text("%") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = marginPercentText,
                        onValueChange = { v ->
                            if (v.length <= 3 && v.all { it.isDigit() }) {
                                marginPercentText = v
                                v.toDoubleOrNull()?.let { onUpdatePricing(laborPct, it) }
                            }
                        },
                        label = { Text("% Ganancia") },
                        suffix = { Text("%") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = HealthyGreenContainer,
                    border = BorderStroke(1.dp, HealthyGreen)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Precio sugerido tanda ($targetUnits und)",
                                style = MaterialTheme.typography.labelMedium,
                                color = EspressoBrown
                            )
                            DualCurrencyAmount(
                                amountUsd = breakdown.suggestedBatchPriceUsd,
                                bcvRate = bcvRate,
                                usdFontSize = 20.sp,
                                bsFontSize = 12.sp,
                                usdColor = HealthyGreen
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Por cada ${breakdown.yieldUnitName.dropLastWhile { it == 's' }.ifBlank { "und" }}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedCocoa
                            )
                            DualCurrencyAmount(
                                amountUsd = breakdown.suggestedUnitPriceUsd,
                                bcvRate = bcvRate,
                                usdFontSize = 17.sp,
                                bsFontSize = 11.sp,
                                usdColor = EspressoBrown,
                                horizontalAlignment = Alignment.End
                            )
                        }
                    }
                }
            }
        }

        // Lista de ingredientes escalados
        item {
            Text(
                text = "Ingredientes necesarios (${breakdown.lines.size})",
                style = MaterialTheme.typography.titleMedium,
                color = EspressoBrown
            )
        }

        items(breakdown.lines, key = { it.ingredient.id }) { line ->
            val missing = line.missingBaseQuantity > 0.001
            MigajaCard(
                containerColor = if (missing) AlertAmberContainer else MaterialTheme.colorScheme.surface,
                borderColor = if (missing) AlertAmber else EspressoBrown.copy(alpha = 0.45f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = line.ingredient.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = EspressoBrown
                        )
                        val householdText = UnitConverter.formatInputQuantity(
                            line.inputQuantityScaled,
                            com.example.data.local.HouseholdUnit.entries.first { it.shortLabel == line.inputUnitLabel }
                        )
                        val baseText = UnitConverter.formatBaseQuantity(
                            line.requiredBaseQuantity,
                            line.ingredient.kind
                        )
                        Text(
                            text = if (householdText == baseText) baseText else "$householdText ($baseText)",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = EspressoBrown
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (missing) Icons.Filled.WarningAmber else Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = if (missing) DangerRed else HealthyGreen,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (missing) {
                                    "Faltan ${UnitConverter.formatBaseQuantity(line.missingBaseQuantity, line.ingredient.kind)} en almacén"
                                } else {
                                    "En almacén: ${UnitConverter.formatBaseQuantity(line.availableBaseQuantity, line.ingredient.kind)}"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (missing) DangerRed else HealthyGreen
                            )
                        }
                    }

                    DualCurrencyAmount(
                        amountUsd = line.lineCostUsd,
                        bcvRate = bcvRate,
                        usdFontSize = 15.sp,
                        bsFontSize = 11.sp,
                        horizontalAlignment = Alignment.End
                    )
                }
            }
        }

        // Botón Hornear esta tanda
        item {
            Button(
                onClick = {
                    if (breakdown.missingLines.isNotEmpty()) {
                        showMissingStockDialog = true
                    } else {
                        onBakeBatch(targetUnits, laborPct)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("bake_batch_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EspressoBrown)
            ) {
                Icon(
                    imageVector = Icons.Filled.LocalFireDepartment,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Hornear esta tanda ($targetUnits ${breakdown.yieldUnitName})",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }

    if (showMissingStockDialog) {
        AlertDialog(
            onDismissRequest = { showMissingStockDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.WarningAmber,
                        contentDescription = null,
                        tint = AlertAmber
                    )
                    Text(
                        text = "Faltan algunos insumos",
                        style = MaterialTheme.typography.titleLarge,
                        color = EspressoBrown
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "No tienes suficiente stock para completar esta tanda, pero puedes hornear igual (su stock quedará en 0):",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedCocoa
                    )
                    breakdown.missingLines.forEach { miss ->
                        Text(
                            text = "• ${miss.ingredient.name}: faltan ${UnitConverter.formatBaseQuantity(miss.missingBaseQuantity, miss.ingredient.kind)}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = DangerRed
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showMissingStockDialog = false
                        onBakeBatch(targetUnits, laborPct)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EspressoBrown),
                    modifier = Modifier.testTag("confirm_bake_with_missing_button")
                ) {
                    Text("Hornear igual")
                }
            },
            dismissButton = {
                TextButton(onClick = { showMissingStockDialog = false }) {
                    Text("Cancelar", color = MutedCocoa)
                }
            }
        )
    }
}
