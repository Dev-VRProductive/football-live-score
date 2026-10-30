package com.football.score.more

import androidx.annotation.StringRes
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import android.app.Activity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DatasetLinked
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.Feedback
import androidx.compose.material.icons.outlined.RateReview
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import designsystem.component.FootballTopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.football.common.AppTheme
import com.football.common.LocaleHelper
import com.football.common.R
import com.football.common.extensions.openGmailForFeedback
import com.football.common.extensions.openPlayStoreRating
import com.football.common.extensions.shareApp
import com.football.common.extensions.toStringOrEmpty
import designsystem.F11Card
import designsystem.component.MinSpace
import designsystem.component.NiaChip
import designsystem.component.SmallSpace
import designsystem.theme.FootballTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Composable
fun MoreScreen(
    onWebPage: (String, String) -> Unit,
    onVideoDetail: (String) -> Unit,
    onVideosClick: () -> Unit = {},
    onBack: () -> Unit = {},
    settingViewModel: SettingViewModel = hiltViewModel()
) {
    val canShowLanguageDialog = remember { mutableStateOf(false) }
    val canShowAppThemeDialog = remember { mutableStateOf(false) }
    var showNotificationSettings by remember { mutableStateOf(false) }
    val alertDefaults by settingViewModel.alertDefaults.collectAsStateWithLifecycle()
    if (showNotificationSettings) {
        NotificationSettingsSheet(
            defaults = alertDefaults,
            onDefaultSelected = settingViewModel::setAlertDefault,
            onDismiss = { showNotificationSettings = false },
        )
    }
    var currentLanguage by remember { mutableStateOf("en") }
    val appThemes = listOf(
        stringResource(R.string.system_default),
        stringResource(R.string.light_theme),
        stringResource(
            R.string.dark_theme
        )
    )
    val languages = listOf(
        "en" to stringResource(id = R.string.english),
        "es" to stringResource(id = R.string.spanish),
        "pt-rBR" to stringResource(id = R.string.portuguese),
        "pl" to stringResource(id = R.string.polish)
    )


    var currentAppTheme by remember { mutableStateOf(appThemes[0]) }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        settingViewModel.getAppConfiguration().collectLatest { language ->
            currentLanguage = languages.firstOrNull { it.first == language.language }?.second
                ?: languages.first().second
            currentAppTheme = language.appTheme
            if (currentAppTheme.isEmpty()) {
                currentAppTheme = AppTheme.APP_THEME.name
            }
        }
    }

    MoreScreenContent(
        onWebPage = onWebPage,
        onVideoDetail = onVideoDetail,
        onVideosClick = onVideosClick,
        onBack = onBack,
        currentLanguage = currentLanguage,
        currentAppTheme = currentAppTheme,
        canShowLanguageDialog = canShowLanguageDialog,
        canShowAppThemeDialog = canShowAppThemeDialog,
        appThemes = appThemes,
        languages = languages,
        onSaveLanguage = { lang ->
            LocaleHelper.setLocale(context, lang)
            settingViewModel.saveLanguage(lang)
            CoroutineScope(Dispatchers.Main).launch {
                delay(500)
                (context as Activity).recreate()
            }
        },
        onSaveTheme = { settingViewModel.saveTheme(it) },
        onLanguageDialogDismiss = { canShowLanguageDialog.value = false },
        onThemeDialogDismiss = { canShowAppThemeDialog.value = false },
        onLanguageDialogOpen = {
            settingViewModel.logEventForLanguage(); canShowLanguageDialog.value = true
        },
        onThemeDialogOpen = {
            settingViewModel.logEventForTheme(); canShowAppThemeDialog.value = true
        },
        onNotificationsOpen = { showNotificationSettings = true },
    )
}

