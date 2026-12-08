package com.tadami.shared.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

/**
 * Upstream AuroraAsymmetricTabSpring constants and helpers.
 */
internal const val AURORA_TAB_LEADING_STIFFNESS = 500f
internal const val AURORA_TAB_TRAILING_STIFFNESS = 250f
internal const val AURORA_TAB_SPRING_DAMPING = 0.78f

internal fun resolveAsymmetricTabEdgeStiffness(isMovingRight: Boolean): Pair<Float, Float> {
    return if (isMovingRight) {
        AURORA_TAB_TRAILING_STIFFNESS to AURORA_TAB_LEADING_STIFFNESS
    } else {
        AURORA_TAB_LEADING_STIFFNESS to AURORA_TAB_TRAILING_STIFFNESS
    }
}

internal fun auroraTabEdgeSpring(stiffness: Float): SpringSpec<Float> {
    return spring(
        dampingRatio = AURORA_TAB_SPRING_DAMPING,
        stiffness = stiffness,
    )
}

internal fun resolveAsymmetricTabStretchRadiusFactor(
    drawWidth: Float,
    restWidth: Float,
): Float {
    if (restWidth <= 0f || drawWidth <= 0f) return 1f
    val stretch = (drawWidth / restWidth).coerceIn(0.7f, 2.4f)
    return (1f / stretch.pow(0.35f)).coerceIn(0.55f, 1f)
}

@Composable
internal fun rememberAsymmetricTabMovingRight(selectedIndex: Int): Boolean {
    val holder = remember {
        object {
            var previous = selectedIndex
            var movingRight = true
        }
    }
    if (selectedIndex != holder.previous) {
        holder.movingRight = selectedIndex > holder.previous
        holder.previous = selectedIndex
    }
    return holder.movingRight
}

@Composable
internal fun rememberAsymmetricTabEdgeSprings(selectedIndex: Int): Pair<SpringSpec<Float>, SpringSpec<Float>> {
    val movingRight = rememberAsymmetricTabMovingRight(selectedIndex)
    return remember(movingRight) {
        val (left, right) = resolveAsymmetricTabEdgeStiffness(movingRight)
        auroraTabEdgeSpring(left) to auroraTabEdgeSpring(right)
    }
}

/**
 * Tadami startup launch animation overlay:
 * spring-scaled emblem + orbital aurora/crimson ring + wordmark reveal + upward exit settle.
 */
