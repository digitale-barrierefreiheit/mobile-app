package org.digitale_barrierefreiheit.mobile.app.presentation.onboarding

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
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
import org.digitale_barrierefreiheit.mobile.app.presentation.components.BrandScreen
import org.digitale_barrierefreiheit.mobile.app.presentation.components.BrandTextButton
import org.digitale_barrierefreiheit.mobile.app.presentation.components.BrandTopAppBar
import org.digitale_barrierefreiheit.mobile.app.presentation.components.StatusMessage
import org.digitale_barrierefreiheit.mobile.app.presentation.components.keyboardStop
import org.digitale_barrierefreiheit.ui.theme.DbfTheme

/**
 * The onboarding workflow (FR-02, FR-03).
 *
 * Three appearance steps, followed by the notification consent step.
 * „Überspringen“ is always visible (D-08); skipping or finishing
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
 *
 * Every step starts at its top, and going back on the device leads to the
 * step before instead of closing the app (D-46).
 */
@Composable
private fun OnboardingContent(
    uiState: OnboardingUiState,
    viewModel: OnboardingViewModel,
    onCompleted: () -> Unit,
) {
    val title = stringResource(id = R.string.onboarding_title)
    val currentStep = uiState.currentStep
    var shownStep by rememberSaveable { mutableStateOf(currentStep) }

    BackHandler(enabled = currentStep != OnboardingStep.entries.first(), onBack = viewModel::previous)
    LifecycleResumeEffect(viewModel) {
        viewModel.refreshNotificationConsentState()
        onPauseOrDispose { }
    }

    BrandScreen(
        spokenTitle = title,
        topBar = {
            OnboardingTopBar(titleText = title, onSkip = { viewModel.skip(); onCompleted() })
        },
        bottomBar = {
            OnboardingBottomBar(
                currentStep = currentStep,
                onPrevious = viewModel::previous,
                onNext = viewModel::next,
                onFinish = { viewModel.finish(); onCompleted() },
            )
        },
        scrollState = key(currentStep) { rememberScrollState() },
    ) {
        key(currentStep) {
            OnboardingStepTitle(
                step = currentStep,
                isNewStep = currentStep != shownStep,
                onShown = { shownStep = currentStep },
            )
            OnboardingStepContent(uiState = uiState, viewModel = viewModel)
        }
    }
}

/**
 * The title of the onboarding with „Überspringen“, which is there on every
 * step (D-08).
 */
@Composable
private fun OnboardingTopBar(titleText: String, onSkip: () -> Unit) {
    BrandTopAppBar(
        titleText = titleText,
        action = {
            BrandTextButton(
                label = stringResource(id = R.string.onboarding_skip),
                onClick = onSkip,
            )
        },
    )
}

/**
 * The question of the current step with its options (FR-02, FR-03).
 */
@Composable
private fun OnboardingStepContent(uiState: OnboardingUiState, viewModel: OnboardingViewModel) {
    when (uiState.currentStep) {
        OnboardingStep.ColorScheme ->
            ColorSchemeStep(uiState = uiState, viewModel = viewModel)
        OnboardingStep.TextSize ->
            TextSizeStep(uiState = uiState, viewModel = viewModel)
        OnboardingStep.VisualStyle ->
            VisualStyleStep(uiState = uiState, viewModel = viewModel)
        OnboardingStep.NotificationConsent ->
            NotificationConsentStep(
                consentState = uiState.notificationConsentState,
                onAllow = rememberPermissionRequest(viewModel),
            )
    }
}

/**
 * The action that asks for the notification permission (FR-03).
 *
 * Android asks with a system dialog since version 13. Earlier versions
 * allow notifications without asking.
 */
@Composable
private fun rememberPermissionRequest(viewModel: OnboardingViewModel): () -> Unit {
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        viewModel.onPermissionRequestResult(
            granted = granted,
            rationaleAvailable = shouldShowPermissionRationale(context),
        )
    }
    return {
        viewModel.requestNotificationPermission()
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            viewModel.onPermissionRequestResult(granted = true, rationaleAvailable = false)
        } else {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}

/**
 * The navigation between the steps: „Zurück“ and „Weiter“ or „Fertig“.
 *
 * The first step has no „Zurück“, because there is nothing to go back to.
 * With very large text the buttons stand one below the other (AC-02b).
 */
