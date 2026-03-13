package designsystem.component

import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Surface
import androidx.compose.ui.tooling.preview.Preview
import designsystem.theme.FootballTheme

@Composable
fun ShimmerLoading(
    modifier: Modifier = Modifier, colors: List<Color> = listOf(
        Color.LightGray.copy(alpha = 0.4f),
        Color.LightGray.copy(alpha = 0.1f),
        Color.LightGray.copy(alpha = 0.4f)
    )
) {
    val transition = rememberInfiniteTransition()
    val translateX by transition.animateFloat(
        initialValue = 0f, targetValue = 1000f, animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500)
        )
    )
    LazyColumn {
        items(20) {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = colors, startX = translateX, endX = translateX + 500f
                        ), RoundedCornerShape(4.dp)
                    )
            )
            MinSpace()
        }
    }
}

@Composable
fun TableLoading(
    modifier: Modifier = Modifier, colors: List<Color> = listOf(
        Color.LightGray.copy(alpha = 0.4f),
        Color.LightGray.copy(alpha = 0.1f),
        Color.LightGray.copy(alpha = 0.4f)
    )
) {
    val transition = rememberInfiniteTransition()
    val translateX by transition.animateFloat(
        initialValue = 0f, targetValue = 1000f, animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500)
        )
    )
    LazyColumn {
        item {
            Column {
                MinSpace()

                Box(Modifier.fillMaxWidth()) {
                    Box(
                        modifier = modifier
                            .width(100.dp)
                            .height(30.dp)
                            .align(Alignment.TopStart)
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = colors, startX = translateX, endX = translateX + 500f
                                ), RoundedCornerShape(4.dp)
                            )
                    )
                    Box(
                        modifier = modifier
                            .width(70.dp)
                            .height(30.dp)
                            .align(Alignment.TopEnd)
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = colors, startX = translateX, endX = translateX + 500f
                                ), RoundedCornerShape(4.dp)
                            )
                    )
                }
                SmallSpace()
            }
        }
        items(1) {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .height(800.dp)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = colors, startX = translateX, endX = translateX + 500f
                        ), RoundedCornerShape(4.dp)
                    )
            )
            MinSpace()
        }
    }
}

@Composable
fun H2HLoading(
    modifier: Modifier = Modifier, colors: List<Color> = listOf(
        Color.LightGray.copy(alpha = 0.4f),
        Color.LightGray.copy(alpha = 0.1f),
        Color.LightGray.copy(alpha = 0.4f)
    )
) {
    val transition = rememberInfiniteTransition()
    val translateX by transition.animateFloat(
        initialValue = 0f, targetValue = 1000f, animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500)
        )
    )
    LazyColumn {
        item {
            Column {
                MinSpace()

                Box(Modifier.fillMaxWidth()) {
                    Box(
                        modifier = modifier
                            .width(100.dp)
                            .height(30.dp)
                            .align(Alignment.TopStart)
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = colors, startX = translateX, endX = translateX + 500f
                                ), RoundedCornerShape(4.dp)
                            )
                    )
                }
                SmallSpace()
            }
        }
        items(1) {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .height(800.dp)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = colors, startX = translateX, endX = translateX + 500f
                        ), RoundedCornerShape(4.dp)
                    )
            )
            MinSpace()
        }
    }
}

@Composable
fun PredictionLoading(
    modifier: Modifier = Modifier, colors: List<Color> = listOf(
        Color.LightGray.copy(alpha = 0.4f),
        Color.LightGray.copy(alpha = 0.1f),
        Color.LightGray.copy(alpha = 0.4f)
    )
) {
    val transition = rememberInfiniteTransition()
    val translateX by transition.animateFloat(
        initialValue = 0f, targetValue = 1000f, animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500)
        )
    )
    LazyColumn {
        items(3) {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = colors, startX = translateX, endX = translateX + 500f
                        ), RoundedCornerShape(4.dp)
                    )
            )
            MinSpace()
        }
    }
}

@Composable
fun TeamMatchesLoading(
    modifier: Modifier = Modifier, colors: List<Color> = listOf(
        Color.LightGray.copy(alpha = 0.4f),
        Color.LightGray.copy(alpha = 0.1f),
        Color.LightGray.copy(alpha = 0.4f)
    )
) {
    val transition = rememberInfiniteTransition()
    val translateX by transition.animateFloat(
        initialValue = 0f, targetValue = 1000f, animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500)
        )
    )
    Column {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = colors, startX = translateX, endX = translateX + 500f
                    ), RoundedCornerShape(4.dp)
                )
        )
        MinSpace()
    }
}

@Composable
fun SquadShimmerItem(
    modifier: Modifier, colors: List<Color>, translateX: Float
) {
    LazyColumn {
        item {
            Column {
                MinSpace()
                Box(Modifier.fillMaxWidth()) {
                    Box(
                        modifier = modifier
                            .width(40.dp)
                            .height(10.dp)
                            .align(Alignment.TopStart)
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = colors, startX = translateX, endX = translateX + 500f
                                ), RoundedCornerShape(4.dp)
                            )
                    )
                }
                SmallSpace()
            }
        }

        items(2) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = colors, startX = translateX, endX = translateX + 500f
                            ), RoundedCornerShape(4.dp)
                        )
                )
                Box(
                    modifier = modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = colors, startX = translateX, endX = translateX + 500f
                            ), RoundedCornerShape(4.dp)
                        )
                )

            }

            MinSpace()
        }
    }
}

@Composable
fun SquadLoading(
    modifier: Modifier = Modifier, colors: List<Color> = listOf(
        Color.LightGray.copy(alpha = 0.4f),
        Color.LightGray.copy(alpha = 0.1f),
        Color.LightGray.copy(alpha = 0.4f)
    )
) {
    val transition = rememberInfiniteTransition()
    val translateX by transition.animateFloat(
        initialValue = 0f, targetValue = 1000f, animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500)
        )
    )
    Column {

        SquadShimmerItem(modifier, colors, translateX)
        SquadShimmerItem(modifier, colors, translateX)
        SquadShimmerItem(modifier, colors, translateX)
        SquadShimmerItem(modifier, colors, translateX)

    }
}

@Composable
fun StatsLoading(
    modifier: Modifier = Modifier, colors: List<Color> = listOf(
        Color.LightGray.copy(alpha = 0.4f),
        Color.LightGray.copy(alpha = 0.1f),
        Color.LightGray.copy(alpha = 0.4f)
    )
) {
    val transition = rememberInfiniteTransition()
    val translateX by transition.animateFloat(
        initialValue = 0f, targetValue = 1000f, animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500)
        )
    )
    LazyColumn {

        items(5) {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = colors, startX = translateX, endX = translateX + 500f
                        ), RoundedCornerShape(4.dp)
                    )
            )
            MinSpace()
        }
    }
}

// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "ShimmerLoading (Light)", showBackground = true)
@Preview(name = "ShimmerLoading (Dark)", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@androidx.compose.runtime.Composable
fun ShimmerLoadingPreview() {
    FootballTheme {
        Surface {
            ShimmerLoading(
                modifier = androidx.compose.ui.Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            )
        }
    }
}

@Preview(name = "H2HLoading (Light)", showBackground = true)
@Preview(name = "H2HLoading (Dark)", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@androidx.compose.runtime.Composable
fun H2HLoadingComponentPreview() {
    FootballTheme {
        Surface {
            H2HLoading(
                modifier = androidx.compose.ui.Modifier.padding(5.dp)
            )
        }
    }
}