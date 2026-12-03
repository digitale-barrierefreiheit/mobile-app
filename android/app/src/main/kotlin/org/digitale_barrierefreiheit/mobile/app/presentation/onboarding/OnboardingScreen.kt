package org.digitale_barrierefreiheit.mobile.app.presentation.onboarding

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.digitale_barrierefreiheit.mobile.app.R
import org.digitale_barrierefreiheit.mobile.app.core.theming.AppearanceTheme
import org.digitale_barrierefreiheit.mobile.app.domain.model.ColorSchemeMode
import org.digitale_barrierefreiheit.mobile.app.domain.model.NotificationConsentState
import org.digitale_barrierefreiheit.mobile.app.domain.model.TextSizeLevel
import org.digitale_barrierefreiheit.mobile.app.domain.model.VisualStyle
import org.digitale_barrierefreiheit.mobile.app.presentation.components.AppearanceOption
import org.digitale_barrierefreiheit.mobile.app.presentation.components.AppearanceOptionList
import org.digitale_barrierefreiheit.mobile.app.presentation.components.BrandButton
import org.digitale_barrierefreiheit.mobile.app.presentation.components.BrandTopAppBar
import org.digitale_barrierefreiheit.mobile.app.presentation.components.minimumButtonTargetHeight

/**
 * The onboarding workflow (FR-02, FR-03).
 *
 * Three appearance steps, followed by the notification consent step.
 * "Ueberspringen" is always visible (D-08); skipping or finishing
 * persists the current values (AC-02a).
 *
 * The in-memory draft is applied as the theme of the whole screen
 * (FR-02): every selection of color scheme, text size or design style
 * is reflected immediately across all onboarding content, because the
 * whole UI reacts directly to the draft (FR-02, D-22).
 */
@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel,
    onCompleted: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    AppearanceTheme(appearanceSettings = uiState.draftAppearanceSettings) {
        OnboardingContent(
            uiState = uiState,
            viewModel = viewModel,
            onCompleted = onCompleted,
        )
    }
}

/**
 * The onboarding content: top bar with skip, the current step and the
 * bottom navigation (FR-02, FR-03, D-08).
 */
@Composable
private fun OnboardingContent(
    uiState: OnboardingUiState,
    viewModel: OnboardingViewModel,
    onCompleted: () -> Unit,
) {
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        val rationaleAvailable = shouldShowPermissionRationale(context)
        viewModel.onPermissionRequestResult(
            granted = granted,
            rationaleAvailable = rationaleAvailable,
        )
    }

    Scaffold(
        topBar = {
            BrandTopAppBar(
                titleText = stringResource(id = R.string.onboarding_title),
                actions = {
                    TextButton(
                        onClick = { viewModel.skip(); onCompleted() },
                        modifier = Modifier.heightIn(min = minimumButtonTargetHeight),
                    ) {
                        Text(text = stringResource(id = R.string.onboarding_skip))
                    }
                },
            )
        },
        bottomBar = {
            OnboardingBottomBar(
                isFirstStep = uiState.currentStep == OnboardingStep.ColorScheme,
                isLastStep = uiState.currentStep == OnboardingStep.NotificationConsent,
                onPrevious = viewModel::previous,
                onNext = viewModel::next,
                onFinish = { viewModel.finish(); onCompleted() },
            )
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            OnboardingStepTitle(step = uiState.currentStep)
            when (uiState.currentStep) {
                OnboardingStep.ColorScheme ->
                    ColorSchemeStep(uiState = uiState, viewModel = viewModel)
                OnboardingStep.TextSize ->
                    TextSizeStep(uiState = uiState, viewModel = viewModel)
                OnboardingStep.VisualStyle ->
                    VisualStyleStep(uiState = uiState, viewModel = viewModel)
                OnboardingStep.NotificationConsent ->
                    NotificationConsentStep(
                        uiState = uiState,
                        onAllow = {
                            viewModel.requestNotificationPermission()
                            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                                viewModel.onPermissionRequestResult(
                                    granted = true,
                                    rationaleAvailable = false,
                                )
                            } else {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        },
                        onOpenSystemSettings = { openNotificationSystemSettings(context) },
                    )
            }
        }
    }
}

/**
 * The bottom navigation row: "Zurueck" and "Weiter" / "Fertig".
 *
 * The row reserves the system navigation bar area through the navigation
 * bar window inset. A plain row — unlike a Material [NavigationBar] — does
 * not do this on its own, so without it the buttons would end up behind the
 * system navigation bar in edge-to-edge mode (targetSdk 35 and up).
 */
@Composable
private fun OnboardingBottomBar(
    isFirstStep: Boolean,
    isLastStep: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onFinish: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        TextButton(
            onClick = onPrevious,
            enabled = !isFirstStep,
            modifier = Modifier.heightIn(min = minimumButtonTargetHeight),
        ) {
            Text(text = stringResource(id = R.string.onboarding_back))
        }
        if (isLastStep) {
            BrandButton(onClick = onFinish) {
                Text(text = stringResource(id = R.string.onboarding_finish))
            }
        } else {
            BrandButton(onClick = onNext) {
                Text(text = stringResource(id = R.string.onboarding_next))
            }
        }
    }
}

/**
 * The localized step title with the step counter (FR-02).
 */
@Composable
private fun OnboardingStepTitle(step: OnboardingStep) {
    val stepTitleResId = when (step) {
        OnboardingStep.ColorScheme -> R.string.onboarding_color_scheme_title
        OnboardingStep.TextSize -> R.string.onboarding_text_size_title
        OnboardingStep.VisualStyle -> R.string.onboarding_visual_style_title
        OnboardingStep.NotificationConsent -> R.string.onboarding_notifications_title
    }
    val stepNumber = OnboardingStep.entries.indexOf(step) + 1
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = stringResource(
                id = R.string.onboarding_step_indicator,
                stepNumber,
                OnboardingStep.entries.size,
            ),
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            text = stringResource(id = stepTitleResId),
            style = MaterialTheme.typography.headlineSmall,
        )
    }
}

