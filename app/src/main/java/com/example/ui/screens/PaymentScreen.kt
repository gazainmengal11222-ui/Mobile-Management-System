package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.PersonPaymentRecord
import com.example.ui.AppUiState
import com.example.ui.AppViewModel
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassTextField
import com.example.ui.components.MiniButton
import com.example.ui.components.PrimaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.SmallDeleteButton
import com.example.ui.components.SwitchCircleButton
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LocalAppColors

/**
 * Formats Pakistani phone numbers (e.g., 0300-1234567, +92 300 1234567, 3001234567)
 * into clean international digits for `https://wa.me/<digits>` (e.g., `923001234567`).
 */
fun formatPakistaniWhatsAppDigits(rawNumber: String, defaultCountryCode: String = "+92"): String {
    val digits = rawNumber.filter { it.isDigit() }
    val countryDigits = defaultCountryCode.filter { it.isDigit() }.ifBlank { "92" }
    return when {
        digits.startsWith("00") -> digits.removePrefix("00")
        digits.startsWith(countryDigits) && digits.length >= 11 -> digits
        digits.startsWith("0") && digits.length >= 10 -> countryDigits + digits.removePrefix("0")
        digits.length == 10 && digits.startsWith("3") -> countryDigits + digits
        else -> digits
    }
}

fun formatDisplayPakistaniPhone(rawNumber: String, defaultCountryCode: String = "+92"): String {
    val waDigits = formatPakistaniWhatsAppDigits(rawNumber, defaultCountryCode)
    return if (waDigits.startsWith("92") && waDigits.length == 12) {
        "+92 ${waDigits.substring(2, 5)} ${waDigits.substring(5)}"
    } else if (waDigits.isNotBlank()) {
        "+$waDigits"
    } else {
        rawNumber
    }
}

