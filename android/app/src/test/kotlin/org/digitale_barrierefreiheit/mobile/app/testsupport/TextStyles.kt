package org.digitale_barrierefreiheit.mobile.app.testsupport

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle

/**
 * All text styles that the components of the app take from [typography].
 */
fun stylesOf(typography: Typography): List<TextStyle> = with(typography) {
    listOf(
        displayLarge, displayMedium, displaySmall,
        headlineLarge, headlineMedium, headlineSmall,
        titleLarge, titleMedium, titleSmall,
        bodyLarge, bodyMedium, bodySmall,
        labelLarge, labelMedium, labelSmall,
    )
}
