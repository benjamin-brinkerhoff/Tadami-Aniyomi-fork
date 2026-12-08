package com.tadami.shared.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private data class NavStar(
    val x: Float,
    val y: Float,
    val radiusDp: Float,
    val speed: Float,
    val phase: Float,
    val baseAlpha: Float,
    val tintIdx: Int,
)

private val CelestialStarTints = listOf(
    Color(0xFFFFFFFF),
    Color(0xFFE2F1FF),
    Color(0xFFB3D9FF),
    Color(0xFFE3F2FD),
    Color(0xFF90CAF9),
)

/**
 * Aurora ambient background matching Android Tadami, including the animated Weeping Void
 * Crimson LCL backdrop and breathing radial aurora glow.
 */
@Composable
fun AuroraAmbientBackdrop(
    config: AuroraUiConfig,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = LocalAuroraShellPalette.current
    val isWeepingVoid = config.theme != AuroraAppTheme.E_INK &&
        (config.weepingVoidBackdropEnabled || config.theme == AuroraAppTheme.VOID_RED)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background),
    ) {
        if (isWeepingVoid) {
            WeepingVoidBackdropCanvas()
        } else if (config.theme != AuroraAppTheme.E_INK) {
            val breath = if (config.animatedAuroraBackground) {
                val inf = rememberInfiniteTransition(label = "auroraBgBreath")
                val value by inf.animateFloat(
                    initialValue = 0f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 9000, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart,
                    ),
                    label = "auroraBgPhase",
                )
                0.5f + 0.5f * sin(value * 2f * PI.toFloat())
            } else {
                0.5f
            }

            Canvas(modifier = Modifier.fillMaxSize()) {
                val topGlowColor = palette.gradientStart.copy(alpha = 0.36f + 0.10f * breath)
                val bottomGlowColor = palette.accent.copy(alpha = 0.16f + 0.08f * (1f - breath))
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(topGlowColor, Color.Transparent),
                        center = Offset(size.width * (0.45f + 0.10f * breath), size.height * 0.08f),
                        radius = size.width * 1.15f,
                    ),
                    radius = size.width * 1.15f,
                    center = Offset(size.width * (0.45f + 0.10f * breath), size.height * 0.08f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(bottomGlowColor, Color.Transparent),
                        center = Offset(size.width * (0.55f - 0.10f * breath), size.height * 0.92f),
                        radius = size.width * 0.95f,
                    ),
                    radius = size.width * 0.95f,
                    center = Offset(size.width * (0.55f - 0.10f * breath), size.height * 0.92f),
                )
            }
        }
        content()
    }
}

/**
 * Full-width Aurora segmented media switcher (Anime | Manga | Novel) with exact upstream
 * AuroraAsymmetricTabSpring elastic stretch animation (500f leading / 250f trailing stiffness).
 */
@Composable
fun AuroraSegmentedSwitcher(
    items: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAuroraShellPalette.current
    val safeIndex = selectedIndex.coerceIn(0, (items.size - 1).coerceAtLeast(0))
    val (leftSpring, rightSpring) = rememberAsymmetricTabEdgeSprings(safeIndex)
    val animatedLeft by animateFloatAsState(
        targetValue = safeIndex.toFloat(),
        animationSpec = leftSpring,
        label = "segmentedLeftEdge",
    )
    val animatedRight by animateFloatAsState(
        targetValue = (safeIndex + 1).toFloat(),
        animationSpec = rightSpring,
        label = "segmentedRightEdge",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(palette.surface.copy(alpha = if (palette.isDark) 0.88f else 0.12f))
            .border(1.dp, palette.glass.copy(alpha = if (palette.isDark) 0.45f else 0.0f), RoundedCornerShape(22.dp))
            .padding(4.dp)
            .drawBehind {
                if (items.isEmpty()) return@drawBehind
                val segWidth = size.width / items.size.toFloat()
                val leftPx = (animatedLeft * segWidth).coerceIn(0f, size.width)
                val rightPx = (animatedRight * segWidth).coerceIn(leftPx, size.width)
                val drawWidth = (rightPx - leftPx).coerceAtLeast(segWidth * 0.35f)
                val radiusFactor = resolveAsymmetricTabStretchRadiusFactor(drawWidth, segWidth)
                val cornerPx = (size.height / 2f) * radiusFactor
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        listOf(palette.accent, palette.cyan.copy(alpha = 0.85f)),
                        startX = leftPx,
                        endX = leftPx + drawWidth,
                    ),
                    topLeft = Offset(leftPx, 0f),
                    size = Size(drawWidth, size.height),
                    cornerRadius = CornerRadius(cornerPx, cornerPx),
                )
            },
        horizontalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        items.forEachIndexed { idx, label ->
            val selected = idx == safeIndex
            val textColor by animateColorAsState(
                targetValue = if (selected) Color.White else palette.textSecondary,
                animationSpec = tween(180),
                label = "segmentedTextColor",
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { onSelect(idx) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    color = textColor,
                    fontSize = 13.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                )
            }
        }
    }
}