@Composable
fun PaymentScreen(
    uiState: AppUiState,
    viewModel: AppViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val context = LocalContext.current

    var searchQuery by remember { mutableStateOf("") }
    var showAddPersonModal by remember { mutableStateOf(false) }
    var editingPerson by remember { mutableStateOf<PersonPaymentRecord?>(null) }
    var giveMoneyPerson by remember { mutableStateOf<PersonPaymentRecord?>(null) }
    var receiveBackPerson by remember { mutableStateOf<PersonPaymentRecord?>(null) }
    var historyPerson by remember { mutableStateOf<PersonPaymentRecord?>(null) }
    var whatsappConfirmPerson by remember { mutableStateOf<PersonPaymentRecord?>(null) }

    val filteredPeople = remember(uiState.personPayments, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) {
            uiState.personPayments
        } else {
            uiState.personPayments.filter {
                it.name.lowercase().contains(q) ||
                    it.fatherName.lowercase().contains(q) ||
                    it.whatsappNumber.lowercase().contains(q) ||
                    it.notes.lowercase().contains(q)
            }
        }
    }

    val totalGivenAll = remember(uiState.personPayments) {
        uiState.personPayments.sumOf { it.amountGiven }
    }
    val totalWillGiveMeAll = remember(uiState.personPayments) {
        uiState.personPayments.sumOf { if (it.amountToReceive > 0L) it.amountToReceive else it.outstandingAmount }
    }
    val totalOutstandingAll = remember(uiState.personPayments) {
        uiState.personPayments.sumOf { it.outstandingAmount }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 34.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Top Header Bar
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
                testTag = "payment_back_button"
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Person-Wise Payments",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.txt,
                    lineHeight = 24.sp
                )
                Text(
                    text = "Track money given, credit limits & outstanding balances per person",
                    fontSize = 11.sp,
                    color = colors.sub,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            MiniButton(
                text = "+ Add Person",
                onClick = { showAddPersonModal = true },
                height = 36.dp
            )
        }

        // Summary Overview Card
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 24.dp,
            enableTapAnimation = false,
            contentPadding = PaddingValues(14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionHeader(text = "PERSON-WISE SUMMARY (${uiState.personPayments.size} PEOPLE)")
                    Text(
                        text = "Independent of Shop Profit",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.sub
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SummaryMetricBox(
                        label = "GIVEN TO PEOPLE",
                        value = "PKR ${AppViewModel.formatCompactPrice(totalGivenAll)}",
                        accentColor = Color(0xFFF5A623),
                        modifier = Modifier.weight(1f)
                    )
                    SummaryMetricBox(
                        label = "HE WILL GIVE ME",
                        value = "PKR ${AppViewModel.formatCompactPrice(totalWillGiveMeAll)}",
                        accentColor = Color(0xFF10B981),
                        modifier = Modifier.weight(1f)
                    )
                    SummaryMetricBox(
                        label = "OUTSTANDING",
                        value = "PKR ${AppViewModel.formatCompactPrice(totalOutstandingAll)}",
                        accentColor = Color(0xFFFB5F7E),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Search & Add Person Row
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 22.dp,
            enableTapAnimation = false,
            contentPadding = PaddingValues(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = "Search people by name or WhatsApp phone number...",
                    testTag = "payment_person_search_input"
                )
                PrimaryButton(
                    text = "+ Add New Person Record",
                    onClick = { showAddPersonModal = true },
                    showChevron = false,
                    enableAnimation = uiState.animationsEnabled,
                    softPulse = false,
                    modifier = Modifier.testTag("add_new_person_payment_button")
                )
            }
        }

        // Person-Wise Records List
        SectionHeader(text = "INDIVIDUAL RECORDS (${filteredPeople.size})")

        if (filteredPeople.isEmpty()) {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp,
                enableTapAnimation = false,
                contentPadding = PaddingValues(20.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (searchQuery.isBlank()) "No person records added yet" else "No matching person found",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.txt
                    )
                    Text(
                        text = "Tap '+ Add New Person Record' above to track Amount Given, Amount I Can Give, and Outstanding Balance.",
                        fontSize = 11.5.sp,
                        color = colors.sub
                    )
                }
            }
        } else {
            filteredPeople.forEach { record ->
                PersonPaymentCard(
                    record = record,
                    defaultCountryCode = uiState.settings.defaultCountryCode,
                    onWhatsAppClick = { whatsappConfirmPerson = record },
                    onGiveMoneyClick = { giveMoneyPerson = record },
                    onReceiveBackClick = { receiveBackPerson = record },
                    onEditClick = { editingPerson = record },
                    onHistoryClick = { historyPerson = record },
                    onDeleteClick = { viewModel.deletePersonPaymentRecord(record.id) }
                )
            }
        }
    }

    // 1. Add / Edit Person Modal
    if (showAddPersonModal || editingPerson != null) {
        val initial = editingPerson
        PersonRecordFormDialog(
            initialRecord = initial,
            onDismiss = {
                showAddPersonModal = false
                editingPerson = null
            },
            onSave = { name, fatherName, whatsapp, willGiveMe, given, notes ->
                if (initial == null) {
                    viewModel.addPersonPaymentRecord(
                        name = name,
                        fatherName = fatherName,
                        whatsappNumber = whatsapp,
                        notes = notes,
                        amountToReceive = willGiveMe,
                        initialAmountGiven = given,
                        amountICanGive = willGiveMe
                    )
                } else {
                    viewModel.editPersonPaymentRecord(
                        personId = initial.id,
                        name = name,
                        fatherName = fatherName,
                        whatsappNumber = whatsapp,
                        notes = notes,
                        amountToReceive = willGiveMe,
                        amountICanGive = willGiveMe,
                        amountGiven = given
                    )
                }
                showAddPersonModal = false
                editingPerson = null
            }
        )
    }

    // 2. Record Additional Money Given Modal
    if (giveMoneyPerson != null) {
        val target = giveMoneyPerson!!
        PersonTransactionDialog(
            title = "Record Money Given",
            subtitle = "Add additional money given to ${target.name}",
            actionLabel = "Confirm Money Given",
            accentColor = Color(0xFFF5A623),
            onDismiss = { giveMoneyPerson = null },
            onConfirm = { amount, note ->
                viewModel.recordMoneyGivenToPerson(target.id, amount, note)
                giveMoneyPerson = null
            }
        )
    }

    // 3. Record Money Received Back Modal
    if (receiveBackPerson != null) {
        val target = receiveBackPerson!!
        PersonTransactionDialog(
            title = "Record Money Received Back",
            subtitle = "Deduct from ${target.name}'s outstanding balance (PKR ${AppViewModel.formatPrice(target.outstandingAmount)})",
            actionLabel = "Confirm Received Back",
            accentColor = Color(0xFF10B981),
            onDismiss = { receiveBackPerson = null },
            onConfirm = { amount, note ->
                viewModel.recordMoneyReceivedBackFromPerson(target.id, amount, note)
                receiveBackPerson = null
            }
        )
    }

    // 4. Complete Transaction History Modal
    if (historyPerson != null) {
        val latestRecord = uiState.personPayments.find { it.id == historyPerson!!.id } ?: historyPerson!!
        PersonTransactionHistoryDialog(
            record = latestRecord,
            onDismiss = { historyPerson = null },
            onDeleteTransaction = { txId ->
                viewModel.deletePersonPaymentTransaction(latestRecord.id, txId)
            }
        )
    }

    // 5. WhatsApp Confirmation Dialog before opening WhatsApp
    if (whatsappConfirmPerson != null) {
        val person = whatsappConfirmPerson!!
        val formattedDisplay = formatDisplayPakistaniPhone(
            person.whatsappNumber,
            uiState.settings.defaultCountryCode
        )
        val waDigits = formatPakistaniWhatsAppDigits(
            person.whatsappNumber,
            uiState.settings.defaultCountryCode
        )

        WhatsAppConfirmationDialog(
            personName = person.name,
            formattedNumber = formattedDisplay,
            outstandingAmount = person.outstandingAmount,
            onDismiss = { whatsappConfirmPerson = null },
            onConfirmOpenWhatsApp = {
                whatsappConfirmPerson = null
                if (waDigits.isBlank()) {
                    Toast.makeText(context, "Please add a valid WhatsApp number first", Toast.LENGTH_SHORT).show()
                } else {
                    try {
                        val message = "Assalam-o-Alaikum ${person.name}, regarding your payment record at ${uiState.shopProfile.name}: " +
                            "Total Given: PKR ${AppViewModel.formatPrice(person.amountGiven)}, " +
                            "Outstanding Balance: PKR ${AppViewModel.formatPrice(person.outstandingAmount)}."
                        val uri = Uri.parse("https://wa.me/$waDigits?text=${Uri.encode(message)}")
                        val intent = Intent(Intent.ACTION_VIEW, uri)
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        Toast.makeText(context, "Unable to open WhatsApp on this device", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
    }
}

@Composable
private fun SummaryMetricBox(
    label: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(colors.kb)
            .border(1.dp, colors.kbd, RoundedCornerShape(16.dp))
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            fontSize = 8.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.2.sp,
            color = colors.sub
        )
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = accentColor,
            fontFamily = InterFontFamily,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun PersonPaymentCard(
    record: PersonPaymentRecord,
    defaultCountryCode: String,
    onWhatsAppClick: () -> Unit,
    onGiveMoneyClick: () -> Unit,
    onReceiveBackClick: () -> Unit,
    onEditClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onDeleteClick: () -> Unit = {}
) {
    val colors = LocalAppColors.current
    val formattedPhone = remember(record.whatsappNumber, defaultCountryCode) {
        formatDisplayPakistaniPhone(record.whatsappNumber, defaultCountryCode)
    }

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("person_payment_card_${record.id}"),
        cornerRadius = 24.dp,
        enableTapAnimation = false,
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            // Header Row: Person Name, WhatsApp Number, Notes & WhatsApp Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(colors.ac.copy(alpha = 0.16f))
                            .border(1.dp, colors.ac.copy(alpha = 0.45f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = record.name.take(2).uppercase(),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.ac
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = record.name,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.txt
                        )
                        if (record.fatherName.isNotBlank()) {
                            Text(
                                text = "S/O: ${record.fatherName}",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.sub
                            )
                        }
                        Text(
                            text = formattedPhone.ifBlank { "No WhatsApp number" },
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.ac
                        )
                        if (record.notes.isNotBlank()) {
                            Text(
                                text = record.notes,
                                fontSize = 10.5.sp,
                                color = colors.sub,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = 1.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // WhatsApp Button next to contact info
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF25D366).copy(alpha = 0.18f))
                        .border(1.dp, Color(0xFF25D366).copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                        .clickable { onWhatsAppClick() }
                        .padding(horizontal = 11.dp, vertical = 8.dp)
                        .testTag("whatsapp_button_${record.id}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Canvas(modifier = Modifier.size(15.dp)) {
                        val s = size.width / 24f
                        drawCircle(
                            color = Color(0xFF25D366),
                            radius = 9.5f * s,
                            center = Offset(12f * s, 12f * s),
                            style = Stroke(width = 2.dp.toPx())
                        )
                        val p = Path().apply {
                            moveTo(9f * s, 8.5f * s)
                            lineTo(11f * s, 11f * s)
                            lineTo(10f * s, 12.5f * s)
                            lineTo(12.5f * s, 14.5f * s)
                            lineTo(14f * s, 13.5f * s)
                            lineTo(16f * s, 15.5f * s)
                        }
                        drawPath(
                            path = p,
                            color = Color(0xFF25D366),
                            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    Text(
                        text = "WhatsApp",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF25D366)
                    )
                }
            }

            // Three Financial Information Boxes
            val willGiveMeAmount = if (record.amountToReceive > 0L) record.amountToReceive else record.amountICanGive
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SummaryMetricBox(
                    label = "HE WILL GIVE ME",
                    value = "PKR ${AppViewModel.formatPrice(willGiveMeAmount)}",
                    accentColor = Color(0xFF10B981),
                    modifier = Modifier.weight(1f)
                )
                SummaryMetricBox(
                    label = "AMOUNT GIVEN",
                    value = "PKR ${AppViewModel.formatPrice(record.amountGiven)}",
                    accentColor = Color(0xFFF5A623),
                    modifier = Modifier.weight(1f)
                )
                SummaryMetricBox(
                    label = "OUTSTANDING",
                    value = "PKR ${AppViewModel.formatPrice(record.outstandingAmount)}",
                    accentColor = if (record.outstandingAmount > 0L) Color(0xFFFB5F7E) else Color(0xFF10B981),
                    modifier = Modifier.weight(1f)
                )
            }

            // Action Buttons Row: + Give Money, + Receive Back, History, Edit & Small Delete Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ActionPillButton(
                    text = "+ Give",
                    tint = Color(0xFFF5A623),
                    onClick = onGiveMoneyClick,
                    modifier = Modifier.weight(0.95f)
                )
                ActionPillButton(
                    text = "+ Receive",
                    tint = Color(0xFF10B981),
                    onClick = onReceiveBackClick,
                    modifier = Modifier.weight(0.95f)
                )
                ActionPillButton(
                    text = "History (${record.transactions.size})",
                    tint = colors.ac,
                    onClick = onHistoryClick,
                    modifier = Modifier.weight(0.95f)
                )
                ActionPillButton(
                    text = "Edit",
                    tint = colors.txt,
                    onClick = onEditClick,
                    modifier = Modifier.weight(0.6f)
                )
                SmallDeleteButton(
                    onClick = onDeleteClick,
                    testTag = "delete_person_payment_${record.id}"
                )
            }
        }
    }
}

