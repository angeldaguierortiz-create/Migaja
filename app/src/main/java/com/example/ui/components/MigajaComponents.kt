package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cookie
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.CurrencyFormatter
import com.example.ui.MigajaTab
import com.example.ui.theme.AlertAmber
import com.example.ui.theme.AlertAmberContainer
import com.example.ui.theme.CaramelAccent
import com.example.ui.theme.CookieGold
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.DangerRed
import com.example.ui.theme.EspressoBrown
import com.example.ui.theme.HealthyGreen
import com.example.ui.theme.HealthyGreenContainer
import com.example.ui.theme.MutedCocoa
import com.example.ui.theme.SoftCreamSurface
import com.example.ui.theme.WarmSurface

/**
 * Regla estricta de doble moneda en toda la app:
 * USD ($) grande y en negrita arriba, Bolívares (Bs.) más pequeño y secundario debajo.
 */
@Composable
fun DualCurrencyAmount(
    amountUsd: Double,
    bcvRate: Double,
    modifier: Modifier = Modifier,
    usdFontSize: TextUnit = 20.sp,
    bsFontSize: TextUnit = 12.sp,
    usdColor: Color = MaterialTheme.colorScheme.onSurface,
    bsColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start
) {
    Column(
        modifier = modifier,
        horizontalAlignment = horizontalAlignment
    ) {
        Text(
            text = CurrencyFormatter.formatUsd(amountUsd),
            fontSize = usdFontSize,
            fontWeight = FontWeight.Bold,
            color = usdColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = CurrencyFormatter.formatBs(amountUsd, bcvRate),
            fontSize = bsFontSize,
            fontWeight = FontWeight.Medium,
            color = bsColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun MigajaCard(
    modifier: Modifier = Modifier,
    containerColor: Color = WarmSurface,
    borderColor: Color = EspressoBrown,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) Modifier.clip(shape).clickable(onClick = onClick) else Modifier
            ),
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.5.dp, borderColor),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun MigajaTopBar(
    bcvRate: Double,
    isSyncingBcv: Boolean,
    isManualOverride: Boolean,
    onEditBcvClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = CreamBackground,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.migaja_ico),
                        contentDescription = "Logo de galleta Migaja",
                        modifier = Modifier.size(36.dp),
                        contentScale = ContentScale.Fit
                    )
                    Column {
                        Text(
                            text = "Migaja",
                            style = MaterialTheme.typography.headlineSmall,
                            color = EspressoBrown
                        )
                        Text(
                            text = "DESSERTS FACTORY",
                            style = MaterialTheme.typography.labelSmall,
                            color = CaramelAccent,
                            letterSpacing = 1.2.sp
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onEditBcvClick)
                        .testTag("bcv_rate_pill"),
                    shape = RoundedCornerShape(50),
                    color = if (isManualOverride) AlertAmberContainer else SoftCreamSurface,
                    border = BorderStroke(1.5.dp, EspressoBrown)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (isSyncingBcv) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 2.dp,
                                color = CaramelAccent
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.CurrencyExchange,
                                contentDescription = "Tasa BCV",
                                tint = if (isManualOverride) AlertAmber else CaramelAccent,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = CurrencyFormatter.formatBcvRate(bcvRate),
                            style = MaterialTheme.typography.labelMedium,
                            color = EspressoBrown,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = null,
                            tint = MutedCocoa,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(EspressoBrown.copy(alpha = 0.14f))
            )
        }
    }
}

@Composable
fun BcvRateEditDialog(
    currentRate: Double,
    isManualOverride: Boolean,
    lastSyncTimestamp: Long?,
    isSyncing: Boolean,
    syncError: String?,
    onSyncOfficial: () -> Unit,
    onDismiss: () -> Unit,
    onConfirmManual: (Double) -> Unit
) {
    var input by remember(currentRate) {
        mutableStateOf(String.format(java.util.Locale.US, "%.2f", currentRate))
    }
    val parsed = input.replace(',', '.').toDoubleOrNull()
    val isValid = parsed != null && parsed > 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WarmSurface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.CurrencyExchange,
                    contentDescription = null,
                    tint = CaramelAccent
                )
                Text(
                    text = "Tasa BCV del día",
                    style = MaterialTheme.typography.titleLarge,
                    color = EspressoBrown
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val statusText = when {
                    isManualOverride -> "Modo manual activo · Toca sincronizar para volver al BCV oficial"
                    lastSyncTimestamp != null -> "BCV oficial · Actualizado ${CurrencyFormatter.formatDateTime(lastSyncTimestamp)}"
                    else -> "Sincroniza automáticamente al abrir o escribe una tasa"
                }
                val statusBg = when {
                    isManualOverride -> AlertAmberContainer
                    lastSyncTimestamp != null -> HealthyGreenContainer
                    else -> SoftCreamSurface
                }
                val statusBorder = when {
                    isManualOverride -> AlertAmber
                    lastSyncTimestamp != null -> HealthyGreen
                    else -> EspressoBrown.copy(alpha = 0.35f)
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = statusBg,
                    border = BorderStroke(1.dp, statusBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelMedium,
                        color = EspressoBrown,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }

                OutlinedButton(
                    onClick = onSyncOfficial,
                    enabled = !isSyncing,
                    border = BorderStroke(1.5.dp, EspressoBrown),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bcv_sync_official_button")
                ) {
                    if (isSyncing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = EspressoBrown
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Consultando BCV oficial...", color = EspressoBrown)
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Sync,
                            contentDescription = null,
                            tint = EspressoBrown,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Sincronizar BCV oficial", color = EspressoBrown, fontWeight = FontWeight.Bold)
                    }
                }

                if (!syncError.isNullOrBlank()) {
                    Text(
                        text = syncError,
                        style = MaterialTheme.typography.bodySmall,
                        color = DangerRed
                    )
                }

                Text(
                    text = "También puedes escribir otra tasa manualmente. Tus movimientos ya registrados conservan su tasa original.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedCocoa
                )

                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    label = { Text("Tasa manual (Bs. por 1 USD)") },
                    prefix = { Text("Bs. ") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    isError = !isValid,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bcv_rate_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (parsed != null) onConfirmManual(parsed) },
                enabled = isValid && !isSyncing,
                colors = ButtonDefaults.buttonColors(containerColor = EspressoBrown),
                modifier = Modifier.testTag("bcv_save_button")
            ) {
                Text("Guardar manual")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", color = MutedCocoa)
            }
        }
    )
}

