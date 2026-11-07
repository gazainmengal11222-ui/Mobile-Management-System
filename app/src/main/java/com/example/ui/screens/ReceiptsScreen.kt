package com.example.ui.screens

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Color as AndroidColor
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.provider.MediaStore
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.AppScreen
import com.example.model.ReceiptRecord
import com.example.model.ReceiptType
import com.example.model.ShopProfile
import com.example.ui.AppUiState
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
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassTextField
import com.example.ui.components.PrimaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.SelectionChip
import com.example.ui.components.SlidingFilterChipRow
import com.example.ui.components.SmallDeleteButton
import com.example.ui.components.StaggeredEntranceBox
import com.example.ui.components.SwitchCircleButton
import com.example.ui.components.rememberAnimatedInt
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LocalAppColors
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReceiptsScreen(
    uiState: AppUiState,
    viewModel: AppViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val allReceipts = uiState.allReceipts

    var selectedReceipt by remember { mutableStateOf<ReceiptRecord?>(null) }
    var customFilterMillis by remember { mutableStateOf<Long?>(null) }
    var showCustomDatePicker by remember { mutableStateOf(false) }

    val now = System.currentTimeMillis()
    val startOfToday = remember(now) {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    val startOfMonth = remember(now) {
        Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    val totalReceiptsCount = allReceipts.size
    val totalSalesReceiptsCount = allReceipts.count { it.type == ReceiptType.SALE }
    val totalPurchaseReceiptsCount = allReceipts.count { it.type == ReceiptType.PURCHASE }
    val todayReceiptsCount = allReceipts.count { it.timestamp >= startOfToday }

    // Filtered Receipts
    val filteredReceipts = remember(
        allReceipts,
        uiState.receiptSearchQuery,
        uiState.receiptTypeFilter,
        uiState.receiptDateFilter,
        uiState.receiptStatusFilter,
        customFilterMillis
    ) {
        val q = uiState.receiptSearchQuery.trim().lowercase()
        allReceipts.filter { r ->
            val matchesType = when (uiState.receiptTypeFilter) {
                "Sales" -> r.type == ReceiptType.SALE
                "Purchase" -> r.type == ReceiptType.PURCHASE
                else -> true
            }
            val matchesStatus = when (uiState.receiptStatusFilter) {
                "Paid" -> r.paymentStatus.equals("Paid", ignoreCase = true)
                "Partial" -> r.paymentStatus.equals("Partial", ignoreCase = true)
                "Unpaid" -> r.paymentStatus.equals("Unpaid", ignoreCase = true)
                else -> true
            }
            val matchesDate = when (uiState.receiptDateFilter) {
                "Today" -> r.timestamp >= startOfToday
                "Last 7 Days" -> r.timestamp >= (now - 7L * 24 * 60 * 60 * 1000)
                "This Month" -> r.timestamp >= startOfMonth
                "Custom Date" -> {
                    val sel = customFilterMillis
                    if (sel == null) true
                    else {
                        val calSel = Calendar.getInstance().apply { timeInMillis = sel }
                        val calRec = Calendar.getInstance().apply { timeInMillis = r.timestamp }
                        calSel.get(Calendar.YEAR) == calRec.get(Calendar.YEAR) &&
                                calSel.get(Calendar.DAY_OF_YEAR) == calRec.get(Calendar.DAY_OF_YEAR)
                    }
                }
                else -> true
            }
            val matchesQuery = q.isEmpty() ||
                    r.receiptNumber.lowercase().contains(q) ||
                    r.partyName.lowercase().contains(q) ||
                    r.fullModel.lowercase().contains(q) ||
                    r.brand.lowercase().contains(q) ||
                    r.modelName.lowercase().contains(q) ||
                    r.imei.lowercase().contains(q) ||
                    r.imei2.lowercase().contains(q) ||
                    r.partyPhone.lowercase().contains(q)

            matchesType && matchesStatus && matchesDate && matchesQuery
        }
    }

    if (showCustomDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = customFilterMillis ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showCustomDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        customFilterMillis = pickerState.selectedDateMillis
                        viewModel.updateReceiptDateFilter("Custom Date")
                        showCustomDatePicker = false
                    }
                ) {
                    Text("Apply", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    selectedReceipt?.let { activeReceipt ->
        // Keep activeReceipt synced with latest state if payment was updated
        val latestReceipt = allReceipts.find { it.id == activeReceipt.id } ?: activeReceipt
        ReceiptDetailModal(
            receipt = latestReceipt,
            shopProfile = uiState.shopProfile,
            onDismiss = { selectedReceipt = null },
            onUpdatePayment = { newPaid, newMethod ->
                viewModel.updateReceiptPayment(latestReceipt.id, newPaid, newMethod)
            },
            onDeleteReceipt = {
                viewModel.deleteReceipt(latestReceipt.id)
                selectedReceipt = null
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 46.dp, bottom = 128.dp),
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
                    testTag = "receipts_back_button"
                )

                Column {
                    Text(
                        text = "Receipts",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.txt,
                        lineHeight = 24.sp
                    )
                    Text(
                        text = "Purchase & sales invoices · Auto-generated",
                        fontSize = 11.sp,
                        color = colors.sub,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            // Quick Actions to create a Purchase or Sale
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.ac.copy(alpha = 0.14f))
                        .clickable { viewModel.navigate(AppScreen.SELL) }
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                        .testTag("receipts_quick_sell_btn")
                ) {
                    Text(
                        text = "+ Sale",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.ac
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF10B981).copy(alpha = 0.14f))
                        .clickable { viewModel.navigate(AppScreen.BUY) }
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                        .testTag("receipts_quick_buy_btn")
                ) {
                    Text(
                        text = "+ Buy",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF10B981)
                    )
                }
            }
        }

        // A. Receipts Dashboard KPI Cards (4 metrics: Total, Sales, Purchase, Today's) with Rolling Counters
        val animTotalReceipts = rememberAnimatedInt(totalReceiptsCount, enabled = uiState.animationsEnabled)
        val animTodayReceipts = rememberAnimatedInt(todayReceiptsCount, enabled = uiState.animationsEnabled)
        val animSalesReceipts = rememberAnimatedInt(totalSalesReceiptsCount, enabled = uiState.animationsEnabled)
        val animPurchaseReceipts = rememberAnimatedInt(totalPurchaseReceiptsCount, enabled = uiState.animationsEnabled)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ReceiptMetricCard(
                title = "TOTAL RECEIPTS",
                value = animTotalReceipts.toString(),
                subtitle = "All transactions",
                accentColor = colors.ac,
                modifier = Modifier.weight(1f)
            )
            ReceiptMetricCard(
                title = "TODAY'S RECEIPTS",
                value = animTodayReceipts.toString(),
                subtitle = "Generated today",
                accentColor = Color(0xFF8B5CF6),
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ReceiptMetricCard(
                title = "SALES RECEIPTS",
                value = animSalesReceipts.toString(),
                subtitle = "PKR ${AppViewModel.formatCompactPrice(allReceipts.filter { it.type == ReceiptType.SALE }.sumOf { it.totalAmount })}",
                accentColor = Color(0xFF10B981),
                modifier = Modifier.weight(1f)
            )
            ReceiptMetricCard(
                title = "PURCHASE RECEIPTS",
                value = animPurchaseReceipts.toString(),
                subtitle = "PKR ${AppViewModel.formatCompactPrice(allReceipts.filter { it.type == ReceiptType.PURCHASE }.sumOf { it.totalAmount })}",
                accentColor = Color(0xFFF59E0B),
                modifier = Modifier.weight(1f)
            )
        }

        // Search & Filter Card
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 24.dp,
            contentPadding = PaddingValues(14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(text = "SEARCH & FILTER RECEIPTS")

                GlassTextField(
                    value = uiState.receiptSearchQuery,
                    onValueChange = viewModel::updateReceiptSearchQuery,
                    placeholder = "Search by Receipt #, Name, Phone Model, or IMEI...",
                    testTag = "receipts_search_input"
                )

                // Receipt Type Filter (All / Sales / Purchase) with Sliding Pill Indicator
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        text = "RECEIPT TYPE",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.sub,
                        letterSpacing = 0.6.sp
                    )
                    SlidingFilterChipRow(
                        options = listOf("All", "Sales", "Purchase"),
                        selectedOption = uiState.receiptTypeFilter,
                        onOptionSelected = viewModel::updateReceiptTypeFilter,
                        testTagProvider = { typeOpt -> "receipt_type_filter_${typeOpt.lowercase()}" },
                        showCheckmark = false,
                        enableAnimation = uiState.animationsEnabled
                    )
                }

                // Date Filter with Sliding Pill Indicator
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "DATE FILTER",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.sub,
                            letterSpacing = 0.6.sp
                        )
                        if (uiState.receiptDateFilter == "Custom Date" && customFilterMillis != null) {
                            val fmt = SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date(customFilterMillis!!))
                            Text(
                                text = fmt,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.ac
                            )
                        }
                    }
                    SlidingFilterChipRow(
                        options = listOf("All Time", "Today", "Last 7 Days", "This Month", "Custom Date"),
                        selectedOption = uiState.receiptDateFilter,
                        onOptionSelected = { dateOpt ->
                            if (dateOpt == "Custom Date") {
                                showCustomDatePicker = true
                            } else {
                                viewModel.updateReceiptDateFilter(dateOpt)
                            }
                        },
                        testTagProvider = { dateOpt ->
                            "receipt_date_filter_${dateOpt.lowercase().replace(" ", "_")}"
                        },
                        showCheckmark = false,
                        enableAnimation = uiState.animationsEnabled
                    )
                }

                // Payment Status Filter with Sliding Pill Indicator
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        text = "PAYMENT STATUS",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.sub,
                        letterSpacing = 0.6.sp
                    )
                    SlidingFilterChipRow(
                        options = listOf("All", "Paid", "Partial", "Unpaid"),
                        selectedOption = uiState.receiptStatusFilter,
                        onOptionSelected = viewModel::updateReceiptStatusFilter,
                        testTagProvider = { statusOpt -> "receipt_status_filter_${statusOpt.lowercase()}" },
                        showCheckmark = false,
                        enableAnimation = uiState.animationsEnabled
                    )
                }
            }
        }

        // Recent Receipts List Section Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionHeader(text = "RECENT RECEIPTS (${filteredReceipts.size})")
            if (uiState.receiptSearchQuery.isNotEmpty() ||
                uiState.receiptTypeFilter != "All" ||
                uiState.receiptDateFilter != "All Time" ||
                uiState.receiptStatusFilter != "All"
            ) {
                Text(
                    text = "Reset filters",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.ac,
                    modifier = Modifier.clickable {
                        viewModel.updateReceiptSearchQuery("")
                        viewModel.updateReceiptTypeFilter("All")
                        viewModel.updateReceiptDateFilter("All Time")
                        viewModel.updateReceiptStatusFilter("All")
                    }
                )
            }
        }

        if (filteredReceipts.isEmpty()) {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 32.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (allReceipts.isEmpty()) "No receipts generated yet" else "No matching receipts found",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.txt,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = if (allReceipts.isEmpty()) {
                            "Every completed mobile purchase or sale automatically generates an official Sohail Mobile Zone receipt here."
                        } else {
                            "Try adjusting your search query, date filter, or receipt type filter."
                        },
                        fontSize = 11.5.sp,
                        color = colors.sub,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            filteredReceipts.forEachIndexed { idx, receipt ->
                StaggeredEntranceBox(index = idx.coerceAtMost(6), enabled = uiState.animationsEnabled) {
                    ReceiptListItemCard(
                        receipt = receipt,
                        onClick = { selectedReceipt = receipt },
                        onDeleteClick = { viewModel.deleteReceipt(receipt.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ReceiptMetricCard(
    title: String,
    value: String,
    subtitle: String,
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
                    text = title,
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
                fontSize = 21.sp,
                fontWeight = FontWeight.ExtraBold,
                color = colors.txt,
                fontFamily = InterFontFamily
            )
            Text(
                text = subtitle,
                fontSize = 10.5.sp,
                color = colors.sub,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ReceiptListItemCard(
    receipt: ReceiptRecord,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit = {}
) {
    val colors = LocalAppColors.current
    val isSale = receipt.type == ReceiptType.SALE
    val badgeColor = if (isSale) Color(0xFF10B981) else Color(0xFF3B82F6)
    val statusColor = when (receipt.paymentStatus) {
        "Paid" -> Color(0xFF10B981)
        "Partial" -> Color(0xFFF59E0B)
        else -> Color(0xFFEF4444)
    }
    var isExpanded by remember { mutableStateOf(false) }
    val chevronRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMedium),
        label = "receiptExpandChevron"
    )

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("receipt_card_${receipt.receiptNumber}"),
        cornerRadius = 22.dp,
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top Row: Receipt Number + Type & Status Badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = receipt.receiptNumber,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.ac,
                        fontFamily = FontFamily.Monospace
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(badgeColor.copy(alpha = 0.14f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = if (isSale) "SALE" else "PURCHASE",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = badgeColor
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(statusColor.copy(alpha = 0.14f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = receipt.paymentStatus.uppercase(),
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = statusColor
                        )
                    }

                    // Expandable inline preview toggle button
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(colors.kb)
                            .border(1.dp, colors.kbd, RoundedCornerShape(8.dp))
                            .clickable { isExpanded = !isExpanded }
                            .padding(horizontal = 7.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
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
                }
            }

            // Middle Row: Phone Model & Total Amount
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = receipt.fullModel,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.txt,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${if (isSale) "Customer" else "Supplier"}: ${receipt.partyName}",
                        fontSize = 11.5.sp,
                        color = colors.sub,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "PKR ${receipt.totalAmountFormatted}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.txt,
                        fontFamily = InterFontFamily
                    )
                    Text(
                        text = receipt.paymentMethod,
                        fontSize = 10.sp,
                        color = colors.sub
                    )
                }
            }

            // Smooth Spring Expandable Receipt Details (IMEI, Battery Health, Payment History)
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
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SectionHeader(text = "QUICK INVOICE & DEVICE SNAPSHOT")
                    Text(
                        text = "Specs: ${receipt.storage} / ${receipt.ram} · ${receipt.color} · ${receipt.ptaStatus}",
                        fontSize = 10.5.sp,
                        color = colors.txt,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Battery: ${receipt.batteryHealth} · Body: ${receipt.bodyCondition} · Box: ${receipt.boxStatus}",
                        fontSize = 10.5.sp,
                        color = colors.sub
                    )
                    Text(
                        text = "Paid: PKR ${receipt.amountPaidFormatted} · Balance: PKR ${receipt.remainingBalanceFormatted}",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (receipt.remainingBalance <= 0L) Color(0xFF10B981) else Color(0xFFF59E0B)
                    )
                }
            }

            // Bottom Row: IMEI & Transaction Date + Small Delete Button + View
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "IMEI: ${receipt.imei}",
                    fontSize = 10.5.sp,
                    color = colors.sub,
                    fontFamily = FontFamily.Monospace
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${receipt.formattedDateTime} · View →",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.ac
                    )
                    SmallDeleteButton(
                        onClick = onDeleteClick,
                        testTag = "delete_receipt_card_${receipt.id}"
                    )
                }
            }
        }
    }
}

