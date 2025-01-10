package com.football.score.more

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import designsystem.component.SmallSpace

import com.football.common.R
import designsystem.component.NiaBackground
import designsystem.component.Space
import designsystem.icon.NiaIcons
import designsystem.theme.FootballTheme

@Composable
fun MoreScreen() {
    FootballTheme {
        Surface {
            Column(modifier = Modifier.padding(20.dp).fillMaxSize()) {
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