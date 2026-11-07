package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.model.StockItem
import com.example.ui.AppViewModel
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Path
import com.example.ui.components.FullScreenPhotoDialog
import com.example.ui.components.GlassActionButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassTextField
import com.example.ui.components.MiniButton
import com.example.ui.components.PrimaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.SelectionChip
import com.example.ui.components.SlidingFilterChipRow
import com.example.ui.components.SmallDeleteButton
import com.example.ui.components.SwitchCircleButton
import com.example.ui.components.rememberAnimatedInt
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LocalAppColors
import com.example.ui.theme.SohailPalette

@Composable
fun StockScreen(
    stockItems: List<StockItem>,
    totalValueFormatted: String,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    selectedFilter: String,
    onFilterSelect: (String) -> Unit,
    onBackClick: () -> Unit,
    onBuyPhoneClick: () -> Unit,
    onSellPhoneClick: (StockItem) -> Unit = {},
    onDeleteStockItem: (Long) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    var viewingStockItem by remember { mutableStateOf<StockItem?>(null) }
    var previewPhotoUri by remember { mutableStateOf<String?>(null) }

    val filterOptions = remember {
        listOf(
            "All", "PTA", "Non-PTA", "JV", "SIM Locked",
            "CPID", "Punch", "Active", "Non Active", "SIM Working"
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 28.dp, bottom = 114.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        // Top Bar
        item(key = "stock_top_bar") {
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
                    testTag = "stock_back_button"
                )

                val animatedStockCount = rememberAnimatedInt(stockItems.size)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Stock",
                        fontSize = 18.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.txt,
                        lineHeight = 21.sp
                    )
                    Text(
                        text = "$animatedStockCount phones in stock · Tap any phone to view details",
                        fontSize = 10.5.sp,
                        color = colors.sub,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }

        // Search Input
        item(key = "stock_search_bar") {
            GlassTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = "Search model or IMEI",
                testTag = "stock_search_input"
            )
        }

        // Filter Header & Sliding Pill Filter Chips
        item(key = "stock_filter_chips") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader(text = "FILTER")
                SlidingFilterChipRow(
                    options = filterOptions,
                    selectedOption = selectedFilter,
                    onOptionSelected = onFilterSelect,
                    testTagProvider = { filter ->
                        "filter_chip_${filter.lowercase().replace(" ", "_").replace("-", "_")}"
                    },
                    showCheckmark = false
                )
            }
        }

        // Items list or Empty State with Animated List Item Placement
        if (stockItems.isNotEmpty()) {
            items(stockItems, key = { it.id }) { item ->
                StockItemRow(
                    item = item,
                    onViewClick = { viewingStockItem = item },
                    onSellClick = { onSellPhoneClick(item) },
                    onDeleteClick = { onDeleteStockItem(item.id) },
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
            item(key = "stock_empty_state") {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 28.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (searchQuery.isNotEmpty() || selectedFilter != "All") "No matches found" else "No phones in stock",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.txt,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (searchQuery.isNotEmpty() || selectedFilter != "All") "Try another search or filter." else "Buy a phone and it will show up here ready to view or sell.",
                            fontSize = 11.5.sp,
                            color = colors.sub,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }

    // Bought Mobile Full Details & Sell Modal
    if (viewingStockItem != null) {
        BoughtMobileDetailDialog(
            item = viewingStockItem!!,
            onDismiss = { viewingStockItem = null },
            onSellClick = {
                val target = viewingStockItem!!
                viewingStockItem = null
                onSellPhoneClick(target)
            },
            onDeleteClick = {
                val targetId = viewingStockItem!!.id
                viewingStockItem = null
                onDeleteStockItem(targetId)
            },
            onPhotoClick = { uri -> previewPhotoUri = uri }
        )
    }

    // Full-screen Photo Preview Dialog
    if (previewPhotoUri != null) {
        FullScreenPhotoDialog(
            photoUri = previewPhotoUri!!,
            onDismiss = { previewPhotoUri = null }
        )
    }
}

@Composable
fun StockItemRow(
    item: StockItem,
    onViewClick: () -> Unit,
    onSellClick: () -> Unit,
    onDeleteClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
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
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onViewClick)
                    .padding(vertical = 3.dp)
                    .testTag("stock_item_${item.id}"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.model,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.txt,
                    maxLines = 1,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                )

                Text(
                    text = "PKR ${AppViewModel.formatPrice(item.price)}",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.ac,
                    fontFamily = InterFontFamily,
                    maxLines = 1,
                    softWrap = false
                )
            }

            SmallDeleteButton(
                onClick = onDeleteClick,
                testTag = "delete_stock_item_${item.id}"
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BoughtMobileDetailDialog(
    item: StockItem,
    onDismiss: () -> Unit,
    onSellClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onPhotoClick: (String) -> Unit
) {
    val colors = LocalAppColors.current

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
                        .heightIn(max = 620.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            SectionHeader(text = "BOUGHT MOBILE IN STOCK")
                            Text(
                                text = item.model,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.txt,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SmallDeleteButton(
                                onClick = onDeleteClick,
                                testTag = "modal_delete_mobile_button"
                            )
                            MiniButton(
                                text = "Close",
                                onClick = onDismiss,
                                height = 34.dp
                            )
                        }
                    }

                    // Actual Purchase Price & Network / SIM Status Banner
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
                                text = "ACTUAL PURCHASE PRICE",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.sub
                            )
                            Text(
                                text = "PKR ${AppViewModel.formatPrice(item.price)}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.ac,
                                fontFamily = InterFontFamily
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color(item.statusColorHex))
                            )
                            Text(
                                text = item.simStatus,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.txt
                            )
                        }
                    }

                    // Phone Photos Gallery (if any)
                    if (item.phonePhotoUris.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            SectionHeader(text = "MOBILE PHOTOS (${item.phonePhotoUris.size})")
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(item.phonePhotoUris) { uri ->
                                    AsyncImage(
                                        model = uri,
                                        contentDescription = "Mobile photo",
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

                    // Mobile Specifications & Purchase Details Grid
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.kb)
                            .border(1.dp, colors.kbd, RoundedCornerShape(16.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        SectionHeader(text = "MOBILE SPECIFICATIONS & PURCHASE DETAILS")
                        DetailRowItem("Purchase Price", "PKR ${AppViewModel.formatPrice(item.price)}")
                        DetailRowItem("Payment Method", item.paymentMethod)
                        DetailRowItem("Brand", item.brand)
                        DetailRowItem("IMEI 1", item.imei)
                        if (item.imei2.isNotEmpty()) {
                            DetailRowItem("IMEI 2", item.imei2)
                        }
                        DetailRowItem("Network / SIM Status", item.simStatus)
                        DetailRowItem("Packaging / Box", item.box + if (item.boxVerified) " (Verified ✓)" else "")
                        DetailRowItem("Storage & RAM", "${item.storage} / ${item.ram}" + if (item.ramVerified) " (Verified ✓)" else "")
                        DetailRowItem("Color", item.color)
                        DetailRowItem("Body Condition", item.bodyCondition + if (item.bodyVerified) " (Verified ✓)" else "")
                        DetailRowItem("Screen Condition", item.screenCondition + if (item.screenVerified) " (Verified ✓)" else "")
                        DetailRowItem("Battery Health", item.batteryHealth + if (item.batteryVerified) " (Verified ✓)" else "")
                        if (item.accessories.isNotEmpty()) {
                            DetailRowItem("Accessories", item.accessories.joinToString(", "))
                        }
                        if (item.warrantyTerms.isNotEmpty()) {
                            DetailRowItem("Warranty Terms", item.warrantyTerms.joinToString(", "))
                        }
                        if (item.warrantyNote.isNotEmpty()) {
                            DetailRowItem("Warranty Note", item.warrantyNote)
                        }
                        if (item.purchaseRemarks.isNotEmpty()) {
                            DetailRowItem("Purchase Remarks", item.purchaseRemarks)
                        }
                    }

                    // Seller Details & CNIC Photos (if entered during purchase)
                    if (
                        item.sellerName.isNotEmpty() ||
                        item.sellerPhone.isNotEmpty() ||
                        item.sellerCnic.isNotEmpty() ||
                        !item.cnicFrontUri.isNullOrBlank() ||
                        !item.cnicBackUri.isNullOrBlank()
                    ) {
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
                            if (item.sellerName.isNotEmpty()) DetailRowItem("Seller Name", item.sellerName)
                            if (item.sellerFather.isNotEmpty()) DetailRowItem("Father's Name", item.sellerFather)
                            if (item.sellerPhone.isNotEmpty()) DetailRowItem("Phone", item.sellerPhone)
                            if (item.sellerWa.isNotEmpty()) DetailRowItem("WhatsApp", item.sellerWa)
                            if (item.sellerCnic.isNotEmpty()) DetailRowItem("CNIC", item.sellerCnic)
                            if (item.sellerAddress.isNotEmpty()) DetailRowItem("Address", item.sellerAddress)

                            if (!item.cnicFrontUri.isNullOrBlank() || !item.cnicBackUri.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                SectionHeader(text = "SELLER CNIC PHOTOS")
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    if (!item.cnicFrontUri.isNullOrBlank()) {
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = "CNIC Front",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = colors.sub
                                            )
                                            AsyncImage(
                                                model = item.cnicFrontUri,
                                                contentDescription = "Seller CNIC Front",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(82.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .border(1.dp, colors.kbd, RoundedCornerShape(12.dp))
                                                    .clickable { onPhotoClick(item.cnicFrontUri) }
                                            )
                                        }
                                    }
                                    if (!item.cnicBackUri.isNullOrBlank()) {
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = "CNIC Back",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = colors.sub
                                            )
                                            AsyncImage(
                                                model = item.cnicBackUri,
                                                contentDescription = "Seller CNIC Back",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(82.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .border(1.dp, colors.kbd, RoundedCornerShape(12.dp))
                                                    .clickable { onPhotoClick(item.cnicBackUri) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Primary Sell CTA + Close
                    PrimaryButton(
                        text = "Sell This Mobile",
                        onClick = onSellClick,
                        height = 50.dp,
                        gradientColors = listOf(Color(0xFFFB5F7E), Color(0xFFD92D52)),
                        shadowColor = Color(0x66FB5F7E),
                        testTag = "modal_sell_mobile_button"
                    )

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
private fun DetailRowItem(label: String, value: String) {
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
