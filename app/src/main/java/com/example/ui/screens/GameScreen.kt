package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.data.PuzzleCatalog
import com.example.engine.PuzzleEngine
import com.example.model.BoardCell
import com.example.model.GameMode
import com.example.model.LevelObjective
import com.example.model.TrayPiece
import com.example.ui.PuzzleUiState
import com.example.ui.components.AmbientMosaicBackground
import com.example.ui.components.BoardMetrics
import com.example.ui.components.PieceShapePreview
import com.example.ui.components.PuzzleBoardCanvas
import com.example.ui.components.ShareHelper
import com.example.ui.components.computeBoardMetrics
import com.example.ui.components.drawSculptedGemTile
import com.example.ui.theme.LocalPuzzleTheme
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.hypot
import kotlin.math.roundToInt

private data class ActiveDrag(
  val trayIndex: Int, // -1 = Hold Pocket, 0..2 = Tray
  val piece: TrayPiece,
  val centerInRoot: Offset,
)

@Composable
fun GameScreen(
  uiState: PuzzleUiState,
  showPlayModeSwitcher: Boolean,
  onSelectPlayMode: (GameMode) -> Unit,
  onBackFromLevel: (() -> Unit)? = null,
  onNextLevel: ((Int) -> Unit)? = null,
  onPickup: () -> Unit,
  onCellHoverChanged: () -> Unit,
  onRotateTrayPiece: (Int) -> Unit,
  onSwapWithHold: (Int) -> Unit,
  onPlacePiece: (trayIndex: Int, row: Int, col: Int) -> Boolean,
  onRestart: () -> Unit,
  onToggleSound: () -> Unit,
  onOpenSettings: () -> Unit,
  modifier: Modifier = Modifier,
) {
  if (onBackFromLevel != null) {
    BackHandler(onBack = onBackFromLevel)
  }

  val theme = LocalPuzzleTheme.current
  val context = LocalContext.current
  val density = LocalDensity.current
  val session = uiState.currentSession
  val mode = uiState.activeMode
  val numberFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("ru-RU")) }

  var containerOriginInRoot by remember { mutableStateOf(Offset.Zero) }
  var boardBoundsInRoot by remember { mutableStateOf(Rect.Zero) }
  var holdBoundsInRoot by remember { mutableStateOf(Rect.Zero) }
  var activeDrag by remember { mutableStateOf<ActiveDrag?>(null) }
  var lastValidAnchor by remember { mutableStateOf<Pair<Int, Int>?>(null) }

  val boardOuterPadPx = with(density) { 8.dp.toPx() }
  val boardGapPx = with(density) { 3.5.dp.toPx() }
  val liftOffsetPx = with(density) { 82.dp.toPx() }
  val tapSlopPx = with(density) { 10.dp.toPx() }

  val metrics: BoardMetrics = remember(boardBoundsInRoot, boardOuterPadPx, boardGapPx) {
    computeBoardMetrics(boardBoundsInRoot, boardOuterPadPx, boardGapPx)
  }

  val isHoveringHold = remember(activeDrag, holdBoundsInRoot) {
    val drag = activeDrag ?: return@remember false
    if (drag.trayIndex == -1 || holdBoundsInRoot.isEmpty) return@remember false
    val fingerApprox = drag.centerInRoot + Offset(0f, liftOffsetPx)
    holdBoundsInRoot.inflate(16f).contains(fingerApprox) || holdBoundsInRoot.inflate(24f).contains(drag.centerInRoot)
  }

  val ghostAnchor: Pair<Int, Int>? = remember(activeDrag, metrics, session.board, isHoveringHold) {
    if (isHoveringHold) return@remember null
    val drag = activeDrag ?: return@remember null
    if (!metrics.isValid) return@remember null
    val pieceW = drag.piece.shape.cols * metrics.cellSizePx +
      (drag.piece.shape.cols - 1).coerceAtLeast(0) * metrics.gapPx
    val pieceH = drag.piece.shape.rows * metrics.cellSizePx +
      (drag.piece.shape.rows - 1).coerceAtLeast(0) * metrics.gapPx
    val topLeft = drag.centerInRoot - Offset(pieceW / 2f, pieceH / 2f)
    val col = ((topLeft.x - metrics.gridOriginInRoot.x) / metrics.stepPx).roundToInt()
    val row = ((topLeft.y - metrics.gridOriginInRoot.y) / metrics.stepPx).roundToInt()
    if (PuzzleEngine.canPlace(session.board, drag.piece.shape, row, col, drag.piece.isPrismBomb)) {
      row to col
    } else {
      null
    }
  }

  LaunchedEffect(ghostAnchor) {
    if (ghostAnchor != null && ghostAnchor != lastValidAnchor) {
      onCellHoverChanged()
    }
    lastValidAnchor = ghostAnchor
  }

  val clearPreview = remember(ghostAnchor, activeDrag, session.board) {
    val drag = activeDrag
    val anchor = ghostAnchor
    if (drag != null && anchor != null) {
      PuzzleEngine.findClearingPreview(
        board = session.board,
        shape = drag.piece.shape,
        anchorRow = anchor.first,
        anchorCol = anchor.second,
        isPrismBomb = drag.piece.isPrismBomb,
      )
    } else {
      PuzzleEngine.ClearPreview()
    }
  }

  val animatedScore by animateIntAsState(
    targetValue = session.score,
    animationSpec = tween(durationMillis = 280),
    label = "score_anim",
  )

  val dragScale by animateFloatAsState(
    targetValue = if (activeDrag != null) 1f else 0.72f,
    animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
    label = "drag_scale",
  )

  val popupAnim = remember { Animatable(0f) }
  LaunchedEffect(uiState.scorePopup?.id) {
    if (uiState.scorePopup != null) {
      popupAnim.snapTo(0f)
      popupAnim.animateTo(1f, tween(durationMillis = 1000, easing = FastOutSlowInEasing))
    }
  }

  val feverActive = (mode == GameMode.BLITZ && session.combo >= 2) || session.combo >= 3

  Box(
    modifier = modifier
      .fillMaxSize()
      .onGloballyPositioned { containerOriginInRoot = it.positionInRoot() },
    contentAlignment = Alignment.TopCenter,
  ) {
    AmbientMosaicBackground(theme = theme, feverActive = feverActive)

    Column(
      modifier = Modifier
        .fillMaxHeight()
        .widthIn(max = 560.dp)
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Top Studio Bar
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (onBackFromLevel != null) {
          Surface(
            shape = CircleShape,
            color = theme.surface,
            tonalElevation = 1.dp,
            modifier = Modifier
              .clip(CircleShape)
              .clickable(onClick = onBackFromLevel)
              .testTag("level_back_button"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "К уровням",
                tint = theme.accent,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = "Ур. ${uiState.activeLevel.id}: ${uiState.activeLevel.title}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = theme.textPrimary,
              )
            }
          }
        } else if (showPlayModeSwitcher) {
          // Segmented Play Mode Pill: Дзен 9x9 vs Блиц 90с
          Surface(
            shape = CircleShape,
            color = theme.surface,
            tonalElevation = 1.dp,
          ) {
            Row(
              modifier = Modifier.padding(3.dp),
              horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              ModePill(
                label = "Дзен",
                icon = Icons.Rounded.Spa,
                selected = mode == GameMode.ZEN,
                onClick = { onSelectPlayMode(GameMode.ZEN) },
                testTag = "mode_pill_zen",
              )
              ModePill(
                label = "Блиц 90с",
                icon = Icons.Rounded.Bolt,
                selected = mode == GameMode.BLITZ,
                onClick = { onSelectPlayMode(GameMode.BLITZ) },
                testTag = "mode_pill_blitz",
              )
            }
          }
        } else {
          Surface(
            shape = CircleShape,
            color = theme.surface,
            tonalElevation = 1.dp,
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.CalendarMonth,
                contentDescription = null,
                tint = theme.accent,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = "Расклад дня • ${session.dailyDate.asDisplayRu()}",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = theme.textPrimary,
              )
            }
          }
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(0.dp),
        ) {
          IconButton(
            onClick = {
              ShareHelper.shareScore(
                context = context,
                mode = mode,
                score = session.score,
                zones = session.zonesCleared,
                maxCombo = session.maxComboInGame,
                dailyStreak = uiState.progress.dailyStreak,
                dailyDate = session.dailyDate,
                levelId = uiState.activeLevel.id,
                earnedStars = session.levelEarnedStars,
                board = session.board,
              )
            },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("game_share_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Share,
              contentDescription = stringResource(R.string.cd_share_score),
              tint = theme.textSecondary,
            )
          }

          IconButton(
            onClick = onToggleSound,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("game_sound_button"),
          ) {
            Icon(
              imageVector = if (uiState.progress.soundEnabled) {
                Icons.AutoMirrored.Rounded.VolumeUp
              } else {
                Icons.AutoMirrored.Rounded.VolumeOff
              },
              contentDescription = stringResource(R.string.cd_sound_toggle),
              tint = if (uiState.progress.soundEnabled) theme.textPrimary else theme.textSecondary,
            )
          }

          IconButton(
            onClick = onRestart,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("game_restart_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = stringResource(R.string.cd_restart_game),
              tint = theme.textPrimary,
            )
          }

          IconButton(
            onClick = onOpenSettings,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("game_settings_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Settings,
              contentDescription = stringResource(R.string.cd_settings),
              tint = theme.textPrimary,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(4.dp))

      // Scoreboard & Mode-Specific HUD Card
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = theme.surface.copy(alpha = 0.94f),
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column {
              Text(
                text = stringResource(R.string.score_label),
                style = MaterialTheme.typography.labelSmall,
                color = theme.textSecondary,
              )
              Text(
                text = numberFormat.format(animatedScore),
                style = MaterialTheme.typography.displayMedium,
                color = theme.textPrimary,
                modifier = Modifier.testTag("score_value"),
              )
            }

            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              if (session.combo >= 2) {
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = theme.accent.copy(alpha = 0.16f),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.LocalFireDepartment,
                      contentDescription = null,
                      tint = theme.accent,
                      modifier = Modifier.size(16.dp),
                    )
                    Text(
                      text = if (feverActive) "×${session.combo} ОВЕРДРАЙВ" else "×${session.combo}",
                      style = MaterialTheme.typography.labelMedium,
                      fontWeight = FontWeight.Bold,
                      color = theme.accent,
                    )
                  }
                }
              }

              if (mode == GameMode.BLITZ) {
                val mins = session.blitzSecondsLeft / 60
                val secs = session.blitzSecondsLeft % 60
                val urgent = session.blitzSecondsLeft <= 15
                Surface(
                  shape = RoundedCornerShape(14.dp),
                  color = if (urgent) theme.accent.copy(alpha = 0.18f) else theme.surfaceVariant,
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Timer,
                      contentDescription = null,
                      tint = if (urgent) theme.accent else theme.textPrimary,
                      modifier = Modifier.size(18.dp),
                    )
                    Text(
                      text = String.format(Locale.US, "%02d:%02d", mins, secs),
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.Bold,
                      color = if (urgent) theme.accent else theme.textPrimary,
                      modifier = Modifier.testTag("blitz_timer_text"),
                    )
                  }
                }
              } else if (mode == GameMode.LEVEL) {
                val maxM = uiState.activeLevel.maxMoves
                Column(horizontalAlignment = Alignment.End) {
                  Text(
                    text = if (maxM != null) "Осталось ходов" else "Ходы",
                    style = MaterialTheme.typography.labelSmall,
                    color = theme.textSecondary,
                  )
                  Text(
                    text = if (maxM != null) "${(maxM - session.movesMade).coerceAtLeast(0)}" else "${session.movesMade}",
                    style = MaterialTheme.typography.titleLarge,
                    color = theme.textPrimary,
                  )
                }
              } else {
                Column(horizontalAlignment = Alignment.End) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Star,
                      contentDescription = null,
                      tint = theme.clearGlow,
                      modifier = Modifier.size(14.dp),
                    )
                    Text(
                      text = if (mode == GameMode.DAILY) "Лучший за день" else stringResource(R.string.best_label),
                      style = MaterialTheme.typography.labelSmall,
                      color = theme.textSecondary,
                    )
                  }
                  val bestVal = if (mode == GameMode.DAILY) {
                    maxOf(uiState.progress.todayDailyBestScore, session.score)
                  } else {
                    maxOf(uiState.progress.bestZenScore, session.score)
                  }
                  Text(
                    text = numberFormat.format(bestVal),
                    style = MaterialTheme.typography.titleLarge,
                    color = theme.textPrimary,
                    modifier = Modifier.testTag("best_score_value"),
                  )
                }
              }
            }
          }

          // Mode Progress Sub-bar (Blitz Timer Bar / Daily Goal / Level Objective)
          when (mode) {
            GameMode.BLITZ -> {
              Spacer(modifier = Modifier.height(8.dp))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = if (session.blitzRunning) "Каждая линия и камера добавляют +4с" else "Поставьте первую фигуру для старта таймера",
                  style = MaterialTheme.typography.labelSmall,
                  color = theme.textSecondary,
                )
                Text(
                  text = "Рекорд: ${numberFormat.format(maxOf(uiState.progress.bestBlitzScore, session.score))}",
                  style = MaterialTheme.typography.labelSmall,
                  color = theme.textSecondary,
                )
              }
              Spacer(modifier = Modifier.height(5.dp))
              LinearProgressIndicator(
                progress = { (session.blitzSecondsLeft / 90f).coerceIn(0f, 1f) },
                modifier = Modifier
                  .fillMaxWidth()
                  .height(6.dp)
                  .clip(CircleShape),
                color = if (session.blitzSecondsLeft <= 15) theme.accent else theme.clearGlow,
                trackColor = theme.surfaceVariant,
              )
            }
            GameMode.LEVEL -> {
              Spacer(modifier = Modifier.height(8.dp))
              val obj = uiState.activeLevel.objective
              val (curVal, targetVal) = when (obj) {
                is LevelObjective.ClearZones -> session.zonesCleared to obj.targetZones
                is LevelObjective.CollectGolden -> session.goldenCollected to obj.targetGems
                is LevelObjective.ClearChambers -> session.chambersCleared to obj.targetChambers
                is LevelObjective.MeltIce -> session.iceMelted to obj.targetIce
              }
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = obj.description,
                  style = MaterialTheme.typography.bodyMedium,
                  fontWeight = FontWeight.SemiBold,
                  color = theme.textPrimary,
                )
                Text(
                  text = "${curVal.coerceAtMost(targetVal)} / $targetVal",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = theme.accent,
                )
              }
              Spacer(modifier = Modifier.height(5.dp))
              LinearProgressIndicator(
                progress = { (curVal.toFloat() / targetVal.coerceAtLeast(1)).coerceIn(0f, 1f) },
                modifier = Modifier
                  .fillMaxWidth()
                  .height(6.dp)
                  .clip(CircleShape),
                color = theme.accent,
                trackColor = theme.surfaceVariant,
              )
            }
            GameMode.DAILY -> {
              Spacer(modifier = Modifier.height(8.dp))
              val goal = PuzzleEngine.DAILY_GOAL_ZONES
              val completedToday = uiState.progress.todayDailyCompleted || session.zonesCleared >= goal
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                  if (completedToday) {
                    Icon(
                      imageVector = Icons.Rounded.CheckCircle,
                      contentDescription = null,
                      tint = theme.accent,
                      modifier = Modifier.size(16.dp),
                    )
                  }
                  Text(
                    text = if (completedToday) {
                      "Цель дня выполнена! (${session.zonesCleared}/$goal)"
                    } else {
                      "Цель дня: ${session.zonesCleared} из $goal линий/камер"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (completedToday) theme.accent else theme.textPrimary,
                  )
                }
                if (uiState.progress.dailyStreak > 0) {
                  Text(
                    text = "Серия: ${uiState.progress.dailyStreak} д.",
                    style = MaterialTheme.typography.labelMedium,
                    color = theme.textSecondary,
                  )
                }
              }
              Spacer(modifier = Modifier.height(5.dp))
              LinearProgressIndicator(
                progress = { (session.zonesCleared.toFloat() / goal).coerceIn(0f, 1f) },
                modifier = Modifier
                  .fillMaxWidth()
                  .height(6.dp)
                  .clip(CircleShape),
                color = theme.accent,
                trackColor = theme.surfaceVariant,
              )
            }
            GameMode.ZEN -> {
              Spacer(modifier = Modifier.height(4.dp))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = "Линии + квадраты 3×3 • 0 рекламы",
                  style = MaterialTheme.typography.labelSmall,
                  color = theme.textSecondary,
                )
                Text(
                  text = "Зон: ${session.zonesCleared}",
                  style = MaterialTheme.typography.labelSmall,
                  color = theme.textSecondary,
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      // Responsive 9x9 Mosaic Board + Hold Pocket + 3-Piece Tray
      BoxWithConstraints(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth(),
        contentAlignment = Alignment.Center,
      ) {
        val trayReservedHeight = 132.dp
        val maxBoardSize = minOf(maxWidth, (maxHeight - trayReservedHeight).coerceAtLeast(140.dp))

        Column(
          modifier = Modifier.fillMaxSize(),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.SpaceBetween,
        ) {
          Box(
            modifier = Modifier
              .size(maxBoardSize)
              .aspectRatio(1f),
            contentAlignment = Alignment.Center,
          ) {
            PuzzleBoardCanvas(
              board = session.board,
              theme = theme,
              ghostShape = activeDrag?.piece?.shape,
              ghostColor = activeDrag?.piece?.color,
              ghostIsPrism = activeDrag?.piece?.isPrismBomb == true,
              ghostAnchor = ghostAnchor,
              clearPreview = clearPreview,
              burstEvent = uiState.burstEvent,
              feverActive = feverActive,
              modifier = Modifier
                .fillMaxSize()
                .onGloballyPositioned { boardBoundsInRoot = it.boundsInRoot() }
                .testTag("puzzle_board"),
            )

            // Floating Multi-Tag Score / Bonus Popup
            val popup = uiState.scorePopup
            if (popup != null && popupAnim.value < 1f) {
              val t = popupAnim.value
              val alpha = (1f - t * t).coerceIn(0f, 1f)
              Surface(
                shape = RoundedCornerShape(16.dp),
                color = theme.surface.copy(alpha = 0.95f * alpha),
                shadowElevation = 6.dp,
                modifier = Modifier
                  .offset(y = (-44f * t).dp)
                  .zIndex(5f),
              ) {
                Column(
                  modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  val tagText = when {
                    popup.isAllClear -> "ЧИСТЫЙ СТОЛ! +350"
                    popup.hasHarmony -> "ГАРМОНИЯ ЦВЕТА!"
                    popup.chambersCleared > 0 -> "КАМЕРА 3×3!"
                    popup.combo >= 2 -> "КОМБО ×${popup.combo}!"
                    else -> null
                  }
                  if (tagText != null) {
                    Text(
                      text = tagText,
                      style = MaterialTheme.typography.titleMedium,
                      color = theme.accent.copy(alpha = alpha),
                      fontWeight = FontWeight.Bold,
                    )
                  }
                  Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = "+${popup.points}",
                      style = MaterialTheme.typography.titleLarge,
                      color = theme.textPrimary.copy(alpha = alpha),
                    )
                    if (popup.bonusSeconds > 0) {
                      Text(
                        text = "+${popup.bonusSeconds}с",
                        style = MaterialTheme.typography.titleMedium,
                        color = theme.accent.copy(alpha = alpha),
                        fontWeight = FontWeight.Bold,
                      )
                    }
                  }
                }
              }
            }

            // Level Victory OR Game Over Overlay
            androidx.compose.animation.AnimatedVisibility(
              visible = session.isLevelWon || session.isGameOver,
              enter = fadeIn(tween(220)) + scaleIn(
                initialScale = 0.90f,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
              ),
              exit = fadeOut(tween(150)) + scaleOut(),
            ) {
              Surface(
                shape = RoundedCornerShape(24.dp),
                color = theme.surface.copy(alpha = 0.98f),
                shadowElevation = 12.dp,
                modifier = Modifier
                  .padding(14.dp)
                  .fillMaxWidth()
                  .testTag(if (session.isLevelWon) "level_won_card" else "game_over_card"),
              ) {
                Column(
                  modifier = Modifier.padding(20.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  if (session.isLevelWon) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                      for (starIdx in 1..3) {
                        val earned = starIdx <= session.levelEarnedStars
                        Icon(
                          imageVector = Icons.Rounded.Star,
                          contentDescription = null,
                          tint = if (earned) theme.clearGlow else theme.surfaceVariant,
                          modifier = Modifier.size(34.dp),
                        )
                      }
                    }
                    Text(
                      text = "Уровень ${uiState.activeLevel.id} пройден!",
                      style = MaterialTheme.typography.headlineMedium,
                      color = theme.textPrimary,
                      textAlign = TextAlign.Center,
                    )
                    Text(
                      text = uiState.activeLevel.title,
                      style = MaterialTheme.typography.bodyMedium,
                      color = theme.textSecondary,
                    )
                  } else {
                    if (session.isNewRecord) {
                      Surface(
                        shape = CircleShape,
                        color = theme.accent.copy(alpha = 0.16f),
                      ) {
                        Row(
                          modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                          verticalAlignment = Alignment.CenterVertically,
                          horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                          Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = theme.accent,
                            modifier = Modifier.size(16.dp),
                          )
                          Text(
                            text = stringResource(R.string.new_record_badge),
                            style = MaterialTheme.typography.labelMedium,
                            color = theme.accent,
                          )
                        }
                      }
                    }
                    Text(
                      text = when {
                        mode == GameMode.BLITZ && session.blitzSecondsLeft == 0 -> "Время вышло!"
                        mode == GameMode.LEVEL -> "Попробуйте ещё раз"
                        else -> stringResource(R.string.game_over_title)
                      },
                      style = MaterialTheme.typography.headlineMedium,
                      color = theme.textPrimary,
                      textAlign = TextAlign.Center,
                    )
                    Text(
                      text = stringResource(R.string.game_over_subtitle),
                      style = MaterialTheme.typography.bodyMedium,
                      color = theme.textSecondary,
                      textAlign = TextAlign.Center,
                    )
                  }

                  Text(
                    text = numberFormat.format(session.score),
                    style = MaterialTheme.typography.displayMedium,
                    color = theme.accent,
                  )

                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    OutlinedButton(
                      onClick = {
                        ShareHelper.shareScore(
                          context = context,
                          mode = mode,
                          score = session.score,
                          zones = session.zonesCleared,
                          maxCombo = session.maxComboInGame,
                          dailyStreak = uiState.progress.dailyStreak,
                          dailyDate = session.dailyDate,
                          levelId = uiState.activeLevel.id,
                          earnedStars = session.levelEarnedStars,
                          board = session.board,
                        )
                      },
                      modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("game_over_share_button"),
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                      )
                      Spacer(modifier = Modifier.width(6.dp))
                      Text(text = stringResource(R.string.action_share))
                    }

                    val hasNextLevel = session.isLevelWon &&
                      onNextLevel != null &&
                      uiState.activeLevel.id < PuzzleCatalog.levels.size

                    Button(
                      onClick = {
                        if (hasNextLevel) {
                          onNextLevel?.invoke(uiState.activeLevel.id + 1)
                        } else {
                          onRestart()
                        }
                      },
                      colors = ButtonDefaults.buttonColors(
                        containerColor = theme.accent,
                        contentColor = theme.accentOnColor,
                      ),
                      contentPadding = PaddingValues(horizontal = 12.dp),
                      modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("game_over_restart_button"),
                    ) {
                      Text(
                        text = if (hasNextLevel) "Дальше" else stringResource(R.string.action_play_again),
                      )
                    }
                  }
                }
              }
            }
          }

          // Studio Tray Dock: Hold Pocket + 3 Active Pieces + Rotate Indicator
          Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Surface(
              shape = RoundedCornerShape(22.dp),
              color = theme.surface.copy(alpha = 0.90f),
              tonalElevation = 2.dp,
              modifier = Modifier
                .fillMaxWidth()
                .height(104.dp),
            ) {
              Row(
                modifier = Modifier
                  .fillMaxSize()
                  .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                // Hold Pocket («Карман»)
                HoldPocketSlot(
                  piece = session.holdPiece,
                  isBeingDragged = activeDrag?.trayIndex == -1,
                  isHighlightedDrop = isHoveringHold,
                  board = session.board,
                  liftOffsetPx = liftOffsetPx,
                  onBoundsChanged = { holdBoundsInRoot = it },
                  onDragStart = { startCenter ->
                    val hp = session.holdPiece ?: return@HoldPocketSlot
                    if (!session.isGameOver && !session.isLevelWon) {
                      onPickup()
                      activeDrag = ActiveDrag(-1, hp, startCenter)
                    }
                  },
                  onDragMove = { newCenter ->
                    activeDrag = activeDrag?.copy(centerInRoot = newCenter)
                  },
                  onDragEnd = {
                    val anchor = ghostAnchor
                    if (anchor != null && activeDrag?.trayIndex == -1) {
                      onPlacePiece(-1, anchor.first, anchor.second)
                    }
                    activeDrag = null
                  },
                  onDragCancel = { activeDrag = null },
                  modifier = Modifier
                    .width(74.dp)
                    .fillMaxHeight(),
                )

                // Subtle vertical divider
                Box(
                  modifier = Modifier
                    .width(1.dp)
                    .height(64.dp)
                    .background(theme.boardSlotBorder.copy(alpha = 0.45f)),
                )

                // 3 Tray Pieces
                for (i in 0 until 3) {
                  val piece = session.tray.getOrNull(i)
                  TraySlot(
                    index = i,
                    piece = piece,
                    isBeingDragged = activeDrag?.trayIndex == i,
                    board = session.board,
                    liftOffsetPx = liftOffsetPx,
                    tapSlopPx = tapSlopPx,
                    onTapRotate = { onRotateTrayPiece(i) },
                    onDragStart = { startCenter ->
                      if (piece != null && !session.isGameOver && !session.isLevelWon) {
                        onPickup()
                        activeDrag = ActiveDrag(i, piece, startCenter)
                      }
                    },
                    onDragMove = { newCenter ->
                      activeDrag = activeDrag?.copy(centerInRoot = newCenter)
                    },
                    onDragEnd = {
                      val drag = activeDrag
                      if (drag != null && drag.trayIndex == i) {
                        if (isHoveringHold) {
                          onSwapWithHold(i)
                        } else {
                          val anchor = ghostAnchor
                          if (anchor != null) {
                            onPlacePiece(i, anchor.first, anchor.second)
                          }
                        }
                      }
                      activeDrag = null
                    },
                    onDragCancel = { activeDrag = null },
                    modifier = Modifier
                      .weight(1f)
                      .fillMaxHeight(),
                  )
                }
              }
            }

            // Micro-hint bar for Rotate & Hold Pocket
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.RotateRight,
                  contentDescription = null,
                  tint = theme.accent,
                  modifier = Modifier.size(14.dp),
                )
                Text(
                  text = "Тап по фигуре — поворот 90° (зарядов: ${session.rotateCharges})",
                  style = MaterialTheme.typography.labelSmall,
                  color = theme.textSecondary,
                )
              }
              Text(
                text = "Карман ↔",
                style = MaterialTheme.typography.labelSmall,
                color = theme.textSecondary,
              )
            }
          }
        }
      }
    }

    // Floating Dragged Piece rendered at board cell scale above the finger
    val drag = activeDrag
    if (drag != null && metrics.isValid) {
      val pieceW = drag.piece.shape.cols * metrics.cellSizePx +
        (drag.piece.shape.cols - 1).coerceAtLeast(0) * metrics.gapPx
      val pieceH = drag.piece.shape.rows * metrics.cellSizePx +
        (drag.piece.shape.rows - 1).coerceAtLeast(0) * metrics.gapPx
      val topLeftInRoot = drag.centerInRoot - Offset(pieceW / 2f, pieceH / 2f)
      val offsetInContainer = topLeftInRoot - containerOriginInRoot
      val palette = theme.tilePalettes[drag.piece.color] ?: theme.tilePalettes.values.first()

      Canvas(
        modifier = Modifier
          .align(Alignment.TopStart)
          .offset {
            IntOffset(
              x = offsetInContainer.x.roundToInt(),
              y = offsetInContainer.y.roundToInt(),
            )
          }
          .size(
            width = with(density) { pieceW.toDp() },
            height = with(density) { pieceH.toDp() },
          )
          .zIndex(10f),
      ) {
        drag.piece.shape.cells.forEach { cell ->
          drawSculptedGemTile(
            topLeft = Offset(cell.col * metrics.stepPx, cell.row * metrics.stepPx),
            tileSize = metrics.cellSizePx * dragScale,
            palette = palette,
            isPrism = drag.piece.isPrismBomb,
            alpha = 0.96f,
          )
        }
      }
    }
  }
}

