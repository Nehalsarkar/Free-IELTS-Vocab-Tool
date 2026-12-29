package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LexiconTheme
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.VioletGlow

@Composable
fun GlassPanel(
  modifier: Modifier = Modifier,
  shape: Shape = RoundedCornerShape(24.dp),
  strong: Boolean = false,
  isFinished: Boolean = false,
  borderOverride: Color? = null,
  content: @Composable BoxScope.() -> Unit,
) {
  val glass = LexiconTheme.glass
  val fillBrush = when {
    isFinished -> Brush.linearGradient(
      colors = listOf(glass.finishedCardFillStart, glass.finishedCardFillEnd)
    )
    strong -> Brush.verticalGradient(
      colors = listOf(glass.glassFillStrong, glass.glassFillStrong.copy(alpha = (glass.glassFillStrong.alpha * 0.92f).coerceAtLeast(0.45f)))
    )
    else -> Brush.verticalGradient(
      colors = listOf(glass.glassFillElevated, glass.glassFill)
    )
  }
  val borderColor = borderOverride ?: if (isFinished) glass.finishedBorder else glass.glassBorder

  Box(
    modifier = modifier
      .clip(shape)
      .background(fillBrush)
      .border(width = 1.dp, color = borderColor, shape = shape),
    content = content,
  )
}

@Composable
fun MasteryProgressRing(
  progress: Float,
  percent: Int,
  modifier: Modifier = Modifier,
  size: Dp = 80.dp,
  strokeWidth: Dp = 7.dp,
) {
  val animatedProgress by animateFloatAsState(
    targetValue = progress.coerceIn(0f, 1f),
    animationSpec = tween(durationMillis = 550),
    label = "mastery_ring",
  )

  Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.size(size)) {
      val strokePx = strokeWidth.toPx()
      drawArc(
        color = Color.White.copy(alpha = 0.12f),
        startAngle = 0f,
        sweepAngle = 360f,
        useCenter = false,
        style = Stroke(width = strokePx, cap = StrokeCap.Round),
      )
      drawArc(
        brush = Brush.sweepGradient(
          colors = listOf(CyanGlow, VioletGlow, EmeraldGlow, CyanGlow)
        ),
        startAngle = -90f,
        sweepAngle = 360f * animatedProgress,
        useCenter = false,
        style = Stroke(width = strokePx, cap = StrokeCap.Round),
      )
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(
        text = "$percent%",
        fontFamily = JetBrainsMonoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        color = TextPrimary,
      )
      Text(
        text = "DONE",
        style = MaterialTheme.typography.labelSmall,
        color = TextMuted,
        fontSize = 9.sp,
      )
    }
  }
}

@Composable
fun VoiceWaveform(
  isSpeaking: Boolean,
  color: Color,
  modifier: Modifier = Modifier,
) {
  if (!isSpeaking) {
    Row(
      modifier = modifier.height(16.dp),
      horizontalArrangement = Arrangement.spacedBy(2.5.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      repeat(3) { idx ->
        Box(
          modifier = Modifier
            .width(3.dp)
            .height(if (idx == 1) 12.dp else 7.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(color.copy(alpha = 0.85f))
        )
      }
    }
    return
  }

  val transition = rememberInfiniteTransition(label = "voice_wave")
  val h1 by transition.animateFloat(
    initialValue = 5f,
    targetValue = 16f,
    animationSpec = infiniteRepeatable(tween(420, easing = LinearEasing), RepeatMode.Reverse),
    label = "bar1",
  )
  val h2 by transition.animateFloat(
    initialValue = 15f,
    targetValue = 6f,
    animationSpec = infiniteRepeatable(tween(380, easing = LinearEasing), RepeatMode.Reverse),
    label = "bar2",
  )
  val h3 by transition.animateFloat(
    initialValue = 6f,
    targetValue = 14f,
    animationSpec = infiniteRepeatable(tween(480, easing = LinearEasing), RepeatMode.Reverse),
    label = "bar3",
  )

  Row(
    modifier = modifier.height(16.dp),
    horizontalArrangement = Arrangement.spacedBy(2.5.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    listOf(h1, h2, h3).forEach { height ->
      Box(
        modifier = Modifier
          .width(3.dp)
          .height(height.dp)
          .clip(RoundedCornerShape(999.dp))
          .background(color)
      )
    }
  }
}

fun neonTextBrush(): Brush =
  Brush.linearGradient(
    colors = listOf(Color(0xFFE0F2FE), CyanGlow, VioletGlow)
  )
