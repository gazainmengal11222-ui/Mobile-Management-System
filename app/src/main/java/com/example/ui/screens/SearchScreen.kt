package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppScreen
import com.example.model.SoldMobileItem
import com.example.model.StockItem
import com.example.ui.AppUiState
import com.example.ui.AppViewModel
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassTextField
import com.example.ui.components.MiniButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.SelectionChip
import com.example.ui.components.SwitchCircleButton
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LocalAppColors

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.example.ui.components.FullScreenPhotoDialog
import com.example.ui.components.SlidingFilterChipRow
import com.example.ui.components.SmallDeleteButton

private data class UnifiedMobileSearchEntry(
    val uniqueKey: String,
    val isSold: Boolean,
    val model: String,
    val imei: String,
    val imei2: String,
    val specs: String,
    val sim: String,
    val statusColorHex: Long,
    val purchasePrice: Long,
    val salePrice: Long,
    val profit: Long,
    val paymentMethod: String,
    val sellerName: String,
    val sellerPhone: String,
    val sellerWa: String,
    val sellerCnic: String,
    val customerName: String,
    val customerPhone: String,
    val phonePhotoUris: List<String> = emptyList(),
    val isExactMatch: Boolean,
    val matchedByLabel: String,
    val originalStockItem: StockItem? = null,
    val originalSoldId: Long? = null
)