/**
 * Step 1: color scheme options; the whole UI reacts directly
 * (FR-02, D-22).
 */
@Composable
private fun ColorSchemeStep(uiState: OnboardingUiState, viewModel: OnboardingViewModel) {
    val options = listOf(
        AppearanceOption(
            identifier = ColorSchemeMode.SystemDefault.name,
            title = stringResource(id = R.string.color_scheme_system_default),
            description = stringResource(id = R.string.color_scheme_system_default_description),
        ),
        AppearanceOption(
            identifier = ColorSchemeMode.Light.name,
            title = stringResource(id = R.string.color_scheme_light),
        ),
        AppearanceOption(
            identifier = ColorSchemeMode.Dark.name,
            title = stringResource(id = R.string.color_scheme_dark),
        ),
    )
    AppearanceOptionList(
        options = options,
        selectedIdentifier = uiState.colorSchemeMode.name,
        onOptionSelected = { viewModel.selectColorScheme(ColorSchemeMode.valueOf(it.identifier)) },
    )
}

/**
 * Step 2: text size options; the whole UI reacts directly
 * (FR-02, D-22).
 */
@Composable
private fun TextSizeStep(uiState: OnboardingUiState, viewModel: OnboardingViewModel) {
    val options = TextSizeLevel.entries.map { level ->
        AppearanceOption(identifier = level.name, title = textLevelTitle(level))
    }
    AppearanceOptionList(
        options = options,
        selectedIdentifier = uiState.textSizeLevel.name,
        onOptionSelected = { viewModel.selectTextSize(TextSizeLevel.valueOf(it.identifier)) },
    )
}

/**
 * Step 3: visual style options; the whole UI reacts directly
 * (FR-02, D-22).
 */
@Composable
private fun VisualStyleStep(uiState: OnboardingUiState, viewModel: OnboardingViewModel) {
    val options = listOf(
        AppearanceOption(
            identifier = VisualStyle.Normal.name,
            title = stringResource(id = R.string.visual_style_normal),
            description = stringResource(id = R.string.visual_style_normal_description),
        ),
        AppearanceOption(
            identifier = VisualStyle.HighContrast.name,
            title = stringResource(id = R.string.visual_style_high_contrast),
            description = stringResource(id = R.string.visual_style_high_contrast_description),
        ),
    )
    AppearanceOptionList(
        options = options,
        selectedIdentifier = uiState.visualStyle.name,
        onOptionSelected = { viewModel.selectVisualStyle(VisualStyle.valueOf(it.identifier)) },
    )
}

/**
 * Step 4: honest notification consent (FR-03).
 */
@Composable
private fun NotificationConsentStep(
    uiState: OnboardingUiState,
    onAllow: () -> Unit,
    onOpenSystemSettings: () -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = stringResource(id = R.string.onboarding_notifications_explanation),
            style = MaterialTheme.typography.bodyLarge,
        )
        when (uiState.notificationConsentState) {
            NotificationConsentState.NotRequested,
            NotificationConsentState.RequestPending ->
                BrandButton(
                    onClick = onAllow,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(text = stringResource(id = R.string.onboarding_notifications_allow))
                }
            NotificationConsentState.Granted ->
                ConsentResultText(R.string.onboarding_notifications_granted)
            NotificationConsentState.Denied -> {
                ConsentResultText(R.string.onboarding_notifications_denied)
                BrandButton(
                    onClick = onAllow,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(text = stringResource(id = R.string.onboarding_notifications_ask_again))
                }
            }
            NotificationConsentState.PermanentlyDenied -> {
                ConsentResultText(R.string.onboarding_notifications_permanently_denied)
                BrandButton(
                    onClick = onOpenSystemSettings,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(text = stringResource(id = R.string.onboarding_notifications_open_settings))
                }
            }
        }
    }
}

/**
 * The result text of a consent outcome.
 *
 * Marked as a polite live region so the screen reader announces the
 * outcome when it appears or changes (FR-03, AGENTS.md §7.5).
 */
@Composable
private fun ConsentResultText(messageResId: Int) {
    Text(
        text = stringResource(id = messageResId),
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier
            .fillMaxWidth()
            .semantics {
                this[SemanticsProperties.LiveRegion] = LiveRegionMode.Polite
            },
    )
}

/**
 * The localized title of a text size level.
 */
@Composable
private fun textLevelTitle(level: TextSizeLevel): String =
    stringResource(
        when (level) {
            TextSizeLevel.SystemDefault -> R.string.text_size_system_default
            TextSizeLevel.Small -> R.string.text_size_small
            TextSizeLevel.Normal -> R.string.text_size_normal
            TextSizeLevel.Large -> R.string.text_size_large
            TextSizeLevel.ExtraLarge -> R.string.text_size_extra_large
            TextSizeLevel.ExtraExtraLarge -> R.string.text_size_extra_extra_large
        },
    )

/**
 * Whether the system offers a re-askable denial rationale (FR-03).
 */
private fun shouldShowPermissionRationale(context: Context): Boolean {
    val activity = context as? Activity ?: return false
    return activity.shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)
}

/**
 * Opens the app's page in the system settings for the permanent
 * denial case (FR-03).
 */
private fun openNotificationSystemSettings(context: Context) {
    val intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", context.packageName, null),
    )
    context.startActivity(intent)
}