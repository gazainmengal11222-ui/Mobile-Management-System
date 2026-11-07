package com.example.ui.screens

import android.app.DatePickerDialog
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.AppScreen
import com.example.model.PhoneCatalog
import com.example.model.StockItem
import com.example.ui.AppUiState
import com.example.ui.AppViewModel
import com.example.ui.components.ChevronLeftIcon
import com.example.ui.components.FullScreenPhotoDialog
import com.example.ui.components.GlassActionButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassTextField
import com.example.ui.components.MiniButton
import com.example.ui.components.PrimaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.SelectionChip
import com.example.ui.components.SmallDeleteButton
import com.example.ui.components.SwitchCircleButton
import com.example.ui.components.VerificationCheckbox
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.SohailTheme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SellingScreen(
    uiState: AppUiState,
    viewModel: AppViewModel,
    modifier: Modifier = Modifier
) {
    val colors = SohailTheme.colors
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    val availableStockItems = remember(uiState.stockItems, uiState.soldItems) {
        val soldStockIds = uiState.soldItems.map { it.originalStockId }.filter { it != 0L }.toSet()
        val soldIds = uiState.soldItems.map { it.id }.toSet()
        uiState.stockItems.filter { it.id !in soldStockIds && it.id !in soldIds }
    }

    val selectedStockItem = remember(availableStockItems, uiState.selectedStockItemId) {
        availableStockItems.find { it.id == uiState.selectedStockItemId }
    }

    // Inventory dropdown open/close state
    var isInventoryDropdownOpen by remember {
        mutableStateOf(false)
    }

    // State for viewing full mobile details from the dropdown or selector bar
    var detailsStockItem by remember {
        mutableStateOf<StockItem?>(null)
    }
    var previewPhotoUri by remember {
        mutableStateOf<String?>(null)
    }

    val chevronRotation by animateFloatAsState(
        targetValue = if (isInventoryDropdownOpen) 180f else 0f,
        animationSpec = if (uiState.animationsEnabled) spring(stiffness = Spring.StiffnessMedium) else tween(0),
        label = "inventoryDropdownChevron"
    )

    fun openSaleDatePicker() {
        val cal = Calendar.getInstance()
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val pickedCal = Calendar.getInstance().apply {
                    set(Calendar.YEAR, year)
                    set(Calendar.MONTH, month)
                    set(Calendar.DAY_OF_MONTH, dayOfMonth)
                }
                val formatted = SimpleDateFormat("dd MMM yyyy", Locale.US).format(pickedCal.time)
                viewModel.updateSellDateFormatted(formatted)
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    val digitsOnly: (String) -> String = { it.filter { c -> c.isDigit() } }
    val sellingPriceLong = digitsOnly(uiState.sellPrice).toLongOrNull() ?: 0L
    val purchaseCost = selectedStockItem?.price ?: uiState.sellPurchasePrice
    val estimatedProfit = if (sellingPriceLong > 0L) sellingPriceLong - purchaseCost else 0L

    // Bright Cash / Home Blue gradient
    val cashHomeBlueGradient = listOf(Color(0xFF246BFD), Color(0xFF0D47E6))

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(start = 16.dp, end = 16.dp, top = 28.dp, bottom = 118.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Header with Back button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                SwitchCircleButton(
                    onClick = { viewModel.navigateTo(AppScreen.HOME) },
                    modifier = Modifier.testTag("back_button")
                ) {
                    ChevronLeftIcon(color = colors.txt)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Sell Mobile",
                        fontSize = 18.5.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 21.sp,
                        color = colors.txt,
                        fontFamily = FontFamily.SansSerif
                    )
                    Text(
                        text = "Select mobile from inventory, enter customer & sale details",
                        fontSize = 11.sp,
                        color = colors.sub,
                        fontFamily = FontFamily.SansSerif,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            // Validation / Error message toast if present
            if (!uiState.sellToastMessage.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFFB5F7E).copy(alpha = 0.16f))
                        .border(1.dp, Color(0xFFFB5F7E).copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = uiState.sellToastMessage,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFFB5F7E),
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Dismiss",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.txt,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { viewModel.clearSellToastMessage() }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            // =========================================================================
            // 1. SELECT MOBILE FROM INVENTORY (With Little Full-Details Button / Arrow)
            // =========================================================================
            GlassCard(
                cornerRadius = 24.dp,
                enableTapAnimation = false,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.kb)
                            .border(
                                width = 1.2.dp,
                                color = if (selectedStockItem != null) Color(0xFF246BFD).copy(alpha = 0.7f) else colors.kbd,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { isInventoryDropdownOpen = !isInventoryDropdownOpen }
                            .padding(start = 14.dp, end = 10.dp, top = 10.dp, bottom = 10.dp)
                            .testTag("select_mobile_inventory_dropdown"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = selectedStockItem?.let { "${it.model} · ${it.storage}/${it.ram}" }
                                    ?: "Select Mobile From Inventory...",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedStockItem != null) colors.txt else colors.sub,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (selectedStockItem != null) {
                                Text(
                                    text = "Purchase Price: PKR ${AppViewModel.formatPrice(selectedStockItem.price)} · ${selectedStockItem.color} · ${selectedStockItem.simStatus}",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.ac,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            // Little button + little arrow on the dropdown bar to view full mobile details
                            if (selectedStockItem != null) {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Brush.linearGradient(cashHomeBlueGradient))
                                        .clickable {
                                            detailsStockItem = selectedStockItem
                                        }
                                        .padding(horizontal = 9.dp, vertical = 6.dp)
                                        .testTag("sell_selected_mobile_details_button"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Details",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Canvas(modifier = Modifier.size(9.dp)) {
                                        val path = Path().apply {
                                            moveTo(size.width * 0.28f, size.height * 0.18f)
                                            lineTo(size.width * 0.74f, size.height * 0.5f)
                                            lineTo(size.width * 0.28f, size.height * 0.82f)
                                        }
                                        drawPath(
                                            path = path,
                                            color = Color.White,
                                            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
                                        )
                                    }
                                }
                            } else if (availableStockItems.isNotEmpty()) {
                                // Little arrow / details pill when not yet selected: opens dropdown or shows first item details
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFF246BFD).copy(alpha = 0.14f))
                                        .border(1.dp, Color(0xFF246BFD).copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                        .clickable {
                                            if (!isInventoryDropdownOpen) {
                                                isInventoryDropdownOpen = true
                                            } else {
                                                detailsStockItem = availableStockItems.firstOrNull()
                                            }
                                        }
                                        .padding(horizontal = 8.dp, vertical = 5.dp)
                                        .testTag("sell_dropdown_peek_button"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = "${availableStockItems.size}",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.ac
                                    )
                                    Canvas(modifier = Modifier.size(9.dp)) {
                                        val path = Path().apply {
                                            moveTo(size.width * 0.28f, size.height * 0.18f)
                                            lineTo(size.width * 0.74f, size.height * 0.5f)
                                            lineTo(size.width * 0.28f, size.height * 0.82f)
                                        }
                                        drawPath(
                                            path = path,
                                            color = colors.ac,
                                            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
                                        )
                                    }
                                }
                            }

                            // Dropdown Chevron Arrow Button
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(Color(0xFF246BFD).copy(alpha = 0.12f))
                                    .clickable { isInventoryDropdownOpen = !isInventoryDropdownOpen },
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(
                                    modifier = Modifier
                                        .size(13.dp)
                                        .rotate(chevronRotation)
                                ) {
                                    val path = Path().apply {
                                        moveTo(size.width * 0.2f, size.height * 0.35f)
                                        lineTo(size.width * 0.5f, size.height * 0.68f)
                                        lineTo(size.width * 0.8f, size.height * 0.35f)
                                    }
                                    drawPath(
                                        path = path,
                                        color = colors.ac,
                                        style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
                                    )
                                }
                            }
                        }
                    }

                    // Selected Mobile Summary & Photos Preview (Click to open complete details)
                    if (selectedStockItem != null) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.kb)
                                .border(1.dp, colors.kbd, RoundedCornerShape(14.dp))
                                .clickable { detailsStockItem = selectedStockItem }
                                .padding(horizontal = 12.dp, vertical = 9.dp)
                                .testTag("sell_selected_mobile_summary_card"),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = selectedStockItem.model,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.txt,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${selectedStockItem.storage} / ${selectedStockItem.ram} · ${selectedStockItem.color} · ${selectedStockItem.simStatus} · ${selectedStockItem.box}",
                                        fontSize = 10.5.sp,
                                        color = colors.sub,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "PKR ${AppViewModel.formatPrice(selectedStockItem.price)}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = colors.ac,
                                    fontFamily = InterFontFamily
                                )
                            }

                            if (selectedStockItem.phonePhotoUris.isNotEmpty()) {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(selectedStockItem.phonePhotoUris) { uri ->
                                        AsyncImage(
                                            model = uri,
                                            contentDescription = selectedStockItem.model,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(56.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .border(1.dp, colors.kbd, RoundedCornerShape(10.dp))
                                                .clickable { previewPhotoUri = uri }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Expandable Inventory List
                    AnimatedVisibility(
                        visible = isInventoryDropdownOpen && availableStockItems.isNotEmpty(),
                        enter = if (uiState.animationsEnabled) {
                            expandVertically(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) +
                                fadeIn(animationSpec = tween(180))
                        } else {
                            expandVertically(animationSpec = tween(0))
                        },
                        exit = if (uiState.animationsEnabled) {
                            shrinkVertically(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) +
                                fadeOut(animationSpec = tween(140))
                        } else {
                            shrinkVertically(animationSpec = tween(0))
                        }
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            availableStockItems.forEach { stockItem ->
                                val isSelected = uiState.selectedStockItemId == stockItem.id
                                InventoryDropdownMobileItemCard(
                                    item = stockItem,
                                    isSelected = isSelected,
                                    onClick = {
                                        viewModel.selectStockItemForSale(stockItem, navigateToSell = false)
                                        isInventoryDropdownOpen = false
                                    },
                                    onDetailsClick = {
                                        detailsStockItem = stockItem
                                    },
                                    onDeleteClick = {
                                        viewModel.deleteStockItem(stockItem.id)
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // =========================================================================
            // 2. CUSTOMER INFORMATION SECTION
            // =========================================================================
            GlassCard(
                cornerRadius = 24.dp,
                enableTapAnimation = false,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    SectionHeader(text = "CUSTOMER INFORMATION")

                    // Row 1: Customer Name & Customer Phone Number
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            SellFieldLabel("CUSTOMER NAME")
                            GlassTextField(
                                value = uiState.sellCustomer,
                                onValueChange = { viewModel.updateSellCustomer(it) },
                                placeholder = "Full name",
                                testTag = "sell_customer_input"
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            SellFieldLabel("CUSTOMER PHONE NUMBER")
                            GlassTextField(
                                value = uiState.sellCustomerPhone,
                                onValueChange = { viewModel.updateSellCustomerPhone(it) },
                                placeholder = "0300-1234567",
                                keyboardType = KeyboardType.Phone,
                                testTag = "sell_customer_phone_input"
                            )
                        }
                    }

                    // Row 2: Customer CNIC & Customer Address
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            SellFieldLabel("CUSTOMER CNIC (OPTIONAL)")
                            GlassTextField(
                                value = uiState.sellCustomerCnic,
                                onValueChange = { viewModel.updateSellCustomerCnic(it) },
                                placeholder = "35202-0000000-0",
                                keyboardType = KeyboardType.Number,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "sell_customer_cnic_input"
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            SellFieldLabel("CUSTOMER ADDRESS")
                            GlassTextField(
                                value = uiState.sellCustomerAddress,
                                onValueChange = { viewModel.updateSellCustomerAddress(it) },
                                placeholder = "City / Street address",
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "sell_customer_address_input"
                            )
                        }
                    }
                }
            }

            // =========================================================================
            // 3. SALE INFORMATION SECTION
            // =========================================================================
            GlassCard(
                cornerRadius = 24.dp,
                enableTapAnimation = false,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    SectionHeader(text = "SALE INFORMATION")

                    // Row 1: Selling Price & Sale Date
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            SellFieldLabel("SELLING PRICE (PKR)")
                            GlassTextField(
                                value = uiState.sellPrice,
                                onValueChange = { newPrice ->
                                    viewModel.updateSellPrice(newPrice)
                                },
                                placeholder = "0",
                                keyboardType = KeyboardType.Number,
                                testTag = "sell_price_input"
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            SellFieldLabel("SALE DATE")
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(colors.kb)
                                    .border(1.dp, colors.kbd, RoundedCornerShape(14.dp))
                                    .clickable { openSaleDatePicker() }
                                    .padding(horizontal = 12.dp)
                                    .testTag("sell_date_picker_button"),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = uiState.sellDateFormatted,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.txt
                                    )
                                    Text(
                                        text = "Pick",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.ac
                                    )
                                }
                            }
                        }
                    }

                    // Payment Method Chips
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        SellFieldLabel("PAYMENT METHOD")
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            (PhoneCatalog.PAYMENT_METHODS_SELL + listOf("JazzCash", "Credit")).distinct().forEach { method ->
                                SelectionChip(
                                    label = method,
                                    selected = uiState.sellPaymentMethod == method,
                                    onClick = { viewModel.updateSellPaymentMethod(method) },
                                    enableAnimation = uiState.animationsEnabled
                                )
                            }
                        }
                    }

                    // Custom Terms (Always visible small button + Checkbox)
                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                VerificationCheckbox(
                                    checked = uiState.sellCustomTermsEnabled,
                                    onCheckedChange = { viewModel.toggleSellCustomTermsEnabled() }
                                )
                                SellFieldLabel("CUSTOM TERMS")
                            }
                            MiniButton(
                                text = "+ Custom Terms",
                                onClick = { viewModel.toggleAddingSellCustomTerm() },
                                height = 28.dp,
                                horizontalPadding = 9.dp,
                                fontSize = 10.5.sp,
                                cornerRadius = 10.dp,
                                modifier = Modifier.testTag("sell_add_custom_term_button")
                            )
                        }

                        if (uiState.isAddingSellCustomTerm) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                GlassTextField(
                                    value = uiState.sellNewTerm,
                                    onValueChange = { viewModel.updateSellNewTermText(it) },
                                    placeholder = "",
                                    modifier = Modifier.weight(1f),
                                    testTag = "sell_new_custom_term_input"
                                )
                                MiniButton(
                                    text = "Add",
                                    onClick = { viewModel.addSellCustomTerm() },
                                    height = 44.dp
                                )
                            }
                        }

                        uiState.sellCustomTerms.forEachIndexed { idx, term ->
                            val isChecked = uiState.sellCheckedCustomTerms.contains(term)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(colors.kb)
                                    .border(1.dp, colors.kbd, RoundedCornerShape(14.dp))
                                    .clickable { viewModel.toggleSellCustomTermChecked(term) }
                                    .padding(start = 10.dp, end = 8.dp, top = 7.dp, bottom = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    VerificationCheckbox(
                                        checked = isChecked,
                                        onCheckedChange = { viewModel.toggleSellCustomTermChecked(term) }
                                    )
                                    Text(
                                        text = term,
                                        fontSize = 12.5.sp,
                                        color = colors.txt,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                SmallDeleteButton(
                                    onClick = { viewModel.removeSellCustomTerm(idx) },
                                    testTag = "sell_remove_custom_term_$idx"
                                )
                            }
                        }
                    }

                    // Additional Notes (no placeholder writing)
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        SellFieldLabel("ADDITIONAL NOTES")
                        GlassTextField(
                            value = uiState.sellNote,
                            onValueChange = { viewModel.updateSellNote(it) },
                            placeholder = "",
                            testTag = "sell_note_input"
                        )
                    }
                }
            }

            // =========================================================================
            // 4. TOTAL SALE SUMMARY CARD (Bright Cash / Home Blue Badge - No Purchase Cost / Profit Shown)
            // =========================================================================
            GlassCard(
                cornerRadius = 22.dp,
                enableTapAnimation = false,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "TOTAL SALE AMOUNT",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.14.sp,
                            color = colors.sub,
                            fontFamily = InterFontFamily
                        )
                        Text(
                            text = if (selectedStockItem != null) {
                                "${selectedStockItem.model} · ${uiState.sellPaymentMethod}"
                            } else {
                                "Select a mobile from inventory above"
                            },
                            fontSize = 11.sp,
                            color = colors.sub,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .shadow(
                                elevation = 6.dp,
                                shape = RoundedCornerShape(14.dp),
                                ambientColor = Color(0x661A5CFF),
                                spotColor = Color(0x661A5CFF)
                            )
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.linearGradient(cashHomeBlueGradient))
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "PKR ${AppViewModel.formatCompactPrice(sellingPriceLong)}",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            fontFamily = InterFontFamily
                        )
                    }
                }
            }

            // Confirm Sale Button
            PrimaryButton(
                text = "Confirm Sale & Generate Receipt",
                onClick = { viewModel.recordSale() },
                showChevron = false,
                enableAnimation = uiState.animationsEnabled,
                softPulse = false,
                gradientColors = listOf(Color(0xFFFB5F7E), Color(0xFFD92D52)),
                shadowColor = Color(0x66FB5F7E),
                modifier = Modifier.testTag("confirm_sale_button")
            )
        }
    }

    // Sale Receipt Send on WhatsApp / Cancel Modal right after selling a phone
    if (uiState.lastCreatedSaleReceipt != null) {
        val saleReceipt = uiState.lastCreatedSaleReceipt
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { viewModel.dismissLastCreatedSaleReceipt() },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.68f))
                    .padding(horizontal = 16.dp, vertical = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(if (colors.isDark) Color(0xFF141826) else Color(0xFFF6F7FB))
                        .border(1.dp, colors.bd, RoundedCornerShape(26.dp))
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SectionHeader(text = "SALE COMPLETED · SEND RECEIPT ON WHATSAPP?")
                    Text(
                        text = "${saleReceipt.fullModel} sold to ${saleReceipt.partyName}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.txt
                    )

                    // White Printable Receipt Preview Card
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White)
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = uiState.shopProfile.name.uppercase(),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF0F172A)
                        )
                        Text(
                            text = "Receipt #: ${saleReceipt.receiptNumber} · ${saleReceipt.formattedDateTime}",
                            fontSize = 11.sp,
                            color = Color(0xFF475569)
                        )
                        Text(
                            text = "Customer: ${saleReceipt.partyName}" +
                                if (saleReceipt.partyPhone.isNotBlank()) " (${saleReceipt.partyPhone})" else "",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                        Text(
                            text = "Mobile: ${saleReceipt.fullModel} (${saleReceipt.storage} / ${saleReceipt.ram})",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF0F172A)
                        )
                        Text(
                            text = "IMEI 1: ${saleReceipt.imei}" +
                                if (saleReceipt.imei2.isNotBlank()) " · IMEI 2: ${saleReceipt.imei2}" else "",
                            fontSize = 11.sp,
                            color = Color(0xFF334155),
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "Sale Price: PKR ${saleReceipt.totalAmountFormatted} (${saleReceipt.paymentMethod})",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF246BFD)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.kb)
                                .border(1.dp, colors.kbd, RoundedCornerShape(14.dp))
                                .clickable { viewModel.dismissLastCreatedSaleReceipt() }
                                .testTag("sale_receipt_cancel_whatsapp_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Cancel",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.txt
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1.4f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF25D366))
                                .clickable {
                                    shareReceiptViaWhatsApp(context, saleReceipt, uiState.shopProfile)
                                    viewModel.dismissLastCreatedSaleReceipt()
                                }
                                .testTag("sale_receipt_send_whatsapp_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Send on WhatsApp",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
    // Full Mobile & Variant Details Modal when pressing the little button/arrow
    if (detailsStockItem != null) {
        val itemToView = detailsStockItem!!
        SellMobileFullDetailsDialog(
            item = itemToView,
            isCurrentlySelected = uiState.selectedStockItemId == itemToView.id,
            onDismiss = { detailsStockItem = null },
            onSelectForSale = {
                viewModel.selectStockItemForSale(itemToView, navigateToSell = false)
                detailsStockItem = null
                isInventoryDropdownOpen = false
            },
            onDeleteClick = {
                viewModel.deleteStockItem(itemToView.id)
                detailsStockItem = null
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
private fun InventoryDropdownMobileItemCard(
    item: StockItem,
    isSelected: Boolean,
    onClick: () -> Unit,
    onDetailsClick: () -> Unit,
    onDeleteClick: () -> Unit = {}
) {
    val colors = SohailTheme.colors
    val borderColor = if (isSelected) Color(0xFF246BFD) else colors.kbd
    val bgColor = if (isSelected) Color(0xFF246BFD).copy(alpha = 0.14f) else colors.kb

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(13.dp))
            .background(bgColor)
            .border(if (isSelected) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(13.dp))
            .clickable { onClick() }
            .padding(start = 12.dp, end = 10.dp, top = 9.dp, bottom = 9.dp)
            .testTag("sell_pick_stock_${item.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = item.model,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = colors.txt,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "PKR ${AppViewModel.formatPrice(item.price)}",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = colors.ac,
                fontFamily = InterFontFamily,
                maxLines = 1
            )
            // Little button with little arrow to inspect full details of this variant
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF246BFD).copy(alpha = 0.16f))
                    .border(1.dp, Color(0xFF246BFD).copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                    .clickable { onDetailsClick() }
                    .padding(horizontal = 7.dp, vertical = 4.dp)
                    .testTag("sell_dropdown_item_details_${item.id}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = "Details",
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.ac
                )
                Canvas(modifier = Modifier.size(7.dp)) {
                    val path = Path().apply {
                        moveTo(size.width * 0.28f, size.height * 0.18f)
                        lineTo(size.width * 0.74f, size.height * 0.5f)
                        lineTo(size.width * 0.28f, size.height * 0.82f)
                    }
                    drawPath(
                        path = path,
                        color = colors.ac,
                        style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }
            SmallDeleteButton(
                onClick = onDeleteClick,
                iconOnly = true,
                testTag = "sell_delete_stock_${item.id}"
            )
        }
    }
}

@Composable
private fun SellMobileFullDetailsDialog(
    item: StockItem,
    isCurrentlySelected: Boolean,
    onDismiss: () -> Unit,
    onSelectForSale: () -> Unit,
    onDeleteClick: () -> Unit = {},
    onPhotoClick: (String) -> Unit
) {
    val colors = SohailTheme.colors
    val purchaseDateFormatted = remember(item.timestamp) {
        SimpleDateFormat("dd MMM yyyy · hh:mm a", Locale.US).format(Date(item.timestamp))
    }

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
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
                    .background(if (colors.isDark) Color(0xFF141826) else Color(0xFFEEF2FF))
            ) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 26.dp,
                    enableTapAnimation = false
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 630.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Top Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                SectionHeader(text = "FULL MOBILE & VARIANT DETAILS")
                                Text(
                                    text = item.model,
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.txt,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                                Text(
                                    text = "${item.storage} / ${item.ram} · ${item.color} · ${item.box}",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.ac,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SmallDeleteButton(
                                    onClick = onDeleteClick,
                                    testTag = "sell_modal_delete_stock_${item.id}"
                                )
                                MiniButton(
                                    text = "Close ✕",
                                    onClick = onDismiss,
                                    height = 34.dp
                                )
                            }
                        }

                        // Purchase Price & SIM Status Banner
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
                                    text = "PURCHASE PRICE",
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

                        // Variant Quick Badges Row (Storage, RAM, Color, Box)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SellVariantBadge(
                                label = "STORAGE",
                                value = item.storage,
                                modifier = Modifier.weight(1f)
                            )
                            SellVariantBadge(
                                label = "RAM",
                                value = item.ram + if (item.ramVerified) " ✓" else "",
                                modifier = Modifier.weight(1f)
                            )
                            SellVariantBadge(
                                label = "COLOR",
                                value = item.color,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // Mobile Photos Gallery (if any)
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
                                                .size(86.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .border(1.dp, colors.kbd, RoundedCornerShape(14.dp))
                                                .clickable { onPhotoClick(uri) }
                                        )
                                    }
                                }
                            }
                        }

                        // Complete Specifications & Physical Condition
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(colors.kb)
                                .border(1.dp, colors.kbd, RoundedCornerShape(16.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            SectionHeader(text = "COMPLETE MOBILE SPECIFICATIONS")
                            if (item.brand.isNotBlank()) {
                                SellDetailRow("Brand", item.brand)
                            }
                            SellDetailRow("Model", item.model)
                            SellDetailRow(
                                "Variant (Storage / RAM)",
                                "${item.storage} / ${item.ram}" + if (item.ramVerified) " (Verified ✓)" else ""
                            )
                            SellDetailRow("Color", item.color)
                            SellDetailRow("SIM / PTA Status", item.simStatus)
                            SellDetailRow("IMEI 1", item.imei.ifBlank { "N/A" })
                            if (item.imei2.isNotBlank()) {
                                SellDetailRow("IMEI 2", item.imei2)
                            }
                            SellDetailRow(
                                "Packaging / Box",
                                item.box + if (item.boxVerified) " (Verified ✓)" else ""
                            )
                            SellDetailRow(
                                "Body Condition",
                                item.bodyCondition + if (item.bodyVerified) " (Verified ✓)" else ""
                            )
                            SellDetailRow(
                                "Screen Condition",
                                item.screenCondition + if (item.screenVerified) " (Verified ✓)" else ""
                            )
                            SellDetailRow(
                                "Battery Health",
                                item.batteryHealth + if (item.batteryVerified) " (Verified ✓)" else ""
                            )
                            SellDetailRow(
                                "Accessories Included",
                                if (item.accessories.isNotEmpty()) item.accessories.joinToString(", ") else "None"
                            )
                            if (item.warrantyTerms.isNotEmpty()) {
                                SellDetailRow("Warranty Terms", item.warrantyTerms.joinToString(", "))
                            }
                            if (item.warrantyNote.isNotBlank()) {
                                SellDetailRow("Warranty Note", item.warrantyNote)
                            }
                        }

                        // Bottom Action Buttons
                        if (!isCurrentlySelected) {
                            PrimaryButton(
                                text = "Select This Mobile for Sale",
                                onClick = onSelectForSale,
                                height = 48.dp,
                                showChevron = false,
                                gradientColors = listOf(Color(0xFF246BFD), Color(0xFF0D47E6)),
                                shadowColor = Color(0x661A5CFF),
                                testTag = "sell_details_modal_select_button"
                            )
                        }

                        GlassActionButton(
                            text = if (isCurrentlySelected) "Selected for Sale ✓ · Close" else "Close",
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
private fun SellVariantBadge(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val colors = SohailTheme.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(13.dp))
            .background(colors.kb)
            .border(1.dp, colors.kbd, RoundedCornerShape(13.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = colors.sub
        )
        Text(
            text = value,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = colors.ac,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SellDetailRow(label: String, value: String) {
    val colors = SohailTheme.colors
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

@Composable
private fun SellFieldLabel(text: String) {
    val colors = SohailTheme.colors
    Text(
        text = text,
        fontSize = 9.5.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.14.sp,
        color = colors.sub,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}
