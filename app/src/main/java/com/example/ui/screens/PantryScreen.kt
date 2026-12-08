package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.IngredientEntity
import com.example.data.local.IngredientKind
import com.example.data.local.InventoryMovementEntity
import com.example.data.local.MovementType
import com.example.domain.CurrencyFormatter
import com.example.domain.UnitConverter
import com.example.ui.MigajaUiState
import com.example.ui.components.CookieEmptyState
import com.example.ui.components.DualCurrencyAmount
import com.example.ui.components.MigajaCard
import com.example.ui.theme.AlertAmber
import com.example.ui.theme.CaramelAccent
import com.example.ui.theme.CookieGold
import com.example.ui.theme.DangerRed
import com.example.ui.theme.EspressoBrown
import com.example.ui.theme.HealthyGreen
import com.example.ui.theme.MutedCocoa
import com.example.ui.theme.SoftCreamSurface
import com.example.ui.theme.WarmSandBorder

enum class PantrySubTab(val label: String) {
    STOCK("Stock actual"),
    HISTORY("Historial")
}

@Composable
fun PantryScreen(
    uiState: MigajaUiState,
    onCreateIngredient: (
        name: String,
        kind: IngredientKind,
        initialStockBase: Double,
        minStockBase: Double,
        packagePriceUsd: Double,
        packageQtyBase: Double,
        recordCash: Boolean
    ) -> Unit,
    onRestockIngredient: (IngredientEntity) -> Unit,
    onAdjustIngredient: (IngredientEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeSubTab by remember { mutableStateOf(PantrySubTab.STOCK) }
    var showNewIngredientDialog by remember { mutableStateOf(false) }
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
                        text = "Almacén e Historial",
                        style = MaterialTheme.typography.headlineMedium,
                        color = EspressoBrown
                    )
                    Text(
                        text = "Controla tus harinas, chocolates y salidas",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedCocoa
                    )
                }
                Button(
                    onClick = { showNewIngredientDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = EspressoBrown),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier.testTag("pantry_new_ingredient_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Insumo")
                }
            }
        }

        // Interruptor superior Stock actual / Historial
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SoftCreamSurface,
                border = BorderStroke(1.5.dp, EspressoBrown),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    PantrySubTab.entries.forEach { tab ->
                        val selected = activeSubTab == tab
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { activeSubTab = tab }
                                .testTag("pantry_toggle_${tab.name.lowercase()}"),
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) EspressoBrown else Color.Transparent
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color.White else EspressoBrown
                                )
                            }
                        }
                    }
                }
            }
        }

        if (activeSubTab == PantrySubTab.STOCK) {
            item {
                MigajaCard(containerColor = SoftCreamSurface) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Valor total del almacén",
                                style = MaterialTheme.typography.labelMedium,
                                color = MutedCocoa
                            )
                            Text(
                                text = "${uiState.ingredients.size} insumos registrados",
                                style = MaterialTheme.typography.bodySmall,
                                color = CaramelAccent
                            )
                        }
                        DualCurrencyAmount(
                            amountUsd = uiState.totalInventoryValueUsd,
                            bcvRate = bcvRate,
                            usdFontSize = 22.sp,
                            bsFontSize = 12.sp,
                            usdColor = EspressoBrown,
                            horizontalAlignment = Alignment.End
                        )
                    }
                }
            }

            if (uiState.ingredients.isEmpty()) {
                item {
                    CookieEmptyState(
                        title = "Almacén vacío",
                        subtitle = "Agrega tus harinas, mantequilla, azúcar o empaques para llevar control de tu stock.",
                        actionLabel = "Agregar insumo",
                        onActionClick = { showNewIngredientDialog = true }
                    )
                }
            } else {
                items(uiState.ingredients, key = { it.id }) { ing ->
                    IngredientStockCard(
                        ingredient = ing,
                        bcvRate = bcvRate,
                        onRestock = { onRestockIngredient(ing) },
                        onAdjust = { onAdjustIngredient(ing) }
                    )
                }
            }
        } else {
            if (uiState.movements.isEmpty()) {
                item {
                    CookieEmptyState(
                        title = "Sin movimientos todavía",
                        subtitle = "Cuando compres insumos u hornees una tanda, verás aquí cada entrada y salida con su tasa del día."
                    )
                }
            } else {
                items(uiState.movements, key = { it.id }) { movement ->
                    MovementHistoryCard(movement = movement)
                }
            }
        }
    }

    if (showNewIngredientDialog) {
        NewIngredientQuickDialog(
            onDismiss = { showNewIngredientDialog = false },
            onConfirm = { name, kind, stock, minStock, pkgPrice, pkgQty ->
                showNewIngredientDialog = false
                onCreateIngredient(name, kind, stock, minStock, pkgPrice, pkgQty, true)
            }
        )
    }
}

