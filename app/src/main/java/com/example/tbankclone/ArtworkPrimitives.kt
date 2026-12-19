package com.example.tbankclone

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val DEGREES_TO_RAD = PI / 180.0
private const val MIN_GRADIENT_RADIUS = 1f

internal fun DrawScope.drawSoftGroundShadow(
    center: Offset,
    radiusX: Float,
    radiusY: Float,
    alpha: Float = 0.34f
) {
    val safeRadius = radiusX.coerceAtLeast(MIN_GRADIENT_RADIUS)
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color.Black.copy(alpha = alpha), Color.Transparent),
            center = center,
            radius = safeRadius
        ),
        topLeft = Offset(center.x - radiusX, center.y - radiusY),
        size = Size(radiusX * 2f, radiusY * 2f)
    )
}

internal fun DrawScope.drawGlossySphere(
    center: Offset,
    radius: Float,
    highlightColor: Color,
    midColor: Color,
    shadowColor: Color
) {
    val safeRadius = radius.coerceAtLeast(MIN_GRADIENT_RADIUS)
    val lightCenter = Offset(center.x - safeRadius * 0.32f, center.y - safeRadius * 0.32f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(highlightColor, midColor, shadowColor),
            center = lightCenter,
            radius = (safeRadius * 1.45f).coerceAtLeast(MIN_GRADIENT_RADIUS)
        ),
        radius = safeRadius,
        center = center
    )
    drawOval(
        color = Color.White.copy(alpha = 0.55f),
        topLeft = Offset(center.x - safeRadius * 0.48f, center.y - safeRadius * 0.58f),
        size = Size(safeRadius * 0.42f, safeRadius * 0.24f)
    )
}

internal fun DrawScope.drawFourPointStar(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    color: Color
) {
    val path = Path().apply {
        for (i in 0 until 8) {
            val r = if (i % 2 == 0) outerRadius else innerRadius
            val angle = (i * 45.0 - 90.0) * DEGREES_TO_RAD
            val x = center.x + (r * cos(angle)).toFloat()
            val y = center.y + (r * sin(angle)).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
    drawPath(path = path, color = color)
}

@Composable
internal fun CashbackLimePill(
    text: String,
    modifier: Modifier = Modifier,
    showDotIcon: Boolean = true
) {
    val colors = TBankTheme.colors
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(Color(0xFFB4F338), colors.limeBadge)
                )
            )
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (showDotIcon) {
            Box(
                modifier = Modifier
                    .size(13.dp)
                    .clip(CircleShape)
                    .background(colors.limeBadgeContent),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(colors.limeBadge)
                )
            }
        }
        Text(
            text = text,
            color = colors.limeBadgeContent,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
internal fun TBankBlackMiniCard(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.img_card_black),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(width = 58.dp, height = 38.dp)
            .clip(RoundedCornerShape(9.dp))
    )
}

@Composable
internal fun TBankBigCardBackdrop(
    isDark: Boolean,
    isFrozen: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val baseColors = when {
            isFrozen -> listOf(Color(0xFF5D6B7E), Color(0xFF394352), Color(0xFF232A35))
            isDark -> listOf(Color(0xFF3D3E43), Color(0xFF1D1E22), Color(0xFF0C0C0E))
            else -> listOf(Color(0xFFFFEA66), Color(0xFFFFD629), Color(0xFFF0B400))
        }
        drawRect(
            brush = Brush.linearGradient(
                colors = baseColors,
                start = Offset(0f, 0f),
                end = Offset(w, h)
            )
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = if (isDark) 0.16f else 0.34f), Color.Transparent),
                center = Offset(w * 0.22f, h * 0.16f),
                radius = (w * 0.62f).coerceAtLeast(MIN_GRADIENT_RADIUS)
            ),
            radius = w * 0.62f,
            center = Offset(w * 0.22f, h * 0.16f)
        )

        val rightPrism = Path().apply {
            moveTo(w * 0.56f, 0f)
            lineTo(w, 0f)
            lineTo(w, h)
            lineTo(w * 0.56f, h)
            lineTo(w * 0.76f, h * 0.50f)
            close()
        }
        drawPath(
            path = rightPrism,
            color = Color.Black.copy(alpha = if (isDark) 0.38f else 0.08f)
        )

        val prismCrease = Path().apply {
            moveTo(w * 0.54f, 0f)
            lineTo(w * 0.74f, h * 0.50f)
            lineTo(w * 0.54f, h)
            lineTo(w * 0.57f, h)
            lineTo(w * 0.77f, h * 0.50f)
            lineTo(w * 0.57f, 0f)
            close()
        }
        drawPath(
            path = prismCrease,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (isDark) 0.38f else 0.55f),
                    Color.White.copy(alpha = 0.08f),
                    Color.White.copy(alpha = if (isDark) 0.30f else 0.45f)
                )
            )
        )

        if (isFrozen) {
            for (i in 0..4) {
                val cx = w * (0.15f + i * 0.18f)
                val cy = h * (0.20f + (i % 2) * 0.42f)
                drawFourPointStar(
                    center = Offset(cx, cy),
                    outerRadius = 8.dp.toPx(),
                    innerRadius = 2.dp.toPx(),
                    color = Color(0xFFB3E5FC).copy(alpha = 0.38f)
                )
            }
        }

        drawRoundRect(
            color = Color.White.copy(alpha = if (isDark) 0.16f else 0.35f),
            cornerRadius = CornerRadius(22.dp.toPx()),
            style = Stroke(width = 1.dp.toPx())
        )
    }
}

