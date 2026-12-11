package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.model.PuzzleTheme
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AmbientMosaicBackground(
  theme: PuzzleTheme,
  feverActive: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val transition = rememberInfiniteTransition(label = "ambient_bg")
  val phase by transition.animateFloat(
    initialValue = 0f,
    targetValue = (Math.PI * 2.0).toFloat(),
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 16000, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "ambient_phase",
  )

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(Brush.verticalGradient(listOf(theme.bgTop, theme.bgBottom))),
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val orbAlpha = if (feverActive) 0.18f else 0.09f
      val orbColor = if (feverActive) theme.clearGlow else theme.ambientOrb

      val cx1 = size.width * (0.18f + 0.06f * cos(phase))
      val cy1 = size.height * (0.16f + 0.04f * sin(phase))
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(orbColor.copy(alpha = orbAlpha), orbColor.copy(alpha = 0f)),
          center = Offset(cx1, cy1),
          radius = size.minDimension * 0.45f,
        ),
        radius = size.minDimension * 0.45f,
        center = Offset(cx1, cy1),
      )

      val cx2 = size.width * (0.85f + 0.05f * sin(phase * 0.8f))
      val cy2 = size.height * (0.72f + 0.05f * cos(phase * 0.8f))
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(theme.accent.copy(alpha = orbAlpha * 0.85f), theme.accent.copy(alpha = 0f)),
          center = Offset(cx2, cy2),
          radius = size.minDimension * 0.42f,
        ),
        radius = size.minDimension * 0.42f,
        center = Offset(cx2, cy2),
      )

      // Subtle architectural ring motif
      drawCircle(
        color = theme.boardSlotBorder.copy(alpha = 0.14f),
        radius = size.minDimension * 0.34f,
        center = Offset(size.width * 0.92f, size.height * 0.14f),
        style = Stroke(width = 1.5.dp.toPx()),
      )
      drawCircle(
        color = theme.boardSlotBorder.copy(alpha = 0.10f),
        radius = size.minDimension * 0.22f,
        center = Offset(size.width * 0.08f, size.height * 0.82f),
        style = Stroke(width = 1.5.dp.toPx()),
      )
    }
  }
}
