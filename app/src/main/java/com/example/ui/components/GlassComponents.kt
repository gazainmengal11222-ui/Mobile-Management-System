package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.SohailTheme
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Rolling Long counter that smoothly animates from 0 (on initial composition) or previous value
 * to [targetValue] whenever [enabled] is true.
 */
@Composable
fun rememberAnimatedLong(targetValue: Long, enabled: Boolean = true): Long {
    var initialized by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        initialized = true
    }
    val effectiveTarget = if (!enabled || initialized) targetValue.toFloat() else 0f
    val animatedFloat by animateFloatAsState(
        targetValue = effectiveTarget,
        animationSpec = if (enabled) {
            tween(durationMillis = 620, easing = FastOutSlowInEasing)
        } else {
            tween(durationMillis = 0)
        },
        label = "rollingLongCounter"
    )
    return if (enabled) animatedFloat.toLong() else targetValue
}

/**
 * Rolling Int counter that smoothly animates from 0 (on initial composition) or previous value
 * to [targetValue] whenever [enabled] is true.
 */
@Composable
fun rememberAnimatedInt(targetValue: Int, enabled: Boolean = true): Int {
    var initialized by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        initialized = true
    }
    val effectiveTarget = if (!enabled || initialized) targetValue else 0
    val animatedInt by animateIntAsState(
        targetValue = effectiveTarget,
        animationSpec = if (enabled) {
            tween(durationMillis = 520, easing = FastOutSlowInEasing)
        } else {
            tween(durationMillis = 0)
        },
        label = "rollingIntCounter"
    )
    return if (enabled) animatedInt else targetValue
}

/**
 * Staggered entrance wrapper that cascades cards with an upward spring slide + fade-in.
 */
@Composable
fun StaggeredEntranceBox(
    index: Int,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    var entered by remember { mutableStateOf(!enabled) }
    LaunchedEffect(enabled) {
        if (enabled && !entered) {
            delay((index.coerceAtMost(4)) * 22L)
            entered = true
        } else {
            entered = true
        }
    }
    val alphaState = animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = if (enabled) tween(durationMillis = 180, easing = FastOutSlowInEasing) else tween(0),
        label = "staggerAlpha_$index"
    )
    val offsetYState = animateFloatAsState(
        targetValue = if (entered) 0f else 16f,
        animationSpec = if (enabled) tween(durationMillis = 200, easing = FastOutSlowInEasing) else tween(0),
        label = "staggerOffsetY_$index"
    )

    Box(
        modifier = modifier.graphicsLayer {
            this.alpha = alphaState.value
            this.translationY = offsetYState.value
        },
        content = content
    )
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    onClick: (() -> Unit)? = null,
    enableTapAnimation: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    testTag: String? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = SohailTheme.colors
    val scale = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()

    val tapModifier = if (onClick != null) {
        Modifier.pointerInput(enableTapAnimation) {
            detectTapGestures(
                onPress = {
                    if (enableTapAnimation) {
                        scope.launch { scale.animateTo(0.985f, spring(stiffness = Spring.StiffnessMedium)) }
                    }
                    tryAwaitRelease()
                    if (enableTapAnimation) {
                        scope.launch { scale.animateTo(1f, spring(stiffness = Spring.StiffnessMedium)) }
                    }
                },
                onTap = { onClick() }
            )
        }
    } else Modifier

    Box(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            }
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(cornerRadius),
                ambientColor = colors.shc,
                spotColor = colors.shc
            )
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                Brush.linearGradient(
                    colors = listOf(colors.gA, colors.gB),
                    start = Offset(0f, 0f),
                    end = Offset(400f, 400f)
                )
            )
            .border(
                width = 1.dp,
                color = colors.bd,
                shape = RoundedCornerShape(cornerRadius)
            )
            .then(tapModifier)
    ) {
        Box(modifier = Modifier.padding(contentPadding)) {
            content()
        }
    }
}

@Composable
fun AmbientOrbs(
    isDark: Boolean,
    animationsEnabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val colors = SohailTheme.colors
    val driftState = if (animationsEnabled) {
        val infiniteTransition = rememberInfiniteTransition(label = "ambientOrbsTransition")
        infiniteTransition.animateFloat(
            initialValue = -1f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 7000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "orbDrift"
        )
    } else {
        null
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                val d = driftState?.value ?: 0f
                translationX = d * 14f
                translationY = d * 10f
            }
    ) {
        val w = size.width
        val orb1Center = Offset(-20.dp.toPx(), 360.dp.toPx())
        val orb1Radius = 180.dp.toPx()
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    colors.s1.copy(alpha = if (isDark) 0.50f else 0.60f),
                    colors.s1.copy(alpha = if (isDark) 0.25f else 0.30f),
                    Color.Transparent
                ),
                center = orb1Center,
                radius = orb1Radius
            ),
            radius = orb1Radius,
            center = orb1Center
        )

        val orb2Center = Offset(w + 30.dp.toPx(), 530.dp.toPx())
        val orb2Radius = 170.dp.toPx()
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    colors.s2.copy(alpha = if (isDark) 0.55f else 0.60f),
                    colors.s2.copy(alpha = if (isDark) 0.25f else 0.28f),
                    Color.Transparent
                ),
                center = orb2Center,
                radius = orb2Radius
            ),
            radius = orb2Radius,
            center = orb2Center
        )

        val orb3Center = Offset(w * 0.45f, 690.dp.toPx())
        val orb3Radius = 160.dp.toPx()
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    colors.s3.copy(alpha = if (isDark) 0.50f else 0.55f),
                    colors.s3.copy(alpha = if (isDark) 0.22f else 0.25f),
                    Color.Transparent
                ),
                center = orb3Center,
                radius = orb3Radius
            ),
            radius = orb3Radius,
            center = orb3Center
        )
    }
}

@Composable
fun AppBackground(
    isDark: Boolean,
    animationsEnabled: Boolean = true,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val spec = if (animationsEnabled) {
        tween<Color>(durationMillis = 400, easing = FastOutSlowInEasing)
    } else {
        tween(durationMillis = 0)
    }
    val bg1 by animateColorAsState(
        targetValue = if (isDark) Color(0xFF382012) else Color(0xFF86B6FF),
        animationSpec = spec,
        label = "bgRadial1"
    )
    val bg2 by animateColorAsState(
        targetValue = if (isDark) Color(0xFF1B110C) else Color(0xFFB4C3FF),
        animationSpec = spec,
        label = "bgRadial2"
    )
    val bg3 by animateColorAsState(
        targetValue = if (isDark) Color(0xFF0C0705) else Color(0xFF908DF5),
        animationSpec = spec,
        label = "bgRadial3"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(bg1, bg2, bg3),
                    center = if (isDark) Offset(100f, 100f) else Offset(80f, 0f),
                    radius = if (isDark) 1100f else 1000f
                )
            )
    ) {
        AmbientOrbs(isDark = isDark, animationsEnabled = animationsEnabled)
        content()
    }
}

