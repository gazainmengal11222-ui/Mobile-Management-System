package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Palette tokens exactly from the HTML specification

object SohailPalette {
    // Light Mode Colors
    val LightTxt = Color(0xFF1D1A57)
    val LightSub = Color(0xFF3B3880)
    val LightAc = Color(0xFF4338CA)
    val LightHb = Color(0x8C1D1A57) // rgba(29,26,87,.55)
    val LightGa = Color(0x8CFFFFFF) // rgba(255,255,255,.55)
    val LightGb = Color(0x3DFFFFFF) // rgba(255,255,255,.24)
    val LightBd = Color(0xB3FFFFFF) // rgba(255,255,255,.7)
    val LightHi = Color(0xFFFFFFFF)
    val LightShc = Color(0x40463CAA) // rgba(70,60,170,.25)
    val LightIa = Color(0xFAFFFFFF) // rgba(255,255,255,.98)
    val LightIb = Color(0x8CFFFFFF) // rgba(255,255,255,.55)
    val LightIbd = Color(0xFFFFFFFF)
    val LightIsh = Color(0x473C32A0) // rgba(60,50,160,.28)
    val LightIin = Color(0x478C8CFF) // rgba(140,140,255,.28)
    val LightKb = Color(0x73FFFFFF) // rgba(255,255,255,.45)
    val LightKbd = Color(0xBFFFFFFF) // rgba(255,255,255,.75)
    val LightKnStart = Color(0xFFFFFFFF)
    val LightKnEnd = Color(0xFFDCDCFF)
    val LightS1 = Color(0xB3FFFFFF) // rgba(255,255,255,.7)
    val LightS2 = Color(0xCCFF8FC2) // rgba(255,143,194,.8)
    val LightS3 = Color(0xB36F7BFF) // rgba(111,123,255,.7)

    val LightA1 = Color(0xFF6AA5FF); val LightB1 = Color(0xFF2F5FE8)
    val LightA2 = Color(0xFFFF8AA5); val LightB2 = Color(0xFFE5365F)
    val LightA3 = Color(0xFFB48CFF); val LightB3 = Color(0xFF6A3FE0)
    val LightA4 = Color(0xFF4FE0A0); val LightB4 = Color(0xFF12A05F)
    val LightA5 = Color(0xFFFFC060); val LightB5 = Color(0xFFFF6F2C)
    val LightA6 = Color(0xFF5FE3EE); val LightB6 = Color(0xFF1B8FE0)

    val LightPrStart = Color(0xFF1F66FF); val LightPrEnd = Color(0xFF0A3FD4)
    val LightPrs = Color(0x731450E6) // rgba(20,80,230,.45)
    val LightTrk = Color(0x80FFFFFF) // rgba(255,255,255,.5)

    // Dark Mode Colors - Matched to Photoshop Design
    val DarkTxt = Color(0xFFFFFFFF)
    val DarkSub = Color(0xFFC89F7D)
    val DarkAc = Color(0xFFF5A623)
    val DarkHb = Color(0x99F4E7D6) // rgba(244,231,214,.6)
    val DarkGa = Color(0xFF241A14) // warm dark card top
    val DarkGb = Color(0xFF16100D) // warm dark card bottom
    val DarkBd = Color(0xFF4A372C) // warm bronze card border
    val DarkHi = Color(0x33FFD2A0)
    val DarkShc = Color(0x99000000)
    val DarkIa = Color(0xFF2B201A) // shortcut button top
    val DarkIb = Color(0xFF1E1511) // shortcut button bottom
    val DarkIbd = Color(0xFF523E32) // shortcut button border
    val DarkIsh = Color(0x8C000000)
    val DarkIin = Color(0x2EFFB05A)
    val DarkKb = Color(0xFF221914) // status pill background
    val DarkKbd = Color(0xFF3E2D24) // status pill border
    val DarkKnStart = Color(0xFFF0C08A)
    val DarkKnEnd = Color(0xFFB9702F)
    val DarkS1 = Color(0x8CC47034)
    val DarkS2 = Color(0xBF8C4A1C)
    val DarkS3 = Color(0xE6462A16)

    // Gold gradient for shortcut action icons in dark mode
    val DarkA1 = Color(0xFFF6C878); val DarkB1 = Color(0xFFC88A36)
    val DarkA2 = Color(0xFFF6C878); val DarkB2 = Color(0xFFC88A36)
    val DarkA3 = Color(0xFFF6C878); val DarkB3 = Color(0xFFC88A36)
    val DarkA4 = Color(0xFFF6C878); val DarkB4 = Color(0xFFC88A36)
    val DarkA5 = Color(0xFFF6C878); val DarkB5 = Color(0xFFC88A36)
    val DarkA6 = Color(0xFFF6C878); val DarkB6 = Color(0xFFC88A36)

