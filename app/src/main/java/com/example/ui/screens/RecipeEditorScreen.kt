package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.HouseholdUnit
import com.example.data.local.IngredientEntity
import com.example.data.local.IngredientKind
import com.example.data.local.RecipeWithIngredients
import com.example.data.repository.RecipeIngredientDraft
import com.example.domain.UnitConverter
import com.example.ui.components.MigajaCard
import com.example.ui.theme.CaramelAccent
import com.example.ui.theme.DangerRed
import com.example.ui.theme.EspressoBrown
import com.example.ui.theme.MutedCocoa
import com.example.ui.theme.SoftCreamSurface

private class EditableIngredientRow(
    val keyId: Long,
    ingredientId: Long,
    quantityText: String,
    unit: HouseholdUnit
) {
    var ingredientId by mutableStateOf(ingredientId)
    var quantityText by mutableStateOf(quantityText)
    var unit by mutableStateOf(unit)
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RecipeEditorScreen(
    existingRecipe: RecipeWithIngredients?,
    allIngredients: List<IngredientEntity>,
    onBack: () -> Unit,
    onCreateIngredientOnFly: (
        name: String,
        kind: IngredientKind,
        initialStockBase: Double,
        minStockBase: Double,
        packagePriceUsd: Double,
        packageQtyBase: Double,
        onCreated: (Long) -> Unit
    ) -> Unit,
    onSaveRecipe: (
        recipeId: Long?,
        name: String,
        baseYield: Int,
        yieldUnitName: String,
        laborPercent: Double,
        marginPercent: Double,
        drafts: List<RecipeIngredientDraft>
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    var name by remember(existingRecipe?.recipe?.id) {
        mutableStateOf(existingRecipe?.recipe?.name ?: "")
    }
    var baseYieldText by remember(existingRecipe?.recipe?.id) {
        mutableStateOf((existingRecipe?.recipe?.baseYield ?: 12).toString())
    }
    var yieldUnitName by remember(existingRecipe?.recipe?.id) {
        mutableStateOf(existingRecipe?.recipe?.yieldUnitName ?: "galletas")
    }
    var laborPercentText by remember(existingRecipe?.recipe?.id) {
        mutableStateOf((existingRecipe?.recipe?.laborPercent ?: 30.0).toInt().toString())
    }
    var marginPercentText by remember(existingRecipe?.recipe?.id) {
        mutableStateOf((existingRecipe?.recipe?.profitMarginPercent ?: 45.0).toInt().toString())
    }

    var rowCounter by remember { mutableStateOf(1L) }
    val rows = remember(existingRecipe?.recipe?.id) {
        mutableStateListOf<EditableIngredientRow>().apply {
            if (existingRecipe != null && existingRecipe.items.isNotEmpty()) {
                existingRecipe.items.forEachIndexed { idx, item ->
                    add(
                        EditableIngredientRow(
                            keyId = idx + 1L,
                            ingredientId = item.ingredient.id,
                            quantityText = item.recipeIngredient.inputQuantity.toString().removeSuffix(".0"),
                            unit = item.recipeIngredient.inputUnit
                        )
                    )
                }
            } else if (allIngredients.isNotEmpty()) {
                val first = allIngredients.first()
                add(
                    EditableIngredientRow(
                        keyId = 1L,
                        ingredientId = first.id,
                        quantityText = "1",
                        unit = UnitConverter.availableUnitsFor(first.kind).first()
                    )
                )
            }
        }
    }

    var showNewIngredientDialog by remember { mutableStateOf(false) }
    var targetRowForNewIngredient by remember { mutableStateOf<EditableIngredientRow?>(null) }

    val parsedYield = (baseYieldText.toIntOrNull() ?: 0)
    val validDrafts = rows.mapNotNull { row ->
        val qty = row.quantityText.replace(',', '.').toDoubleOrNull() ?: 0.0
        if (qty > 0.0 && allIngredients.any { it.id == row.ingredientId }) {
            RecipeIngredientDraft(
                ingredientId = row.ingredientId,
                inputQuantity = qty,
                inputUnit = row.unit
            )
        } else null
    }
    val canSave = name.isNotBlank() && parsedYield > 0 && validDrafts.isNotEmpty()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Cancelar edición",
                        tint = EspressoBrown
                    )
                }
                Text(
                    text = if (existingRecipe == null) "Nueva receta" else "Editar receta",
                    style = MaterialTheme.typography.headlineSmall,
                    color = EspressoBrown
                )
            }
        }

        item {
            MigajaCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nombre de la receta (ej. Brownies)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("recipe_editor_name")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = baseYieldText,
                            onValueChange = { if (it.all(Char::isDigit)) baseYieldText = it },
                            label = { Text("Rinde (unidades)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = yieldUnitName,
                            onValueChange = { yieldUnitName = it },
                            label = { Text("Nombre unidad") },
                            placeholder = { Text("galletas") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = laborPercentText,
                            onValueChange = { if (it.all(Char::isDigit)) laborPercentText = it },
                            label = { Text("Mano de obra %") },
                            suffix = { Text("%") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = marginPercentText,
                            onValueChange = { if (it.all(Char::isDigit)) marginPercentText = it },
                            label = { Text("Ganancia %") },
                            suffix = { Text("%") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Ingredientes (${rows.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = EspressoBrown
                )
                TextButton(
                    onClick = {
                        targetRowForNewIngredient = null
                        showNewIngredientDialog = true
                    },
                    modifier = Modifier.testTag("recipe_create_ingredient_on_fly")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, tint = CaramelAccent)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Crear insumo nuevo", color = CaramelAccent, fontWeight = FontWeight.Bold)
                }
            }
        }

        itemsIndexed(rows, key = { _, row -> row.keyId }) { index, row ->
            val selectedIngredient = allIngredients.find { it.id == row.ingredientId } ?: allIngredients.firstOrNull()
            var expanded by remember { mutableStateOf(false) }

            MigajaCard(containerColor = SoftCreamSurface) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Ingrediente #${index + 1}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MutedCocoa
                    )
                    if (rows.size > 1) {
                        IconButton(onClick = { rows.removeAt(index) }) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "Quitar ingrediente",
                                tint = DangerRed
                            )
                        }
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = selectedIngredient?.name ?: "Selecciona un insumo",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Insumo del almacén") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        allIngredients.forEach { ing ->
                            DropdownMenuItem(
                                text = { Text("${ing.name} (${ing.kind.baseUnitShort})") },
                                onClick = {
                                    row.ingredientId = ing.id
                                    val validUnits = UnitConverter.availableUnitsFor(ing.kind)
                                    if (row.unit !in validUnits) {
                                        row.unit = validUnits.first()
                                    }
                                    expanded = false
                                }
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("+ Crear insumo nuevo...", fontWeight = FontWeight.Bold, color = CaramelAccent) },
                            onClick = {
                                expanded = false
                                targetRowForNewIngredient = row
                                showNewIngredientDialog = true
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = row.quantityText,
                    onValueChange = { row.quantityText = it },
                    label = { Text("Cantidad") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                if (selectedIngredient != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        HouseholdUnit.entries.forEach { unitOption ->
                            val isSelected = row.unit == unitOption
                            FilterChip(
                                selected = isSelected,
                                onClick = { row.unit = unitOption },
                                label = { Text(unitOption.shortLabel) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EspressoBrown,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }

                    val qtyVal = row.quantityText.replace(',', '.').toDoubleOrNull() ?: 0.0
                    val converted = UnitConverter.convertToBase(qtyVal, row.unit, selectedIngredient)
                    Text(
                        text = "Equivalencia interna en almacén: ${UnitConverter.formatBaseQuantity(converted, selectedIngredient.kind)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedCocoa,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }

        item {
            OutlinedButton(
                onClick = {
                    val defaultIng = allIngredients.firstOrNull()
                    if (defaultIng != null) {
                        rowCounter += 1L
                        rows.add(
                            EditableIngredientRow(
                                keyId = rowCounter + 100L,
                                ingredientId = defaultIng.id,
                                quantityText = "1",
                                unit = UnitConverter.availableUnitsFor(defaultIng.kind).first()
                            )
                        )
                    } else {
                        showNewIngredientDialog = true
                    }
                },
                border = BorderStroke(1.5.dp, EspressoBrown),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, tint = EspressoBrown)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Agregar otro ingrediente", color = EspressoBrown)
            }
        }

        item {
            Button(
                onClick = {
                    onSaveRecipe(
                        existingRecipe?.recipe?.id,
                        name,
                        parsedYield,
                        yieldUnitName,
                        laborPercentText.toDoubleOrNull() ?: 30.0,
                        marginPercentText.toDoubleOrNull() ?: 45.0,
                        validDrafts
                    )
                },
                enabled = canSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("save_recipe_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EspressoBrown)
            ) {
                Icon(Icons.Filled.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Guardar receta", style = MaterialTheme.typography.titleMedium)
            }
        }
    }

    if (showNewIngredientDialog) {
        NewIngredientQuickDialog(
            onDismiss = { showNewIngredientDialog = false },
            onConfirm = { ingName, kind, stock, minStock, pkgPrice, pkgQty ->
                showNewIngredientDialog = false
                onCreateIngredientOnFly(ingName, kind, stock, minStock, pkgPrice, pkgQty) { createdId ->
                    val targetRow = targetRowForNewIngredient
                    if (targetRow != null) {
                        targetRow.ingredientId = createdId
                        targetRow.unit = UnitConverter.availableUnitsFor(kind).first()
                    } else {
                        rowCounter += 1L
                        rows.add(
                            EditableIngredientRow(
                                keyId = rowCounter + 100L,
                                ingredientId = createdId,
                                quantityText = "1",
                                unit = UnitConverter.availableUnitsFor(kind).first()
                            )
                        )
                    }
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NewIngredientQuickDialog(
    onDismiss: () -> Unit,
    onConfirm: (
        name: String,
        kind: IngredientKind,
        initialStockBase: Double,
        minStockBase: Double,
        packagePriceUsd: Double,
        packageQtyBase: Double
    ) -> Unit
) {
    var ingName by remember { mutableStateOf("") }
    var kind by remember { mutableStateOf(IngredientKind.SOLID_G) }
    var packageQty by remember { mutableStateOf("1000") }
    var packagePriceUsd by remember { mutableStateOf("2.50") }
    var initialStock by remember { mutableStateOf("1000") }
    var minStock by remember { mutableStateOf("200") }

    val qtyNum = packageQty.replace(',', '.').toDoubleOrNull() ?: 0.0
    val priceNum = packagePriceUsd.replace(',', '.').toDoubleOrNull() ?: 0.0
    val stockNum = initialStock.replace(',', '.').toDoubleOrNull() ?: 0.0
    val minNum = minStock.replace(',', '.').toDoubleOrNull() ?: 0.0
    val isValid = ingName.isNotBlank() && qtyNum > 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = "Nuevo insumo",
                style = MaterialTheme.typography.titleLarge,
                color = EspressoBrown
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = ingName,
                    onValueChange = { ingName = it },
                    label = { Text("Nombre (ej. Harina de almendras)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IngredientKind.entries.forEach { k ->
                        FilterChip(
                            selected = kind == k,
                            onClick = {
                                kind = k
                                if (k == IngredientKind.UNIT) {
                                    packageQty = "12"
                                    initialStock = "12"
                                    minStock = "4"
                                } else {
                                    packageQty = "1000"
                                    initialStock = "1000"
                                    minStock = "200"
                                }
                            },
                            label = { Text(k.labelEs) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = packageQty,
                        onValueChange = { packageQty = it },
                        label = { Text("Presentación (${kind.baseUnitShort})") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = packagePriceUsd,
                        onValueChange = { packagePriceUsd = it },
                        label = { Text("Precio ($)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = initialStock,
                        onValueChange = { initialStock = it },
                        label = { Text("Stock actual (${kind.baseUnitShort})") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = minStock,
                        onValueChange = { minStock = it },
                        label = { Text("Mínimo alerta") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(ingName, kind, stockNum, minNum, priceNum, qtyNum)
                },
                enabled = isValid,
                colors = ButtonDefaults.buttonColors(containerColor = EspressoBrown)
            ) {
                Text("Crear insumo")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = MutedCocoa)
            }
        }
    )
}