@Composable
fun ActionIconButton(
    label: String,
    iconType: ActionIconType,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enableAnimation: Boolean = true
) {
    val colors = SohailTheme.colors
    val scale = remember { Animatable(1f) }
    val rotate = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp),
        modifier = modifier
            .pointerInput(enableAnimation) {
                detectTapGestures(
                    onPress = {
                        if (enableAnimation) {
                            scope.launch {
                                scale.animateTo(0.86f, spring(stiffness = Spring.StiffnessMedium))
                                rotate.animateTo(-4f, spring(stiffness = Spring.StiffnessMedium))
                            }
                        }
                        tryAwaitRelease()
                        if (enableAnimation) {
                            scope.launch {
                                scale.animateTo(1f, spring(stiffness = Spring.StiffnessMedium))
                                rotate.animateTo(0f, spring(stiffness = Spring.StiffnessMedium))
                            }
                        }
                    },
                    onTap = { onClick() }
                )
            }
            .testTag("action_${label.lowercase()}")
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(46.dp)
                .graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                    rotationZ = rotate.value
                }
                .shadow(
                    elevation = 5.dp,
                    shape = RoundedCornerShape(15.dp),
                    ambientColor = colors.ish,
                    spotColor = colors.ish
                )
                .clip(RoundedCornerShape(15.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(colors.iA, colors.iB),
                        start = Offset(0f, 0f),
                        end = Offset(46f, 46f)
                    )
                )
                .border(
                    width = 1.dp,
                    color = colors.ibd,
                    shape = RoundedCornerShape(15.dp)
                )
        ) {
            Canvas(modifier = Modifier.size(23.dp)) {
                val w = size.width
                val h = size.height

                when (iconType) {
                    ActionIconType.STOCK -> {
                        val gradient = Brush.linearGradient(
                            listOf(colors.a3, colors.b3),
                            start = Offset(0f, 0f),
                            end = Offset(0f, h)
                        )
                        val s = w / 32f
                        drawRoundRect(
                            brush = gradient,
                            topLeft = Offset(4f * s, 5f * s),
                            size = Size(24f * s, 8f * s),
                            cornerRadius = CornerRadius(2.5f * s, 2.5f * s)
                        )
                        val bodyPath = Path().apply {
                            moveTo(6f * s, 14f * s)
                            lineTo(26f * s, 14f * s)
                            lineTo(26f * s, 25f * s)
                            arcTo(
                                rect = Rect(20f * s, 22f * s, 26f * s, 28f * s),
                                startAngleDegrees = 0f,
                                sweepAngleDegrees = 90f,
                                forceMoveTo = false
                            )
                            lineTo(9f * s, 28f * s)
                            arcTo(
                                rect = Rect(6f * s, 22f * s, 12f * s, 28f * s),
                                startAngleDegrees = 90f,
                                sweepAngleDegrees = 90f,
                                forceMoveTo = false
                            )
                            close()
                        }
                        drawPath(bodyPath, brush = gradient)
                        drawRoundRect(
                            color = Color.White,
                            topLeft = Offset(13f * s, 17.5f * s),
                            size = Size(6f * s, 2.6f * s),
                            cornerRadius = CornerRadius(1.3f * s, 1.3f * s)
                        )
                    }
                    ActionIconType.CUSTOMERS -> {
                        val gradient = Brush.linearGradient(
                            listOf(colors.a4, colors.b4),
                            start = Offset(0f, 0f),
                            end = Offset(0f, h)
                        )
                        val s = w / 32f
                        drawCircle(
                            brush = gradient,
                            radius = 6f * s,
                            center = Offset(16f * s, 10.5f * s)
                        )
                        val bodyPath = Path().apply {
                            moveTo(5f * s, 28f * s)
                            cubicTo(5f * s, 21.5f * s, 9.8f * s, 18.5f * s, 16f * s, 18.5f * s)
                            cubicTo(22.2f * s, 18.5f * s, 27f * s, 21.5f * s, 27f * s, 28f * s)
                            close()
                        }
                        drawPath(bodyPath, brush = gradient)
                    }
                    ActionIconType.PAYMENT -> {
                        val gradient = Brush.linearGradient(
                            listOf(colors.a5, colors.b5),
                            start = Offset(0f, 0f),
                            end = Offset(0f, h)
                        )
                        val s = w / 32f
                        drawRoundRect(
                            brush = gradient,
                            topLeft = Offset(3f * s, 8f * s),
                            size = Size(26f * s, 17f * s),
                            cornerRadius = CornerRadius(4.5f * s, 4.5f * s)
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 4.2f * s,
                            center = Offset(16f * s, 16.5f * s)
                        )
                    }
                    ActionIconType.EXPENSES -> {
                        val gradient = Brush.linearGradient(
                            listOf(colors.a6, colors.b6),
                            start = Offset(0f, 0f),
                            end = Offset(0f, h)
                        )
                        val s = w / 32f
                        val receiptPath = Path().apply {
                            moveTo(7f * s, 4f * s)
                            lineTo(25f * s, 4f * s)
                            lineTo(25f * s, 28f * s)
                            lineTo(21.5f * s, 25.5f * s)
                            lineTo(18f * s, 28f * s)
                            lineTo(16f * s, 26f * s)
                            lineTo(14f * s, 28f * s)
                            lineTo(10.5f * s, 25.5f * s)
                            lineTo(7f * s, 28f * s)
                            close()
                        }
                        drawPath(receiptPath, brush = gradient)
                        drawRoundRect(
                            color = Color.White,
                            topLeft = Offset(11f * s, 10f * s),
                            size = Size(10f * s, 2.5f * s),
                            cornerRadius = CornerRadius(1.2f * s, 1.2f * s)
                        )
                        drawRoundRect(
                            color = Color.White,
                            topLeft = Offset(11f * s, 15f * s),
                            size = Size(10f * s, 2.5f * s),
                            cornerRadius = CornerRadius(1.2f * s, 1.2f * s)
                        )
                    }
                }
            }
        }
        Text(
            text = label,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.txt,
            fontFamily = FontFamily.SansSerif,
            style = TextStyle(
                platformStyle = PlatformTextStyle(includeFontPadding = false)
            )
        )
    }
}

enum class ActionIconType {
    STOCK,
    CUSTOMERS,
    PAYMENT,
    EXPENSES
}

@Composable
fun StatusBadgeCard(
    dotColor: Color,
    title: String,
    count: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    enableAnimation: Boolean = true
) {
    val colors = SohailTheme.colors
    val scale = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()

    val numericCount = count.toIntOrNull()
    val animatedNumericCount = rememberAnimatedInt(
        targetValue = numericCount ?: 0,
        enabled = enableAnimation && numericCount != null
    )
    val displayCount = if (numericCount != null) "$animatedNumericCount" else count

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .heightIn(min = 52.dp)
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            }
            .clip(RoundedCornerShape(13.dp))
            .background(colors.kb)
            .border(1.dp, colors.kbd, RoundedCornerShape(13.dp))
            .pointerInput(enableAnimation) {
                detectTapGestures(
                    onPress = {
                        if (enableAnimation) {
                            scope.launch { scale.animateTo(0.92f, spring(dampingRatio = 0.65f, stiffness = 550f)) }
                        }
                        tryAwaitRelease()
                        if (enableAnimation) {
                            scope.launch { scale.animateTo(1f, spring(dampingRatio = 0.58f, stiffness = 520f)) }
                        }
                    },
                    onTap = { onClick?.invoke() }
                )
            }
            .padding(horizontal = 6.dp, vertical = 7.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = title.uppercase(),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.2.sp,
                    color = colors.sub,
                    fontFamily = FontFamily.SansSerif,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(
                        platformStyle = PlatformTextStyle(
                            includeFontPadding = false
                        ),
                        lineHeight = 11.sp
                    )
                )
            }
            Text(
                text = displayCount,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Bold,
                color = colors.txt,
                fontFamily = FontFamily.SansSerif,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
                style = TextStyle(
                    platformStyle = PlatformTextStyle(
                        includeFontPadding = false
                    ),
                    lineHeight = 18.sp
                )
            )
        }
    }
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 50.dp,
    showChevron: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
    enableAnimation: Boolean = true,
    softPulse: Boolean = false,
    gradientColors: List<Color>? = null,
    shadowColor: Color? = null,
    textColor: Color = Color.White,
    chevronColor: Color = Color.White,
    testTag: String? = null
) {
    val colors = SohailTheme.colors
    val scale = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()

    val buttonGradient = gradientColors ?: listOf(colors.prStart, colors.prEnd)
    val buttonShadow = shadowColor ?: colors.prs

    val shouldPulse = enableAnimation && softPulse
    val pulseScaleState = if (shouldPulse) {
        val infiniteTransition = rememberInfiniteTransition(label = "primaryButtonPulse")
        infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.014f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulseScale"
        )
    } else {
        null
    }

    Box(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .fillMaxWidth()
            .height(height),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val pScale = pulseScaleState?.value ?: 1f
                    val s = scale.value * pScale
                    scaleX = s
                    scaleY = s
                }
                .shadow(
                    elevation = if (shouldPulse) 10.dp else 8.dp,
                    shape = RoundedCornerShape(20.dp),
                    ambientColor = buttonShadow,
                    spotColor = buttonShadow
                )
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.linearGradient(buttonGradient)
                )
                .semantics {
                    role = Role.Button
                    onClick {
                        onClick()
                        true
                    }
                }
                .pointerInput(enableAnimation) {
                    detectTapGestures(
                        onPress = {
                            if (enableAnimation) {
                                scope.launch { scale.animateTo(0.95f, spring(stiffness = Spring.StiffnessMedium)) }
                            }
                            tryAwaitRelease()
                            if (enableAnimation) {
                                scope.launch { scale.animateTo(1f, spring(stiffness = Spring.StiffnessMedium)) }
                            }
                        },
                        onTap = { onClick() }
                    )
                }
        ) {
            // Subtle glass top-sheen
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height / 2)
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = if (shouldPulse) 0.18f else 0.12f),
                                Color.Transparent
                            )
                        )
                    )
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = if (showChevron) Arrangement.SpaceBetween else Arrangement.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    leadingIcon?.invoke()
                    Text(
                        text = text,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = textColor,
                        fontFamily = FontFamily.SansSerif
                    )
                }
                if (showChevron) {
                    ChevronRightIcon(color = chevronColor)
                }
            }
        }
    }
}

