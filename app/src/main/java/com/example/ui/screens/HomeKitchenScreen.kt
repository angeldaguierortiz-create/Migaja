package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cookie
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.IngredientEntity
import com.example.domain.RecipeCostBreakdown
import com.example.ui.KitchenAlert
import com.example.ui.MigajaUiState
import com.example.ui.components.CookieEmptyState
import com.example.ui.components.DualCurrencyAmount
import com.example.ui.components.MigajaCard
import com.example.ui.theme.AlertAmber
import com.example.ui.theme.AlertAmberContainer
import com.example.ui.theme.CaramelAccent
import com.example.ui.theme.CookieGold
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerRedContainer
import com.example.ui.theme.EspressoBrown
import com.example.ui.theme.HealthyGreen
import com.example.ui.theme.MutedCocoa
import com.example.ui.theme.SoftCreamSurface

@Composable
fun HomeKitchenScreen(
    uiState: MigajaUiState,
    onOpenRecipe: (Long) -> Unit,
    onGoToRecipes: () -> Unit,
    onRestockIngredient: (IngredientEntity) -> Unit,
    onShareBackup: () -> Unit,
    onDismissBackupBanner: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bcvRate = uiState.prefs.bcvRate
    val showBackupBanner = uiState.prefs.hasUserActivity && !uiState.prefs.backupBannerDismissed

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Tu cocina",
                    style = MaterialTheme.typography.headlineMedium,
                    color = EspressoBrown
                )
                Text(
                    text = "Resumen del mes y lo que necesitas hornear hoy",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedCocoa
                )
            }
        }

        // Banner suave descartable tras primera actividad
        if (showBackupBanner) {
            item {
                AnimatedVisibility(visible = true) {
                    MigajaCard(
                        containerColor = SoftCreamSurface,
                        borderColor = CaramelAccent
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Tus datos están en este teléfono",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = EspressoBrown
                                )
                                Text(
                                    text = "Todo funciona sin internet ni cuenta. Si quieres, exporta una copia rápida por WhatsApp o correo.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedCocoa
                                )
                                OutlinedButton(
                                    onClick = onShareBackup,
                                    border = BorderStroke(1.dp, EspressoBrown),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("home_share_backup_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Share,
                                        contentDescription = null,
                                        tint = EspressoBrown,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Exportar copia", color = EspressoBrown)
                                }
                            }
                            IconButton(
                                onClick = onDismissBackupBanner,
                                modifier = Modifier.testTag("home_dismiss_banner_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Cerrar aviso",
                                    tint = MutedCocoa
                                )
                            }
                        }
                    }
                }
            }
        }

        // Resumen del mes en $ y Bs.
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MigajaCard(
                    modifier = Modifier.weight(1f),
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.TrendingUp,
                            contentDescription = null,
                            tint = if (uiState.monthlyProfitUsd >= 0) HealthyGreen else DangerRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Ganancia del mes",
                            style = MaterialTheme.typography.labelMedium,
                            color = MutedCocoa
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    DualCurrencyAmount(
                        amountUsd = uiState.monthlyProfitUsd,
                        bcvRate = bcvRate,
                        usdFontSize = 22.sp,
                        bsFontSize = 12.sp,
                        usdColor = if (uiState.monthlyProfitUsd >= 0) HealthyGreen else DangerRed
                    )
                }

                MigajaCard(
                    modifier = Modifier.weight(1f),
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Inventory2,
                            contentDescription = null,
                            tint = CaramelAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Gasto insumos",
                            style = MaterialTheme.typography.labelMedium,
                            color = MutedCocoa
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    DualCurrencyAmount(
                        amountUsd = uiState.monthlyIngredientSpendUsd,
                        bcvRate = bcvRate,
                        usdFontSize = 22.sp,
                        bsFontSize = 12.sp,
                        usdColor = EspressoBrown
                    )
                }
            }
        }

        // Máximo 2 alertas accionables
        if (uiState.homeAlerts.isNotEmpty()) {
            item {
                Text(
                    text = "Alertas de tu cocina",
                    style = MaterialTheme.typography.titleMedium,
                    color = EspressoBrown,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            items(uiState.homeAlerts) { alert ->
                AlertActionCard(
                    alert = alert,
                    onAction = {
                        when (alert) {
                            is KitchenAlert.LowStock -> onRestockIngredient(alert.ingredient)
                            is KitchenAlert.MarginWarning -> onOpenRecipe(alert.recipeId)
                        }
                    }
                )
            }
        }

        // Accesos rápidos a recetas recientes
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recetas listas para hornear",
                    style = MaterialTheme.typography.titleMedium,
                    color = EspressoBrown
                )
                androidx.compose.material3.TextButton(onClick = onGoToRecipes) {
                    Text("Ver todas", color = CaramelAccent, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (uiState.recipeBreakdowns.isEmpty()) {
            item {
                CookieEmptyState(
                    title = "Aún no tienes recetas",
                    subtitle = "Crea tu primera receta para ver costos, escalador de tandas y precio sugerido.",
                    actionLabel = "Ir a Recetas",
                    onActionClick = onGoToRecipes
                )
            }
        } else {
            items(uiState.recipeBreakdowns.take(4), key = { it.recipeId }) { recipe ->
                QuickRecipeCard(
                    breakdown = recipe,
                    bcvRate = bcvRate,
                    onClick = { onOpenRecipe(recipe.recipeId) }
                )
            }
        }
    }
}

@Composable
private fun AlertActionCard(
    alert: KitchenAlert,
    onAction: () -> Unit
) {
    val bg = if (alert.isCritical) DangerRedContainer else AlertAmberContainer
    val border = if (alert.isCritical) DangerRed else AlertAmber
    val actionLabel = when (alert) {
        is KitchenAlert.LowStock -> "Reponer"
        is KitchenAlert.MarginWarning -> "Revisar"
    }

    MigajaCard(
        containerColor = bg,
        borderColor = border,
        onClick = onAction
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.WarningAmber,
                contentDescription = null,
                tint = border,
                modifier = Modifier.size(26.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = alert.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = EspressoBrown
                )
                Text(
                    text = alert.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedCocoa
                )
            }
            Button(
                onClick = onAction,
                colors = ButtonDefaults.buttonColors(containerColor = border),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(actionLabel, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun QuickRecipeCard(
    breakdown: RecipeCostBreakdown,
    bcvRate: Double,
    onClick: () -> Unit
) {
    MigajaCard(
        onClick = onClick,
        modifier = Modifier.testTag("home_recipe_card_${breakdown.recipeId}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(CookieGold.copy(alpha = 0.35f))
                    .border(1.5.dp, EspressoBrown, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Cookie,
                    contentDescription = null,
                    tint = EspressoBrown,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = breakdown.recipeName,
                    style = MaterialTheme.typography.titleMedium,
                    color = EspressoBrown,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Rinde ${breakdown.baseYield} ${breakdown.yieldUnitName} · Toca para escalar",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedCocoa
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "Precio sug.",
                    style = MaterialTheme.typography.labelSmall,
                    color = CaramelAccent
                )
                DualCurrencyAmount(
                    amountUsd = breakdown.suggestedUnitPriceUsd,
                    bcvRate = bcvRate,
                    usdFontSize = 16.sp,
                    bsFontSize = 11.sp,
                    horizontalAlignment = Alignment.End
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Abrir receta",
                tint = EspressoBrown,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