@Composable
private fun IngredientStockCard(
    ingredient: IngredientEntity,
    bcvRate: Double,
    onRestock: () -> Unit,
    onAdjust: () -> Unit
) {
    val maxCap = ingredient.capacityBase.coerceAtLeast(ingredient.minStockBase * 2.5).coerceAtLeast(1.0)
    val progress = (ingredient.currentStockBase / maxCap).toFloat().coerceIn(0f, 1f)
    val isOut = ingredient.currentStockBase <= 0.001
    val isLow = ingredient.currentStockBase <= ingredient.minStockBase
    val levelColor = when {
        isOut -> DangerRed
        isLow -> AlertAmber
        else -> HealthyGreen
    }
    val stockValueUsd = ingredient.currentStockBase * ingredient.costPerBaseUnitUsd

    MigajaCard(modifier = Modifier.testTag("pantry_item_${ingredient.id}")) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = ingredient.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = EspressoBrown
                )
                Text(
                    text = "Disponible: ${UnitConverter.formatBaseQuantity(ingredient.currentStockBase, ingredient.kind)} · Mín: ${UnitConverter.formatBaseQuantity(ingredient.minStockBase, ingredient.kind)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isLow) levelColor else MutedCocoa,
                    fontWeight = if (isLow) FontWeight.Bold else FontWeight.Normal
                )
            }
            DualCurrencyAmount(
                amountUsd = stockValueUsd,
                bcvRate = bcvRate,
                usdFontSize = 15.sp,
                bsFontSize = 11.sp,
                horizontalAlignment = Alignment.End
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(9.dp)
                .clip(RoundedCornerShape(50)),
            color = levelColor,
            trackColor = WarmSandBorder
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onRestock,
                colors = ButtonDefaults.buttonColors(containerColor = EspressoBrown),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("restock_btn_${ingredient.id}")
            ) {
                Icon(
                    imageVector = Icons.Filled.AddShoppingCart,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("+ Reponer compra", style = MaterialTheme.typography.labelMedium)
            }

            OutlinedButton(
                onClick = onAdjust,
                border = BorderStroke(1.2.dp, EspressoBrown),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier.testTag("adjust_btn_${ingredient.id}")
            ) {
                Icon(
                    imageVector = Icons.Filled.Tune,
                    contentDescription = null,
                    tint = EspressoBrown,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Ajustar", color = EspressoBrown, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun MovementHistoryCard(movement: InventoryMovementEntity) {
    val isIn = movement.quantityDeltaBase >= 0.0
    val icon = when (movement.type) {
        MovementType.PURCHASE -> Icons.Filled.ArrowUpward
        MovementType.BAKE -> Icons.Filled.LocalFireDepartment
        MovementType.ADJUSTMENT -> Icons.Filled.ArrowDownward
    }
    val tint = when (movement.type) {
        MovementType.PURCHASE -> HealthyGreen
        MovementType.BAKE -> CaramelAccent
        MovementType.ADJUSTMENT -> MutedCocoa
    }

    MigajaCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.15f))
                    .border(1.dp, tint, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${movement.type.labelEs}: ${movement.ingredientNameSnapshot}",
                    style = MaterialTheme.typography.titleSmall,
                    color = EspressoBrown
                )
                val sign = if (isIn) "+" else ""
                Text(
                    text = "$sign${movement.quantityDeltaBase.toInt()} ${movement.unitLabel} · ${movement.note}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedCocoa
                )
                Text(
                    text = "${CurrencyFormatter.formatDateTime(movement.timestamp)} · Tasa BCV: Bs. ${String.format(java.util.Locale.US, "%.2f", movement.bcvRateSnapshot)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedCocoa
                )
            }
            DualCurrencyAmount(
                amountUsd = movement.amountUsd,
                bcvRate = movement.bcvRateSnapshot, // Tasa histórica congelada!
                usdFontSize = 15.sp,
                bsFontSize = 11.sp,
                horizontalAlignment = Alignment.End
            )
        }
    }
}

