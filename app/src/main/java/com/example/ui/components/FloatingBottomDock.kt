package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import android.view.HapticFeedbackConstants
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppScreen
import com.example.ui.theme.SohailPalette
import com.example.ui.theme.SohailTheme
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

enum class DockTab(
    val label: String,
    val screen: AppScreen,
    val testTag: String
) {
    HOME("Home", AppScreen.HOME, "dock_tab_home"),
    ANALYTICS("Analytics", AppScreen.ANALYTICS, "dock_tab_analytics"),
    SEARCH("Search", AppScreen.SEARCH, "dock_tab_search"),
    RECEIPTS("Receipts", AppScreen.RECEIPTS, "dock_tab_receipts"),
    SETTINGS("Settings", AppScreen.SETTINGS, "dock_tab_settings");

    companion object {
        fun fromScreen(screen: AppScreen): DockTab = when (screen) {
            AppScreen.HOME,
            AppScreen.BUY,
            AppScreen.SELL,
            AppScreen.STOCK,
            AppScreen.CUSTOMERS,
            AppScreen.PAYMENT,
            AppScreen.EXPENSES,
            AppScreen.MORE -> HOME
            AppScreen.ANALYTICS,
            AppScreen.REPORTS -> ANALYTICS
            AppScreen.SEARCH -> SEARCH
            AppScreen.RECEIPTS -> RECEIPTS
            AppScreen.SETTINGS -> SETTINGS
        }
    }
}

