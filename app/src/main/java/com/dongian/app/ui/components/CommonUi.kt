package com.dongian.app.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun PaperCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            content = content
        )
    }
}

@Composable
fun TagPill(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer
) {
    Box(
        modifier = modifier
            .background(containerColor, RoundedCornerShape(999.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor
        )
    }
}

/**
 * A playful visual meter that starts as a tangled wavy line (progress = 0f)
 * and gradually straightens out into a calm straight line (progress = 1f).
 */
@Composable
fun UntangleLineCanvas(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "untangleProgress"
    )
    val lineColor = MaterialTheme.colorScheme.primary
    val dotColor = MaterialTheme.colorScheme.tertiary
    val trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
    ) {
        val midY = size.height / 2f
        val startX = 16.dp.toPx()
        val endX = size.width - 16.dp.toPx()
        val span = (endX - startX).coerceAtLeast(1f)

        // Subtle baseline
        drawLine(
            color = trackColor,
            start = Offset(startX, midY),
            end = Offset(endX, midY),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )

        val messiness = 1f - animatedProgress
        val maxAmp = (size.height * 0.36f) * messiness
        val steps = 72
        val path = Path()

        for (i in 0..steps) {
            val t = i.toFloat() / steps
            val x = startX + span * t
            // Smoothly taper amplitude at ends; mix two sine frequencies for a "tangled" look
            val envelope = sin(t * PI).toFloat()
            val wave = sin(t * PI * 5.0).toFloat() * 0.65f +
                sin(t * PI * 11.0 + 0.8).toFloat() * 0.35f
            val y = midY + wave * maxAmp * envelope
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }

        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(
                width = 3.2.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        // Leading dot showing progress along the line
        val dotX = startX + span * animatedProgress
        drawCircle(
            color = dotColor,
            radius = 6.dp.toPx(),
            center = Offset(dotX, midY)
        )
    }
}
