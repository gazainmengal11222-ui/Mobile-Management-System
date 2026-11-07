package com.example.ui.screens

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
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.model.ReceiptType
import com.example.model.SoldMobileItem
import com.example.ui.AppUiState
import com.example.ui.AppViewModel
import com.example.ui.components.FullScreenPhotoDialog
import com.example.ui.components.GlassActionButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassTextField
import com.example.ui.components.MiniButton
import com.example.ui.components.SectionHeader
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
    val storage: String,
    val ram: String,
    val color: String,
    val box: String,
    val imei: String,
    val imei2: String,
    val simStatus: String,
    val bodyCondition: String,
    val screenCondition: String,
    val batteryHealth: String,
    val paymentMethod: String,
    val purchasePrice: Long,
    val statusLabel: String,
    val cnicFrontUri: String? = null,
    val cnicBackUri: String? = null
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
    var viewingBuyer by remember { mutableStateOf<SoldMobileItem?>(null) }
    var viewingSeller by remember { mutableStateOf<SellerDirectoryEntry?>(null) }
    var previewPhotoUri by remember { mutableStateOf<String?>(null) }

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
                storage = item.storage,
                ram = item.ram,
                color = item.color,
                box = item.box,
                imei = item.imei,
                imei2 = item.imei2,
                simStatus = item.simStatus,
                bodyCondition = item.bodyCondition,
                screenCondition = item.screenCondition,
                batteryHealth = item.batteryHealth,
                paymentMethod = item.paymentMethod,
                purchasePrice = item.price,
                statusLabel = "In Stock",
                cnicFrontUri = item.cnicFrontUri,
                cnicBackUri = item.cnicBackUri
            )
        }
        val fromSold = uiState.soldItems.map { sold ->
            SellerDirectoryEntry(
                id = "sold_seller_${sold.id}",
                name = sold.sellerName.ifBlank { "Walk-in Seller" },
                fatherName = sold.sellerFather,
                phone = sold.sellerPhone,
                whatsapp = sold.sellerWa,
                cnic = sold.sellerCnic,
                address = sold.sellerAddress,
                model = "${sold.model} (${sold.storage})",
                storage = sold.storage,
                ram = sold.ram,
                color = sold.color,
                box = sold.box,
                imei = sold.imei,
                imei2 = sold.imei2,
                simStatus = sold.sim,
                bodyCondition = sold.bodyCondition,
                screenCondition = sold.screenCondition,
                batteryHealth = sold.batteryHealth,
                paymentMethod = sold.paymentMethod,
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
        verticalArrangement = Arrangement.spacedBy(10.dp)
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
        // 1. BUYERS SECTION (Compact Cards: Customer Name + Recorded Sale Amount)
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
                    StaggeredEntranceBox(index = idx.coerceAtMost(5), enabled = uiState.animationsEnabled) {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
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
                                        .clickable { viewingBuyer = sold }
                                        .padding(vertical = 3.dp)
                                        .testTag("buyer_customer_card_${sold.id}"),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = sold.customerName.ifBlank { "Walk-in Customer" },
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.txt,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(end = 8.dp)
                                    )
                                    Text(
                                        text = "PKR ${AppViewModel.formatPrice(sold.salePrice)}",
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF10B981),
                                        fontFamily = InterFontFamily,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }

                                SmallDeleteButton(
                                    onClick = { viewModel.deleteSoldItem(sold.id) },
                                    testTag = "delete_buyer_customer_${sold.id}"
                                )
                            }
                        }
                    }
                }
            }
        }

        // =========================================================================
        // 2. SELLERS SECTION (Compact Cards: Seller Name + Recorded Purchase Amount)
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
                        modifier = Modifier.fillMaxWidth(),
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
                                    .clickable { viewingSeller = seller }
                                    .padding(vertical = 3.dp)
                                    .testTag("seller_customer_card_${seller.id}"),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = seller.name.ifBlank { "Walk-in Seller" },
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.txt,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 8.dp)
                                )
                                Text(
                                    text = "PKR ${AppViewModel.formatPrice(seller.purchasePrice)}",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = colors.ac,
                                    fontFamily = InterFontFamily,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }

                            SmallDeleteButton(
                                onClick = { viewModel.deleteSellerEntry(seller.id) },
                                testTag = "delete_seller_customer_${seller.id}"
                            )
                        }
                    }
                }
            }
        }
    }

    // Complete Buyer Customer Profile & Details Dialog
    viewingBuyer?.let { sold ->
        val buyerNameClean = sold.customerName.ifBlank { "Walk-in Customer" }.trim()
        val matchingReceipt = uiState.allReceipts.firstOrNull {
            it.type == ReceiptType.SALE && (it.imei == sold.imei || it.partyName.equals(buyerNameClean, ignoreCase = true))
        }
        val matchingPersonLedger = uiState.personPayments.firstOrNull {
            it.name.equals(buyerNameClean, ignoreCase = true) ||
                (sold.customerPhone.isNotBlank() && it.whatsappNumber == sold.customerPhone)
        }
        val allCustomerSales = uiState.soldItems.filter {
            it.customerName.equals(buyerNameClean, ignoreCase = true) ||
                (sold.customerPhone.isNotBlank() && it.customerPhone == sold.customerPhone)
        }

        Dialog(
            onDismissRequest = { viewingBuyer = null },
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
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    SectionHeader(text = "BUYER CUSTOMER PROFILE")
                                    Text(
                                        text = buyerNameClean,
                                        fontSize = 18.sp,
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
                                        onClick = {
                                            val targetId = sold.id
                                            viewingBuyer = null
                                            viewModel.deleteSoldItem(targetId)
                                        },
                                        testTag = "modal_delete_buyer_${sold.id}"
                                    )
                                    MiniButton(
                                        text = "Close",
                                        onClick = { viewingBuyer = null },
                                        height = 34.dp
                                    )
                                }
                            }

                            // Recorded Amount Banner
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
                                        text = "RECORDED SALE AMOUNT",
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.sub
                                    )
                                    Text(
                                        text = "PKR ${AppViewModel.formatPrice(sold.salePrice)}",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF10B981),
                                        fontFamily = InterFontFamily
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "ROLE · STATUS",
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.sub
                                    )
                                    Text(
                                        text = "BUYER · ${matchingReceipt?.paymentStatus ?: "PAID"}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF10B981)
                                    )
                                }
                            }

                            // Contact & Identity Details
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(colors.kb)
                                    .border(1.dp, colors.kbd, RoundedCornerShape(16.dp))
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SectionHeader(text = "CUSTOMER CONTACT & IDENTITY")
                                CustomerDetailRow("Customer Name", buyerNameClean)
                                CustomerDetailRow("Phone Number", sold.customerPhone.ifBlank { "N/A" })
                                CustomerDetailRow("CNIC", sold.customerCnic.ifBlank { "N/A" })
                                CustomerDetailRow("Address", sold.customerAddress.ifBlank { "N/A" })
                            }

                            // Purchased Mobile & Transaction Record
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(colors.kb)
                                    .border(1.dp, colors.kbd, RoundedCornerShape(16.dp))
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SectionHeader(text = "SALE RECORD & MOBILE DETAILS")
                                CustomerDetailRow("Mobile Model", "${sold.model} (${sold.storage} / ${sold.ram})")
                                CustomerDetailRow("Color & Box", "${sold.color} · ${sold.box}")
                                CustomerDetailRow("IMEI 1", sold.imei.ifBlank { "N/A" })
                                if (sold.imei2.isNotBlank()) {
                                    CustomerDetailRow("IMEI 2", sold.imei2)
                                }
                                CustomerDetailRow("Network / SIM Status", sold.sim)
                                CustomerDetailRow("Condition", "Body ${sold.bodyCondition} · Screen ${sold.screenCondition} · Battery ${sold.batteryHealth}")
                                CustomerDetailRow("Sale Price", "PKR ${AppViewModel.formatPrice(sold.salePrice)}")
                                CustomerDetailRow("Purchase Cost", "PKR ${AppViewModel.formatPrice(sold.purchasePrice)}")
                                CustomerDetailRow("Net Profit", "PKR ${AppViewModel.formatPrice(sold.profit)}")
                                CustomerDetailRow("Payment Method", sold.paymentMethod)
                                if (sold.saleDateFormatted.isNotBlank()) {
                                    CustomerDetailRow("Sale Date", sold.saleDateFormatted)
                                }
                            }

                            // Payment History & Balances
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(colors.kb)
                                    .border(1.dp, colors.kbd, RoundedCornerShape(16.dp))
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SectionHeader(text = "PAYMENT HISTORY & OUTSTANDING BALANCES")
                                if (matchingReceipt != null) {
                                    CustomerDetailRow("Receipt No", matchingReceipt.receiptNumber)
                                    CustomerDetailRow("Payment Status", matchingReceipt.paymentStatus)
                                    CustomerDetailRow("Amount Paid", "PKR ${matchingReceipt.amountPaidFormatted}")
                                    CustomerDetailRow("Remaining Balance", "PKR ${matchingReceipt.remainingBalanceFormatted}")
                                } else {
                                    CustomerDetailRow("Payment Status", "Paid (${sold.paymentMethod})")
                                    CustomerDetailRow("Amount Paid", "PKR ${AppViewModel.formatPrice(sold.amountPaid)}")
                                    CustomerDetailRow("Remaining Balance", "PKR ${AppViewModel.formatPrice(sold.remainingBalance)}")
                                }
                                if (matchingPersonLedger != null) {
                                    CustomerDetailRow(
                                        "Ledger Outstanding Balance",
                                        "PKR ${AppViewModel.formatPrice(matchingPersonLedger.outstandingAmount)} (${if (matchingPersonLedger.amountToReceive > 0L) "Receivable" else "Payable"})"
                                    )
                                }
                                CustomerDetailRow(
                                    "Total Deals with Customer",
                                    "${allCustomerSales.size} sale(s) · PKR ${AppViewModel.formatPrice(allCustomerSales.sumOf { it.salePrice })}"
                                )
                            }

                            GlassActionButton(
                                text = "Close",
                                onClick = { viewingBuyer = null },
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

    // Complete Seller Customer Profile & Details Dialog
    viewingSeller?.let { seller ->
        val sellerNameClean = seller.name.ifBlank { "Walk-in Seller" }.trim()
        val matchingReceipt = uiState.allReceipts.firstOrNull {
            it.type == ReceiptType.PURCHASE && (it.imei == seller.imei || it.partyName.equals(sellerNameClean, ignoreCase = true))
        }
        val matchingPersonLedger = uiState.personPayments.firstOrNull {
            it.name.equals(sellerNameClean, ignoreCase = true) ||
                (seller.phone.isNotBlank() && it.whatsappNumber == seller.phone)
        }
        val allSellerDeals = sellerEntries.filter {
            it.name.equals(sellerNameClean, ignoreCase = true) ||
                (seller.phone.isNotBlank() && it.phone == seller.phone)
        }

        Dialog(
            onDismissRequest = { viewingSeller = null },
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
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    SectionHeader(text = "SELLER / SUPPLIER PROFILE")
                                    Text(
                                        text = sellerNameClean,
                                        fontSize = 18.sp,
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
                                        onClick = {
                                            val targetId = seller.id
                                            viewingSeller = null
                                            viewModel.deleteSellerEntry(targetId)
                                        },
                                        testTag = "modal_delete_seller_${seller.id}"
                                    )
                                    MiniButton(
                                        text = "Close",
                                        onClick = { viewingSeller = null },
                                        height = 34.dp
                                    )
                                }
                            }

                            // Recorded Amount Banner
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
                                        text = "RECORDED PURCHASE AMOUNT",
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.sub
                                    )
                                    Text(
                                        text = "PKR ${AppViewModel.formatPrice(seller.purchasePrice)}",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = colors.ac,
                                        fontFamily = InterFontFamily
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "ROLE · DEVICE STATUS",
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.sub
                                    )
                                    Text(
                                        text = "SELLER · ${seller.statusLabel}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (seller.statusLabel == "In Stock") Color(0xFF10B981) else colors.txt
                                    )
                                }
                            }

                            // Contact & Identity Details
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(colors.kb)
                                    .border(1.dp, colors.kbd, RoundedCornerShape(16.dp))
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SectionHeader(text = "SELLER CONTACT & IDENTITY")
                                CustomerDetailRow("Seller Name", sellerNameClean)
                                if (seller.fatherName.isNotBlank()) {
                                    CustomerDetailRow("Father's Name", seller.fatherName)
                                }
                                CustomerDetailRow("Phone Number", seller.phone.ifBlank { "N/A" })
                                if (seller.whatsapp.isNotBlank()) {
                                    CustomerDetailRow("WhatsApp", seller.whatsapp)
                                }
                                CustomerDetailRow("CNIC", seller.cnic.ifBlank { "N/A" })
                                CustomerDetailRow("Address", seller.address.ifBlank { "N/A" })

                                if (!seller.cnicFrontUri.isNullOrBlank() || !seller.cnicBackUri.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    SectionHeader(text = "SELLER CNIC PHOTOS")
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        if (!seller.cnicFrontUri.isNullOrBlank()) {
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
                                                    model = seller.cnicFrontUri,
                                                    contentDescription = "Seller CNIC Front",
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(80.dp)
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .border(1.dp, colors.kbd, RoundedCornerShape(12.dp))
                                                        .clickable { previewPhotoUri = seller.cnicFrontUri }
                                                )
                                            }
                                        }
                                        if (!seller.cnicBackUri.isNullOrBlank()) {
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
                                                    model = seller.cnicBackUri,
                                                    contentDescription = "Seller CNIC Back",
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(80.dp)
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .border(1.dp, colors.kbd, RoundedCornerShape(12.dp))
                                                        .clickable { previewPhotoUri = seller.cnicBackUri }
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Purchased Mobile & Transaction Record
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(colors.kb)
                                    .border(1.dp, colors.kbd, RoundedCornerShape(16.dp))
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SectionHeader(text = "PURCHASE RECORD & MOBILE DETAILS")
                                CustomerDetailRow("Mobile Model", seller.model)
                                CustomerDetailRow("RAM & Color", "${seller.ram} · ${seller.color} · ${seller.box}")
                                CustomerDetailRow("IMEI 1", seller.imei.ifBlank { "N/A" })
                                if (seller.imei2.isNotBlank()) {
                                    CustomerDetailRow("IMEI 2", seller.imei2)
                                }
                                CustomerDetailRow("Network / SIM Status", seller.simStatus)
                                CustomerDetailRow("Condition", "Body ${seller.bodyCondition} · Screen ${seller.screenCondition} · Battery ${seller.batteryHealth}")
                                CustomerDetailRow("Purchase Price", "PKR ${AppViewModel.formatPrice(seller.purchasePrice)}")
                                CustomerDetailRow("Payment Method", seller.paymentMethod)
                            }

                            // Payment History & Balances
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(colors.kb)
                                    .border(1.dp, colors.kbd, RoundedCornerShape(16.dp))
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SectionHeader(text = "PAYMENT HISTORY & OUTSTANDING BALANCES")
                                if (matchingReceipt != null) {
                                    CustomerDetailRow("Receipt No", matchingReceipt.receiptNumber)
                                    CustomerDetailRow("Payment Status", matchingReceipt.paymentStatus)
                                    CustomerDetailRow("Amount Paid", "PKR ${matchingReceipt.amountPaidFormatted}")
                                    CustomerDetailRow("Remaining Balance", "PKR ${matchingReceipt.remainingBalanceFormatted}")
                                } else {
                                    CustomerDetailRow("Payment Status", "Paid (${seller.paymentMethod})")
                                    CustomerDetailRow("Amount Paid", "PKR ${AppViewModel.formatPrice(seller.purchasePrice)}")
                                    CustomerDetailRow("Remaining Balance", "PKR 0")
                                }
                                if (matchingPersonLedger != null) {
                                    CustomerDetailRow(
                                        "Ledger Outstanding Balance",
                                        "PKR ${AppViewModel.formatPrice(matchingPersonLedger.outstandingAmount)} (${if (matchingPersonLedger.amountToReceive > 0L) "Receivable" else "Payable"})"
                                    )
                                }
                                CustomerDetailRow(
                                    "Total Deals with Seller",
                                    "${allSellerDeals.size} purchase(s) · PKR ${AppViewModel.formatPrice(allSellerDeals.sumOf { it.purchasePrice })}"
                                )
                            }

                            GlassActionButton(
                                text = "Close",
                                onClick = { viewingSeller = null },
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

    if (previewPhotoUri != null) {
        FullScreenPhotoDialog(
            photoUri = previewPhotoUri!!,
            onDismiss = { previewPhotoUri = null }
        )
    }
}

@Composable
private fun CustomerDetailRow(label: String, value: String) {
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