@Composable
fun ReceiptDetailModal(
    receipt: ReceiptRecord,
    shopProfile: ShopProfile,
    onDismiss: () -> Unit,
    onUpdatePayment: (Long, String) -> Unit,
    onDeleteReceipt: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val colors = LocalAppColors.current
    var isEditingPayment by remember { mutableStateOf(false) }
    var paidInput by remember(receipt.amountPaid) { mutableStateOf(receipt.amountPaid.toString()) }
    var methodInput by remember(receipt.paymentMethod) { mutableStateOf(receipt.paymentMethod) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.65f))
                .padding(horizontal = 14.dp, vertical = 24.dp),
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
                // Top Modal Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Official Receipt Preview",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.txt
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.bd)
                            .clickable(onClick = onDismiss)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("close_receipt_detail_btn")
                    ) {
                        Text(
                            text = "Close",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.txt
                        )
                    }
                }

                // Printable Thermal / Standard Paper Receipt Surface
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White)
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(18.dp))
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // 1. SHOP INFORMATION
                    Image(
                        painter = painterResource(id = R.drawable.ic_shop_logo),
                        contentDescription = "Sohail Mobile Zone Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )

                    Text(
                        text = shopProfile.name.uppercase(),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF0F172A),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = shopProfile.tagline,
                        fontSize = 11.5.sp,
                        color = Color(0xFF475569),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Tel: ${shopProfile.contactPhone}  |  ${shopProfile.address}",
                        fontSize = 10.5.sp,
                        color = Color(0xFF64748B),
                        textAlign = TextAlign.Center
                    )

                    ReceiptDashedDivider()

                    // 2. TRANSACTION INFORMATION
                    ReceiptSectionBanner(
                        title = if (receipt.type == ReceiptType.SALE) "SALES RECEIPT / INVOICE" else "PURCHASE RECEIPT / VOUCHER",
                        badgeText = receipt.paymentStatus.uppercase(),
                        badgeColor = when (receipt.paymentStatus) {
                            "Paid" -> Color(0xFF10B981)
                            "Partial" -> Color(0xFFF59E0B)
                            else -> Color(0xFFEF4444)
                        }
                    )

                    ReceiptKeyValueRow("Receipt Number", receipt.receiptNumber, isMono = true, isBold = true)
                    ReceiptKeyValueRow("Date & Time", receipt.formattedDateTime)
                    ReceiptKeyValueRow("Transaction Type", receipt.type.label)
                    ReceiptKeyValueRow(
                        label = if (receipt.type == ReceiptType.SALE) "Customer Name" else "Supplier Name",
                        value = receipt.partyName,
                        isBold = true
                    )
                    if (receipt.partyPhone.isNotBlank()) {
                        ReceiptKeyValueRow("Contact Number", receipt.partyPhone, isMono = true)
                    }
                    if (receipt.type == ReceiptType.PURCHASE && receipt.partyCnic.isNotBlank()) {
                        ReceiptKeyValueRow("CNIC Number", receipt.partyCnic, isMono = true)
                    }

                    ReceiptDashedDivider()

                    // 3. PRODUCT INFORMATION
                    Text(
                        text = "PRODUCT INFORMATION",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF334155),
                        letterSpacing = 0.8.sp,
                        modifier = Modifier.fillMaxWidth()
                    )

                    ReceiptKeyValueRow(
                        "Mobile Brand",
                        receipt.brand.ifBlank { receipt.fullModel.substringBefore(" ") }
                    )
                    ReceiptKeyValueRow("Phone Model", receipt.fullModel, isBold = true)
                    ReceiptKeyValueRow("IMEI 1", receipt.imei, isMono = true, isBold = true)
                    if (receipt.imei2.isNotBlank()) {
                        ReceiptKeyValueRow("IMEI 2", receipt.imei2, isMono = true)
                    }
                    ReceiptKeyValueRow("Storage / RAM", "${receipt.storage} / ${receipt.ram}")
                    ReceiptKeyValueRow("Color", receipt.color)
                    ReceiptKeyValueRow("Condition", "${receipt.condition} (${receipt.bodyCondition})")
                    ReceiptKeyValueRow("PTA Status", receipt.ptaStatus, isBold = true)
                    ReceiptKeyValueRow("Box Status", receipt.boxStatus)
                    if (receipt.accessories.isNotEmpty()) {
                        ReceiptKeyValueRow("Accessories", receipt.accessories.joinToString(", "))
                    }
                    ReceiptKeyValueRow("Quantity", "${receipt.quantity} Unit")
                    ReceiptKeyValueRow("Unit Price", "PKR ${receipt.unitPriceFormatted}", isMono = true)
                    ReceiptKeyValueRow("Total Price", "PKR ${receipt.totalAmountFormatted}", isMono = true, isBold = true)

                    ReceiptDashedDivider()

                    // 4. PAYMENT INFORMATION
                    Text(
                        text = "PAYMENT SUMMARY",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF334155),
                        letterSpacing = 0.8.sp,
                        modifier = Modifier.fillMaxWidth()
                    )

                    ReceiptKeyValueRow("Total Amount", "PKR ${receipt.totalAmountFormatted}", isMono = true, isBold = true)
                    ReceiptKeyValueRow("Amount Paid", "PKR ${receipt.amountPaidFormatted}", isMono = true)
                    ReceiptKeyValueRow(
                        label = "Remaining Balance",
                        value = "PKR ${receipt.remainingBalanceFormatted}",
                        isMono = true,
                        isBold = receipt.remainingBalance > 0L,
                        valueColor = if (receipt.remainingBalance > 0L) Color(0xFFDC2626) else Color(0xFF0F172A)
                    )
                    ReceiptKeyValueRow("Payment Method", receipt.paymentMethod)
                    ReceiptKeyValueRow("Payment Status", receipt.paymentStatus, isBold = true)

                    if (receipt.notes.isNotBlank()) {
                        ReceiptDashedDivider()
                        ReceiptKeyValueRow("Remarks / Notes", receipt.notes)
                    }

                    ReceiptDashedDivider()

                    Text(
                        text = "Thank you for choosing ${shopProfile.name}!",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Computer generated receipt · Valid with shop stamp",
                        fontSize = 9.5.sp,
                        color = Color(0xFF64748B),
                        textAlign = TextAlign.Center
                    )
                }

                // Payment Status Update Panel (for Partial / Unpaid or adjusting payment method)
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 18.dp,
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Payment Status & Balance",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.txt
                            )
                            Text(
                                text = if (isEditingPayment) "Cancel" else "Update Payment",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.ac,
                                modifier = Modifier.clickable { isEditingPayment = !isEditingPayment }
                            )
                        }

                        if (isEditingPayment) {
                            GlassTextField(
                                value = paidInput,
                                onValueChange = { paidInput = it.filter { c -> c.isDigit() } },
                                placeholder = "Amount Paid (PKR)",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                testTag = "receipt_edit_paid_input"
                            )
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf("Cash", "Bank Transfer", "Easypaisa", "JazzCash", "Other").forEach { m ->
                                    SelectionChip(
                                        label = m,
                                        selected = methodInput.equals(m, ignoreCase = true),
                                        onClick = { methodInput = m }
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFF10B981).copy(alpha = 0.16f))
                                        .clickable {
                                            paidInput = receipt.totalAmount.toString()
                                            onUpdatePayment(receipt.totalAmount, methodInput)
                                            isEditingPayment = false
                                        }
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = "Mark Fully Paid",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF10B981)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(colors.ac)
                                        .clickable {
                                            val newPaid = paidInput.toLongOrNull() ?: receipt.amountPaid
                                            onUpdatePayment(newPaid, methodInput)
                                            isEditingPayment = false
                                        }
                                        .padding(horizontal = 14.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = "Save Payment",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }

                // 5. RECEIPT ACTIONS (Download PDF, Print, WhatsApp Share, System Share)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ReceiptActionButton(
                            label = "Download PDF",
                            accentColor = Color(0xFF2563EB),
                            onClick = {
                                exportReceiptToPdf(context, receipt, shopProfile)
                            },
                            modifier = Modifier.weight(1f),
                            testTag = "receipt_download_pdf_btn"
                        )
                        ReceiptActionButton(
                            label = "Print Receipt",
                            accentColor = Color(0xFF7C3AED),
                            onClick = {
                                printReceiptDocument(context, receipt, shopProfile)
                            },
                            modifier = Modifier.weight(1f),
                            testTag = "receipt_print_btn"
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ReceiptActionButton(
                            label = "Share on WhatsApp",
                            accentColor = Color(0xFF16A34A),
                            onClick = {
                                shareReceiptViaWhatsApp(context, receipt, shopProfile)
                            },
                            modifier = Modifier.weight(1f),
                            testTag = "receipt_whatsapp_btn"
                        )
                        ReceiptActionButton(
                            label = "Share Receipt",
                            accentColor = Color(0xFF0EA5E9),
                            onClick = {
                                shareReceiptSystem(context, receipt, shopProfile)
                            },
                            modifier = Modifier.weight(1f),
                            testTag = "receipt_share_btn"
                        )
                    }

                    if (onDeleteReceipt != null) {
                        ReceiptActionButton(
                            label = "Delete Receipt & Record",
                            accentColor = Color(0xFFDC2626),
                            onClick = onDeleteReceipt,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "receipt_delete_btn"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReceiptActionButton(
    label: String,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(accentColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ReceiptDashedDivider() {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(2.dp)
            .padding(vertical = 1.dp)
    ) {
        drawLine(
            color = Color(0xFFCBD5E1),
            start = Offset(0f, 0f),
            end = Offset(size.width, 0f),
            strokeWidth = 1.5.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
        )
    }
}

@Composable
private fun ReceiptSectionBanner(
    title: String,
    badgeText: String,
    badgeColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFFF1F5F9))
            .padding(horizontal = 10.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF0F172A)
        )
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(badgeColor.copy(alpha = 0.16f))
                .padding(horizontal = 8.dp, vertical = 2.dp)
        ) {
            Text(
                text = badgeText,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = badgeColor
            )
        }
    }
}