@Composable
fun GlassActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 50.dp,
    fontSize: androidx.compose.ui.unit.TextUnit = 13.5.sp,
    horizontalPadding: Dp = 14.dp,
    showChevron: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
    enableAnimation: Boolean = true,
    softPulse: Boolean = false,
    testTag: String? = null
) {
    val colors = SohailTheme.colors
    val scale = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()

    val shouldPulse = enableAnimation && softPulse
    val infiniteTransition = rememberInfiniteTransition(label = "glassButtonPulse")
    val animatedPulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (shouldPulse) 1.016f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glassPulseScale"
    )
    val animatedAuraAlpha by infiniteTransition.animateFloat(
        initialValue = if (shouldPulse) 0.15f else 0f,
        targetValue = if (shouldPulse) 0.50f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glassAuraAlpha"
    )
    val pulseScale = if (shouldPulse) animatedPulseScale else 1f
    val auraAlpha = if (shouldPulse) animatedAuraAlpha else 0f
    val shimmerAlpha = if (shouldPulse) 0.7f else 0.4f

    val pulseBorderColor = if (shouldPulse) {
        colors.ac.copy(alpha = (0.32f + auraAlpha * 0.45f).coerceIn(0f, 1f))
    } else {
        colors.bd
    }

    Box(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .fillMaxWidth()
            .height(height),
        contentAlignment = Alignment.Center
    ) {
        if (shouldPulse) {
            // Soft glowing glass aura behind button
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        scaleX = pulseScale * 1.03f
                        scaleY = pulseScale * 1.07f
                        this.alpha = auraAlpha
                    }
                    .shadow(
                        elevation = 14.dp,
                        shape = RoundedCornerShape(22.dp),
                        ambientColor = colors.ac.copy(alpha = 0.45f),
                        spotColor = colors.ac.copy(alpha = 0.45f)
                    )
                    .border(
                        width = 1.5.dp,
                        brush = Brush.linearGradient(
                            listOf(
                                colors.ac.copy(alpha = auraAlpha * 0.6f),
                                colors.bd.copy(alpha = auraAlpha * 0.3f)
                            )
                        ),
                        shape = RoundedCornerShape(22.dp)
                    )
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val s = scale.value * pulseScale
                    scaleX = s
                    scaleY = s
                }
                .shadow(
                    elevation = if (shouldPulse) 8.dp else 6.dp,
                    shape = RoundedCornerShape(20.dp),
                    ambientColor = colors.shc,
                    spotColor = colors.shc
                )
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.linearGradient(
                        listOf(colors.gA, colors.gB)
                    )
                )
                .border(1.dp, pulseBorderColor, RoundedCornerShape(20.dp))
                .semantics {
                    role = Role.Button
                    onClick {
                        onClick()
                        true
                    }
                }
                .pointerInput(enableAnimation) {
                    detectTapGestures(
                        onPress = {
                            if (enableAnimation) {
                                scope.launch { scale.animateTo(0.94f, spring(stiffness = Spring.StiffnessMedium)) }
                            }
                            tryAwaitRelease()
                            if (enableAnimation) {
                                scope.launch { scale.animateTo(1f, spring(stiffness = Spring.StiffnessMedium)) }
                            }
                        },
                        onTap = { onClick() }
                    )
                }
        ) {
            // Subtle glass top-sheen
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height / 2)
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = if (shouldPulse) 0.16f * shimmerAlpha else 0.10f),
                                Color.Transparent
                            )
                        )
                    )
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = horizontalPadding),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = if (showChevron) Arrangement.SpaceBetween else Arrangement.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    leadingIcon?.invoke()
                    Text(
                        text = text,
                        fontSize = fontSize,
                        fontWeight = FontWeight.Bold,
                        color = colors.txt,
                        fontFamily = FontFamily.SansSerif,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (showChevron) {
                    ChevronRightIcon(color = colors.ac)
                }
            }
        }
    }
}

@Composable
fun SwitchCircleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    rotation: Float = 0f,
    icon: (@Composable () -> Unit)? = null,
    testTag: String? = null,
    content: @Composable () -> Unit = { icon?.invoke() }
) {
    val colors = SohailTheme.colors
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .size(36.dp)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(listOf(colors.gA, colors.gB))
            )
            .border(1.dp, colors.bd, CircleShape)
            .clickable(onClick = onClick)
    ) {
        Box(modifier = Modifier.rotate(rotation)) {
            content()
        }
    }
}

@Composable
fun ChevronRightIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(15.dp)) {
        val path = Path().apply {
            moveTo(size.width * 0.35f, size.height * 0.25f)
            lineTo(size.width * 0.65f, size.height * 0.5f)
            lineTo(size.width * 0.35f, size.height * 0.75f)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 2.1.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
        )
    }
}

@Composable
fun ChevronLeftIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(15.dp)) {
        val path = Path().apply {
            moveTo(size.width * 0.65f, size.height * 0.25f)
            lineTo(size.width * 0.35f, size.height * 0.5f)
            lineTo(size.width * 0.65f, size.height * 0.75f)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 2.1.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
        )
    }
}

