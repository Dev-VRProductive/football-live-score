package com.football.score.home.ui.onboarding

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.football.common.R
import com.football.score.more.SettingViewModel
import com.football.ui.LetsGoGreenButton
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun WelcomeScreen(
    onLetsGoClick: () -> Unit,
    onTermsClick: (String, String) -> Unit,
    settingViewModel: SettingViewModel = hiltViewModel()
) {
    var webUrl: String? by remember { mutableStateOf(null) }
    val title = stringResource(R.string.privacy_policy)

    LaunchedEffect(Unit) {
        settingViewModel.getPrivacyPolicyUrl().collectLatest {
            webUrl = it
        }
    }

    var isChecked by remember { mutableStateOf(false) }
    var startAnimation by remember { mutableStateOf(false) }

    // Start animation after a delay
    LaunchedEffect(Unit) {
        delay(500) // Delay before animation starts
        startAnimation = true
        delay(1000) // Duration of zoom-in
        startAnimation = false // Trigger zoom-out
    }

    val scale by animateFloatAsState(
        targetValue = if (startAnimation) 1.2f else 1f, // Zoom in, then back to normal
        animationSpec = tween(durationMillis = 1000, easing = LinearEasing),
        label = "scaleAnimation"
    )

    Scaffold(
        modifier = Modifier
            .navigationBarsPadding()
            .statusBarsPadding()
            .semantics { testTagsAsResourceId = true },
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        contentWindowInsets = WindowInsets(10, 0, 10, 0),
        snackbarHost = { },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Animated Logo (Zoom In & Out Once)
                Image(
                    painter = painterResource(id = R.drawable.ic_app_header),
                    contentDescription = "App Logo",
                    colorFilter = ColorFilter.tint(Color(0xFF1DB954)),
                    modifier = Modifier
                        .size(150.dp)
                        .graphicsLayer(scaleX = scale, scaleY = scale)
                )

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.your_ultimate_football_companion),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(8.dp)) // Space before button

                // "Let's Go" Button
                LetsGoGreenButton(
                    onNext = onLetsGoClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 32.dp),
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewWelcomeScreen() {
    WelcomeScreen(onLetsGoClick = {}, onTermsClick = { _, _ -> })
}
