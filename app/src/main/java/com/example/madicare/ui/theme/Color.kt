
package com.example.madicare.ui.theme

import androidx.compose.ui.graphics.Color

// ==========================================
// Main Brand Colors – Madicare Medical Green
// ==========================================

val HomeMist = Color(0xFFF7F9F7)
val HomeTint = Color(0xFFE8F3EE)
val HomeTintDeep = Color(0xFFD5E6DD)

val HomeDeep = Color(0xFF176B52)
val HomeTeal = Color(0xFF42A982)

val HomeAmber = Color(0xFFF2A65A)
val HomeAmberText = Color(0xFF8A541D)

// Mapped Brand Colors
val PrimaryGreen = HomeDeep
val PrimaryGreenDark = Color(0xFF104B3A)
val PrimaryGreenLight = HomeTeal
val LightGreenBg = HomeTint
val LightGreenSoft = Color(0xFFF0F6F2)

// Text Colors
val TextMain = Color(0xFF24352E)
val TextDark = Color(0xFF20332C)
val TextSub = Color(0xFF64756D)
val TextGray = Color(0xFF84938B)

// Background & Card Colors
val ScreenBg = HomeMist
val CardBg = Color.White
val BackgroundGray = Color(0xFFF7F9F7)
val FieldBgColor = Color(0xFFFBFCFB)
val LightGrayBg = Color(0xFFF0F4F1)
val GrayUpcomingBg = Color(0xFFF7F9F7)
val GrayUpcomingIconBg = Color(0xFFE8F3EE)
val BorderColor = HomeTintDeep

// Status & Alert Colors
val DangerRed = Color(0xFFD9534F)
val RedSoft = Color(0xFFFCEDEC)
val WarningAmber = HomeAmber

// Chip & Progress Colors
val ProgressGreen = HomeTeal
val ProgressBg = Color(0xFFE8F3EE)
val ChipSelectedBg = HomeDeep
val ChipUnselectedBg = Color(0xFFF0F4F1)

// Alarm & Gradient Colors
val ActiveTop = Color(0xFF42A982)
val ActiveBottom = Color(0xFF176B52)

val SuccessTop = Color(0xFF65C99B)
val SuccessBottom = Color(0xFF26845F)

val AlertTop = Color(0xFFF6BE83)
val AlertBottom = Color(0xFFE58A42)

// Material3 Theme Default Tokens
val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650A4)
val PurpleGrey40 = Color(0xFF625B71)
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

// ==========================================
// Light Theme
// ==========================================

val LightAddColors = AddColors(
    background = Color(0xFFF7F9F7),
    surface = Color.White,
    fieldBg = Color(0xFFFBFCFB),
    textPrimary = Color(0xFF24352E),
    textSecondary = Color(0xFF64756D),
    primary = Color(0xFF176B52),
    primaryText = Color(0xFF176B52),
    tintBg = Color(0xFFE8F3EE),
    tintIcon = Color(0xFF42A982),
    yellowBg = Color(0xFFFFF3E5),
    yellow = Color(0xFFF2A65A),
    peachBg = Color(0xFFFFEEE4),
    peach = Color(0xFFE58A42),
    heroBg = Color(0xFFE8F3EE),
    line = Color(0xFFD5E6DD),
    error = Color(0xFFD9534F),
    errorBg = Color(0xFFFCEDEC)
)

// ==========================================
// Dark Theme
// ==========================================

val DarkAddColors = AddColors(
    background = Color(0xFF101C17),
    surface = Color(0xFF192720),
    fieldBg = Color(0xFF21342A),
    textPrimary = Color(0xFFF1F7F3),
    textSecondary = Color(0xFFA6B9AD),
    primary = Color(0xFF42A982),
    primaryText = Color(0xFF72D1A6),
    tintBg = Color(0xFF1D3C2F),
    tintIcon = Color(0xFF65C99B),
    yellowBg = Color(0xFF3B301F),
    yellow = Color(0xFFF6BE83),
    peachBg = Color(0xFF3D2920),
    peach = Color(0xFFFFA477),
    heroBg = Color(0xFF1D4030),
    line = Color(0xFF30473A),
    error = Color(0xFFFF8A80),
    errorBg = Color(0xFF3A211F)
)
