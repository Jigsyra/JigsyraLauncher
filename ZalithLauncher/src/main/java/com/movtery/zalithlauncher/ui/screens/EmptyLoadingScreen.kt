package com.movtery.zalithlauncher.ui.screens

import com.movtery.zalithlauncher.ui.components.easedColorStops
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.R

/**
 * 现代加载动画：呼吸的徽标 + 旋转的渐变弧环 + 柔和光晕，整体淡入。
 */
@Composable
fun EmptyLoadingScreen(
    modifier: Modifier = Modifier,
) {
    val label = stringResource(R.string.generic_loading)
    val primary = MaterialTheme.colorScheme.primary
    val tertiary = MaterialTheme.colorScheme.tertiary

    val fade = remember { Animatable(0f) }
    LaunchedEffect(Unit) { fade.animateTo(1f, tween(350, easing = FastOutSlowInEasing)) }

    val transition = rememberInfiniteTransition(label = "loading")
    val angle by transition.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing)),
        label = "angle"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.92f, targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { alpha = fade.value }
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        //柔和光晕
        Canvas(Modifier.size(220.dp).scale(pulse)) {
            drawCircle(
                brush = Brush.radialGradient(*easedColorStops(primary.copy(alpha = 0.22f), Color.Transparent)),
            )
        }
        //旋转渐变弧环
        Canvas(Modifier.size(112.dp).rotate(angle)) {
            val stroke = 5.dp.toPx()
            drawArc(
                brush = Brush.sweepGradient(listOf(Color.Transparent, tertiary, primary)),
                startAngle = 0f,
                sweepAngle = 300f,
                useCenter = false,
                topLeft = Offset(stroke / 2, stroke / 2),
                size = Size(size.width - stroke, size.height - stroke),
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        //徽标
        Image(
            modifier = Modifier.size(56.dp).scale(pulse),
            painter = painterResource(R.drawable.img_launcher),
            contentDescription = null
        )
    }
}
