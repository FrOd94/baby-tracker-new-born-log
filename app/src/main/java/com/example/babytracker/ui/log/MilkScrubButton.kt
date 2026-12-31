package com.example.babytracker.ui.log

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.babytracker.domain.SCRUB_MAX_ML
import com.example.babytracker.domain.SCRUB_MIN_ML
import com.example.babytracker.domain.snapScrub
import com.example.babytracker.ui.theme.LocalNurseryColors
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

private val BOTTLE_HEIGHT = 112.dp
private const val FALLBACK_TRAVEL_DP = 280f

// Horizontal proportions (0..1 of total width)
private const val SHOULDER_START = 0.61f
private const val BODY_END = 0.725f
private const val COLLAR_START = 0.715f
private const val COLLAR_END = 0.815f
private const val NIPPLE_TIP_X = 0.985f

/**
 * Glass body cavity path (from rounded flat base on the left through the curved
 * shoulder up to the collar neck). Liquid fill and specular reflections clip to
 * this path so milk stays strictly inside the bottle body and never floods the
 * collar or silicone nipple.
 */
private fun buildBodyPath(w: Float, h: Float): Path {
    val cy = h / 2f
    val shoulderX = w * SHOULDER_START
    val endX = w * BODY_END
    val baseCorner = h * 0.24f
    val neckHalf = h * 0.31f

    return Path().apply {
        moveTo(baseCorner, 0f)
        lineTo(shoulderX, 0f)
        cubicTo(
            shoulderX + (endX - shoulderX) * 0.55f, 0f,
            endX - (endX - shoulderX) * 0.32f, cy - neckHalf,
            endX, cy - neckHalf,
        )
        lineTo(endX, cy + neckHalf)
        cubicTo(
            endX - (endX - shoulderX) * 0.32f, cy + neckHalf,
            shoulderX + (endX - shoulderX) * 0.55f, h,
            shoulderX, h,
        )
        lineTo(baseCorner, h)
        quadraticTo(0f, h, 0f, h - baseCorner)
        lineTo(0f, baseCorner)
        quadraticTo(0f, 0f, baseCorner, 0f)
        close()
    }
}

/**
 * Realistic horizontal baby-bottle silicone nipple (wide domed base narrowing
 * to a soft waist, then swelling slightly into a rounded feeding tip).
 */
private fun buildNipplePath(w: Float, h: Float): Path {
    val cy = h / 2f
    val startX = w * (COLLAR_END - 0.008f)
    val tipX = w * NIPPLE_TIP_X
    val span = tipX - startX

    val baseHalf = h * 0.31f
    val domeMidX = startX + span * 0.32f
    val waistX = startX + span * 0.56f
    val waistHalf = h * 0.135f
    val bulbX = startX + span * 0.80f
    val bulbHalf = h * 0.165f

    return Path().apply {
        // Upper dome -> waist -> bulbous tip
        moveTo(startX, cy - baseHalf)
        cubicTo(
            startX + span * 0.20f, cy - baseHalf * 0.98f,
            domeMidX, cy - h * 0.18f,
            waistX, cy - waistHalf,
        )
        cubicTo(
            startX + span * 0.68f, cy - waistHalf * 0.95f,
            bulbX - span * 0.06f, cy - bulbHalf,
            bulbX, cy - bulbHalf,
        )
        cubicTo(
            tipX - span * 0.06f, cy - bulbHalf,
            tipX, cy - bulbHalf * 0.58f,
            tipX, cy,
        )
        // Mirror bottom edge back to collar
        cubicTo(
            tipX, cy + bulbHalf * 0.58f,
            tipX - span * 0.06f, cy + bulbHalf,
            bulbX, cy + bulbHalf,
        )
        cubicTo(
            bulbX - span * 0.06f, cy + bulbHalf,
            startX + span * 0.68f, cy + waistHalf * 0.95f,
            waistX, cy + waistHalf,
        )
        cubicTo(
            domeMidX, cy + h * 0.18f,
            startX + span * 0.20f, cy + baseHalf * 0.98f,
            startX, cy + baseHalf,
        )
        close()
    }
}

