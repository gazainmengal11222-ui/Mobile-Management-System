package com.example.ui.screens

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.model.AppScreen
import com.example.model.StockItem
import com.example.ui.AppUiState
import com.example.ui.AppViewModel
import com.example.ui.components.ActionIconButton
import com.example.ui.components.ActionIconType
import com.example.ui.components.ChevronRightIcon
import com.example.ui.components.FullScreenPhotoDialog
import com.example.ui.components.GlassActionButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassTextField
import com.example.ui.components.MiniButton
import com.example.ui.components.PrimaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StaggeredEntranceBox
import com.example.ui.components.StatusBadgeCard
import com.example.ui.components.SwitchCircleButton
import com.example.ui.components.rememberAnimatedInt
import com.example.ui.components.rememberAnimatedLong
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.SohailPalette
import com.example.ui.theme.SohailTheme

@Composable
fun HomeScreen(
    uiState: AppUiState,
    viewModel: AppViewModel,
    modifier: Modifier = Modifier
) {
    val colors = SohailTheme.colors
    val scrollState = rememberScrollState()

    // Calculated metrics + rolling number counters
    val totalStockValue = uiState.stockItems.sumOf { it.price }
    val totalStockCount = uiState.stockItems.size
    val stockNote = if (totalStockCount > 0) "In stock" else "No stock"

    val animatedProfit = rememberAnimatedLong(uiState.totalProfit, enabled = uiState.animationsEnabled)
    val animatedSales = rememberAnimatedLong(uiState.totalSales, enabled = uiState.animationsEnabled)
    val animatedBought = rememberAnimatedLong(uiState.totalBought, enabled = uiState.animationsEnabled)
    val animatedStockValue = rememberAnimatedLong(totalStockValue, enabled = uiState.animationsEnabled)
    val animatedSalesCount = rememberAnimatedInt(uiState.salesCount, enabled = uiState.animationsEnabled)
    val animatedStockCount = rememberAnimatedInt(totalStockCount, enabled = uiState.animationsEnabled)

    val cPta = uiState.stockItems.count { it.sim == "PTA Approved" }
    val cNon = uiState.stockItems.count { it.sim == "Non-PTA" }
    val cJv = uiState.stockItems.count { it.sim == "JV" }
    val cSimLocked = uiState.stockItems.count { it.sim.equals("SIM Locked", ignoreCase = true) }
    val cCpid = uiState.stockItems.count { it.sim.equals("CPID", ignoreCase = true) }
    val cPunch = uiState.stockItems.count { it.sim.equals("Punch", ignoreCase = true) }
    val cActive = uiState.stockItems.count { it.sim.equals("Active", ignoreCase = true) }
    val cNonActive = uiState.stockItems.count { it.sim.equals("Non Active", ignoreCase = true) }
    val cSimWorking = uiState.stockItems.count { it.sim.equals("SIM Working", ignoreCase = true) }

    // Theme spin animation
    val animatedSpin by animateFloatAsState(
        targetValue = uiState.spinDegrees,
        animationSpec = if (uiState.animationsEnabled) tween(durationMillis = 700) else tween(0),
        label = "themeSpin"
    )

    // Rename Shop & Slogan Dialog state (triggered ONLY when clicking Sohail Mobile Zone title)
    var showRenameShopDialog by remember { mutableStateOf(false) }
    var draftShopName by remember { mutableStateOf(uiState.shopProfile.name) }
    var draftShopSlogan by remember { mutableStateOf(uiState.shopProfile.tag) }

    // In Stock dropdown expand/collapse state ("View All")
    var isInStockExpanded by remember { mutableStateOf(false) }
    var viewingHomeStockItem by remember { mutableStateOf<StockItem?>(null) }
    var homePreviewPhotoUri by remember { mutableStateOf<String?>(null) }
    val viewAllChevronRotation by animateFloatAsState(
        targetValue = if (isInStockExpanded) 180f else 0f,
        animationSpec = if (uiState.animationsEnabled) spring(stiffness = Spring.StiffnessMedium) else tween(0),
        label = "viewAllChevron"
    )

    // Logo Zoom State & Modal Controls
    var showLogoZoomDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val customLogoBitmap = remember(uiState.customLogoUri) {
        uiState.customLogoUri?.let { uriStr ->
            try {
                val uri = Uri.parse(uriStr)
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)?.asImageBitmap()
                }
            } catch (e: Exception) {
                null
            }
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.updateLogoUri(uri.toString())
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            // Header Row (Staggered Entrance 0)
            StaggeredEntranceBox(index = 0, enabled = uiState.animationsEnabled) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Logo Glass Container
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .shadow(
                            elevation = 6.dp,
                            shape = RoundedCornerShape(14.dp),
                            ambientColor = Color(0x66FFAA00),
                            spotColor = Color(0x66FFAA00)
                        )
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(colors.gA, colors.gB),
                                start = Offset(0f, 0f),
                                end = Offset(48f, 48f)
                            )
                        )
                        .border(
                            width = 1.2.dp,
                            brush = Brush.linearGradient(
                                listOf(
                                    Color(0xFFF5A623).copy(alpha = 0.8f),
                                    colors.bd
                                )
                            ),
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable {
                            showLogoZoomDialog = true
                        }
                        .testTag("shop_logo_button"),
                    contentAlignment = Alignment.Center
                ) {
                    val logoScaleMode = if (uiState.settings.logoFitToContainer) ContentScale.Fit else ContentScale.Crop
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(14.dp))
                            .graphicsLayer {
                                scaleX = uiState.settings.logoScale
                                scaleY = uiState.settings.logoScale
                                translationX = uiState.settings.logoOffsetX * 0.24f
                                translationY = uiState.settings.logoOffsetY * 0.24f
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (customLogoBitmap != null) {
                            Image(
                                bitmap = customLogoBitmap,
                                contentDescription = "Sohail Mobile Zone logo",
                                contentScale = logoScaleMode,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(14.dp))
                            )
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.ic_shop_logo),
                                contentDescription = "Sohail Mobile Zone logo",
                                contentScale = logoScaleMode,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(14.dp))
                            )
                        }
                    }

                    // Glass top specular sheen
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(22.dp)
                            .align(Alignment.TopCenter)
                            .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.White.copy(alpha = if (uiState.isDarkTheme) 0.16f else 0.32f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                }

                // Shop Name & Tagline - Click ONLY opens Rename Shop & Slogan Dialog
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            draftShopName = uiState.shopProfile.name
                            draftShopSlogan = uiState.shopProfile.tag
                            showRenameShopDialog = true
                        }
                        .testTag("shop_title_button")
                ) {
                    Text(
                        text = uiState.shopProfile.name,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 19.sp,
                        color = colors.txt,
                        fontFamily = FontFamily.SansSerif
                    )
                    Text(
                        text = uiState.shopProfile.tag,
                        fontSize = 10.sp,
                        color = colors.sub,
                        fontFamily = FontFamily.SansSerif,
                        modifier = Modifier.padding(top = 3.dp)
                    )
                    Box(
                        modifier = Modifier
                            .padding(top = 3.dp)
                            .size(width = 34.dp, height = 2.dp)
                            .clip(RoundedCornerShape(1.dp))
                            .background(Color(0xFFF5A623))
                    )
                }

                // Theme Switch Button - Directly toggles Light/Dark mode
                SwitchCircleButton(
                    onClick = { viewModel.toggleTheme() },
                    rotation = animatedSpin,
                    modifier = Modifier.testTag("theme_toggle_button")
                ) {
                    if (!uiState.isDarkTheme) {
                        // Sun icon
                        Canvas(modifier = Modifier.size(17.dp)) {
                            val strokeColor = Color(0xFFF59E0B)
                            val s = size.width / 24f
                            drawCircle(
                                color = strokeColor,
                                radius = 4f * s,
                                center = Offset(12f * s, 12f * s),
                                style = Stroke(width = 2.dp.toPx())
                            )
                            // Rays
                            val rays = listOf(
                                Offset(12f * s, 3f * s) to Offset(12f * s, 5f * s),
                                Offset(12f * s, 19f * s) to Offset(12f * s, 21f * s),
                                Offset(3f * s, 12f * s) to Offset(5f * s, 12f * s),
                                Offset(19f * s, 12f * s) to Offset(21f * s, 12f * s),
                                Offset(5.6f * s, 5.6f * s) to Offset(7f * s, 7f * s),
                                Offset(17f * s, 17f * s) to Offset(18.4f * s, 18.4f * s),
                                Offset(5.6f * s, 18.4f * s) to Offset(7f * s, 17f * s),
                                Offset(17f * s, 7f * s) to Offset(18.4f * s, 5.6f * s)
                            )
                            rays.forEach { (p1, p2) ->
                                drawLine(
                                    color = strokeColor,
                                    start = p1,
                                    end = p2,
                                    strokeWidth = 2.dp.toPx(),
                                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                                )
                            }
                        }
                    } else {
                        // Teardrop icon matching Photoshop dark mode
                        Canvas(modifier = Modifier.size(17.dp)) {
                            val strokeColor = colors.ac
                            val s = size.width / 24f
                            val path = Path().apply {
                                moveTo(12f * s, 4f * s)
                                cubicTo(16.5f * s, 8.5f * s, 18f * s, 12f * s, 18f * s, 14.5f * s)
                                cubicTo(18f * s, 18f * s, 15.3f * s, 20.5f * s, 12f * s, 20.5f * s)
                                cubicTo(8.7f * s, 20.5f * s, 6f * s, 18f * s, 6f * s, 14.5f * s)
                                cubicTo(6f * s, 12f * s, 7.5f * s, 8.5f * s, 12f * s, 4f * s)
                                close()
                            }
                            drawPath(
                                path = path,
                                color = strokeColor,
                                style = Stroke(width = 2.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
                            )
                        }
                    }
                }
            }
            }

            // TOTAL PROFIT Card (Staggered Entrance 1)
            StaggeredEntranceBox(index = 1, enabled = uiState.animationsEnabled) {
            GlassCard(
                cornerRadius = 28.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    if (uiState.isDarkTheme) {
                        Image(
                            painter = painterResource(id = R.drawable.bg_dark_hero_phones),
                            contentDescription = null,
                            contentScale = ContentScale.FillHeight,
                            modifier = Modifier
                                .height(128.dp)
                                .align(Alignment.TopEnd)
                                .clip(RoundedCornerShape(topEnd = 28.dp))
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 12.dp)
                    ) {
                        // Header: Left-Aligned Profit (both light & dark mode)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Canvas(modifier = Modifier.size(13.dp)) {
                                val path = Path().apply {
                                    moveTo(2f, 15f)
                                    lineTo(7f, 10f)
                                    lineTo(11f, 13f)
                                    lineTo(18f, 5f)
                                    moveTo(14f, 5f)
                                    lineTo(18f, 5f)
                                    lineTo(18f, 9f)
                                }
                                drawPath(
                                    path = path,
                                    color = if (uiState.isDarkTheme) colors.sub else colors.b5,
                                    style = Stroke(width = 2.2f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                                )
                            }
                            Text(
                                text = "TOTAL PROFIT",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.3.sp,
                                color = colors.sub,
                                fontFamily = FontFamily.SansSerif
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(top = 6.dp, bottom = 4.dp)
                        ) {
                            Text(
                                text = "PKR",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.sub,
                                fontFamily = FontFamily.SansSerif,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                            Text(
                                text = AppViewModel.formatCompactPrice(animatedProfit),
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 38.sp,
                                color = colors.txt,
                                fontFamily = FontFamily.SansSerif,
                                style = androidx.compose.ui.text.TextStyle(
                                    platformStyle = androidx.compose.ui.text.PlatformTextStyle(
                                        includeFontPadding = false
                                    )
                                )
                            )
                        }

                        // Divider line
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 5.dp)
                                .height(1.dp)
                                .background(colors.bd.copy(alpha = 0.5f))
                        )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // SALES (compact formatted, e.g. 150k instead of 150,000)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "SALES",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.14.sp,
                                color = colors.sub,
                                fontFamily = FontFamily.SansSerif
                            )
                            Text(
                                text = "PKR ${AppViewModel.formatCompactPrice(animatedSales)}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.txt,
                                fontFamily = FontFamily.SansSerif,
                                modifier = Modifier.padding(top = 3.dp)
                            )
                            Text(
                                text = "$animatedSalesCount deals",
                                fontSize = 9.5.sp,
                                color = colors.sub,
                                fontFamily = FontFamily.SansSerif
                            )
                        }

                        // BOUGHT (non-interactive dashboard statistic)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(vertical = 2.dp)
                        ) {
                            Text(
                                text = "BOUGHT",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.14.sp,
                                color = colors.sub,
                                fontFamily = FontFamily.SansSerif
                            )
                            Text(
                                text = "PKR ${AppViewModel.formatCompactPrice(animatedBought)}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.txt,
                                fontFamily = FontFamily.SansSerif,
                                modifier = Modifier.padding(top = 3.dp)
                            )
                            Text(
                                text = "$animatedStockCount phones",
                                fontSize = 9.5.sp,
                                color = colors.sub,
                                fontFamily = FontFamily.SansSerif
                            )
                        }

                        // STOCK VALUE (non-interactive dashboard statistic)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(vertical = 2.dp)
                        ) {
                            Text(
                                text = "STOCK VALUE",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.14.sp,
                                color = colors.sub,
                                fontFamily = FontFamily.SansSerif
                            )
                            Text(
                                text = "PKR ${AppViewModel.formatCompactPrice(animatedStockValue)}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.txt,
                                fontFamily = FontFamily.SansSerif,
                                modifier = Modifier.padding(top = 3.dp)
                            )
                            Text(
                                text = stockNote,
                                fontSize = 9.5.sp,
                                color = colors.sub,
                                fontFamily = FontFamily.SansSerif
                            )
                        }
                    }
                }
            }
        }
        }

            // Main Action Buttons: Buy (Golden Sun Accent) on left, Sell (Distinct Primary) on right (Staggered Entrance 2)
            StaggeredEntranceBox(index = 2, enabled = uiState.animationsEnabled) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Buy button (Customer's Green Accent) with pulsing aura & glass shimmer sweep
                Box(modifier = Modifier.weight(1f)) {
                    PrimaryButton(
                        text = "Buy",
                        onClick = { viewModel.navigateTo(AppScreen.BUY) },
                        enableAnimation = uiState.animationsEnabled,
                        softPulse = true,
                        gradientColors = listOf(Color(0xFF1EC881), Color(0xFF10B981)),
                        shadowColor = Color(0x6610B981),
                        textColor = Color.White,
                        chevronColor = Color.White,
                        leadingIcon = {
                            // Cart icon
                            Canvas(modifier = Modifier.size(16.dp)) {
                                val s = size.width / 24f
                                val strokeColor = Color.White
                                val path = Path().apply {
                                    moveTo(3f * s, 4f * s)
                                    lineTo(5.5f * s, 4f * s)
                                    lineTo(7.5f * s, 14f * s)
                                    lineTo(17.5f * s, 14f * s)
                                    lineTo(19.5f * s, 7f * s)
                                    lineTo(7f * s, 7f * s)
                                }
                                drawPath(path, color = strokeColor, style = Stroke(width = 1.9.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round))
                                drawCircle(color = strokeColor, radius = 1.3f * s, center = Offset(9f * s, 19f * s))
                                drawCircle(color = strokeColor, radius = 1.3f * s, center = Offset(17f * s, 19f * s))
                            }
                        },
                        modifier = Modifier.testTag("buy_button")
                    )
                }

                // Sell button (Non-PTA Red Accent) with pulsing aura & glass shimmer sweep
                Box(modifier = Modifier.weight(1f)) {
                    PrimaryButton(
                        text = "Sell",
                        onClick = { viewModel.navigateTo(AppScreen.SELL) },
                        enableAnimation = uiState.animationsEnabled,
                        softPulse = true,
                        gradientColors = listOf(Color(0xFFFB5F7E), Color(0xFFD92D52)),
                        shadowColor = Color(0x66FB5F7E),
                        textColor = Color.White,
                        chevronColor = Color.White,
                        leadingIcon = {
                            // Tag icon
                            Canvas(modifier = Modifier.size(16.dp)) {
                                val s = size.width / 24f
                                val path = Path().apply {
                                    moveTo(3f * s, 12f * s)
                                    lineTo(3f * s, 4f * s)
                                    lineTo(11f * s, 4f * s)
                                    lineTo(21f * s, 14f * s)
                                    lineTo(13f * s, 22f * s)
                                    close()
                                }
                                drawPath(path, color = Color.White, style = Stroke(width = 1.9.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round))
                                drawCircle(color = Color.White, radius = 1.3f * s, center = Offset(7.5f * s, 8.5f * s))
                            }
                        },
                        modifier = Modifier.testTag("sell_button")
                    )
                }
            }
            }

            // 4 Shortcut Buttons Card (.g with 4 columns: Stock, Customers, Payment, Expenses) (Staggered Entrance 3)
            StaggeredEntranceBox(index = 3, enabled = uiState.animationsEnabled) {
            GlassCard(
                cornerRadius = 26.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ActionIconButton(
                        label = "Stock",
                        iconType = ActionIconType.STOCK,
                        onClick = { viewModel.navigateTo(AppScreen.STOCK) },
                        enableAnimation = uiState.animationsEnabled
                    )
                    ActionIconButton(
                        label = "Customers",
                        iconType = ActionIconType.CUSTOMERS,
                        onClick = { viewModel.navigateTo(AppScreen.CUSTOMERS) },
                        enableAnimation = uiState.animationsEnabled
                    )
                    ActionIconButton(
                        label = "Payment",
                        iconType = ActionIconType.PAYMENT,
                        onClick = { viewModel.navigateTo(AppScreen.PAYMENT) },
                        enableAnimation = uiState.animationsEnabled
                    )
                    ActionIconButton(
                        label = "Expenses",
                        iconType = ActionIconType.EXPENSES,
                        onClick = { viewModel.navigateTo(AppScreen.EXPENSES) },
                        enableAnimation = uiState.animationsEnabled
                    )
                }
            }
            }

            // Unified IN STOCK Card with "View All" dropdown on the right (Staggered Entrance 4)
            StaggeredEntranceBox(index = 4, enabled = uiState.animationsEnabled) {
            GlassCard(
                cornerRadius = 24.dp,
                enableTapAnimation = false,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("in_stock_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    // Header: IN STOCK on the left/center and clickable "View All" on the right
                    Box(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    viewModel.updateStockFilter("All")
                                    viewModel.navigateTo(AppScreen.STOCK)
                                }
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Canvas(modifier = Modifier.size(14.dp)) {
                                val s = size.width / 24f
                                val barColor = Color(0xFFF5A623)
                                drawLine(barColor, Offset(5f * s, 20f * s), Offset(5f * s, 14f * s), 2.4.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
                                drawLine(barColor, Offset(12f * s, 20f * s), Offset(12f * s, 9f * s), 2.4.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
                                drawLine(barColor, Offset(19f * s, 20f * s), Offset(19f * s, 4f * s), 2.4.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "IN STOCK ($animatedStockCount)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.3.sp,
                                color = colors.sub,
                                fontFamily = FontFamily.SansSerif
                            )
                        }

                        // "View All" clickable dropdown trigger on the right
                        Row(
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { isInStockExpanded = !isInStockExpanded }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                .testTag("in_stock_view_all_button"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "View All",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.ac,
                                fontFamily = FontFamily.SansSerif
                            )
                            Canvas(
                                modifier = Modifier
                                    .size(12.dp)
                                    .rotate(viewAllChevronRotation)
                            ) {
                                val path = Path().apply {
                                    moveTo(size.width * 0.2f, size.height * 0.35f)
                                    lineTo(size.width * 0.5f, size.height * 0.68f)
                                    lineTo(size.width * 0.8f, size.height * 0.35f)
                                }
                                drawPath(
                                    path = path,
                                    color = colors.ac,
                                    style = Stroke(
                                        width = 2.dp.toPx(),
                                        cap = androidx.compose.ui.graphics.StrokeCap.Round
                                    )
                                )
                            }
                        }
                    }

                    // Divider line under IN STOCK
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(colors.bd.copy(alpha = 0.5f))
                    )

                    // Always Visible Row 1: PTA, NON-PTA, JV
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        StatusBadgeCard(
                            dotColor = SohailPalette.DotPta,
                            title = "PTA",
                            count = "$cPta",
                            modifier = Modifier.weight(1f),
                            onClick = {
                                viewModel.updateStockFilter("PTA")
                                viewModel.navigateTo(AppScreen.STOCK)
                            },
                            enableAnimation = uiState.animationsEnabled
                        )
                        StatusBadgeCard(
                            dotColor = SohailPalette.DotNonPta,
                            title = "NON-PTA",
                            count = "$cNon",
                            modifier = Modifier.weight(1f),
                            onClick = {
                                viewModel.updateStockFilter("Non-PTA")
                                viewModel.navigateTo(AppScreen.STOCK)
                            },
                            enableAnimation = uiState.animationsEnabled
                        )
                        StatusBadgeCard(
                            dotColor = SohailPalette.DotJv,
                            title = "JV",
                            count = "$cJv",
                            modifier = Modifier.weight(1f),
                            onClick = {
                                viewModel.updateStockFilter("JV")
                                viewModel.navigateTo(AppScreen.STOCK)
                            },
                            enableAnimation = uiState.animationsEnabled
                        )
                    }

                    // Expandable Dropdown Rows when clicking "View All": SIM LOCKED, CPID, PUNCH, ACTIVE, NON-ACTIVE, SIM WORKING
                    AnimatedVisibility(
                        visible = isInStockExpanded,
                        enter = if (uiState.animationsEnabled) {
                            expandVertically(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) +
                                    fadeIn(animationSpec = tween(200))
                        } else {
                            expandVertically(animationSpec = tween(0))
                        },
                        exit = if (uiState.animationsEnabled) {
                            shrinkVertically(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) +
                                    fadeOut(animationSpec = tween(150))
                        } else {
                            shrinkVertically(animationSpec = tween(0))
                        }
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            // Row 2 (SIM LOCKED, CPID, PUNCH)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                StatusBadgeCard(
                                    dotColor = SohailPalette.DotSimLocked,
                                    title = "SIM LOCKED",
                                    count = "$cSimLocked",
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        viewModel.updateStockFilter("SIM Locked")
                                        viewModel.navigateTo(AppScreen.STOCK)
                                    },
                                    enableAnimation = uiState.animationsEnabled
                                )
                                StatusBadgeCard(
                                    dotColor = SohailPalette.DotCpid,
                                    title = "CPID",
                                    count = "$cCpid",
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        viewModel.updateStockFilter("CPID")
                                        viewModel.navigateTo(AppScreen.STOCK)
                                    },
                                    enableAnimation = uiState.animationsEnabled
                                )
                                StatusBadgeCard(
                                    dotColor = SohailPalette.DotPunch,
                                    title = "PUNCH",
                                    count = "$cPunch",
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        viewModel.updateStockFilter("Punch")
                                        viewModel.navigateTo(AppScreen.STOCK)
                                    },
                                    enableAnimation = uiState.animationsEnabled
                                )
                            }

                            // Row 3 (ACTIVE, NON-ACTIVE, SIM WORKING)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                StatusBadgeCard(
                                    dotColor = SohailPalette.DotActive,
                                    title = "ACTIVE",
                                    count = "$cActive",
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        viewModel.updateStockFilter("Active")
                                        viewModel.navigateTo(AppScreen.STOCK)
                                    },
                                    enableAnimation = uiState.animationsEnabled
                                )
                                StatusBadgeCard(
                                    dotColor = SohailPalette.DotNonActive,
                                    title = "NON-ACTIVE",
                                    count = "$cNonActive",
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        viewModel.updateStockFilter("Non Active")
                                        viewModel.navigateTo(AppScreen.STOCK)
                                    },
                                    enableAnimation = uiState.animationsEnabled
                                )
                                StatusBadgeCard(
                                    dotColor = SohailPalette.DotSimWorking,
                                    title = "SIM WORKING",
                                    count = "$cSimWorking",
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        viewModel.updateStockFilter("SIM Working")
                                        viewModel.navigateTo(AppScreen.STOCK)
                                    },
                                    enableAnimation = uiState.animationsEnabled
                                )
                            }
                        }
                    }
                }
            }
            }
        }

        if (homePreviewPhotoUri != null) {
            FullScreenPhotoDialog(
                photoUri = homePreviewPhotoUri!!,
                onDismiss = { homePreviewPhotoUri = null }
            )
        }

        // Dedicated Rename Shop & Slogan Dialog (ONLY renames shop name and slogan)
        if (showRenameShopDialog) {
            Dialog(onDismissRequest = { showRenameShopDialog = false }) {
                GlassCard(
                    cornerRadius = 26.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Rename Shop & Slogan",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.txt,
                            fontFamily = InterFontFamily
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            SectionHeader(text = "SHOP NAME")
                            GlassTextField(
                                value = draftShopName,
                                onValueChange = { draftShopName = it },
                                placeholder = "Sohail Mobile Zone",
                                testTag = "rename_shop_name_input"
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            SectionHeader(text = "SLOGAN")
                            GlassTextField(
                                value = draftShopSlogan,
                                onValueChange = { draftShopSlogan = it },
                                placeholder = "Box Pack & Used Mobile Seller",
                                testTag = "rename_shop_slogan_input"
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MiniButton(
                                text = "Cancel",
                                onClick = { showRenameShopDialog = false },
                                height = 42.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            PrimaryButton(
                                text = "Save",
                                onClick = {
                                    if (draftShopName.trim().isNotEmpty()) {
                                        viewModel.updateShopName(draftShopName.trim())
                                    }
                                    viewModel.updateShopTagline(draftShopSlogan.trim())
                                    showRenameShopDialog = false
                                },
                                showChevron = false,
                                height = 42.dp,
                                modifier = Modifier.width(110.dp),
                                testTag = "save_shop_rename_button"
                            )
                        }
                    }
                }
            }
        }

        // Glassmorphic Logo Adjustment & Management Dialog
        if (showLogoZoomDialog) {
            LogoAdjustmentDialog(
                uiState = uiState,
                viewModel = viewModel,
                onDismiss = { showLogoZoomDialog = false },
                onUploadClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
            )
        }
    }
}

