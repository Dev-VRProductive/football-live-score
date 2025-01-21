package com.football.score.more

import android.app.Activity
import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.football.common.LocaleHelper
import com.football.common.R
import designsystem.component.MinSpace
import designsystem.component.NiaChip
import designsystem.component.SmallSpace
import designsystem.theme.FootballTheme
import kotlinx.coroutines.flow.collectLatest

@Composable
fun LanguageSelectionDialog(
    dismissDialog: () -> Unit,
    onConfirmation: (String) -> Unit,
) {
    var selectedOption by remember { mutableStateOf("en") }
    val languages = listOf(
        "en" to stringResource(id = R.string.english),
        "pl" to stringResource(id = R.string.polish),
        "pt-rBR" to stringResource(id = R.string.portuguese)
    )

    AlertDialogExample(
        onDismissRequest = dismissDialog,
        onConfirmation = {
            onConfirmation.invoke(selectedOption)
        },
        dialogTitle = stringResource(R.string.language),
        text = {
            Column {
                ChipGroup(
                    options = languages,
                    selectedOption = selectedOption,
                    onOptionSelected = { selectedOption = it }
                )
            }
        },
        icon = Icons.Default.Language
    )
}

@Composable
fun AlertDialogExample(
    onDismissRequest: () -> Unit,
    onConfirmation: () -> Unit,
    dialogTitle: String,
    text: @Composable (() -> Unit)? = null,
    icon: ImageVector,
) {
    AlertDialog(
        icon = {
            Icon(icon, contentDescription = "Example Icon")
        },
        title = {
            Text(text = dialogTitle)
        },
        text = text,
        onDismissRequest = {
            onDismissRequest()
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirmation()
                }
            ) {
                Text("Confirm")
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    onDismissRequest()
                }
            ) {
                Text("Dismiss")
            }
        }
    )
}

@Composable
fun ChipGroup(
    options: List<Pair<String, String>>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight(align = Alignment.CenterVertically)
    ) {
        options.forEachIndexed { index, option ->
            NiaChip(
                selected = selectedOption == option.first,
                onSelectedChange = { onOptionSelected(option.first) },
            ) {
                Text(text = option.second)
            }
            if (index < options.size - 1) { // Add spacer only before all but the last chip
                Spacer(modifier = Modifier.width(8.dp))
            }
        }
    }
}

@Composable
fun SettingsScreen(settingViewModel: SettingViewModel = hiltViewModel()) {
    val canShowLanguageDialog = remember { mutableStateOf(false) }
    var currentLanguage by remember { mutableStateOf("") }
    val context = LocalContext.current
    val languages = listOf(
        "en" to stringResource(id = R.string.english),
        "pl" to stringResource(id = R.string.polish),
        "pt-rBR" to stringResource(id = R.string.portuguese)
    )

    LaunchedEffect(Unit) {
        settingViewModel.getAppLanguage().collectLatest { language ->
            currentLanguage =
                languages.firstOrNull { it.first == language }?.second ?: languages.first().second
        }
    }
    if (canShowLanguageDialog.value) {
        LanguageSelectionDialog(onConfirmation = {
            Log.e("MoreScreen: ",it )
            canShowLanguageDialog.value = false
            LocaleHelper.setLocale(context, it)
            settingViewModel.saveLanguage(it)
            (context as Activity).recreate()
        }, dismissDialog = {
            canShowLanguageDialog.value = false
        })
    }
    FootballTheme {
        Surface {
            Column(
                modifier = Modifier
                    .padding(10.dp)
                    .fillMaxSize()
            ) {

                SmallSpace()
                Card(Modifier.fillMaxWidth()) {
                    Column {
                        Row(Modifier.fillMaxWidth().padding(4.dp)) {
                            SmallSpace()
                            Icon(
                                imageVector = Icons.Default.WbSunny,
                                contentDescription = ""
                            )
                            SmallSpace()
                            Column {
                                Text(text = stringResource(id = R.string.theme))
                                Text(text = stringResource(id = R.string.english), fontSize = 13.sp, fontWeight = FontWeight.Light)
                            }
                        }
                        MinSpace()
                        HorizontalDivider()
                        MinSpace()
                        Row(Modifier.fillMaxWidth().clickable{
                            canShowLanguageDialog.value = true

                        }.padding(4.dp)) {
                            SmallSpace()
                            Icon(
                                imageVector = Icons.Default.Language,
                                contentDescription = ""
                            )
                            SmallSpace()
                            Column {
                                Text(text = stringResource(id = R.string.language))
                                Text(text = currentLanguage,fontSize = 13.sp, fontWeight = FontWeight.Light)
                            }
                        }
                    }
                }
                /*Row {
                    Space()
                    Icon(imageVector = Icons.Rounded.Person, contentDescription = "")
                    SmallSpace()
                    Text(text = stringResource(id = R.string.we_can_keep_your_settings_safe))
                }
                Row {
                    Space()
                    Space()
                    Button(onClick = { }) {

                        Text(text = stringResource(id = R.string.signin))
                    }
                }
                Space()
                Row {
                    Space()
                    Image(
                        painter = painterResource(id = R.drawable.ic_transfer),
                        contentDescription = ""
                    )
                    SmallSpace()
                    Column {
                        Text(text = stringResource(id = R.string.app_plus))
                        Text(text = stringResource(id = R.string.remove_ads_exclusive))
                    }
                }
                Space()
                Row {
                    Space()
                    Image(
                        painter = painterResource(id = R.drawable.ic_transfer),
                        contentDescription = ""
                    )
                    SmallSpace()
                    Text(text = stringResource(id = R.string.transfers))
                }*/

                /*Space()
                Row {
                    Space()
                    Icon(imageVector = Icons.Default.Notifications, contentDescription = "")
                    SmallSpace()
                    Column {
                        Text(text = stringResource(id = R.string.app_plus))
                        Text(text = stringResource(id = R.string.remove_ads_exclusive))
                    }
                }*/

                /*Space()
                Row {
                    Space()
                    Icon(imageVector = Icons.Default.Settings, contentDescription = "")

                    SmallSpace()
                    Text(text = stringResource(id = R.string.settings))
                }*/
            }


        }
    }
}