@Composable
fun SearchScreen(
    uiState: AppUiState,
    onQueryChange: (String) -> Unit,
    onStatusFilterSelect: (String) -> Unit,
    onFieldFilterSelect: (String) -> Unit,
    onBackClick: () -> Unit,
    onSellStockItem: (StockItem) -> Unit,
    onDeleteStockItem: (Long) -> Unit = {},
    onDeleteSoldItem: (Long) -> Unit = {},
    onNavigate: (AppScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val rawQuery = uiState.globalSearchQuery
    val query = rawQuery.trim()
    val qLower = query.lowercase()
    val qDigits = query.filter { it.isDigit() }

    val statusFilters = listOf("All", "Purchased", "Sold")
    val fieldFilters = listOf("All", "IMEI", "Name", "Number")

    val allEntries = buildList {
        // 1. Purchased / In-Stock mobiles
        if (uiState.globalSearchStatusFilter == "All" || uiState.globalSearchStatusFilter == "Purchased") {
            uiState.stockItems.forEach { item ->
                val matchResult = evaluateMobileMatch(
                    qLower = qLower,
                    qDigits = qDigits,
                    fieldFilter = uiState.globalSearchFieldFilter,
                    model = item.model,
                    imei = item.imei,
                    imei2 = item.imei2,
                    sellerName = item.sellerName,
                    sellerPhone = item.sellerPhone,
                    sellerWa = item.sellerWa,
                    sellerCnic = item.sellerCnic,
                    customerName = "",
                    customerPhone = ""
                )
                if (matchResult.matches) {
                    add(
                        UnifiedMobileSearchEntry(
                            uniqueKey = "stock_${item.id}",
                            isSold = false,
                            model = item.model,
                            imei = item.imei,
                            imei2 = item.imei2,
                            specs = item.specsSummary,
                            sim = item.simStatus,
                            statusColorHex = item.statusColorHex,
                            purchasePrice = item.price,
                            salePrice = 0L,
                            profit = 0L,
                            paymentMethod = "",
                            sellerName = item.sellerName,
                            sellerPhone = item.sellerPhone,
                            sellerWa = item.sellerWa,
                            sellerCnic = item.sellerCnic,
                            customerName = "",
                            customerPhone = "",
                            phonePhotoUris = item.phonePhotoUris,
                            isExactMatch = matchResult.isExact,
                            matchedByLabel = matchResult.matchedBy,
                            originalStockItem = item
                        )
                    )
                }
            }
        }

        // 2. Sold mobiles
        if (uiState.globalSearchStatusFilter == "All" || uiState.globalSearchStatusFilter == "Sold") {
            uiState.soldItems.forEach { sold ->
                val matchResult = evaluateMobileMatch(
                    qLower = qLower,
                    qDigits = qDigits,
                    fieldFilter = uiState.globalSearchFieldFilter,
                    model = sold.model,
                    imei = sold.imei,
                    imei2 = sold.imei2,
                    sellerName = sold.sellerName,
                    sellerPhone = sold.sellerPhone,
                    sellerWa = sold.sellerWa,
                    sellerCnic = sold.sellerCnic,
                    customerName = sold.customerName,
                    customerPhone = sold.customerPhone
                )
                if (matchResult.matches) {
                    add(
                        UnifiedMobileSearchEntry(
                            uniqueKey = "sold_${sold.id}",
                            isSold = true,
                            model = sold.model,
                            imei = sold.imei,
                            imei2 = sold.imei2,
                            specs = sold.specsSummary,
                            sim = sold.sim,
                            statusColorHex = sold.statusColorHex,
                            purchasePrice = sold.purchasePrice,
                            salePrice = sold.salePrice,
                            profit = sold.profit,
                            paymentMethod = sold.paymentMethod,
                            sellerName = sold.sellerName,
                            sellerPhone = sold.sellerPhone,
                            sellerWa = sold.sellerWa,
                            sellerCnic = sold.sellerCnic,
                            customerName = sold.customerName,
                            customerPhone = sold.customerPhone,
                            phonePhotoUris = sold.phonePhotoUris,
                            isExactMatch = matchResult.isExact,
                            matchedByLabel = matchResult.matchedBy,
                            originalStockItem = null,
                            originalSoldId = sold.id
                        )
                    )
                }
            }
        }
    }.sortedByDescending { it.isExactMatch }

    var previewPhotoUri by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 28.dp, bottom = 114.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "search_header_controls") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Top Header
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
                testTag = "search_back_button"
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Search Mobile",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.txt,
                    lineHeight = 24.sp
                )
                Text(
                    text = "Find sold or purchased mobile by IMEI, name, or number",
                    fontSize = 11.sp,
                    color = colors.sub,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }

        // Search Box with Clear Affordance
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GlassTextField(
                value = rawQuery,
                onValueChange = onQueryChange,
                placeholder = "Search by IMEI, seller/buyer name, or phone number",
                modifier = Modifier.weight(1f),
                testTag = "global_search_input"
            )
            if (rawQuery.isNotEmpty()) {
                MiniButton(
                    text = "Clear",
                    onClick = { onQueryChange("") },
                    height = 44.dp
                )
            }
        }

        // Filter Chips Row 1: Search By Field (All / IMEI / Name / Number) with Sliding Pill Indicator
        SlidingFilterChipRow(
            options = fieldFilters,
            selectedOption = uiState.globalSearchFieldFilter,
            onOptionSelected = onFieldFilterSelect,
            testTagProvider = { field -> "search_field_chip_${field.lowercase()}" },
            showCheckmark = false,
            enableAnimation = uiState.animationsEnabled,
            leadingContent = {
                SectionHeader(
                    text = "BY:",
                    modifier = Modifier.padding(end = 2.dp)
                )
            }
        )

        // Filter Chips Row 2: Mobile Status (All / Purchased / Sold) with Sliding Pill Indicator
        SlidingFilterChipRow(
            options = statusFilters,
            selectedOption = uiState.globalSearchStatusFilter,
            onOptionSelected = onStatusFilterSelect,
            labelProvider = { status ->
                val count = when (status) {
                    "Purchased" -> uiState.stockItems.size
                    "Sold" -> uiState.soldItems.size
                    else -> uiState.stockItems.size + uiState.soldItems.size
                }
                "$status ($count)"
            },
            testTagProvider = { status -> "search_status_chip_${status.lowercase()}" },
            showCheckmark = false,
            enableAnimation = uiState.animationsEnabled,
            leadingContent = {
                SectionHeader(
                    text = "STATUS:",
                    modifier = Modifier.padding(end = 2.dp)
                )
            }
        )
            }
        }

        // Results List or Empty State with Animated List Item Placement
        if (allEntries.isNotEmpty()) {
            items(allEntries, key = { it.uniqueKey }) { entry ->
                SearchMobileResultCard(
                    entry = entry,
                    onSellClick = {
                        entry.originalStockItem?.let(onSellStockItem)
                    },
                    onDeleteClick = {
                        if (entry.isSold) {
                            entry.originalSoldId?.let(onDeleteSoldItem)
                        } else {
                            entry.originalStockItem?.let { onDeleteStockItem(it.id) }
                        }
                    },
                    onPhotoClick = { uri -> previewPhotoUri = uri },
                    modifier = Modifier.animateItem(
                        fadeInSpec = tween(durationMillis = 250),
                        placementSpec = spring(
                            dampingRatio = 0.78f,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        fadeOutSpec = tween(durationMillis = 180)
                    )
                )
            }
        } else {
            item(key = "search_empty_state") {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 26.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (query.isNotEmpty()) {
                                "No matching mobile found"
                            } else {
                                "No sold or purchased mobiles yet"
                            },
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.txt,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (query.isNotEmpty()) {
                                "Try searching with another IMEI, seller/customer name, or phone number."
                            } else {
                                "Buy or sell a phone to search its exact record by IMEI, name, or number."
                            },
                            fontSize = 11.5.sp,
                            color = colors.sub,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MiniButton(
                                text = "+ Buy Phone",
                                onClick = { onNavigate(AppScreen.BUY) },
                                height = 38.dp
                            )
                            MiniButton(
                                text = "+ Sell Phone",
                                onClick = { onNavigate(AppScreen.SELL) },
                                height = 38.dp
                            )
                        }
                    }
                }
            }
        }
    }

    if (previewPhotoUri != null) {
        FullScreenPhotoDialog(
            photoUri = previewPhotoUri!!,
            onDismiss = { previewPhotoUri = null }
        )
    }
}

