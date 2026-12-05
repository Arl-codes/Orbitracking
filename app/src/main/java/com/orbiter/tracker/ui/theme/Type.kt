package com.aether.tracker.ui.theme
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
import com.aether.tracker.R

val AetherSans = FontFamily(Font(R.font.syncopate_regular, FontWeight.Normal))
val AetherCursive = FontFamily(Font(R.font.great_vibes_regular, FontWeight.Normal))

val Typography = Typography(
    titleLarge = TextStyle(fontFamily = AetherSans, fontSize = 24.sp, letterSpacing = 2.sp),
    bodyMedium = TextStyle(fontFamily = AetherSans, fontSize = 12.sp, letterSpacing = 1.sp),
    displayLarge = TextStyle(fontFamily = AetherCursive, fontSize = 40.sp)
)