@Composable
private fun OnboardingBottomBar(
    currentStep: OnboardingStep,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onFinish: () -> Unit,
) {
    val isFirstStep = currentStep == OnboardingStep.entries.first()
    val isLastStep = currentStep == OnboardingStep.entries.last()
    FlowRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = if (isFirstStep) Arrangement.End else Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (!isFirstStep) {
            BrandTextButton(
                label = stringResource(id = R.string.onboarding_back),
                onClick = onPrevious,
            )
        }
        BrandButton(onClick = if (isLastStep) onFinish else onNext) {
            Text(
                text = stringResource(
                    id = if (isLastStep) R.string.onboarding_finish else R.string.onboarding_next,
                ),
            )
        }
    }
}

/**
 * The localized step title with the step counter, spoken as one heading
 * (FR-02, AGENTS.md §7.1).
 *
 * When the person moves to another step, the title takes the focus. A
 * screen reader then says where the person is and reads on from there,
 * instead of staying silent on the button „Weiter“ (AC-02b).
 *
 * @param step the step that the title belongs to.
 * @param isNewStep whether the person has just come from another step.
 * @param onShown tells that the title has appeared.
 */
@Composable
private fun OnboardingStepTitle(
    step: OnboardingStep,
    isNewStep: Boolean,
    onShown: () -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        if (isNewStep) focusRequester.requestFocus()
        onShown()
    }
    Column(
        modifier = Modifier
            .focusRequester(focusRequester)
            .keyboardStop()
            .semantics { heading() },
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = stringResource(
                id = R.string.onboarding_step_indicator,
                step.ordinal + 1,
                OnboardingStep.entries.size,
            ),
            style = MaterialTheme.typography.bodySmall,
        )
        Text(
            text = stringResource(id = stepTitle(step)),
            color = DbfTheme.colors.heading,
            style = MaterialTheme.typography.headlineSmall,
        )
    }
}

/** The text resource with the title of [step]. */
@StringRes
private fun stepTitle(step: OnboardingStep): Int =
    when (step) {
        OnboardingStep.ColorScheme -> R.string.onboarding_color_scheme_title
        OnboardingStep.TextSize -> R.string.onboarding_text_size_title
        OnboardingStep.VisualStyle -> R.string.onboarding_visual_style_title
        OnboardingStep.NotificationConsent -> R.string.onboarding_notifications_title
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
        changesTextSize = true,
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
 *
 * The result of the request is a message that screen readers speak when
 * it appears or changes (AGENTS.md §7.5).
 */
@Composable
private fun NotificationConsentStep(
    consentState: NotificationConsentState,
    onAllow: () -> Unit,
) {
    val context = LocalContext.current
    Text(
        text = stringResource(id = R.string.onboarding_notifications_explanation),
        style = MaterialTheme.typography.bodyLarge,
    )
    StatusMessage(
        message = consentResultText(consentState)?.let { textResource ->
            stringResource(id = textResource)
        },
    )
    when (consentState) {
        NotificationConsentState.NotRequested,
        NotificationConsentState.RequestPending ->
            ConsentButton(R.string.onboarding_notifications_allow, onAllow)
        NotificationConsentState.Granted -> Unit
        NotificationConsentState.Denied ->
            ConsentButton(R.string.onboarding_notifications_ask_again, onAllow)
        NotificationConsentState.PermanentlyDenied ->
            ConsentButton(R.string.onboarding_notifications_open_settings) {
                openNotificationSystemSettings(context)
            }
    }
}

/**
 * The text resource that says what the person has decided; null as long
 * as there is no decision (FR-03).
 */
@StringRes
private fun consentResultText(consentState: NotificationConsentState): Int? =
    when (consentState) {
        NotificationConsentState.NotRequested,
        NotificationConsentState.RequestPending -> null
        NotificationConsentState.Granted -> R.string.onboarding_notifications_granted
        NotificationConsentState.Denied -> R.string.onboarding_notifications_denied
        NotificationConsentState.PermanentlyDenied ->
            R.string.onboarding_notifications_permanently_denied
    }

/**
 * The one button of the consent step, as wide as the screen.
 */
@Composable
private fun ConsentButton(@StringRes labelResource: Int, onClick: () -> Unit) {
    BrandButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Text(text = stringResource(id = labelResource))
    }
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
