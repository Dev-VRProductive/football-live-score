package com.football.score.league.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.football.common.R
import com.football.common.extensions.GreenColor
import com.football.model.Leagues
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * The season on the league header: a compact "2026/27" pill that opens a sheet listing every
 * season with its dates, marking the current one and the one on screen. Selecting passes the API
 * year.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeagueYearDropdown(
    selectedYear: Int?,
    seasons: List<Int>?,
    fullSeasons: List<Leagues.Response.Season?>? = null,
    onYearSelected: (Int) -> Unit
) {
    val year = selectedYear ?: return
    var showSheet by rememberSaveable { mutableStateOf(false) }
    val details = remember(fullSeasons) { fullSeasons.orEmpty().filterNotNull().associateBy { it.year } }

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.16f))
            .clickable { showSheet = true }
            .padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(seasonLabel(year, details[year]), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        Icon(
            imageVector = Icons.Outlined.KeyboardArrowDown,
            contentDescription = stringResource(R.string.season),
            tint = Color.White,
            modifier = Modifier.size(20.dp),
        )
    }

    if (showSheet) {
        val years = seasons.orEmpty()
        val listState = rememberLazyListState(initialFirstVisibleItemIndex = (years.indexOf(year) - 2).coerceAtLeast(0))
        ModalBottomSheet(
            onDismissRequest = { showSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        ) {
            Text(
                text = stringResource(R.string.season),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 20.dp).padding(bottom = 8.dp),
            )
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.navigationBarsPadding(),
            ) {
                items(years, key = { it }) { y ->
                    SeasonOption(
                        label = seasonLabel(y, details[y]),
                        dates = seasonDates(details[y]),
                        isCurrent = details[y]?.current == true,
                        selected = y == year,
                        onClick = {
                            showSheet = false
                            if (y != year) onYearSelected(y)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun SeasonOption(label: String, dates: String?, isCurrent: Boolean, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(label, fontSize = 16.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold)
                if (isCurrent) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.season_current),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = GreenColor,
                        modifier = Modifier
                            .background(GreenColor.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }
            dates?.let {
                Text(it, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }
        }
        if (selected) {
            Icon(Icons.Filled.Check, contentDescription = null, tint = GreenColor, modifier = Modifier.size(22.dp))
        }
    }
}

/** "2026/27" for a season over two years, else just "2026". */
internal fun seasonLabel(year: Int, season: Leagues.Response.Season?): String {
    val start = season?.start?.take(4)?.toIntOrNull()
    val end = season?.end?.take(4)?.toIntOrNull()
    return if (start != null && end != null && end > start) "$start/${end.toString().takeLast(2)}" else year.toString()
}

/** "Aug 2026 – May 2027", or null when the API gives no dates. */
private fun seasonDates(season: Leagues.Response.Season?): String? {
    val format = DateTimeFormatter.ofPattern("MMM yyyy")
    fun parse(date: String?) = date?.takeIf { it.length >= 10 }?.let { runCatching { LocalDate.parse(it.take(10)) }.getOrNull() }
    val start = parse(season?.start) ?: return null
    val end = parse(season?.end) ?: return start.format(format)
    return "${start.format(format)} – ${end.format(format)}"
}