@Composable
fun GlassTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    modifier: Modifier = Modifier,
    height: Dp = 44.dp,
    isError: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    keyboardOptions: KeyboardOptions = KeyboardOptions(keyboardType = keyboardType),
    testTag: String? = null
) {
    val colors = SohailTheme.colors
    var isFocused by remember { mutableStateOf(false) }

    var textFieldValueState by remember {
        mutableStateOf(
            TextFieldValue(
                text = value,
                selection = TextRange(value.length)
            )
        )
    }

    val textFieldValue = if (textFieldValueState.text != value) {
        val lengthDiff = value.length - textFieldValueState.text.length
        val newCursor = if (textFieldValueState.selection.end >= textFieldValueState.text.length || lengthDiff > 0) {
            value.length
        } else {
            (textFieldValueState.selection.end + lengthDiff).coerceIn(0, value.length)
        }
        TextFieldValue(
            text = value,
            selection = TextRange(newCursor)
        ).also { textFieldValueState = it }
    } else {
        textFieldValueState
    }

    val targetBorderColor = when {
        isError -> Color(0xFFFB5F7E)
        isFocused -> colors.ac
        else -> colors.kbd
    }
    val borderColor by animateColorAsState(
        targetValue = targetBorderColor,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "textFieldBorderColor"
    )
    val borderWidth by animateDpAsState(
        targetValue = if (isFocused || isError) 1.8.dp else 1.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "textFieldBorderWidth"
    )
    val focusScale by animateFloatAsState(
        targetValue = if (isFocused) 1.012f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 450f),
        label = "textFieldFocusScale"
    )
    val focusElevation by animateDpAsState(
        targetValue = if (isFocused) 8.dp else 0.dp,
        animationSpec = tween(durationMillis = 220),
        label = "textFieldFocusElevation"
    )

    Box(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .graphicsLayer {
                scaleX = focusScale
                scaleY = focusScale
            }
            .shadow(
                elevation = focusElevation,
                shape = RoundedCornerShape(14.dp),
                ambientColor = if (isError) Color(0x66FB5F7E) else colors.ac.copy(alpha = 0.45f),
                spotColor = if (isError) Color(0x66FB5F7E) else colors.ac.copy(alpha = 0.45f)
            )
            .height(height)
            .clip(RoundedCornerShape(14.dp))
            .background(colors.kb)
            .border(borderWidth, borderColor, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        BasicTextField(
            value = textFieldValue,
            onValueChange = { newTfv ->
                textFieldValueState = newTfv
                if (newTfv.text != value) {
                    onValueChange(newTfv.text)
                }
            },
            textStyle = TextStyle(
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = colors.txt,
                fontFamily = FontFamily.SansSerif
            ),
            keyboardOptions = keyboardOptions,
            cursorBrush = SolidColor(colors.ac),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { focusState ->
                    isFocused = focusState.isFocused
                }
        )
    }
}

