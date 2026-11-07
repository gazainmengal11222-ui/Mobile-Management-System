package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppScreen
import com.example.model.PhoneCatalog
import com.example.model.ReceiptType
import com.example.ui.AppUiState
import com.example.ui.AppViewModel
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.LaunchedEffect
import com.example.ui.components.ChevronRightIcon
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SelectionChip
import com.example.ui.components.SlidingFilterChipRow
import com.example.ui.components.SmallDeleteButton
import com.example.ui.components.StaggeredEntranceBox
import com.example.ui.components.SwitchCircleButton
import com.example.ui.components.rememberAnimatedInt
import com.example.ui.components.rememberAnimatedLong
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LocalAppColors
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.max

enum class AnalyticsSection(
    val title: String,
    val subtitle: String,
    val accentHex: Long,
    val testTag: String
) {
    HUB("Analytics", "Select a category to inspect live records", 0xFF246BFD, "analytics_hub"),
    SALES("Sales Analytics", "Sold mobiles, revenue, brands & average price", 0xFF2563EB, "analytics_option_sales"),
    PURCHASES("Purchase Analytics", "Purchased mobiles, cost trends & suppliers", 0xFF10B981, "analytics_option_purchases"),
    PROFIT("Profit Analytics", "Gross vs Net profit, margins & top models", 0xFFF59E0B, "analytics_option_profit"),
    STOCK("Stock Analytics", "Inventory value, PTA/Non-PTA/JV & aging", 0xFF8B5CF6, "analytics_option_stock"),
    EXPENSES("Expenses Analytics", "Shop expenses by category & monthly trends", 0xFFEF4444, "analytics_option_expenses")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    uiState: AppUiState,
    viewModel: AppViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val currency = uiState.shopProfile.currency
    var currentSection by remember { mutableStateOf(AnalyticsSection.HUB) }
    var showDateRangeDialog by remember { mutableStateOf(false) }
    var brandFilter by remember { mutableStateOf("All") }

    // If user is inside one of the 5 sub-pages, hardware back returns to the 5-option Analytics Hub
    BackHandler(enabled = currentSection != AnalyticsSection.HUB) {
        currentSection = AnalyticsSection.HUB
    }

    val now = System.currentTimeMillis()
    val startOfToday = remember(now) {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    val startOfWeek = remember(now) { now - 7L * 24 * 60 * 60 * 1000 }
    val startOf30Days = remember(now) { now - 30L * 24 * 60 * 60 * 1000 }
    val startOfThisMonth = remember(now) {
        Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    val lastMonthBounds = remember(now) {
        val startCal = Calendar.getInstance().apply {
            add(Calendar.MONTH, -1)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val endCal = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        Pair(startCal.timeInMillis, endCal.timeInMillis - 1L)
    }
    val startOfYear = remember(now) {
        Calendar.getInstance().apply {
            set(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun isInSelectedDateRange(ts: Long): Boolean {
        return when (uiState.analyticsDateFilter) {
            "Today" -> ts >= startOfToday
            "Last 7 Days" -> ts >= startOfWeek
            "Last 30 Days" -> ts >= startOf30Days
            "This Month" -> ts >= startOfThisMonth
            "Last Month" -> ts in lastMonthBounds.first..lastMonthBounds.second
            "This Year" -> ts >= startOfYear
            "Custom Date Range" -> {
                val s = uiState.analyticsCustomStartMillis ?: 0L
                val e = (uiState.analyticsCustomEndMillis ?: Long.MAX_VALUE) + 86_399_999L
                ts in s..e
            }
            else -> true
        }
    }

    // Filtered datasets from real database records
    val filteredSales = remember(
        uiState.soldItems,
        uiState.analyticsDateFilter,
        uiState.analyticsCustomStartMillis,
        uiState.analyticsCustomEndMillis,
        brandFilter
    ) {
        uiState.soldItems.filter { item ->
            val inDate = isInSelectedDateRange(item.timestamp)
            val b = item.brand.ifBlank { item.model.substringBefore(" ") }
            val inBrand = brandFilter == "All" || b.equals(brandFilter, ignoreCase = true)
            inDate && inBrand
        }
    }

    val allPurchaseReceipts = remember(uiState.allReceipts) {
        uiState.allReceipts.filter { it.type == ReceiptType.PURCHASE }
    }
    val filteredPurchaseReceipts = remember(
        allPurchaseReceipts,
        uiState.analyticsDateFilter,
        uiState.analyticsCustomStartMillis,
        uiState.analyticsCustomEndMillis,
        brandFilter
    ) {
        allPurchaseReceipts.filter { rec ->
            val inDate = isInSelectedDateRange(rec.timestamp)
            val b = rec.brand.ifBlank { rec.fullModel.substringBefore(" ") }
            val inBrand = brandFilter == "All" || b.equals(brandFilter, ignoreCase = true)
            inDate && inBrand
        }
    }

    val filteredExpenses = remember(
        uiState.expenses,
        uiState.analyticsDateFilter,
        uiState.analyticsCustomStartMillis,
        uiState.analyticsCustomEndMillis
    ) {
        uiState.expenses.filter { isInSelectedDateRange(it.timestamp) }
    }

    // Live metrics from actual records + Rolling Number Counters
    val totalRevenue = filteredSales.sumOf { it.salePrice }
    val costOfGoodsSold = filteredSales.sumOf { it.purchasePrice }
    val totalPurchaseCost = filteredPurchaseReceipts.sumOf { it.totalAmount }
    val grossProfit = filteredSales.sumOf { it.salePrice - it.purchasePrice }
    val totalExpensesVal = filteredExpenses.sumOf { it.amount }
    val netProfit = grossProfit - totalExpensesVal
    val totalStockValue = uiState.stockItems.sumOf { it.price }
    val totalInStockCount = uiState.stockItems.size

    val animNetProfit = rememberAnimatedLong(netProfit, enabled = uiState.animationsEnabled)
    val animTotalRevenue = rememberAnimatedLong(totalRevenue, enabled = uiState.animationsEnabled)
    val animTotalPurchaseCost = rememberAnimatedLong(totalPurchaseCost, enabled = uiState.animationsEnabled)
    val animGrossProfit = rememberAnimatedLong(grossProfit, enabled = uiState.animationsEnabled)
    val animTotalExpenses = rememberAnimatedLong(totalExpensesVal, enabled = uiState.animationsEnabled)
    val animTotalStockValue = rememberAnimatedLong(totalStockValue, enabled = uiState.animationsEnabled)
    val animInStockCount = rememberAnimatedInt(totalInStockCount, enabled = uiState.animationsEnabled)

    if (showDateRangeDialog) {
        val dateRangePickerState = rememberDateRangePickerState(
            initialSelectedStartDateMillis = uiState.analyticsCustomStartMillis,
            initialSelectedEndDateMillis = uiState.analyticsCustomEndMillis
        )
        DatePickerDialog(
            onDismissRequest = { showDateRangeDialog = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.updateAnalyticsCustomDateRange(
                            dateRangePickerState.selectedStartDateMillis,
                            dateRangePickerState.selectedEndDateMillis
                        )
                        showDateRangeDialog = false
                    }
                ) {
                    Text("Apply Range", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDateRangeDialog = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DateRangePicker(
                state = dateRangePickerState,
                modifier = Modifier.height(460.dp)
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 32.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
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
                    onClick = {
                        if (currentSection != AnalyticsSection.HUB) {
                            currentSection = AnalyticsSection.HUB
                        } else {
                            onBackClick()
                        }
                    },
                    testTag = "analytics_back_button"
                )

                Column {
                    Text(
                        text = currentSection.title,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.txt,
                        lineHeight = 24.sp
                    )
                    Text(
                        text = currentSection.subtitle,
                        fontSize = 11.sp,
                        color = colors.sub,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            if (currentSection != AnalyticsSection.HUB) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.ac.copy(alpha = 0.14f))
                        .clickable { currentSection = AnalyticsSection.HUB }
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = "All 5 Options",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.ac
                    )
                }
            }
        }

        // Date Range Filter Card (Shared across Hub & Detailed Analytics pages)
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 24.dp,
            contentPadding = PaddingValues(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionHeader(text = "DATE RANGE FILTER")
                    if (uiState.analyticsDateFilter == "Custom Date Range" && uiState.analyticsCustomStartMillis != null) {
                        val fmt = SimpleDateFormat("dd MMM", Locale.US)
                        val sTxt = fmt.format(Date(uiState.analyticsCustomStartMillis))
                        val eTxt = uiState.analyticsCustomEndMillis?.let { fmt.format(Date(it)) } ?: "Now"
                        Text(
                            text = "$sTxt – $eTxt",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.ac
                        )
                    } else {
                        Text(
                            text = uiState.analyticsDateFilter,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.ac
                        )
                    }
                }

                SlidingFilterChipRow(
                    options = listOf(
                        "All Time",
                        "Today",
                        "Last 7 Days",
                        "Last 30 Days",
                        "This Month",
                        "Last Month",
                        "This Year",
                        "Custom Date Range"
                    ),
                    selectedOption = uiState.analyticsDateFilter,
                    onOptionSelected = { filterOpt ->
                        if (filterOpt == "Custom Date Range") {
                            showDateRangeDialog = true
                        } else {
                            viewModel.updateAnalyticsDateFilter(filterOpt)
                        }
                    },
                    testTagProvider = { filterOpt ->
                        "analytics_date_chip_${filterOpt.lowercase().replace(" ", "_")}"
                    },
                    showCheckmark = false,
                    enableAnimation = uiState.animationsEnabled
                )
            }
        }

        when (currentSection) {
            AnalyticsSection.HUB -> {
                // Overview Summary Banner
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(text = "LIVE BUSINESS SNAPSHOT (${uiState.analyticsDateFilter.uppercase()})")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("NET PROFIT", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = colors.sub)
                                Text(
                                    text = "$currency ${AppViewModel.formatCompactPrice(animNetProfit)}",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (netProfit >= 0) Color(0xFF10B981) else Color(0xFFEF4444)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("SALES REVENUE", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = colors.sub)
                                Text(
                                    text = "$currency ${AppViewModel.formatCompactPrice(animTotalRevenue)}",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = colors.txt
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("IN STOCK", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = colors.sub)
                                Text(
                                    text = "$animInStockCount Phones",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (colors.isDark) Color(0xFFFBBF24) else Color(0xFF0F172A)
                                )
                            }
                        }
                    }
                }

                SectionHeader(text = "SELECT ANALYTICS MODULE (5 FUNCTIONAL OPTIONS)")

                val analyticsModuleColor = if (colors.isDark) Color(0xFFFBBF24) else Color(0xFF0F172A)

                // 1. Sales Analytics Option Card
                StaggeredEntranceBox(index = 0, enabled = uiState.animationsEnabled) {
                    AnalyticsOptionCard(
                        number = "01",
                        title = "Sales Analytics",
                        subtitle = "Revenue, sold phones count, best-selling brands & average selling price",
                        metricLabel = "${filteredSales.size} sold · $currency ${AppViewModel.formatCompactPrice(animTotalRevenue)}",
                        accentColor = analyticsModuleColor,
                        testTag = AnalyticsSection.SALES.testTag,
                        onClick = { currentSection = AnalyticsSection.SALES }
                    )
                }

                // 2. Purchase Analytics Option Card
                StaggeredEntranceBox(index = 1, enabled = uiState.animationsEnabled) {
                    AnalyticsOptionCard(
                        number = "02",
                        title = "Purchase Analytics",
                        subtitle = "Purchased mobiles, purchase cost trends, brands & average buy price",
                        metricLabel = "${filteredPurchaseReceipts.size} bought · $currency ${AppViewModel.formatCompactPrice(animTotalPurchaseCost)}",
                        accentColor = analyticsModuleColor,
                        testTag = AnalyticsSection.PURCHASES.testTag,
                        onClick = { currentSection = AnalyticsSection.PURCHASES }
                    )
                }

                // 3. Profit Analytics Option Card
                StaggeredEntranceBox(index = 2, enabled = uiState.animationsEnabled) {
                    AnalyticsOptionCard(
                        number = "03",
                        title = "Profit Analytics",
                        subtitle = "Gross profit vs Net profit, daily/monthly margins & most profitable models",
                        metricLabel = "Gross: $currency ${AppViewModel.formatCompactPrice(animGrossProfit)} · Net: $currency ${AppViewModel.formatCompactPrice(animNetProfit)}",
                        accentColor = analyticsModuleColor,
                        testTag = AnalyticsSection.PROFIT.testTag,
                        onClick = { currentSection = AnalyticsSection.PROFIT }
                    )
                }

                // 4. Stock Analytics Option Card
                StaggeredEntranceBox(index = 3, enabled = uiState.animationsEnabled) {
                    AnalyticsOptionCard(
                        number = "04",
                        title = "Stock Analytics",
                        subtitle = "Available inventory, PTA / Non-PTA / JV distribution, stock value & aging",
                        metricLabel = "$animInStockCount phones · $currency ${AppViewModel.formatCompactPrice(animTotalStockValue)}",
                        accentColor = analyticsModuleColor,
                        testTag = AnalyticsSection.STOCK.testTag,
                        onClick = { currentSection = AnalyticsSection.STOCK }
                    )
                }

                // 5. Expenses Analytics Option Card
                StaggeredEntranceBox(index = 4, enabled = uiState.animationsEnabled) {
                    AnalyticsOptionCard(
                        number = "05",
                        title = "Expenses Analytics",
                        subtitle = "Shop expenses breakdown by category (Rent, Salary, Bills, Food, Other)",
                        metricLabel = "${filteredExpenses.size} entries · $currency ${AppViewModel.formatCompactPrice(animTotalExpenses)}",
                        accentColor = analyticsModuleColor,
                        testTag = AnalyticsSection.EXPENSES.testTag,
                        onClick = { currentSection = AnalyticsSection.EXPENSES }
                    )
                }

                // Preserved Reporting & Receipts access cards
                SectionHeader(text = "INVOICES & FULL REPORTS")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlassCard(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { viewModel.navigate(AppScreen.RECEIPTS) }
                            .testTag("analytics_open_receipts_btn"),
                        cornerRadius = 22.dp,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Receipts Archive",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.txt
                            )
                            Text(
                                text = "${uiState.allReceipts.size} official invoices",
                                fontSize = 11.sp,
                                color = colors.sub
                            )
                        }
                    }

                    GlassCard(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { viewModel.navigate(AppScreen.REPORTS) }
                            .testTag("analytics_open_reports_btn"),
                        cornerRadius = 22.dp,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Business Reports",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.txt
                            )
                            Text(
                                text = "Ledger & deal logs",
                                fontSize = 11.sp,
                                color = colors.sub
                            )
                        }
                    }
                }
            }

            AnalyticsSection.SALES -> {
                val todaySalesVal = uiState.soldItems.filter { it.timestamp >= startOfToday }.sumOf { it.salePrice }
                val weeklySalesVal = uiState.soldItems.filter { it.timestamp >= startOfWeek }.sumOf { it.salePrice }
                val monthlySalesVal = uiState.soldItems.filter { it.timestamp >= startOfThisMonth }.sumOf { it.salePrice }
                val yearlySalesVal = uiState.soldItems.filter { it.timestamp >= startOfYear }.sumOf { it.salePrice }
                val avgSellingPrice = if (filteredSales.isNotEmpty()) totalRevenue / filteredSales.size else 0L

                val bestSellingBrands = remember(filteredSales) {
                    filteredSales
                        .groupBy { it.brand.ifBlank { it.model.substringBefore(" ") }.ifBlank { "Other" } }
                        .mapValues { (_, list) -> Pair(list.size, list.sumOf { it.salePrice }) }
                        .entries
                        .sortedByDescending { it.value.first }
                }
                val bestSellingModels = remember(filteredSales) {
                    filteredSales
                        .groupBy { it.model }
                        .mapValues { (_, list) -> Pair(list.size, list.sumOf { it.salePrice }) }
                        .entries
                        .sortedByDescending { it.value.first }
                }

                BrandFilterBar(selectedBrand = brandFilter, onSelectBrand = { brandFilter = it })

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AnalyticsMetricTile(
                        label = "FILTERED REVENUE",
                        value = "$currency ${AppViewModel.formatCompactPrice(totalRevenue)}",
                        subValue = "$currency ${AppViewModel.formatPrice(totalRevenue)}",
                        accentColor = Color(0xFF2563EB),
                        modifier = Modifier.weight(1f)
                    )
                    AnalyticsMetricTile(
                        label = "PHONES SOLD",
                        value = "${filteredSales.size} Units",
                        subValue = "Avg: $currency ${AppViewModel.formatCompactPrice(avgSellingPrice)}",
                        accentColor = Color(0xFF10B981),
                        modifier = Modifier.weight(1f)
                    )
                }

                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(text = "SALES SUMMARY BY PERIOD")
                        AnalyticsStatRow("Today's Sales", "$currency ${AppViewModel.formatPrice(todaySalesVal)}")
                        AnalyticsStatRow("Weekly Sales (Last 7 Days)", "$currency ${AppViewModel.formatPrice(weeklySalesVal)}")
                        AnalyticsStatRow("Monthly Sales (This Month)", "$currency ${AppViewModel.formatPrice(monthlySalesVal)}")
                        AnalyticsStatRow("Yearly Sales (This Year)", "$currency ${AppViewModel.formatPrice(yearlySalesVal)}")
                        AnalyticsStatRow("Average Selling Price", "$currency ${AppViewModel.formatPrice(avgSellingPrice)}")
                    }
                }

                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(text = "BEST-SELLING BRANDS & MODELS")
                        if (bestSellingBrands.isEmpty()) {
                            Text(
                                text = "No sales recorded for the selected filter.",
                                fontSize = 11.5.sp,
                                color = colors.sub
                            )
                        } else {
                            val maxCount = bestSellingBrands.maxOfOrNull { it.value.first } ?: 1
                            bestSellingBrands.forEach { (brand, pair) ->
                                HorizontalShareBar(
                                    label = "$brand (${pair.first} sold)",
                                    valueText = "$currency ${AppViewModel.formatCompactPrice(pair.second)}",
                                    fraction = pair.first.toFloat() / max(1, maxCount),
                                    barColor = Color(0xFF2563EB)
                                )
                            }
                            bestSellingModels.take(5).forEach { (model, pair) ->
                                AnalyticsStatRow(model, "${pair.first} sold · $currency ${AppViewModel.formatCompactPrice(pair.second)}")
                            }
                        }
                    }
                }

                if (filteredSales.isNotEmpty()) {
                    SectionHeader(text = "SOLD MOBILE RECORDS (${filteredSales.size})")
                    filteredSales.forEach { sold ->
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 20.dp,
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(sold.model, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = colors.txt)
                                    Text("Customer: ${sold.customerName} · IMEI: ${sold.imei}", fontSize = 11.sp, color = colors.sub)
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("$currency ${sold.salePriceFormatted}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = colors.txt)
                                        Text(
                                            text = "Profit: $currency ${AppViewModel.formatPrice(sold.profit)}",
                                            fontSize = 10.5.sp,
                                            color = if (sold.profit >= 0) Color(0xFF10B981) else Color(0xFFEF4444),
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    SmallDeleteButton(
                                        onClick = { viewModel.deleteSoldItem(sold.id) },
                                        testTag = "analytics_delete_sold_${sold.id}"
                                    )
                                }
                            }
                        }
                    }
                }
            }

            AnalyticsSection.PURCHASES -> {
                val todayPurchasesVal = allPurchaseReceipts.filter { it.timestamp >= startOfToday }.sumOf { it.totalAmount }
                val weeklyPurchasesVal = allPurchaseReceipts.filter { it.timestamp >= startOfWeek }.sumOf { it.totalAmount }
                val monthlyPurchasesVal = allPurchaseReceipts.filter { it.timestamp >= startOfThisMonth }.sumOf { it.totalAmount }
                val avgPurchasePrice = if (filteredPurchaseReceipts.isNotEmpty()) {
                    totalPurchaseCost / filteredPurchaseReceipts.size
                } else 0L

                val mostPurchasedBrands = remember(filteredPurchaseReceipts) {
                    filteredPurchaseReceipts
                        .groupBy { it.brand.ifBlank { it.fullModel.substringBefore(" ") }.ifBlank { "Other" } }
                        .mapValues { (_, list) -> Pair(list.size, list.sumOf { it.totalAmount }) }
                        .entries
                        .sortedByDescending { it.value.first }
                }

                BrandFilterBar(selectedBrand = brandFilter, onSelectBrand = { brandFilter = it })

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AnalyticsMetricTile(
                        label = "TOTAL PURCHASE COST",
                        value = "$currency ${AppViewModel.formatCompactPrice(totalPurchaseCost)}",
                        subValue = "$currency ${AppViewModel.formatPrice(totalPurchaseCost)}",
                        accentColor = Color(0xFF10B981),
                        modifier = Modifier.weight(1f)
                    )
                    AnalyticsMetricTile(
                        label = "PHONES PURCHASED",
                        value = "${filteredPurchaseReceipts.size} Units",
                        subValue = "Avg: $currency ${AppViewModel.formatCompactPrice(avgPurchasePrice)}",
                        accentColor = Color(0xFFF59E0B),
                        modifier = Modifier.weight(1f)
                    )
                }

                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(text = "PURCHASE COST SUMMARY")
                        AnalyticsStatRow("Today's Purchases", "$currency ${AppViewModel.formatPrice(todayPurchasesVal)}")
                        AnalyticsStatRow("Weekly Purchases", "$currency ${AppViewModel.formatPrice(weeklyPurchasesVal)}")
                        AnalyticsStatRow("Monthly Purchases", "$currency ${AppViewModel.formatPrice(monthlyPurchasesVal)}")
                        AnalyticsStatRow("Total Phones Purchased", "${filteredPurchaseReceipts.size} Units")
                        AnalyticsStatRow("Average Purchase Price", "$currency ${AppViewModel.formatPrice(avgPurchasePrice)}")
                    }
                }

                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(text = "MOST PURCHASED BRANDS")
                        if (mostPurchasedBrands.isEmpty()) {
                            Text(
                                text = "No purchases recorded in the selected filter.",
                                fontSize = 11.5.sp,
                                color = colors.sub
                            )
                        } else {
                            val maxCount = mostPurchasedBrands.maxOfOrNull { it.value.first } ?: 1
                            mostPurchasedBrands.forEach { (brand, pair) ->
                                HorizontalShareBar(
                                    label = "$brand (${pair.first} bought)",
                                    valueText = "$currency ${AppViewModel.formatCompactPrice(pair.second)}",
                                    fraction = pair.first.toFloat() / max(1, maxCount),
                                    barColor = Color(0xFF10B981)
                                )
                            }
                        }
                    }
                }

                if (filteredPurchaseReceipts.isNotEmpty()) {
                    SectionHeader(text = "PURCHASED MOBILE RECORDS (${filteredPurchaseReceipts.size})")
                    filteredPurchaseReceipts.forEach { rec ->
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 20.dp,
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(rec.fullModel, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = colors.txt)
                                    Text("Seller: ${rec.partyName} · IMEI: ${rec.imei}", fontSize = 11.sp, color = colors.sub)
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "$currency ${rec.totalAmountFormatted}",
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.txt
                                    )
                                    SmallDeleteButton(
                                        onClick = { viewModel.deleteReceipt(rec.id) },
                                        testTag = "analytics_delete_purchase_${rec.id}"
                                    )
                                }
                            }
                        }
                    }
                }
            }

            AnalyticsSection.PROFIT -> {
                val dailyProfitVal = uiState.soldItems.filter { it.timestamp >= startOfToday }.sumOf { it.salePrice - it.purchasePrice }
                val weeklyProfitVal = uiState.soldItems.filter { it.timestamp >= startOfWeek }.sumOf { it.salePrice - it.purchasePrice }
                val monthlyProfitVal = uiState.soldItems.filter { it.timestamp >= startOfThisMonth }.sumOf { it.salePrice - it.purchasePrice }
                val yearlyProfitVal = uiState.soldItems.filter { it.timestamp >= startOfYear }.sumOf { it.salePrice - it.purchasePrice }
                val profitPerPhone = if (filteredSales.isNotEmpty()) grossProfit / filteredSales.size else 0L

                val profitByBrand = remember(filteredSales) {
                    filteredSales
                        .groupBy { it.brand.ifBlank { it.model.substringBefore(" ") }.ifBlank { "Other" } }
                        .mapValues { (_, list) -> list.sumOf { it.salePrice - it.purchasePrice } }
                        .entries
                        .sortedByDescending { it.value }
                }
                val mostProfitableModels = remember(filteredSales) {
                    filteredSales
                        .groupBy { it.model }
                        .mapValues { (_, list) -> list.sumOf { it.salePrice - it.purchasePrice } }
                        .entries
                        .sortedByDescending { it.value }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AnalyticsMetricTile(
                        label = "GROSS PROFIT",
                        value = "$currency ${AppViewModel.formatCompactPrice(grossProfit)}",
                        subValue = "Sales − Purchase Cost",
                        accentColor = Color(0xFF10B981),
                        modifier = Modifier.weight(1f)
                    )
                    AnalyticsMetricTile(
                        label = "NET PROFIT",
                        value = "$currency ${AppViewModel.formatCompactPrice(netProfit)}",
                        subValue = "Gross − Shop Expenses",
                        accentColor = if (netProfit >= 0) Color(0xFF059669) else Color(0xFFEF4444),
                        modifier = Modifier.weight(1f)
                    )
                }

                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(text = "PROFIT BREAKDOWN & TRENDS")
                        ProfitTrendCanvasChart(
                            points = listOf(
                                "Today" to dailyProfitVal,
                                "7 Days" to weeklyProfitVal,
                                "Month" to monthlyProfitVal,
                                "Year" to yearlyProfitVal
                            )
                        )
                        AnalyticsStatRow("Daily Profit", "$currency ${AppViewModel.formatPrice(dailyProfitVal)}")
                        AnalyticsStatRow("Weekly Profit", "$currency ${AppViewModel.formatPrice(weeklyProfitVal)}")
                        AnalyticsStatRow("Monthly Profit", "$currency ${AppViewModel.formatPrice(monthlyProfitVal)}")
                        AnalyticsStatRow("Yearly Profit", "$currency ${AppViewModel.formatPrice(yearlyProfitVal)}")
                        AnalyticsStatRow("Cost of Sold Phones", "$currency ${AppViewModel.formatPrice(costOfGoodsSold)}")
                        AnalyticsStatRow("Average Profit per Phone", "$currency ${AppViewModel.formatPrice(profitPerPhone)}")
                    }
                }

                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(text = "PROFIT BY BRAND & TOP MODELS")
                        if (profitByBrand.isEmpty()) {
                            Text(
                                text = "Sell a mobile from inventory to see brand and model profit rankings.",
                                fontSize = 11.5.sp,
                                color = colors.sub
                            )
                        } else {
                            val maxProfit = profitByBrand.maxOfOrNull { it.value.coerceAtLeast(1L) } ?: 1L
                            profitByBrand.forEach { (brand, pVal) ->
                                HorizontalShareBar(
                                    label = brand,
                                    valueText = "$currency ${AppViewModel.formatCompactPrice(pVal)}",
                                    fraction = (pVal.coerceAtLeast(0L).toFloat() / maxProfit.toFloat()).coerceIn(0f, 1f),
                                    barColor = Color(0xFFF59E0B)
                                )
                            }
                            mostProfitableModels.take(5).forEach { (model, pVal) ->
                                AnalyticsStatRow(model, "$currency ${AppViewModel.formatPrice(pVal)}")
                            }
                        }
                    }
                }

                if (filteredSales.isNotEmpty()) {
                    SectionHeader(text = "PROFIT DEALS (${filteredSales.size})")
                    filteredSales.forEach { sold ->
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 20.dp,
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(sold.model, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = colors.txt)
                                    Text("Buyer: ${sold.customerName}", fontSize = 11.sp, color = colors.sub)
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "$currency ${AppViewModel.formatPrice(sold.profit)}",
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (sold.profit >= 0) Color(0xFF10B981) else Color(0xFFEF4444)
                                    )
                                    SmallDeleteButton(
                                        onClick = { viewModel.deleteSoldItem(sold.id) },
                                        testTag = "analytics_delete_profit_${sold.id}"
                                    )
                                }
                            }
                        }
                    }
                }
            }

            AnalyticsSection.STOCK -> {
                val ptaCount = uiState.stockItems.count {
                    it.sim.contains("PTA", ignoreCase = true) && !it.sim.contains("Non", ignoreCase = true)
                }
                val nonPtaCount = uiState.stockItems.count { it.sim.contains("Non-PTA", ignoreCase = true) }
                val jvCount = uiState.stockItems.count { it.sim.contains("JV", ignoreCase = true) }
                val cpidCount = uiState.stockItems.count { it.sim.contains("CPID", ignoreCase = true) }
                val simLockedCount = uiState.stockItems.count { it.sim.contains("SIM Locked", ignoreCase = true) }
                val agedStockCount = uiState.stockItems.count { (now - it.timestamp) >= 30L * 24 * 60 * 60 * 1000 }
                val freshStockCount = (totalInStockCount - agedStockCount).coerceAtLeast(0)

                val stockByBrand = remember(uiState.stockItems) {
                    uiState.stockItems
                        .groupBy { it.brand.ifBlank { it.model.substringBefore(" ") }.ifBlank { "Other" } }
                        .mapValues { (_, list) -> Pair(list.size, list.sumOf { it.price }) }
                        .entries
                        .sortedByDescending { it.value.second }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AnalyticsMetricTile(
                        label = "IN STOCK UNITS",
                        value = "$totalInStockCount Phones",
                        subValue = "$ptaCount PTA · $nonPtaCount Non-PTA · $jvCount JV",
                        accentColor = Color(0xFF8B5CF6),
                        modifier = Modifier.weight(1f)
                    )
                    AnalyticsMetricTile(
                        label = "STOCK VALUE",
                        value = "$currency ${AppViewModel.formatCompactPrice(totalStockValue)}",
                        subValue = "$currency ${AppViewModel.formatPrice(totalStockValue)}",
                        accentColor = Color(0xFF0EA5E9),
                        modifier = Modifier.weight(1f)
                    )
                }

                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeader(text = "NETWORK / PTA STATUS BREAKDOWN")
                        val denom = max(1, totalInStockCount).toFloat()
                        val otherCount = (totalInStockCount - ptaCount - nonPtaCount - jvCount).coerceAtLeast(0)
                        CategoryDonutRingChart(
                            totalCount = totalInStockCount,
                            segments = listOf(
                                Triple("PTA", ptaCount, Color(0xFF10B981)),
                                Triple("Non-PTA", nonPtaCount, Color(0xFFEF4444)),
                                Triple("JV", jvCount, Color(0xFFF59E0B)),
                                Triple("Other", otherCount, Color(0xFF8B5CF6))
                            )
                        )
                        HorizontalShareBar(
                            label = "PTA Approved ($ptaCount)",
                            valueText = "${((ptaCount / denom) * 100).toInt()}%",
                            fraction = ptaCount / denom,
                            barColor = Color(0xFF10B981)
                        )
                        HorizontalShareBar(
                            label = "Non-PTA ($nonPtaCount)",
                            valueText = "${((nonPtaCount / denom) * 100).toInt()}%",
                            fraction = nonPtaCount / denom,
                            barColor = Color(0xFFEF4444)
                        )
                        HorizontalShareBar(
                            label = "JV ($jvCount)",
                            valueText = "${((jvCount / denom) * 100).toInt()}%",
                            fraction = jvCount / denom,
                            barColor = Color(0xFFF59E0B)
                        )
                        AnalyticsStatRow("CPID Phones", "$cpidCount Units")
                        AnalyticsStatRow("SIM Locked Phones", "$simLockedCount Units")
                        AnalyticsStatRow("Fresh Stock (< 30 Days)", "$freshStockCount Units")
                        AnalyticsStatRow("Aged Stock (30+ Days)", "$agedStockCount Units")
                    }
                }

                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(text = "STOCK VALUE BY BRAND")
                        if (stockByBrand.isEmpty()) {
                            Text(
                                text = "No phones currently in stock.",
                                fontSize = 11.5.sp,
                                color = colors.sub
                            )
                        } else {
                            val maxVal = stockByBrand.maxOfOrNull { it.value.second.coerceAtLeast(1L) } ?: 1L
                            stockByBrand.forEach { (brand, pair) ->
                                HorizontalShareBar(
                                    label = "$brand (${pair.first} units)",
                                    valueText = "$currency ${AppViewModel.formatCompactPrice(pair.second)}",
                                    fraction = (pair.second.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f),
                                    barColor = Color(0xFF8B5CF6)
                                )
                            }
                        }
                        if (uiState.stockItems.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            SectionHeader(text = "IN-STOCK MOBILES (${uiState.stockItems.size})")
                            uiState.stockItems.forEach { item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.model, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = colors.txt)
                                        Text("${item.storage}/${item.ram} · ${item.simStatus}", fontSize = 10.5.sp, color = colors.sub)
                                    }
                                    SmallDeleteButton(
                                        onClick = { viewModel.deleteStockItem(item.id) },
                                        testTag = "analytics_delete_stock_${item.id}"
                                    )
                                }
                            }
                        }
                    }
                }
            }

            AnalyticsSection.EXPENSES -> {
                val dailyExpensesVal = uiState.expenses.filter { it.timestamp >= startOfToday }.sumOf { it.amount }
                val weeklyExpensesVal = uiState.expenses.filter { it.timestamp >= startOfWeek }.sumOf { it.amount }
                val monthlyExpensesVal = uiState.expenses.filter { it.timestamp >= startOfThisMonth }.sumOf { it.amount }
                val expenseByCategory = remember(filteredExpenses) {
                    filteredExpenses
                        .groupBy { it.category }
                        .mapValues { (_, list) -> list.sumOf { it.amount } }
                        .entries
                        .sortedByDescending { it.value }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AnalyticsMetricTile(
                        label = "FILTERED EXPENSES",
                        value = "$currency ${AppViewModel.formatCompactPrice(totalExpensesVal)}",
                        subValue = "${filteredExpenses.size} recorded entries",
                        accentColor = Color(0xFFEF4444),
                        modifier = Modifier.weight(1f)
                    )
                    AnalyticsMetricTile(
                        label = "THIS MONTH",
                        value = "$currency ${AppViewModel.formatCompactPrice(monthlyExpensesVal)}",
                        subValue = "Today: $currency ${AppViewModel.formatCompactPrice(dailyExpensesVal)}",
                        accentColor = Color(0xFFF97316),
                        modifier = Modifier.weight(1f)
                    )
                }

                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SectionHeader(text = "EXPENSE BREAKDOWN BY CATEGORY")
                            Text(
                                text = "+ Add Expense",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.ac,
                                modifier = Modifier.clickable { viewModel.navigate(AppScreen.EXPENSES) }
                            )
                        }

                        AnalyticsStatRow("Daily Expenses", "$currency ${AppViewModel.formatPrice(dailyExpensesVal)}")
                        AnalyticsStatRow("Weekly Expenses", "$currency ${AppViewModel.formatPrice(weeklyExpensesVal)}")
                        AnalyticsStatRow("Monthly Expenses", "$currency ${AppViewModel.formatPrice(monthlyExpensesVal)}")

                        if (expenseByCategory.isEmpty()) {
                            Text(
                                text = "No expenses recorded in this period. Tap '+ Add Expense' to log shop costs.",
                                fontSize = 11.5.sp,
                                color = colors.sub
                            )
                        } else {
                            val maxCat = expenseByCategory.maxOfOrNull { it.value.coerceAtLeast(1L) } ?: 1L
                            expenseByCategory.forEach { (cat, amt) ->
                                HorizontalShareBar(
                                    label = cat,
                                    valueText = "$currency ${AppViewModel.formatPrice(amt)}",
                                    fraction = (amt.toFloat() / maxCat.toFloat()).coerceIn(0f, 1f),
                                    barColor = Color(0xFFEF4444)
                                )
                            }
                        }
                    }
                }

                if (filteredExpenses.isNotEmpty()) {
                    SectionHeader(text = "EXPENSE ENTRIES (${filteredExpenses.size})")
                    filteredExpenses.forEach { exp ->
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 20.dp,
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(exp.category, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = colors.txt)
                                    if (exp.note.isNotBlank()) {
                                        Text(exp.note, fontSize = 11.sp, color = colors.sub)
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "$currency ${AppViewModel.formatPrice(exp.amount)}",
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.txt
                                    )
                                    SmallDeleteButton(
                                        onClick = { viewModel.deleteExpense(exp.id) },
                                        testTag = "analytics_delete_expense_${exp.id}"
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AnalyticsOptionCard(
    number: String,
    title: String,
    subtitle: String,
    metricLabel: String,
    accentColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    val colors = LocalAppColors.current
    val resolvedColor = if (colors.isDark) Color(0xFFFBBF24) else Color(0xFF0F172A)
    val badgeGradient = if (colors.isDark) {
        listOf(Color(0xFFFBBF24), Color(0xFFD97706))
    } else {
        listOf(Color(0xFF0F172A), Color(0xFF1E293B))
    }
    val badgeTextColor = if (colors.isDark) Color(0xFF0F172A) else Color.White

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTag),
        cornerRadius = 24.dp,
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(colors = badgeGradient)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = number,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = badgeTextColor,
                    fontFamily = FontFamily.Monospace
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.txt
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = colors.sub,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = metricLabel,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = resolvedColor,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            ChevronRightIcon(color = colors.sub)
        }
    }
}