@Deprecated("Use MoreScreen instead", ReplaceWith("MoreScreen(onWebPage, onVideoDetail, onVideosClick, onBack, settingViewModel)"))
@Composable
fun SettingsScreen(
    onWebPage: (String, String) -> Unit,
    onVideoDetail: (String) -> Unit,
    onVideosClick: () -> Unit = {},
    onBack: () -> Unit = {},
    settingViewModel: SettingViewModel = hiltViewModel()
) = MoreScreen(onWebPage, onVideoDetail, onVideosClick, onBack, settingViewModel)

@Composable
fun MoreScreenContent(
    onWebPage: (String, String) -> Unit,
    onVideoDetail: (String) -> Unit,
    onVideosClick: () -> Unit = {},
    onBack: () -> Unit = {},
    currentLanguage: String,
    currentAppTheme: String,
    canShowLanguageDialog: MutableState<Boolean>,
    canShowAppThemeDialog: MutableState<Boolean>,
    appThemes: List<String>,
    languages: List<Pair<String, String>>,
    onSaveLanguage: (String) -> Unit,
    onSaveTheme: (String) -> Unit,
    onLanguageDialogDismiss: () -> Unit,
    onThemeDialogDismiss: () -> Unit,
    onLanguageDialogOpen: () -> Unit,
    onThemeDialogOpen: () -> Unit,
    onNotificationsOpen: () -> Unit = {},
) {
    val context = LocalContext.current
    if (canShowLanguageDialog.value) {
        LanguageSelectionDialog(
            onConfirmation = {
                onLanguageDialogDismiss()
                onSaveLanguage(it)
            }, dismissDialog = onLanguageDialogDismiss,
            selectedOption = currentLanguage
        )
    }
    if (canShowAppThemeDialog.value) {
        AppThemeSelectionDialog(
            onConfirmation = {
                onSaveTheme(it)
                onThemeDialogDismiss()
            }, dismissDialog = onThemeDialogDismiss,
            selectedOption = currentAppTheme
        )
    }
    Column {
        FootballTopAppBar(
            title = {
                Text(
                    text = stringResource(id = R.string.more),
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
            }
        )
        // Grouped by purpose, so related items sit together
        LazyColumn(
            modifier = Modifier
                .padding(start = 16.dp, end = 16.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp),
        ) {
            item {
                MoreSection(R.string.settings) {
                    NotificationsItem(onNotificationsOpen); SpacerItem()
                    AppThemeItem(canShowAppThemeDialog, currentAppTheme); SpacerItem()
                    LanguageItem(canShowLanguageDialog, currentLanguage)
                }
            }
            item { MoreSection(R.string.more_section_watch) { VideoItem(onVideosClick) } }
            item {
                MoreSection(R.string.more_section_support) {
                    RateUs(); SpacerItem()
                    ShareItem(); SpacerItem()
                    ShareFeedback()
                }
            }
            item {
                MoreSection(R.string.more_section_about) {
                    PrivacyItem(onWebPage); SpacerItem()
                    TermsOfUseItem(onWebPage); SpacerItem()
                    AppVersion(onVideoDetail)
                }
            }
        }
    }
}

@Composable
fun VideoItem(
    onVideosClick: () -> Unit,
    settingViewModel: SettingViewModel = hiltViewModel()
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(4.dp)
            .clickable {
                settingViewModel.logEventForVideos()
                onVideosClick()
            }
    ) {
        SmallSpace()
        Icon(
            imageVector = Icons.Filled.VideoLibrary,
            contentDescription = stringResource(id = R.string.video),
            tint = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.align(Alignment.CenterVertically)
        )
        SmallSpace()
        Column {
            Text(text = stringResource(id = R.string.video))
            Text(text = stringResource(R.string.video_description), style = moreDescStyle())
        }
    }
}

@Composable
fun RateUs(settingViewModel: SettingViewModel = hiltViewModel()) {
    val context = LocalContext.current
    Row(
        Modifier
            .fillMaxWidth()
            .padding(4.dp)
            .clickable {
                context.openPlayStoreRating()
                settingViewModel.logEventForRating()
            }) {
        SmallSpace()
        Icon(
            imageVector = Icons.Outlined.RateReview,
            contentDescription = "",
            tint = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.align(
                Alignment.CenterVertically
            )
        )
        SmallSpace()
        Column {
            Text(text = stringResource(id = R.string.rate_us))
            Text(text = stringResource(R.string.rate_us_desc), style = moreDescStyle())
        }
    }
}

