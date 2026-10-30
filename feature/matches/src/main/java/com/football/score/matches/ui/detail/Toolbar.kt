package com.football.score.matches.ui.detail

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.football.common.R
import com.football.model.Fixtures
import designsystem.icon.NiaIcons
import kotlin.math.roundToInt

private val ContentPadding = 8.dp
private val Elevation = 4.dp
private val ButtonSize = 24.dp
private const val Alpha = 0.75f

private val ExpandedPadding = 1.dp
private val CollapsedPadding = 3.dp

private val ExpandedCostaRicaHeight = 20.dp
private val CollapsedCostaRicaHeight = 16.dp

private val ExpandedWildlifeHeight = 32.dp
private val CollapsedWildlifeHeight = 24.dp

private val MapHeight = CollapsedCostaRicaHeight * 2


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollapsingToolbar(
    @DrawableRes backgroundImageResId: Int,
    progress: Float,
    onFollowingClicked: () -> Unit,
    onSettingsButtonClicked: () -> Unit = {},
    onBack: (() -> Unit)?,
    fixture: Fixtures.Response,
    modifier: Modifier = Modifier,
    onFlagClick: ((String) -> Unit)? = null
) {
    val costaRicaHeight = with(LocalDensity.current) {
        lerp(CollapsedCostaRicaHeight.toPx(), ExpandedCostaRicaHeight.toPx(), progress).toDp()
    }
    val wildlifeHeight = with(LocalDensity.current) {
        lerp(CollapsedWildlifeHeight.toPx(), ExpandedWildlifeHeight.toPx(), progress).toDp()
    }
    val logoPadding = with(LocalDensity.current) {
        lerp(CollapsedPadding.toPx(), ExpandedPadding.toPx(), progress).toDp()
    }

    Surface(
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.surface)
                .fillMaxSize()
        ) {
            //#region Background Image
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surface)
                    .graphicsLayer {
                        alpha = progress * Alpha
                    }
                    .align(BiasAlignment(0f, 1f - ((1f - progress) * 0.75f)))
            )
            //#endregion
            Row(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(horizontal = ContentPadding)
                    .fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
            ) {

                CollapsingToolbarLayout(progress = progress) {
                    //#region Logo Images
                    /*  Row(
                          verticalAlignment = Alignment.CenterVertically, modifier = Modifier
                              .align(Alignment.Center)
                              .fillMaxWidth()
                              .background(MaterialTheme.colorScheme.surface)
                              .wrapContentHeight()
                      ) {

                          Column(
                              Modifier
                                  .weight(0.5f)
                                  .padding(start = 10.dp, end = 10.dp, top = 4.dp, bottom = 4.dp)
                          ) {
                              AsyncImage(
                                  model = fixture.teams?.away?.logo.toStringOrEmpty(),
                                  contentDescription = "Away",
                                  modifier = Modifier
                                      .size(35.dp)
                                      .align(Alignment.CenterHorizontally)
                                      .clickable {
                                          onFlagClick?.invoke(fixture.teams?.away?.id.toStringOrEmpty())
                                      }
                              )
                              Spacer(modifier = Modifier.size(5.dp))
                              Text(
                                  text = fixture?.teams?.away?.name.toStringOrEmpty(),
                                  modifier = Modifier.align(Alignment.CenterHorizontally),
                                  textAlign = TextAlign.Center
                              )
                          }


                          Spacer(modifier = Modifier.size(15.dp))
                          Column(
                              modifier = Modifier.weight(0.5f)
                          ) {
                              if (fixture.fixture?.status?.short.toStringOrEmpty() == "NS") {
                                  Text(
                                      text = fixture.fixture?.timestamp?.formatTimeStamp()
                                          .toStringOrEmpty(),
                                      color = Color.LightGray,
                                      textAlign = TextAlign.Center,
                                      modifier = Modifier.fillMaxWidth()
                                  )
                                  Text(
                                      text = fixture.fixture?.status?.long.toStringOrEmpty(),
                                      color = Color.LightGray,
                                      textAlign = TextAlign.Center,
                                      modifier = Modifier.fillMaxWidth(),
                                      fontSize = 14.sp
                                  )
                              } else if (fixture.goals != null && fixture.goals?.home != null && fixture.goals?.away != null) {
                                  Text(
                                      text = "${fixture.goals?.home.toStringOrEmpty()} - ${fixture.goals?.away.toStringOrEmpty()}",
                                      color = Color.White, textAlign = TextAlign.Center,
                                      modifier = Modifier
                                          .fillMaxWidth()
                                          .align(Alignment.CenterHorizontally),
                                      fontSize = 28.sp,
                                  )
                                  Spacer(modifier = Modifier.size(20.dp))
                                  Text(
                                      text = fixture.fixture?.status?.long.toStringOrEmpty(),
                                      color = Color.White,
                                      textAlign = TextAlign.Center,
                                      modifier = Modifier
                                          .fillMaxWidth()
                                          .padding(bottom = 10.dp),
                                      fontSize = 14.sp
                                  )
                              } else {
                                  Text(
                                      text = fixture.fixture?.status?.long.toStringOrEmpty(),
                                      color = Color.LightGray,
                                      textAlign = TextAlign.Center,
                                      modifier = Modifier.fillMaxWidth()
                                  )
                              }

                          }
                          Spacer(modifier = Modifier.size(15.dp))
                          Column(modifier = (Modifier.weight(0.5f))) {
                              AsyncImage(
                                  model = fixture.teams?.home?.logo.toStringOrEmpty(),
                                  contentDescription = "Away",
                                  modifier = Modifier
                                      .size(35.dp)
                                      .align(Alignment.CenterHorizontally)
                                      .clickable {
                                          onFlagClick?.invoke(fixture.teams?.home?.id.toStringOrEmpty())
                                      }
                              )
                              Spacer(modifier = Modifier.size(5.dp))
                              Text(
                                  text = fixture.teams?.home?.name.toStringOrEmpty(),
                                  modifier = Modifier.align(Alignment.CenterHorizontally),
                                  textAlign = TextAlign.Center
                              )
                          }


                      }*/
                    Image(
                        painter = painterResource(id = R.drawable.ic_venue_icon),
                        contentDescription = "Venue",
                        modifier = Modifier
                            .padding(logoPadding)
                            .height(MapHeight)
                            .wrapContentWidth()
                            .graphicsLayer { alpha = ((0.25f - progress) * 4).coerceIn(0f, 1f) },
                        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onPrimary)
                    )
                    Image(
                        painter = painterResource(id = R.drawable.ic_venue_icon),
                        contentDescription = null,
                        modifier = Modifier
                            .padding(logoPadding)
                            .height(costaRicaHeight)
                            .wrapContentWidth(),
                        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onPrimary)
                    )
                    Image(
                        painter = painterResource(id = R.drawable.ic_venue_icon),
                        contentDescription = null,
                        modifier = Modifier
                            .padding(logoPadding)
                            .height(costaRicaHeight)
                            .wrapContentWidth(),
                        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onPrimary)
                    )
                    Image(
                        painter = painterResource(id = R.drawable.ic_venue_icon),
                        contentDescription = null,
                        modifier = Modifier
                            .padding(logoPadding)
                            .height(wildlifeHeight)
                            .wrapContentWidth(),
                        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onPrimary)
                    )
                    //#endregion
                    //#region Buttons
                    CenterAlignedTopAppBar(
                        title = { },
                        navigationIcon = {
                            IconButton(onClick = {
                                onBack?.invoke()
                            }) {
                                Icon(
                                    imageVector = NiaIcons.ArrowBack,
                                    contentDescription = "Back",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        },
                        actions = {
                            Row {
                                Icon(
                                    imageVector = Icons.Outlined.StarOutline,
                                    modifier = Modifier
                                        .padding(
                                            start = 10.dp,
                                            end = 10.dp,
                                            top = 6.dp,
                                            bottom = 6.dp
                                        )
                                        .clickable {

                                        },
                                    contentDescription = ""
                                )

                                Icon(
                                    imageVector = NiaIcons.MoreVert,
                                    modifier = Modifier
                                        .padding(
                                            start = 10.dp,
                                            end = 10.dp,
                                            top = 6.dp,
                                            bottom = 6.dp
                                        )
                                        .clickable {

                                        },
                                    contentDescription = ""
                                )
                            }

                        },
                        modifier = modifier.testTag("niaTopAppBar"),
                    )
                    //#endregion
                }
            }
        }
    }
}

