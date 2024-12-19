@file:OptIn(ExperimentalMaterial3Api::class)

package designsystem.component

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    colors: TopAppBarColors = TopAppBarDefaults.centerAlignedTopAppBarColors(),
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
    action: @Composable (() -> Unit)? = null,
    actionIconContentDescription: String,
    modifier: Modifier = Modifier,
    colors: TopAppBarColors = TopAppBarDefaults.centerAlignedTopAppBarColors(),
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
fun NiaTopAppBar(
    @StringRes titleRes: Int?,
    @StringRes navigationRes: Int?,
    navigationIconContentDescription: String,
    actionString: Int?,
    actionIconContentDescription: String,
    modifier: Modifier = Modifier,
    colors: TopAppBarColors = TopAppBarDefaults.centerAlignedTopAppBarColors(),
    onNavigationClick: () -> Unit = {},
    onActionClick: () -> Unit = {}
) {
    CenterAlignedTopAppBar(
        title = { titleRes?.let { Text(text = stringResource(id = it)) } },
        navigationIcon = {
            navigationRes?.let {
                Text(text = stringResource(id = it), modifier = Modifier.clickable {
                    onNavigationClick.invoke()
                })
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
@Preview("Top Icons App Bar")

@Composable
fun MyTopAppBarWithNavigation(titleTextId: Int= com.football.common.R.string.app_name,onSearch:(()->Unit)?=null) {
    TopAppBar(
        title = {
            Text(
                text = stringResource(id = titleTextId),
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentWidth(Alignment.Start),
                fontSize = 22.sp,
                style = TextStyle(fontWeight = FontWeight.Bold)
            )
        },
        navigationIcon = {

        },
        actions = { /*ActionItems() */
            Row {


                if (titleTextId==com.football.common.R.string.matches){
                    Icon(
                        imageVector = NiaIcons.Search,
                        modifier = Modifier
                            .padding(start = 10.dp, end = 10.dp, top = 6.dp, bottom = 6.dp)
                            .clickable {
                            onSearch?.invoke()
                            },
                        contentDescription = ""
                    )
                }
                Icon(
                    imageVector = NiaIcons.MoreVert,
                    modifier = Modifier
                        .padding(start = 10.dp, end = 10.dp, top = 6.dp, bottom = 6.dp)
                        .clickable {

                        },
                    contentDescription = ""
                )
            }
        },

        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(),

    )
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NiaTopAppBar(
    @StringRes titleRes: Int?,
    @StringRes navigationRes: Int?,
    navigationIconContentDescription: String,
    actionString: Int?,
    actionIconContentDescription: String,
    modifier: Modifier = Modifier,
    colors: TopAppBarColors = TopAppBarDefaults.centerAlignedTopAppBarColors(),
    isLoading: Boolean,
    onNavigationClick: () -> Unit = {},
    onActionClick: () -> Unit = {},
) {
    TopAppBar(
        title = { titleRes?.let { Text(text = stringResource(id = it), fontSize = 16.sp) } },
        navigationIcon = {
            navigationRes?.let {
                Text(text = stringResource(id = it), modifier = Modifier
                    .padding(horizontal = 10.dp)
                    .clickable {
                        onNavigationClick.invoke()
                    },style = TextStyle(
                    color = MaterialTheme.colorScheme.tertiary,
                    fontWeight = FontWeight.Bold
                ))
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
    actionString: Int?,
    actionIconContentDescription: String,
    modifier: Modifier = Modifier,
    colors: TopAppBarColors = TopAppBarDefaults.centerAlignedTopAppBarColors(),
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
    actionIcon: ImageVector,
    actionIconContentDescription: String,
    modifier: Modifier = Modifier,
    colors: TopAppBarColors = TopAppBarDefaults.centerAlignedTopAppBarColors(),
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
@Preview("Top Multiple Text App Bar")
@Composable
private fun NiaTopMultipleTextAppBarPreview() {
    NiaTopAppBar(
        titleRes = android.R.string.untitled,
        navigationRes = android.R.string.untitled,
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
