package org.digitale_barrierefreiheit.mobile.app.core.theming

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle

/**
 * These text styles after [change] was applied to every single one that the
 * app uses.
 */
internal fun Typography.withEveryStyle(change: (TextStyle) -> TextStyle): Typography = copy(
    displayLarge = change(displayLarge),
    displayMedium = change(displayMedium),
    displaySmall = change(displaySmall),
    headlineLarge = change(headlineLarge),
    headlineMedium = change(headlineMedium),
    headlineSmall = change(headlineSmall),
    titleLarge = change(titleLarge),
    titleMedium = change(titleMedium),
    titleSmall = change(titleSmall),
    bodyLarge = change(bodyLarge),
    bodyMedium = change(bodyMedium),
    bodySmall = change(bodySmall),
    labelLarge = change(labelLarge),
    labelMedium = change(labelMedium),
    labelSmall = change(labelSmall),
)