@Composable
fun MigajaBottomBarWithFab(
    currentTab: MigajaTab,
    onTabSelected: (MigajaTab) -> Unit,
    onCenterFabClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.Transparent)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter),
            color = WarmSurface,
            shadowElevation = 10.dp,
            border = BorderStroke(1.dp, EspressoBrown.copy(alpha = 0.2f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .height(68.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                BottomNavItem(
                    tab = MigajaTab.HOME,
                    selected = currentTab == MigajaTab.HOME,
                    selectedIcon = Icons.Filled.Home,
                    unselectedIcon = Icons.Outlined.Home,
                    onClick = { onTabSelected(MigajaTab.HOME) }
                )
                BottomNavItem(
                    tab = MigajaTab.RECIPES,
                    selected = currentTab == MigajaTab.RECIPES,
                    selectedIcon = Icons.Filled.MenuBook,
                    unselectedIcon = Icons.Outlined.MenuBook,
                    onClick = { onTabSelected(MigajaTab.RECIPES) }
                )

                // Espacio central para el botón flotante +
                Spacer(modifier = Modifier.width(64.dp))

                BottomNavItem(
                    tab = MigajaTab.PANTRY,
                    selected = currentTab == MigajaTab.PANTRY,
                    selectedIcon = Icons.Filled.Inventory2,
                    unselectedIcon = Icons.Outlined.Inventory2,
                    onClick = { onTabSelected(MigajaTab.PANTRY) }
                )
                BottomNavItem(
                    tab = MigajaTab.CASH,
                    selected = currentTab == MigajaTab.CASH,
                    selectedIcon = Icons.Filled.Payments,
                    unselectedIcon = Icons.Outlined.Payments,
                    onClick = { onTabSelected(MigajaTab.CASH) }
                )
            }
        }

        FloatingActionButton(
            onClick = onCenterFabClick,
            shape = CircleShape,
            containerColor = EspressoBrown,
            contentColor = Color.White,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-18).dp)
                .size(58.dp)
                .border(3.dp, CookieGold, CircleShape)
                .testTag("center_quick_action_fab")
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "Acción rápida",
                modifier = Modifier.size(30.dp)
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    tab: MigajaTab,
    selected: Boolean,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag("nav_tab_${tab.name.lowercase()}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(if (selected) CookieGold.copy(alpha = 0.35f) else Color.Transparent)
                .padding(horizontal = 12.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (selected) selectedIcon else unselectedIcon,
                contentDescription = tab.label,
                tint = if (selected) EspressoBrown else MutedCocoa,
                modifier = Modifier.size(22.dp)
            )
        }
        Text(
            text = tab.label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) EspressoBrown else MutedCocoa
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickActionBottomSheet(
    onDismiss: () -> Unit,
    onBakeBatch: () -> Unit,
    onBuyIngredient: () -> Unit,
    onRecordCash: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = CreamBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "¿Qué vas a hacer hoy?",
                style = MaterialTheme.typography.headlineSmall,
                color = EspressoBrown
            )
            QuickActionRow(
                icon = Icons.Filled.Cookie,
                title = "Hornear tanda",
                subtitle = "Elige una receta, escala unidades y descuenta insumos",
                accent = CookieGold,
                tag = "quick_action_bake",
                onClick = {
                    onDismiss()
                    onBakeBatch()
                }
            )
            QuickActionRow(
                icon = Icons.Filled.ShoppingBag,
                title = "Comprar insumo",
                subtitle = "Repón stock en tu almacén y actualiza su costo real",
                accent = CaramelAccent.copy(alpha = 0.25f),
                tag = "quick_action_buy",
                onClick = {
                    onDismiss()
                    onBuyIngredient()
                }
            )
            QuickActionRow(
                icon = Icons.Filled.Payments,
                title = "Registrar venta o gasto",
                subtitle = "Suma ingresos por pedidos o gastos de empaque y gas",
                accent = SoftCreamSurface,
                tag = "quick_action_cash",
                onClick = {
                    onDismiss()
                    onRecordCash()
                }
            )
        }
    }
}

@Composable
private fun QuickActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    tag: String,
    onClick: () -> Unit
) {
    MigajaCard(
        onClick = onClick,
        modifier = Modifier.testTag(tag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(accent)
                    .border(1.dp, EspressoBrown, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = EspressoBrown,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = EspressoBrown
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedCocoa
                )
            }
        }
    }
}

@Composable
fun CookieEmptyState(
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    MigajaCard(
        modifier = modifier,
        containerColor = WarmSurface,
        borderColor = EspressoBrown.copy(alpha = 0.4f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.migaja_ico),
                contentDescription = "Galleta Migaja",
                modifier = Modifier.size(64.dp),
                contentScale = ContentScale.Fit
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = EspressoBrown,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MutedCocoa,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onActionClick != null) {
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedButton(
                    onClick = onActionClick,
                    border = BorderStroke(1.5.dp, EspressoBrown),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = EspressoBrown)
                ) {
                    Text(actionLabel)
                }
            }
        }
    }
}
