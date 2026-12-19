package com.example.tbankclone

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private const val MIN_RAD = 1f

@Composable
internal fun ShoppingDealArtwork(
    artKind: ShoppingArtKind,
    modifier: Modifier = Modifier
) {
    if (artKind == ShoppingArtKind.CHRISTMAS_TREE) {
        Image(
            painter = painterResource(R.drawable.img_deal_tree),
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
            ShoppingArtKind.MINI_LED_TV -> {
                drawRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFFF6F7F9), Color(0xFFE2E8F0)))
                )
                drawSoftGroundShadow(Offset(w * 0.50f, h * 0.82f), w * 0.38f, 10.dp.toPx(), 0.25f)

                val tvL = w * 0.08f
                val tvT = h * 0.22f
                val tvW = w * 0.84f
                val tvH = h * 0.52f
                drawRect(
                    color = Color(0xFF1F2937),
                    topLeft = Offset(w * 0.45f, tvT + tvH),
                    size = Size(w * 0.10f, h * 0.08f)
                )
                drawRoundRect(
                    color = Color(0xFF111827),
                    topLeft = Offset(w * 0.28f, tvT + tvH + h * 0.06f),
                    size = Size(w * 0.44f, 5.dp.toPx()),
                    cornerRadius = CornerRadius(3.dp.toPx())
                )
                drawRoundRect(
                    color = Color(0xFF0F172A),
                    topLeft = Offset(tvL, tvT),
                    size = Size(tvW, tvH),
                    cornerRadius = CornerRadius(6.dp.toPx())
                )
                val pad = 4.dp.toPx()
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF0B1026), Color(0xFF1D4ED8), Color(0xFF06B6D4)),
                        start = Offset(tvL + pad, tvT + pad),
                        end = Offset(tvL + tvW - pad, tvT + tvH - pad)
                    ),
                    topLeft = Offset(tvL + pad, tvT + pad),
                    size = Size(tvW - pad * 2, tvH - pad * 2)
                )
                val center = Offset(tvL + tvW * 0.58f, tvT + tvH * 0.52f)
                val petalColors = listOf(Color(0xFF38BDF8), Color(0xFFFACC15), Color(0xFFA855F7), Color(0xFF22D3EE))
                for (i in 0 until 8) {
                    rotate(degrees = i * 45f, pivot = center) {
                        drawOval(
                            color = petalColors[i % petalColors.size].copy(alpha = 0.82f),
                            topLeft = Offset(center.x - 10.dp.toPx(), center.y - 34.dp.toPx()),
                            size = Size(20.dp.toPx(), 34.dp.toPx())
                        )
                    }
                }
                drawCircle(Color(0xFFFFF176), radius = 8.dp.toPx(), center = center)
                val glare = Path().apply {
                    moveTo(tvL + pad, tvT + pad)
                    lineTo(tvL + tvW * 0.45f, tvT + pad)
                    lineTo(tvL + tvW * 0.20f, tvT + tvH - pad)
                    lineTo(tvL + pad, tvT + tvH - pad)
                    close()
                }
                drawPath(glare, Color.White.copy(alpha = 0.14f))
            }
            ShoppingArtKind.HEADPHONES -> {
                drawRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFF2B2F42), Color(0xFF141622)))
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x55A78BFA), Color.Transparent),
                        center = Offset(w * 0.50f, h * 0.46f),
                        radius = (w * 0.52f).coerceAtLeast(MIN_RAD)
                    ),
                    radius = w * 0.52f,
                    center = Offset(w * 0.50f, h * 0.46f)
                )
                drawArc(
                    brush = Brush.linearGradient(listOf(Color(0xFFE2E8F0), Color(0xFF64748B))),
                    startAngle = 185f,
                    sweepAngle = 170f,
                    useCenter = false,
                    topLeft = Offset(w * 0.20f, h * 0.16f),
                    size = Size(w * 0.60f, h * 0.52f),
                    style = Stroke(width = 11.dp.toPx(), cap = StrokeCap.Round)
                )
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(Color(0xFF6366F1), Color(0xFF312E81))),
                    topLeft = Offset(w * 0.14f, h * 0.42f),
                    size = Size(w * 0.22f, h * 0.34f),
                    cornerRadius = CornerRadius(14.dp.toPx())
                )
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(Color(0xFF6366F1), Color(0xFF312E81))),
                    topLeft = Offset(w * 0.64f, h * 0.42f),
                    size = Size(w * 0.22f, h * 0.34f),
                    cornerRadius = CornerRadius(14.dp.toPx())
                )
                drawRoundRect(
                    color = Color(0xFF0F172A),
                    topLeft = Offset(w * 0.28f, h * 0.45f),
                    size = Size(w * 0.09f, h * 0.28f),
                    cornerRadius = CornerRadius(6.dp.toPx())
                )
                drawRoundRect(
                    color = Color(0xFF0F172A),
                    topLeft = Offset(w * 0.63f, h * 0.45f),
                    size = Size(w * 0.09f, h * 0.28f),
                    cornerRadius = CornerRadius(6.dp.toPx())
                )
            }
            ShoppingArtKind.CHRISTMAS_TREE -> Unit
        }
    }
}