@Composable
fun FloatingBottomDock(
    currentScreen: AppScreen,
    onNavigate: (AppScreen) -> Unit,
    animationsEnabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val colors = SohailTheme.colors
    val activeTab = DockTab.fromScreen(currentScreen)
    val tabs = DockTab.entries
    val activeIndex = tabs.indexOf(activeTab).coerceAtLeast(0)

    // Expressive horizontal spring glide for the floating active circle
    val animatedIndex by animateFloatAsState(
        targetValue = activeIndex.toFloat(),
        animationSpec = if (animationsEnabled) {
            spring(
                dampingRatio = 0.72f,
                stiffness = 480f
            )
        } else {
            tween(0)
        },
        label = "dockIndicatorIndex"
    )

    // Pop bounce animation whenever active tab changes
    val circlePopScale = remember { Animatable(1f) }
    LaunchedEffect(activeTab, animationsEnabled) {
        if (animationsEnabled) {
            circlePopScale.snapTo(0.86f)
            circlePopScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.54f,
                    stiffness = 520f
                )
            )
        } else {
            circlePopScale.snapTo(1f)
        }
    }

    // Smooth, refined 24.dp rounded corner shape matching the In Stock glass container on the dashboard
    val dockGlassShape = RoundedCornerShape(24.dp)

    // Outer container is 74.dp high so the 46.dp circle protrudes cleanly above the 64.dp glass bar without clipping
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(74.dp)
            .testTag("floating_bottom_dock")
    ) {
        val totalWidth = maxWidth
        val horizontalInset = 8.dp
        val innerWidth = totalWidth - (horizontalInset * 2)
        val tabSlotWidth = innerWidth / tabs.size
        val circleSize = 42.dp
        val glowSize = 60.dp

        // 1. iOS Frosted Glassmorphic Bar with 24.dp corners matching the In Stock & Dashboard containers
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(64.dp)
                .shadow(
                    elevation = 10.dp,
                    shape = dockGlassShape,
                    ambientColor = colors.shc,
                    spotColor = colors.shc
                )
                .clip(dockGlassShape)
                .background(
                    if (colors.isDark) {
                        Brush.linearGradient(
                            colors = listOf(
                                colors.iA.copy(alpha = 0.94f),
                                colors.gA.copy(alpha = 0.94f),
                                colors.gB.copy(alpha = 0.94f)
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(400f, 200f)
                        )
                    } else {
                        // Exact same dim white glass gradient (colors.gA -> colors.gB) as the In Stock & Dashboard GlassCards
                        Brush.linearGradient(
                            colors = listOf(colors.gA, colors.gB),
                            start = Offset(0f, 0f),
                            end = Offset(400f, 400f)
                        )
                    }
                )
                .border(
                    width = 1.dp,
                    brush = if (colors.isDark) {
                        Brush.linearGradient(
                            colors = listOf(
                                SohailPalette.DarkA1.copy(alpha = 0.65f),
                                colors.ibd,
                                SohailPalette.DarkB1.copy(alpha = 0.45f)
                            )
                        )
                    } else {
                        SolidColor(colors.bd)
                    },
                    shape = dockGlassShape
                )
        ) {
            // Subtle top specular sheen matching the rest of the dashboard glass cards
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                if (colors.isDark) {
                                    SohailPalette.DarkA1.copy(alpha = 0.12f)
                                } else {
                                    Color.White.copy(alpha = 0.18f)
                                },
                                Color.Transparent
                            )
                        )
                    )
            )
        }

        // 2. Floating Active Circle + Soft Radial Glow (evaluated in Layout/Draw phase for 120fps smoothness)
        val density = LocalDensity.current
        val horizontalInsetPx = with(density) { horizontalInset.toPx() }
        val tabSlotWidthPx = with(density) { tabSlotWidth.toPx() }
        val glowHalfPx = with(density) { (glowSize / 2).toPx() }
        val circleHalfPx = with(density) { (circleSize / 2).toPx() }
        val glowYOffsetPx = with(density) { 1.dp.toPx().roundToInt() }
        val circleYOffsetPx = with(density) { 2.dp.toPx().roundToInt() }

        val glowPrimary = if (colors.isDark) Color(0x66F5A623) else Color(0x661A5CFF)
        val glowSecondary = if (colors.isDark) Color(0x2EF5A623) else Color(0x2E1A5CFF)

        Canvas(
            modifier = Modifier
                .size(glowSize)
                .offset {
                    val centerX = horizontalInsetPx + (tabSlotWidthPx * (animatedIndex + 0.5f))
                    IntOffset((centerX - glowHalfPx).roundToInt(), glowYOffsetPx)
                }
                .graphicsLayer {
                    scaleX = circlePopScale.value
                    scaleY = circlePopScale.value
                }
        ) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        glowPrimary,
                        glowSecondary,
                        Color.Transparent
                    ),
                    center = Offset(size.width / 2f, size.height * 0.54f),
                    radius = size.width * 0.5f
                ),
                radius = size.width * 0.5f,
                center = Offset(size.width / 2f, size.height * 0.54f)
            )
        }

        val activeCircleGradient = if (colors.isDark) {
            listOf(SohailPalette.DarkA1, SohailPalette.DarkB1)
        } else {
            listOf(Color(0xFF246BFD), Color(0xFF0D47E6))
        }

        val activeCircleBorder = if (colors.isDark) {
            listOf(
                Color(0xFFFFE4A3).copy(alpha = 0.85f),
                SohailPalette.DarkB1.copy(alpha = 0.55f)
            )
        } else {
            listOf(
                Color(0xFF6BA1FF).copy(alpha = 0.75f),
                Color(0xFF0A39C2).copy(alpha = 0.4f)
            )
        }

        val activeCircleShadow = if (colors.isDark) Color(0x99F5A623) else Color(0x991048E5)

        Box(
            modifier = Modifier
                .size(circleSize)
                .offset {
                    val centerX = horizontalInsetPx + (tabSlotWidthPx * (animatedIndex + 0.5f))
                    IntOffset((centerX - circleHalfPx).roundToInt(), circleYOffsetPx)
                }
                .graphicsLayer {
                    scaleX = circlePopScale.value
                    scaleY = circlePopScale.value
                }
                .shadow(
                    elevation = 10.dp,
                    shape = CircleShape,
                    ambientColor = activeCircleShadow,
                    spotColor = activeCircleShadow
                )
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = activeCircleGradient,
                        start = Offset(0f, 0f),
                        end = Offset(0f, 140f)
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(colors = activeCircleBorder),
                    shape = CircleShape
                )
        )

        // 3. Row of 5 Interactive Tab Items (Home, Analytics, Search in center, Inventory, Settings)
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = horizontalInset),
            verticalAlignment = Alignment.Bottom
        ) {
            tabs.forEach { tab ->
                val isSelected = tab == activeTab
                DockTabItem(
                    tab = tab,
                    isSelected = isSelected,
                    isDark = colors.isDark,
                    animationsEnabled = animationsEnabled,
                    onClick = { onNavigate(tab.screen) },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
        }
    }
}

