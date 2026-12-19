package com.example.tbankclone

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

private const val HERO_ASPECT_RATIO = 1.77f

@Composable
internal fun PrizogradHeroArtwork(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.img_city_prizograd_hero),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(HERO_ASPECT_RATIO)
    )
}

@Composable
internal fun FuelNozzleArtwork(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.img_city_fuel),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = modifier.size(width = 136.dp, height = 144.dp)
    )
}

@Composable
internal fun GroceryBasketArtwork(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.img_city_supermarkets),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = modifier.size(width = 92.dp, height = 66.dp)
    )
}

@Composable
internal fun ShoppingBagArtwork(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.img_city_shopping),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = modifier.size(width = 84.dp, height = 74.dp)
    )
}

@Composable
internal fun CityShortcutArtwork(kind: CityShortcutKind, modifier: Modifier = Modifier) {
    val drawableId = when (kind) {
        CityShortcutKind.TRAVEL -> R.drawable.ic_shortcut_travel
        CityShortcutKind.AFISHA -> R.drawable.ic_shortcut_afisha
        CityShortcutKind.HOTELS -> R.drawable.ic_shortcut_hotels
        CityShortcutKind.PRIZOGRAD -> R.drawable.ic_shortcut_prizograd
        CityShortcutKind.CINEMA, CityShortcutKind.PHARMACY -> null
    }
    if (drawableId != null) {
        Image(
            painter = painterResource(drawableId),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = modifier.size(40.dp)
        )
        return
    }

    Canvas(modifier = modifier.size(38.dp)) {
        val w = size.width
        val h = size.height
        when (kind) {
            CityShortcutKind.CINEMA -> {
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(Color(0xFF60A5FA), Color(0xFF2563EB))),
                    topLeft = Offset(w * 0.14f, h * 0.26f),
                    size = Size(w * 0.72f, h * 0.58f),
                    cornerRadius = CornerRadius(8.dp.toPx())
                )
                drawRect(
                    color = Color(0xFF1E3A8A),
                    topLeft = Offset(w * 0.14f, h * 0.26f),
                    size = Size(w * 0.72f, h * 0.16f)
                )
                val playTri = Path().apply {
                    moveTo(w * 0.42f, h * 0.50f)
                    lineTo(w * 0.64f, h * 0.62f)
                    lineTo(w * 0.42f, h * 0.74f)
                    close()
                }
                drawPath(playTri, Color.White)
            }
            CityShortcutKind.PHARMACY -> {
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(Color(0xFF34D399), Color(0xFF059669))),
                    topLeft = Offset(w * 0.14f, h * 0.14f),
                    size = Size(w * 0.72f, h * 0.72f),
                    cornerRadius = CornerRadius(12.dp.toPx())
                )
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(w * 0.42f, h * 0.28f),
                    size = Size(w * 0.16f, h * 0.44f),
                    cornerRadius = CornerRadius(3.dp.toPx())
                )
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(w * 0.28f, h * 0.42f),
                    size = Size(w * 0.44f, h * 0.16f),
                    cornerRadius = CornerRadius(3.dp.toPx())
                )
            }
            else -> Unit
        }
    }
}

@Composable
internal fun DolyamiStepsArtwork(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.img_city_dolyami),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = modifier.size(width = 128.dp, height = 88.dp)
    )
}

@Composable
internal fun PrizogradBanknotesArtwork(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.img_city_prizograd_10m),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .fillMaxWidth()
            .height(196.dp)
    )
}

@Composable
internal fun FlagshipSmartphoneArtwork(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.img_prizograd_phone),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(56.dp)
            .clip(RoundedCornerShape(13.dp))
    )
}
