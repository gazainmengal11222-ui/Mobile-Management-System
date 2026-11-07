package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppScreen
import com.example.ui.AppUiState
import com.example.ui.AppViewModel
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StaggeredEntranceBox
import com.example.ui.components.SwitchCircleButton
import com.example.ui.components.rememberAnimatedInt
import com.example.ui.components.rememberAnimatedLong
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LocalAppColors
import com.example.ui.theme.SohailPalette
import kotlin.math.max

@Composable
fun ReportsScreen(
    uiState: AppUiState,
    onBackClick: () -> Unit,
    onNavigate: (AppScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val totalStockValue = uiState.stockItems.sumOf { it.price }
    val totalStockCount = uiState.stockItems.size
    val ptaCount = uiState.stockItems.count { it.sim.contains("PTA", ignoreCase = true) && !it.sim.contains("Non", ignoreCase = true) }
    val nonPtaCount = uiState.stockItems.count { it.sim.contains("Non-PTA", ignoreCase = true) }
    val jvCount = uiState.stockItems.count { it.sim.contains("JV", ignoreCase = true) }

    val animTotalProfit = rememberAnimatedLong(uiState.totalProfit, enabled = uiState.animationsEnabled)
    val animTotalSales = rememberAnimatedLong(uiState.totalSales, enabled = uiState.animationsEnabled)
    val animTotalStockValue = rememberAnimatedLong(totalStockValue, enabled = uiState.animationsEnabled)
    val animSalesCount = rememberAnimatedInt(uiState.salesCount, enabled = uiState.animationsEnabled)
    val animStockCount = rememberAnimatedInt(totalStockCount, enabled = uiState.animationsEnabled)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 24.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        // Top Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SwitchCircleButton(
                icon = {
                    Canvas(modifier = Modifier.size(16.dp)) {
                        drawLine(
                            color = colors.txt,
                            start = Offset(size.width * 0.65f, size.height * 0.2f),
                            end = Offset(size.width * 0.35f, size.height * 0.5f),
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = colors.txt,
                            start = Offset(size.width * 0.35f, size.height * 0.5f),
                            end = Offset(size.width * 0.65f, size.height * 0.8f),
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                },
                onClick = onBackClick,
                testTag = "reports_back_button"
            )

            Column {
                Text(
                    text = "Reports",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.txt,
                    lineHeight = 24.sp
                )
                Text(
                    text = "Sales, profit & inventory summary",
                    fontSize = 11.sp,
                    color = colors.sub,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }

        // Net Profit Hero Card
        StaggeredEntranceBox(index = 0, enabled = uiState.animationsEnabled) {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SectionHeader(text = "NET PROFIT")
                    Text(
                        text = "PKR ${AppViewModel.formatCompactPrice(animTotalProfit)}",
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.txt,
                        fontFamily = InterFontFamily
                    )
                    Text(
                        text = "$animSalesCount completed deals · $animStockCount phones in stock",
                        fontSize = 11.5.sp,
                        color = colors.sub
                    )
                }
            }
        }

        // 2-Column Financial Metrics
        StaggeredEntranceBox(index = 1, enabled = uiState.animationsEnabled) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlassCard(
                    modifier = Modifier.weight(1f),
                    cornerRadius = 22.dp,
                    contentPadding = PaddingValues(14.dp),
                    onClick = { onNavigate(AppScreen.SELL) }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        SectionHeader(text = "TOTAL SALES")
                        Text(
                            text = "PKR ${AppViewModel.formatCompactPrice(animTotalSales)}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.txt,
                            fontFamily = InterFontFamily
                        )
                        Text(
                            text = "$animSalesCount sold",
                            fontSize = 11.sp,
                            color = colors.sub
                        )
                    }
                }

                GlassCard(
                    modifier = Modifier.weight(1f),
                    cornerRadius = 22.dp,
                    contentPadding = PaddingValues(14.dp),
                    onClick = { onNavigate(AppScreen.STOCK) }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        SectionHeader(text = "STOCK VALUE")
                        Text(
                            text = "PKR ${AppViewModel.formatCompactPrice(animTotalStockValue)}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.txt,
                            fontFamily = InterFontFamily
                        )
                        Text(
                            text = "$animStockCount units",
                            fontSize = 11.sp,
                            color = colors.sub
                        )
                    }
                }
            }
        }

        // Inventory Breakdown Card
        StaggeredEntranceBox(index = 2, enabled = uiState.animationsEnabled) {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(text = "STOCK BREAKDOWN BY SIM STATUS")

                    val denom = max(1, totalStockCount).toFloat()
                    ReportSimRow(
                        dotColor = SohailPalette.DotPta,
                        label = "PTA Approved",
                        count = ptaCount,
                        fraction = ptaCount / denom,
                        animationsEnabled = uiState.animationsEnabled
                    )
                    ReportSimRow(
                        dotColor = SohailPalette.DotNonPta,
                        label = "Non-PTA",
                        count = nonPtaCount,
                        fraction = nonPtaCount / denom,
                        animationsEnabled = uiState.animationsEnabled
                    )
                    ReportSimRow(
                        dotColor = SohailPalette.DotJv,
                        label = "JV",
                        count = jvCount,
                        fraction = jvCount / denom,
                        animationsEnabled = uiState.animationsEnabled
                    )
                }
            }
        }
    }
}

@Composable
private fun ReportSimRow(
    dotColor: androidx.compose.ui.graphics.Color,
    label: String,
    count: Int,
    fraction: Float = 0f,
    animationsEnabled: Boolean = true
) {
    val colors = LocalAppColors.current
    val animCount = rememberAnimatedInt(count, enabled = animationsEnabled)
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        started = true
    }
    val safeFraction = if (count > 0) fraction.coerceIn(0.06f, 1f) else 0f
    val animFraction by animateFloatAsState(
        targetValue = if (!animationsEnabled || started) safeFraction else 0f,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow),
        label = "reportSimProgress"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.kb)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = label,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.txt
                )
            }
            Text(
                text = "$animCount phones",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = colors.txt
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(99.dp))
                .background(colors.bd)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animFraction)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(99.dp))
                    .background(dotColor)
            )
        }
    }
}