@Composable
fun GlassDropdown(
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    isError: Boolean = false,
    showCustomOption: Boolean = false,
    onCustomSelected: (() -> Unit)? = null
) {
    val colors = SohailTheme.colors
    var expanded by remember { mutableStateOf(false) }

    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
        label = "dropdownChevronRotation"
    )

    val borderColor by animateColorAsState(
        targetValue = when {
            isError -> Color(0xFFFB5F7E)
            expanded -> colors.ac
            else -> colors.kbd
        },
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "dropdownBorderColor"
    )
    val borderWidth by animateDpAsState(
        targetValue = if (isError || expanded) 1.6.dp else 1.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "dropdownBorderWidth"
    )

    Box(modifier = modifier) {
        // Trigger Box with iOS Liquid Glass sheen
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .shadow(
                    elevation = if (isError || expanded) 7.dp else 2.dp,
                    shape = RoundedCornerShape(14.dp),
                    ambientColor = if (isError) Color(0x66FB5F7E) else colors.ac.copy(alpha = 0.25f),
                    spotColor = if (isError) Color(0x66FB5F7E) else colors.ac.copy(alpha = 0.25f)
                )
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.linearGradient(
                        colors = if (colors.isDark) {
                            listOf(
                                colors.gA.copy(alpha = 0.88f),
                                colors.kb,
                                colors.gB.copy(alpha = 0.82f)
                            )
                        } else {
                            listOf(
                                Color(0xE8F5F8FF),
                                Color(0xD6E6EFFF),
                                Color(0xE8F3F7FF)
                            )
                        },
                        start = Offset(0f, 0f),
                        end = Offset(300f, 120f)
                    )
                )
                .border(borderWidth, borderColor, RoundedCornerShape(14.dp))
                .clickable { expanded = true }
        ) {
            // Top liquid specular reflection strip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(18.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (colors.isDark) 0.14f else 0.55f),
                                Color.Transparent
                            )
                        )
                    )
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val isPlaceholder = selectedOption.isBlank()
                Text(
                    text = if (isPlaceholder) placeholder else selectedOption,
                    fontSize = 13.5.sp,
                    fontWeight = if (isPlaceholder) FontWeight.Medium else FontWeight.SemiBold,
                    color = if (isPlaceholder) colors.sub.copy(alpha = 0.72f) else colors.txt,
                    fontFamily = FontFamily.SansSerif,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                // Frosted liquid capsule for dropdown arrow
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(
                            if (isError) Color(0xFFFB5F7E).copy(alpha = 0.16f)
                            else colors.ac.copy(alpha = 0.14f)
                        )
                        .border(
                            width = 0.8.dp,
                            color = if (isError) Color(0xFFFB5F7E).copy(alpha = 0.45f)
                            else Color.White.copy(alpha = if (colors.isDark) 0.22f else 0.75f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Dropdown",
                        tint = if (isError) Color(0xFFFB5F7E) else colors.ac,
                        modifier = Modifier
                            .size(17.dp)
                            .rotate(chevronRotation)
                    )
                }
            }
        }

        if (expanded) {
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                shape = RoundedCornerShape(22.dp),
                containerColor = Color.Transparent,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
                modifier = Modifier
                    .width(230.dp)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                // iOS Liquid Glass / Frosted Glass Popup Surface
                val glassMenuShape = RoundedCornerShape(22.dp)
                val baseFrostGradient = if (colors.isDark) {
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xEB1B243B),
                            Color(0xE011182B),
                            Color(0xEB1D2842)
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(400f, 500f)
                    )
                } else {
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xEDE6F0FF),
                            Color(0xE0D5E4FF),
                            Color(0xEBF0ECFF)
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(400f, 500f)
                    )
                }

                val specularRimBrush = if (colors.isDark) {
                    Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.42f),
                            colors.ac.copy(alpha = 0.55f),
                            Color.White.copy(alpha = 0.22f)
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(300f, 400f)
                    )
                } else {
                    Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.96f),
                            colors.ac.copy(alpha = 0.48f),
                            Color.White.copy(alpha = 0.85f)
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(300f, 400f)
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = 16.dp,
                            shape = glassMenuShape,
                            ambientColor = colors.ac.copy(alpha = 0.35f),
                            spotColor = colors.ac.copy(alpha = 0.38f)
                        )
                        .clip(glassMenuShape)
                        .background(baseFrostGradient)
                        .border(1.5.dp, specularRimBrush, glassMenuShape)
                ) {
                    // Internal iOS Liquid Glass Refraction Orbs + Specular Light Sweep
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val w = size.width
                        val h = size.height
                        // Top-left liquid cyan/blue refraction orb
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    colors.s1.copy(alpha = if (colors.isDark) 0.38f else 0.52f),
                                    Color.Transparent
                                ),
                                center = Offset(w * 0.18f, h * 0.15f),
                                radius = w * 0.75f
                            ),
                            radius = w * 0.75f,
                            center = Offset(w * 0.18f, h * 0.15f)
                        )
                        // Bottom-right liquid violet/indigo refraction orb
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    colors.s2.copy(alpha = if (colors.isDark) 0.35f else 0.46f),
                                    Color.Transparent
                                ),
                                center = Offset(w * 0.85f, h * 0.82f),
                                radius = w * 0.75f
                            ),
                            radius = w * 0.75f,
                            center = Offset(w * 0.85f, h * 0.82f)
                        )
                        // Diagonal specular liquid glass reflection band
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = if (colors.isDark) 0.12f else 0.48f),
                                    Color.Transparent,
                                    Color.White.copy(alpha = if (colors.isDark) 0.06f else 0.25f)
                                ),
                                start = Offset(0f, 0f),
                                end = Offset(w, h * 0.65f)
                            )
                        )
                    }

                    // Top curved liquid sheen highlight
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp)
                            .align(Alignment.TopCenter)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = if (colors.isDark) 0.18f else 0.62f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        options.forEach { option ->
                            val isSelected = option == selectedOption
                            val itemShape = RoundedCornerShape(13.dp)
                            val itemBgBrush = if (isSelected) {
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        colors.ac.copy(alpha = if (colors.isDark) 0.32f else 0.22f),
                                        colors.ac.copy(alpha = if (colors.isDark) 0.18f else 0.10f)
                                    )
                                )
                            } else {
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = if (colors.isDark) 0.07f else 0.54f),
                                        Color.White.copy(alpha = if (colors.isDark) 0.04f else 0.36f)
                                    )
                                )
                            }
                            val itemBorderColor = if (isSelected) {
                                colors.ac.copy(alpha = 0.65f)
                            } else {
                                Color.White.copy(alpha = if (colors.isDark) 0.12f else 0.72f)
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(itemShape)
                                    .background(itemBgBrush)
                                    .border(
                                        width = if (isSelected) 1.2.dp else 0.8.dp,
                                        color = itemBorderColor,
                                        shape = itemShape
                                    )
                                    .clickable {
                                        onOptionSelected(option)
                                        expanded = false
                                    }
                                    .padding(horizontal = 12.dp, vertical = 9.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = option,
                                        fontSize = 13.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) colors.ac else colors.txt,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (isSelected) {
                                        Box(
                                            modifier = Modifier
                                                .size(18.dp)
                                                .clip(CircleShape)
                                                .background(colors.ac),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "Selected",
                                                tint = Color.White,
                                                modifier = Modifier.size(11.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (showCustomOption && onCustomSelected != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp)
                                    .height(1.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                Color.Transparent,
                                                colors.ac.copy(alpha = 0.35f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                colors.ac.copy(alpha = if (colors.isDark) 0.24f else 0.16f),
                                                colors.ac.copy(alpha = if (colors.isDark) 0.14f else 0.08f)
                                            )
                                        )
                                    )
                                    .border(
                                        1.dp,
                                        colors.ac.copy(alpha = 0.5f),
                                        RoundedCornerShape(13.dp)
                                    )
                                    .clickable {
                                        expanded = false
                                        onCustomSelected()
                                    }
                                    .padding(horizontal = 12.dp, vertical = 9.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Add Custom",
                                        tint = colors.ac,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Custom Option",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.ac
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
fun CustomInputDialog(
    title: String,
    placeholder: String = "",
    initialValue: String = "",
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val colors = SohailTheme.colors
    var textValue by remember { mutableStateOf(initialValue) }

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(colors.gA)
                .border(1.dp, colors.bd, RoundedCornerShape(22.dp))
                .padding(20.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.txt
                )

                GlassTextField(
                    value = textValue,
                    onValueChange = { textValue = it },
                    placeholder = placeholder,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MiniButton(
                        text = "Cancel",
                        onClick = onDismiss,
                        height = 40.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    PrimaryButton(
                        text = "Add & Select",
                        onClick = {
                            if (textValue.trim().isNotEmpty()) {
                                onConfirm(textValue.trim())
                            }
                        },
                        height = 40.dp,
                        showChevron = false,
                        modifier = Modifier.width(135.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun VerificationCheckbox(
    checked: Boolean,
    onCheckedChange: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = ""
) {
    val colors = SohailTheme.colors
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .clickable { onCheckedChange() }
            .padding(horizontal = 2.dp, vertical = 1.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(if (checked) Color(0xFF2EB872) else Color.Transparent)
                .border(
                    width = 1.3.dp,
                    color = if (checked) Color(0xFF2EB872) else colors.ac,
                    shape = RoundedCornerShape(4.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Verified",
                    tint = Color.White,
                    modifier = Modifier.size(11.dp)
                )
            }
        }
        if (label.isNotEmpty()) {
            Text(
                text = label,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (checked) Color(0xFF2EB872) else colors.sub
            )
        }
    }
}

@Composable
fun PhotoSourceDialog(
    title: String = "Add Photo",
    subtitle: String? = null,
    dismissText: String = "Cancel",
    onDismiss: () -> Unit,
    onCameraSelected: () -> Unit,
    onGallerySelected: () -> Unit
) {
    val colors = SohailTheme.colors
    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(colors.gA)
                .border(1.dp, colors.bd, RoundedCornerShape(22.dp))
                .padding(20.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.txt
                )

                if (!subtitle.isNullOrEmpty()) {
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF2EB872),
                        textAlign = TextAlign.Center
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(90.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.kb)
                            .border(1.dp, colors.kbd, RoundedCornerShape(16.dp))
                            .clickable {
                                onDismiss()
                                onCameraSelected()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Canvas(modifier = Modifier.size(24.dp)) {
                                val s = size.width / 24f
                                val strokeColor = colors.ac
                                val path = Path().apply {
                                    moveTo(4f * s, 8f * s)
                                    lineTo(7f * s, 8f * s)
                                    lineTo(9f * s, 5f * s)
                                    lineTo(15f * s, 5f * s)
                                    lineTo(17f * s, 8f * s)
                                    lineTo(20f * s, 8f * s)
                                    lineTo(20f * s, 19f * s)
                                    lineTo(4f * s, 19f * s)
                                    close()
                                }
                                drawPath(path, color = strokeColor, style = Stroke(width = 1.8.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round))
                                drawCircle(color = strokeColor, radius = 3.5f * s, center = Offset(12f * s, 13f * s), style = Stroke(width = 1.8.dp.toPx()))
                            }
                            Text(
                                text = "Take Photo",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.txt
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(90.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.kb)
                            .border(1.dp, colors.kbd, RoundedCornerShape(16.dp))
                            .clickable {
                                onDismiss()
                                onGallerySelected()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Canvas(modifier = Modifier.size(24.dp)) {
                                val s = size.width / 24f
                                val strokeColor = colors.ac
                                drawRoundRect(
                                    color = strokeColor,
                                    topLeft = Offset(3f * s, 4f * s),
                                    size = Size(18f * s, 16f * s),
                                    cornerRadius = CornerRadius(2.5f * s, 2.5f * s),
                                    style = Stroke(width = 1.8.dp.toPx())
                                )
                                drawCircle(
                                    color = strokeColor,
                                    radius = 2f * s,
                                    center = Offset(8.5f * s, 9f * s),
                                    style = Stroke(width = 1.6.dp.toPx())
                                )
                                val mountain = Path().apply {
                                    moveTo(4f * s, 18f * s)
                                    lineTo(10f * s, 13f * s)
                                    lineTo(14f * s, 16.5f * s)
                                    lineTo(17f * s, 14f * s)
                                    lineTo(20f * s, 18f * s)
                                }
                                drawPath(mountain, color = strokeColor, style = Stroke(width = 1.8.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round))
                            }
                            Text(
                                text = "Choose from Gallery",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.txt,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                MiniButton(
                    text = dismissText,
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun FullScreenPhotoDialog(
    photoUri: String,
    onDismiss: () -> Unit,
    onReplace: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null
) {
    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Color.Black.copy(alpha = 0.94f))
                .padding(14.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (onReplace != null) {
                            MiniButton(
                                text = "Replace",
                                onClick = {
                                    onDismiss()
                                    onReplace()
                                }
                            )
                        }
                        if (onDelete != null) {
                            MiniButton(
                                text = "Delete",
                                onClick = {
                                    onDelete()
                                    onDismiss()
                                }
                            )
                        }
                    }

                    SwitchCircleButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color.White
                        )
                    }
                }

                AsyncImage(
                    model = photoUri,
                    contentDescription = "Photo Preview",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                        .clip(RoundedCornerShape(14.dp)),
                    contentScale = ContentScale.Fit
                )
            }
        }
    }
}

@Composable
fun RealPhotoTile(
    label: String,
    photoUri: String?,
    onClick: () -> Unit,
    onRemove: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = SohailTheme.colors
    Box(
        modifier = modifier
            .height(92.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(colors.kb)
            .then(
                if (photoUri != null) {
                    Modifier.border(1.5.dp, Color(0xFF34D399), RoundedCornerShape(18.dp))
                } else {
                    Modifier.drawDashedBorder(1.5.dp, colors.kbd, 18.dp)
                }
            )
            .clickable { onClick() }
    ) {
        if (photoUri != null) {
            AsyncImage(
                model = photoUri,
                contentDescription = label,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Black.copy(alpha = 0.45f), Color.Transparent, Color.Black.copy(alpha = 0.72f))
                        )
                    )
                    .padding(6.dp)
            ) {
                Text(
                    text = label,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.align(Alignment.BottomStart)
                )
                if (onRemove != null) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.75f))
                            .clickable { onRemove() }
                            .align(Alignment.TopEnd),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Remove",
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Canvas(modifier = Modifier.size(24.dp)) {
                    val s = size.width / 24f
                    val strokeColor = colors.ac
                    val path = Path().apply {
                        moveTo(4f * s, 8f * s)
                        lineTo(7f * s, 8f * s)
                        lineTo(9f * s, 5f * s)
                        lineTo(15f * s, 5f * s)
                        lineTo(17f * s, 8f * s)
                        lineTo(20f * s, 8f * s)
                        lineTo(20f * s, 19f * s)
                        lineTo(4f * s, 19f * s)
                        close()
                    }
                    drawPath(path, color = strokeColor, style = Stroke(width = 1.8.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round))
                    drawCircle(color = strokeColor, radius = 3.5f * s, center = Offset(12f * s, 13f * s), style = Stroke(width = 1.8.dp.toPx()))
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = label,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.txt,
                    fontFamily = FontFamily.SansSerif,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun SelectionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showCheckmark: Boolean = false,
    enableAnimation: Boolean = true,
    testTag: String? = null
) {
    val colors = SohailTheme.colors
    val scale = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()

    val selectionPop by animateFloatAsState(
        targetValue = if (selected && enableAnimation) 1.03f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
        label = "chipSelectionPop"
    )
    val bgStartColor by animateColorAsState(
        targetValue = if (selected) colors.prStart else colors.kb,
        animationSpec = tween(durationMillis = if (enableAnimation) 240 else 0),
        label = "chipBgStart"
    )
    val bgEndColor by animateColorAsState(
        targetValue = if (selected) colors.prEnd else colors.kb,
        animationSpec = tween(durationMillis = if (enableAnimation) 240 else 0),
        label = "chipBgEnd"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) Color.White else colors.txt,
        animationSpec = tween(durationMillis = if (enableAnimation) 220 else 0),
        label = "chipTextColor"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) Color.Transparent else colors.kbd,
        animationSpec = tween(durationMillis = if (enableAnimation) 220 else 0),
        label = "chipBorderColor"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .height(34.dp)
            .scale(scale.value * selectionPop)
            .shadow(
                elevation = if (selected) 4.dp else 0.dp,
                shape = RoundedCornerShape(17.dp),
                ambientColor = colors.prs,
                spotColor = colors.prs
            )
            .clip(RoundedCornerShape(17.dp))
            .background(
                Brush.linearGradient(listOf(bgStartColor, bgEndColor))
            )
            .border(
                width = 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(17.dp)
            )
            .pointerInput(enableAnimation) {
                detectTapGestures(
                    onPress = {
                        if (enableAnimation) {
                            scope.launch { scale.animateTo(0.9f, spring(stiffness = Spring.StiffnessMedium)) }
                        }
                        tryAwaitRelease()
                        if (enableAnimation) {
                            scope.launch { scale.animateTo(1f, spring(stiffness = Spring.StiffnessMedium)) }
                        }
                    },
                    onTap = { onClick() }
                )
            }
            .padding(horizontal = 14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (showCheckmark && selected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Selected",
                    tint = Color.White,
                    modifier = Modifier.size(13.dp)
                )
            }
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = textColor,
                fontFamily = FontFamily.SansSerif
            )
        }
    }
}

@Composable
fun ExpandMoreArrowButton(
    expanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String? = null
) {
    val colors = SohailTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = 480f
        ),
        label = "expandArrowRotation"
    )
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.88f else 1f,
        animationSpec = spring(
            dampingRatio = 0.65f,
            stiffness = 650f
        ),
        label = "expandArrowPressScale"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .size(28.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(colors.prStart, colors.prEnd)))
            .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        Canvas(
            modifier = Modifier
                .size(12.dp)
                .graphicsLayer { rotationZ = rotation }
        ) {
            val w = size.width
            val h = size.height
            drawLine(
                color = Color.White,
                start = Offset(w * 0.34f, h * 0.20f),
                end = Offset(w * 0.68f, h * 0.50f),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White,
                start = Offset(w * 0.68f, h * 0.50f),
                end = Offset(w * 0.34f, h * 0.80f),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

/**
 * Horizontal filter chip strip with a spring-animated sliding pill indicator that glides
 * smoothly between chips when switching filters (similar to FloatingBottomDock).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SlidingFilterChipRow(
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    labelProvider: (String) -> String = { it },
    testTagProvider: ((String) -> String)? = null,
    showCheckmark: Boolean = true,
    enableAnimation: Boolean = true,
    collapsible: Boolean = false,
    leadingContent: (@Composable () -> Unit)? = null
) {
    val colors = SohailTheme.colors
    var isExpanded by remember { mutableStateOf(false) }

    if (collapsible && options.size > 1) {
        val primaryOption = if (selectedOption in options) selectedOption else options.first()
        val visibleOptions = if (isExpanded) {
            options
        } else {
            listOf(primaryOption)
        }
        val expandProgress by animateFloatAsState(
            targetValue = if (isExpanded) 1f else 0f,
            animationSpec = if (enableAnimation) {
                tween(durationMillis = 220, easing = FastOutSlowInEasing)
            } else {
                tween(0)
            },
            label = "collapsibleChipExpandProgress"
        )

        FlowRow(
            modifier = modifier
                .fillMaxWidth()
                .animateContentSize(
                    animationSpec = if (enableAnimation) {
                        tween(durationMillis = 220, easing = FastOutSlowInEasing)
                    } else {
                        tween(0)
                    }
                ),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (leadingContent != null) {
                Box(
                    modifier = Modifier.height(34.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    leadingContent()
                }
            }

            visibleOptions.forEach { option ->
                val isSelected = selectedOption == option
                val isExtraOption = option != primaryOption
                val tag = testTagProvider?.invoke(option)

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .then(if (tag != null) Modifier.testTag(tag) else Modifier)
                        .height(34.dp)
                        .graphicsLayer {
                            if (isExtraOption) {
                                val p = expandProgress.coerceIn(0f, 1f)
                                alpha = p
                                val s = 0.90f + (0.10f * p)
                                scaleX = s
                                scaleY = s
                            }
                        }
                        .clip(RoundedCornerShape(17.dp))
                        .background(
                            if (isSelected) {
                                Brush.linearGradient(listOf(colors.prStart, colors.prEnd))
                            } else {
                                SolidColor(colors.kb)
                            }
                        )
                        .border(
                            1.dp,
                            if (isSelected) Color.White.copy(alpha = 0.22f) else colors.kbd,
                            RoundedCornerShape(17.dp)
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            onOptionSelected(option)
                        }
                        .padding(horizontal = 14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (showCheckmark && isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Selected",
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                        Text(
                            text = labelProvider(option),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isSelected) Color.White else colors.txt,
                            fontFamily = FontFamily.SansSerif
                        )
                    }
                }
            }

            Box(
                modifier = Modifier.height(34.dp),
                contentAlignment = Alignment.Center
            ) {
                ExpandMoreArrowButton(
                    expanded = isExpanded,
                    onClick = { isExpanded = !isExpanded }
                )
            }
        }
        return
    }

    val density = LocalDensity.current
    val chipBounds = remember { mutableStateMapOf<String, Pair<Float, Float>>() }

    val activeBounds = chipBounds[selectedOption]
    val targetOffsetX = with(density) { (activeBounds?.first ?: 0f).toDp() }
    val targetWidth = with(density) { (activeBounds?.second ?: 0f).toDp() }

    val pillOffsetX by animateDpAsState(
        targetValue = targetOffsetX,
        animationSpec = if (enableAnimation) {
            spring(dampingRatio = 0.74f, stiffness = 460f)
        } else {
            tween(0)
        },
        label = "slidingPillOffsetX"
    )
    val pillWidth by animateDpAsState(
        targetValue = targetWidth,
        animationSpec = if (enableAnimation) {
            spring(dampingRatio = 0.74f, stiffness = 460f)
        } else {
            tween(0)
        },
        label = "slidingPillWidth"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leadingContent != null) {
            leadingContent()
            Spacer(modifier = Modifier.width(6.dp))
        }

        Box(contentAlignment = Alignment.CenterStart) {
            // Unselected track background shells behind each chip
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                options.forEach { option ->
                    val isSelected = selectedOption == option
                    val wPx = chipBounds[option]?.second ?: 0f
                    val wDp = with(density) { wPx.toDp() }
                    if (wDp > 0.dp) {
                        Box(
                            modifier = Modifier
                                .width(wDp)
                                .height(34.dp)
                                .clip(RoundedCornerShape(17.dp))
                                .background(colors.kb)
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) Color.Transparent else colors.kbd,
                                    shape = RoundedCornerShape(17.dp)
                                )
                        )
                    }
                }
            }

            // Sliding active gradient indicator pill
            if (activeBounds != null && pillWidth > 0.dp) {
                Box(
                    modifier = Modifier
                        .offset(x = pillOffsetX)
                        .width(pillWidth)
                        .height(34.dp)
                        .shadow(
                            elevation = 5.dp,
                            shape = RoundedCornerShape(17.dp),
                            ambientColor = colors.prs,
                            spotColor = colors.prs
                        )
                        .clip(RoundedCornerShape(17.dp))
                        .background(
                            Brush.linearGradient(listOf(colors.prStart, colors.prEnd))
                        )
                )
            }

            // Foreground interactive chip labels
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                options.forEach { option ->
                    val isSelected = selectedOption == option
                    val textColor by animateColorAsState(
                        targetValue = if (isSelected) Color.White else colors.txt,
                        animationSpec = tween(durationMillis = if (enableAnimation) 200 else 0),
                        label = "slidingChipText"
                    )
                    val tag = testTagProvider?.invoke(option)

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .then(if (tag != null) Modifier.testTag(tag) else Modifier)
                            .height(34.dp)
                            .onGloballyPositioned { coords ->
                                val x = coords.positionInParent().x
                                val w = coords.size.width.toFloat()
                                val current = chipBounds[option]
                                if (current == null || kotlin.math.abs(current.first - x) > 0.5f || kotlin.math.abs(current.second - w) > 0.5f) {
                                    chipBounds[option] = x to w
                                }
                            }
                            .clip(RoundedCornerShape(17.dp))
                            .then(
                                // Fallback background before first layout measurement
                                if (chipBounds[option] == null) {
                                    Modifier
                                        .background(
                                            if (isSelected) {
                                                Brush.linearGradient(listOf(colors.prStart, colors.prEnd))
                                            } else {
                                                SolidColor(colors.kb)
                                            }
                                        )
                                        .border(
                                            1.dp,
                                            if (isSelected) Color.Transparent else colors.kbd,
                                            RoundedCornerShape(17.dp)
                                        )
                                } else {
                                    Modifier
                                }
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                onOptionSelected(option)
                            }
                            .padding(horizontal = 14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (showCheckmark && isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                            Text(
                                text = labelProvider(option),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = textColor,
                                fontFamily = FontFamily.SansSerif
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Celebratory spring pop checkmark burst overlay triggered when completing a Buy, Sell,
 * Payment, or Expense transaction.
 */
@Composable
fun SuccessCheckmarkBurstOverlay(
    message: String?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visible = message != null
    var lastMessage by remember { mutableStateOf("") }
    if (message != null) {
        lastMessage = message
    }

    val burstProgress = remember { Animatable(0f) }
    val checkProgress = remember { Animatable(0f) }
    val badgeScale = remember { Animatable(0.4f) }

    LaunchedEffect(message) {
        if (message != null) {
            burstProgress.snapTo(0f)
            checkProgress.snapTo(0f)
            badgeScale.snapTo(0.45f)
            launch {
                badgeScale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(dampingRatio = 0.52f, stiffness = Spring.StiffnessMedium)
                )
            }
            launch {
                burstProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 720, easing = FastOutSlowInEasing)
                )
            }
            launch {
                delay(90)
                checkProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing)
                )
            }
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(160)) + scaleIn(initialScale = 0.82f, animationSpec = spring(dampingRatio = 0.65f)),
        exit = fadeOut(tween(220)) + scaleOut(targetScale = 0.9f, animationSpec = tween(220)),
        modifier = modifier.fillMaxSize()
    ) {
        val colors = SohailTheme.colors
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 56.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(
                modifier = Modifier
                    .scale(badgeScale.value)
                    .shadow(
                        elevation = 18.dp,
                        shape = RoundedCornerShape(26.dp),
                        ambientColor = Color(0xFF10B981).copy(alpha = 0.45f),
                        spotColor = Color(0xFF10B981).copy(alpha = 0.45f)
                    )
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                colors.gA,
                                colors.gB
                            )
                        )
                    )
                    .border(
                        width = 1.5.dp,
                        brush = Brush.linearGradient(
                            listOf(Color(0xFF34D399), Color(0xFF10B981).copy(alpha = 0.5f))
                        ),
                        shape = RoundedCornerShape(26.dp)
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onDismiss() }
                    .padding(horizontal = 22.dp, vertical = 14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Checkmark circle + particle burst canvas
                    Box(
                        modifier = Modifier.size(46.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val baseRadius = size.minDimension * 0.34f
                            val p = burstProgress.value

                            // Expanding shockwave ring
                            drawCircle(
                                color = Color(0xFF34D399).copy(alpha = (1f - p).coerceIn(0f, 1f) * 0.55f),
                                radius = baseRadius * (1f + p * 0.85f),
                                center = center,
                                style = Stroke(width = 2.2.dp.toPx())
                            )

                            // 8 celebratory burst particles around the badge
                            val particleColors = listOf(
                                Color(0xFF34D399),
                                Color(0xFF60A5FA),
                                Color(0xFFFBBF24),
                                Color(0xFFA78BFA)
                            )
                            for (i in 0 until 8) {
                                val angle = (i * 45.0) * (Math.PI / 180.0)
                                val dist = baseRadius * (0.95f + p * 0.85f)
                                val px = center.x + (cos(angle) * dist).toFloat()
                                val py = center.y + (sin(angle) * dist).toFloat()
                                val dotRadius = 2.6.dp.toPx() * (1f - p * 0.65f).coerceAtLeast(0f)
                                drawCircle(
                                    color = particleColors[i % particleColors.size].copy(alpha = (1f - p).coerceIn(0f, 1f)),
                                    radius = dotRadius,
                                    center = Offset(px, py)
                                )
                            }

                            // Core emerald circle
                            drawCircle(
                                brush = Brush.linearGradient(
                                    colors = listOf(Color(0xFF34D399), Color(0xFF059669))
                                ),
                                radius = baseRadius,
                                center = center
                            )

                            // Progressive checkmark draw
                            val cp = checkProgress.value
                            if (cp > 0f) {
                                val start = Offset(center.x - baseRadius * 0.42f, center.y + baseRadius * 0.02f)
                                val mid = Offset(center.x - baseRadius * 0.10f, center.y + baseRadius * 0.34f)
                                val end = Offset(center.x + baseRadius * 0.46f, center.y - baseRadius * 0.30f)

                                val path = Path().apply {
                                    moveTo(start.x, start.y)
                                    val firstSeg = (cp / 0.45f).coerceIn(0f, 1f)
                                    lineTo(
                                        start.x + (mid.x - start.x) * firstSeg,
                                        start.y + (mid.y - start.y) * firstSeg
                                    )
                                    if (cp > 0.45f) {
                                        val secondSeg = ((cp - 0.45f) / 0.55f).coerceIn(0f, 1f)
                                        lineTo(
                                            mid.x + (end.x - mid.x) * secondSeg,
                                            mid.y + (end.y - mid.y) * secondSeg
                                        )
                                    }
                                }
                                drawPath(
                                    path = path,
                                    color = Color.White,
                                    style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }
                        }
                    }

                    Column {
                        Text(
                            text = "SUCCESS",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp,
                            color = Color(0xFF10B981)
                        )
                        Text(
                            text = lastMessage,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = colors.txt
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PhotoUploadTile(
    label: String,
    isAdded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enableAnimation: Boolean = true
) {
    val colors = SohailTheme.colors
    val scale = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(92.dp)
            .scale(scale.value)
            .clip(RoundedCornerShape(18.dp))
            .background(colors.kb)
            .then(
                if (isAdded) {
                    Modifier.border(1.5.dp, Color(0xFF34D399), RoundedCornerShape(18.dp))
                } else {
                    Modifier.drawDashedBorder(1.5.dp, colors.kbd, 18.dp)
                }
            )
            .pointerInput(enableAnimation) {
                detectTapGestures(
                    onPress = {
                        if (enableAnimation) {
                            scope.launch { scale.animateTo(0.94f, spring(stiffness = Spring.StiffnessMedium)) }
                        }
                        tryAwaitRelease()
                        if (enableAnimation) {
                            scope.launch { scale.animateTo(1f, spring(stiffness = Spring.StiffnessMedium)) }
                        }
                    },
                    onTap = { onClick() }
                )
            }
            .padding(4.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Camera icon
            Canvas(modifier = Modifier.size(24.dp)) {
                val s = size.width / 24f
                val strokeColor = if (isAdded) Color(0xFF34D399) else colors.ac
                val path = Path().apply {
                    moveTo(4f * s, 8f * s)
                    lineTo(7f * s, 8f * s)
                    lineTo(9f * s, 5f * s)
                    lineTo(15f * s, 5f * s)
                    lineTo(17f * s, 8f * s)
                    lineTo(20f * s, 8f * s)
                    arcTo(Rect(18f * s, 8f * s, 20f * s, 10f * s), 0f, 90f, false)
                    lineTo(20f * s, 19f * s)
                    lineTo(4f * s, 19f * s)
                    close()
                }
                drawPath(path, color = strokeColor, style = Stroke(width = 1.8.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round))
                drawCircle(color = strokeColor, radius = 3.5f * s, center = Offset(12f * s, 13f * s), style = Stroke(width = 1.8.dp.toPx()))
            }
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.txt,
                fontFamily = FontFamily.SansSerif,
                textAlign = TextAlign.Center
            )
            if (isAdded) {
                Text(
                    text = "Added",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF34D399),
                    fontFamily = FontFamily.SansSerif
                )
            }
        }
    }
}

fun Modifier.drawDashedBorder(strokeWidth: Dp, color: Color, cornerRadius: Dp): Modifier =
    this.then(
        Modifier.drawWithContent {
            drawContent()
            val stroke = Stroke(
                width = strokeWidth.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
            )
            drawRoundRect(
                color = color,
                style = stroke,
                cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx())
            )
        }
    )

