package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LexiconTheme

@Composable
fun AuroraBackground(
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  val glass = LexiconTheme.glass
  val infinite = rememberInfiniteTransition(label = "aurora_orbs")

  val drift1 by infinite.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 16000, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "orb1_drift",
  )

  val drift2 by infinite.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 20000, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "orb2_drift",
  )

  val drift3 by infinite.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 24000, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "orb3_drift",
  )

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(
        Brush.linearGradient(
          colors = listOf(glass.baseBackground, glass.gradientMid, glass.gradientEnd),
        )
      )
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height

      // Floating cyan orb (top-left)
      val c1 = Offset(w * (0.08f + drift1 * 0.14f), h * (0.08f + drift1 * 0.08f))
      val r1 = maxOf(w, h) * 0.48f
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(glass.orbCyan, Color.Transparent),
          center = c1,
          radius = r1,
        ),
        radius = r1,
        center = c1,
      )

      // Floating violet orb (mid-right)
      val c2 = Offset(w * (0.92f - drift2 * 0.12f), h * (0.28f + drift2 * 0.14f))
      val r2 = maxOf(w, h) * 0.52f
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(glass.orbViolet, Color.Transparent),
          center = c2,
          radius = r2,
        ),
        radius = r2,
        center = c2,
      )

      // Floating emerald orb (bottom-center)
      val c3 = Offset(w * (0.38f + drift3 * 0.22f), h * (0.90f - drift3 * 0.09f))
      val r3 = maxOf(w, h) * 0.45f
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(glass.orbEmerald, Color.Transparent),
          center = c3,
          radius = r3,
        ),
        radius = r3,
        center = c3,
      )

      // Subtle futuristic grid overlay
      val step = 46.dp.toPx()
      var x = 0f
      while (x <= w) {
        drawLine(
          color = glass.gridLine,
          start = Offset(x, 0f),
          end = Offset(x, h),
          strokeWidth = 1f,
        )
        x += step
      }
      var y = 0f
      while (y <= h) {
        drawLine(
          color = glass.gridLine,
          start = Offset(0f, y),
          end = Offset(w, y),
          strokeWidth = 1f,
        )
        y += step
      }
    }

    content()
  }
}
