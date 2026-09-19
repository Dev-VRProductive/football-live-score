package designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.LeadingIconTab
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.PrimaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import designsystem.icon.NiaIcons
import designsystem.theme.FootballTheme

/**
 * Now in Android tab. Wraps Material 3 [Tab] and shifts text label down.
 *
 * @param selected Whether this tab is selected or not.
 * @param onClick The callback to be invoked when this tab is selected.
 * @param modifier Modifier to be applied to the tab.
 * @param enabled Controls the enabled state of the tab. When `false`, this tab will not be
 * clickable and will appear disabled to accessibility services.
 * @param text The text label content.
 */
@Composable
fun NiaTab(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    text: String,
) {
    Tab(
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,

        text = {
            val style = MaterialTheme.typography.labelSmall.copy(textAlign = TextAlign.Center)
            ProvideTextStyle(
                value = style,
                content = {
                    Text(
                        text = text,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.wrapContentWidth(), style = TextStyle(
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    )
                },
            )
        },
    )
}

@Composable
fun DynamicTabRow(
    tabs: List<String>,
    selectedIndex: Int,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    onTabSelected: (Int) -> Unit
) {
    // This row commonly overflows (Summary/Events/Lineup/Stats/Table/H2H) with no built-in
    // signal that it scrolls — a trailing-edge fade hints there's more without blocking taps
    // on the tabs underneath (it's a plain, non-clickable scrim).
    // Height is pinned to the tab row's own 38.dp: without it, the fade's fillMaxHeight()
    // below inherits whatever height this Box's parent Column hands down (unbounded here),
    // which made the whole tab row swallow all the space meant for the pager beneath it.
    Box(modifier = Modifier
        .fillMaxWidth()
        .height(38.dp)) {
        ScrollableTabRow(
            selectedTabIndex = selectedIndex,
            edgePadding = 0.dp, // Ensures tabs align perfectly
            contentColor = MaterialTheme.colorScheme.onSurface,
            containerColor = containerColor,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    Modifier
                        .tabIndicatorOffset(tabPositions[selectedIndex])
                        .width(tabPositions[selectedIndex].contentWidth)
                        .height(3.dp)
                        .offset(y = (-6).dp),
                    color = Color.White,
                )
            },
            modifier = Modifier
                .height(38.dp)
                .fillMaxWidth()
        ) {
            tabs.forEachIndexed { index, title ->
                DynamicTab(
                    text = title,
                    selected = selectedIndex == index,
                    onClick = { onTabSelected(index) }
                )
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .width(28.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(containerColor.copy(alpha = 0f), containerColor)
                    )
                )
        )
    }
}

@Composable
fun DynamicTab(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Tab(
        selected = selected,
        onClick = onClick,
        modifier = Modifier.wrapContentWidth(), // Ensure width is based on content
        text = {
            val style = MaterialTheme.typography.labelSmall.copy(textAlign = TextAlign.Center)
            ProvideTextStyle(
                value = style,
                content = {
                    Text(
                        text = text,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(
                            horizontal = 4.dp,
                            vertical = 2.dp
                        ), // Reduce padding
                        style = TextStyle(
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    )
                },
            )
        }
    )
}

@Composable
fun NiaBottomTab(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
    label: @Composable () -> Unit

) {
    LeadingIconTab(
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        text = label,
        icon = content
    )
}

@Composable
fun TransparentNiaTab(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    text: String,
) {
    Tab(
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,

        text = {
            val style = MaterialTheme.typography.labelSmall.copy(textAlign = TextAlign.Center)
            ProvideTextStyle(
                value = style,
                content = {
                    Text(
                        text = text,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.wrapContentWidth(), style = TextStyle(
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                },
            )
        },
    )
}

/**
 * Now in Android tab row. Wraps Material 3 [TabRow].
 *
 * @param selectedTabIndex The index of the currently selected tab.
 * @param modifier Modifier to be applied to the tab row.
 * @param tabs The tabs inside this tab row. Typically this will be multiple [NiaTab]s. Each element
 * inside this lambda will be measured and placed evenly across the row, each taking up equal space.
 */
@Composable
fun NiaTabRow(
    selectedTabIndex: Int,
    modifier: Modifier = Modifier,
    tabs: @Composable () -> Unit,
) {
    TabRow(
        selectedTabIndex = selectedTabIndex,
        modifier = modifier
            .height(38.dp)
            .padding(0.dp),
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onSurface,
        indicator = { tabPositions ->
            val currentTabWidth = tabPositions[selectedTabIndex].contentWidth
            PrimaryIndicator(
                modifier = Modifier
                    .width(currentTabWidth)
                    .offset(y = (-6).dp)
                    .tabIndicatorOffset(tabPositions[selectedTabIndex]),
                height = 3.dp,
                color = Color.White,
            )
        },
        tabs = tabs,
    )
}

@Composable
fun TransparentTabRow(
    selectedTabIndex: Int,
    modifier: Modifier = Modifier,
    tabs: @Composable () -> Unit,
) {
    TabRow(
        selectedTabIndex = selectedTabIndex,
        modifier = modifier.padding(0.dp),
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.primary,
        indicator = { tabPositions ->
            val currentTabWidth = tabPositions[selectedTabIndex].contentWidth
            PrimaryIndicator(
                modifier = Modifier
                    .width(currentTabWidth)
                    .tabIndicatorOffset(tabPositions[selectedTabIndex]),
                height = 3.dp,
                color = MaterialTheme.colorScheme.primary,
            )
        },
        tabs = tabs,
    )
}


@Composable
fun BottomTabRow(
    selectedTabIndex: Int,
    modifier: Modifier = Modifier,
    tabs: @Composable () -> Unit,
) {

    TabRow(
        selectedTabIndex = selectedTabIndex,
        modifier = modifier.height(50.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.primary,
        indicator = { tabPositions ->
            val currentTabWidth = tabPositions[selectedTabIndex].contentWidth
            PrimaryIndicator(
                modifier = Modifier
                    .width(currentTabWidth)
                    .offset(y = (-45).dp)
                    .tabIndicatorOffset(tabPositions[selectedTabIndex]),
                height = 3.dp,
                color = MaterialTheme.colorScheme.primary,
            )
        },

        tabs = tabs,
    )
}

@ThemePreviews
@Composable
fun TabsPreview() {
    FootballTheme {
        val titles = listOf("Topics", "People", "Topics", "People", "Topics", "People")
        DynamicTabRow(tabs = titles, selectedIndex = 0) {

        }
    }
}

@ThemePreviews
@Composable
fun BottomTabsPreview() {
    FootballTheme {
        listOf(
            NiaIcons.UpcomingBorder,
            NiaIcons.BookmarksBorder,
            NiaIcons.Grid3x3,
        )
        listOf(
            NiaIcons.Upcoming,
            NiaIcons.Bookmarks,
            NiaIcons.Grid3x3,
        )
        val titles = listOf("Topics", "People", "Topics", "People")
        BottomTabRow(selectedTabIndex = 0) {
            titles.forEachIndexed { index, title ->
                NiaBottomTab(
                    selected = index == 0,
                    onClick = { },
                    content = {
                        Column {

                            Text(titles[index])
                        }

                    },

                    label = {

                    },
                )
            }
        }
    }
}

object NiaTabDefaults {
    val TabTopPadding = 7.dp
}
