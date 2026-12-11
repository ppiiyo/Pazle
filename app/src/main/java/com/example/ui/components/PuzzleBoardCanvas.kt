package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.engine.PuzzleEngine
import com.example.model.BlockColor
import com.example.model.BlockShape
import com.example.model.BoardCell
import com.example.model.CellKind
import com.example.model.PuzzleTheme
import com.example.model.TilePalette
import com.example.ui.ClearBurstEvent
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

data class BoardMetrics(
  val boardTopLeftInRoot: Offset = Offset.Zero,
  val gridOriginInRoot: Offset = Offset.Zero,
  val cellSizePx: Float = 0f,
  val gapPx: Float = 0f,
  val stepPx: Float = 0f,
) {
  val isValid: Boolean get() = cellSizePx > 0f && stepPx > 0f
}

private data class BurstShard(
  val startX: Float,
  val startY: Float,
  val vx: Float,
  val vy: Float,
  val size: Float,
  val spin: Float,
  val color: Color,
)

@Composable
fun PuzzleBoardCanvas(
  board: List<List<BoardCell?>>,
  theme: PuzzleTheme,
  ghostShape: BlockShape?,
  ghostColor: BlockColor?,
  ghostIsPrism: Boolean,
  ghostAnchor: Pair<Int, Int>?,
  clearPreview: PuzzleEngine.ClearPreview,
  burstEvent: ClearBurstEvent?,
  feverActive: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val infiniteTransition = rememberInfiniteTransition(label = "board_pulse")
  val pulseAlpha by infiniteTransition.animateFloat(
    initialValue = 0.38f,
    targetValue = 0.85f,
    animationSpec = infiniteRepeatable(
      animation = tween(480, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "pulse_alpha",
  )

  val gemShimmer by infiniteTransition.animateFloat(
    initialValue = 0.82f,
    targetValue = 1.0f,
    animationSpec = infiniteRepeatable(
      animation = tween(1400, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "gem_shimmer",
  )

  // Frame-synced pop-in animation for newly placed tiles
  var animFrameMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
  val hasRecentPlacements = remember(board) {
    val now = System.currentTimeMillis()
    board.any { row -> row.any { cell -> cell != null && cell.placedAtMs > 0L && (now - cell.placedAtMs) < 350L } }
  }
  LaunchedEffect(board, hasRecentPlacements) {
    if (hasRecentPlacements) {
      val start = System.currentTimeMillis()
      while (System.currentTimeMillis() - start < 320L) {
        withFrameMillis { animFrameMs = System.currentTimeMillis() }
      }
      animFrameMs = System.currentTimeMillis()
    }
  }

  val burstProgress = remember { Animatable(1f) }
  val shards = remember(burstEvent?.id) {
    if (burstEvent == null) {
      emptyList()
    } else {
      val rng = Random(burstEvent.id)
      burstEvent.cells.flatMap { cell ->
        val palette = theme.tilePalettes[cell.color] ?: theme.tilePalettes.values.first()
        List(5) {
          val angle = rng.nextDouble(0.0, Math.PI * 2.0)
          val speed = rng.nextFloat() * 1.7f + 0.65f
          BurstShard(
            startX = cell.col + 0.5f,
            startY = cell.row + 0.5f,
            vx = (cos(angle) * speed).toFloat(),
            vy = (sin(angle) * speed).toFloat(),
            size = rng.nextFloat() * 0.20f + 0.12f,
            spin = (rng.nextFloat() - 0.5f) * 320f,
            color = when (it % 3) {
              0 -> palette.fill
              1 -> palette.highlight
              else -> palette.core
            },
          )
        }
      }
    }
  }

  val burstCenter = remember(burstEvent?.id) {
    if (burstEvent == null || burstEvent.cells.isEmpty()) {
      Offset(4.5f, 4.5f)
    } else {
      val avgCol = burstEvent.cells.map { it.col + 0.5f }.average().toFloat()
      val avgRow = burstEvent.cells.map { it.row + 0.5f }.average().toFloat()
      Offset(avgCol, avgRow)
    }
  }

  LaunchedEffect(burstEvent?.id) {
    if (burstEvent != null) {
      burstProgress.snapTo(0f)
      burstProgress.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 540, easing = FastOutSlowInEasing),
      )
    }
  }

  Box(modifier = modifier) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val outerPad = 8.dp.toPx()
      val gap = 3.5.dp.toPx()
      val available = (size.minDimension - outerPad * 2f).coerceAtLeast(0f)
      if (available <= 0f) return@Canvas
      val cellSize = ((available - gap * (PuzzleEngine.GRID_SIZE - 1)) / PuzzleEngine.GRID_SIZE).coerceAtLeast(1f)
      val step = cellSize + gap
      val slotCorner = (cellSize * 0.28f).coerceAtLeast(4.dp.toPx())

      // Outer sculpted tray frame (with Fever aura when active)
      drawRoundRect(
        color = theme.boardContainer,
        topLeft = Offset.Zero,
        size = size,
        cornerRadius = CornerRadius(22.dp.toPx(), 22.dp.toPx()),
      )
      if (feverActive) {
        drawRoundRect(
          color = theme.clearGlow.copy(alpha = 0.45f * pulseAlpha),
          topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
          size = Size(size.width - 2.dp.toPx(), size.height - 2.dp.toPx()),
          cornerRadius = CornerRadius(22.dp.toPx(), 22.dp.toPx()),
          style = Stroke(width = 2.5.dp.toPx()),
        )
      }

      // Draw 3x3 alternating chamber slots first
      for (r in 0 until PuzzleEngine.GRID_SIZE) {
        for (c in 0 until PuzzleEngine.GRID_SIZE) {
          val x = outerPad + c * step
          val y = outerPad + r * step
          val isAltChamber = ((r / 3) + (c / 3)) % 2 == 1
          drawRoundRect(
            color = if (isAltChamber) theme.boardSlotAlt else theme.boardSlot,
            topLeft = Offset(x, y),
            size = Size(cellSize, cellSize),
            cornerRadius = CornerRadius(slotCorner, slotCorner),
          )
          drawRoundRect(
            color = theme.boardSlotBorder.copy(alpha = 0.35f),
            topLeft = Offset(x, y),
            size = Size(cellSize, cellSize),
            cornerRadius = CornerRadius(slotCorner, slotCorner),
            style = Stroke(width = 0.8.dp.toPx()),
          )
        }
      }

      // Highlight full rows, columns, 3x3 chambers, or Prism Blast zones about to clear
      if (clearPreview.hasClears) {
        clearPreview.rows.forEach { r ->
          val y = outerPad + r * step - gap * 0.35f
          drawRoundRect(
            color = theme.clearGlow.copy(alpha = 0.28f * pulseAlpha),
            topLeft = Offset(outerPad - gap * 0.35f, y),
            size = Size(available + gap * 0.7f, cellSize + gap * 0.7f),
            cornerRadius = CornerRadius(slotCorner, slotCorner),
          )
        }
        clearPreview.cols.forEach { c ->
          val x = outerPad + c * step - gap * 0.35f
          drawRoundRect(
            color = theme.clearGlow.copy(alpha = 0.28f * pulseAlpha),
            topLeft = Offset(x, outerPad - gap * 0.35f),
            size = Size(cellSize + gap * 0.7f, available + gap * 0.7f),
            cornerRadius = CornerRadius(slotCorner, slotCorner),
          )
        }
        clearPreview.chambers.forEach { ch ->
          val startR = (ch / 3) * 3
          val startC = (ch % 3) * 3
          val x = outerPad + startC * step - gap * 0.35f
          val y = outerPad + startR * step - gap * 0.35f
          val chamberSpan = cellSize * 3f + gap * 2f + gap * 0.7f
          drawRoundRect(
            color = theme.clearGlow.copy(alpha = 0.28f * pulseAlpha),
            topLeft = Offset(x, y),
            size = Size(chamberSpan, chamberSpan),
            cornerRadius = CornerRadius(slotCorner * 1.4f, slotCorner * 1.4f),
          )
        }
        clearPreview.prismCells.forEach { (r, c) ->
          val x = outerPad + c * step
          val y = outerPad + r * step
          drawRoundRect(
            color = theme.clearGlow.copy(alpha = 0.38f * pulseAlpha),
            topLeft = Offset(x, y),
            size = Size(cellSize, cellSize),
            cornerRadius = CornerRadius(slotCorner, slotCorner),
          )
        }
      }

      // Organic same-color mosaic bridges between adjacent normal gems
      for (r in 0 until PuzzleEngine.GRID_SIZE) {
        for (c in 0 until PuzzleEngine.GRID_SIZE) {
          val cell = board[r][c] ?: continue
          if (cell.kind != CellKind.NORMAL) continue
          val palette = theme.tilePalettes[cell.color] ?: continue
          val x = outerPad + c * step
          val y = outerPad + r * step
          if (c + 1 < PuzzleEngine.GRID_SIZE) {
            val right = board[r][c + 1]
            if (right != null && right.kind == CellKind.NORMAL && right.color == cell.color) {
              drawRect(
                color = palette.fill.copy(alpha = 0.85f),
                topLeft = Offset(x + cellSize * 0.65f, y + cellSize * 0.24f),
                size = Size(gap + cellSize * 0.70f, cellSize * 0.52f),
              )
            }
          }
          if (r + 1 < PuzzleEngine.GRID_SIZE) {
            val down = board[r + 1][c]
            if (down != null && down.kind == CellKind.NORMAL && down.color == cell.color) {
              drawRect(
                color = palette.fill.copy(alpha = 0.85f),
                topLeft = Offset(x + cellSize * 0.24f, y + cellSize * 0.65f),
                size = Size(cellSize * 0.52f, gap + cellSize * 0.70f),
              )
            }
          }
        }
      }

      val ghostCells: Set<Pair<Int, Int>> = if (ghostShape != null && ghostAnchor != null) {
        if (ghostIsPrism) {
          setOf(ghostAnchor)
        } else {
          ghostShape.cells.map { (ghostAnchor.first + it.row) to (ghostAnchor.second + it.col) }.toSet()
        }
      } else {
        emptySet()
      }

      // Draw placed sculpted gems & ghost previews
      for (r in 0 until PuzzleEngine.GRID_SIZE) {
        for (c in 0 until PuzzleEngine.GRID_SIZE) {
          val x = outerPad + c * step
          val y = outerPad + r * step
          val cellTopLeft = Offset(x, y)
          val occupied = board[r][c]
          val ch = PuzzleEngine.chamberIndex(r, c)
          val inClearPreview = r in clearPreview.rows ||
            c in clearPreview.cols ||
            ch in clearPreview.chambers ||
            (r to c) in clearPreview.prismCells

          if (occupied != null) {
            val palette = theme.tilePalettes[occupied.color] ?: theme.tilePalettes.values.first()
            val ageMs = if (occupied.placedAtMs > 0L) (animFrameMs - occupied.placedAtMs).coerceAtLeast(0L) else 999L
            val popScale = if (ageMs < 240L) {
              val p = ageMs / 240f
              // Spring overshoot curve: 0.6 -> 1.09 -> 1.0
              if (p < 0.65f) {
                0.60f + (p / 0.65f) * 0.49f
              } else {
                1.09f - ((p - 0.65f) / 0.35f) * 0.09f
              }
            } else {
              1f
            }
            val scaledSize = cellSize * popScale
            val offsetAdj = (cellSize - scaledSize) / 2f

            drawSculptedGemTile(
              topLeft = Offset(x + offsetAdj, y + offsetAdj),
              tileSize = scaledSize,
              palette = palette,
              kind = occupied.kind,
              iceHits = occupied.iceHits,
              shimmer = gemShimmer,
              alpha = if (inClearPreview) 0.94f else 1f,
            )

            if (inClearPreview) {
              drawRoundRect(
                color = theme.clearGlow.copy(alpha = 0.65f * pulseAlpha),
                topLeft = cellTopLeft,
                size = Size(cellSize, cellSize),
                cornerRadius = CornerRadius(slotCorner, slotCorner),
                style = Stroke(width = 2.dp.toPx()),
              )
            }
          } else if ((r to c) in ghostCells && ghostColor != null) {
            val palette = theme.tilePalettes[ghostColor] ?: theme.tilePalettes.values.first()
            drawSculptedGemTile(
              topLeft = cellTopLeft,
              tileSize = cellSize,
              palette = palette,
              isPrism = ghostIsPrism,
              alpha = 0.46f,
            )
            drawRoundRect(
              color = palette.highlight.copy(alpha = 0.85f),
              topLeft = cellTopLeft,
              size = Size(cellSize, cellSize),
              cornerRadius = CornerRadius(slotCorner, slotCorner),
              style = Stroke(width = 1.6.dp.toPx()),
            )
          }
        }
      }

      // Draw expanding shockwave ring + faceted shard burst on clear
      val t = burstProgress.value
      if (t < 1f && burstEvent != null) {
        val flashAlpha = (1f - t) * 0.42f
        burstEvent.rows.forEach { r ->
          val y = outerPad + r * step
          drawRoundRect(
            color = theme.clearGlow.copy(alpha = flashAlpha),
            topLeft = Offset(outerPad, y),
            size = Size(available, cellSize),
            cornerRadius = CornerRadius(slotCorner, slotCorner),
          )
        }
        burstEvent.cols.forEach { c ->
          val x = outerPad + c * step
          drawRoundRect(
            color = theme.clearGlow.copy(alpha = flashAlpha),
            topLeft = Offset(x, outerPad),
            size = Size(cellSize, available),
            cornerRadius = CornerRadius(slotCorner, slotCorner),
          )
        }
        burstEvent.chambers.forEach { ch ->
          val startR = (ch / 3) * 3
          val startC = (ch % 3) * 3
          val x = outerPad + startC * step
          val y = outerPad + startR * step
          val span = cellSize * 3f + gap * 2f
          drawRoundRect(
            color = theme.clearGlow.copy(alpha = flashAlpha),
            topLeft = Offset(x, y),
            size = Size(span, span),
            cornerRadius = CornerRadius(slotCorner * 1.4f, slotCorner * 1.4f),
          )
        }

        // Expanding radial shockwave ring
        val ringCenter = Offset(
          outerPad + burstCenter.x * step,
          outerPad + burstCenter.y * step,
        )
        val maxRingR = available * 0.58f
        drawCircle(
          color = theme.clearGlow.copy(alpha = (1f - t) * 0.55f),
          radius = maxRingR * t,
          center = ringCenter,
          style = Stroke(width = ((1f - t) * 5.dp.toPx()).coerceAtLeast(1f)),
        )

        val fade = (1f - t).coerceIn(0f, 1f)
        shards.forEach { shard ->
          val px = outerPad + (shard.startX + shard.vx * t * 1.5f) * step
          val py = outerPad + (shard.startY + shard.vy * t * 1.5f + t * t * 0.9f) * step
          val half = shard.size * cellSize * (1f - t * 0.35f)
          rotate(degrees = shard.spin * t, pivot = Offset(px, py)) {
            val diamond = Path().apply {
              moveTo(px, py - half)
              lineTo(px + half * 0.78f, py)
              lineTo(px, py + half)
              lineTo(px - half * 0.78f, py)
              close()
            }
            drawPath(path = diamond, color = shard.color.copy(alpha = fade))
          }
        }
      }
    }
  }
}

