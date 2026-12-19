package com.example.tbankclone

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

private const val MIN_LIFE_RAD = 1f

@Composable
internal fun EventPosterArtwork(artKind: EventArtKind, modifier: Modifier = Modifier) {
    if (artKind == EventArtKind.DISCO_BALL) {
        Image(
            painter = painterResource(R.drawable.img_event_disco),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
        return
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        when (artKind) {
            EventArtKind.THEATER_STAGE -> {
                drawRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFF6B142C), Color(0xFF2B0814), Color(0xFF110408)))
                )
                val spotCenter = Offset(w * 0.50f, h * 0.56f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x99FDE68A), Color(0x33F59E0B), Color.Transparent),
                        center = spotCenter,
                        radius = (w * 0.55f).coerceAtLeast(MIN_LIFE_RAD)
                    ),
                    radius = w * 0.55f,
                    center = spotCenter
                )
                for (i in 0..3) {
                    val leftX = i * w * 0.08f
                    drawRect(
                        brush = Brush.horizontalGradient(listOf(Color(0xFF9F1239), Color(0xFF4C0519))),
                        topLeft = Offset(leftX, 0f),
                        size = Size(w * 0.09f, h * 0.78f)
                    )
                    val rightX = w - (i + 1) * w * 0.08f
                    drawRect(
                        brush = Brush.horizontalGradient(listOf(Color(0xFF4C0519), Color(0xFF9F1239))),
                        topLeft = Offset(rightX, 0f),
                        size = Size(w * 0.09f, h * 0.78f)
                    )
                }
            }
            EventArtKind.STANDUP_MIC -> {
                drawRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFF1E1B4B), Color(0xFF0F172A)))
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x66EC4899), Color(0x333B82F6), Color.Transparent),
                        center = Offset(w * 0.50f, h * 0.40f),
                        radius = (w * 0.52f).coerceAtLeast(MIN_LIFE_RAD)
                    ),
                    radius = w * 0.52f,
                    center = Offset(w * 0.50f, h * 0.40f)
                )
                drawLine(
                    color = Color(0xFF94A3B8),
                    start = Offset(w * 0.50f, h * 0.50f),
                    end = Offset(w * 0.50f, h * 0.88f),
                    strokeWidth = 6.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(Color(0xFFF8FAFC), Color(0xFF94A3B8), Color(0xFF475569))),
                    topLeft = Offset(w * 0.38f, h * 0.24f),
                    size = Size(w * 0.24f, h * 0.28f),
                    cornerRadius = CornerRadius(24.dp.toPx())
                )
                for (row in 0..4) {
                    val y = h * (0.29f + row * 0.04f)
                    drawLine(
                        color = Color(0xFF1E293B).copy(alpha = 0.65f),
                        start = Offset(w * 0.41f, y),
                        end = Offset(w * 0.59f, y),
                        strokeWidth = 1.8.dp.toPx()
                    )
                }
            }
            EventArtKind.DISCO_BALL -> Unit
        }
    }
}

@Composable
internal fun HealthItemArtwork(kind: Int, modifier: Modifier = Modifier) {
    val (resId, artSize) = when (kind) {
        0 -> Pair(R.drawable.img_health_blood, Pair(118.dp, 108.dp))
        1 -> Pair(R.drawable.img_health_vitamins, Pair(80.dp, 76.dp))
        else -> Pair(R.drawable.img_health_mask, Pair(78.dp, 72.dp))
    }
    Image(
        painter = painterResource(resId),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = modifier.size(width = artSize.first, height = artSize.second)
    )
}

