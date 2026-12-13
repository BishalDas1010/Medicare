package com.example.madicare.ui.theme

import androidx.compose.ui.graphics.Color

// Home Page / App UI Color Scheme (Teal / Mist / Amber)
val HomeMist = Color(0xFFF3F7F6)
val HomeTint = Color(0xFFDDEBEC)
val HomeTintDeep = Color(0xFFC3DCDF)
val HomeDeep = Color(0xFF12383C)
val HomeTeal = Color(0xFF2F8F94)
val HomeAmber = Color(0xFFF0A24B)
val HomeAmberText = Color(0xFF8A4F08)

// Mapped Brand Colors (adopting Home page color scheme app-wide)
val PrimaryGreen = HomeDeep
val PrimaryGreenDark = Color(0xFF0C2528)
val PrimaryGreenLight = HomeTeal
val LightGreenBg = HomeTint
val LightGreenSoft = Color(0xFFEAF1F1)

// Text Colors
val TextMain = Color(0xFF111827)
val TextDark = Color(0xFF1E1E1E)
val TextSub = Color(0xFF6B7280)
val TextGray = Color(0xFF8E8E93)

// Background & Card Colors
val ScreenBg = HomeMist
val CardBg = Color.White
val BackgroundGray = Color(0xFFF3F7F6)
val FieldBgColor = Color(0xFFFAFCFC)
val LightGrayBg = Color(0xFFEEF4F4)
val GrayUpcomingBg = Color(0xFFF3F7F6)
val GrayUpcomingIconBg = Color(0xFFDDEBEC)
val BorderColor = HomeTintDeep

// Status & Alert Colors
val DangerRed = Color(0xFFD32F2F)
val RedSoft = Color(0xFFFDECEC)
val WarningAmber = HomeAmber

// Chip & Progress Colors
val ProgressGreen = HomeTeal
val ProgressBg = Color(0xFFEEF4F4)
val ChipSelectedBg = HomeDeep
val ChipUnselectedBg = Color(0xFFEEF4F4)

// Alarm & Gradient Colors
val ActiveTop = HomeTeal
val ActiveBottom = HomeDeep
val SuccessTop = Color(0xFF34D399)
val SuccessBottom = Color(0xFF047857)
val AlertTop = Color(0xFFFF8A65)
val AlertBottom = Color(0xFFC62839)

// Material3 Theme Default Tokens
val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)

// ==========================================
// Add / Theme Color Scheme (Light & Dark)
// ==========================================
data class AddColors(
    val background: Color,
    val surface: Color,
    val fieldBg: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val primary: Color,
    val primaryText: Color,
    val tintBg: Color,
    val tintIcon: Color,
    val yellowBg: Color,
    val yellow: Color,
    val peachBg: Color,
    val peach: Color,
    val heroBg: Color,
    val line: Color,
    val error: Color,
    val errorBg: Color
)

val LightAddColors = AddColors(
    background = Color(0xFFF4F8F7),
    surface = Color.White,
    fieldBg = Color(0xFFF4F8F7),
    textPrimary = Color(0xFF14363F),
    textSecondary = Color(0xFF5E7A80),
    primary = Color(0xFF2E8F94),
    primaryText = Color(0xFF247A7F),
    tintBg = Color(0xFFDFF3EA),
    tintIcon = Color(0xFF2FAE7C),
    yellowBg = Color(0xFFFFF1C9),
    yellow = Color(0xFFF5B82E),
    peachBg = Color(0xFFFDE9E0),
    peach = Color(0xFFEF8A63),
    heroBg = Color(0xFFD9F2E6),
    line = Color(0xFFE6EFED),
    error = Color(0xFFC0392B),
    errorBg = Color(0xFFFDEDEC)
)

val DarkAddColors = AddColors(
    background = Color(0xFF0F1B1C),
    surface = Color(0xFF172628),
    fieldBg = Color(0xFF1D3033),
    textPrimary = Color(0xFFF2F7F6),
    textSecondary = Color(0xFFA2B6B9),
    primary = Color(0xFF2E8F94),
    primaryText = Color(0xFF5CC9C4),
    tintBg = Color(0xFF173A33),
    tintIcon = Color(0xFF4FD3A0),
    yellowBg = Color(0xFF3A3217),
    yellow = Color(0xFFFFC94D),
    peachBg = Color(0xFF3A2219),
    peach = Color(0xFFFF9C7D),
    heroBg = Color(0xFF1A3F37),
    line = Color(0xFF2A4245),
    error = Color(0xFFFF8A80),
    errorBg = Color(0xFF3A1F1D)
)
