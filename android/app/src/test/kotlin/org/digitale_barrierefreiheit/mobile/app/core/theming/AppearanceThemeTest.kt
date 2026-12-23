package org.digitale_barrierefreiheit.mobile.app.core.theming

import android.app.UiModeManager
import android.content.res.Configuration
import android.graphics.drawable.ColorDrawable
import android.view.Window
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowInsetsControllerCompat
import org.digitale_barrierefreiheit.mobile.app.domain.model.AppearanceSettings
import org.digitale_barrierefreiheit.mobile.app.domain.model.ColorSchemeMode
import org.digitale_barrierefreiheit.mobile.app.domain.model.TextSizeLevel
import org.digitale_barrierefreiheit.mobile.app.domain.model.VisualStyle
import org.digitale_barrierefreiheit.mobile.app.testsupport.DeviceFontScale
import org.digitale_barrierefreiheit.mobile.app.testsupport.TestActivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * UI component specification for [AppearanceTheme] (FR-02, FR-05,
 * AGENTS.md §4.2, §4.3).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h640dp")
class AppearanceThemeTest {

    @get:Rule
    val composeRule = createAndroidComposeRule(activityClass = TestActivity::class.java)

    @Test
    fun should_apply_the_normal_light_variant_for_light_settings() {
        val observed = observeThemeFor(
            AppearanceSettings(colorSchemeMode = ColorSchemeMode.Light),
        )
        assertEquals(BrandColorPalette.surfaceLight, observed.background)
        assertEquals(BrandColorPalette.onLightPrimary, observed.onBackground)
        assertFalse(observed.highContrast)
    }

    @Test
    fun should_apply_the_normal_dark_variant_for_dark_settings() {
        val observed = observeThemeFor(
            AppearanceSettings(colorSchemeMode = ColorSchemeMode.Dark),
        )
        assertEquals(BrandColorPalette.surfaceDark, observed.background)
        assertEquals(BrandColorPalette.onDarkPrimary, observed.onBackground)
        assertFalse(observed.highContrast)
    }

    @Test
    fun should_apply_the_high_contrast_dark_variant_for_high_contrast_settings() {
        val observed = observeThemeFor(
            AppearanceSettings(
                colorSchemeMode = ColorSchemeMode.Dark,
                visualStyle = VisualStyle.HighContrast,
            ),
        )
        assertEquals(BrandColorPalette.surfaceBlack, observed.background)
        assertEquals(BrandColorPalette.surfaceLight, observed.onBackground)
        assertEquals(BrandColorPalette.brandMagentaBright, observed.primary)
        assertTrue(observed.highContrast)
    }

    @Test
    fun should_apply_high_contrast_when_the_device_asks_for_more_contrast() {
        shadowOf(uiModeManager()).setContrast(1.0f)
        val observed = observeThemeFor(AppearanceSettings(colorSchemeMode = ColorSchemeMode.Dark))
        assertTrue(observed.highContrast)
        assertEquals(BrandColorPalette.surfaceBlack, observed.background)
    }

    @Test
    @Config(sdk = [32])
    fun should_keep_the_normal_variant_on_devices_without_a_contrast_setting() {
        val observed = observeThemeFor(AppearanceSettings(colorSchemeMode = ColorSchemeMode.Light))
        assertFalse(observed.highContrast)
    }

    @Test
    fun should_multiply_the_app_text_factor_on_top_of_the_system_scale() {
        var systemFontScale: Float? = null
        var themedFontScale: Float? = null
        composeRule.setContent {
            val systemDensity = LocalDensity.current
            LaunchedEffect(Unit) { systemFontScale = systemDensity.fontScale }
            AppearanceTheme(
                appearanceSettings = AppearanceSettings(textSizeLevel = TextSizeLevel.ExtraLarge),
            ) {
                val themedDensity = LocalDensity.current
                LaunchedEffect(themedDensity.fontScale) { themedFontScale = themedDensity.fontScale }
            }
        }
        composeRule.waitForIdle()
        val expectedFontScale =
            requireNotNull(systemFontScale) { "the system density was not observed" } *
                TextSizeConfiguration.fontScaleFactor(TextSizeLevel.ExtraLarge)
        assertEquals(
            expectedFontScale,
            requireNotNull(themedFontScale) { "the themed density was not observed" },
            0.0001f,
        )
    }