@Composable
private fun ModePill(
  label: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  selected: Boolean,
  onClick: () -> Unit,
  testTag: String,
) {
  val theme = LocalPuzzleTheme.current
  Surface(
    shape = CircleShape,
    color = if (selected) theme.accent else Color.Transparent,
    modifier = Modifier
      .clip(CircleShape)
      .clickable(onClick = onClick)
      .testTag(testTag),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (selected) theme.accentOnColor else theme.textSecondary,
        modifier = Modifier.size(15.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = if (selected) theme.accentOnColor else theme.textSecondary,
      )
    }
  }
}

@Composable
private fun HoldPocketSlot(
  piece: TrayPiece?,
  isBeingDragged: Boolean,
  isHighlightedDrop: Boolean,
  board: List<List<BoardCell?>>,
  liftOffsetPx: Float,
  onBoundsChanged: (Rect) -> Unit,
  onDragStart: (Offset) -> Unit,
  onDragMove: (Offset) -> Unit,
  onDragEnd: () -> Unit,
  onDragCancel: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val theme = LocalPuzzleTheme.current
  var slotOriginInRoot by remember { mutableStateOf(Offset.Zero) }
  val canFit = remember(piece, board) {
    piece != null && PuzzleEngine.canPlaceAnywhere(board, piece.shape, piece.isPrismBomb)
  }

  val currentOnStart by rememberUpdatedState(onDragStart)
  val currentOnMove by rememberUpdatedState(onDragMove)
  val currentOnEnd by rememberUpdatedState(onDragEnd)
  val currentOnCancel by rememberUpdatedState(onDragCancel)

  Box(
    modifier = modifier
      .clip(RoundedCornerShape(16.dp))
      .background(
        if (isHighlightedDrop) theme.accent.copy(alpha = 0.16f)
        else theme.surfaceVariant.copy(alpha = 0.55f)
      )
      .border(
        width = if (isHighlightedDrop) 2.dp else 1.dp,
        color = if (isHighlightedDrop) theme.accent else theme.boardSlotBorder.copy(alpha = 0.5f),
        shape = RoundedCornerShape(16.dp),
      )
      .onGloballyPositioned {
        slotOriginInRoot = it.positionInRoot()
        onBoundsChanged(it.boundsInRoot())
      }
      .pointerInput(piece?.instanceId) {
        if (piece == null) return@pointerInput
        awaitEachGesture {
          val down = awaitFirstDown(requireUnconsumed = false)
          down.consume()
          currentOnStart(slotOriginInRoot + down.position - Offset(0f, liftOffsetPx))
          while (true) {
            val event = awaitPointerEvent()
            val change = event.changes.firstOrNull { it.id == down.id } ?: event.changes.firstOrNull()
            if (change == null) {
              currentOnCancel()
              break
            }
            if (!change.pressed) {
              change.consume()
              currentOnEnd()
              break
            }
            if (change.positionChange() != Offset.Zero) {
              change.consume()
              currentOnMove(slotOriginInRoot + change.position - Offset(0f, liftOffsetPx))
            }
          }
        }
      }
      .testTag("hold_pocket_slot"),
    contentAlignment = Alignment.Center,
  ) {
    if (piece != null && !isBeingDragged) {
      val maxDim = maxOf(piece.shape.rows, piece.shape.cols)
      val cellSize = if (maxDim >= 4) 11.dp else 14.dp
      PieceShapePreview(
        shape = piece.shape,
        color = piece.color,
        theme = theme,
        cellSize = cellSize,
        gap = 1.5.dp,
        isPrismBomb = piece.isPrismBomb,
        alpha = if (canFit) 1f else 0.36f,
      )
    } else {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Inventory2,
          contentDescription = "Карман",
          tint = if (isHighlightedDrop) theme.accent else theme.textSecondary.copy(alpha = 0.7f),
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = "Карман",
          style = MaterialTheme.typography.labelSmall,
          color = if (isHighlightedDrop) theme.accent else theme.textSecondary,
        )
      }
    }
  }
}

