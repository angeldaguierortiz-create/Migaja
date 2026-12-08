package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrendingUp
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CashEntryEntity
import com.example.data.local.CashEntryType
import com.example.domain.CurrencyFormatter
import com.example.domain.RecipeCostBreakdown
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

@Composable
fun CashbookScreen(
    uiState: MigajaUiState,
    onOpenRecordSale: () -> Unit,
    onOpenRecordExpense: () -> Unit,
    onDeleteEntry: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val bcvRate = uiState.prefs.bcvRate

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Caja y Métricas",
                    style = MaterialTheme.typography.headlineMedium,
                    color = EspressoBrown
                )
                Text(
                    text = "Separa lo que gana tu negocio de tu pago por trabajo",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedCocoa
                )
            }
        }

        // Balance claro: Ventas vs Gastos = Ganancia neta
        item {
            MigajaCard {
                Text(
                    text = "Balance de tu negocio",
                    style = MaterialTheme.typography.titleMedium,
                    color = EspressoBrown
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Ventas totales", style = MaterialTheme.typography.labelSmall, color = MutedCocoa)
                        DualCurrencyAmount(
                            amountUsd = uiState.totalSalesUsd,
                            bcvRate = bcvRate,
                            usdFontSize = 18.sp,
                            bsFontSize = 11.sp,
                            usdColor = HealthyGreen
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Gastos (Insumos + Extras)", style = MaterialTheme.typography.labelSmall, color = MutedCocoa)
                        DualCurrencyAmount(
                            amountUsd = uiState.totalExpensesUsd,
                            bcvRate = bcvRate,
                            usdFontSize = 18.sp,
                            bsFontSize = 11.sp,
                            usdColor = DangerRed,
                            horizontalAlignment = Alignment.End
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = WarmSandBorder)
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Ganancia neta",
                            style = MaterialTheme.typography.titleMedium,
                            color = EspressoBrown
                        )
                        Text(
                            text = "Ventas menos compras y gastos",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedCocoa
                        )
                    }
                    DualCurrencyAmount(
                        amountUsd = uiState.netCashProfitUsd,
                        bcvRate = bcvRate,
                        usdFontSize = 24.sp,
                        bsFontSize = 12.sp,
                        usdColor = if (uiState.netCashProfitUsd >= 0) HealthyGreen else DangerRed,
                        horizontalAlignment = Alignment.End
                    )
                }
            }
        }

        // Tarjeta separada de Mano de obra acumulada
        item {
            MigajaCard(
                containerColor = SoftCreamSurface,
                borderColor = CaramelAccent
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
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(CookieGold.copy(alpha = 0.4f))
                                .border(1.dp, EspressoBrown, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Engineering,
                                contentDescription = null,
                                tint = EspressoBrown
                            )
                        }
                        Column {
                            Text(
                                text = "Mano de obra acumulada",
                                style = MaterialTheme.typography.titleSmall,
                                color = EspressoBrown
                            )
                            Text(
                                text = "Pago por tu trabajo al hornear (aparte de la ganancia)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedCocoa
                            )
                        }
                    }
                    DualCurrencyAmount(
                        amountUsd = uiState.accumulatedLaborUsd,
                        bcvRate = bcvRate,
                        usdFontSize = 19.sp,
                        bsFontSize = 11.sp,
                        usdColor = CaramelAccent,
                        horizontalAlignment = Alignment.End
                    )
                }
            }
        }

        // Botones rápidos: Registrar venta / gasto extra
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onOpenRecordSale,
                    colors = ButtonDefaults.buttonColors(containerColor = HealthyGreen),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("cash_add_sale_button")
                ) {
                    Icon(Icons.Filled.PointOfSale, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Registrar venta", style = MaterialTheme.typography.labelLarge)
                }

                Button(
                    onClick = onOpenRecordExpense,
                    colors = ButtonDefaults.buttonColors(containerColor = EspressoBrown),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("cash_add_expense_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Gasto extra", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        // 3 métricas clave visuales
        item {
            Text(
                text = "3 métricas clave",
                style = MaterialTheme.typography.titleMedium,
                color = EspressoBrown,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // 1. Receta más rentable
                val bestRecipe = uiState.mostProfitableRecipe
                MigajaCard(containerColor = HealthyGreenContainer, borderColor = HealthyGreen) {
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
                            Icon(Icons.Filled.Star, contentDescription = null, tint = HealthyGreen)
                            Column {
                                Text("Receta más rentable", style = MaterialTheme.typography.labelMedium, color = MutedCocoa)
                                Text(
                                    text = bestRecipe?.recipeName ?: "Crea una receta para medir",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = EspressoBrown
                                )
                            }
                        }
                        if (bestRecipe != null) {
                            DualCurrencyAmount(
                                amountUsd = bestRecipe.estimatedProfitUsd,
                                bcvRate = bcvRate,
                                usdFontSize = 16.sp,
                                bsFontSize = 11.sp,
                                usdColor = HealthyGreen,
                                horizontalAlignment = Alignment.End
                            )
                        }
                    }
                }

                // 2. Ingrediente en el que más se gasta
                val topIng = uiState.topSpentIngredient
                MigajaCard {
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
                            Icon(Icons.Filled.Inventory2, contentDescription = null, tint = CaramelAccent)
                            Column {
                                Text(
                                    text = if (topIng?.isEstimatedFromInventory == true) {
                                        "Insumo de mayor valor actual"
                                    } else {
                                        "Ingrediente en el que más gastas"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MutedCocoa
                                )
                                Text(
                                    text = topIng?.ingredientName ?: "Sin compras registradas",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = EspressoBrown
                                )
                            }
                        }
                        if (topIng != null) {
                            DualCurrencyAmount(
                                amountUsd = topIng.totalSpentUsd,
                                bcvRate = bcvRate,
                                usdFontSize = 16.sp,
                                bsFontSize = 11.sp,
                                horizontalAlignment = Alignment.End
                            )
                        }
                    }
                }

                // 3. Alerta de margen si algún insumo subió de costo
                val priceInc = uiState.priceIncreaseMetric
                MigajaCard(
                    containerColor = if (priceInc != null) AlertAmberContainer else MaterialTheme.colorScheme.surface,
                    borderColor = if (priceInc != null) AlertAmber else HealthyGreen
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (priceInc != null) Icons.Filled.WarningAmber else Icons.Filled.TrendingUp,
                            contentDescription = null,
                            tint = if (priceInc != null) AlertAmber else HealthyGreen
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Alerta de margen por inflación",
                                style = MaterialTheme.typography.labelMedium,
                                color = MutedCocoa
                            )
                            Text(
                                text = if (priceInc != null) {
                                    "${priceInc.ingredientName} subió +${priceInc.increasePercent.toInt()}%" +
                                        (priceInc.affectedRecipeName?.let { " (revisa $it)" } ?: "")
                                } else {
                                    "Tus márgenes están saludables. Ningún insumo ha subido de precio."
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = EspressoBrown
                            )
                        }
                    }
                }
            }
        }

        // Movimientos de caja
        item {
            Text(
                text = "Movimientos recientes (${uiState.cashEntries.size})",
                style = MaterialTheme.typography.titleMedium,
                color = EspressoBrown,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        if (uiState.cashEntries.isEmpty()) {
            item {
                CookieEmptyState(
                    title = "Tu caja está en blanco",
                    subtitle = "Registra tu primera venta de galletas o un gasto de empaques/gas usando los botones de arriba."
                )
            }
        } else {
            items(uiState.cashEntries, key = { it.id }) { entry ->
                CashEntryRowCard(
                    entry = entry,
                    onDelete = { onDeleteEntry(entry.id) }
                )
            }
        }
    }
}

