package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.model.AppScreen
import com.example.model.SoldMobileItem
import com.example.model.StockItem
import com.example.ui.AppUiState
import com.example.ui.AppViewModel
import com.example.ui.components.FullScreenPhotoDialog
import com.example.ui.components.GlassActionButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassTextField
import com.example.ui.components.MiniButton
import com.example.ui.components.PrimaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.SlidingFilterChipRow
import com.example.ui.components.SmallDeleteButton
import com.example.ui.components.SwitchCircleButton
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LocalAppColors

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
    val originalSoldItem: SoldMobileItem? = null,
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
                            paymentMethod = item.paymentMethod,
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
                            originalSoldItem = sold,
                            originalSoldId = sold.id
                        )
                    )
                }
            }
        }
    }.sortedByDescending { it.isExactMatch }

    var selectedEntry by remember { mutableStateOf<UnifiedMobileSearchEntry?>(null) }
    var previewPhotoUri by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 28.dp, bottom = 114.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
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

                // Filter Chips Row 1: Search By Field (All / IMEI / Name / Number)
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

                // Filter Chips Row 2: Mobile Status (All / Purchased / Sold)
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

        // Results List or Empty State
        if (allEntries.isNotEmpty()) {
            items(allEntries, key = { it.uniqueKey }) { entry ->
                SearchMobileResultCard(
                    entry = entry,
                    onClick = { selectedEntry = entry },
                    onDeleteClick = {
                        if (entry.isSold) {
                            entry.originalSoldId?.let(onDeleteSoldItem)
                        } else {
                            entry.originalStockItem?.let { onDeleteStockItem(it.id) }
                        }
                    },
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
                    }
                }
            }
        }
    }

    if (selectedEntry != null) {
        val target = selectedEntry!!
        SearchMobileDetailDialog(
            entry = target,
            onDismiss = { selectedEntry = null },
            onSellClick = {
                selectedEntry = null
                target.originalStockItem?.let(onSellStockItem)
            },
            onDeleteClick = {
                selectedEntry = null
                if (target.isSold) {
                    target.originalSoldId?.let(onDeleteSoldItem)
                } else {
                    target.originalStockItem?.let { onDeleteStockItem(it.id) }
                }
            },
            onPhotoClick = { uri -> previewPhotoUri = uri }
        )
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
    onClick: () -> Unit,
    onDeleteClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val recordedPrice = if (entry.isSold) entry.salePrice else entry.purchasePrice

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
        enableTapAnimation = false,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onClick)
                    .padding(vertical = 2.dp)
                    .testTag("search_result_${entry.uniqueKey}"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = entry.model,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.txt,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "PKR ${AppViewModel.formatPrice(recordedPrice)}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.txt,
                    fontFamily = InterFontFamily,
                    maxLines = 1
                )
            }

            SmallDeleteButton(
                onClick = onDeleteClick,
                testTag = "delete_from_search_${entry.uniqueKey}"
            )
        }
    }
}