    @Test
    fun should_leave_it_to_the_device_how_much_less_headings_grow() {
        val largestText = Configuration().apply { fontScale = DeviceFontScale.LARGEST }
        val deviceDensity = Density(composeRule.activity.createConfigurationContext(largestText))
        var headingHeight = 0.dp
        composeRule.setContent {
            CompositionLocalProvider(LocalDensity provides deviceDensity) {
                AppearanceTheme(AppearanceSettings(textSizeLevel = TextSizeLevel.ExtraExtraLarge)) {
                    headingHeight = with(LocalDensity.current) { 28.sp.toDp() }
                }
            }
        }
        composeRule.waitForIdle()
        val headingHeightOfTheDevice = with(deviceDensity) { 28.sp.toDp() }
        val appFactor = TextSizeConfiguration.fontScaleFactor(TextSizeLevel.ExtraExtraLarge)
        assertEquals(headingHeightOfTheDevice.value * appFactor, headingHeight.value, 0.01f)
    }

    @Test
    fun should_align_the_system_navigation_bar_with_a_dark_theme() {
        val window = windowFor(AppearanceSettings(colorSchemeMode = ColorSchemeMode.Dark))
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        assertFalse(controller.isAppearanceLightNavigationBars)
        assertEquals(BrandColorPalette.surfaceDark.toArgb(), window.navigationBarColor)
    }

    @Test
    fun should_align_the_system_navigation_bar_with_a_light_theme() {
        val window = windowFor(AppearanceSettings(colorSchemeMode = ColorSchemeMode.Light))
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        assertTrue(controller.isAppearanceLightNavigationBars)
        assertEquals(BrandColorPalette.surfaceLight.toArgb(), window.navigationBarColor)
    }

    @Test
    fun should_give_the_window_the_color_of_the_screen() {
        val window = windowFor(
            AppearanceSettings(
                colorSchemeMode = ColorSchemeMode.Dark,
                visualStyle = VisualStyle.HighContrast,
            ),
        )
        val windowBackground = window.decorView.background as ColorDrawable
        assertEquals(BrandColorPalette.surfaceBlack.toArgb(), windowBackground.color)
    }

    /** The service that knows the contrast setting of the device. */
    private fun uiModeManager(): UiModeManager =
        composeRule.activity.getSystemService(UiModeManager::class.java)

    /**
     * Composes [AppearanceTheme] with [settings] on the test activity and
     * returns its window once the theme is applied.
     */
    private fun windowFor(settings: AppearanceSettings): Window {
        composeRule.setContent {
            AppearanceTheme(appearanceSettings = settings) {
                Box(Modifier.fillMaxSize())
            }
        }
        composeRule.waitForIdle()
        return composeRule.activity.window
    }

    /**
     * The theme tokens observed inside [AppearanceTheme] for [settings].
     */
    private data class ObservedTheme(
        val background: Color,
        val onBackground: Color,
        val primary: Color,
        val highContrast: Boolean,
    )

    /**
     * Composes [AppearanceTheme] with [settings] and captures the tokens
     * of the provided theme.
     */
    private fun observeThemeFor(settings: AppearanceSettings): ObservedTheme {
        var observed: ObservedTheme? = null
        composeRule.setContent {
            AppearanceTheme(appearanceSettings = settings) {
                val colorScheme = MaterialTheme.colorScheme
                val highContrast = LocalBrandHighContrast.current
                LaunchedEffect(colorScheme.background, highContrast) {
                    observed = ObservedTheme(
                        background = colorScheme.background,
                        onBackground = colorScheme.onBackground,
                        primary = colorScheme.primary,
                        highContrast = highContrast,
                    )
                }
            }
        }
        composeRule.waitForIdle()
        return requireNotNull(observed) { "the theme was not observed in the composition" }
    }
}
