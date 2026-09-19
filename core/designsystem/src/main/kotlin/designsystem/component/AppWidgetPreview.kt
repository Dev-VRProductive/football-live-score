package designsystem.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.football.common.R
import com.football.common.extensions.getLocalizedFixtureStatus
import com.football.common.extensions.toStringOrEmpty
import com.football.model.FixtureDetail
import timber.log.Timber

@Composable
fun MatchWidgetContentPreview(
    data: FixtureDetail.Response,
) {
    val logoSize = 15.dp

    Timber.d("MatchWidgetContent composing")
    val context = LocalContext.current

    val parentModifier = Modifier
        .height(150.dp)
        .width(250.dp)
    Box(
        modifier = parentModifier.clip(RoundedCornerShape(4.dp))
    ) {
        // Background Images
        Image(
            painter = painterResource(R.drawable.app_widget_bg),
            modifier = parentModifier.align(Alignment.Center),
            contentDescription = "Top Goal Keeper Area",
            contentScale = ContentScale.Fit
        )
        Column(
            modifier = parentModifier,
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // League Name
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                AsyncImage(
                    model = data.league?.logo,
                    contentDescription = data.league?.name.toStringOrEmpty() + " Logo",
                    modifier = Modifier.size(logoSize)
                )
                MinSpace()
                Text(
                    text = data.league?.name.toStringOrEmpty().plus("-")
                        .plus(data.league?.round.toStringOrEmpty()),
                    style = TextStyle(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = Color.White
                    ),
                    modifier = Modifier.wrapContentWidth()
                )

            }
            Spacer(modifier = Modifier.height(2.dp))

            // Teams Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                data.teams?.apply {
                    Timber.e("Home Team Logo: ${home?.logo}")

                    // Home Team
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AsyncImage(
                            model = home?.logo,
                            contentDescription = home?.name.toStringOrEmpty() + " Logo",
                            modifier = Modifier.size(logoSize)
                        )
                        Text(
                            maxLines = 2,
                            text = home?.name.toStringOrEmpty(),
                            style = TextStyle(
                                textAlign = TextAlign.Center,
                                color = Color.White,
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.sp
                            )
                        )
                    }
                    // Separator (vs)
                    Text(
                        text = "${data.goals?.home.toStringOrEmpty()}  -  ${data.goals?.away.toStringOrEmpty()}",
                        modifier = Modifier.weight(1f),
                        style = TextStyle(
                            fontSize = 14.sp, // Slightly larger for emphasis
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            color = Color.White,
                        )
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Timber.e("away Team Logo: ${away?.logo}")
                        AsyncImage(
                            model = away?.logo,
                            contentDescription = away?.name.toStringOrEmpty() + " Logo",
                            modifier = Modifier.size(logoSize)
                        )

                        Text(
                            maxLines = 2,
                            text = away?.name.toStringOrEmpty(),
                            style = TextStyle(
                                textAlign = TextAlign.Center,
                                color = Color.White,
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.sp
                            )
                        )
                    }
                    // Away Team
                }
            }
            // Score


            Spacer(modifier = Modifier.height(2.dp))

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
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    color = Color.Yellow
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }


    }
}

@Composable
fun MatchMiniWidgetContentPreview(
    data: FixtureDetail.Response,
) {
    val textColor = Color.White
    val yellowColor = Color.Yellow
    val logoSize = 20.dp
    val parentModifier = Modifier
        .height(70.dp)
        .width(120.dp)
    Timber.d("MatchWidgetContent composing")
    val context = LocalContext.current
    Box(
        modifier = parentModifier

    ) {
        // Background Images

        Column(
            modifier = parentModifier
                .clip(RoundedCornerShape(4.dp))
                .background(greenColor),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // League Name
            Spacer(modifier = Modifier.size(2.dp))
            Text(
                text = data.league?.name.toStringOrEmpty(),
                maxLines = 1,
                style = TextStyle(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = textColor
                ),
                modifier = Modifier.wrapContentWidth()
            )
            Spacer(modifier = Modifier.size(2.dp))
            // Teams Row
            Row(
                modifier = parentModifier,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                data.teams?.apply {
                    Timber.e("Home Team Logo: ${home?.logo}")

                    // Home Team
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        AsyncImage(
                            model = home?.logo,
                            contentDescription = home?.name.toStringOrEmpty() + " Logo",
                            modifier = Modifier.size(logoSize)
                        )
                        Text(
                            maxLines = 2,
                            text = home?.name.toStringOrEmpty(),
                            style = TextStyle(
                                textAlign = TextAlign.Center,
                                color = textColor,
                                fontWeight = FontWeight.Medium,
                                fontSize = 10.sp
                            )
                        )
                    }
                    // Separator (vs)
                    Text(
                        text = "${data.goals?.home.toStringOrEmpty()}-${data.goals?.away.toStringOrEmpty()}",
                        modifier = Modifier.weight(1f),
                        style = TextStyle(
                            fontSize = 14.sp, // Slightly larger for emphasis
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            color = textColor,
                        )
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Timber.e("away Team Logo: ${away?.logo}")

                        AsyncImage(
                            model = away?.logo,
                            contentDescription = away?.name.toStringOrEmpty() + " Logo",
                            modifier = Modifier.size(logoSize)
                        )

                        Text(
                            maxLines = 2,
                            text = away?.name.toStringOrEmpty(),
                            style = TextStyle(
                                textAlign = TextAlign.Center,
                                color = textColor,
                                fontWeight = FontWeight.Medium,
                                fontSize = 10.sp
                            )
                        )
                    }
                    // Away Team
                }
            }
            // Score


            Spacer(modifier = Modifier.height(4.dp))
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
                modifier = Modifier.fillMaxWidth()
            )
        }


    }
}