@Composable
fun TadamiStartupOverlay(
    config: AuroraUiConfig,
    onFinished: () -> Unit,
) {
    val palette = LocalAuroraShellPalette.current
    val logoScale = remember { Animatable(0.55f) }
    val logoAlpha = remember { Animatable(0f) }
    val ringProgress = remember { Animatable(0f) }
    val titleAlpha = remember { Animatable(0f) }
    val exitAlpha = remember { Animatable(1f) }
    val exitOffsetY = remember { Animatable(0f) }

    val isCrimson = config.theme == AuroraAppTheme.VOID_RED || config.weepingVoidBackdropEnabled
    val coreAccent = if (isCrimson) Color(0xFFE0407E) else palette.accent
    val secondaryGlow = if (isCrimson) Color(0xFFB0003C) else palette.cyan

    LaunchedEffect(Unit) {
        launch {
            logoAlpha.animateTo(1f, tween(340, easing = FastOutSlowInEasing))
        }
        launch {
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow,
                ),
            )
        }
        launch {
            ringProgress.animateTo(1f, tween(850, easing = FastOutSlowInEasing))
        }
        delay(240)
        launch {
            titleAlpha.animateTo(1f, tween(380, easing = FastOutSlowInEasing))
        }
        delay(900)
        launch {
            exitOffsetY.animateTo(-28f, tween(320, easing = FastOutSlowInEasing))
        }
        exitAlpha.animateTo(0f, tween(320, easing = FastOutSlowInEasing))
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(exitAlpha.value)
            .background(palette.background)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onFinished,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width * 0.5f, size.height * 0.47f)
            val auraRadius = size.minDimension * (0.34f + 0.16f * ringProgress.value)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        secondaryGlow.copy(alpha = 0.42f * logoAlpha.value),
                        coreAccent.copy(alpha = 0.14f * logoAlpha.value),
                        Color.Transparent,
                    ),
                    center = center,
                    radius = auraRadius,
                ),
                radius = auraRadius,
                center = center,
            )
        }

        Column(
            modifier = Modifier.offset(y = exitOffsetY.value.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(116.dp)
                    .scale(logoScale.value)
                    .alpha(logoAlpha.value),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokePx = 2.5.dp.toPx()
                    val outerRadius = size.minDimension * 0.46f
                    drawCircle(
                        color = coreAccent.copy(alpha = 0.18f),
                        radius = outerRadius,
                    )
                    drawCircle(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                coreAccent,
                                secondaryGlow,
                                Color.White.copy(alpha = 0.85f),
                                coreAccent,
                            ),
                        ),
                        radius = outerRadius,
                        style = Stroke(width = strokePx),
                    )
                    rotate(degrees = ringProgress.value * 240f - 90f) {
                        drawArc(
                            color = Color.White.copy(alpha = 0.85f),
                            startAngle = 0f,
                            sweepAngle = 72f * ringProgress.value,
                            useCenter = false,
                            topLeft = Offset(strokePx * 2f, strokePx * 2f),
                            size = Size(size.width - strokePx * 4f, size.height - strokePx * 4f),
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                        )
                    }

                    // Stylized Tadami "T" crest
                    val w = size.width
                    val h = size.height
                    val crestPath = Path().apply {
                        moveTo(w * 0.28f, h * 0.34f)
                        lineTo(w * 0.72f, h * 0.34f)
                        moveTo(w * 0.50f, h * 0.34f)
                        lineTo(w * 0.50f, h * 0.70f)
                        moveTo(w * 0.38f, h * 0.52f)
                        lineTo(w * 0.62f, h * 0.52f)
                    }
                    drawPath(
                        path = crestPath,
                        color = Color.White,
                        style = Stroke(width = 4.2.dp.toPx(), cap = StrokeCap.Round),
                    )
                }
            }

            Column(
                modifier = Modifier.alpha(titleAlpha.value),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "TADAMI",
                    color = palette.textPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 6.sp,
                )
                Text(
                    text = if (isCrimson) "VOID RED • AURORA" else "AURORA EDITION",
                    color = coreAccent.copy(alpha = 0.85f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 2.5.sp,
                )
            }
        }
    }
}

private data class CrimsonEmber(
    val xFrac: Float,
    val speed: Float,
    val phase: Float,
    val radiusDp: Float,
    val alpha: Float,
)

/**
 * Compose Multiplatform animated Canvas port of upstream WeepingVoidShader.kt:
 * crimson LCL fog, diagonal god-rays, pulsing iris bloom, rising embers, and subtle scanlines.
 */
