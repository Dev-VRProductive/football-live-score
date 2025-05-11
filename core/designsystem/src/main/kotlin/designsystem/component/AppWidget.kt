package designsystem.component

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceComposable
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.Action
import androidx.glance.action.clickable
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.layout.wrapContentWidth
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.football.common.R
import com.football.common.extensions.getLocalizedFixtureStatus
import com.football.common.extensions.toStringOrEmpty
import com.football.model.FixtureDetail
import timber.log.Timber

val greenColor = Color(0xFF1DB954)

@Composable
@GlanceComposable
fun MatchWidgetContent(
    data: FixtureDetail.Response,
    action: Action,
    context: Context
) {
    val textColor = ColorProvider(Color.White)
    val yellowColor = ColorProvider(Color.Yellow)
    val logoSize = 45.dp

    Box(
        modifier = GlanceModifier.fillMaxSize().clickable(action)

    ) {
        // Background Images
        Box(contentAlignment = Alignment.Center, modifier = GlanceModifier.fillMaxSize()) {
            Image(
                provider = ImageProvider(R.drawable.app_widget_bg),
                contentDescription = "Top Goal Keeper Area",
                contentScale = ContentScale.FillBounds
            )
        }
        Column(
            modifier = GlanceModifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // League Name
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LoadLogoImage(
                    logoUrl = data.league?.logo,
                    contentDescription = data.league?.name.toStringOrEmpty() + " Logo",
                    modifier = GlanceModifier.size(logoSize)
                )

                Text(
                    text = data.league?.name.toStringOrEmpty().plus("-")
                        .plus(data.league?.round.toStringOrEmpty()),
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = textColor
                    ),
                    maxLines = 1,
                    modifier = GlanceModifier.wrapContentWidth().padding(start = 4.dp)
                )

            }
            Spacer(modifier = GlanceModifier.height(4.dp))

            // Teams Row
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                data.teams?.apply {
                    Timber.e("Home Team Logo: ${home?.logo}")

                    // Home Team
                    Column(
                        modifier = GlanceModifier.defaultWeight(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        LoadLogoImage(
                            logoUrl = home?.logo,
                            contentDescription = home?.name.toStringOrEmpty() + " Logo",
                            modifier = GlanceModifier.size(logoSize)
                        )
                        Text(
                            text = home?.name.toStringOrEmpty(),
                            maxLines = 2,
                            style = TextStyle(
                                textAlign = TextAlign.Center,
                                color = textColor,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp
                            )
                        )
                    }
                    // Separator (vs)
                    Text(
                        text = "${data.goals?.home.toStringOrEmpty()}  -  ${data.goals?.away.toStringOrEmpty()}",
                        modifier = GlanceModifier.defaultWeight(),
                        style = TextStyle(
                            fontSize = 28.sp, // Slightly larger for emphasis
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            color = textColor,
                        )
                    )

                    Column(
                        modifier = GlanceModifier.defaultWeight(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Timber.e("away Team Logo: ${away?.logo}")

                        LoadLogoImage(
                            logoUrl = away?.logo,
                            contentDescription = away?.name.toStringOrEmpty() + " Logo",
                            modifier = GlanceModifier.size(logoSize)
                        )

                        Text(
                            text = away?.name.toStringOrEmpty(),
                            maxLines = 2,
                            style = TextStyle(
                                textAlign = TextAlign.Center,
                                color = textColor,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp
                            )
                        )
                    }
                    // Away Team
                }
            }
            // Score

            // Status
            Text(
                text = data.fixture?.status?.elapsed?.let {
                    "$it' - ${
                        context.getLocalizedFixtureStatus(
                            data.fixture?.status?.short.toStringOrEmpty()
                        )
                    }"
                } ?: "",
                style = TextStyle(
                    fontSize = 20.sp,
                    textAlign = TextAlign.Center,
                    color = yellowColor
                ),
                modifier = GlanceModifier.fillMaxWidth()
            )
            Spacer(modifier = GlanceModifier.height(4.dp))
            val moreInfo= context.getString(R.string.tap_for_more_information)
            Text(
                text = moreInfo,
                style = TextStyle(
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    color = textColor
                ),
                modifier = GlanceModifier.fillMaxWidth()
            )
        }


    }
}


@Composable
@GlanceComposable
fun MatchMiniWidgetContent(
    data: FixtureDetail.Response,
    action: Action,
    context: Context
) {
    val textColor = ColorProvider(Color.White)
    val yellowColor = ColorProvider(Color.Yellow)
    val logoSize = 25.dp

    Box(
        modifier = GlanceModifier.fillMaxSize().clickable(
            onClick = action
        )

    ) {
        // Background Images

        Column(
            modifier = GlanceModifier.fillMaxSize().background(greenColor).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // League Name
            Text(
                text = data.league?.name.toStringOrEmpty(),
                maxLines = 1,
                style = TextStyle(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = textColor
                ),
                modifier = GlanceModifier.wrapContentWidth()
            )
            Spacer(modifier = GlanceModifier.size(5.dp))
            // Teams Row
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                data.teams?.apply {
                    Timber.e("Home Team Logo: ${home?.logo}")

                    // Home Team
                    Column(
                        modifier = GlanceModifier.defaultWeight(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        LoadLogoImage(
                            logoUrl = home?.logo,
                            contentDescription = home?.name.toStringOrEmpty() + " Logo",
                            modifier = GlanceModifier.size(logoSize)
                        )
                        Text(
                            text = home?.name.toStringOrEmpty(),
                            maxLines = 2,
                            style = TextStyle(
                                textAlign = TextAlign.Center,
                                color = textColor,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp
                            )
                        )
                    }
                    // Separator (vs)
                    Text(
                        text = "${data.goals?.home.toStringOrEmpty()}  -  ${data.goals?.away.toStringOrEmpty()}",
                        modifier = GlanceModifier.defaultWeight(),
                        style = TextStyle(
                            fontSize = 16.sp, // Slightly larger for emphasis
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            color = textColor,
                        )
                    )

                    Column(
                        modifier = GlanceModifier.defaultWeight(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Timber.e("away Team Logo: ${away?.logo}")

                        LoadLogoImage(
                            logoUrl = away?.logo,
                            contentDescription = away?.name.toStringOrEmpty() + " Logo",
                            modifier = GlanceModifier.size(logoSize)
                        )

                        Text(
                            maxLines = 2,
                            text = away?.name.toStringOrEmpty(),
                            style = TextStyle(
                                textAlign = TextAlign.Center,
                                color = textColor,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp
                            )
                        )
                    }
                    // Away Team
                }
            }
            // Score
        }


    }
}

@Composable
@GlanceComposable
fun LoadLogoImage(
    logoUrl: String?,
    contentDescription: String,
    modifier: GlanceModifier
) {
    val context = androidx.glance.LocalContext.current
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(logoUrl) {
        if (!logoUrl.isNullOrEmpty()) {
            Timber.e("LoadLogoImage: $logoUrl")
            bitmap = loadBitmapFromUrl(logoUrl, context)
        } else {
            Timber.e("LoadLogoImage: not valid")
            bitmap = null
        }
    }

    if (bitmap != null) {
        Image(
            provider = ImageProvider(bitmap!!),
            contentDescription = contentDescription,
            modifier = modifier
        )
    } else {
        Image(
            provider = ImageProvider(R.drawable.ic_league_default),
            contentDescription = contentDescription,
            modifier = modifier
        )
    }
}