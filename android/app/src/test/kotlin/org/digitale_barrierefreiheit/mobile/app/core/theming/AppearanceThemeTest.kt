package org.digitale_barrierefreiheit.mobile.app.core.theming

import android.app.UiModeManager
import android.graphics.drawable.ColorDrawable
import android.view.Window
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.core.view.WindowInsetsControllerCompat
import org.digitale_barrierefreiheit.design.DbfColors
import org.digitale_barrierefreiheit.mobile.app.domain.model.AppearanceSettings
import org.digitale_barrierefreiheit.mobile.app.domain.model.ColorSchemeMode
import org.digitale_barrierefreiheit.mobile.app.domain.model.TextSizeLevel
import org.digitale_barrierefreiheit.mobile.app.domain.model.VisualStyle
import org.digitale_barrierefreiheit.mobile.app.testsupport.AppLook
import org.digitale_barrierefreiheit.mobile.app.testsupport.TestActivity
import org.digitale_barrierefreiheit.mobile.app.testsupport.looksFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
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

    /** Hosts the theme. */
    @get:Rule
    val composeRule = createAndroidComposeRule(activityClass = TestActivity::class.java)

    @Test
    fun should_show_the_usual_light_colors_for_light_settings() {
        val look = lookFor(AppearanceSettings(colorSchemeMode = ColorSchemeMode.Light))
        assertSame(DbfColors.Light, look.colors)
        assertFalse(look.hasMoreContrast)
    }

    @Test
    fun should_show_the_usual_dark_colors_for_dark_settings() {
        val look = lookFor(AppearanceSettings(colorSchemeMode = ColorSchemeMode.Dark))
        assertSame(DbfColors.Dark, look.colors)
        assertFalse(look.hasMoreContrast)
    }

    @Test
    @Config(qualifiers = "night")
    fun should_follow_the_dark_mode_of_the_device_without_a_choice_in_the_app() {
        val look = lookFor(AppearanceSettings(colorSchemeMode = ColorSchemeMode.SystemDefault))
        assertSame(DbfColors.Dark, look.colors)
    }

    @Test
    @Config(qualifiers = "night")
    fun should_stay_light_on_a_dark_device_when_the_person_has_chosen_light() {
        val look = lookFor(AppearanceSettings(colorSchemeMode = ColorSchemeMode.Light))
        assertSame(DbfColors.Light, look.colors)
    }

    @Test
    fun should_show_stronger_colors_for_high_contrast_settings() {
        val light = AppearanceSettings(ColorSchemeMode.Light, visualStyle = VisualStyle.HighContrast)
        val (lightLook, darkLook) =
            composeRule.looksFor(listOf(light, light.copy(colorSchemeMode = ColorSchemeMode.Dark)))
        assertSame(DbfColors.LightMoreContrast, lightLook.colors)
        assertSame(DbfColors.DarkMoreContrast, darkLook.colors)
        assertTrue(lightLook.hasMoreContrast)
    }

    @Test
    fun should_show_stronger_colors_when_the_device_asks_for_more_contrast() {
        shadowOf(uiModeManager()).setContrast(1.0f)
        val look = lookFor(AppearanceSettings(colorSchemeMode = ColorSchemeMode.Dark))
        assertSame(DbfColors.DarkMoreContrast, look.colors)
        assertTrue(look.hasMoreContrast)
    }

    @Test
    @Config(sdk = [26])
    fun should_show_the_usual_colors_on_devices_without_a_contrast_setting() {
        val look = lookFor(AppearanceSettings(colorSchemeMode = ColorSchemeMode.Light))
        assertSame(DbfColors.Light, look.colors)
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
    fun should_give_the_system_bars_the_look_of_a_dark_screen() {
        val window = windowFor(AppearanceSettings(colorSchemeMode = ColorSchemeMode.Dark))
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        assertFalse(controller.isAppearanceLightStatusBars)
        assertFalse(controller.isAppearanceLightNavigationBars)
        assertEquals(DbfColors.Dark.background.toArgb(), window.navigationBarColor)
    }

    @Test
    fun should_give_the_system_bars_the_look_of_a_light_screen() {
        val window = windowFor(AppearanceSettings(colorSchemeMode = ColorSchemeMode.Light))
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        assertTrue(controller.isAppearanceLightStatusBars)
        assertTrue(controller.isAppearanceLightNavigationBars)
        assertEquals(DbfColors.Light.background.toArgb(), window.navigationBarColor)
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
        assertEquals(DbfColors.DarkMoreContrast.background.toArgb(), windowBackground.color)
    }

    /** The service that knows the contrast setting of the device. */
    private fun uiModeManager(): UiModeManager =
        composeRule.activity.getSystemService(UiModeManager::class.java)

    /** What the screens look like when the person has chosen [settings]. */
    private fun lookFor(settings: AppearanceSettings): AppLook =
        composeRule.looksFor(listOf(settings)).single()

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
}