@Composable
private fun DockTabItem(
    tab: DockTab,
    isSelected: Boolean,
    isDark: Boolean,
    animationsEnabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val pressScale = remember { Animatable(1f) }
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current
    val density = LocalDensity.current
    val maxLiftPx = with(density) { (-8).dp.toPx() }

    // Icon lifts up by 8.dp into the center of the protruding circle when selected
    val liftProgress by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0f,
        animationSpec = if (animationsEnabled) {
            spring(
                dampingRatio = 0.58f,
                stiffness = 480f
            )
        } else {
            tween(0)
        },
        label = "liftProgress_${tab.name}"
    )

    // In dark mode, active circle is golden/yellow, and inactive icons also use the golden/yellow gradient
    val activeLabelColor = if (isDark) SohailPalette.DarkA1 else Color(0xFF246BFD)
    val inactiveLabelColor = if (isDark) SohailPalette.DarkSub else Color(0xFF3B3880)
    val labelColor by animateColorAsState(
        targetValue = if (isSelected) activeLabelColor else inactiveLabelColor,
        animationSpec = if (animationsEnabled) tween(180, easing = FastOutSlowInEasing) else tween(0),
        label = "labelColor_${tab.name}"
    )

    Box(
        modifier = modifier
            .testTag(tab.testTag)
            .semantics {
                role = Role.Tab
                selected = isSelected
                contentDescription = tab.label
            }
            .pointerInput(animationsEnabled, onClick) {
                detectTapGestures(
                    onPress = {
                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        if (animationsEnabled) {
                            scope.launch {
                                pressScale.animateTo(
                                    0.86f,
                                    spring(
                                        dampingRatio = Spring.DampingRatioNoBouncy,
                                        stiffness = Spring.StiffnessHigh
                                    )
                                )
                            }
                        }
                        val released = tryAwaitRelease()
                        if (animationsEnabled) {
                            scope.launch {
                                pressScale.animateTo(
                                    1f,
                                    spring(
                                        dampingRatio = 0.52f,
                                        stiffness = 540f
                                    )
                                )
                            }
                        }
                        if (released) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                        }
                    },
                    onTap = { onClick() }
                )
            }
    ) {
        // Icon Box (rests at top = 21.dp when inactive; lifts smoothly in GPU draw phase when active)
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = 21.dp)
                .size(20.dp)
                .graphicsLayer {
                    val scale = (1f + 0.06f * liftProgress) * pressScale.value
                    scaleX = scale
                    scaleY = scale
                    translationY = maxLiftPx * liftProgress
                }
        ) {
            DockIconCanvas(
                tab = tab,
                isSelected = isSelected,
                isDark = isDark,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Bottom Label (sized cleanly for 5 dock buttons)
        Text(
            text = tab.label,
            fontSize = 10.sp,
            maxLines = 1,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
            color = labelColor,
            fontFamily = FontFamily.SansSerif,
            style = TextStyle(
                platformStyle = PlatformTextStyle(includeFontPadding = false)
            ),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 9.dp)
        )
    }
}