@Composable
fun RestockIngredientDialog(
    ingredients: List<IngredientEntity>,
    initialIngredient: IngredientEntity?,
    bcvRate: Double,
    onDismiss: () -> Unit,
    onConfirm: (
        ingredientId: Long,
        addedQtyBase: Double,
        totalPurchaseUsd: Double,
        recordCashExpense: Boolean
    ) -> Unit
) {
    var selectedIng by remember(initialIngredient) {
        mutableStateOf(initialIngredient ?: ingredients.firstOrNull())
    }
    var qtyText by remember { mutableStateOf("1000") }
    var amountText by remember { mutableStateOf("2.50") }
    var inputInBs by remember { mutableStateOf(false) }
    var recordCash by remember { mutableStateOf(true) }

    val qtyVal = qtyText.replace(',', '.').toDoubleOrNull() ?: 0.0
    val rawMoney = amountText.replace(',', '.').toDoubleOrNull() ?: 0.0
    val usdValue = if (inputInBs) rawMoney / bcvRate.coerceAtLeast(1.0) else rawMoney
    val isValid = selectedIng != null && qtyVal > 0.0 && usdValue >= 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = "Reponer compra",
                style = MaterialTheme.typography.titleLarge,
                color = EspressoBrown
            )
        },
        text = {
            if (selectedIng == null) {
                Text("Primero crea un insumo en tu almacén.")
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (initialIngredient == null && ingredients.size > 1) {
                        var expanded by remember { mutableStateOf(false) }
                        Box {
                            OutlinedButton(
                                onClick = { expanded = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Insumo: ${selectedIng!!.name}", color = EspressoBrown)
                            }
                            androidx.compose.material3.DropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false }
                            ) {
                                ingredients.forEach { ing ->
                                    androidx.compose.material3.DropdownMenuItem(
                                        text = { Text(ing.name) },
                                        onClick = {
                                            selectedIng = ing
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }
                    } else {
                        Text(
                            text = selectedIng!!.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = CaramelAccent
                        )
                    }

                    OutlinedTextField(
                        value = qtyText,
                        onValueChange = { qtyText = it },
                        label = { Text("Cantidad comprada (${selectedIng!!.kind.baseUnitShort})") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { inputInBs = false },
                            border = BorderStroke(1.5.dp, if (!inputInBs) EspressoBrown else WarmSandBorder),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Pagué en $", color = EspressoBrown)
                        }
                        OutlinedButton(
                            onClick = { inputInBs = true },
                            border = BorderStroke(1.5.dp, if (inputInBs) EspressoBrown else WarmSandBorder),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Pagué en Bs.", color = EspressoBrown)
                        }
                    }

                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        label = { Text(if (inputInBs) "Total pagado (Bs.)" else "Total pagado ($)") },
                        prefix = { Text(if (inputInBs) "Bs. " else "$") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (inputInBs) {
                        Text(
                            text = "Equivale a ${CurrencyFormatter.formatUsd(usdValue)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedCocoa
                        )
                    } else {
                        Text(
                            text = "Equivale a ${CurrencyFormatter.formatBs(usdValue, bcvRate)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedCocoa
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { recordCash = !recordCash }
                    ) {
                        Checkbox(checked = recordCash, onCheckedChange = { recordCash = it })
                        Text(
                            text = "Registrar gasto en Caja",
                            style = MaterialTheme.typography.bodyMedium,
                            color = EspressoBrown
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    selectedIng?.let {
                        onConfirm(it.id, qtyVal, usdValue, recordCash)
                    }
                },
                enabled = isValid,
                colors = ButtonDefaults.buttonColors(containerColor = EspressoBrown),
                modifier = Modifier.testTag("confirm_restock_button")
            ) {
                Text("Guardar compra")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = MutedCocoa)
            }
        }
    )
}

@Composable
fun AdjustStockDialog(
    ingredient: IngredientEntity,
    onDismiss: () -> Unit,
    onConfirm: (newStockBase: Double, note: String) -> Unit
) {
    var stockText by remember(ingredient.id) {
        mutableStateOf(ingredient.currentStockBase.toInt().toString())
    }
    var noteText by remember { mutableStateOf("Conteo físico en cocina") }
    val parsed = stockText.replace(',', '.').toDoubleOrNull()
    val valid = parsed != null && parsed >= 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = "Ajustar stock",
                style = MaterialTheme.typography.titleLarge,
                color = EspressoBrown
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = ingredient.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = CaramelAccent
                )
                OutlinedTextField(
                    value = stockText,
                    onValueChange = { stockText = it },
                    label = { Text("Cantidad real (${ingredient.kind.baseUnitShort})") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Motivo del ajuste") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (parsed != null) onConfirm(parsed, noteText) },
                enabled = valid,
                colors = ButtonDefaults.buttonColors(containerColor = EspressoBrown)
            ) {
                Text("Guardar ajuste")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = MutedCocoa)
            }
        }
    )
}
