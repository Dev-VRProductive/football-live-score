package com.football.score.more

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.football.ui.WebViewContent
import designsystem.theme.FootballTheme

@SuppressLint("SetJavaScriptEnabled")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecureWebViewScreen(onBack: () -> Unit, webViewModel: WebPageViewModel = hiltViewModel()) {
    WebViewContent(
        webInfo = webViewModel.webInfo,
        onBack = onBack
    )
}


// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "WebView Loading (Light)", showBackground = true)
@Preview(
    name = "WebView Loading (Dark)",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WebViewScreenPreview() {
    FootballTheme {
        Surface {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("Article Title") },
                        navigationIcon = {
                            IconButton(onClick = {}) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back"
                                )
                            }
                        }
                    )
                }
            ) { padding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .background(MaterialTheme.colorScheme.surface)
                )
            }
        }
    }
}