@Composable
fun WeepingVoidBackdropCanvas(
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "weepingVoidBackdrop")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "weepingVoidPhase",
    )
    val embers = remember {
        val rng = Random(42077)
        List(26) {
            CrimsonEmber(
                xFrac = rng.nextFloat(),
                speed = 0.5f + rng.nextFloat() * 1.1f,
                phase = rng.nextFloat(),
                radiusDp = 1.0f + rng.nextFloat() * 1.8f,
                alpha = 0.22f + rng.nextFloat() * 0.45f,
            )
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val twoPi = 2f * PI.toFloat()
        val pulse = 0.5f + 0.5f * sin(phase * twoPi * 2f)

        // Deep crimson LCL fog bloom (top + bottom)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFB0003C).copy(alpha = 0.34f + 0.12f * pulse),
                    Color(0xFF57001F).copy(alpha = 0.16f),
                    Color.Transparent,
                ),
                center = Offset(size.width * 0.5f, size.height * 0.14f),
                radius = size.width * 1.1f,
            ),
            radius = size.width * 1.1f,
            center = Offset(size.width * 0.5f, size.height * 0.14f),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF8B0000).copy(alpha = 0.28f + 0.08f * (1f - pulse)),
                    Color.Transparent,
                ),
                center = Offset(size.width * 0.5f, size.height * 0.90f),
                radius = size.width * 0.95f,
            ),
            radius = size.width * 0.95f,
            center = Offset(size.width * 0.5f, size.height * 0.90f),
        )

        // Subtle crimson iris halo in upper background
        val eyeCenter = Offset(size.width * 0.5f, size.height * 0.22f)
        val irisRadius = size.minDimension * (0.20f + 0.018f * pulse)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFE0407E).copy(alpha = 0.14f + 0.06f * pulse),
                    Color(0xFFB0003C).copy(alpha = 0.08f),
                    Color.Transparent,
                ),
                center = eyeCenter,
                radius = irisRadius * 1.8f,
            ),
            radius = irisRadius * 1.8f,
            center = eyeCenter,
        )
        drawCircle(
            color = Color(0xFFE0407E).copy(alpha = 0.14f + 0.08f * pulse),
            radius = irisRadius,
            center = eyeCenter,
            style = Stroke(width = 1.4.dp.toPx()),
        )

        // Diagonal crimson god-rays
        for (i in 0..2) {
            val rayX = size.width * (0.18f + i * 0.32f) + sin(phase * twoPi + i) * 24f
            drawLine(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFE0407E).copy(alpha = 0.09f),
                        Color.Transparent,
                    ),
                ),
                start = Offset(rayX, 0f),
                end = Offset(rayX + size.width * 0.18f, size.height * 0.72f),
                strokeWidth = 36.dp.toPx(),
            )
        }

        // Rising crimson embers
        embers.forEach { ember ->
            val yFrac = 1f - ((phase * ember.speed + ember.phase) % 1f)
            val drift = sin(phase * twoPi * 2f + ember.phase * 10f) * 14f
            val emberAlpha = ember.alpha * sin(yFrac * PI.toFloat()).coerceIn(0f, 1f)
            if (emberAlpha > 0.02f) {
                drawCircle(
                    color = Color(0xFFFF4D6D).copy(alpha = emberAlpha),
                    radius = ember.radiusDp.dp.toPx(),
                    center = Offset(ember.xFrac * size.width + drift, yFrac * size.height),
                )
            }
        }

        // Faint crimson scanlines
        val step = 6.dp.toPx()
        var y = 0f
        while (y < size.height) {
            drawLine(
                color = Color(0xFFFF1744).copy(alpha = 0.025f),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1f,
            )
            y += step
        }
    }
}

/**
 * Port of upstream GlowContourLibraryCard.kt Void Red aura:
 * vibrating crimson scanlines + periodic red/crimson chromatic aberration burst around cards.
 */
fun Modifier.crimsonGlowContour(
    enabled: Boolean,
    cornerRadius: Dp = 20.dp,
): Modifier = composed {
    if (!enabled) return@composed this

    val transition = rememberInfiniteTransition(label = "crimsonCardContour")
    val tick by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "crimsonTick",
    )

    drawWithContent {
        drawContent()

        val radiusPx = cornerRadius.toPx()
        val corner = CornerRadius(radiusPx, radiusPx)
        val wave = sin(tick * 2f * PI.toFloat())
        val isBurst = tick in 0.18f..0.24f || tick in 0.68f..0.73f
        val flicker = 0.68f + 0.32f * (0.5f + 0.5f * wave)

        if (isBurst) {
            val frameSeed = (tick * 100f).toLong()
            val rng = Random(frameSeed)
            val dxRed = (-2.2f - rng.nextFloat() * 1.8f).dp.toPx()
            val dxCrimson = (2.2f + rng.nextFloat() * 1.8f).dp.toPx()
            val dy = (rng.nextFloat() * 1.4f - 0.7f).dp.toPx()

            drawRoundRect(
                color = Color(0xFFFF1744).copy(alpha = 0.52f * flicker),
                topLeft = Offset(dxRed, dy),
                size = size,
                cornerRadius = corner,
                style = Stroke(width = 1.6.dp.toPx()),
            )
            drawRoundRect(
                color = Color(0xFF8B0000).copy(alpha = 0.58f * flicker),
                topLeft = Offset(dxCrimson, -dy),
                size = size,
                cornerRadius = corner,
                style = Stroke(width = 1.6.dp.toPx()),
            )
        }

        // Diffused crimson glow contour + crisp inner core
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color(0xFFB0003C).copy(alpha = 0.45f * flicker),
                    Color(0xFFE0407E).copy(alpha = 0.65f * flicker),
                    Color(0xFF8B0000).copy(alpha = 0.45f * flicker),
                ),
            ),
            size = size,
            cornerRadius = corner,
            style = Stroke(width = 3.2.dp.toPx()),
        )
        drawRoundRect(
            color = Color(0xFFFF4D6D).copy(alpha = 0.72f * flicker),
            size = size,
            cornerRadius = corner,
            style = Stroke(width = 1.1.dp.toPx()),
        )

        // Subtle vibrating scanlines along top/bottom rim
        val scanY = ((tick * 3f) % 1f) * size.height
        drawLine(
            color = Color(0xFFFF1744).copy(alpha = if (isBurst) 0.30f else 0.12f),
            start = Offset(radiusPx * 0.4f, scanY),
            end = Offset(size.width - radiusPx * 0.4f, scanY),
            strokeWidth = 1.dp.toPx(),
        )
    }
}