@Composable
private fun CashEntryRowCard(
    entry: CashEntryEntity,
    onDelete: () -> Unit
) {
    val color = when (entry.type) {
        CashEntryType.SALE -> HealthyGreen
        CashEntryType.LABOR_ACCRUAL -> CaramelAccent
        CashEntryType.INGREDIENT_PURCHASE, CashEntryType.EXTRA_EXPENSE -> DangerRed
    }
    MigajaCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.14f))
                    .border(1.dp, color, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.ReceiptLong,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = EspressoBrown
                )
                Text(
                    text = "${entry.categoryLabel} · ${CurrencyFormatter.formatDateTime(entry.timestamp)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedCocoa
                )
                Text(
                    text = "BCV guardado: Bs. ${String.format(java.util.Locale.US, "%.2f", entry.bcvRateSnapshot)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedCocoa
                )
            }
            DualCurrencyAmount(
                amountUsd = entry.amountUsd,
                bcvRate = entry.bcvRateSnapshot, // Tasa histórica congelada!
                usdFontSize = 16.sp,
                bsFontSize = 11.sp,
                usdColor = color,
                horizontalAlignment = Alignment.End
            )
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = "Eliminar movimiento",
                    tint = MutedCocoa,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecordCashDialog(
    initialIsSale: Boolean,
    recipes: List<RecipeCostBreakdown>,
    bcvRate: Double,
    onDismiss: () -> Unit,
    onConfirm: (
        type: CashEntryType,
        title: String,
        category: String,
        amountUsd: Double,
        recipeId: Long?,
        recipeName: String?
    ) -> Unit
) {
    var isSale by remember(initialIsSale) { mutableStateOf(initialIsSale) }
    var selectedRecipe by remember { mutableStateOf<RecipeCostBreakdown?>(recipes.firstOrNull()) }
    var selectedExpenseCategory by remember { mutableStateOf("Empaques") }
    var titleText by remember(initialIsSale) {
        mutableStateOf(
            if (initialIsSale && recipes.isNotEmpty()) {
                "Venta: ${recipes.first().recipeName}"
            } else if (initialIsSale) {
                "Venta de postres"
            } else {
                "Compra de empaques"
            }
        )
    }
    var amountText by remember(initialIsSale) {
        mutableStateOf(
            if (initialIsSale && recipes.isNotEmpty()) {
                String.format(java.util.Locale.US, "%.2f", recipes.first().suggestedBatchPriceUsd)
            } else {
                "5.00"
            }
        )
    }
    var inputInBs by remember { mutableStateOf(false) }

    val rawVal = amountText.replace(',', '.').toDoubleOrNull() ?: 0.0
    val usdAmount = if (inputInBs) rawVal / bcvRate.coerceAtLeast(1.0) else rawVal
    val isValid = titleText.isNotBlank() && usdAmount > 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = if (isSale) "Registrar venta" else "Registrar gasto extra",
                style = MaterialTheme.typography.titleLarge,
                color = EspressoBrown
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            isSale = true
                            selectedRecipe?.let {
                                titleText = "Venta: ${it.recipeName}"
                                amountText = String.format(java.util.Locale.US, "%.2f", it.suggestedBatchPriceUsd)
                                inputInBs = false
                            }
                        },
                        border = BorderStroke(1.5.dp, if (isSale) HealthyGreen else WarmSandBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Venta (+)", color = if (isSale) HealthyGreen else MutedCocoa, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            isSale = false
                            titleText = "Gasto: $selectedExpenseCategory"
                        },
                        border = BorderStroke(1.5.dp, if (!isSale) DangerRed else WarmSandBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Gasto (-)", color = if (!isSale) DangerRed else MutedCocoa, fontWeight = FontWeight.Bold)
                    }
                }

                if (isSale && recipes.isNotEmpty()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        recipes.take(4).forEach { r ->
                            FilterChip(
                                selected = selectedRecipe?.recipeId == r.recipeId,
                                onClick = {
                                    selectedRecipe = r
                                    titleText = "Venta: ${r.recipeName}"
                                    amountText = String.format(
                                        java.util.Locale.US,
                                        "%.2f",
                                        if (inputInBs) r.suggestedBatchPriceUsd * bcvRate else r.suggestedBatchPriceUsd
                                    )
                                },
                                label = { Text(r.recipeName, maxLines = 1) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EspressoBrown,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }
                } else if (!isSale) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Empaques", "Gas", "Delivery", "Electricidad", "Otro").forEach { cat ->
                            FilterChip(
                                selected = selectedExpenseCategory == cat,
                                onClick = {
                                    selectedExpenseCategory = cat
                                    titleText = "Gasto: $cat"
                                },
                                label = { Text(cat) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EspressoBrown,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = titleText,
                    onValueChange = { titleText = it },
                    label = { Text("Descripción") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { inputInBs = false },
                        border = BorderStroke(1.5.dp, if (!inputInBs) EspressoBrown else WarmSandBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Monto en $", color = EspressoBrown)
                    }
                    OutlinedButton(
                        onClick = { inputInBs = true },
                        border = BorderStroke(1.5.dp, if (inputInBs) EspressoBrown else WarmSandBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Monto en Bs.", color = EspressoBrown)
                    }
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text(if (inputInBs) "Monto en Bolívares" else "Monto en Dólares") },
                    prefix = { Text(if (inputInBs) "Bs. " else "$") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = if (inputInBs) {
                        "Se guardará como ${CurrencyFormatter.formatUsd(usdAmount)} (BCV: Bs. $bcvRate)"
                    } else {
                        "Equivale hoy a ${CurrencyFormatter.formatBs(usdAmount, bcvRate)}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedCocoa
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(
                        if (isSale) CashEntryType.SALE else CashEntryType.EXTRA_EXPENSE,
                        titleText,
                        if (isSale) "Venta" else selectedExpenseCategory,
                        usdAmount,
                        if (isSale) selectedRecipe?.recipeId else null,
                        if (isSale) selectedRecipe?.recipeName else null
                    )
                },
                enabled = isValid,
                colors = ButtonDefaults.buttonColors(containerColor = if (isSale) HealthyGreen else EspressoBrown),
                modifier = Modifier.testTag("confirm_cash_entry_button")
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = MutedCocoa)
            }
        }
    )
}