@Composable
private fun ReceiptKeyValueRow(
    label: String,
    value: String,
    isMono: Boolean = false,
    isBold: Boolean = false,
    valueColor: Color = Color(0xFF0F172A)
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            color = Color(0xFF64748B),
            modifier = Modifier.weight(0.42f)
        )
        Text(
            text = value,
            fontSize = 11.5.sp,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Medium,
            color = valueColor,
            fontFamily = if (isMono) FontFamily.Monospace else InterFontFamily,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.58f)
        )
    }
}

private fun buildReceiptShareText(receipt: ReceiptRecord, shop: ShopProfile): String {
    return buildString {
        appendLine("================================")
        appendLine("   *${shop.name.uppercase()}*")
        appendLine("   ${shop.tagline}")
        appendLine("   Tel: ${shop.contactPhone}")
        appendLine("   ${shop.address}")
        appendLine("================================")
        appendLine("*${if (receipt.type == ReceiptType.SALE) "SALES RECEIPT" else "PURCHASE RECEIPT"}*")
        appendLine("Receipt #: ${receipt.receiptNumber}")
        appendLine("Date: ${receipt.formattedDateTime}")
        appendLine("Type: ${receipt.type.label}")
        appendLine("${if (receipt.type == ReceiptType.SALE) "Customer" else "Supplier"}: ${receipt.partyName}")
        if (receipt.partyPhone.isNotBlank()) appendLine("Contact: ${receipt.partyPhone}")
                    if (receipt.type == ReceiptType.PURCHASE && receipt.partyCnic.isNotBlank()) appendLine("CNIC: ${receipt.partyCnic}")
        appendLine("--------------------------------")
        appendLine("*PRODUCT DETAILS*")
        appendLine("Brand: ${receipt.brand.ifBlank { receipt.fullModel.substringBefore(" ") }}")
        appendLine("Model: ${receipt.fullModel}")
        appendLine("IMEI 1: ${receipt.imei}")
        if (receipt.imei2.isNotBlank()) appendLine("IMEI 2: ${receipt.imei2}")
        appendLine("Specs: ${receipt.storage} / ${receipt.ram} | ${receipt.color}")
        appendLine("Condition: ${receipt.condition} (${receipt.bodyCondition})")
        appendLine("PTA Status: ${receipt.ptaStatus}")
        appendLine("Box Status: ${receipt.boxStatus}")
        appendLine("Qty: ${receipt.quantity}")
        appendLine("Unit Price: PKR ${receipt.unitPriceFormatted}")
        appendLine("--------------------------------")
        appendLine("*PAYMENT DETAILS*")
        appendLine("Total Amount: PKR ${receipt.totalAmountFormatted}")
        appendLine("Amount Paid: PKR ${receipt.amountPaidFormatted}")
        appendLine("Remaining Balance: PKR ${receipt.remainingBalanceFormatted}")
        appendLine("Payment Method: ${receipt.paymentMethod}")
        appendLine("Payment Status: ${receipt.paymentStatus}")
        if (receipt.notes.isNotBlank()) {
            appendLine("Notes: ${receipt.notes}")
        }
        appendLine("================================")
        appendLine("Thank you for dealing with ${shop.name}!")
    }
}