private data class MatchEvaluation(
    val matches: Boolean,
    val isExact: Boolean,
    val matchedBy: String
)

private fun evaluateMobileMatch(
    qLower: String,
    qDigits: String,
    fieldFilter: String,
    model: String,
    imei: String,
    imei2: String,
    sellerName: String,
    sellerPhone: String,
    sellerWa: String,
    sellerCnic: String,
    customerName: String,
    customerPhone: String
): MatchEvaluation {
    if (qLower.isEmpty()) {
        return MatchEvaluation(matches = true, isExact = false, matchedBy = "")
    }

    val cleanImei1 = imei.filter { it.isDigit() }
    val cleanImei2 = imei2.filter { it.isDigit() }
    val cleanSellerPhone = sellerPhone.filter { it.isDigit() }
    val cleanSellerWa = sellerWa.filter { it.isDigit() }
    val cleanSellerCnic = sellerCnic.filter { it.isDigit() }
    val cleanCustomerPhone = customerPhone.filter { it.isDigit() }

    // 1. IMEI check
    val imeiExact = qDigits.isNotEmpty() && (
            cleanImei1.equals(qDigits, ignoreCase = true) ||
                    cleanImei2.equals(qDigits, ignoreCase = true) ||
                    (qDigits.length >= 4 && (cleanImei1.endsWith(qDigits) || cleanImei2.endsWith(qDigits)))
            )
    val imeiPartial = (qDigits.isNotEmpty() && (cleanImei1.contains(qDigits) || cleanImei2.contains(qDigits))) ||
            imei.lowercase().contains(qLower) ||
            imei2.lowercase().contains(qLower)

    // 2. Name check (Seller Name, Customer/Buyer Name, or Phone Model Name)
    val nameExact = sellerName.equals(qLower, ignoreCase = true) ||
            customerName.equals(qLower, ignoreCase = true) ||
            model.equals(qLower, ignoreCase = true)
    val namePartial = sellerName.lowercase().contains(qLower) ||
            customerName.lowercase().contains(qLower) ||
            model.lowercase().contains(qLower)

    // 3. Number check (Seller Phone, WhatsApp, Customer Phone, or CNIC)
    val numberExact = qDigits.length >= 4 && (
            cleanSellerPhone == qDigits ||
                    cleanSellerWa == qDigits ||
                    cleanCustomerPhone == qDigits ||
                    cleanSellerCnic == qDigits ||
                    (qDigits.length >= 7 && (
                            cleanSellerPhone.endsWith(qDigits) ||
                                    cleanCustomerPhone.endsWith(qDigits) ||
                                    cleanSellerWa.endsWith(qDigits)
                            ))
            )
    val numberPartial = (qDigits.isNotEmpty() && (
            cleanSellerPhone.contains(qDigits) ||
                    cleanSellerWa.contains(qDigits) ||
                    cleanCustomerPhone.contains(qDigits) ||
                    cleanSellerCnic.contains(qDigits)
            )) ||
            sellerPhone.lowercase().contains(qLower) ||
            customerPhone.lowercase().contains(qLower) ||
            sellerCnic.lowercase().contains(qLower)

    return when (fieldFilter) {
        "IMEI" -> MatchEvaluation(
            matches = imeiExact || imeiPartial,
            isExact = imeiExact,
            matchedBy = if (imeiExact) "Exact IMEI Match" else "IMEI Match"
        )
        "Name" -> MatchEvaluation(
            matches = nameExact || namePartial,
            isExact = nameExact,
            matchedBy = if (nameExact) "Exact Name Match" else "Name Match"
        )
        "Number" -> MatchEvaluation(
            matches = numberExact || numberPartial,
            isExact = numberExact,
            matchedBy = if (numberExact) "Exact Number Match" else "Number Match"
        )
        else -> {
            val anyMatch = imeiExact || imeiPartial || nameExact || namePartial || numberExact || numberPartial
            val anyExact = imeiExact || nameExact || numberExact
            val label = when {
                imeiExact -> "Exact IMEI Match"
                numberExact -> "Exact Number Match"
                nameExact -> "Exact Name Match"
                imeiPartial -> "Matched by IMEI"
                numberPartial -> "Matched by Number"
                namePartial -> "Matched by Name"
                else -> ""
            }
            MatchEvaluation(matches = anyMatch, isExact = anyExact, matchedBy = label)
        }
    }
}