@Composable
fun MilkScrubButton(
    valueMl: Int,
    onValueDelta: (Float) -> Unit,
    onTapLog: () -> Unit,
    modifier: Modifier = Modifier,
    showHint: Boolean = true,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    onAccentColor: Color = MaterialTheme.colorScheme.onPrimary,
) {
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val colorScheme = MaterialTheme.colorScheme
    val nursery = LocalNurseryColors.current

    val currentOnValueDelta by rememberUpdatedState(onValueDelta)
    val currentTapLog by rememberUpdatedState(onTapLog)
    val currentValueMl by rememberUpdatedState(valueMl)

    var containerWidthPx by remember { mutableFloatStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }
    var isPressed by remember { mutableStateOf(false) }
    var dragValueMl by remember { mutableIntStateOf(valueMl) }

    LaunchedEffect(valueMl) {
        if (!isDragging) dragValueMl = valueMl
    }

    val displayValueMl = if (isDragging) dragValueMl else valueMl
    val targetFraction =
        ((displayValueMl - SCRUB_MIN_ML) / (SCRUB_MAX_ML - SCRUB_MIN_ML).toFloat()).coerceIn(0.03f, 1f)

    val springFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 420f),
        label = "bottleFill",
    )
    val fillFraction = if (isDragging) targetFraction else springFraction

    val waveTransition = rememberInfiniteTransition(label = "milkWave")
    val wavePhase by waveTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "wavePhase",
    )

    var previousValue by remember { mutableIntStateOf(displayValueMl) }
    LaunchedEffect(displayValueMl) {
        if (previousValue != displayValueMl) {
            val atBound = displayValueMl == SCRUB_MIN_ML || displayValueMl == SCRUB_MAX_ML
            runCatching {
                haptics.performHapticFeedback(
                    if (atBound) HapticFeedbackType.LongPress
                    else HapticFeedbackType.TextHandleMove,
                )
            }
            previousValue = displayValueMl
        }
    }

    // Harmonious baby-bottle materials
    val glassTop = if (nursery.isDark) Color(0xFF283230) else Color(0xFFFCFBF8)
    val glassMid = if (nursery.isDark) Color(0xFF1D2523) else Color(0xFFF3EFE6)
    val glassBottom = if (nursery.isDark) Color(0xFF161D1C) else Color(0xFFE7E0D3)
    val glassBorder = if (isDragging || isPressed) {
        accentColor.copy(alpha = 0.9f)
    } else {
        if (nursery.isDark) Color(0xFF42524E) else Color(0xFFD0C8B8)
    }

    // Milk fill inside the bottle body (soft luminous gradient)
    val milkBrush = remember(accentColor) {
        Brush.verticalGradient(
            colors = listOf(
                accentColor.copy(alpha = 0.92f),
                accentColor,
                accentColor.copy(alpha = 0.85f),
            ),
        )
    }

    // Screw-on collar ring (warm peach/terracotta or soft complementary accent)
    val collarBase = if (nursery.isDark) colorScheme.secondary else colorScheme.secondary
    val collarHighlight = if (nursery.isDark) Color(0xFFFFD8C4) else Color(0xFFE6A78C)
    val collarShadow = if (nursery.isDark) Color(0xFF9F5A3F) else Color(0xFF9A5035)

    // Translucent warm silicone nipple
    val nippleTop = if (nursery.isDark) Color(0xFFF4E2CF) else Color(0xFFF8E8D7)
    val nippleMid = if (nursery.isDark) Color(0xFFDDC1A4) else Color(0xFFE8CDB1)
    val nippleBottom = if (nursery.isDark) Color(0xFFBC9B7A) else Color(0xFFD0AF8E)
    val nippleBorder = if (nursery.isDark) Color(0xFF9A7D62) else Color(0xFFB59474)

    val fillRatioOfTotal = BODY_END * fillFraction
    val labelLeftPadding = 22.dp
    val bodyRightInsetPx = containerWidthPx * (1f - SHOULDER_START + 0.01f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(BOTTLE_HEIGHT)
            .semantics {
                contentDescription = "Milk volume $displayValueMl ml. Slide horizontally to adjust, tap to log."
            }
            .onSizeChanged { containerWidthPx = it.width.toFloat() }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    isPressed = true
                    isDragging = true
                    dragValueMl = currentValueMl

                    val range = (SCRUB_MAX_ML - SCRUB_MIN_ML).toFloat()
                    val width = (containerWidthPx * BODY_END).takeIf { it > 0f }
                        ?: with(density) { FALLBACK_TRAVEL_DP.dp.toPx() }
                    val startValueMl = currentValueMl.toFloat()
                    var totalDistanceX = 0f
                    var lastEmittedValue = currentValueMl

                    try {
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break

                            if (!change.pressed) {
                                val slop = 10f * density.density
                                if (abs(totalDistanceX) < slop) {
                                    currentTapLog()
                                }
                                break
                            }

                            change.consume()
                            totalDistanceX = change.position.x - down.position.x
                            val rawTarget = startValueMl + (totalDistanceX / width) * range
                            val snapped = snapScrub(rawTarget)
                            dragValueMl = snapped

                            if (snapped != lastEmittedValue) {
                                val diff = (snapped - lastEmittedValue).toFloat()
                                currentOnValueDelta(diff)
                                lastEmittedValue = snapped
                            }
                        }
                    } finally {
                        isDragging = false
                        isPressed = false
                    }
                }
            },
    ) {
        // Layer 1: Realistic bottle canvas (Nipple -> Body glass + Milk + Ticks -> Screw collar)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val padV = 4.dp.toPx()
            val bottleH = h - padV * 2f

            // Work within padded vertical bounds so shadows & collar flange never clip.
            val cy = h / 2f
            val bodyPath = buildBodyPath(w, bottleH).apply { translate(Offset(0f, padV)) }
            val nipplePath = buildNipplePath(w, bottleH).apply { translate(Offset(0f, padV)) }

            // 1) Translucent silicone nipple (drawn behind collar ring so collar overlaps cleanly)
            drawPath(
                path = nipplePath,
                brush = Brush.verticalGradient(
                    colors = listOf(nippleTop, nippleMid, nippleBottom),
                    startY = cy - bottleH * 0.30f,
                    endY = cy + bottleH * 0.30f,
                ),
            )
            // Soft upper glossy highlight along nipple dome & tip
            val nipHighlight = Path().apply {
                val startX = w * (COLLAR_END + 0.01f)
                val tipX = w * (NIPPLE_TIP_X - 0.025f)
                moveTo(startX, cy - bottleH * 0.21f)
                cubicTo(
                    startX + (tipX - startX) * 0.45f, cy - bottleH * 0.14f,
                    startX + (tipX - startX) * 0.72f, cy - bottleH * 0.10f,
                    tipX, cy - bottleH * 0.075f,
                )
            }
            drawPath(
                path = nipHighlight,
                color = Color.White.copy(alpha = if (nursery.isDark) 0.35f else 0.55f),
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
            )
            // Subtle breathing hole dot near nipple tip
            drawCircle(
                color = nippleBorder.copy(alpha = 0.6f),
                radius = 1.6.dp.toPx(),
                center = Offset(w * (NIPPLE_TIP_X - 0.022f), cy + bottleH * 0.01f),
            )
            drawPath(
                path = nipplePath,
                color = nippleBorder,
                style = Stroke(width = 1.2.dp.toPx()),
            )

            // 2) Bottle glass body with cylindrical shading
            drawPath(
                path = bodyPath,
                brush = Brush.verticalGradient(
                    colors = listOf(glassTop, glassMid, glassBottom),
                    startY = padV,
                    endY = h - padV,
                ),
            )

            // Liquid fill strictly clipped inside the glass body cavity
            val bodyEndX = w * BODY_END
            val fillX = (bodyEndX * fillFraction).coerceIn(0f, bodyEndX)

            clipPath(bodyPath) {
                val waveAmp = if (isDragging) 8f else 4.5f
                val liquidPath = Path().apply {
                    moveTo(0f, padV)
                    lineTo(fillX, padV)
                    val steps = 24
                    for (i in 0..steps) {
                        val t = i.toFloat() / steps
                        val y = padV + t * bottleH
                        val waveOffset = sin(t * 2f * PI.toFloat() + wavePhase) * waveAmp
                        lineTo((fillX + waveOffset).coerceIn(0f, bodyEndX), y)
                    }
                    lineTo(0f, h - padV)
                    close()
                }
                drawPath(path = liquidPath, brush = milkBrush)

                // Soft glowing meniscus line at the liquid front
                if (fillFraction < 0.97f) {
                    val edgePath = Path().apply {
                        val steps = 24
                        for (i in 0..steps) {
                            val t = i.toFloat() / steps
                            val y = padV + t * bottleH
                            val waveOffset = sin(t * 2f * PI.toFloat() + wavePhase) * waveAmp
                            val x = (fillX + waveOffset).coerceIn(0f, bodyEndX)
                            if (i == 0) moveTo(x, y) else lineTo(x, y)
                        }
                    }
                    drawPath(
                        path = edgePath,
                        color = Color.White.copy(alpha = 0.45f),
                        style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round),
                    )
                }

                // Continuous curved glass specular sheen across the entire top body & shoulder
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (nursery.isDark) 0.14f else 0.45f),
                            Color.Transparent,
                        ),
                        startY = padV,
                        endY = padV + bottleH * 0.34f,
                    ),
                    topLeft = Offset(0f, padV),
                    size = Size(bodyEndX, bottleH * 0.34f),
                )

                // Subtle bottom glass bounce reflection
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = if (nursery.isDark) 0.22f else 0.08f),
                        ),
                        startY = h - padV - bottleH * 0.18f,
                        endY = h - padV,
                    ),
                    topLeft = Offset(0f, h - padV - bottleH * 0.18f),
                    size = Size(bodyEndX, bottleH * 0.18f),
                )

                // Crisp graduation measurement ticks along the bottom inside the cylindrical body
                val tickCount = 10
                val tickStart = w * 0.07f
                val tickEnd = w * 0.59f
                for (i in 0..tickCount) {
                    val tx = tickStart + (tickEnd - tickStart) * (i.toFloat() / tickCount)
                    val major = i % 2 == 0
                    val tickHeight = if (major) bottleH * 0.13f else bottleH * 0.075f
                    val overFill = tx <= fillX
                    drawLine(
                        color = if (overFill) {
                            onAccentColor.copy(alpha = if (major) 0.55f else 0.32f)
                        } else {
                            colorScheme.onSurfaceVariant.copy(alpha = if (major) 0.42f else 0.24f)
                        },
                        start = Offset(tx, h - padV - tickHeight - 3.dp.toPx()),
                        end = Offset(tx, h - padV - 3.dp.toPx()),
                        strokeWidth = if (major) 1.8.dp.toPx() else 1.1.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }

                // Matching subtle top rim ticks for authentic bottle look
                for (i in 0..4) {
                    val tx = tickStart + (tickEnd - tickStart) * (i / 4f)
                    val overFill = tx <= fillX
                    drawLine(
                        color = if (overFill) {
                            onAccentColor.copy(alpha = 0.26f)
                        } else {
                            colorScheme.onSurfaceVariant.copy(alpha = 0.18f)
                        },
                        start = Offset(tx, padV + 3.dp.toPx()),
                        end = Offset(tx, padV + bottleH * 0.065f + 3.dp.toPx()),
                        strokeWidth = 1.2.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }

                // Base seam line on the far left for subtle glass thickness cue
                drawLine(
                    color = (if (fillFraction > 0.05f) onAccentColor else colorScheme.onSurfaceVariant)
                        .copy(alpha = 0.14f),
                    start = Offset(w * 0.025f, padV + bottleH * 0.2f),
                    end = Offset(w * 0.025f, h - padV - bottleH * 0.2f),
                    strokeWidth = 1.5.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }

            // Glass body outline stroke
            drawPath(
                path = bodyPath,
                color = glassBorder,
                style = Stroke(width = if (isDragging) 2.dp.toPx() else 1.3.dp.toPx()),
            )

            // 3) Screw-on bottle collar ring (distinct rounded flange with 3D cylindrical shading + grip ribs)
            val collarLeft = w * COLLAR_START
            val collarRight = w * COLLAR_END
            val collarW = collarRight - collarLeft
            val collarTop = cy - bottleH * 0.39f
            val collarH = bottleH * 0.78f
            val collarRect = Rect(collarLeft, collarTop, collarRight, collarTop + collarH)
            val collarRadius = CornerRadius(9.dp.toPx(), 9.dp.toPx())

            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(collarHighlight, collarBase, collarShadow),
                    startY = collarTop,
                    endY = collarTop + collarH,
                ),
                topLeft = collarRect.topLeft,
                size = collarRect.size,
                cornerRadius = collarRadius,
            )

            // Tactile horizontal grip ridges on the screw cap
            for (r in listOf(0.24f, 0.42f, 0.60f, 0.78f)) {
                val ry = collarTop + collarH * r
                drawLine(
                    color = Color.White.copy(alpha = if (r < 0.5f) 0.26f else 0.12f),
                    start = Offset(collarLeft + collarW * 0.22f, ry),
                    end = Offset(collarRight - collarW * 0.22f, ry),
                    strokeWidth = 1.4.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }

            drawRoundRect(
                color = collarShadow.copy(alpha = 0.75f),
                topLeft = collarRect.topLeft,
                size = collarRect.size,
                cornerRadius = collarRadius,
                style = Stroke(width = 1.2.dp.toPx()),
            )
        }

        // Layer 2: Unfilled-side crisp readout inside the bottle body
        BottleBodyLabels(
            valueMl = displayValueMl,
            isDragging = isDragging,
            showHint = showHint,
            textColor = colorScheme.onSurface,
            subTextColor = colorScheme.onSurfaceVariant,
            logBg = colorScheme.primaryContainer.copy(alpha = 0.85f),
            logTextColor = colorScheme.onPrimaryContainer,
            bodyRightFraction = 1f - SHOULDER_START + 0.01f,
            modifier = Modifier.fillMaxSize(),
        )

        // Layer 3: Filled-side dual-contrast readout clipped smoothly at the milk front!
        BottleBodyLabels(
            valueMl = displayValueMl,
            isDragging = isDragging,
            showHint = showHint,
            textColor = onAccentColor,
            subTextColor = onAccentColor.copy(alpha = 0.88f),
            logBg = onAccentColor.copy(alpha = 0.22f),
            logTextColor = onAccentColor,
            bodyRightFraction = 1f - SHOULDER_START + 0.01f,
            modifier = Modifier
                .fillMaxSize()
                .drawWithContent {
                    val splitX = size.width * fillRatioOfTotal
                    clipRect(left = 0f, top = 0f, right = splitX, bottom = size.height) {
                        this@drawWithContent.drawContent()
                    }
                },
        )
    }
}

@Composable
private fun BottleBodyLabels(
    valueMl: Int,
    isDragging: Boolean,
    showHint: Boolean,
    textColor: Color,
    subTextColor: Color,
    logBg: Color,
    logTextColor: Color,
    bodyRightFraction: Float,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxHeight()
            .padding(start = 36.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(1f - bodyRightFraction)
                .padding(end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    text = "$valueMl ml",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = 31.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = textColor,
                    maxLines = 1,
                )
                if (showHint) {
                    Text(
                        text = if (isDragging) "Release to keep" else "Slide · Tap to log",
                        style = MaterialTheme.typography.labelSmall,
                        color = subTextColor,
                        maxLines = 1,
                    )
                }
            }
            if (showHint) {
                Spacer(Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .padding(0.dp),
                ) {
                    Text(
                        text = "LOG",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                        ),
                        color = logTextColor,
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .drawWithContent {
                                drawRect(logBg)
                                drawContent()
                            }
                            .padding(horizontal = 9.dp, vertical = 5.dp),
                    )
                }
            }
        }
        Spacer(Modifier.weight(bodyRightFraction))
    }
}