fun shareReceiptViaWhatsApp(context: Context, receipt: ReceiptRecord, shop: ShopProfile) {
    val text = buildReceiptShareText(receipt, shop)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
        setPackage("com.whatsapp")
    }
    try {
        context.startActivity(intent)
    } catch (_: Exception) {
        val w4bIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
            setPackage("com.whatsapp.w4b")
        }
        try {
            context.startActivity(w4bIntent)
        } catch (_: Exception) {
            shareReceiptSystem(context, receipt, shop)
        }
    }
}

private fun shareReceiptSystem(context: Context, receipt: ReceiptRecord, shop: ShopProfile) {
    val text = buildReceiptShareText(receipt, shop)
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "${shop.name} - Receipt ${receipt.receiptNumber}")
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(sendIntent, "Share Receipt ${receipt.receiptNumber}"))
}

private fun drawReceiptOnPdfCanvas(
    canvas: AndroidCanvas,
    pageWidth: Int,
    receipt: ReceiptRecord,
    shop: ShopProfile
) {
    val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.rgb(15, 23, 42)
        textSize = 16f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
    val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.rgb(71, 85, 105)
        textSize = 10f
        textAlign = Paint.Align.CENTER
    }
    val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.rgb(30, 41, 59)
        textSize = 10.5f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.rgb(100, 116, 139)
        textSize = 10f
    }
    val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.rgb(15, 23, 42)
        textSize = 10f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.RIGHT
    }
    val dashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.rgb(203, 213, 225)
        style = Paint.Style.STROKE
        strokeWidth = 1.2f
        pathEffect = DashPathEffect(floatArrayOf(6f, 4f), 0f)
    }

    val leftX = 24f
    val rightX = (pageWidth - 24).toFloat()
    val centerX = pageWidth / 2f
    var y = 36f

    canvas.drawText(shop.name.uppercase(), centerX, y, titlePaint)
    y += 15f
    canvas.drawText(shop.tagline, centerX, y, subPaint)
    y += 13f
    canvas.drawText("Tel: ${shop.contactPhone} | ${shop.address}", centerX, y, subPaint)
    y += 14f

    canvas.drawLine(leftX, y, rightX, y, dashPaint)
    y += 18f

    fun drawRow(label: String, value: String) {
        canvas.drawText(label, leftX, y, labelPaint)
        canvas.drawText(value, rightX, y, valuePaint)
        y += 16f
    }

    canvas.drawText(
        if (receipt.type == ReceiptType.SALE) "SALES RECEIPT" else "PURCHASE RECEIPT",
        leftX,
        y,
        sectionPaint
    )
    y += 16f
    drawRow("Receipt Number", receipt.receiptNumber)
    drawRow("Date & Time", receipt.formattedDateTime)
    drawRow("Transaction Type", receipt.type.label)
    drawRow(if (receipt.type == ReceiptType.SALE) "Customer" else "Supplier", receipt.partyName)
    if (receipt.partyPhone.isNotBlank()) drawRow("Contact", receipt.partyPhone)
    if (receipt.type == ReceiptType.PURCHASE && receipt.partyCnic.isNotBlank()) drawRow("CNIC", receipt.partyCnic)

    y += 4f
    canvas.drawLine(leftX, y, rightX, y, dashPaint)
    y += 16f

    canvas.drawText("PRODUCT DETAILS", leftX, y, sectionPaint)
    y += 16f
    drawRow("Brand", receipt.brand.ifBlank { receipt.fullModel.substringBefore(" ") })
    drawRow("Phone Model", receipt.fullModel)
    drawRow("IMEI 1", receipt.imei)
    if (receipt.imei2.isNotBlank()) drawRow("IMEI 2", receipt.imei2)
    drawRow("Storage / RAM", "${receipt.storage} / ${receipt.ram}")
    drawRow("Color", receipt.color)
    drawRow("Condition", "${receipt.condition} (${receipt.bodyCondition})")
    drawRow("PTA Status", receipt.ptaStatus)
    drawRow("Box Status", receipt.boxStatus)
    drawRow("Quantity", "${receipt.quantity}")
    drawRow("Unit Price", "PKR ${receipt.unitPriceFormatted}")
    drawRow("Total Price", "PKR ${receipt.totalAmountFormatted}")

    y += 4f
    canvas.drawLine(leftX, y, rightX, y, dashPaint)
    y += 16f

    canvas.drawText("PAYMENT INFORMATION", leftX, y, sectionPaint)
    y += 16f
    drawRow("Total Amount", "PKR ${receipt.totalAmountFormatted}")
    drawRow("Amount Paid", "PKR ${receipt.amountPaidFormatted}")
    drawRow("Remaining Balance", "PKR ${receipt.remainingBalanceFormatted}")
    drawRow("Payment Method", receipt.paymentMethod)
    drawRow("Payment Status", receipt.paymentStatus)

    y += 10f
    canvas.drawLine(leftX, y, rightX, y, dashPaint)
    y += 18f
    canvas.drawText("Thank you for choosing ${shop.name}!", centerX, y, subPaint)
}