@Composable
internal fun SupermarketPromoPlateArtwork(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.img_city_perekrestok_food),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .fillMaxHeight()
            .width(168.dp)
    )
}

@Composable
internal fun GroceryProductArtwork(
    artKind: GroceryArtKind,
    modifier: Modifier = Modifier
) {
    val resId = when (artKind) {
        GroceryArtKind.SAUSAGE -> R.drawable.img_grocery_sausage
        GroceryArtKind.EGGS -> R.drawable.img_grocery_eggs
        GroceryArtKind.CHEESE -> null
    }
    if (resId != null) {
        Image(
            painter = painterResource(resId),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = modifier.fillMaxSize()
        )
        return
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawSoftGroundShadow(Offset(w * 0.52f, h * 0.76f), w * 0.34f, 10.dp.toPx(), 0.22f)
        val cheeseFront = Path().apply {
            moveTo(w * 0.16f, h * 0.68f)
            lineTo(w * 0.84f, h * 0.68f)
            lineTo(w * 0.84f, h * 0.42f)
            lineTo(w * 0.16f, h * 0.52f)
            close()
        }
        val cheeseTop = Path().apply {
            moveTo(w * 0.16f, h * 0.52f)
            lineTo(w * 0.56f, h * 0.28f)
            lineTo(w * 0.84f, h * 0.42f)
            close()
        }
        drawPath(
            path = cheeseTop,
            brush = Brush.linearGradient(listOf(Color(0xFFFFF176), Color(0xFFFACC15)))
        )
        drawPath(
            path = cheeseFront,
            brush = Brush.linearGradient(listOf(Color(0xFFF59E0B), Color(0xFFD97706)))
        )
        drawCircle(Color(0xFFB45309), radius = 6.dp.toPx(), center = Offset(w * 0.42f, h * 0.58f))
        drawCircle(Color(0xFFB45309), radius = 4.5.dp.toPx(), center = Offset(w * 0.64f, h * 0.54f))
        drawCircle(Color(0xFFB45309), radius = 3.5.dp.toPx(), center = Offset(w * 0.52f, h * 0.42f))
    }
}

@Composable
internal fun StoreLogoCircle(store: CitySupermarketStore) {
    Box(
        modifier = Modifier
            .size(76.dp)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(store.bgColor.copy(alpha = 0.92f), store.bgColor)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        when (store.logoKind) {
            StoreLogoKind.FIVE_STORE -> {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .padding(4.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFD92323)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "5",
                        color = Color.White,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
            StoreLogoKind.CLOVER_STORE -> {
                Canvas(modifier = Modifier.size(44.dp)) {
                    val r = 9.5.dp.toPx()
                    val c = Offset(size.width / 2f, size.height / 2f)
                    val offset = 9.5.dp.toPx()
                    drawCircle(Color.White, r, Offset(c.x, c.y - offset))
                    drawCircle(Color.White, r, Offset(c.x, c.y + offset))
                    drawCircle(Color.White, r, Offset(c.x - offset, c.y))
                    drawCircle(Color.White, r, Offset(c.x + offset, c.y))
                }
            }
            StoreLogoKind.RING_STORE -> {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .padding(11.dp)
                        .clip(CircleShape)
                        .background(store.bgColor)
                )
            }
            StoreLogoKind.BASKET_STORE -> {
                Canvas(modifier = Modifier.size(40.dp)) {
                    drawCircle(Color.White.copy(alpha = 0.22f), radius = size.minDimension * 0.48f)
                    val leaf = Path().apply {
                        moveTo(size.width * 0.24f, size.height * 0.68f)
                        quadraticTo(size.width * 0.28f, size.height * 0.22f, size.width * 0.78f, size.height * 0.26f)
                        quadraticTo(size.width * 0.72f, size.height * 0.74f, size.width * 0.24f, size.height * 0.68f)
                        close()
                    }
                    drawPath(leaf, Color.White)
                }
            }
        }
    }
}