@Composable
private fun SearchMobileDetailDialog(
    entry: UnifiedMobileSearchEntry,
    onDismiss: () -> Unit,
    onSellClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onPhotoClick: (String) -> Unit
) {
    val colors = LocalAppColors.current
    val stock = entry.originalStockItem
    val sold = entry.originalSoldItem
    val badgeBg = if (entry.isSold) Color(0xFFFB5F7E) else Color(0xFF10B981)
    val statusText = if (entry.isSold) "SOLD" else "PURCHASED · IN STOCK"

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.68f))
                .padding(horizontal = 16.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(if (colors.isDark) Color(0xFF18120E) else Color(0xFFEEF2FF))
            ) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 26.dp,
                    enableTapAnimation = false,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 630.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Header Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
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
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(Color(entry.statusColorHex))
                                        )
                                        Text(
                                            text = entry.sim,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.txt
                                        )
                                    }
                                }
                                Text(
                                    text = entry.model,
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.txt,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SmallDeleteButton(
                                    onClick = onDeleteClick,
                                    testTag = "modal_delete_search_${entry.uniqueKey}"
                                )
                                MiniButton(
                                    text = "Close",
                                    onClick = onDismiss,
                                    height = 34.dp
                                )
                            }
                        }

                        // Price & Financial Summary Banner
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(colors.kb)
                                .border(1.dp, colors.kbd, RoundedCornerShape(16.dp))
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (entry.isSold) "SELLING PRICE" else "PURCHASE PRICE",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.sub
                                )
                                Text(
                                    text = if (entry.isSold) {
                                        "PKR ${AppViewModel.formatPrice(entry.salePrice)}"
                                    } else {
                                        "PKR ${AppViewModel.formatPrice(entry.purchasePrice)}"
                                    },
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = colors.ac,
                                    fontFamily = InterFontFamily
                                )
                            }
                            if (entry.isSold) {
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "Bought: PKR ${AppViewModel.formatPrice(entry.purchasePrice)}",
                                        fontSize = 11.sp,
                                        color = colors.sub
                                    )
                                    Text(
                                        text = "Profit: PKR ${AppViewModel.formatPrice(entry.profit)}",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (entry.profit >= 0L) Color(0xFF10B981) else Color(0xFFFB5F7E)
                                    )
                                }
                            } else {
                                Text(
                                    text = entry.paymentMethod.ifBlank { "Cash" },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.txt
                                )
                            }
                        }

                        // Mobile Photos Gallery
                        if (entry.phonePhotoUris.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                SectionHeader(text = "MOBILE PHOTOS (${entry.phonePhotoUris.size})")
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(entry.phonePhotoUris) { uri ->
                                        AsyncImage(
                                            model = uri,
                                            contentDescription = entry.model,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(84.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .border(1.dp, colors.kbd, RoundedCornerShape(14.dp))
                                                .clickable { onPhotoClick(uri) }
                                        )
                                    }
                                }
                            }
                        }

                        // Complete Specifications
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(colors.kb)
                                .border(1.dp, colors.kbd, RoundedCornerShape(16.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            SectionHeader(text = "MOBILE SPECIFICATIONS")
                            val brand = stock?.brand ?: sold?.brand ?: ""
                            if (brand.isNotBlank()) {
                                SearchDetailRow("Brand", brand)
                            }
                            SearchDetailRow("Model", entry.model)
                            SearchDetailRow("IMEI 1", entry.imei.ifBlank { "N/A" })
                            if (entry.imei2.isNotBlank()) {
                                SearchDetailRow("IMEI 2", entry.imei2)
                            }
                            SearchDetailRow("Network / SIM Status", entry.sim)
                            val storage = stock?.storage ?: sold?.storage ?: ""
                            val ram = stock?.ram ?: sold?.ram ?: ""
                            if (storage.isNotBlank() || ram.isNotBlank()) {
                                SearchDetailRow("Storage & RAM", "$storage / $ram")
                            }
                            val color = stock?.color ?: sold?.color ?: ""
                            if (color.isNotBlank()) {
                                SearchDetailRow("Color", color)
                            }
                            val box = stock?.box ?: sold?.box ?: ""
                            if (box.isNotBlank()) {
                                SearchDetailRow("Packaging / Box", box)
                            }
                            val body = stock?.bodyCondition ?: sold?.bodyCondition ?: ""
                            if (body.isNotBlank()) {
                                SearchDetailRow("Body Condition", body)
                            }
                            val screen = stock?.screenCondition ?: sold?.screenCondition ?: ""
                            if (screen.isNotBlank()) {
                                SearchDetailRow("Screen Condition", screen)
                            }
                            val battery = stock?.batteryHealth ?: sold?.batteryHealth ?: ""
                            if (battery.isNotBlank()) {
                                SearchDetailRow("Battery Health", battery)
                            }
                            val accessories = stock?.accessories ?: sold?.accessories ?: emptyList()
                            if (accessories.isNotEmpty()) {
                                SearchDetailRow("Accessories", accessories.joinToString(", "))
                            }
                            if (stock != null) {
                                if (stock.warrantyTerms.isNotEmpty()) {
                                    SearchDetailRow("Warranty Terms", stock.warrantyTerms.joinToString(", "))
                                }
                                if (stock.warrantyNote.isNotBlank()) {
                                    SearchDetailRow("Warranty Note", stock.warrantyNote)
                                }
                                if (stock.purchaseRemarks.isNotBlank()) {
                                    SearchDetailRow("Purchase Remarks", stock.purchaseRemarks)
                                }
                            }
                            if (sold != null && sold.saleNote.isNotBlank()) {
                                SearchDetailRow("Sale Notes", sold.saleNote)
                            }
                        }

                        // Seller Information
                        if (entry.sellerName.isNotBlank() || entry.sellerPhone.isNotBlank() || entry.sellerCnic.isNotBlank()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(colors.kb)
                                    .border(1.dp, colors.kbd, RoundedCornerShape(16.dp))
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SectionHeader(text = "PURCHASED FROM (SELLER)")
                                if (entry.sellerName.isNotBlank()) SearchDetailRow("Seller Name", entry.sellerName)
                                val father = stock?.sellerFather ?: sold?.sellerFather ?: ""
                                if (father.isNotBlank()) SearchDetailRow("Father's Name", father)
                                if (entry.sellerPhone.isNotBlank()) SearchDetailRow("Phone", entry.sellerPhone)
                                if (entry.sellerWa.isNotBlank()) SearchDetailRow("WhatsApp", entry.sellerWa)
                                if (entry.sellerCnic.isNotBlank()) SearchDetailRow("CNIC", entry.sellerCnic)
                                val addr = stock?.sellerAddress ?: sold?.sellerAddress ?: ""
                                if (addr.isNotBlank()) SearchDetailRow("Address", addr)

                                if (stock != null && (!stock.cnicFrontUri.isNullOrBlank() || !stock.cnicBackUri.isNullOrBlank())) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    SectionHeader(text = "SELLER CNIC PHOTOS")
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        if (!stock.cnicFrontUri.isNullOrBlank()) {
                                            AsyncImage(
                                                model = stock.cnicFrontUri,
                                                contentDescription = "Seller CNIC Front",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(80.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .border(1.dp, colors.kbd, RoundedCornerShape(12.dp))
                                                    .clickable { onPhotoClick(stock.cnicFrontUri) }
                                            )
                                        }
                                        if (!stock.cnicBackUri.isNullOrBlank()) {
                                            AsyncImage(
                                                model = stock.cnicBackUri,
                                                contentDescription = "Seller CNIC Back",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(80.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .border(1.dp, colors.kbd, RoundedCornerShape(12.dp))
                                                    .clickable { onPhotoClick(stock.cnicBackUri) }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Buyer Information (if sold)
                        if (entry.isSold && sold != null) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(colors.kb)
                                    .border(1.dp, colors.kbd, RoundedCornerShape(16.dp))
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SectionHeader(text = "SOLD TO (BUYER)")
                                SearchDetailRow("Buyer Name", sold.customerName.ifBlank { "Walk-in Customer" })
                                if (sold.customerPhone.isNotBlank()) SearchDetailRow("Phone", sold.customerPhone)
                                if (sold.customerCnic.isNotBlank()) SearchDetailRow("CNIC", sold.customerCnic)
                                if (sold.customerAddress.isNotBlank()) SearchDetailRow("Address", sold.customerAddress)
                                if (sold.saleDateFormatted.isNotBlank()) SearchDetailRow("Sale Date", sold.saleDateFormatted)
                                SearchDetailRow("Payment Method", sold.paymentMethod)
                            }
                        }

                        if (!entry.isSold && entry.originalStockItem != null) {
                            PrimaryButton(
                                text = "Sell This Mobile",
                                onClick = onSellClick,
                                height = 50.dp,
                                gradientColors = listOf(Color(0xFFFB5F7E), Color(0xFFD92D52)),
                                shadowColor = Color(0x66FB5F7E),
                                testTag = "sell_from_search_${entry.uniqueKey}"
                            )
                        }

                        GlassActionButton(
                            text = "Close",
                            onClick = onDismiss,
                            height = 42.dp,
                            showChevron = false,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchDetailRow(label: String, value: String) {
    val colors = LocalAppColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            fontSize = 11.5.sp,
            color = colors.sub,
            modifier = Modifier.weight(0.42f)
        )
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.txt,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.58f)
        )
    }
}