@Composable
fun ShareFeedback(settingViewModel: SettingViewModel = hiltViewModel()) {
    val context = LocalContext.current
    Row(
        Modifier
            .fillMaxWidth()
            .padding(4.dp)
            .clickable {
                context.openGmailForFeedback()
                settingViewModel.logEventForShareFeedback()
            }) {
        SmallSpace()
        Icon(
            imageVector = Icons.Outlined.Feedback,
            contentDescription = "",
            tint = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.align(
                Alignment.CenterVertically
            )
        )
        SmallSpace()
        Column {
            Text(text = stringResource(id = R.string.send_us_feedback))
            Text(text = stringResource(R.string.send_us_feedback_desc), style = moreDescStyle())
        }
    }
}

@Composable
private fun ShareItem(settingViewModel: SettingViewModel = hiltViewModel()) {
    val context = LocalContext.current
    Row(
        Modifier
            .fillMaxWidth()
            .padding(4.dp)
            .clickable {
                context.shareApp()
                settingViewModel.logEventForShareApp()

            }) {
        SmallSpace()
        Icon(
            imageVector = Icons.Default.Share,
            contentDescription = "",
            tint = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.align(
                Alignment.CenterVertically
            )
        )
        SmallSpace()
        Column {
            Text(text = stringResource(id = R.string.share))
            Text(text = stringResource(R.string.share_description), style = moreDescStyle())
        }
    }
}

@Composable
fun LanguageSelectionDialog(
    dismissDialog: () -> Unit, onConfirmation: (String) -> Unit, selectedOption: String,

    ) {
    var selectedOption by remember { mutableStateOf(selectedOption) }
    val languages = listOf(
        "en" to stringResource(id = R.string.english),
        "es" to stringResource(id = R.string.spanish),
        "pt-rBR" to stringResource(id = R.string.portuguese),
        "pl" to stringResource(id = R.string.polish),

        )

    AlertDialog(
        onDismissRequest = dismissDialog, onConfirmation = {
            onConfirmation.invoke(selectedOption)
        }, dialogTitle = stringResource(R.string.language), text = {
            Column {
                LangChipGroup(
                    options = languages,
                    selectedOption = selectedOption,
                    onOptionSelected = { selectedOption = it })
            }
        }, icon = Icons.Default.Language
    )
}

@Composable
fun AppThemeSelectionDialog(
    dismissDialog: () -> Unit, onConfirmation: (String) -> Unit, selectedOption: String
) {
    var selectedOption by remember { mutableStateOf(selectedOption) }
    val appThemes = AppTheme.entries.toList()

    AlertDialog(
        onDismissRequest = dismissDialog, onConfirmation = {
            onConfirmation.invoke(selectedOption)
        }, dialogTitle = stringResource(R.string.theme), text = {
            Column {
                AppChipGroup(
                    options = appThemes,
                    selectedOption = selectedOption,
                    onOptionSelected = { selectedOption = it })
            }
        }, icon = Icons.Default.WbSunny
    )
}

@Composable
fun AlertDialog(
    onDismissRequest: () -> Unit,
    onConfirmation: () -> Unit,
    dialogTitle: String,
    text: @Composable (() -> Unit)? = null,
    icon: ImageVector,
) {
    AlertDialog(icon = {
        Icon(icon, contentDescription = "Example Icon")
    }, title = {
        Text(text = dialogTitle)
    }, text = text, onDismissRequest = {
        onDismissRequest()
    }, confirmButton = {
        TextButton(
            onClick = {
                onConfirmation()
            }) {
            Text(stringResource(R.string.confirm))
        }
    }, dismissButton = {
        TextButton(
            onClick = {
                onDismissRequest()
            }) {
            Text(stringResource(R.string.dismiss))
        }
    })
}

