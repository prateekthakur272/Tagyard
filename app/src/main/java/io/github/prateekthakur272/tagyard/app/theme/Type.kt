package io.github.prateekthakur272.tagyard.app.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import io.github.prateekthakur272.tagyard.R

/** Plus Jakarta Sans, one variable font. Android 7 ignores the weight axis and synthesises bold. */
@OptIn(ExperimentalTextApi::class)
private val Jakarta = FontFamily(
    listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold, FontWeight.ExtraBold).map {
        Font(R.font.plus_jakarta_sans, it, variationSettings = FontVariation.Settings(FontVariation.weight(it.weight)))
    },
)

val TagyardTypography = Typography().run {
    fun TextStyle.jakarta(weight: FontWeight? = null) =
        copy(fontFamily = Jakarta, fontWeight = weight ?: fontWeight, letterSpacing = letterSpacing * 0.4f)
    Typography(
        displayLarge = displayLarge.jakarta(),
        displayMedium = displayMedium.jakarta(),
        displaySmall = displaySmall.jakarta(),
        headlineLarge = headlineLarge.jakarta(FontWeight.ExtraBold),
        headlineMedium = headlineMedium.jakarta(FontWeight.ExtraBold),
        headlineSmall = headlineSmall.jakarta(FontWeight.ExtraBold),
        titleLarge = titleLarge.jakarta(FontWeight.Bold),
        titleMedium = titleMedium.jakarta(FontWeight.Bold),
        titleSmall = titleSmall.jakarta(FontWeight.SemiBold),
        bodyLarge = bodyLarge.jakarta(),
        bodyMedium = bodyMedium.jakarta(),
        bodySmall = bodySmall.jakarta(),
        labelLarge = labelLarge.jakarta(FontWeight.SemiBold),
        labelMedium = labelMedium.jakarta(),
        labelSmall = labelSmall.jakarta(),
    )
}