@Composable
private fun DockIconCanvas(
    tab: DockTab,
    isSelected: Boolean,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val s = size.width / 24f
        val strokeWidth = 2.15.dp.toPx()
        val stroke = Stroke(
            width = strokeWidth,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )

        val iconBrush: Brush = when {
            isSelected && isDark -> SolidColor(Color(0xFF1E130A))
            isSelected && !isDark -> SolidColor(Color.White)
            !isSelected && isDark -> Brush.linearGradient(
                colors = listOf(SohailPalette.DarkA1, SohailPalette.DarkB1),
                start = Offset(0f, 0f),
                end = Offset(0f, size.height)
            )
            else -> SolidColor(Color(0xFF2D296B))
        }

        when (tab) {
            DockTab.HOME -> {
                val housePath = Path().apply {
                    moveTo(9.6f * s, 20.0f * s)
                    lineTo(9.6f * s, 14.2f * s)
                    lineTo(14.4f * s, 14.2f * s)
                    lineTo(14.4f * s, 20.0f * s)
                    lineTo(19.2f * s, 20.0f * s)
                    lineTo(19.2f * s, 10.3f * s)
                    lineTo(12.0f * s, 3.6f * s)
                    lineTo(4.8f * s, 10.3f * s)
                    lineTo(4.8f * s, 20.0f * s)
                    close()
                }
                drawPath(path = housePath, brush = iconBrush, style = stroke)
            }

            DockTab.ANALYTICS -> {
                // 3 vertical bar chart lines matching the sleek Analytics / Reports icon from the reference photo
                val barStroke = 2.25.dp.toPx()
                drawLine(
                    brush = iconBrush,
                    start = Offset(6.5f * s, 13.8f * s),
                    end = Offset(6.5f * s, 19.5f * s),
                    strokeWidth = barStroke,
                    cap = StrokeCap.Round
                )
                drawLine(
                    brush = iconBrush,
                    start = Offset(12.0f * s, 4.8f * s),
                    end = Offset(12.0f * s, 19.5f * s),
                    strokeWidth = barStroke,
                    cap = StrokeCap.Round
                )
                drawLine(
                    brush = iconBrush,
                    start = Offset(17.5f * s, 9.6f * s),
                    end = Offset(17.5f * s, 19.5f * s),
                    strokeWidth = barStroke,
                    cap = StrokeCap.Round
                )
            }

            DockTab.SEARCH -> {
                // Clean magnifying glass icon in the exact center of the dock
                drawCircle(
                    brush = iconBrush,
                    radius = 6.2f * s,
                    center = Offset(10.8f * s, 10.8f * s),
                    style = stroke
                )
                drawLine(
                    brush = iconBrush,
                    start = Offset(15.4f * s, 15.4f * s),
                    end = Offset(20.0f * s, 20.0f * s),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round
                )
            }

            DockTab.RECEIPTS -> {
                // Sleek Receipt / Invoice document icon with zig-zag bottom and horizontal lines
                val receiptPath = Path().apply {
                    moveTo(5.6f * s, 3.8f * s)
                    lineTo(18.4f * s, 3.8f * s)
                    lineTo(18.4f * s, 20.2f * s)
                    lineTo(16.0f * s, 18.2f * s)
                    lineTo(13.6f * s, 20.2f * s)
                    lineTo(12.0f * s, 18.4f * s)
                    lineTo(10.4f * s, 20.2f * s)
                    lineTo(8.0f * s, 18.2f * s)
                    lineTo(5.6f * s, 20.2f * s)
                    close()
                }
                drawPath(path = receiptPath, brush = iconBrush, style = stroke)

                drawLine(
                    brush = iconBrush,
                    start = Offset(9.0f * s, 8.8f * s),
                    end = Offset(15.0f * s, 8.8f * s),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round
                )
                drawLine(
                    brush = iconBrush,
                    start = Offset(9.0f * s, 13.0f * s),
                    end = Offset(13.6f * s, 13.0f * s),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round
                )
            }

            DockTab.SETTINGS -> {
                // Outlined Settings Gear icon matching the dock icon stroke style
                val center = Offset(12.0f * s, 12.0f * s)
                drawCircle(
                    brush = iconBrush,
                    radius = 3.1f * s,
                    center = center,
                    style = stroke
                )
                drawCircle(
                    brush = iconBrush,
                    radius = 6.6f * s,
                    center = center,
                    style = stroke
                )
                val anglesDeg = listOf(0f, 45f, 90f, 135f, 180f, 225f, 270f, 315f)
                val rInner = 6.6f * s
                val rOuter = 9.3f * s
                anglesDeg.forEach { deg ->
                    val rad = Math.toRadians(deg.toDouble())
                    val cosA = kotlin.math.cos(rad).toFloat()
                    val sinA = kotlin.math.sin(rad).toFloat()
                    drawLine(
                        brush = iconBrush,
                        start = Offset(center.x + cosA * rInner, center.y + sinA * rInner),
                        end = Offset(center.x + cosA * rOuter, center.y + sinA * rOuter),
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}
