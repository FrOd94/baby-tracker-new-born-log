package com.example.babytracker.ui.shared

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.babytracker.ui.theme.LocalNurseryColors

/**
 * Unmistakable, tasteful filled/glossy diaper icons drawn with Compose Canvas:
 * - Wet: glossy blue double water droplet
 * - Dirty: clean smooth 3-tier brown swirl (tactile, unmistakable at 3 AM)
 * - Both: blue droplet + brown swirl paired side-by-side
 */
@Composable
fun WetIcon(modifier: Modifier = Modifier) {
    val isDark = LocalNurseryColors.current.isDark
    val top = if (isDark) Color(0xFF8CD5FF) else Color(0xFF5FB8EE)
    val mid = if (isDark) Color(0xFF4CA5E0) else Color(0xFF2D8BC9)
    val deep = if (isDark) Color(0xFF2A7AB2) else Color(0xFF1E6FA6)
    val stroke = if (isDark) Color(0xFFBCE6FF) else Color(0xFF1B5F8F)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Large primary droplet (slightly left-centered)
        drawGlossyDroplet(
            cx = w * 0.43f,
            topY = h * 0.14f,
            bottomY = h * 0.88f,
            halfW = w * 0.28f,
            topColor = top,
            midColor = mid,
            deepColor = deep,
            strokeColor = stroke.copy(alpha = 0.45f),
        )
        // Cute smaller companion droplet on top-right
        drawGlossyDroplet(
            cx = w * 0.78f,
            topY = h * 0.18f,
            bottomY = h * 0.56f,
            halfW = w * 0.15f,
            topColor = top,
            midColor = mid,
            deepColor = deep,
            strokeColor = stroke.copy(alpha = 0.45f),
        )
    }
}

@Composable
fun DirtyIcon(modifier: Modifier = Modifier) {
    val isDark = LocalNurseryColors.current.isDark
    val top = if (isDark) Color(0xFFC8915E) else Color(0xFFA97142)
    val mid = if (isDark) Color(0xFF9F6A3B) else Color(0xFF825027)
    val deep = if (isDark) Color(0xFF704622) else Color(0xFF5B3617)
    val highlight = Color.White.copy(alpha = if (isDark) 0.28f else 0.34f)
    val crease = if (isDark) Color(0xFF4F3016) else Color(0xFF472910)

    Canvas(modifier = modifier) {
        drawDirtySwirl(
            cx = size.width * 0.5f,
            bottomY = size.height * 0.88f,
            width = size.width * 0.78f,
            height = size.height * 0.74f,
            topColor = top,
            midColor = mid,
            deepColor = deep,
            highlightColor = highlight,
            creaseColor = crease.copy(alpha = 0.55f),
        )
    }
}

@Composable
fun BothDiaperIcon(modifier: Modifier = Modifier) {
    val isDark = LocalNurseryColors.current.isDark
    val wetTop = if (isDark) Color(0xFF8CD5FF) else Color(0xFF5FB8EE)
    val wetMid = if (isDark) Color(0xFF4CA5E0) else Color(0xFF2D8BC9)
    val wetDeep = if (isDark) Color(0xFF2A7AB2) else Color(0xFF1E6FA6)
    val wetStroke = if (isDark) Color(0xFFBCE6FF) else Color(0xFF1B5F8F)

    val dirtyTop = if (isDark) Color(0xFFC8915E) else Color(0xFFA97142)
    val dirtyMid = if (isDark) Color(0xFF9F6A3B) else Color(0xFF825027)
    val dirtyDeep = if (isDark) Color(0xFF704622) else Color(0xFF5B3617)
    val highlight = Color.White.copy(alpha = if (isDark) 0.28f else 0.34f)
    val crease = if (isDark) Color(0xFF4F3016) else Color(0xFF472910)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Left: glossy blue droplet
        drawGlossyDroplet(
            cx = w * 0.28f,
            topY = h * 0.16f,
            bottomY = h * 0.84f,
            halfW = w * 0.23f,
            topColor = wetTop,
            midColor = wetMid,
            deepColor = wetDeep,
            strokeColor = wetStroke.copy(alpha = 0.45f),
        )

        // Right: smooth 3-tier brown swirl
        drawDirtySwirl(
            cx = w * 0.69f,
            bottomY = h * 0.86f,
            width = w * 0.56f,
            height = h * 0.62f,
            topColor = dirtyTop,
            midColor = dirtyMid,
            deepColor = dirtyDeep,
            highlightColor = highlight,
            creaseColor = crease.copy(alpha = 0.55f),
        )
    }
}