@Composable
private fun BrandFilterBar(
    selectedBrand: String,
    onSelectBrand: (String) -> Unit
) {
    val brands = remember { listOf("All") + PhoneCatalog.BRANDS }
    SlidingFilterChipRow(
        options = brands,
        selectedOption = selectedBrand,
        onOptionSelected = onSelectBrand,
        showCheckmark = false
    )
}

@Composable
private fun AnalyticsMetricTile(
    label: String,
    value: String,
    subValue: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    GlassCard(
        modifier = modifier,
        cornerRadius = 22.dp,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
                Text(
                    text = label,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.sub,
                    letterSpacing = 0.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = colors.txt,
                fontFamily = InterFontFamily,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subValue,
                fontSize = 10.sp,
                color = colors.sub,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AnalyticsStatRow(
    label: String,
    value: String
) {
    val colors = LocalAppColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = colors.sub
        )
        Text(
            text = value,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
            color = colors.txt,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
private fun HorizontalShareBar(
    label: String,
    valueText: String,
    fraction: Float,
    barColor: Color
) {
    val colors = LocalAppColors.current
    val safeFraction = fraction.coerceIn(0.03f, 1f)
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        started = true
    }
    val animatedFraction by animateFloatAsState(
        targetValue = if (started) safeFraction else 0f,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow),
        label = "shareBarFraction"
    )

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                color = colors.txt
            )
            Text(
                text = valueText,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = barColor,
                fontFamily = FontFamily.Monospace
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(99.dp))
                .background(colors.bd)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedFraction)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(99.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(barColor.copy(alpha = 0.82f), barColor)
                        )
                    )
            )
        }
    }
}

