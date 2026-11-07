package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val LocalAppColors = staticCompositionLocalOf { getAppColors(false) }

object SohailTheme {
    val colors: AppThemeColors
        @Composable
        @ReadOnlyComposable
        get() = LocalAppColors.current
}

@Composable
private fun animateThemeColor(target: Color, enabled: Boolean, label: String): Color {
    val spec = if (enabled) {
        tween<Color>(durationMillis = 400, easing = FastOutSlowInEasing)
    } else {
        tween(durationMillis = 0)
    }
    val animated by animateColorAsState(targetValue = target, animationSpec = spec, label = label)
    return animated
}

@Composable
fun SohailMobileZoneTheme(
    darkTheme: Boolean = false,
    animationsEnabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val raw = getAppColors(darkTheme)
    val appColors = AppThemeColors(
        isDark = raw.isDark,
        txt = animateThemeColor(raw.txt, animationsEnabled, "txt"),
        sub = animateThemeColor(raw.sub, animationsEnabled, "sub"),
        ac = animateThemeColor(raw.ac, animationsEnabled, "ac"),
        hb = animateThemeColor(raw.hb, animationsEnabled, "hb"),
        gA = animateThemeColor(raw.gA, animationsEnabled, "gA"),
        gB = animateThemeColor(raw.gB, animationsEnabled, "gB"),
        bd = animateThemeColor(raw.bd, animationsEnabled, "bd"),
        hi = animateThemeColor(raw.hi, animationsEnabled, "hi"),
        shc = animateThemeColor(raw.shc, animationsEnabled, "shc"),
        iA = animateThemeColor(raw.iA, animationsEnabled, "iA"),
        iB = animateThemeColor(raw.iB, animationsEnabled, "iB"),
        ibd = animateThemeColor(raw.ibd, animationsEnabled, "ibd"),
        ish = animateThemeColor(raw.ish, animationsEnabled, "ish"),
        iin = animateThemeColor(raw.iin, animationsEnabled, "iin"),
        kb = animateThemeColor(raw.kb, animationsEnabled, "kb"),
        kbd = animateThemeColor(raw.kbd, animationsEnabled, "kbd"),
        s1 = animateThemeColor(raw.s1, animationsEnabled, "s1"),
        s2 = animateThemeColor(raw.s2, animationsEnabled, "s2"),
        s3 = animateThemeColor(raw.s3, animationsEnabled, "s3"),
        a1 = animateThemeColor(raw.a1, animationsEnabled, "a1"),
        b1 = animateThemeColor(raw.b1, animationsEnabled, "b1"),
        a2 = animateThemeColor(raw.a2, animationsEnabled, "a2"),
        b2 = animateThemeColor(raw.b2, animationsEnabled, "b2"),
        a3 = animateThemeColor(raw.a3, animationsEnabled, "a3"),
        b3 = animateThemeColor(raw.b3, animationsEnabled, "b3"),
        a4 = animateThemeColor(raw.a4, animationsEnabled, "a4"),
        b4 = animateThemeColor(raw.b4, animationsEnabled, "b4"),
        a5 = animateThemeColor(raw.a5, animationsEnabled, "a5"),
        b5 = animateThemeColor(raw.b5, animationsEnabled, "b5"),
        a6 = animateThemeColor(raw.a6, animationsEnabled, "a6"),
        b6 = animateThemeColor(raw.b6, animationsEnabled, "b6"),
        prStart = animateThemeColor(raw.prStart, animationsEnabled, "prStart"),
        prEnd = animateThemeColor(raw.prEnd, animationsEnabled, "prEnd"),
        prs = animateThemeColor(raw.prs, animationsEnabled, "prs"),
        trk = animateThemeColor(raw.trk, animationsEnabled, "trk")
    )

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = appColors.ac,
            onPrimary = appColors.txt,
            background = appColors.txt,
            surface = appColors.kb
        )
    } else {
        lightColorScheme(
            primary = appColors.ac,
            onPrimary = appColors.txt,
            background = appColors.txt,
            surface = appColors.kb
        )
    }

    CompositionLocalProvider(LocalAppColors provides appColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

