package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Cookie
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.MigajaCard
import com.example.ui.theme.CaramelAccent
import com.example.ui.theme.CookieGold
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.EspressoBrown
import com.example.ui.theme.HealthyGreen
import com.example.ui.theme.MutedCocoa
import com.example.ui.theme.SoftCreamSurface
import kotlinx.coroutines.launch

private data class OnboardingPage(
    val stepTitle: String,
    val description: String,
    val highlightPill: String,
    val icon: ImageVector,
    val showFullLogo: Boolean = false
)

@Composable
fun OnboardingScreen(
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pages = listOf(
        OnboardingPage(
            stepTitle = "1. Qué cuesta",
            description = "Escribe tus recetas con tazas o cucharadas. Migaja calcula el costo exacto en $ y Bs. según la tasa BCV del día.",
            highlightPill = "Tasa BCV siempre al día",
            icon = Icons.Filled.Calculate,
            showFullLogo = true
        ),
        OnboardingPage(
            stepTitle = "2. Cuánto rinde",
            description = "¿Te pidieron el doble de galletas? Escala cualquier tanda en un toque y descuenta los ingredientes de tu almacén.",
            highlightPill = "Escalador x0.5 · x1 · x2 · x3",
            icon = Icons.Filled.Cookie
        ),
        OnboardingPage(
            stepTitle = "3. Cuánto ganas",
            description = "Separa el pago por tu mano de obra de la ganancia real de tu negocio. Ya tienes una receta de ejemplo lista.",
            highlightPill = "¡Todo listo en 30 segundos!",
            icon = Icons.Filled.Savings
        )
    )

    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CreamBackground)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.migaja_ico),
                        contentDescription = "Galleta Migaja",
                        modifier = Modifier.size(32.dp)
                    )
                    Text(
                        text = "Bienvenido a Migaja",
                        style = MaterialTheme.typography.titleLarge,
                        color = EspressoBrown
                    )
                }

                TextButton(
                    onClick = onFinish,
                    modifier = Modifier.testTag("onboarding_skip_button")
                ) {
                    Text(
                        text = "Saltar",
                        color = MutedCocoa,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { pageIndex ->
                val page = pages[pageIndex]
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    MigajaCard(containerColor = MaterialTheme.colorScheme.surface) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp, horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            if (page.showFullLogo) {
                                Image(
                                    painter = painterResource(id = R.drawable.migaja_logo),
                                    contentDescription = "Migaja Desserts Factory",
                                    modifier = Modifier
                                        .size(160.dp)
                                        .clip(RoundedCornerShape(20.dp)),
                                    contentScale = ContentScale.Fit
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(110.dp)
                                        .clip(CircleShape)
                                        .background(SoftCreamSurface)
                                        .border(2.dp, EspressoBrown, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.migaja_ico),
                                        contentDescription = null,
                                        modifier = Modifier.size(72.dp),
                                        contentScale = ContentScale.Fit
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (pageIndex == 2) HealthyGreen.copy(alpha = 0.14f) else CookieGold.copy(alpha = 0.35f),
                                border = BorderStroke(1.dp, EspressoBrown.copy(alpha = 0.3f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = page.icon,
                                        contentDescription = null,
                                        tint = if (pageIndex == 2) HealthyGreen else CaramelAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = page.highlightPill,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = EspressoBrown
                                    )
                                }
                            }

                            Text(
                                text = page.stepTitle,
                                style = MaterialTheme.typography.headlineMedium,
                                color = EspressoBrown,
                                textAlign = TextAlign.Center
                            )

                            Text(
                                text = page.description,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MutedCocoa,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(pages.size) { idx ->
                        val active = pagerState.currentPage == idx
                        Box(
                            modifier = Modifier
                                .height(10.dp)
                                .width(if (active) 26.dp else 10.dp)
                                .clip(CircleShape)
                                .background(if (active) EspressoBrown else CookieGold)
                        )
                    }
                }

                val isLastPage = pagerState.currentPage == pages.lastIndex
                Button(
                    onClick = {
                        if (isLastPage) {
                            onFinish()
                        } else {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag(if (isLastPage) "onboarding_start_button" else "onboarding_next_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EspressoBrown,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(
                        text = if (isLastPage) "Empezar a hornear" else "Siguiente",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = if (isLastPage) Icons.Filled.Cookie else Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null
                    )
                }
            }
        }
    }
}