@Composable
private fun CollapsingToolbarLayout(
    progress: Float,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Layout(
        modifier = modifier,
        content = content
    ) { measurables, constraints ->
        check(measurables.size == 5) // [0]: Country Map | [1-3]: Logo Images | [4]: Buttons

        val placeables = measurables.map {
            it.measure(constraints)
        }
        layout(
            width = constraints.maxWidth,
            height = constraints.maxHeight
        ) {

            val expandedHorizontalGuideline = (constraints.maxHeight * 0.4f).roundToInt()
            val collapsedHorizontalGuideline = (constraints.maxHeight * 0.5f).roundToInt()

            val countryMap = placeables[0]
            val costa = placeables[1]
            val rica = placeables[2]
            val wildlife = placeables[3]
            val buttons = placeables[4]
            countryMap.placeRelative(
                x = 0,
                y = collapsedHorizontalGuideline - countryMap.height / 2,
            )
            costa.placeRelative(
                x = lerp(
                    start = countryMap.width,
                    stop = constraints.maxWidth / 2 - costa.width,
                    fraction = progress
                ),
                y = lerp(
                    start = collapsedHorizontalGuideline - costa.height / 2,
                    stop = expandedHorizontalGuideline - costa.height,
                    fraction = progress
                )
            )
            rica.placeRelative(
                x = lerp(
                    start = countryMap.width + costa.width,
                    stop = constraints.maxWidth / 2 - rica.width,
                    fraction = progress
                ),
                y = lerp(
                    start = collapsedHorizontalGuideline - rica.height / 2,
                    stop = expandedHorizontalGuideline,
                    fraction = progress
                )
            )
            wildlife.placeRelative(
                x = lerp(
                    start = countryMap.width + costa.width + rica.width,
                    stop = constraints.maxWidth / 2,
                    fraction = progress
                ),
                y = lerp(
                    start = collapsedHorizontalGuideline - wildlife.height / 2,
                    stop = expandedHorizontalGuideline + rica.height / 2,
                    fraction = progress
                )
            )
            buttons.placeRelative(
                x = constraints.maxWidth - buttons.width,
                y = lerp(
                    start = (constraints.maxHeight - buttons.height) / 2,
                    stop = 0,
                    fraction = progress
                )
            )
        }
    }
}