@Composable
fun AnimatedToggleSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String? = null
) {
    val colors = SohailTheme.colors
    val knobOffset by animateDpAsState(
        targetValue = if (checked) 18.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "knobOffset"
    )

    Box(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .size(width = 46.dp, height = 28.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (checked) colors.prStart else colors.kb)
            .border(1.dp, if (checked) Color.Transparent else colors.kbd, RoundedCornerShape(14.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(2.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = knobOffset)
                .size(22.dp)
                .shadow(elevation = 3.dp, shape = CircleShape)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}

@Composable
fun MiniButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 44.dp,
    horizontalPadding: Dp = 14.dp,
    fontSize: androidx.compose.ui.unit.TextUnit = 12.sp,
    cornerRadius: Dp = 14.dp
) {
    val colors = SohailTheme.colors
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(cornerRadius))
            .background(colors.kb)
            .border(1.dp, colors.kbd, RoundedCornerShape(cornerRadius))
            .clickable(onClick = onClick)
            .padding(horizontal = horizontalPadding)
    ) {
        Text(
            text = text,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            color = colors.ac,
            fontFamily = FontFamily.SansSerif,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SectionHeader(
    number: String,
    title: String,
    subtitle: String,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = SohailTheme.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.linearGradient(listOf(colors.iA, colors.iB))
                )
                .border(1.dp, colors.ibd, RoundedCornerShape(12.dp))
        ) {
            icon()
        }
        Column {
            Text(
                text = "$number. $title".uppercase(),
                fontSize = if (subtitle.isEmpty()) 11.sp else 9.sp,
                fontWeight = if (subtitle.isEmpty()) FontWeight.Bold else FontWeight.SemiBold,
                letterSpacing = 0.14.sp,
                color = if (subtitle.isEmpty()) colors.txt else colors.sub,
                fontFamily = FontFamily.SansSerif
            )
            if (subtitle.isNotEmpty()) {
                Text(
                    text = subtitle,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.txt,
                    fontFamily = FontFamily.SansSerif
                )
            }
        }
    }
}