@Composable
internal fun TravelSkylineArtwork(artKind: TravelArtKind, modifier: Modifier = Modifier) {
    if (artKind == TravelArtKind.MOSCOW) {
        Image(
            painter = painterResource(R.drawable.img_travel_moscow),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
        return
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        when (artKind) {
            TravelArtKind.SPB -> {
                drawRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFF1E4E8C), Color(0xFF3B82C4), Color(0xFFF6BD60)))
                )
                drawRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFF2B5876), Color(0xFF1B263B))),
                    topLeft = Offset(0f, h * 0.72f),
                    size = Size(w, h * 0.28f)
                )
                val cathedral = Path().apply {
                    moveTo(w * 0.32f, h * 0.72f)
                    lineTo(w * 0.32f, h * 0.44f)
                    lineTo(w * 0.42f, h * 0.38f)
                    lineTo(w * 0.50f, h * 0.14f)
                    lineTo(w * 0.58f, h * 0.38f)
                    lineTo(w * 0.68f, h * 0.44f)
                    lineTo(w * 0.68f, h * 0.72f)
                    close()
                }
                drawPath(cathedral, Color(0xFF8C5A3C))
                drawGlossySphere(
                    center = Offset(w * 0.50f, h * 0.34f),
                    radius = 16.dp.toPx(),
                    highlightColor = Color(0xFFFFF59D),
                    midColor = Color(0xFFF59E0B),
                    shadowColor = Color(0xFFB45309)
                )
                for (i in 0..4) {
                    val y = h * (0.76f + i * 0.045f)
                    drawLine(
                        color = Color(0xFFFFE082).copy(alpha = 0.45f),
                        start = Offset(w * 0.36f, y),
                        end = Offset(w * 0.64f, y),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
            TravelArtKind.KAZAN -> {
                drawRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFF0E7490), Color(0xFF38BDF8), Color(0xFFE0F2FE)))
                )
                drawRect(
                    color = Color(0xFFF1F5F9),
                    topLeft = Offset(w * 0.18f, h * 0.50f),
                    size = Size(w * 0.64f, h * 0.30f)
                )
                val domeCenter = Offset(w * 0.50f, h * 0.48f)
                drawCircle(Color(0xFF0284C7), radius = 22.dp.toPx(), center = domeCenter)
                listOf(0.22f, 0.78f).forEach { mx ->
                    drawRect(Color.White, Offset(w * mx - 6.dp.toPx(), h * 0.24f), Size(12.dp.toPx(), h * 0.48f))
                    val tip = Path().apply {
                        moveTo(w * mx - 7.dp.toPx(), h * 0.24f)
                        lineTo(w * mx, h * 0.14f)
                        lineTo(w * mx + 7.dp.toPx(), h * 0.24f)
                        close()
                    }
                    drawPath(tip, Color(0xFF0284C7))
                }
                drawRect(Color(0xFF0F4C5C), Offset(0f, h * 0.78f), Size(w, h * 0.22f))
            }
            TravelArtKind.MOSCOW -> Unit
        }
    }
}

@Composable
internal fun AirplaneTileArtwork(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.img_travel_plane),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = modifier.size(width = 124.dp, height = 68.dp)
    )
}

@Composable
internal fun HotelBedTileArtwork(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.img_travel_bed),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = modifier.size(width = 96.dp, height = 78.dp)
    )
}

@Composable
internal fun GameTileArtwork(artKind: GameArtKind, modifier: Modifier = Modifier) {
    val drawableId = when (artKind) {
        GameArtKind.CONSOLE -> R.drawable.img_game_quizzy
        GameArtKind.FIVE_LETTERS -> R.drawable.img_game_five_letters
        GameArtKind.QUIZ_STAR -> null
    }
    if (drawableId != null) {
        Image(
            painter = painterResource(drawableId),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = modifier.fillMaxSize()
        )
        return
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawSoftGroundShadow(Offset(w * 0.50f, h * 0.82f), w * 0.30f, 8.dp.toPx(), 0.18f)
        drawGlossySphere(
            center = Offset(w * 0.50f, h * 0.48f),
            radius = 30.dp.toPx(),
            highlightColor = Color(0xFFC4B5FD),
            midColor = Color(0xFF7C3AED),
            shadowColor = Color(0xFF4C1D95)
        )
        drawFourPointStar(
            center = Offset(w * 0.50f, h * 0.48f),
            outerRadius = 17.dp.toPx(),
            innerRadius = 6.dp.toPx(),
            color = Color(0xFFFFEE58)
        )
    }
}
