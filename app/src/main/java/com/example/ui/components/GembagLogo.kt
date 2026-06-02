package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LuxuryGold

import androidx.compose.ui.geometry.Offset

@Composable
fun GembagLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    strokeWidth: Float = 2f,
    color: Color = LuxuryGold
) {
    // Elegant shimmering effect for high-society gold glimmer
    val infiniteTransition = rememberInfiniteTransition(label = "gem_shimmer")
    val alphaAnim by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gem_glimmer_alpha"
    )

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Symmetrical Luxury Gem Vertex Coordinates (Normalized 0.0 to 1.0)
        val p1 = Offset(0.25f * w, 0.25f * h) // Top-Left
        val p2 = Offset(0.50f * w, 0.15f * h) // Top-Center
        val p3 = Offset(0.75f * w, 0.25f * h) // Top-Right
        val p4 = Offset(0.12f * w, 0.45f * h) // Outer-Left (Waist)
        val p5 = Offset(0.88f * w, 0.45f * h) // Outer-Right (Waist)
        val p6 = Offset(0.50f * w, 0.95f * h) // Core Tip (Culet)
        val pCenter = Offset(0.50f * w, 0.45f * h) // Facet Intersection Center

        val strokeColor = color.copy(alpha = alphaAnim)

        // Draw Outer Boundary Path
        val outerPath = Path().apply {
            moveTo(p1.x, p1.y)
            lineTo(p2.x, p2.y)
            lineTo(p3.x, p3.y)
            lineTo(p5.x, p5.y)
            lineTo(p6.x, p6.y)
            lineTo(p4.x, p4.y)
            close()
        }
        drawPath(
            path = outerPath,
            color = strokeColor,
            style = Stroke(width = strokeWidth * 1.5f)
        )

        // Draw Internal Facet Lines connecting Center to outer vertices
        val connections = listOf(p1, p2, p3, p4, p5, p6)
        connections.forEach { vert ->
            drawLine(
                color = strokeColor,
                start = pCenter,
                end = vert,
                strokeWidth = strokeWidth
            )
        }

        // Horizontal girdle connection line between waist vertices to finish the crown look
        drawLine(
            color = strokeColor,
            start = p1,
            end = p3,
            strokeWidth = strokeWidth * 0.8f
        )
        drawLine(
            color = strokeColor,
            start = p4,
            end = p5,
            strokeWidth = strokeWidth * 1.2f
        )
    }
}


@Composable
fun GembagLogo(
    modifier: Modifier = Modifier,
    showSubLabel: Boolean = true,
    logoSize: Dp = 40.dp
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        GembagLogoMark(size = logoSize)

        Column {
            Text(
                text = "GEMBAG",
                color = LuxuryGold,
                style = MaterialTheme.typography.displayMedium.copy(
                    fontWeight = FontWeight.Light,
                    fontSize = 25.sp,
                    fontFamily = FontFamily.Serif,
                    fontStyle = FontStyle.Italic,
                    letterSpacing = 5.sp
                )
            )
            if (showSubLabel) {
                Text(
                    text = "HAUTE CONTEMPORARY TOI",
                    color = Color.White.copy(alpha = 0.4f),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 7.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                )
            }
        }
    }
}
