package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppScreen
import com.example.ui.components.ActionIconButton
import com.example.ui.components.ActionIconType
import com.example.ui.components.ChevronRightIcon
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SwitchCircleButton
import com.example.ui.theme.LocalAppColors

@Composable
fun MoreScreen(
    animationsEnabled: Boolean,
    onBackClick: () -> Unit,
    onNavigate: (AppScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 24.dp, bottom = 104.dp),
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
                testTag = "more_back_button"
            )

            Column {
                Text(
                    text = "More",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.txt,
                    lineHeight = 24.sp
                )
                Text(
                    text = "Quick tools, records & shop settings",
                    fontSize = 11.sp,
                    color = colors.sub,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }

        // 4 Shortcut Icons Card
        GlassCard(
            cornerRadius = 26.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ActionIconButton(
                    label = "Stock",
                    iconType = ActionIconType.STOCK,
                    onClick = { onNavigate(AppScreen.STOCK) },
                    enableAnimation = animationsEnabled
                )
                ActionIconButton(
                    label = "Customers",
                    iconType = ActionIconType.CUSTOMERS,
                    onClick = { onNavigate(AppScreen.CUSTOMERS) },
                    enableAnimation = animationsEnabled
                )
                ActionIconButton(
                    label = "Payment",
                    iconType = ActionIconType.PAYMENT,
                    onClick = { onNavigate(AppScreen.PAYMENT) },
                    enableAnimation = animationsEnabled
                )
                ActionIconButton(
                    label = "Expenses",
                    iconType = ActionIconType.EXPENSES,
                    onClick = { onNavigate(AppScreen.EXPENSES) },
                    enableAnimation = animationsEnabled
                )
            }
        }

        SectionHeader(text = "SHOP OPERATIONS")

        MoreMenuRow(
            title = "Buy a Phone",
            subtitle = "Add box pack or used phone to stock",
            accentColor = Color(0xFF10B981),
            onClick = { onNavigate(AppScreen.BUY) },
            testTag = "more_item_buy"
        )

        MoreMenuRow(
            title = "Customers & Suppliers",
            subtitle = "Track receivables and payables",
            accentColor = Color(0xFF3B82F6),
            onClick = { onNavigate(AppScreen.CUSTOMERS) },
            testTag = "more_item_customers"
        )

        MoreMenuRow(
            title = "Record Payment",
            subtitle = "Log money received or paid",
            accentColor = Color(0xFFF59E0B),
            onClick = { onNavigate(AppScreen.PAYMENT) },
            testTag = "more_item_payment"
        )

        MoreMenuRow(
            title = "Shop Expenses",
            subtitle = "Manage rent, salaries, and daily bills",
            accentColor = Color(0xFFEC4899),
            onClick = { onNavigate(AppScreen.EXPENSES) },
            testTag = "more_item_expenses"
        )

        MoreMenuRow(
            title = "Shop Settings",
            subtitle = "Profile, light/dark mode & animations",
            accentColor = Color(0xFF6366F1),
            onClick = { onNavigate(AppScreen.SETTINGS) },
            testTag = "more_item_settings"
        )
    }
}

@Composable
private fun MoreMenuRow(
    title: String,
    subtitle: String,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    val colors = LocalAppColors.current
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp,
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        testTag = testTag
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(accentColor)
                        .border(1.dp, Color.White.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                )
                Column {
                    Text(
                        text = title,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.txt
                    )
                    Text(
                        text = subtitle,
                        fontSize = 11.sp,
                        color = colors.sub
                    )
                }
            }
            ChevronRightIcon(color = colors.ac)
        }
    }
}
