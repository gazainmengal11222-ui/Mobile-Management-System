package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.ui.AppUiState
import com.example.ui.AppViewModel
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassTextField
import com.example.ui.components.SectionHeader
import com.example.ui.components.SelectionChip
import com.example.ui.components.SlidingFilterChipRow
import com.example.ui.components.SmallDeleteButton
import com.example.ui.components.StaggeredEntranceBox
import com.example.ui.components.SwitchCircleButton
import com.example.ui.components.rememberAnimatedInt
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LocalAppColors

private data class SellerDirectoryEntry(
    val id: String,
    val name: String,
    val fatherName: String,
    val phone: String,
    val whatsapp: String,
    val cnic: String,
    val address: String,
    val model: String,
    val imei: String,
    val purchasePrice: Long,
    val statusLabel: String
)

@Composable
fun CustomersScreen(
    uiState: AppUiState,
    viewModel: AppViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    var searchCustomerQuery by remember { mutableStateOf("") }
    var selectedSectionFilter by remember { mutableStateOf("All") } // "All", "Buyers", "Sellers"

    // Buyers come automatically from soldItems
    val buyerEntries = remember(uiState.soldItems, searchCustomerQuery) {
        val q = searchCustomerQuery.trim().lowercase()
        uiState.soldItems.filter { sold ->
            q.isEmpty() ||
                sold.customerName.lowercase().contains(q) ||
                sold.customerPhone.lowercase().contains(q) ||
                sold.customerCnic.lowercase().contains(q) ||
                sold.customerAddress.lowercase().contains(q) ||
                sold.model.lowercase().contains(q) ||
                sold.imei.lowercase().contains(q)
        }
    }

    // Sellers come automatically from stockItems (in stock) and soldItems (originally bought from seller)
    val sellerEntries = remember(uiState.stockItems, uiState.soldItems, searchCustomerQuery) {
        val q = searchCustomerQuery.trim().lowercase()
        val fromStock = uiState.stockItems.map { item ->
            SellerDirectoryEntry(
                id = "stock_${item.id}",
                name = item.sellerName.ifBlank { "Walk-in Seller" },
                fatherName = item.sellerFather,
                phone = item.sellerPhone,
                whatsapp = item.sellerWa,
                cnic = item.sellerCnic,
                address = item.sellerAddress,
                model = "${item.model} (${item.storage})",
                imei = item.imei,
                purchasePrice = item.price,
                statusLabel = "In Stock"
            )
        }
        val fromSold = uiState.soldItems.map { sold ->
            SellerDirectoryEntry(
                id = "sold_seller_${sold.id}",
                name = sold.sellerName.ifBlank { "Walk-in Seller" },
                fatherName = sold.sellerFather,
                phone = sold.sellerPhone,
                whatsapp = "",
                cnic = sold.sellerCnic,
                address = sold.sellerAddress,
                model = "${sold.model} (${sold.storage})",
                imei = sold.imei,
                purchasePrice = sold.purchasePrice,
                statusLabel = "Sold"
            )
        }
        (fromStock + fromSold).filter { s ->
            q.isEmpty() ||
                s.name.lowercase().contains(q) ||
                s.fatherName.lowercase().contains(q) ||
                s.phone.lowercase().contains(q) ||
                s.cnic.lowercase().contains(q) ||
                s.address.lowercase().contains(q) ||
                s.model.lowercase().contains(q) ||
                s.imei.lowercase().contains(q)
        }
    }

    val totalBuyerDeals = uiState.soldItems.size
    val totalSellerDeals = uiState.stockItems.size + uiState.soldItems.size

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 46.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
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
                testTag = "customers_back_button"
            )

            Column {
                Text(
                    text = "Customers",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.txt,
                    lineHeight = 24.sp
                )
                Text(
                    text = "Buyers (Sold Phones) & Sellers (Purchased Phones)",
                    fontSize = 11.sp,
                    color = colors.sub,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }

        // Search Input
        GlassTextField(
            value = searchCustomerQuery,
            onValueChange = { searchCustomerQuery = it },
            placeholder = "Search buyers or sellers by name, phone, CNIC, or IMEI...",
            testTag = "search_customers_input"
        )

        // Section Filter Chips (All | Buyers | Sellers) with Sliding Pill Indicator
        val animBuyerCount = rememberAnimatedInt(totalBuyerDeals, enabled = uiState.animationsEnabled)
        val animSellerCount = rememberAnimatedInt(totalSellerDeals, enabled = uiState.animationsEnabled)

        SlidingFilterChipRow(
            options = listOf("All", "Buyers", "Sellers"),
            selectedOption = selectedSectionFilter,
            onOptionSelected = { selectedSectionFilter = it },
            labelProvider = { key ->
                when (key) {
                    "Buyers" -> "Buyers ($totalBuyerDeals)"
                    "Sellers" -> "Sellers ($totalSellerDeals)"
                    else -> "All (${totalBuyerDeals + totalSellerDeals})"
                }
            },
            testTagProvider = { key -> "customers_filter_${key.lowercase()}" },
            showCheckmark = false,
            enableAnimation = uiState.animationsEnabled
        )

        // Summary 2-column Card (BUYERS | SELLERS)
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 24.dp,
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 14.dp)
                ) {
                    SectionHeader(text = "BUYERS (SOLD TO)")
                    Text(
                        text = "$animBuyerCount Buyers",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF10B981),
                        fontFamily = InterFontFamily,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Text(
                        text = "PKR ${AppViewModel.formatCompactPrice(uiState.soldItems.sumOf { it.salePrice })} total sales",
                        fontSize = 10.5.sp,
                        color = colors.sub
                    )
                }

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(48.dp)
                        .background(colors.bd)
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 14.dp)
                ) {
                    SectionHeader(text = "SELLERS (BOUGHT FROM)")
                    Text(
                        text = "$animSellerCount Sellers",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.ac,
                        fontFamily = InterFontFamily,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    val totalPurchasedValue = uiState.stockItems.sumOf { it.price } + uiState.soldItems.sumOf { it.purchasePrice }
                    Text(
                        text = "PKR ${AppViewModel.formatCompactPrice(totalPurchasedValue)} total bought",
                        fontSize = 10.5.sp,
                        color = colors.sub
                    )
                }
            }
        }

        // =========================================================================
        // 1. BUYERS SECTION (When a phone is sold, buyer's name & details appear here)
        // =========================================================================
        if (selectedSectionFilter == "All" || selectedSectionFilter == "Buyers") {
            SectionHeader(text = "BUYERS · SOLD MOBILE CUSTOMERS (${buyerEntries.size})")

            if (buyerEntries.isEmpty()) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 22.dp,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 22.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No buyer records yet",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.txt,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "When you sell any phone in the Sell section, the buyer's name and full details automatically appear here.",
                            fontSize = 11.sp,
                            color = colors.sub,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                buyerEntries.forEachIndexed { idx, sold ->
                    var isBuyerExpanded by remember(sold.id) { mutableStateOf(false) }
                    val chevronRotation by animateFloatAsState(
                        targetValue = if (isBuyerExpanded) 180f else 0f,
                        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMedium),
                        label = "buyerChevron"
                    )
                    StaggeredEntranceBox(index = idx.coerceAtMost(5), enabled = uiState.animationsEnabled) {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("buyer_customer_card_${sold.id}"),
                        cornerRadius = 22.dp,
                        onClick = { isBuyerExpanded = !isBuyerExpanded },
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF10B981).copy(alpha = 0.16f))
                                            .border(1.dp, Color(0xFF10B981).copy(alpha = 0.5f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = sold.customerName.take(2).uppercase(),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF10B981)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = sold.customerName,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = colors.txt
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(Color(0xFF10B981).copy(alpha = 0.16f))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = "BUYER",
                                                    fontSize = 8.5.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = Color(0xFF10B981)
                                                )
                                            }
                                        }
                                        if (sold.customerPhone.isNotBlank()) {
                                            Text(
                                                text = "Phone: ${sold.customerPhone}",
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = colors.ac
                                            )
                                        }
                                    }
                                }

                                Column(
                                    horizontalAlignment = Alignment.End,
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Text(
                                            text = "PKR ${AppViewModel.formatPrice(sold.salePrice)}",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFF10B981),
                                            fontFamily = InterFontFamily
                                        )
                                        Canvas(
                                            modifier = Modifier
                                                .size(11.dp)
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
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = sold.saleDateFormatted.ifBlank { "Sold" },
                                            fontSize = 10.sp,
                                            color = colors.sub
                                        )
                                        SmallDeleteButton(
                                            onClick = { viewModel.deleteSoldItem(sold.id) },
                                            testTag = "delete_buyer_customer_${sold.id}"
                                        )
                                    }
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(colors.kb)
                                    .border(1.dp, colors.kbd, RoundedCornerShape(14.dp))
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Bought Mobile: ${sold.model} (${sold.storage} / ${sold.ram})",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.txt
                                )
                                Text(
                                    text = "IMEI: ${sold.imei}" + if (sold.imei2.isNotBlank()) " · ${sold.imei2}" else "",
                                    fontSize = 10.5.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = colors.ac
                                )
                                if (sold.customerCnic.isNotBlank()) {
                                    Text(
                                        text = "Buyer CNIC: ${sold.customerCnic}",
                                        fontSize = 10.5.sp,
                                        color = colors.sub
                                    )
                                }
                                if (sold.customerAddress.isNotBlank()) {
                                    Text(
                                        text = "Address: ${sold.customerAddress}",
                                        fontSize = 10.5.sp,
                                        color = colors.sub
                                    )
                                }
                            }

                            // Smooth Spring Expandable Payment & Hardware Ledger Details
                            AnimatedVisibility(
                                visible = isBuyerExpanded,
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
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    SectionHeader(text = "PAYMENT & DEVICE HISTORY")
                                    Text(
                                        text = "Payment Method: ${sold.paymentMethod} · Profit: PKR ${AppViewModel.formatPrice(sold.profit)}",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF10B981)
                                    )
                                    Text(
                                        text = "Battery: ${sold.batteryHealth} · Body: ${sold.bodyCondition} · SIM: ${sold.sim}",
                                        fontSize = 10.5.sp,
                                        color = colors.sub
                                    )
                                }
                            }
                        }
                    }
                    }
                }
            }
        }

        // =========================================================================
        // 2. SELLERS SECTION (People from whom phones were bought)
        // =========================================================================
        if (selectedSectionFilter == "All" || selectedSectionFilter == "Sellers") {
            SectionHeader(text = "SELLERS · PURCHASED MOBILE SUPPLIERS (${sellerEntries.size})")

            if (sellerEntries.isEmpty()) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 22.dp,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 22.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No seller records yet",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.txt,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "When you buy a phone in the Buy section, the seller's details automatically appear here.",
                            fontSize = 11.sp,
                            color = colors.sub,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                sellerEntries.forEach { seller ->
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("seller_customer_card_${seller.id}"),
                        cornerRadius = 22.dp,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(colors.ac.copy(alpha = 0.16f))
                                            .border(1.dp, colors.ac.copy(alpha = 0.5f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = seller.name.take(2).uppercase(),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.ac
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = seller.name,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = colors.txt
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(colors.ac.copy(alpha = 0.16f))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = "SELLER",
                                                    fontSize = 8.5.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = colors.ac
                                                )
                                            }
                                        }
                                        if (seller.fatherName.isNotBlank()) {
                                            Text(
                                                text = "S/O: ${seller.fatherName}",
                                                fontSize = 11.sp,
                                                color = colors.sub
                                            )
                                        }
                                        if (seller.phone.isNotBlank()) {
                                            Text(
                                                text = "Phone: ${seller.phone}",
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = colors.ac
                                            )
                                        }
                                    }
                                }

                                Column(
                                    horizontalAlignment = Alignment.End,
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = "PKR ${AppViewModel.formatPrice(seller.purchasePrice)}",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = colors.txt,
                                        fontFamily = InterFontFamily
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = seller.statusLabel,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (seller.statusLabel == "In Stock") Color(0xFF10B981) else colors.sub
                                        )
                                        SmallDeleteButton(
                                            onClick = { viewModel.deleteSellerEntry(seller.id) },
                                            testTag = "delete_seller_customer_${seller.id}"
                                        )
                                    }
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(colors.kb)
                                    .border(1.dp, colors.kbd, RoundedCornerShape(14.dp))
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Sold Mobile to Shop: ${seller.model}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.txt
                                )
                                Text(
                                    text = "IMEI: ${seller.imei}",
                                    fontSize = 10.5.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = colors.ac
                                )
                                if (seller.cnic.isNotBlank()) {
                                    Text(
                                        text = "Seller CNIC: ${seller.cnic}",
                                        fontSize = 10.5.sp,
                                        color = colors.sub
                                    )
                                }
                                if (seller.address.isNotBlank()) {
                                    Text(
                                        text = "Address: ${seller.address}",
                                        fontSize = 10.5.sp,
                                        color = colors.sub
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