private fun exportReceiptToPdf(context: Context, receipt: ReceiptRecord, shop: ShopProfile) {
    try {
        val pdfDocument = PdfDocument()
        val pageWidth = 340
        val pageHeight = 620
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        drawReceiptOnPdfCanvas(page.canvas, pageWidth, receipt, shop)
        pdfDocument.finishPage(page)

        val fileName = "${receipt.receiptNumber}.pdf"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
            if (uri != null) {
                resolver.openOutputStream(uri)?.use { out ->
                    pdfDocument.writeTo(out)
                }
                Toast.makeText(context, "Saved $fileName to Downloads", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(context, "Could not create PDF in Downloads", Toast.LENGTH_SHORT).show()
            }
        } else {
            val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir
            val file = File(dir, fileName)
            FileOutputStream(file).use { out ->
                pdfDocument.writeTo(out)
            }
            Toast.makeText(context, "Saved PDF: ${file.absolutePath}", Toast.LENGTH_LONG).show()
        }
        pdfDocument.close()
    } catch (e: Exception) {
        Toast.makeText(context, "PDF Export error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
    }
}

private fun printReceiptDocument(context: Context, receipt: ReceiptRecord, shop: ShopProfile) {
    try {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
        if (printManager == null) {
            Toast.makeText(context, "Print service unavailable on this device", Toast.LENGTH_SHORT).show()
            return
        }
        val jobName = "${shop.name}_${receipt.receiptNumber}"
        printManager.print(
            jobName,
            object : PrintDocumentAdapter() {
                override fun onLayout(
                    oldAttributes: PrintAttributes?,
                    newAttributes: PrintAttributes,
                    cancellationSignal: CancellationSignal?,
                    callback: LayoutResultCallback,
                    extras: Bundle?
                ) {
                    if (cancellationSignal?.isCanceled == true) {
                        callback.onLayoutCancelled()
                        return
                    }
                    val info = PrintDocumentInfo.Builder("${receipt.receiptNumber}.pdf")
                        .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                        .setPageCount(1)
                        .build()
                    callback.onLayoutFinished(info, true)
                }

                override fun onWrite(
                    pages: Array<out PageRange>?,
                    destination: ParcelFileDescriptor,
                    cancellationSignal: CancellationSignal?,
                    callback: WriteResultCallback
                ) {
                    val pdfDoc = PdfDocument()
                    try {
                        val pageInfo = PdfDocument.PageInfo.Builder(340, 620, 1).create()
                        val page = pdfDoc.startPage(pageInfo)
                        drawReceiptOnPdfCanvas(page.canvas, 340, receipt, shop)
                        pdfDoc.finishPage(page)

                        FileOutputStream(destination.fileDescriptor).use { out ->
                            pdfDoc.writeTo(out)
                        }
                        callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                    } catch (e: Exception) {
                        callback.onWriteFailed(e.localizedMessage)
                    } finally {
                        pdfDoc.close()
                    }
                }
            },
            null
        )
    } catch (e: Exception) {
        Toast.makeText(context, "Print error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
    }
}
