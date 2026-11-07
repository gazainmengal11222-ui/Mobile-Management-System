package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppScreen
import com.example.ui.AppViewModel
import com.example.ui.components.AppBackground
import com.example.ui.components.FloatingBottomDock
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassTextField
import com.example.ui.components.PrimaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.BuyScreen
import com.example.ui.screens.CustomersScreen
import com.example.ui.screens.ExpensesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MoreScreen
import com.example.ui.screens.PaymentScreen
import com.example.ui.screens.ReceiptsScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SellingScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StockScreen
import com.example.ui.theme.LocalAppColors
import com.example.ui.theme.SohailMobileZoneTheme

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.unit.IntOffset
import com.example.ui.components.SuccessCheckmarkBurstOverlay
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: AppViewModel = viewModel()
            remember(viewModel) {
                viewModel.initPersistence(applicationContext)
                true
            }
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            SohailMobileZoneTheme(
                darkTheme = uiState.isDarkTheme,
                animationsEnabled = uiState.animationsEnabled
            ) {
                AppBackground(
                    isDark = uiState.isDarkTheme,
                    animationsEnabled = uiState.animationsEnabled
                ) {
                    val lockBlur by animateDpAsState(
                        targetValue = if (uiState.settings.isAppLocked) 22.dp else 0.dp,
                        animationSpec = if (uiState.animationsEnabled) {
                            tween(durationMillis = 320, easing = FastOutSlowInEasing)
                        } else {
                            tween(durationMillis = 0)
                        },
                        label = "lockBlurRadius"
                    )

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 480.dp)
                                .statusBarsPadding()
                                .navigationBarsPadding()
                        ) {
                            BackHandler(enabled = uiState.currentScreen != AppScreen.HOME) {
                                viewModel.navigate(AppScreen.HOME)
                            }

                            // Main screen + dock layer (blurred into a soft frost when App Lock is active)
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .then(
                                        if (lockBlur > 0.dp) {
                                            Modifier.blur(lockBlur)
                                        } else {
                                            Modifier
                                        }
                                    )
                            ) {
                                if (uiState.animationsEnabled) {
                                    AnimatedContent(
                                        targetState = uiState.currentScreen,
                                        transitionSpec = {
                                            (fadeIn(animationSpec = tween(210, easing = FastOutSlowInEasing)) +
                                                scaleIn(
                                                    initialScale = 0.965f,
                                                    animationSpec = spring(
                                                        dampingRatio = 0.82f,
                                                        stiffness = 520f
                                                    )
                                                ) +
                                                slideInVertically(
                                                    animationSpec = spring(
                                                        dampingRatio = 0.82f,
                                                        stiffness = 520f
                                                    )
                                                ) { it / 18 }
                                                ).togetherWith(
                                                fadeOut(animationSpec = tween(140, easing = FastOutSlowInEasing))
                                            )
                                        },
                                        label = "screen_transition",
                                        modifier = Modifier.fillMaxSize()
                                    ) { screen ->
                                        ScreenContent(screen = screen, viewModel = viewModel)
                                    }
                                } else {
                                    AnimatedContent(
                                        targetState = uiState.currentScreen,
                                        transitionSpec = {
                                            EnterTransition.None.togetherWith(ExitTransition.None)
                                        },
                                        label = "screen_transition_noanim",
                                        modifier = Modifier.fillMaxSize()
                                    ) { screen ->
                                        ScreenContent(screen = screen, viewModel = viewModel)
                                    }
                                }

                                FloatingBottomDock(
                                    currentScreen = uiState.currentScreen,
                                    onNavigate = viewModel::navigate,
                                    animationsEnabled = uiState.animationsEnabled,
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(horizontal = 16.dp)
                                        .padding(bottom = 12.dp)
                                )
                            }

                            // Smooth scale-in / scale-out App PIN Lock Overlay with error shake
                            AnimatedVisibility(
                                visible = uiState.settings.isAppLocked,
                                enter = fadeIn(tween(240)) + scaleIn(
                                    initialScale = 0.92f,
                                    animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMedium)
                                ),
                                exit = fadeOut(tween(260)) + scaleOut(
                                    targetScale = 1.12f,
                                    animationSpec = tween(260, easing = FastOutSlowInEasing)
                                )
                            ) {
                                AppPinLockOverlay(
                                    shopName = uiState.shopProfile.name,
                                    expectedPin = uiState.settings.pinCode,
                                    animationsEnabled = uiState.animationsEnabled,
                                    onUnlocked = {
                                        viewModel.updateSettings { it.copy(isAppLocked = false) }
                                    }
                                )
                            }

                            // Celebratory Checkmark Burst Overlay on Buy, Sell, Payment, or Expense
                            SuccessCheckmarkBurstOverlay(
                                message = uiState.successBurstMessage,
                                onDismiss = viewModel::dismissSuccessBurst
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppPinLockOverlay(
    shopName: String,
    expectedPin: String,
    animationsEnabled: Boolean = true,
    onUnlocked: () -> Unit
) {
    var enteredPin by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }
    val cardShape = androidx.compose.foundation.shape.RoundedCornerShape(28.dp)
    val shakeOffset = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    val triggerErrorShake: () -> Unit = {
        if (animationsEnabled) {
            scope.launch {
                val keyframes = listOf(-20f, 20f, -15f, 15f, -10f, 10f, -5f, 5f, 0f)
                for (target in keyframes) {
                    shakeOffset.animateTo(
                        targetValue = target,
                        animationSpec = spring(dampingRatio = 0.45f, stiffness = 900f)
                    )
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                androidx.compose.ui.graphics.Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0F172A).copy(alpha = 0.26f),
                        Color(0xFF1E1B4B).copy(alpha = 0.34f),
                        Color(0xFF0F172A).copy(alpha = 0.30f)
                    )
                )
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        // Glossy, Frosted, Translucent Glass Card with horizontal spring shake on error
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                .shadow(
                    elevation = 24.dp,
                    shape = cardShape,
                    ambientColor = Color(0x55102A70),
                    spotColor = Color(0x661A5CFF)
                )
                .clip(cardShape)
                .background(
                    androidx.compose.ui.graphics.Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.62f),
                            Color(0xFFEEF3FF).copy(alpha = 0.46f),
                            Color.White.copy(alpha = 0.54f)
                        ),
                        start = androidx.compose.ui.geometry.Offset(0f, 0f),
                        end = androidx.compose.ui.geometry.Offset(900f, 900f)
                    )
                )
                .border(
                    width = 1.5.dp,
                    brush = androidx.compose.ui.graphics.Brush.linearGradient(
                        colors = listOf(
                            if (errorText != null) Color(0xFFEF4444) else Color.White.copy(alpha = 0.95f),
                            Color.White.copy(alpha = 0.45f),
                            if (errorText != null) Color(0xFFF87171) else Color(0xFF93C5FD).copy(alpha = 0.55f)
                        ),
                        start = androidx.compose.ui.geometry.Offset(0f, 0f),
                        end = androidx.compose.ui.geometry.Offset(800f, 800f)
                    ),
                    shape = cardShape
                )
        ) {
            // Top Glossy Specular Reflection Sheen
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                    .background(
                        androidx.compose.ui.graphics.Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.52f),
                                Color.White.copy(alpha = 0.14f),
                                Color.Transparent
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "APP LOCKED",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp,
                    color = Color(0xFF246BFD)
                )
                Text(
                    text = shopName,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF111827)
                )
                Text(
                    text = "Enter your password",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1F2937)
                )

                // Frosted Glass Input Field with Dark Grey / Black PIN text + Error Border highlight
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset { IntOffset((shakeOffset.value * 0.45f).roundToInt(), 0) }
                        .height(48.dp)
                        .clip(androidx.compose.foundation.shape.RoundedCornerShape(15.dp))
                        .background(
                            androidx.compose.ui.graphics.Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.54f),
                                    Color(0xFFE2E8F0).copy(alpha = 0.42f)
                                )
                            )
                        )
                        .border(
                            width = if (errorText != null) 1.8.dp else 1.2.dp,
                            brush = androidx.compose.ui.graphics.Brush.linearGradient(
                                colors = if (errorText != null) {
                                    listOf(Color(0xFFEF4444), Color(0xFFF87171))
                                } else {
                                    listOf(
                                        Color.White.copy(alpha = 0.90f),
                                        Color.White.copy(alpha = 0.45f)
                                    )
                                }
                            ),
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(15.dp)
                        )
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (enteredPin.isEmpty()) {
                        Text(
                            text = "Enter PIN",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF1F2937)
                        )
                    }
                    androidx.compose.foundation.text.BasicTextField(
                        value = enteredPin,
                        onValueChange = {
                            enteredPin = it.filter { c -> c.isDigit() }.take(6)
                            errorText = null
                        },
                        textStyle = androidx.compose.ui.text.TextStyle(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF111827)
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        cursorBrush = androidx.compose.ui.graphics.SolidColor(Color(0xFF246BFD)),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (errorText != null) {
                    Text(
                        text = errorText!!,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFDC2626)
                    )
                }

                PrimaryButton(
                    text = "Unlock App",
                    onClick = {
                        if (enteredPin == expectedPin) {
                            onUnlocked()
                        } else {
                            errorText = "Incorrect PIN. Try again."
                            triggerErrorShake()
                        }
                    },
                    gradientColors = listOf(Color(0xFF246BFD), Color(0xFF0D47E6)),
                    shadowColor = Color(0x661A5CFF),
                    showChevron = false
                )
            }
        }
    }
}

