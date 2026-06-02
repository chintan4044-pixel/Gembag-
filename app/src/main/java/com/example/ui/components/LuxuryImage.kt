package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.ImageLoader
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.ui.theme.*
import okhttp3.Dns
import okhttp3.OkHttpClient
import java.net.InetAddress
import java.net.UnknownHostException

// A secure DNS wrapper that catches security or permissions exceptions 
// and returns standard, caught UnknownHostException to prevent background OkHttp thread crashes.
object SafeDns : Dns {
    override fun lookup(hostname: String): List<InetAddress> {
        return try {
            Dns.SYSTEM.lookup(hostname)
        } catch (e: Exception) {
            throw UnknownHostException("Network restricted in sandbox env").apply {
                initCause(e)
            }
        }
    }
}

// Share client to preserve memory and thread pools
private val safeOkHttpClient by lazy {
    OkHttpClient.Builder()
        .dns(SafeDns)
        .build()
}

@Composable
fun rememberSafeImageLoader(context: android.content.Context): ImageLoader {
    return remember(context) {
        ImageLoader.Builder(context)
            .okHttpClient(safeOkHttpClient)
            .build()
    }
}

@Composable
fun LuxuryImage(
    imageUrl: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val context = LocalContext.current
    val imageLoader = rememberSafeImageLoader(context)

    Box(
        modifier = modifier.background(LuxuryDarkGrey),
        contentAlignment = Alignment.Center
    ) {
        SubcomposeAsyncImage(
            model = ImageRequest.Builder(context)
                .data(imageUrl)
                .crossfade(true)
                .build(),
            imageLoader = imageLoader,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = Modifier.fillMaxSize(),
            loading = {
                LuxuryFallbackSkeleton()
            },
            error = {
                LuxuryFallbackSkeleton()
            }
        )
    }
}

@Composable
fun LuxuryFallbackSkeleton() {
    val infiniteTransition = rememberInfiniteTransition(label = "luxury_glow")
    
    // Smooth breathing transition for the metallic gold shine
    val alphaAnim by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.75f,
        animationSpec = infiniteTransitionSpec(),
        label = "gold_glow"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(LuxuryCharcoal, LuxuryBlack),
                    center = Offset.Unspecified,
                    radius = 350f
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize(0.6f)) {
            val width = size.width
            val height = size.height
            val cx = width / 2f
            val cy = height / 2f
            
            val luxuryGoldWithAlpha = LuxuryGold.copy(alpha = alphaAnim)
            val luxuryGoldMutedWithAlpha = LuxuryGoldMuted.copy(alpha = alphaAnim * 0.7f)

            // Draw a high-society geometrically flawless jewel diamond wireframe
            val topY = cy - height * 0.35f
            val midY = cy - height * 0.12f
            val bottomY = cy + height * 0.38f

            val leftX = cx - width * 0.38f
            val innerLeftX = cx - width * 0.16f
            val innerRightX = cx + width * 0.16f
            val rightX = cx + width * 0.38f

            // Upper crown paths
            val crownPath = Path().apply {
                moveTo(innerLeftX, topY)
                lineTo(innerRightX, topY)
                lineTo(rightX, midY)
                lineTo(leftX, midY)
                close()
            }
            drawPath(
                path = crownPath,
                color = luxuryGoldMutedWithAlpha,
                style = Stroke(width = 1.5f)
            )

            // Facet splits
            drawLine(
                color = luxuryGoldWithAlpha,
                start = Offset(innerLeftX, topY),
                end = Offset(leftX, midY),
                strokeWidth = 1.5f
            )
            drawLine(
                color = luxuryGoldWithAlpha,
                start = Offset(innerRightX, topY),
                end = Offset(rightX, midY),
                strokeWidth = 1.5f
            )
            drawLine(
                color = luxuryGoldWithAlpha,
                start = Offset(innerLeftX, topY),
                end = Offset(innerLeftX, midY),
                strokeWidth = 1.5f
            )
            drawLine(
                color = luxuryGoldWithAlpha,
                start = Offset(innerRightX, topY),
                end = Offset(innerRightX, midY),
                strokeWidth = 1.5f
            )

            // Pavilion lines joining at bottom apex point
            val apex = Offset(cx, bottomY)
            drawLine(
                color = luxuryGoldWithAlpha,
                start = Offset(leftX, midY),
                end = apex,
                strokeWidth = 2f
            )
            drawLine(
                color = luxuryGoldWithAlpha,
                start = Offset(innerLeftX, midY),
                end = apex,
                strokeWidth = 1.5f
            )
            drawLine(
                color = luxuryGoldWithAlpha,
                start = Offset(cx, midY),
                end = apex,
                strokeWidth = 2.5f
            )
            drawLine(
                color = luxuryGoldWithAlpha,
                start = Offset(innerRightX, midY),
                end = apex,
                strokeWidth = 1.5f
            )
            drawLine(
                color = luxuryGoldWithAlpha,
                start = Offset(rightX, midY),
                end = apex,
                strokeWidth = 2f
            )

            // Horizontal belt line
            drawLine(
                color = luxuryGoldWithAlpha,
                start = Offset(leftX, midY),
                end = Offset(rightX, midY),
                strokeWidth = 2f
            )
        }
    }
}

@Composable
fun infiniteTransitionSpec(): InfiniteRepeatableSpec<Float> {
    return infiniteRepeatable(
        animation = tween(durationMillis = 2000, easing = LinearEasing),
        repeatMode = RepeatMode.Reverse
    )
}
