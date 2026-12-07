package com.tadami.shared.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class AuroraIconKind {
    HOME,
    TITLES,
    UPDATES,
    BROWSE,
    MORE,
    SEARCH,
    REFRESH,
    SETTINGS,
    HISTORY,
    PLAYER,
    MANGA,
    NOVEL,
    STATS,
    ACHIEVEMENTS,
    TREASURY,
    STORAGE,
    INFO,
    PLAY,
    HEART,
    SYNC,
    DOWNLOAD,
    BOOK,
    FILTER,
}

@Composable
fun AuroraIcon(
    kind: AuroraIconKind,
    tint: Color,
    size: Dp = 20.dp,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(width = w * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (kind) {
            AuroraIconKind.HOME -> {
                val p = Path().apply {
                    moveTo(w * 0.15f, h * 0.48f)
                    lineTo(w * 0.50f, h * 0.16f)
                    lineTo(w * 0.85f, h * 0.48f)
                    moveTo(w * 0.25f, h * 0.44f)
                    lineTo(w * 0.25f, h * 0.84f)
                    lineTo(w * 0.75f, h * 0.84f)
                    lineTo(w * 0.75f, h * 0.44f)
                }
                drawPath(p, tint, style = stroke)
            }
            AuroraIconKind.TITLES, AuroraIconKind.BOOK, AuroraIconKind.NOVEL -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.20f, h * 0.15f),
                    size = Size(w * 0.60f, h * 0.70f),
                    cornerRadius = CornerRadius(w * 0.10f),
                    style = stroke,
                )
                drawLine(tint, Offset(w * 0.35f, h * 0.16f), Offset(w * 0.35f, h * 0.84f), stroke.width)
            }
            AuroraIconKind.UPDATES -> {
                val p = Path().apply {
                    moveTo(w * 0.24f, h * 0.70f)
                    lineTo(w * 0.76f, h * 0.70f)
                    moveTo(w * 0.30f, h * 0.70f)
                    lineTo(w * 0.30f, h * 0.44f)
                    cubicTo(w * 0.30f, h * 0.22f, w * 0.70f, h * 0.22f, w * 0.70f, h * 0.44f)
                    lineTo(w * 0.70f, h * 0.70f)
                }
                drawPath(p, tint, style = stroke)
                drawCircle(tint, radius = w * 0.07f, center = Offset(w * 0.50f, h * 0.82f))
            }
            AuroraIconKind.BROWSE -> {
                drawCircle(tint, radius = w * 0.35f, center = Offset(w * 0.50f, h * 0.50f), style = stroke)
                val p = Path().apply {
                    moveTo(w * 0.38f, h * 0.62f)
                    lineTo(w * 0.46f, h * 0.46f)
                    lineTo(w * 0.62f, h * 0.38f)
                    lineTo(w * 0.54f, h * 0.54f)
                    close()
                }
                drawPath(p, tint)
            }
            AuroraIconKind.MORE -> {
                drawCircle(tint, w * 0.08f, Offset(w * 0.24f, h * 0.50f))
                drawCircle(tint, w * 0.08f, Offset(w * 0.50f, h * 0.50f))
                drawCircle(tint, w * 0.08f, Offset(w * 0.76f, h * 0.50f))
            }
            AuroraIconKind.SEARCH -> {
                drawCircle(tint, radius = w * 0.27f, center = Offset(w * 0.44f, h * 0.44f), style = stroke)
                drawLine(tint, Offset(w * 0.64f, h * 0.64f), Offset(w * 0.84f, h * 0.84f), stroke.width)
            }
            AuroraIconKind.REFRESH, AuroraIconKind.SYNC -> {
                drawArc(
                    color = tint,
                    startAngle = 35f,
                    sweepAngle = 290f,
                    useCenter = false,
                    topLeft = Offset(w * 0.18f, h * 0.18f),
                    size = Size(w * 0.64f, h * 0.64f),
                    style = stroke,
                )
            }
            AuroraIconKind.SETTINGS -> {
                drawCircle(tint, radius = w * 0.22f, center = Offset(w * 0.50f, h * 0.50f), style = stroke)
                drawCircle(tint, radius = w * 0.36f, center = Offset(w * 0.50f, h * 0.50f), style = Stroke(w * 0.05f))
            }
            AuroraIconKind.HISTORY -> {
                drawCircle(tint, radius = w * 0.34f, center = Offset(w * 0.50f, h * 0.50f), style = stroke)
                drawLine(tint, Offset(w * 0.50f, h * 0.30f), Offset(w * 0.50f, h * 0.52f), stroke.width)
                drawLine(tint, Offset(w * 0.50f, h * 0.52f), Offset(w * 0.66f, h * 0.60f), stroke.width)
            }
            AuroraIconKind.PLAYER, AuroraIconKind.PLAY -> {
                val p = Path().apply {
                    moveTo(w * 0.30f, h * 0.22f)
                    lineTo(w * 0.78f, h * 0.50f)
                    lineTo(w * 0.30f, h * 0.78f)
                    close()
                }
                drawPath(p, tint)
            }
            AuroraIconKind.MANGA -> {
                drawRoundRect(
                    tint,
                    Offset(w * 0.14f, h * 0.20f),
                    Size(w * 0.72f, h * 0.60f),
                    CornerRadius(w * 0.08f),
                    style = stroke,
                )
                drawLine(tint, Offset(w * 0.50f, h * 0.20f), Offset(w * 0.50f, h * 0.80f), stroke.width)
            }
            AuroraIconKind.STATS -> {
                drawLine(tint, Offset(w * 0.24f, h * 0.78f), Offset(w * 0.24f, h * 0.52f), stroke.width * 1.4f)
                drawLine(tint, Offset(w * 0.50f, h * 0.78f), Offset(w * 0.50f, h * 0.30f), stroke.width * 1.4f)
                drawLine(tint, Offset(w * 0.76f, h * 0.78f), Offset(w * 0.76f, h * 0.42f), stroke.width * 1.4f)
            }
            AuroraIconKind.ACHIEVEMENTS -> {
                drawRoundRect(
                    tint,
                    Offset(w * 0.26f, h * 0.18f),
                    Size(w * 0.48f, h * 0.38f),
                    CornerRadius(w * 0.12f),
                    style = stroke,
                )
                drawLine(tint, Offset(w * 0.50f, h * 0.56f), Offset(w * 0.50f, h * 0.80f), stroke.width)
                drawLine(tint, Offset(w * 0.32f, h * 0.80f), Offset(w * 0.68f, h * 0.80f), stroke.width)
            }
            AuroraIconKind.TREASURY -> {
                drawRoundRect(
                    tint,
                    Offset(w * 0.18f, h * 0.28f),
                    Size(w * 0.64f, h * 0.52f),
                    CornerRadius(w * 0.10f),
                    style = stroke,
                )
                drawLine(tint, Offset(w * 0.18f, h * 0.50f), Offset(w * 0.82f, h * 0.50f), stroke.width)
            }
            AuroraIconKind.STORAGE -> {
                drawRoundRect(tint, Offset(w * 0.18f, h * 0.20f), Size(w * 0.64f, h * 0.24f), CornerRadius(w * 0.08f), style = stroke)
                drawRoundRect(tint, Offset(w * 0.18f, h * 0.56f), Size(w * 0.64f, h * 0.24f), CornerRadius(w * 0.08f), style = stroke)
            }
            AuroraIconKind.INFO -> {
                drawCircle(tint, radius = w * 0.35f, center = Offset(w * 0.50f, h * 0.50f), style = stroke)
                drawLine(tint, Offset(w * 0.50f, h * 0.46f), Offset(w * 0.50f, h * 0.68f), stroke.width)
                drawCircle(tint, w * 0.05f, Offset(w * 0.50f, h * 0.34f))
            }
            AuroraIconKind.HEART -> {
                val p = Path().apply {
                    moveTo(w * 0.50f, h * 0.80f)
                    cubicTo(w * 0.14f, h * 0.54f, w * 0.16f, h * 0.22f, w * 0.50f, h * 0.36f)
                    cubicTo(w * 0.84f, h * 0.22f, w * 0.86f, h * 0.54f, w * 0.50f, h * 0.80f)
                }
                drawPath(p, tint, style = stroke)
            }
            AuroraIconKind.DOWNLOAD -> {
                drawLine(tint, Offset(w * 0.50f, h * 0.18f), Offset(w * 0.50f, h * 0.64f), stroke.width)
                drawLine(tint, Offset(w * 0.32f, h * 0.48f), Offset(w * 0.50f, h * 0.66f), stroke.width)
                drawLine(tint, Offset(w * 0.68f, h * 0.48f), Offset(w * 0.50f, h * 0.66f), stroke.width)
                drawLine(tint, Offset(w * 0.22f, h * 0.80f), Offset(w * 0.78f, h * 0.80f), stroke.width)
            }
            AuroraIconKind.FILTER -> {
                drawLine(tint, Offset(w * 0.18f, h * 0.28f), Offset(w * 0.82f, h * 0.28f), stroke.width)
                drawLine(tint, Offset(w * 0.28f, h * 0.50f), Offset(w * 0.72f, h * 0.50f), stroke.width)
                drawLine(tint, Offset(w * 0.40f, h * 0.72f), Offset(w * 0.60f, h * 0.72f), stroke.width)
            }
        }
    }
}