@Composable
private fun TraySlot(
  index: Int,
  piece: TrayPiece?,
  isBeingDragged: Boolean,
  board: List<List<BoardCell?>>,
  liftOffsetPx: Float,
  tapSlopPx: Float,
  onTapRotate: () -> Unit,
  onDragStart: (Offset) -> Unit,
  onDragMove: (Offset) -> Unit,
  onDragEnd: () -> Unit,
  onDragCancel: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val theme = LocalPuzzleTheme.current
  var slotOriginInRoot by remember { mutableStateOf(Offset.Zero) }
  val canFitSomewhere = remember(piece, board) {
    piece != null && PuzzleEngine.canPlaceAnywhere(board, piece.shape, piece.isPrismBomb)
  }

  val currentOnTapRotate by rememberUpdatedState(onTapRotate)
  val currentOnDragStart by rememberUpdatedState(onDragStart)
  val currentOnDragMove by rememberUpdatedState(onDragMove)
  val currentOnDragEnd by rememberUpdatedState(onDragEnd)
  val currentOnDragCancel by rememberUpdatedState(onDragCancel)

  Box(
    modifier = modifier
      .clip(RoundedCornerShape(14.dp))
      .onGloballyPositioned { slotOriginInRoot = it.positionInRoot() }
      .pointerInput(piece?.instanceId) {
        if (piece == null) return@pointerInput
        awaitEachGesture {
          val down = awaitFirstDown(requireUnconsumed = false)
          down.consume()
          val downPos = down.position
          var draggingStarted = false

          while (true) {
            val event = awaitPointerEvent()
            val change = event.changes.firstOrNull { it.id == down.id } ?: event.changes.firstOrNull()
            if (change == null) {
              if (draggingStarted) currentOnDragCancel()
              break
            }
            if (!change.pressed) {
              change.consume()
              if (draggingStarted) {
                currentOnDragEnd()
              } else {
                currentOnTapRotate()
              }
              break
            }
            val dist = hypot(
              (change.position.x - downPos.x).toDouble(),
              (change.position.y - downPos.y).toDouble(),
            ).toFloat()
            if (!draggingStarted && dist > tapSlopPx) {
              draggingStarted = true
              currentOnDragStart(slotOriginInRoot + change.position - Offset(0f, liftOffsetPx))
            } else if (draggingStarted && change.positionChange() != Offset.Zero) {
              change.consume()
              currentOnDragMove(slotOriginInRoot + change.position - Offset(0f, liftOffsetPx))
            }
          }
        }
      }
      .testTag("tray_slot_$index"),
    contentAlignment = Alignment.Center,
  ) {
    if (piece != null && !isBeingDragged) {
      val maxDim = maxOf(piece.shape.rows, piece.shape.cols)
      val previewCellSize = when {
        piece.isPrismBomb -> 26.dp
        maxDim >= 5 -> 12.dp
        maxDim == 4 -> 14.dp
        maxDim == 3 -> 16.dp
        else -> 19.dp
      }
      PieceShapePreview(
        shape = piece.shape,
        color = piece.color,
        theme = theme,
        cellSize = previewCellSize,
        gap = 2.dp,
        isPrismBomb = piece.isPrismBomb,
        alpha = if (canFitSomewhere) 1f else 0.36f,
      )
    }
  }
}