@Composable
fun AuroraTopIconButton(
    icon: AuroraIconKind,
    onClick: () -> Unit,
    highlighted: Boolean = false,
) {
    val palette = LocalAuroraShellPalette.current
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(
                if (highlighted) palette.accent else Color.White.copy(alpha = 0.08f),
            )
            .clickable(onClick = onClick)
            .padding(9.dp),
        contentAlignment = Alignment.Center,
    ) {
        AuroraIcon(
            kind = icon,
            tint = if (highlighted) Color.White else palette.textPrimary.copy(alpha = 0.85f),
            size = 18.dp,
        )
    }
}

/**
 * Floating Aurora bottom navigation bar ported from upstream HomeScreen.kt:
 * - Gliding active pill (`slidingPillIndex` spring)
 * - Press bounce (`0.96f` spring) & active icon lift
 * - Celestial starfield + light wave (`AuroraNavbarCelestial.kt`)
 * - Lattice breathing cyan↔amber bottom rim-light (`LatticeNavbarCircuit.kt`)
 */
@Composable
fun AuroraFloatingNavBar(
    tabs: List<Pair<String, AuroraIconKind>>,
    selectedIndex: Int,
    config: AuroraUiConfig,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAuroraShellPalette.current
    val safeIndex = selectedIndex.coerceIn(0, (tabs.size - 1).coerceAtLeast(0))
    val slidingPillIndex = remember { Animatable(safeIndex.toFloat()) }
    LaunchedEffect(safeIndex) {
        slidingPillIndex.animateTo(
            targetValue = safeIndex.toFloat(),
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
        )
    }

    val navTransition = rememberInfiniteTransition(label = "auroraNavEffects")
    val navTime by navTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "navEffectPhase",
    )

    val stars = remember {
        val rng = Random(9137)
        List(18) {
            NavStar(
                x = rng.nextFloat(),
                y = rng.nextFloat(),
                radiusDp = 0.7f + rng.nextFloat() * 1.1f,
                speed = 0.8f + rng.nextFloat() * 1.4f,
                phase = rng.nextFloat() * 6.28f,
                baseAlpha = 0.28f + rng.nextFloat() * 0.55f,
                tintIdx = rng.nextInt(CelestialStarTints.size),
            )
        }
    }

    val isCrimson = config.theme == AuroraAppTheme.VOID_RED || config.weepingVoidBackdropEnabled
    val rimBrush = when {
        config.showCelestialNavbar -> Brush.verticalGradient(
            listOf(palette.gold.copy(alpha = 0.72f), palette.gold.copy(alpha = 0.22f)),
        )
        config.showCircuitNavbar -> {
            val mix = (0.5f + 0.5f * sin(navTime * 2f * PI.toFloat())).coerceIn(0f, 1f)
            val circuitColor = lerp(Color(0xFF0095AE), Color(0xFFFFA726), mix)
            Brush.verticalGradient(
                listOf(Color.White.copy(alpha = 0.14f), circuitColor.copy(alpha = 0.85f)),
            )
        }
        isCrimson -> Brush.verticalGradient(
            listOf(Color(0xFFE0407E).copy(alpha = 0.55f), Color(0xFFB0003C).copy(alpha = 0.22f)),
        )
        else -> Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.18f), Color.White.copy(alpha = 0.05f)),
        )
    }

    Row(
        modifier = modifier
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .fillMaxWidth()
            .height(64.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(palette.surface.copy(alpha = if (palette.isDark) 0.93f else 0.96f))
            .border(1.dp, rimBrush, RoundedCornerShape(28.dp))
            .drawBehind {
                // Celestial starfield inside the glass pill
                if (config.showCelestialNavbar) {
                    val twoPi = 2f * PI.toFloat()
                    stars.forEach { star ->
                        val twinkle = 0.5f + 0.5f * sin(navTime * twoPi * star.speed + star.phase)
                        val alpha = star.baseAlpha * twinkle
                        if (alpha > 0.03f) {
                            drawCircle(
                                color = CelestialStarTints[star.tintIdx].copy(alpha = alpha),
                                radius = star.radiusDp.dp.toPx(),
                                center = Offset(star.x * size.width, star.y * size.height),
                            )
                        }
                    }
                }

                // Lattice circuit glowing bottom rim-light hairline
                if (config.showCircuitNavbar) {
                    val mix = (0.5f + 0.5f * sin(navTime * 2f * PI.toFloat())).coerceIn(0f, 1f)
                    val circuitColor = lerp(Color(0xFF0095AE), Color(0xFFFFA726), mix)
                    drawLine(
                        brush = Brush.horizontalGradient(
                            listOf(Color.Transparent, circuitColor.copy(alpha = 0.85f), Color.Transparent),
                        ),
                        start = Offset(24.dp.toPx(), size.height - 1.5.dp.toPx()),
                        end = Offset(size.width - 24.dp.toPx(), size.height - 1.5.dp.toPx()),
                        strokeWidth = 2.4.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }

                // Upstream gliding active pill behind the active tab
                if (tabs.isNotEmpty()) {
                    val padH = 8.dp.toPx()
                    val innerWidth = (size.width - padH * 2f).coerceAtLeast(1f)
                    val slotWidth = innerWidth / tabs.size.toFloat()
                    val pillW = (slotWidth - 8.dp.toPx()).coerceAtLeast(36.dp.toPx())
                    val pillH = size.height - 14.dp.toPx()
                    val centerX = padH + (slidingPillIndex.value + 0.5f) * slotWidth
                    val pillLeft = centerX - pillW / 2f
                    val pillTop = (size.height - pillH) / 2f
                    val corner = CornerRadius(pillH / 2f, pillH / 2f)

                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            listOf(
                                palette.accent.copy(alpha = if (palette.isDark) 0.30f else 0.18f),
                                palette.cyan.copy(alpha = if (palette.isDark) 0.16f else 0.10f),
                            ),
                        ),
                        topLeft = Offset(pillLeft, pillTop),
                        size = Size(pillW, pillH),
                        cornerRadius = corner,
                    )
                    drawRoundRect(
                        color = if (isCrimson) {
                            Color(0xFFFF4D6D).copy(alpha = 0.42f)
                        } else {
                            Color.White.copy(alpha = if (palette.isDark) 0.16f else 0.22f)
                        },
                        topLeft = Offset(pillLeft, pillTop),
                        size = Size(pillW, pillH),
                        cornerRadius = corner,
                        style = Stroke(width = 1.dp.toPx()),
                    )
                }
            }
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        tabs.forEachIndexed { idx, (label, icon) ->
            val selected = idx == safeIndex
            val interactionSource = remember { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()
            val pressScale by animateFloatAsState(
                targetValue = if (isPressed) 0.94f else 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
                label = "navItemPressScale",
            )
            val iconScale by animateFloatAsState(
                targetValue = if (selected) 1.08f else 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
                label = "navItemIconScale",
            )
            val itemTint by animateColorAsState(
                targetValue = if (selected) {
                    if (isCrimson) Color(0xFFFF4D6D) else palette.accent
                } else {
                    palette.textSecondary
                },
                animationSpec = tween(200),
                label = "navItemTint",
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .scale(pressScale)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                    ) { onSelect(idx) }
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Box(modifier = Modifier.scale(iconScale)) {
                    AuroraIcon(
                        kind = icon,
                        tint = itemTint,
                        size = 20.dp,
                    )
                }
                Text(
                    text = label,
                    color = itemTint,
                    fontSize = 10.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 1,
                )
            }
        }
    }
}