@Composable
private fun CategoryDonutRingChart(
    totalCount: Int,
    segments: List<Triple<String, Int, Color>>
) {
    val colors = LocalAppColors.current
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        started = true
    }
    val ringProgress by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(durationMillis = 720, easing = FastOutSlowInEasing),
        label = "categoryRingProgress"
    )
    val animatedTotal = rememberAnimatedInt(totalCount)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Box(
            modifier = Modifier.size(92.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 11.dp.toPx()
                val arcSize = androidx.compose.ui.geometry.Size(
                    size.width - strokeWidth,
                    size.height - strokeWidth
                )
                val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)

                drawArc(
                    color = colors.bd,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                val denom = max(1, totalCount).toFloat()
                var currentStart = -90f
                segments.forEach { (_, count, segColor) ->
                    if (count > 0) {
                        val sweep = (count / denom) * 360f * ringProgress
                        drawArc(
                            color = segColor,
                            startAngle = currentStart,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                        currentStart += sweep
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$animatedTotal",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.txt
                )
                Text(
                    text = "Units",
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.sub
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            segments.forEach { (name, count, segColor) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(segColor)
                        )
                        Text(
                            text = name,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.txt
                        )
                    }
                    Text(
                        text = "$count",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = segColor,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfitTrendCanvasChart(
    points: List<Pair<String, Long>>
) {
    val colors = LocalAppColors.current
    val maxVal = points.maxOfOrNull { kotlin.math.abs(it.second) }?.coerceAtLeast(1L) ?: 1L
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(points) {
        started = true
    }
    val chartProgress by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(durationMillis = 680, easing = FastOutSlowInEasing),
        label = "profitChartProgress"
    )

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
        ) {
            val w = size.width
            val h = size.height
            val stepX = if (points.size > 1) w / (points.size - 1) else w

            for (i in 0..2) {
                val y = h * (i / 2f)
                drawLine(
                    color = colors.bd,
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val path = Path()
            val fillPath = Path()
            val coords = points.mapIndexed { idx, pair ->
                val x = idx * stepX
                val normalized = (pair.second.coerceAtLeast(0L).toFloat() / maxVal.toFloat()).coerceIn(0f, 1f) * chartProgress
                val y = h - (normalized * (h * 0.78f)) - (h * 0.1f)
                Offset(x, y)
            }

            coords.forEachIndexed { idx, pt ->
                if (idx == 0) {
                    path.moveTo(pt.x, pt.y)
                    fillPath.moveTo(pt.x, h)
                    fillPath.lineTo(pt.x, pt.y)
                } else {
                    path.lineTo(pt.x, pt.y)
                    fillPath.lineTo(pt.x, pt.y)
                }
            }
            if (coords.isNotEmpty()) {
                fillPath.lineTo(coords.last().x, h)
                fillPath.close()
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        listOf(
                            Color(0xFF10B981).copy(alpha = 0.26f * chartProgress),
                            Color.Transparent
                        )
                    )
                )
            }

            drawPath(
                path = path,
                color = Color(0xFF10B981),
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )

            coords.forEach { pt ->
                drawCircle(
                    color = Color(0xFF10B981),
                    radius = 5.dp.toPx() * chartProgress,
                    center = pt
                )
                drawCircle(
                    color = Color.White,
                    radius = 2.5.dp.toPx() * chartProgress,
                    center = pt
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            points.forEach { (label, value) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = label,
                        fontSize = 10.sp,
                        color = colors.sub
                    )
                    Text(
                        text = AppViewModel.formatCompactPrice(value),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.txt
                    )
                }
            }
        }
    }
}
