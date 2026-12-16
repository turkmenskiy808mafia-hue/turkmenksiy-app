package com.turkmenksiy.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp
import com.turkmenksiy.app.R

val googleFontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

val RoundFont = FontFamily(
    Font(googleFont = GoogleFont("Rubik"), fontProvider = googleFontProvider, weight = FontWeight.Normal),
    Font(googleFont = GoogleFont("Rubik"), fontProvider = googleFontProvider, weight = FontWeight.Medium),
    Font(googleFont = GoogleFont("Rubik"), fontProvider = googleFontProvider, weight = FontWeight.Bold),
    Font(googleFont = GoogleFont("Rubik"), fontProvider = googleFontProvider, weight = FontWeight.Black)
)

val AppTypography = Typography(
    displayLarge = TextStyle(fontFamily = RoundFont, fontWeight = FontWeight.Black, fontSize = 34.sp, color = DeepInk),
    headlineLarge = TextStyle(fontFamily = RoundFont, fontWeight = FontWeight.Bold, fontSize = 26.sp, color = DeepInk),
    headlineMedium = TextStyle(fontFamily = RoundFont, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = DeepInk),
    titleLarge = TextStyle(fontFamily = RoundFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = DeepInk),
    titleMedium = TextStyle(fontFamily = RoundFont, fontWeight = FontWeight.Medium, fontSize = 16.sp, color = DeepInk),
    bodyLarge = TextStyle(fontFamily = RoundFont, fontWeight = FontWeight.Normal, fontSize = 15.sp, color = DeepInk),
    bodyMedium = TextStyle(fontFamily = RoundFont, fontWeight = FontWeight.Normal, fontSize = 13.sp, color = MutedText),
    labelLarge = TextStyle(fontFamily = RoundFont, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = WarmSurface),
    labelSmall = TextStyle(fontFamily = RoundFont, fontWeight = FontWeight.Medium, fontSize = 11.sp, color = MutedText)
)