private fun DrawScope.drawGlossyDroplet(
    cx: Float,
    topY: Float,
    bottomY: Float,
    halfW: Float,
    topColor: Color,
    midColor: Color,
    deepColor: Color,
    strokeColor: Color,
) {
    val h = bottomY - topY
    val bellyY = topY + h * 0.66f

    val path = Path().apply {
        moveTo(cx, topY)
        cubicTo(
            cx + halfW * 0.24f, topY + h * 0.28f,
            cx + halfW, bellyY - h * 0.16f,
            cx + halfW, bellyY,
        )
        cubicTo(
            cx + halfW, bottomY,
            cx + halfW * 0.48f, bottomY,
            cx, bottomY,
        )
        cubicTo(
            cx - halfW * 0.48f, bottomY,
            cx - halfW, bottomY,
            cx - halfW, bellyY,
        )
        cubicTo(
            cx - halfW, bellyY - h * 0.16f,
            cx - halfW * 0.24f, topY + h * 0.28f,
            cx, topY,
        )
        close()
    }

    drawPath(
        path = path,
        brush = Brush.verticalGradient(
            colors = listOf(topColor, midColor, deepColor),
            startY = topY,
            endY = bottomY,
        ),
    )

    // Soft glossy inner highlight arc on upper-left cheek
    val sheen = Path().apply {
        moveTo(cx - halfW * 0.34f, topY + h * 0.44f)
        cubicTo(
            cx - halfW * 0.56f, bellyY - h * 0.08f,
            cx - halfW * 0.54f, bellyY + h * 0.08f,
            cx - halfW * 0.32f, bottomY - h * 0.16f,
        )
    }
    drawPath(
        path = sheen,
        color = Color.White.copy(alpha = 0.55f),
        style = Stroke(width = (halfW * 0.22f).coerceAtLeast(1.6f), cap = StrokeCap.Round),
    )

    drawPath(
        path = path,
        color = strokeColor,
        style = Stroke(width = (halfW * 0.09f).coerceAtLeast(0.8f)),
    )
}

private fun DrawScope.drawDirtySwirl(
    cx: Float,
    bottomY: Float,
    width: Float,
    height: Float,
    topColor: Color,
    midColor: Color,
    deepColor: Color,
    highlightColor: Color,
    creaseColor: Color,
) {
    val halfW = width / 2f
    val topY = bottomY - height

    // Bottom tier (widest rounded base cushion)
    val baseH = height * 0.38f
    val baseTop = bottomY - baseH
    val basePath = Path().apply {
        moveTo(cx - halfW * 0.78f, baseTop)
        lineTo(cx + halfW * 0.78f, baseTop)
        cubicTo(
            cx + halfW * 1.04f, baseTop,
            cx + halfW * 1.06f, bottomY,
            cx + halfW * 0.68f, bottomY,
        )
        lineTo(cx - halfW * 0.68f, bottomY)
        cubicTo(
            cx - halfW * 1.06f, bottomY,
            cx - halfW * 1.04f, baseTop,
            cx - halfW * 0.78f, baseTop,
        )
        close()
    }

    // Middle tier
    val midH = height * 0.33f
    val midTop = baseTop - midH * 0.72f
    val midBottom = baseTop + height * 0.10f
    val midHalf = halfW * 0.76f
    val midPath = Path().apply {
        moveTo(cx - midHalf * 0.72f, midTop)
        lineTo(cx + midHalf * 0.72f, midTop)
        cubicTo(
            cx + midHalf * 1.05f, midTop,
            cx + midHalf * 1.05f, midBottom,
            cx + midHalf * 0.74f, midBottom,
        )
        lineTo(cx - midHalf * 0.74f, midBottom)
        cubicTo(
            cx - midHalf * 1.05f, midBottom,
            cx - midHalf * 1.05f, midTop,
            cx - midHalf * 0.72f, midTop,
        )
        close()
    }

    // Top soft swirl peak (curved slightly to the right like classic icon)
    val peakBaseY = midTop + height * 0.14f
    val peakHalf = halfW * 0.44f
    val peakPath = Path().apply {
        moveTo(cx - peakHalf, peakBaseY)
        cubicTo(
            cx - peakHalf * 1.05f, midTop - height * 0.14f,
            cx - peakHalf * 0.25f, topY + height * 0.06f,
            cx + peakHalf * 0.14f, topY,
        )
        cubicTo(
            cx + peakHalf * 0.12f, topY + height * 0.12f,
            cx + peakHalf * 0.92f, midTop - height * 0.14f,
            cx + peakHalf, peakBaseY,
        )
        close()
    }

    val brush = Brush.verticalGradient(
        colors = listOf(topColor, midColor, deepColor),
        startY = topY,
        endY = bottomY,
    )

    drawPath(basePath, brush)
    // Subtle fold shadow line between base & mid tier
    drawLine(
        color = creaseColor,
        start = Offset(cx - midHalf * 0.76f, baseTop + height * 0.06f),
        end = Offset(cx + midHalf * 0.76f, baseTop + height * 0.06f),
        strokeWidth = (height * 0.045f).coerceAtLeast(1.2f),
        cap = StrokeCap.Round,
    )

    drawPath(midPath, brush)
    // Subtle fold shadow line between mid & peak
    drawLine(
        color = creaseColor,
        start = Offset(cx - peakHalf * 0.92f, midTop + height * 0.06f),
        end = Offset(cx + peakHalf * 0.92f, midTop + height * 0.06f),
        strokeWidth = (height * 0.04f).coerceAtLeast(1.1f),
        cap = StrokeCap.Round,
    )

    drawPath(peakPath, brush)

    // Soft glossy highlights on left side of each tier for crisp 3D volume
    val strokeW = (height * 0.055f).coerceAtLeast(1.3f)
    drawLine(
        color = highlightColor,
        start = Offset(cx - halfW * 0.66f, baseTop + baseH * 0.34f),
        end = Offset(cx - halfW * 0.60f, baseTop + baseH * 0.62f),
        strokeWidth = strokeW,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = highlightColor,
        start = Offset(cx - midHalf * 0.56f, midTop + midH * 0.28f),
        end = Offset(cx - midHalf * 0.48f, midTop + midH * 0.55f),
        strokeWidth = strokeW * 0.9f,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = highlightColor,
        start = Offset(cx - peakHalf * 0.38f, midTop - height * 0.04f),
        end = Offset(cx - peakHalf * 0.10f, topY + height * 0.14f),
        strokeWidth = strokeW * 0.8f,
        cap = StrokeCap.Round,
    )
}
