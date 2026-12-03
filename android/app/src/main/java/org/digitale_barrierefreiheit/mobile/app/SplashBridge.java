package org.digitale_barrierefreiheit.mobile.app;

import android.app.Activity;

import androidx.core.splashscreen.SplashScreen;

/**
 * Thin Java interop bridge around the core-splashscreen API (FR-01).
 *
 * <p>{@code Activity.installSplashScreen()} is declared as a Kotlin
 * companion extension function with {@code @JvmStatic}. The Android
 * toolchain of this environment (AGP 9.x with the embedded Kotlin
 * compiler) fails to resolve companion extension functions from Kotlin
 * sources ("Unresolved reference 'installSplashScreen'"), while the
 * {@code @JvmStatic} static bridge on the {@code SplashScreen} class
 * compiles fine from Java. Calling it from Java therefore keeps the
 * official splash screen API without any custom full-screen activity,
 * as mandated by AGENTS.md.
 */
public final class SplashBridge {

    private SplashBridge() {
        // No instances; static utility only.
    }

    /**
     * Installs the official splash screen for [activity].
     *
     * @param activity the activity whose splash screen should be installed.
     * @return the installed splash screen instance.
     */
    public static SplashScreen install(Activity activity) {
        return SplashScreen.installSplashScreen(activity);
    }
}