@Composable
private fun SearchMobileResultCard(
    entry: UnifiedMobileSearchEntry,
    onSellClick: () -> Unit,
    onDeleteClick: () -> Unit = {},
    onPhotoClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val badgeBg = if (entry.isSold) Color(0xFFFB5F7E) else Color(0xFF10B981)
    val statusText = if (entry.isSold) "SOLD" else "PURCHASED · IN STOCK"
    var isExpanded by remember { mutableStateOf(false) }
    val chevronRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMedium),
        label = "searchResultChevron"
    )

    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("search_result_${entry.uniqueKey}"),
        cornerRadius = 22.dp,
        onClick = { isExpanded = !isExpanded },
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top Status & Match Badges Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(badgeBg.copy(alpha = 0.2f))
                            .border(1.dp, badgeBg, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = statusText,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = badgeBg
                        )
                    }

                    if (entry.matchedByLabel.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(colors.ac.copy(alpha = 0.16f))
                                .border(1.dp, colors.ac.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = entry.matchedByLabel.uppercase(),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.ac
                            )
                        }
                    }
                }

                // SIM Status Dot + Text
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color(entry.statusColorHex))
                    )
                    Text(
                        text = entry.sim,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.txt
                    )
                }
            }

            // Phone Model, Icon & Price Summary
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.linearGradient(listOf(colors.iA, colors.iB)))
                        .border(1.dp, colors.ibd, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(22.dp)) {
                        val w = size.width
                        val h = size.height
                        val strokeW = 2.dp.toPx()
                        drawRoundRect(
                            color = colors.ac,
                            topLeft = Offset(w * (7f / 24f), h * (2.5f / 24f)),
                            size = Size(w * (10f / 24f), h * (19f / 24f)),
                            cornerRadius = CornerRadius(w * 0.1f),
                            style = Stroke(width = strokeW)
                        )
                        drawLine(
                            color = colors.ac,
                            start = Offset(w * (11f / 24f), h * (18.5f / 24f)),
                            end = Offset(w * (13f / 24f), h * (18.5f / 24f)),
                            strokeWidth = strokeW,
                            cap = StrokeCap.Round
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = entry.model,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.txt
                    )
                    if (entry.specs.isNotEmpty()) {
                        Text(
                            text = entry.specs,
                            fontSize = 11.sp,
                            color = colors.sub
                        )
                    }
                    Text(
                        text = if (entry.imei2.isNotEmpty()) {
                            "IMEI 1: ${entry.imei} · IMEI 2: ${entry.imei2}"
                        } else {
                            "IMEI: ${entry.imei.ifEmpty { "N/A" }}"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.ac
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (entry.isSold) {
                            "PKR ${AppViewModel.formatCompactPrice(entry.salePrice)}"
                        } else {
                            "PKR ${AppViewModel.formatCompactPrice(entry.purchasePrice)}"
                        },
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.txt,
                        fontFamily = InterFontFamily
                    )
                    Text(
                        text = if (entry.isSold) "Sale Price" else "Bought For",
                        fontSize = 10.sp,
                        color = colors.sub
                    )
                    Canvas(
                        modifier = Modifier
                            .padding(top = 3.dp)
                            .size(12.dp)
                            .rotate(chevronRotation)
                    ) {
                        val path = Path().apply {
                            moveTo(size.width * 0.2f, size.height * 0.35f)
                            lineTo(size.width * 0.5f, size.height * 0.68f)
                            lineTo(size.width * 0.8f, size.height * 0.35f)
                        }
                        drawPath(
                            path = path,
                            color = colors.sub,
                            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }
            }

            // Expandable Hardware & Ledger Breakdown
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(
                    animationSpec = spring(
                        dampingRatio = 0.78f,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ) + fadeIn(tween(180)),
                exit = shrinkVertically(
                    animationSpec = spring(
                        dampingRatio = 0.82f,
                        stiffness = Spring.StiffnessMedium
                    )
                ) + fadeOut(tween(140))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.kb)
                        .border(1.dp, colors.kbd, RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SectionHeader(text = "EXPANDED IMEI & FINANCIAL DETAILS")
                    Text(
                        text = "IMEI 1: ${entry.imei.ifEmpty { "N/A" }}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.txt
                    )
                    if (entry.imei2.isNotEmpty()) {
                        Text(
                            text = "IMEI 2: ${entry.imei2}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.txt
                        )
                    }
                    entry.originalStockItem?.let { stock ->
                        Text(
                            text = "Battery: ${stock.batteryHealth} · Body: ${stock.bodyCondition} · Screen: ${stock.screenCondition}",
                            fontSize = 10.5.sp,
                            color = colors.sub
                        )
                        if (stock.accessories.isNotEmpty()) {
                            Text(
                                text = "Accessories: ${stock.accessories.joinToString(", ")}",
                                fontSize = 10.5.sp,
                                color = colors.sub
                            )
                        }
                    }
                }
            }

            // Divider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(colors.bd.copy(alpha = 0.5f))
            )

            // Seller & Buyer Details Box
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.kb)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (entry.sellerName.isNotEmpty() || entry.sellerPhone.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Purchased From: ${entry.sellerName.ifEmpty { "N/A" }}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.txt
                        )
                        if (entry.sellerPhone.isNotEmpty()) {
                            Text(
                                text = entry.sellerPhone,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.ac
                            )
                        }
                    }
                }

                if (entry.sellerCnic.isNotEmpty()) {
                    Text(
                        text = "Seller CNIC: ${entry.sellerCnic}",
                        fontSize = 10.5.sp,
                        color = colors.sub
                    )
                }

                if (entry.isSold) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Sold To: ${entry.customerName}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.txt
                        )
                        if (entry.customerPhone.isNotEmpty()) {
                            Text(
                                text = entry.customerPhone,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.ac
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Cost: PKR ${AppViewModel.formatCompactPrice(entry.purchasePrice)} · ${entry.paymentMethod}",
                            fontSize = 10.5.sp,
                            color = colors.sub
                        )
                        Text(
                            text = "Profit: PKR ${AppViewModel.formatCompactPrice(entry.profit)}",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (entry.profit >= 0) Color(0xFF10B981) else Color(0xFFFB5F7E)
                        )
                    }
                }
            }

            // Mobile Photos Strip (if photos were saved when buying or selling)
            if (entry.phonePhotoUris.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    SectionHeader(text = "MOBILE PHOTOS (${entry.phonePhotoUris.size})")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(entry.phonePhotoUris) { uri ->
                            AsyncImage(
                                model = uri,
                                contentDescription = entry.model,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.dp, colors.kbd, RoundedCornerShape(12.dp))
                                    .clickable { onPhotoClick(uri) }
                            )
                        }
                    }
                }
            }

            // Quick Action Row: Small Delete Button + Sell Action if Purchased / In Stock
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SmallDeleteButton(
                    onClick = onDeleteClick,
                    testTag = "delete_from_search_${entry.uniqueKey}"
                )

                if (!entry.isSold && entry.originalStockItem != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Brush.linearGradient(listOf(Color(0xFFFB5F7E), Color(0xFFD92D52))))
                            .clickable { onSellClick() }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("sell_from_search_${entry.uniqueKey}")
                    ) {
                        Text(
                            text = "Sell This Mobile →",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
