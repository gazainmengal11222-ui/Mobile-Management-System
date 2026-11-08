package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassTextField
import com.example.ui.components.PrimaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.SlidingFilterChipRow
import com.example.ui.components.SmallDeleteButton
import com.example.ui.components.StaggeredEntranceBox
import com.example.ui.components.SwitchCircleButton
import com.example.ui.components.rememberAnimatedLong
import com.example.ui.theme.LocalAppColors

@Composable
fun ExpensesScreen(
    uiState: com.example.ui.AppUiState,
    viewModel: com.example.ui.AppViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current

    var selectedCategory by remember { mutableStateOf("Rent") }
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    val categoryOptions = listOf("Rent", "Salary", "Bills", "Food", "Other")
    val totalMonthExpenses = uiState.expenses.sumOf { it.amount }
    val animTotalMonthExpenses = rememberAnimatedLong(totalMonthExpenses, enabled = uiState.animationsEnabled)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 46.dp, bottom = 120.dp),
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
                testTag = "expenses_back_button"
            )

            Column {
                Text(
                    text = "Expenses",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.txt,
                    lineHeight = 24.sp
                )
                Text(
                    text = "Shop costs",
                    fontSize = 11.sp,
                    color = colors.sub,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }

        // THIS MONTH Card with Rolling Counter
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 22.dp,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SectionHeader(text = "THIS MONTH")
                Text(
                    text = "PKR ${com.example.ui.AppViewModel.formatPrice(animTotalMonthExpenses)}",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.txt,
                    fontFamily = com.example.ui.theme.InterFontFamily
                )
            }
        }

        // Form Card
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 24.dp,
            contentPadding = PaddingValues(14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                // CATEGORY Header & Expandable Pill Chips
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SectionHeader(text = "CATEGORY")
                    SlidingFilterChipRow(
                        options = categoryOptions,
                        selectedOption = selectedCategory,
                        onOptionSelected = { selectedCategory = it },
                        testTagProvider = { cat -> "expense_cat_${cat.lowercase()}" },
                        showCheckmark = false,
                        enableAnimation = uiState.animationsEnabled,
                        collapsible = true
                    )
                }

                // AMOUNT (PKR)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    SectionHeader(text = "AMOUNT (PKR)")
                    GlassTextField(
                        value = amount,
                        onValueChange = { amount = it.filter { c -> c.isDigit() } },
                        placeholder = "",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        testTag = "expense_amount_input"
                    )
                }

                // NOTE
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    SectionHeader(text = "NOTE")
                    GlassTextField(
                        value = note,
                        onValueChange = { note = it },
                        placeholder = "",
                        testTag = "expense_note_input"
                    )
                }
            }
        }

        // Add expense button
        PrimaryButton(
            text = "Add expense",
            onClick = {
                val amt = amount.filter { it.isDigit() }.toLongOrNull() ?: 0L
                if (amt > 0L) {
                    viewModel.recordExpense(selectedCategory, amt, note)
                    amount = ""
                    note = ""
                }
            },
            enableAnimation = uiState.animationsEnabled,
            softPulse = true,
            testTag = "add_expense_button"
        )

        if (uiState.expenses.isNotEmpty()) {
            SectionHeader(text = "RECENT EXPENSES (${uiState.expenses.size})")
            uiState.expenses.forEachIndexed { idx, exp ->
                StaggeredEntranceBox(index = idx.coerceAtMost(6), enabled = uiState.animationsEnabled) {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 18.dp,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = exp.category,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.txt
                                )
                                if (exp.note.isNotBlank()) {
                                    Text(
                                        text = exp.note,
                                        fontSize = 11.sp,
                                        color = colors.sub
                                    )
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "PKR ${com.example.ui.AppViewModel.formatPrice(exp.amount)}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.txt
                                )
                                SmallDeleteButton(
                                    onClick = { viewModel.deleteExpense(exp.id) },
                                    testTag = "delete_expense_${exp.id}"
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