@Composable
private fun ActionPillButton(
    text: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    Box(
        modifier = modifier
            .height(34.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(colors.kb)
            .border(1.dp, tint.copy(alpha = 0.4f), RoundedCornerShape(11.dp))
            .clickable { onClick() }
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun PersonRecordFormDialog(
    initialRecord: PersonPaymentRecord?,
    onDismiss: () -> Unit,
    onSave: (name: String, fatherName: String, whatsappNumber: String, amountWillGiveMe: Long, amountGiven: Long, notes: String) -> Unit
) {
    val colors = LocalAppColors.current
    var name by remember { mutableStateOf(initialRecord?.name ?: "") }
    var fatherName by remember { mutableStateOf(initialRecord?.fatherName ?: "") }
    var whatsappNumber by remember { mutableStateOf(initialRecord?.whatsappNumber ?: "+92 ") }
    var amountWillGiveMe by remember {
        val initVal = initialRecord?.let { if (it.amountToReceive > 0L) it.amountToReceive else it.amountICanGive }
        mutableStateOf(initVal?.takeIf { it > 0L }?.toString() ?: "")
    }
    var amountGiven by remember { mutableStateOf(initialRecord?.amountGiven?.takeIf { it > 0L }?.toString() ?: "") }
    var notes by remember { mutableStateOf(initialRecord?.notes ?: "") }

    val willGiveMeLong = amountWillGiveMe.filter { it.isDigit() }.toLongOrNull() ?: 0L
    val givenLong = amountGiven.filter { it.isDigit() }.toLongOrNull() ?: 0L
    val receivedBack = initialRecord?.amountReceivedBack ?: 0L
    val previewOutstanding = (maxOf(givenLong, willGiveMeLong) - receivedBack).coerceAtLeast(0L)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.68f))
                .padding(horizontal = 16.dp, vertical = 20.dp),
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
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(11.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                SectionHeader(text = if (initialRecord == null) "NEW PERSON RECORD" else "EDIT PERSON RECORD")
                                Text(
                                    text = if (initialRecord == null) "Payment & Record Details" else "Update ${initialRecord.name}",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.txt,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFFB5F7E).copy(alpha = 0.18f))
                                    .border(1.dp, Color(0xFFFB5F7E).copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                    .clickable { onDismiss() }
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                                    .testTag("close_person_record_dialog_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Close ✕",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFB5F7E)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                SectionHeader(text = "PERSON'S NAME")
                                GlassTextField(
                                    value = name,
                                    onValueChange = { name = it },
                                    placeholder = "Full name",
                                    testTag = "person_name_input"
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                SectionHeader(text = "FATHER'S NAME")
                                GlassTextField(
                                    value = fatherName,
                                    onValueChange = { fatherName = it },
                                    placeholder = "Father's name",
                                    testTag = "person_father_name_input"
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            SectionHeader(text = "WHATSAPP NUMBER (+92 / 03XX)")
                            GlassTextField(
                                value = whatsappNumber,
                                onValueChange = { whatsappNumber = it },
                                placeholder = "+92 300 1234567",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                testTag = "person_whatsapp_input"
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            SectionHeader(text = "HOW MANY RUPEES HE WILL GIVE ME (PKR)")
                            GlassTextField(
                                value = amountWillGiveMe,
                                onValueChange = { amountWillGiveMe = it.filter { c -> c.isDigit() } },
                                placeholder = "Enter rupees he will give me (0)",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                testTag = "person_amount_can_give_input"
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            SectionHeader(text = "GIVE SOMEONE THE AMOUNT (PKR)")
                            GlassTextField(
                                value = amountGiven,
                                onValueChange = { amountGiven = it.filter { c -> c.isDigit() } },
                                placeholder = "Enter amount given to person (0)",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                testTag = "person_amount_given_input"
                            )
                        }

                        // Live Balance Summary Preview
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.kb)
                                .border(1.dp, colors.kbd, RoundedCornerShape(14.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "RECORDED BALANCE",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.sub
                            )
                            Text(
                                text = "PKR ${AppViewModel.formatPrice(previewOutstanding)}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF10B981)
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            SectionHeader(text = "ADDITIONAL NOTES (OPTIONAL)")
                            GlassTextField(
                                value = notes,
                                onValueChange = { notes = it },
                                placeholder = "Optional note or reference",
                                testTag = "person_notes_input"
                            )
                        }

                        PrimaryButton(
                            text = if (initialRecord == null) "Save Person Record" else "Update Person Record",
                            onClick = {
                                if (name.isNotBlank()) {
                                    onSave(name, fatherName, whatsappNumber, willGiveMeLong, givenLong, notes)
                                }
                            },
                            showChevron = false,
                            testTag = "save_person_record_button"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PersonTransactionDialog(
    title: String,
    subtitle: String,
    actionLabel: String,
    accentColor: Color,
    onDismiss: () -> Unit,
    onConfirm: (amount: Long, note: String) -> Unit
) {
    val colors = LocalAppColors.current
    var amountText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                enableTapAnimation = false,
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.txt
                            )
                            Text(
                                text = subtitle,
                                fontSize = 11.sp,
                                color = colors.sub,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                        MiniButton(text = "Cancel", onClick = onDismiss, height = 32.dp)
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        SectionHeader(text = "AMOUNT (PKR)")
                        GlassTextField(
                            value = amountText,
                            onValueChange = { amountText = it.filter { c -> c.isDigit() } },
                            placeholder = "0",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            testTag = "person_tx_amount_input"
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        SectionHeader(text = "TRANSACTION NOTE (OPTIONAL)")
                        GlassTextField(
                            value = noteText,
                            onValueChange = { noteText = it },
                            placeholder = "e.g. Cash handed over at shop",
                            testTag = "person_tx_note_input"
                        )
                    }

                    PrimaryButton(
                        text = actionLabel,
                        onClick = {
                            val amt = amountText.toLongOrNull() ?: 0L
                            if (amt > 0L) {
                                onConfirm(amt, noteText)
                            }
                        },
                        showChevron = false,
                        gradientColors = listOf(accentColor, accentColor.copy(alpha = 0.85f))
                    )
                }
            }
        }
    }
}

@Composable
private fun PersonTransactionHistoryDialog(
    record: PersonPaymentRecord,
    onDismiss: () -> Unit,
    onDeleteTransaction: (Long) -> Unit = {}
) {
    val colors = LocalAppColors.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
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
                        .heightIn(max = 520.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            SectionHeader(text = "COMPLETE TRANSACTION HISTORY")
                            Text(
                                text = record.name,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.txt,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                        MiniButton(text = "Close", onClick = onDismiss, height = 32.dp)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SummaryMetricBox(
                            label = "GIVEN",
                            value = "PKR ${AppViewModel.formatPrice(record.amountGiven)}",
                            accentColor = Color(0xFFF5A623),
                            modifier = Modifier.weight(1f)
                        )
                        SummaryMetricBox(
                            label = "RECEIVED BACK",
                            value = "PKR ${AppViewModel.formatPrice(record.amountReceivedBack)}",
                            accentColor = Color(0xFF10B981),
                            modifier = Modifier.weight(1f)
                        )
                        SummaryMetricBox(
                            label = "OUTSTANDING",
                            value = "PKR ${AppViewModel.formatPrice(record.outstandingAmount)}",
                            accentColor = Color(0xFFFB5F7E),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (record.transactions.isEmpty()) {
                        Text(
                            text = "No transactions recorded for this person yet.",
                            fontSize = 12.sp,
                            color = colors.sub,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    } else {
                        record.transactions.forEach { tx ->
                            val isGiven = tx.type == "GIVEN"
                            val badgeColor = if (isGiven) Color(0xFFF5A623) else Color(0xFF10B981)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(colors.kb)
                                    .border(1.dp, colors.kbd, RoundedCornerShape(14.dp))
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isGiven) "Money Given" else "Money Received Back",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = badgeColor
                                    )
                                    if (tx.note.isNotBlank()) {
                                        Text(
                                            text = tx.note,
                                            fontSize = 11.sp,
                                            color = colors.txt
                                        )
                                    }
                                    Text(
                                        text = tx.formattedDate,
                                        fontSize = 10.sp,
                                        color = colors.sub
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "${if (isGiven) "+" else "-"}PKR ${AppViewModel.formatPrice(tx.amount)}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = badgeColor
                                    )
                                    SmallDeleteButton(
                                        onClick = { onDeleteTransaction(tx.id) },
                                        testTag = "delete_person_tx_${tx.id}"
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
private fun WhatsAppConfirmationDialog(
    personName: String,
    formattedNumber: String,
    outstandingAmount: Long,
    onDismiss: () -> Unit,
    onConfirmOpenWhatsApp: () -> Unit
) {
    val colors = LocalAppColors.current

    Dialog(onDismissRequest = onDismiss) {
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 24.dp,
            enableTapAnimation = false,
            contentPadding = PaddingValues(18.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionHeader(text = "WHATSAPP CONFIRMATION")
                Text(
                    text = "Open WhatsApp Chat?",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.txt
                )
                Text(
                    text = "Do you want to open WhatsApp and message $personName ($formattedNumber)?\n\nCurrent Outstanding Amount: PKR ${AppViewModel.formatPrice(outstandingAmount)}",
                    fontSize = 12.5.sp,
                    color = colors.sub,
                    lineHeight = 18.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        MiniButton(
                            text = "Cancel",
                            onClick = onDismiss,
                            height = 42.dp,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Box(modifier = Modifier.weight(1.3f)) {
                        PrimaryButton(
                            text = "Open WhatsApp",
                            onClick = onConfirmOpenWhatsApp,
                            showChevron = false,
                            gradientColors = listOf(Color(0xFF25D366), Color(0xFF128C7E)),
                            testTag = "confirm_whatsapp_launch_button"
                        )
                    }
                }
            }
        }
    }
}
