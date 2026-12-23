package org.digitale_barrierefreiheit.mobile.app.presentation.splash

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.digitale_barrierefreiheit.mobile.app.R

/**
 * The in-app splash screen shown while the app initializes (FR-01).
 *
 * Shows the brand logo and a subtle indeterminate progress indication
 * (Android variant per FR-01) and hands over to the next logical screen
 * as soon as the view model is ready (AC-01, AC-02).
 *
 * The progress bar has no track, because Material would give it the same
 * color as the moving bar.
 */
@Composable
fun SplashScreen(
    viewModel: SplashViewModel,
    onInitialized: (Boolean) -> Unit,
) {
    val isReady by viewModel.isReady.collectAsStateWithLifecycle()
    val onboardingCompleted by viewModel.onboardingCompleted.collectAsStateWithLifecycle()
    val preparingLabel = stringResource(id = R.string.splash_preparing)

    LaunchedEffect(isReady) {
        if (isReady) onInitialized(onboardingCompleted)
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .semantics {
                    contentDescription = preparingLabel
                }
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Image(
                painter = painterResource(R.mipmap.ic_splash_logo),
                contentDescription = stringResource(id = R.string.splash_logo),
                modifier = Modifier.size(96.dp),
                contentScale = ContentScale.Fit,
            )
            Text(
                text = stringResource(id = R.string.app_name),
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 16.dp),
            )
            Text(
                text = stringResource(id = R.string.splash_preparing),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp),
            )
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth(0.4f)
                    .padding(top = 24.dp),
                trackColor = Color.Transparent,
            )
        }
    }
}