/**
 * Port of upstream "Crimson Glitch Nickname Effect" achievement reward:
 * periodic blood-red and crimson chromatic aberration jitter.
 */
@Composable
fun CrimsonGlitchNickname(
    text: String,
    enabled: Boolean,
    color: Color,
    fontSize: TextUnit = 28.sp,
    fontWeight: FontWeight = FontWeight.Bold,
) {
    if (!enabled) {
        Text(
            text = text,
            color = color,
            fontSize = fontSize,
            fontWeight = fontWeight,
        )
        return
    }

    val transition = rememberInfiniteTransition(label = "crimsonGlitchName")
    val tick by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "glitchTick",
    )
    val isGlitch = tick in 0.12f..0.18f || tick in 0.60f..0.65f
    val jitter = if (isGlitch) (sin(tick * 90f) * 2.4f) else 0.7f

    Box {
        Text(
            text = text,
            color = Color(0xFFFF1744).copy(alpha = if (isGlitch) 0.75f else 0.32f),
            fontSize = fontSize,
            fontWeight = fontWeight,
            modifier = Modifier.offset(x = (-jitter).dp, y = (if (isGlitch) -0.5f else 0f).dp),
        )
        Text(
            text = text,
            color = Color(0xFF8B0000).copy(alpha = if (isGlitch) 0.78f else 0.35f),
            fontSize = fontSize,
            fontWeight = fontWeight,
            modifier = Modifier.offset(x = jitter.dp, y = (if (isGlitch) 0.5f else 0f).dp),
        )
        Text(
            text = text,
            color = color,
            fontSize = fontSize,
            fontWeight = fontWeight,
        )
    }
}

/**
 * Port of upstream "Crimson Avatar Frame" achievement reward:
 * vibrating crimson ring with periodic white horizontal block glitch bars.
 */
@Composable
fun CrimsonAvatarFrame(
    enabled: Boolean,
    size: Dp = 42.dp,
    onClick: () -> Unit,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = LocalAuroraShellPalette.current
    val transition = rememberInfiniteTransition(label = "crimsonAvatar")
    val tick by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "avatarTick",
    )
    val isGlitch = enabled && (tick in 0.25f..0.32f || tick in 0.76f..0.82f)

    Box(
        modifier = Modifier
            .size(size)
            .drawWithContent {
                drawContent()
                if (enabled) {
                    val pulse = 0.65f + 0.35f * cos(tick * 2f * PI.toFloat())
                    val ringRadius = this.size.minDimension * 0.5f
                    drawCircle(
                        color = Color(0xFFB0003C).copy(alpha = 0.55f * pulse),
                        radius = ringRadius + 2.5.dp.toPx(),
                        style = Stroke(width = 3.dp.toPx()),
                    )
                    drawCircle(
                        color = Color(0xFFFF1744).copy(alpha = 0.92f * pulse),
                        radius = ringRadius,
                        style = Stroke(width = 1.8.dp.toPx()),
                    )
                    if (isGlitch) {
                        val barY1 = this.size.height * 0.28f
                        val barY2 = this.size.height * 0.72f
                        drawRect(
                            color = Color.White.copy(alpha = 0.80f),
                            topLeft = Offset(-2.dp.toPx(), barY1),
                            size = Size(this.size.width * 0.55f, 2.dp.toPx()),
                        )
                        drawRect(
                            color = Color.White.copy(alpha = 0.70f),
                            topLeft = Offset(this.size.width * 0.45f, barY2),
                            size = Size(this.size.width * 0.6f, 2.dp.toPx()),
                        )
                    }
                }
            }
            .clip(CircleShape)
            .background(if (enabled) Color(0xFF400014) else palette.accent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
        content = content,
    )
}