@Composable
fun LangChipGroup(
    options: List<Pair<String, String>>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedOptionByUser by remember { mutableStateOf("") }
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        itemsIndexed(options) { index, option ->
            NiaChip(
                selected = selectedOption == option.second || option.second == selectedOptionByUser,
                onSelectedChange = {
                    onOptionSelected(option.first)
                    selectedOptionByUser = option.second
                },
            ) {
                Text(
                    text = option.second,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth() // Ensures text fills the available space inside the chip
                )
            }
        }
    }


}


@Composable
fun AppChipGroup(
    options: List<AppTheme>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedOptionByUser by remember { mutableStateOf("") }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight(align = Alignment.CenterVertically)
    ) {
        options.forEachIndexed { index, option ->
            NiaChip(
                selected = selectedOption == option.name || option.name == selectedOptionByUser,
                onSelectedChange = {
                    onOptionSelected(option.name)
                    selectedOptionByUser = option.name
                },
            ) {
                Text(text = stringResource(option.stringInt))
            }
            if (index < options.size - 1) { // Add spacer only before all but the last chip
                Spacer(modifier = Modifier.width(8.dp))
            }
        }
    }
}


/** A small section title over a card holding that section's items. */
@Composable
private fun MoreSection(@StringRes title: Int, content: @Composable ColumnScope.() -> Unit) {
    Text(
        text = stringResource(title).uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 4.dp, top = 16.dp, bottom = 8.dp),
    )
    F11Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(vertical = 6.dp), content = content)
    }
}

@Composable
private fun SpacerItem() {
    MinSpace()
    HorizontalDivider()
    MinSpace()
}

@Composable
private fun TermsOfUseItem(
    onNavigate: (String, String) -> Unit,
    settingViewModel: SettingViewModel = hiltViewModel()
) {
    val title = stringResource(id = R.string.terms_of_use)
    var webUrl: String? by remember { mutableStateOf(null) }
    LaunchedEffect(Unit) {
        settingViewModel.getTermsOfUse().collectLatest {
            webUrl = it
        }
    }
    Row(
        Modifier
            .fillMaxWidth()
            .clickable {
                settingViewModel.logEventForTermsOfUse()
                if (!webUrl.isNullOrBlank()) {
                    webUrl?.apply {
                        onNavigate.invoke(title, this)
                    }
                }
            }
            .padding(4.dp)) {
        SmallSpace()
        Icon(
            imageVector = Icons.Default.DatasetLinked,
            contentDescription = "",
            tint = MaterialTheme.colorScheme.primaryContainer
        )
        SmallSpace()
        Column {
            Text(text = title)
        }
    }
}

@Composable
private fun PrivacyItem(
    onNavigate: (String, String) -> Unit,
    settingViewModel: SettingViewModel = hiltViewModel()
) {
    var webUrl: String? by remember { mutableStateOf(null) }
    val title = stringResource(R.string.privacy_policy)
    LaunchedEffect(Unit) {
        settingViewModel.getPrivacyPolicyUrl().collectLatest {
            webUrl = it
        }
    }
    Row(
        Modifier
            .fillMaxWidth()
            .clickable {
                settingViewModel.logEventForPrivacyPolicy()

                if (!webUrl.isNullOrBlank()) {
                    onNavigate.invoke(title, webUrl.toStringOrEmpty())
                }
            }
            .padding(4.dp)) {
        SmallSpace()
        Icon(
            imageVector = Icons.Default.DatasetLinked,
            contentDescription = "",
            tint = MaterialTheme.colorScheme.primaryContainer
        )
        SmallSpace()
        Column {
            Text(text = title)
        }
    }
}