@Composable
private fun ScreenContent(
    screen: AppScreen,
    viewModel: AppViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when (screen) {
        AppScreen.HOME -> {
            HomeScreen(
                uiState = uiState,
                viewModel = viewModel
            )
        }
        AppScreen.SELL -> {
            SellingScreen(
                uiState = uiState,
                viewModel = viewModel
            )
        }
        AppScreen.BUY -> {
            BuyScreen(
                uiState = uiState,
                viewModel = viewModel
            )
        }
        AppScreen.STOCK -> {
            val totalStockValue = uiState.stockItems.sumOf { it.price }
            StockScreen(
                stockItems = uiState.filteredStockItems,
                totalValueFormatted = AppViewModel.formatCompactPrice(totalStockValue),
                searchQuery = uiState.stockSearchQuery,
                onSearchChange = viewModel::updateStockSearch,
                selectedFilter = uiState.selectedStockFilter,
                onFilterSelect = viewModel::updateStockFilter,
                onBackClick = { viewModel.navigate(AppScreen.HOME) },
                onBuyPhoneClick = { viewModel.navigate(AppScreen.BUY) },
                onSellPhoneClick = viewModel::prefillSellFromStock,
                onDeleteStockItem = viewModel::deleteStockItem
            )
        }
        AppScreen.SEARCH -> {
            SearchScreen(
                uiState = uiState,
                onQueryChange = viewModel::updateGlobalSearchQuery,
                onStatusFilterSelect = viewModel::updateGlobalSearchStatusFilter,
                onFieldFilterSelect = viewModel::updateGlobalSearchFieldFilter,
                onBackClick = { viewModel.navigate(AppScreen.HOME) },
                onSellStockItem = viewModel::prefillSellFromStock,
                onDeleteStockItem = viewModel::deleteStockItem,
                onDeleteSoldItem = viewModel::deleteSoldItem,
                onNavigate = viewModel::navigate
            )
        }
        AppScreen.REPORTS -> {
            ReportsScreen(
                uiState = uiState,
                onBackClick = { viewModel.navigate(AppScreen.HOME) },
                onNavigate = viewModel::navigate
            )
        }
        AppScreen.RECEIPTS -> {
            ReceiptsScreen(
                uiState = uiState,
                viewModel = viewModel,
                onBackClick = { viewModel.navigate(AppScreen.HOME) }
            )
        }
        AppScreen.ANALYTICS -> {
            AnalyticsScreen(
                uiState = uiState,
                viewModel = viewModel,
                onBackClick = { viewModel.navigate(AppScreen.HOME) }
            )
        }
        AppScreen.MORE -> {
            MoreScreen(
                animationsEnabled = uiState.animationsEnabled,
                onBackClick = { viewModel.navigate(AppScreen.HOME) },
                onNavigate = viewModel::navigate
            )
        }
        AppScreen.CUSTOMERS -> {
            CustomersScreen(
                uiState = uiState,
                viewModel = viewModel,
                onBackClick = { viewModel.navigate(AppScreen.HOME) }
            )
        }
        AppScreen.PAYMENT -> {
            PaymentScreen(
                uiState = uiState,
                viewModel = viewModel,
                onBackClick = { viewModel.navigate(AppScreen.HOME) }
            )
        }
        AppScreen.EXPENSES -> {
            ExpensesScreen(
                uiState = uiState,
                viewModel = viewModel,
                onBackClick = { viewModel.navigate(AppScreen.HOME) }
            )
        }
        AppScreen.SETTINGS -> {
            SettingsScreen(
                uiState = uiState,
                viewModel = viewModel,
                onBackClick = { viewModel.navigate(AppScreen.HOME) }
            )
        }
    }
}