@Composable
fun FormCaption(text: String, modifier: Modifier = Modifier) {
    val colors = SohailTheme.colors
    Text(
        text = text,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.4.sp,
        color = colors.sub,
        fontFamily = FontFamily.SansSerif,
        modifier = modifier
    )
}

@Composable
fun SectionHeader(text: String, modifier: Modifier = Modifier) {
    FormCaption(text = text, modifier = modifier)
}

@Composable
fun SmallDeleteButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Delete",
    iconOnly: Boolean = false,
    testTag: String = ""
) {
    val deleteRed = Color(0xFFEF4444)

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(7.dp))
            .background(deleteRed.copy(alpha = 0.14f))
            .border(1.dp, deleteRed.copy(alpha = 0.48f), RoundedCornerShape(7.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = if (iconOnly) 5.dp else 7.dp, vertical = 3.5.dp)
            .let { if (testTag.isNotEmpty()) it.testTag(testTag) else it },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.5.dp)
    ) {
        Canvas(modifier = Modifier.size(10.dp)) {
            val s = size.width / 24f
            val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            // Lid
            drawLine(
                color = deleteRed,
                start = Offset(4f * s, 6f * s),
                end = Offset(20f * s, 6f * s),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
            // Handle
            drawLine(
                color = deleteRed,
                start = Offset(9f * s, 3.5f * s),
                end = Offset(15f * s, 3.5f * s),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
            // Bin body
            val binPath = Path().apply {
                moveTo(6.5f * s, 6f * s)
                lineTo(7.5f * s, 20f * s)
                lineTo(16.5f * s, 20f * s)
                lineTo(17.5f * s, 6f * s)
            }
            drawPath(path = binPath, color = deleteRed, style = stroke)
            // Inner lines
            drawLine(
                color = deleteRed,
                start = Offset(10f * s, 10f * s),
                end = Offset(10f * s, 16.5f * s),
                strokeWidth = 1.6.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = deleteRed,
                start = Offset(14f * s, 10f * s),
                end = Offset(14f * s, 16.5f * s),
                strokeWidth = 1.6.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
        if (!iconOnly) {
            Text(
                text = label,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = deleteRed,
                fontFamily = FontFamily.SansSerif,
                maxLines = 1,
                softWrap = false,
                style = TextStyle(
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                    lineHeight = 10.sp
                )
            )
        }
    }
}