@Composable
fun PieceShapePreview(
  shape: BlockShape,
  color: BlockColor,
  theme: PuzzleTheme,
  cellSize: Dp,
  gap: Dp = 2.dp,
  isPrismBomb: Boolean = false,
  alpha: Float = 1f,
  modifier: Modifier = Modifier,
) {
  val palette = theme.tilePalettes[color] ?: theme.tilePalettes.values.first()
  val totalW = cellSize * shape.cols + gap * (shape.cols - 1).coerceAtLeast(0)
  val totalH = cellSize * shape.rows + gap * (shape.rows - 1).coerceAtLeast(0)

  Canvas(modifier = modifier.size(width = totalW, height = totalH)) {
    val cellPx = cellSize.toPx()
    val gapPx = gap.toPx()
    val step = cellPx + gapPx
    shape.cells.forEach { cell ->
      drawSculptedGemTile(
        topLeft = Offset(cell.col * step, cell.row * step),
        tileSize = cellPx,
        palette = palette,
        isPrism = isPrismBomb,
        alpha = alpha,
      )
    }
  }
}

fun DrawScope.drawSculptedGemTile(
  topLeft: Offset,
  tileSize: Float,
  palette: TilePalette,
  kind: CellKind = CellKind.NORMAL,
  iceHits: Int = 0,
  isPrism: Boolean = false,
  shimmer: Float = 1f,
  alpha: Float = 1f,
) {
  if (tileSize <= 1f) return
  val corner = (tileSize * 0.32f).coerceAtLeast(3.dp.toPx())
  val depth = (tileSize * 0.11f).coerceAtLeast(2.dp.toPx())

  // Soft contact shadow lip underneath cushion pebble
  drawRoundRect(
    color = palette.shadow.copy(alpha = 0.92f * alpha),
    topLeft = topLeft,
    size = Size(tileSize, tileSize),
    cornerRadius = CornerRadius(corner, corner),
  )

  val bodyHeight = (tileSize - depth * 0.75f).coerceAtLeast(1f)
  val bodyBrush = if (isPrism) {
    Brush.linearGradient(
      colors = listOf(
        Color(0xFFFF7A85).copy(alpha = alpha),
        Color(0xFFFFCF5C).copy(alpha = alpha),
        Color(0xFF4BE0C4).copy(alpha = alpha),
        Color(0xFF8A7BFF).copy(alpha = alpha),
      ),
      start = topLeft,
      end = Offset(topLeft.x + tileSize, topLeft.y + bodyHeight),
    )
  } else if (kind == CellKind.GOLDEN_TARGET) {
    Brush.verticalGradient(
      colors = listOf(
        Color(0xFFFFEA8A).copy(alpha = alpha),
        Color(0xFFF3B32A).copy(alpha = alpha),
        Color(0xFFC27F0C).copy(alpha = alpha),
      ),
      startY = topLeft.y,
      endY = topLeft.y + bodyHeight,
    )
  } else {
    Brush.verticalGradient(
      colors = listOf(
        palette.highlight.copy(alpha = alpha),
        palette.fill.copy(alpha = alpha),
      ),
      startY = topLeft.y,
      endY = topLeft.y + bodyHeight,
    )
  }

  // Sculpted cushion body
  drawRoundRect(
    brush = bodyBrush,
    topLeft = topLeft,
    size = Size(tileSize, bodyHeight),
    cornerRadius = CornerRadius(corner, corner),
  )

  // Center faceted gem heart / motif
  val cx = topLeft.x + tileSize * 0.5f
  val cy = topLeft.y + bodyHeight * 0.5f
  val r = tileSize * 0.22f

  if (isPrism) {
    val star = Path().apply {
      moveTo(cx, cy - r * 1.4f)
      lineTo(cx + r * 0.45f, cy - r * 0.45f)
      lineTo(cx + r * 1.4f, cy)
      lineTo(cx + r * 0.45f, cy + r * 0.45f)
      lineTo(cx, cy + r * 1.4f)
      lineTo(cx - r * 0.45f, cy + r * 0.45f)
      lineTo(cx - r * 1.4f, cy)
      lineTo(cx - r * 0.45f, cy - r * 0.45f)
      close()
    }
    drawPath(star, color = Color.White.copy(alpha = 0.92f * alpha))
  } else if (kind == CellKind.GOLDEN_TARGET) {
    val star = Path().apply {
      moveTo(cx, cy - r * 1.35f)
      lineTo(cx + r * 0.42f, cy - r * 0.42f)
      lineTo(cx + r * 1.35f, cy)
      lineTo(cx + r * 0.42f, cy + r * 0.42f)
      lineTo(cx, cy + r * 1.35f)
      lineTo(cx - r * 0.42f, cy + r * 0.42f)
      lineTo(cx - r * 1.35f, cy)
      lineTo(cx - r * 0.42f, cy - r * 0.42f)
      close()
    }
    drawPath(star, color = Color(0xFFFFFAE0).copy(alpha = 0.95f * shimmer * alpha))
    drawRoundRect(
      color = Color(0xFFFFE580).copy(alpha = 0.85f * shimmer * alpha),
      topLeft = topLeft,
      size = Size(tileSize, bodyHeight),
      cornerRadius = CornerRadius(corner, corner),
      style = Stroke(width = (tileSize * 0.08f).coerceAtLeast(1.5.dp.toPx())),
    )
  } else {
    val diamond = Path().apply {
      moveTo(cx, cy - r)
      lineTo(cx + r, cy)
      lineTo(cx, cy + r)
      lineTo(cx - r, cy)
      close()
    }
    drawPath(
      path = diamond,
      color = palette.core.copy(alpha = 0.44f * alpha),
    )
    // Glossy specular dot
    drawCircle(
      color = Color.White.copy(alpha = 0.55f * alpha),
      radius = (tileSize * 0.08f).coerceAtLeast(1.5f),
      center = Offset(topLeft.x + tileSize * 0.28f, topLeft.y + bodyHeight * 0.26f),
    )
  }

  // Frosted ice shell overlay for Campaign frozen tiles
  if (kind == CellKind.FROZEN) {
    val frostAlpha = if (iceHits >= 2) 0.72f else 0.48f
    drawRoundRect(
      color = Color(0xFFD6F4FF).copy(alpha = frostAlpha * alpha),
      topLeft = topLeft,
      size = Size(tileSize, bodyHeight),
      cornerRadius = CornerRadius(corner, corner),
    )
    drawRoundRect(
      color = Color(0xFFFFFFFF).copy(alpha = 0.85f * alpha),
      topLeft = topLeft,
      size = Size(tileSize, bodyHeight),
      cornerRadius = CornerRadius(corner, corner),
      style = Stroke(width = (if (iceHits >= 2) 2.2.dp else 1.4.dp).toPx()),
    )
    // Crystal slash lines
    drawLine(
      color = Color.White.copy(alpha = 0.85f * alpha),
      start = Offset(topLeft.x + tileSize * 0.22f, topLeft.y + bodyHeight * 0.25f),
      end = Offset(topLeft.x + tileSize * 0.55f, topLeft.y + bodyHeight * 0.58f),
      strokeWidth = 1.6.dp.toPx(),
    )
    if (iceHits >= 2) {
      drawLine(
        color = Color.White.copy(alpha = 0.85f * alpha),
        start = Offset(topLeft.x + tileSize * 0.72f, topLeft.y + bodyHeight * 0.26f),
        end = Offset(topLeft.x + tileSize * 0.35f, topLeft.y + bodyHeight * 0.74f),
        strokeWidth = 1.6.dp.toPx(),
      )
    }
  }
}

fun computeBoardMetrics(
  boardBoundsInRoot: Rect,
  outerPadPx: Float,
  gapPx: Float,
): BoardMetrics {
  if (boardBoundsInRoot.width <= 0f) return BoardMetrics()
  val available = (boardBoundsInRoot.width - outerPadPx * 2f).coerceAtLeast(0f)
  val cellSize = ((available - gapPx * (PuzzleEngine.GRID_SIZE - 1)) / PuzzleEngine.GRID_SIZE).coerceAtLeast(1f)
  val step = cellSize + gapPx
  return BoardMetrics(
    boardTopLeftInRoot = boardBoundsInRoot.topLeft,
    gridOriginInRoot = Offset(
      boardBoundsInRoot.left + outerPadPx,
      boardBoundsInRoot.top + outerPadPx,
    ),
    cellSizePx = cellSize,
    gapPx = gapPx,
    stepPx = step,
  )
}
