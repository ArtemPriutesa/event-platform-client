package ua.education.eventplatform.presentation.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import eventplatform.shared.generated.resources.Outfit_VariableFont_wght
import eventplatform.shared.generated.resources.PlusJakartaSans_VariableFont_wght
import eventplatform.shared.generated.resources.Res
import org.jetbrains.compose.resources.Font

val MonoTextStyle = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontWeight = FontWeight.Medium,
    fontSize = 13.sp,
    lineHeight = 18.sp,
    letterSpacing = 0.sp,
    fontFeatureSettings = "tnum"
)

@Composable
fun rememberAppTypography(): Typography {
    val plusJakartaSans = FontFamily(
        Font(Res.font.PlusJakartaSans_VariableFont_wght, FontWeight.Normal),
        Font(Res.font.PlusJakartaSans_VariableFont_wght, FontWeight.Medium),
        Font(Res.font.PlusJakartaSans_VariableFont_wght, FontWeight.SemiBold),
        Font(Res.font.PlusJakartaSans_VariableFont_wght, FontWeight.Bold)
    )

    val outfit = FontFamily(
        Font(Res.font.Outfit_VariableFont_wght, FontWeight.Normal),
        Font(Res.font.Outfit_VariableFont_wght, FontWeight.Medium),
        Font(Res.font.Outfit_VariableFont_wght, FontWeight.SemiBold),
        Font(Res.font.Outfit_VariableFont_wght, FontWeight.Bold)
    )

    return remember(plusJakartaSans, outfit) {
        Typography(
            displayLarge = TextStyle(
                fontFamily = outfit,
                fontWeight = FontWeight.Bold,
                fontSize = 40.sp,
                lineHeight = 48.sp,
                letterSpacing = (-0.5).sp
            ),
            displayMedium = TextStyle(
                fontFamily = outfit,
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp,
                lineHeight = 36.sp,
                letterSpacing = (-0.25).sp
            ),
            displaySmall = TextStyle(
                fontFamily = outfit,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                lineHeight = 34.sp,
                letterSpacing = (-0.25).sp
            ),
            headlineLarge = TextStyle(
                fontFamily = outfit,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                lineHeight = 34.sp,
                letterSpacing = (-0.25).sp
            ),
            headlineMedium = TextStyle(
                fontFamily = outfit,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                lineHeight = 30.sp,
                letterSpacing = 0.sp
            ),
            headlineSmall = TextStyle(
                fontFamily = outfit,
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp,
                lineHeight = 26.sp,
                letterSpacing = 0.sp
            ),
            titleLarge = TextStyle(
                fontFamily = outfit,
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp,
                lineHeight = 26.sp,
                letterSpacing = 0.sp
            ),
            titleMedium = TextStyle(
                fontFamily = outfit,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                letterSpacing = 0.sp
            ),
            titleSmall = TextStyle(
                fontFamily = outfit,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                letterSpacing = 0.sp
            ),
            bodyLarge = TextStyle(
                fontFamily = plusJakartaSans,
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp,
                lineHeight = 24.sp,
                letterSpacing = 0.sp
            ),
            bodyMedium = TextStyle(
                fontFamily = plusJakartaSans,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                letterSpacing = 0.sp
            ),
            bodySmall = TextStyle(
                fontFamily = plusJakartaSans,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                letterSpacing = 0.1.sp
            ),
            labelLarge = TextStyle(
                fontFamily = plusJakartaSans,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                letterSpacing = 0.1.sp
            ),
            labelMedium = TextStyle(
                fontFamily = plusJakartaSans,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                letterSpacing = 0.2.sp
            ),
            labelSmall = TextStyle(
                fontFamily = plusJakartaSans,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                letterSpacing = 0.2.sp
            )
        )
    }
}
