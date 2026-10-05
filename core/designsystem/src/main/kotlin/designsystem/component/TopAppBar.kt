@file:OptIn(ExperimentalMaterial3Api::class)

package designsystem.component

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import designsystem.icon.NiaIcons

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NiaTopAppBar(
    @StringRes titleRes: Int?,
    navigationIcon: ImageVector,
    navigationIconContentDescription: String,
    actionString: Int?,
    actionIconContentDescription: String,
    modifier: Modifier = Modifier,
    colors: TopAppBarColors = TopAppBarDefaults.topAppBarColors(),
    onNavigationClick: () -> Unit = {},
    onActionClick: () -> Unit = {},
) {
    CenterAlignedTopAppBar(
        title = { titleRes?.let { Text(text = stringResource(id = it)) } },
        navigationIcon = {
            IconButton(onClick = onNavigationClick) {
                Icon(
                    imageVector = navigationIcon,
                    contentDescription = navigationIconContentDescription,
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
        },
        actions = {
            actionString?.let {
                Text(
                    text = stringResource(id = it),
                    style = TextStyle(
                        color = MaterialTheme.colorScheme.tertiary,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier
                        .padding(6.dp)
                        .clickable {
                            onActionClick.invoke()
                        })
            }
        },
        colors = colors,
        modifier = modifier.testTag("niaTopAppBar"),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NiaTopAppBar(
    @StringRes titleRes: Int?,
    navigationIcon: ImageVector,
    navigationIconContentDescription: String,
    modifier: Modifier = Modifier,
    action: @Composable (() -> Unit)? = null,
    actionIconContentDescription: String,
    colors: TopAppBarColors = TopAppBarDefaults.topAppBarColors(),
    onNavigationClick: () -> Unit = {},
) {
    CenterAlignedTopAppBar(
        title = { titleRes?.let { Text(text = stringResource(id = it)) } },
        navigationIcon = {
            IconButton(onClick = onNavigationClick) {
                Icon(
                    imageVector = navigationIcon,
                    contentDescription = navigationIconContentDescription,
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
        },
        actions = {
            action?.invoke()

        },
        colors = colors,
        modifier = modifier.testTag("niaTopAppBar"),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FootballTopAppBar(
    modifier: Modifier = Modifier,
    title: @Composable () -> Unit = {},
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    color: Color = MaterialTheme.colorScheme.primaryContainer,
    colors: TopAppBarColors = TopAppBarColors(
        containerColor = color,
        scrolledContainerColor = color,
        navigationIconContentColor = Color.White,
        titleContentColor = Color.White,
        actionIconContentColor = Color.White
    ),
    onNavigationClick: () -> Unit = {},
    onActionClick: () -> Unit = {}
) {
    TopAppBar(
        title = title,
        navigationIcon = navigationIcon,
        actions = actions,
        colors = colors,
        modifier = modifier.testTag("niaTopAppBar"),
    )
}

@Preview("Top Icons App Bar")

@Composable
fun MyTopAppBarWithNavigation(
    modifier: Modifier = Modifier,
    titleTextId: Int = com.football.common.R.string.app_name,
    onSearch: ((String) -> Unit)? = null,
    onMatchSchedule: (() -> Unit)? = null,
    sortByTime: Boolean = false,
    onToggleSortByTime: (() -> Unit)? = null,
    onCollapseAllLeagues: (() -> Unit)? = null,
    onExpandAllLeagues: (() -> Unit)? = null,
    onSettingsClick: (() -> Unit)? = null,
) {
    TopAppBar(
        title = {
            NiaImage(
                drawableRes = com.football.common.R.drawable.ic_format_wordmark,
                contentDescription = stringResource(id = com.football.common.R.string.app_name),
                modifier = Modifier.height(65.dp)
            )
        },
        navigationIcon = {

        },
        actions = { /*ActionItems() */
            Row(verticalAlignment = Alignment.CenterVertically) {

                if (titleTextId == com.football.common.R.string.leagues) {
                    Icon(
                        imageVector = NiaIcons.Search,
                        modifier = Modifier
                            .padding(start = 10.dp, end = 6.dp, top = 6.dp, bottom = 6.dp)
                            .clickable {
                                onSearch?.invoke("Leagues")
                            },
                        contentDescription = stringResource(id = com.football.common.R.string.search)
                    )
                } else if (titleTextId == com.football.common.R.string.matches) {
                    Icon(
                        imageVector = NiaIcons.Search,
                        modifier = Modifier
                            .padding(start = 10.dp, end = 6.dp, top = 6.dp, bottom = 6.dp)
                            .clickable {
                                onSearch?.invoke("Matches")
                            },
                        contentDescription = stringResource(id = com.football.common.R.string.search)
                    )
                    MinSpace()
                    Icon(
                        imageVector = NiaIcons.Calender,
                        modifier = Modifier
                            .padding(start = 6.dp, end = 6.dp, top = 6.dp, bottom = 6.dp)
                            .clickable {
                                onMatchSchedule?.invoke()
                            },
                        contentDescription = "calender"
                    )
                    MinSpace()
                }

                Box {
                    var expanded by remember { mutableStateOf(false) }
                    Icon(
                        imageVector = NiaIcons.MoreVert,
                        modifier = Modifier
                            .padding(start = 6.dp, end = 10.dp, top = 6.dp, bottom = 6.dp)
                            .clickable { expanded = true },
                        contentDescription = stringResource(id = com.football.common.R.string.more_options)
                    )
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }) {
                        DropdownMenuItem(
                            text = { Text(stringResource(id = com.football.common.R.string.settings)) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            onClick = {
                                expanded = false
                                onSettingsClick?.invoke()
                            }
                        )

                        if (titleTextId == com.football.common.R.string.matches) {
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text(stringResource(id = com.football.common.R.string.by_time)) },
                                trailingIcon = {
                                    Checkbox(
                                        checked = sortByTime,
                                        onCheckedChange = { onToggleSortByTime?.invoke() }
                                    )
                                },
                                onClick = { onToggleSortByTime?.invoke() }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(id = com.football.common.R.string.collapse_all_leagues)) },
                                onClick = {
                                    expanded = false
                                    onCollapseAllLeagues?.invoke()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(id = com.football.common.R.string.expand_all_leagues)) },
                                onClick = {
                                    expanded = false
                                    onExpandAllLeagues?.invoke()
                                }
                            )
                        }
                    }
                }

            }
        },

        colors = TopAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            scrolledContainerColor = MaterialTheme.colorScheme.primaryContainer,
            navigationIconContentColor = Color.White,
            titleContentColor = Color.White,
            actionIconContentColor = Color.White
        ),
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NiaTopAppBar(
    @StringRes titleRes: Int?,
    navigationIcon: ImageVector,
    navigationIconContentDescription: String,
    actionIcon: ImageVector,
    actionIconContentDescription: String,
    modifier: Modifier = Modifier,
    colors: TopAppBarColors = TopAppBarDefaults.topAppBarColors(),
    isLoading: Boolean,
    onNavigationClick: () -> Unit = {},
    onActionClick: () -> Unit = {},
) {
    CenterAlignedTopAppBar(
        title = { titleRes?.let { Text(text = stringResource(id = it)) } },
        navigationIcon = {
            IconButton(onClick = onNavigationClick) {
                Icon(
                    imageVector = navigationIcon,
                    contentDescription = navigationIconContentDescription,
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
        },
        actions = {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .size(20.dp)
                        .aspectRatio(1f)
                )
            } else {
                IconButton(onClick = onActionClick) {

                    Icon(
                        imageVector = actionIcon,
                        contentDescription = actionIconContentDescription,
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }

            }

        },
        colors = colors,
        modifier = modifier.testTag("niaTopAppBar"),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview("Top App Bar")
@Composable
private fun NiaTopAppBarPreview() {
    NiaTopAppBar(
        titleRes = android.R.string.untitled,
        navigationIcon = NiaIcons.Search,
        navigationIconContentDescription = "Navigation icon",
        actionString = com.football.common.R.string.matches,
        actionIconContentDescription = "Action icon",
    )
}


@OptIn(ExperimentalMaterial3Api::class)
@Preview("Top Multiple App Bar")
@Composable
private fun NiaTopMultipleAppBarPreview() {
    NiaTopAppBar(
        titleRes = android.R.string.untitled,
        navigationIcon = NiaIcons.ArrowBack,
        navigationIconContentDescription = "Navigation icon",
        action = { ActionItems() },
        actionIconContentDescription = "Action icon",
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview("Top Icons App Bar")
@Composable
private fun NiaTopIconsAppBarPreview() {
    NiaTopAppBar(
        titleRes = android.R.string.untitled,
        navigationIcon = NiaIcons.ArrowBack,
        navigationIconContentDescription = "Navigation icon",
        actionIcon = NiaIcons.GroupIcon,
        actionIconContentDescription = "Action icon",
        isLoading = false
    )
}

@Composable
fun ActionItems() {

    Row {
        Icon(
            imageVector = NiaIcons.Time,
            modifier = Modifier
                .padding(start = 10.dp, end = 10.dp, top = 6.dp, bottom = 6.dp)
                .clickable {

                },
            contentDescription = ""
        )

        Icon(
            imageVector = NiaIcons.Calender,
            modifier = Modifier
                .padding(start = 10.dp, end = 10.dp, top = 6.dp, bottom = 6.dp)
                .clickable {

                },
            contentDescription = ""
        )

        Icon(
            imageVector = NiaIcons.Search,
            modifier = Modifier
                .padding(start = 10.dp, end = 10.dp, top = 6.dp, bottom = 6.dp)
                .clickable {

                },
            contentDescription = ""
        )

        Icon(
            imageVector = NiaIcons.MoreVert,
            modifier = Modifier
                .padding(start = 10.dp, end = 10.dp, top = 6.dp, bottom = 6.dp)
                .clickable {

                },
            contentDescription = ""
        )
    }
}