    val DarkPrStart = Color(0xFF1EC881); val DarkPrEnd = Color(0xFF10B981) // Green buy button
    val DarkPrs = Color(0x6610B981)
    val DarkTrk = Color(0x1FFFF2C4)

    // Status dots
    val DotPta = Color(0xFF34D399)
    val DotNonPta = Color(0xFFFB5F7E)
    val DotJv = Color(0xFFFBB324)
    val DotSimLocked = Color(0xFF9B6BFF)
    val DotCpid = Color(0xFF4F8BFF)
    val DotPunch = Color(0xFF20C5B5)
    val DotActive = Color(0xFF4CD964)
    val DotNonActive = Color(0xFF94A3B8)
    val DotSimWorking = Color(0xFF6366F1)
}

data class AppThemeColors(
    val isDark: Boolean,
    val txt: Color,
    val sub: Color,
    val ac: Color,
    val hb: Color,
    val gA: Color,
    val gB: Color,
    val bd: Color,
    val hi: Color,
    val shc: Color,
    val iA: Color,
    val iB: Color,
    val ibd: Color,
    val ish: Color,
    val iin: Color,
    val kb: Color,
    val kbd: Color,
    val s1: Color,
    val s2: Color,
    val s3: Color,
    val a1: Color, val b1: Color,
    val a2: Color, val b2: Color,
    val a3: Color, val b3: Color,
    val a4: Color, val b4: Color,
    val a5: Color, val b5: Color,
    val a6: Color, val b6: Color,
    val prStart: Color,
    val prEnd: Color,
    val prs: Color,
    val trk: Color
)

fun getAppColors(dark: Boolean): AppThemeColors {
    return if (dark) {
        AppThemeColors(
            isDark = true,
            txt = SohailPalette.DarkTxt,
            sub = SohailPalette.DarkSub,
            ac = SohailPalette.DarkAc,
            hb = SohailPalette.DarkHb,
            gA = SohailPalette.DarkGa,
            gB = SohailPalette.DarkGb,
            bd = SohailPalette.DarkBd,
            hi = SohailPalette.DarkHi,
            shc = SohailPalette.DarkShc,
            iA = SohailPalette.DarkIa,
            iB = SohailPalette.DarkIb,
            ibd = SohailPalette.DarkIbd,
            ish = SohailPalette.DarkIsh,
            iin = SohailPalette.DarkIin,
            kb = SohailPalette.DarkKb,
            kbd = SohailPalette.DarkKbd,
            s1 = SohailPalette.DarkS1,
            s2 = SohailPalette.DarkS2,
            s3 = SohailPalette.DarkS3,
            a1 = SohailPalette.DarkA1, b1 = SohailPalette.DarkB1,
            a2 = SohailPalette.DarkA2, b2 = SohailPalette.DarkB2,
            a3 = SohailPalette.DarkA3, b3 = SohailPalette.DarkB3,
            a4 = SohailPalette.DarkA4, b4 = SohailPalette.DarkB4,
            a5 = SohailPalette.DarkA5, b5 = SohailPalette.DarkB5,
            a6 = SohailPalette.DarkA6, b6 = SohailPalette.DarkB6,
            prStart = SohailPalette.DarkPrStart,
            prEnd = SohailPalette.DarkPrEnd,
            prs = SohailPalette.DarkPrs,
            trk = SohailPalette.DarkTrk
        )
    } else {
        AppThemeColors(
            isDark = false,
            txt = SohailPalette.LightTxt,
            sub = SohailPalette.LightSub,
            ac = SohailPalette.LightAc,
            hb = SohailPalette.LightHb,
            gA = SohailPalette.LightGa,
            gB = SohailPalette.LightGb,
            bd = SohailPalette.LightBd,
            hi = SohailPalette.LightHi,
            shc = SohailPalette.LightShc,
            iA = SohailPalette.LightIa,
            iB = SohailPalette.LightIb,
            ibd = SohailPalette.LightIbd,
            ish = SohailPalette.LightIsh,
            iin = SohailPalette.LightIin,
            kb = SohailPalette.LightKb,
            kbd = SohailPalette.LightKbd,
            s1 = SohailPalette.LightS1,
            s2 = SohailPalette.LightS2,
            s3 = SohailPalette.LightS3,
            a1 = SohailPalette.LightA1, b1 = SohailPalette.LightB1,
            a2 = SohailPalette.LightA2, b2 = SohailPalette.LightB2,
            a3 = SohailPalette.LightA3, b3 = SohailPalette.LightB3,
            a4 = SohailPalette.LightA4, b4 = SohailPalette.LightB4,
            a5 = SohailPalette.LightA5, b5 = SohailPalette.LightB5,
            a6 = SohailPalette.LightA6, b6 = SohailPalette.LightB6,
            prStart = SohailPalette.LightPrStart,
            prEnd = SohailPalette.LightPrEnd,
            prs = SohailPalette.LightPrs,
            trk = SohailPalette.LightTrk
        )
    }
}