@Composable
internal fun TBankEmvChipArtwork(isDarkCard: Boolean, modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .size(width = 42.dp, height = 30.dp)
            .clip(RoundedCornerShape(6.dp))
    ) {
        val w = size.width
        val h = size.height
        val chipColors = if (isDarkCard) {
            listOf(Color(0xFFD8DCE3), Color(0xFFA6AEB8), Color(0xFF7B838E))
        } else {
            listOf(Color(0xFFF3D47C), Color(0xFFD6A844), Color(0xFFB08224))
        }
        drawRoundRect(
            brush = Brush.linearGradient(chipColors),
            cornerRadius = CornerRadius(6.dp.toPx())
        )
        val lineColor = Color.Black.copy(alpha = 0.32f)
        val sw = 1.dp.toPx()
        drawLine(lineColor, Offset(w * 0.33f, 0f), Offset(w * 0.33f, h), strokeWidth = sw)
        drawLine(lineColor, Offset(w * 0.67f, 0f), Offset(w * 0.67f, h), strokeWidth = sw)
        drawLine(lineColor, Offset(0f, h * 0.35f), Offset(w * 0.33f, h * 0.35f), strokeWidth = sw)
        drawLine(lineColor, Offset(0f, h * 0.65f), Offset(w * 0.33f, h * 0.65f), strokeWidth = sw)
        drawLine(lineColor, Offset(w * 0.67f, h * 0.35f), Offset(w, h * 0.35f), strokeWidth = sw)
        drawLine(lineColor, Offset(w * 0.67f, h * 0.65f), Offset(w, h * 0.65f), strokeWidth = sw)
        drawRoundRect(
            color = lineColor,
            topLeft = Offset(w * 0.33f, h * 0.25f),
            size = Size(w * 0.34f, h * 0.50f),
            cornerRadius = CornerRadius(3.dp.toPx()),
            style = Stroke(width = sw)
        )
    }
}

@Composable
internal fun TBankAccountsBarsIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(22.dp)) {
        val barH = 3.2.dp.toPx()
        val radius = CornerRadius(barH / 2f)
        val widths = listOf(0.86f, 0.68f, 0.44f)
        widths.forEachIndexed { idx, wFrac ->
            val topY = size.height * (0.20f + idx * 0.26f)
            drawRoundRect(
                color = tint,
                topLeft = Offset(size.width * 0.08f, topY),
                size = Size(size.width * wFrac, barH),
                cornerRadius = radius
            )
        }
    }
}

@Composable
internal fun HomePartnerEmblemTile(kind: Int, modifier: Modifier = Modifier) {
    val resId = when (kind) {
        0 -> R.drawable.img_partner_rostics
        1 -> R.drawable.img_partner_beeline
        else -> R.drawable.img_partner_dodo
    }
    Image(
        painter = painterResource(resId),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(44.dp)
            .clip(RoundedCornerShape(13.dp))
    )
}

@Composable
internal fun TBankNavShieldIcon(tint: Color, modifier: Modifier = Modifier) {
    val cutColor = TBankTheme.colors.navBar
    Canvas(modifier = modifier.size(24.dp)) {
        val w = size.width
        val h = size.height
        val shield = Path().apply {
            moveTo(w * 0.14f, h * 0.10f)
            lineTo(w * 0.86f, h * 0.10f)
            lineTo(w * 0.86f, h * 0.56f)
            quadraticTo(w * 0.86f, h * 0.82f, w * 0.50f, h * 0.94f)
            quadraticTo(w * 0.14f, h * 0.82f, w * 0.14f, h * 0.56f)
            close()
        }
        drawPath(path = shield, color = tint)
        drawRect(
            color = cutColor,
            topLeft = Offset(w * 0.30f, h * 0.27f),
            size = Size(w * 0.40f, h * 0.12f)
        )
        drawRect(
            color = cutColor,
            topLeft = Offset(w * 0.44f, h * 0.37f),
            size = Size(w * 0.12f, h * 0.34f)
        )
    }
}

@Composable
internal fun TBankNavPaymentsRingIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(22.dp)) {
        val strokePx = 4.6.dp.toPx()
        drawCircle(
            color = tint,
            radius = (size.minDimension - strokePx) / 2f,
            style = Stroke(width = strokePx)
        )
    }
}

@Composable
internal fun TBankNavCityDiamondIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(24.dp)) {
        val w = size.width
        val h = size.height
        val left = Path().apply {
            moveTo(w * 0.43f, h * 0.16f)
            lineTo(w * 0.14f, h * 0.50f)
            lineTo(w * 0.43f, h * 0.84f)
        }
        val right = Path().apply {
            moveTo(w * 0.57f, h * 0.16f)
            lineTo(w * 0.86f, h * 0.50f)
            lineTo(w * 0.57f, h * 0.84f)
        }
        val stroke = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawPath(left, color = tint, style = stroke)
        drawPath(right, color = tint, style = stroke)
    }
}

@Composable
internal fun TBankNavShowcaseGridIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(22.dp)) {
        val gap = 3.dp.toPx()
        val cell = (size.minDimension - gap) / 2f
        val radius = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx())
        for (row in 0..1) {
            for (col in 0..1) {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(col * (cell + gap), row * (cell + gap)),
                    size = Size(cell, cell),
                    cornerRadius = radius
                )
            }
        }
    }
}
