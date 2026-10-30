package com.football.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.football.common.R
import com.football.common.extensions.toIntOrDefault
import com.football.common.extensions.toStringOrEmpty
import com.football.common.extensions.toTableStatus
import com.football.model.FixtureDetail
import com.football.model.Standings
import com.football.model.navigation.TeamNav
import designsystem.component.FootImage
import designsystem.component.SmallSpace
import designsystem.component.debounceClick

/**
 * Shared in core:ui (not :feature:matches) because :feature:league and :feature:teams also
 * render league standings tables in their own tabs and previously had to depend on the matches
 * feature module directly just to reuse this composable and its private helpers below.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TableListing(
    modifier: Modifier = Modifier,
    standing: List<Standings.Response?>? = listOf(),
    onTeamClick: (TeamNav) -> Unit,
    fixtureDetail: FixtureDetail.Response? = null,
    teamId: String? = null
) {
    var selectedOption by remember { mutableStateOf("") }
    var standingTypeSelected by remember { mutableIntStateOf(StandingType.OVERALL.string) }
    if (selectedOption.isEmpty()) {
        selectedOption = stringResource(R.string.full_form)
    }

    val options = listOf(
        stringResource(id = R.string.short_form),
        stringResource(id = R.string.full_form),
        stringResource(id = R.string.form)
    )
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SegmentedControl(
                    modifier = Modifier.wrapContentWidth(),
                    options = options,
                    selectedOption = selectedOption,
                    onOptionSelected = { selectedOption = it }
                )
                StandingType(
                    modifier = Modifier.wrapContentWidth(),
                    onOptionSelected = { standingTypeSelected = it }
                )
            }
        }
        item {
            standing?.forEach { standingResponse ->
                if (standingResponse?.league?.standings?.size.toIntOrDefault() > 1) {
                    standingResponse?.league?.standings?.forEach { standingList ->
                        Column {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                ) {
                                    RankHeader(
                                        rank = standingList.firstOrNull()?.group.toStringOrEmpty(),
                                        update = standingList.firstOrNull()?.update
                                    )
                                    TopHeader(selectedOption, standingTypeSelected)
                                    standingList.forEach {
                                        TeamInfo(
                                            fixtureDetail = fixtureDetail,
                                            item = it,
                                            selectedOption = selectedOption,
                                            standingTypeSelected = standingTypeSelected,
                                            onTeamClick = onTeamClick,
                                            teamId = teamId
                                        )
                                    }
                                }
                            }
                            SmallSpace()
                        }
                    }
                } else {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            LeagueHeader(standingResponse?.league)
                            TopHeader(selectedOption, standingTypeSelected)
                            standingResponse?.league?.standings?.forEach { standingItem ->
                                standingItem.forEach {
                                    TeamInfo(
                                        fixtureDetail = fixtureDetail,
                                        item = it,
                                        selectedOption = selectedOption,
                                        standingTypeSelected = standingTypeSelected,
                                        onTeamClick = onTeamClick,
                                        teamId = teamId
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Description legend — show unique promotion/relegation descriptions
        item {
            val allDescriptions = standing
                ?.flatMap { it?.league?.standings.orEmpty() }
                ?.flatten()
                ?.mapNotNull { it.description }
                ?.distinct()
                ?.filter { it.isNotBlank() }
                .orEmpty()
            if (allDescriptions.isNotEmpty()) {
                Column(Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                    allDescriptions.forEach { desc ->
                        val lower = desc.lowercase()
                        val pillColor = when {
                            lower.contains("champions league") -> Color(0xFF10B981)
                            lower.contains("europa league") -> Color(0xFF3B82F6)
                            lower.contains("conference league") -> Color(0xFF06B6D4)
                            lower.contains("relegat") -> Color(0xFFEF4444)
                            lower.contains("promot") -> Color(0xFF10B981)
                            else -> null
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 2.dp)
                        ) {
                            pillColor?.let {
                                Box(
                                    modifier = Modifier
                                        .size(width = 8.dp, height = 8.dp)
                                        .clip(CircleShape)
                                        .background(it)
                                )
                            } ?: Box(Modifier.size(8.dp))
                            Text(
                                text = desc,
                                modifier = Modifier.padding(start = 6.dp),
                                style = TextStyle(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TeamInfo(
    fixtureDetail: FixtureDetail.Response?,
    item: Standings.Response.League.Standing,
    selectedOption: String,
    standingTypeSelected: Int,
    onTeamClick: (TeamNav) -> Unit,
    teamId: String? = null
) {
    val description = item.description?.lowercase().orEmpty()
    val qualificationColor = when {
        description.contains("champions league") -> Color(0xFF10B981)
        description.contains("europa league") -> Color(0xFF3B82F6)
        description.contains("conference league") -> Color(0xFF06B6D4)
        description.contains("relegation") -> Color(0xFFEF4444)
        else -> Color.Transparent
    }

    val isHighlighted = fixtureDetail?.teams?.home?.id == item.team?.id ||
            fixtureDetail?.teams?.away?.id == item.team?.id ||
            teamId == item.team?.id.toStringOrEmpty()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isHighlighted) {
                    Modifier.background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.55f))
                } else {
                    Modifier
                }
            )
            .debounceClick {
                item.team?.apply {
                    onTeamClick.invoke(
                        TeamNav(
                            id = id.toStringOrEmpty(),
                            logo = logo,
                            name = name
                        )
                    )
                }
            }
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Slim, rounded qualification pill on the far left (inset, not a harsh block)
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(18.dp)
                .clip(RoundedCornerShape(1.5.dp))
                .background(qualificationColor)
        )

        // Rank #
        Text(
            text = item.rank.toStringOrEmpty(),
            modifier = Modifier.width(22.dp),
            textAlign = TextAlign.Center,
            style = TextStyle(
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )

        // Team Logo
        FootImage(
            url = item.team?.logo.toStringOrEmpty(),
            modifier = Modifier
                .padding(start = 4.dp, end = 6.dp)
                .size(20.dp),
            contentDescription = "TeamLogo"
        )

        // Team Name
        Text(
            text = item.team?.name.toStringOrEmpty(),
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(
                fontWeight = if (isHighlighted) FontWeight.Medium else FontWeight.Normal,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        )

        // Stats columns
        when (selectedOption) {
            stringResource(R.string.short_form) -> {
                val formItem = when (standingTypeSelected) {
                    StandingType.HOME.string -> item.home
                    StandingType.AWAY.string -> item.away
                    else -> item.all
                }
                formItem?.let { ShortForm(it, item.goalsDiff, item.points) }
            }

            stringResource(R.string.full_form) -> {
                val formItem = when (standingTypeSelected) {
                    StandingType.HOME.string -> item.home
                    StandingType.AWAY.string -> item.away
                    else -> item.all
                }
                formItem?.let { FullForm(it, item.goalsDiff, item.points) }
            }

            stringResource(R.string.form) -> {
                val forms = item.form?.toCharArray()
                Row(
                    modifier = Modifier.padding(end = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    forms?.forEach {
                        Form(
                            it,
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LeagueHeader(league: Standings.Response.League?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val iconUrl = if (!league?.logo.isNullOrEmpty()) league.logo.toStringOrEmpty()
        else league?.flag.toStringOrEmpty()
        FootImage(
            url = iconUrl,
            modifier = Modifier.size(24.dp),
            contentDescription = "LeagueLogo"
        )
        Text(
            text = league?.name.toStringOrEmpty(),
            modifier = Modifier.padding(start = 10.dp),
            style = TextStyle(
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        )
    }
}

@Composable
private fun RankHeader(rank: String, update: String? = null) {
    Row(
        modifier = Modifier.padding(start = 14.dp, top = 10.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = rank,
            style = TextStyle(
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        )
    }
    if (!update.isNullOrEmpty()) {
        val formatted = try {
            val date = update.substring(0, 10)
            val parts = date.split("-")
            val months = listOf(
                "Jan", "Feb", "Mar", "Apr", "May", "Jun",
                "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
            )
            val m = parts[1].toIntOrNull()?.let { months.getOrNull(it - 1) } ?: parts[1]
            "Updated: ${parts[2]} $m ${parts[0]}"
        } catch (e: Exception) {
            ""
        }
        if (formatted.isNotEmpty()) {
            Text(
                text = formatted,
                modifier = Modifier.padding(start = 14.dp, bottom = 6.dp),
                style = TextStyle(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

@Composable
private fun TopHeader(selectedOption: String, standingTypeSelected: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 8.dp, end = 8.dp, top = 4.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Space matching indicator bar width (3.dp)
        Box(modifier = Modifier.width(3.dp))

        // Rank header (#)
        Text(
            text = "#",
            modifier = Modifier.width(22.dp),
            textAlign = TextAlign.Center,
            style = TextStyle(
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )

        // Team header
        Text(
            text = "Team",
            modifier = Modifier
                .weight(1f)
                .padding(start = 28.dp),
            textAlign = TextAlign.Start,
            style = TextStyle(
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )

        when (selectedOption) {
            stringResource(R.string.short_form) -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    HeaderItem(title = "Pl", modifier = Modifier.width(36.dp))
                    HeaderItem(title = "GD", modifier = Modifier.width(36.dp))
                    HeaderItem(title = "Pts", modifier = Modifier.width(34.dp))
                }
            }

            stringResource(R.string.full_form) -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    HeaderItem(title = "Pl", modifier = Modifier.width(26.dp))
                    HeaderItem(title = "W", modifier = Modifier.width(26.dp))
                    HeaderItem(title = "D", modifier = Modifier.width(26.dp))
                    HeaderItem(title = "L", modifier = Modifier.width(26.dp))
                    HeaderItem(title = "+/-", modifier = Modifier.width(44.dp))
                    HeaderItem(title = "GD", modifier = Modifier.width(32.dp))
                    HeaderItem(title = "Pts", modifier = Modifier.width(30.dp))
                }
            }

            stringResource(R.string.form) -> {
                val formTitle = when (standingTypeSelected) {
                    StandingType.OVERALL.string -> stringResource(id = R.string.last_n_matches, "5")
                    StandingType.HOME.string -> stringResource(id = R.string.last_home_matches)
                    else -> stringResource(id = R.string.last_away_matches)
                }
                Text(
                    text = formTitle,
                    modifier = Modifier.padding(end = 6.dp),
                    textAlign = TextAlign.End,
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
    }
}

@Composable
private fun FullForm(item: Standings.Response.League.Standing.All, goalDiff: Int?, points: Int?) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        TableItem(title = item.played.toStringOrEmpty(), modifier = Modifier.width(26.dp))
        TableItem(title = item.win.toStringOrEmpty(), modifier = Modifier.width(26.dp))
        TableItem(title = item.draw.toStringOrEmpty(), modifier = Modifier.width(26.dp))
        TableItem(title = item.lose.toStringOrEmpty(), modifier = Modifier.width(26.dp))
        TableItem(
            title = "${item.goals?.forX.toIntOrDefault()}-${item.goals?.against.toIntOrDefault()}",
            modifier = Modifier.width(44.dp)
        )
        TableItem(
            title = if (goalDiff.toIntOrDefault() > 0) "+${goalDiff.toIntOrDefault()}" else goalDiff.toStringOrEmpty(),
            modifier = Modifier.width(32.dp)
        )
        TableItem(
            title = points.toStringOrEmpty(),
            modifier = Modifier.width(30.dp),
            isEmphasized = true
        )
    }
}

@Composable
private fun ShortForm(item: Standings.Response.League.Standing.All, goalDiff: Int?, points: Int?) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        TableItem(title = item.played.toStringOrEmpty(), modifier = Modifier.width(36.dp))
        TableItem(
            title = if (goalDiff.toIntOrDefault() > 0) "+${goalDiff.toIntOrDefault()}" else goalDiff.toStringOrEmpty(),
            modifier = Modifier.width(36.dp)
        )
        TableItem(
            title = points.toStringOrEmpty(),
            modifier = Modifier.width(34.dp),
            isEmphasized = true
        )
    }
}

enum class StandingType(val string: Int) {
    OVERALL(R.string.overall), HOME(R.string.home), AWAY(R.string.away)
}

@Composable
fun StandingType(modifier: Modifier = Modifier, onOptionSelected: (Int) -> Unit) {
    var standingTypeExpanded by remember { mutableStateOf(false) }
    var standingTypeSelected by remember { mutableIntStateOf(StandingType.OVERALL.string) }
    val standingType = StandingType.entries
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .wrapContentWidth()
                .clickable { standingTypeExpanded = !standingTypeExpanded }
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(id = standingTypeSelected),
                style = TextStyle(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )
            Icon(
                Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                modifier = Modifier
                    .padding(start = 2.dp)
                    .size(16.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        DropdownMenu(
            expanded = standingTypeExpanded,
            onDismissRequest = { standingTypeExpanded = false },
            modifier = Modifier.wrapContentWidth()
        ) {
            standingType.forEach { item ->
                DropdownMenuItem(
                    onClick = {
                        standingTypeExpanded = false
                        standingTypeSelected = item.string
                        onOptionSelected.invoke(item.string)
                    },
                    text = {
                        Text(
                            text = stringResource(id = item.string),
                            fontSize = 12.sp,
                            fontWeight = if (item.string == standingTypeSelected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                )
            }
        }
    }
}