@Composable
private fun AppThemeItem(showAppThemeSelect: MutableState<Boolean>, theme: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(4.dp)
            .clickable {
                showAppThemeSelect.value = true
            }) {
        SmallSpace()
        Icon(
            imageVector = Icons.Default.WbSunny,
            contentDescription = "",
            tint = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.align(
                Alignment.CenterVertically
            )
        )
        val appThemes = listOf(
            stringResource(R.string.system_default),
            stringResource(R.string.light_theme),
            stringResource(
                R.string.dark_theme
            )
        )
        val themeItem = when (theme) {
            AppTheme.LIGHT.name -> {
                appThemes[1]
            }

            AppTheme.DARK.name -> {
                appThemes[2]
            }

            else -> {
                appThemes[0]
            }
        }
        SmallSpace()
        Column {
            Text(text = stringResource(id = R.string.theme))
            Text(
                text = themeItem, style = moreDescStyle()
            )
        }
    }
}

@Composable
internal fun moreDescStyle(): TextStyle = TextStyle(
    fontWeight = FontWeight.Light, color = Color(
        0xFF757575
    )
)

@Composable
private fun LanguageItem(
    canShowLanguageDialog: MutableState<Boolean>, currentLanguage: String
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable {
                canShowLanguageDialog.value = true

            }
            .padding(4.dp)) {
        SmallSpace()
        Icon(
            imageVector = Icons.Default.Language,
            contentDescription = "",
            tint = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.align(
                Alignment.CenterVertically
            )
        )
        SmallSpace()
        Column {
            Text(text = stringResource(id = R.string.language))
            Text(text = currentLanguage, style = moreDescStyle())
        }
    }
}

@Composable
private fun AppVersion(onVideoDetail: (String) -> Unit) {
    val context = LocalContext.current
    val appVersion = context.packageManager.getPackageInfo(context.packageName, 0).versionName
    Row(
        Modifier
            .fillMaxWidth()
            .padding(4.dp)
            .clickable {
                //onVideoDetail.invoke("npoZmPWSAGQ")
            }
    ) {
        SmallSpace()
        Image(
            painterResource(R.drawable.ic_app_header),
            contentDescription = "",
            modifier = Modifier
                .size(25.dp)
                .align(
                    Alignment.CenterVertically
                ),
            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primaryContainer)

        )
        SmallSpace()
        Column {
            Text(text = stringResource(id = R.string.app_version))
            Text(text = appVersion.toStringOrEmpty(), style = moreDescStyle())
        }
    }
}

// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "More (Light Mode)", showBackground = true)
@Preview(
    name = "More (Dark Mode)",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun MoreScreenPreview() {
    FootballTheme {
        Surface(color = androidx.compose.material3.MaterialTheme.colorScheme.background) {
            MoreScreenContent(
                onWebPage = { _, _ -> },
                onVideoDetail = {},
                onVideosClick = {},
                currentLanguage = "English",
                currentAppTheme = "SYSTEM",
                canShowLanguageDialog = remember { mutableStateOf(false) },
                canShowAppThemeDialog = remember { mutableStateOf(false) },
                appThemes = listOf("System Default", "Light", "Dark"),
                languages = listOf("en" to "English", "es" to "Spanish"),
                onSaveLanguage = {},
                onSaveTheme = {},
                onLanguageDialogDismiss = {},
                onThemeDialogDismiss = {},
                onLanguageDialogOpen = {},
                onThemeDialogOpen = {}
            )
        }
    }
}

@Preview(name = "Language Dialog", showBackground = true)
@Composable
fun LanguageDialogPreview() {
    FootballTheme {
        Surface {
            LanguageSelectionDialog(
                dismissDialog = {},
                onConfirmation = {},
                selectedOption = "English"
            )
        }
    }
}

@Preview(name = "App Theme Dialog", showBackground = true)
@Composable
fun AppThemeDialogPreview() {
    FootballTheme {
        Surface {
            AppThemeSelectionDialog(
                dismissDialog = {},
                onConfirmation = {},
                selectedOption = "SYSTEM"
            )
        }
    }
}