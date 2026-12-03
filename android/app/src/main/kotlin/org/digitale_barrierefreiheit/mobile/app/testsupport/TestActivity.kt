package org.digitale_barrierefreiheit.mobile.app.testsupport

import androidx.activity.ComponentActivity

/**
 * Minimal activity host for the Compose UI component tests.
 *
 * Registered as a non-exported activity in the manifest so the Robolectric
 * test runner can launch it; it is never reachable from outside the app.
 */
class TestActivity : ComponentActivity()