@Composable
fun LogoAdjustmentDialog(
    uiState: AppUiState,
    viewModel: AppViewModel,
    onDismiss: () -> Unit,
    onUploadClick: () -> Unit
) {
    val colors = SohailTheme.colors
    val context = LocalContext.current
    val customLogoBitmap = remember(uiState.customLogoUri) {
        uiState.customLogoUri?.let { uriStr ->
            try {
                val uri = Uri.parse(uriStr)
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)?.asImageBitmap()
                }
            } catch (e: Exception) {
                null
            }
        }
    }

    var scale by remember(uiState.settings.logoScale) { mutableFloatStateOf(uiState.settings.logoScale) }
    var offsetX by remember(uiState.settings.logoOffsetX) { mutableFloatStateOf(uiState.settings.logoOffsetX) }
    var offsetY by remember(uiState.settings.logoOffsetY) { mutableFloatStateOf(uiState.settings.logoOffsetY) }
    var fitToContainer by remember(uiState.settings.logoFitToContainer) { mutableStateOf(uiState.settings.logoFitToContainer) }

    val animatedScale by animateFloatAsState(
        targetValue = scale,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "logoModalScale"
    )

    Dialog(onDismissRequest = onDismiss) {
        GlassCard(
            cornerRadius = 28.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "SHOP LOGO",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.12.sp,
                            color = colors.sub,
                            fontFamily = InterFontFamily
                        )
                        Text(
                            text = uiState.shopProfile.name,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.txt,
                            fontFamily = InterFontFamily
                        )
                    }
                    SwitchCircleButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Canvas(modifier = Modifier.size(14.dp)) {
                            val strokeW = 2.dp.toPx()
                            drawLine(colors.txt, Offset(2f, 2f), Offset(size.width - 2f, size.height - 2f), strokeW, androidx.compose.ui.graphics.StrokeCap.Round)
                            drawLine(colors.txt, Offset(size.width - 2f, 2f), Offset(2f, size.height - 2f), strokeW, androidx.compose.ui.graphics.StrokeCap.Round)
                        }
                    }
                }

                // Logo container with pinch-to-zoom & drag-to-reposition gestures
                Box(
                    modifier = Modifier
                        .size(196.dp)
                        .shadow(
                            elevation = 14.dp,
                            shape = RoundedCornerShape(26.dp),
                            ambientColor = Color(0x66FFAA00),
                            spotColor = Color(0x66FFAA00)
                        )
                        .clip(RoundedCornerShape(26.dp))
                        .background(
                            Brush.linearGradient(listOf(colors.gA, colors.gB))
                        )
                        .border(
                            width = 1.8.dp,
                            brush = Brush.linearGradient(
                                listOf(Color(0xFFF5A623), colors.bd)
                            ),
                            shape = RoundedCornerShape(26.dp)
                        )
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                val newScale = (scale * zoom).coerceIn(0.5f, 3.0f)
                                val newOffsetX = (offsetX + pan.x).coerceIn(-100f, 100f)
                                val newOffsetY = (offsetY + pan.y).coerceIn(-100f, 100f)
                                scale = newScale
                                offsetX = newOffsetX
                                offsetY = newOffsetY
                                viewModel.updateLogoTransform(
                                    scale = newScale,
                                    offsetX = newOffsetX,
                                    offsetY = newOffsetY,
                                    fitToContainer = fitToContainer
                                )
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    val contentScale = if (fitToContainer) ContentScale.Fit else ContentScale.Crop
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(26.dp))
                            .graphicsLayer {
                                scaleX = animatedScale
                                scaleY = animatedScale
                                translationX = offsetX
                                translationY = offsetY
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (customLogoBitmap != null) {
                            Image(
                                bitmap = customLogoBitmap,
                                contentDescription = "Shop Logo Preview",
                                contentScale = contentScale,
                                modifier = Modifier
                                    .size(176.dp)
                                    .clip(RoundedCornerShape(20.dp))
                            )
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.ic_shop_logo),
                                contentDescription = "Shop Logo Preview",
                                contentScale = contentScale,
                                modifier = Modifier
                                    .size(176.dp)
                                    .clip(RoundedCornerShape(20.dp))
                            )
                        }
                    }

                    // Glass sheen
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp)
                            .align(Alignment.TopCenter)
                            .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.White.copy(alpha = if (uiState.isDarkTheme) 0.16f else 0.32f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                }

                // Current Zoom & Gesture Hint
                Text(
                    text = "Zoom: ${String.format(java.util.Locale.US, "%.2fx", scale)} · Pinch to resize, drag to reposition",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.sub,
                    fontFamily = InterFontFamily
                )

                // Row 1: Zoom Out (-) | Reset Size | Zoom In (+)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassActionButton(
                        text = "Zoom -",
                        showChevron = false,
                        height = 40.dp,
                        fontSize = 11.5.sp,
                        onClick = {
                            val next = (scale - 0.15f).coerceAtLeast(0.5f)
                            scale = next
                            viewModel.updateLogoTransform(scale = next, offsetX = offsetX, offsetY = offsetY, fitToContainer = fitToContainer)
                        },
                        modifier = Modifier.weight(1f)
                    )
                    GlassActionButton(
                        text = "Reset Size",
                        showChevron = false,
                        height = 40.dp,
                        fontSize = 11.5.sp,
                        onClick = {
                            scale = 1.0f
                            viewModel.updateLogoTransform(scale = 1.0f, offsetX = offsetX, offsetY = offsetY, fitToContainer = fitToContainer)
                        },
                        modifier = Modifier.weight(1f)
                    )
                    GlassActionButton(
                        text = "Zoom +",
                        showChevron = false,
                        height = 40.dp,
                        fontSize = 11.5.sp,
                        onClick = {
                            val next = (scale + 0.15f).coerceAtMost(3.0f)
                            scale = next
                            viewModel.updateLogoTransform(scale = next, offsetX = offsetX, offsetY = offsetY, fitToContainer = fitToContainer)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Row 2: Reposition Logo (Center) | Fit to Container
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassActionButton(
                        text = "Reposition Logo",
                        showChevron = false,
                        height = 40.dp,
                        fontSize = 11.5.sp,
                        onClick = {
                            offsetX = 0f
                            offsetY = 0f
                            viewModel.updateLogoTransform(scale = scale, offsetX = 0f, offsetY = 0f, fitToContainer = fitToContainer)
                        },
                        modifier = Modifier.weight(1f)
                    )
                    GlassActionButton(
                        text = if (fitToContainer) "Fit: ON" else "Fit to Container",
                        showChevron = false,
                        height = 40.dp,
                        fontSize = 11.5.sp,
                        onClick = {
                            val nextFit = !fitToContainer
                            fitToContainer = nextFit
                            scale = 1.0f
                            offsetX = 0f
                            offsetY = 0f
                            viewModel.updateLogoTransform(scale = 1.0f, offsetX = 0f, offsetY = 0f, fitToContainer = nextFit)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Action: Upload / Replace Logo + Remove Logo
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        PrimaryButton(
                            text = if (uiState.customLogoUri != null) "Replace Logo" else "Upload Logo",
                            showChevron = false,
                            height = 44.dp,
                            onClick = onUploadClick,
                            gradientColors = listOf(Color(0xFFF5A623), Color(0xFFD97706)),
                            shadowColor = Color(0x66F5A623)
                        )
                    }
                    if (uiState.customLogoUri != null) {
                        GlassActionButton(
                            text = "Remove Logo",
                            showChevron = false,
                            height = 44.dp,
                            fontSize = 12.sp,
                            onClick = {
                                scale = 1.0f
                                offsetX = 0f
                                offsetY = 0f
                                fitToContainer = false
                                viewModel.updateLogoUri(null)
                            },
                            modifier = Modifier.weight(0.85f)
                        )
                    }
                }
            }
        }
    }
}

