package com.example.engine

import com.example.model.BlockColor
import com.example.model.BlockShape
import com.example.model.BoardCell
import com.example.model.CellKind
import com.example.model.CellOffset
import com.example.model.PlayerProgress
import com.example.model.TrayPiece
import java.util.Calendar
import java.util.Locale
import kotlin.random.Random

data class DayKey(val year: Int, val month: Int, val day: Int) {
  fun asIsoString(): String =
    String.format(Locale.US, "%04d-%02d-%02d", year, month, day)

  fun asDisplayRu(): String =
    String.format(Locale.ROOT, "%02d.%02d", day, month)

  fun previousDay(): DayKey {
    val cal = Calendar.getInstance().apply {
      set(Calendar.YEAR, year)
      set(Calendar.MONTH, month - 1)
      set(Calendar.DAY_OF_MONTH, day)
      add(Calendar.DAY_OF_MONTH, -1)
    }
    return DayKey(
      year = cal.get(Calendar.YEAR),
      month = cal.get(Calendar.MONTH) + 1,
      day = cal.get(Calendar.DAY_OF_MONTH),
    )
  }

  companion object {
    fun today(): DayKey {
      val cal = Calendar.getInstance()
      return DayKey(
        year = cal.get(Calendar.YEAR),
        month = cal.get(Calendar.MONTH) + 1,
        day = cal.get(Calendar.DAY_OF_MONTH),
      )
    }
  }
}

object PuzzleEngine {
  const val GRID_SIZE = 9
  const val CHAMBER_SIZE = 3
  const val DAILY_GOAL_ZONES = 8
  const val BLITZ_INITIAL_SECONDS = 90
  const val MAX_ROTATE_CHARGES = 5

  val shapes: List<BlockShape> = listOf(
    // Single & lines
    BlockShape("dot_1", listOf(CellOffset(0, 0)), weight = 8),
    BlockShape("h_2", listOf(CellOffset(0, 0), CellOffset(0, 1)), weight = 14),
    BlockShape("v_2", listOf(CellOffset(0, 0), CellOffset(1, 0)), weight = 14),
    BlockShape("h_3", listOf(CellOffset(0, 0), CellOffset(0, 1), CellOffset(0, 2)), weight = 13),
    BlockShape("v_3", listOf(CellOffset(0, 0), CellOffset(1, 0), CellOffset(2, 0)), weight = 13),
    BlockShape(
      "h_4",
      listOf(CellOffset(0, 0), CellOffset(0, 1), CellOffset(0, 2), CellOffset(0, 3)),
      weight = 8,
    ),
    BlockShape(
      "v_4",
      listOf(CellOffset(0, 0), CellOffset(1, 0), CellOffset(2, 0), CellOffset(3, 0)),
      weight = 8,
    ),
    BlockShape(
      "h_5",
      listOf(CellOffset(0, 0), CellOffset(0, 1), CellOffset(0, 2), CellOffset(0, 3), CellOffset(0, 4)),
      weight = 4,
    ),
    BlockShape(
      "v_5",
      listOf(CellOffset(0, 0), CellOffset(1, 0), CellOffset(2, 0), CellOffset(3, 0), CellOffset(4, 0)),
      weight = 4,
    ),
    // Squares & rectangles
    BlockShape(
      "sq_2",
      listOf(CellOffset(0, 0), CellOffset(0, 1), CellOffset(1, 0), CellOffset(1, 1)),
      weight = 15,
    ),
    BlockShape(
      "sq_3",
      listOf(
        CellOffset(0, 0), CellOffset(0, 1), CellOffset(0, 2),
        CellOffset(1, 0), CellOffset(1, 1), CellOffset(1, 2),
        CellOffset(2, 0), CellOffset(2, 1), CellOffset(2, 2),
      ),
      weight = 5,
    ),
    BlockShape(
      "rect_2x3",
      listOf(
        CellOffset(0, 0), CellOffset(0, 1), CellOffset(0, 2),
        CellOffset(1, 0), CellOffset(1, 1), CellOffset(1, 2),
      ),
      weight = 6,
    ),
    BlockShape(
      "rect_3x2",
      listOf(
        CellOffset(0, 0), CellOffset(0, 1),
        CellOffset(1, 0), CellOffset(1, 1),
        CellOffset(2, 0), CellOffset(2, 1),
      ),
      weight = 6,
    ),
    // Small L corners (3 cells)
    BlockShape("l2_tl", listOf(CellOffset(0, 0), CellOffset(0, 1), CellOffset(1, 0)), weight = 12),
    BlockShape("l2_tr", listOf(CellOffset(0, 0), CellOffset(0, 1), CellOffset(1, 1)), weight = 12),
    BlockShape("l2_bl", listOf(CellOffset(0, 0), CellOffset(1, 0), CellOffset(1, 1)), weight = 12),
    BlockShape("l2_br", listOf(CellOffset(0, 1), CellOffset(1, 0), CellOffset(1, 1)), weight = 12),
    // Large L corners (5 cells)
    BlockShape(
      "l3_bl",
      listOf(CellOffset(0, 0), CellOffset(1, 0), CellOffset(2, 0), CellOffset(2, 1), CellOffset(2, 2)),
      weight = 5,
    ),
    BlockShape(
      "l3_br",
      listOf(CellOffset(0, 2), CellOffset(1, 2), CellOffset(2, 0), CellOffset(2, 1), CellOffset(2, 2)),
      weight = 5,
    ),
    BlockShape(
      "l3_tl",
      listOf(CellOffset(0, 0), CellOffset(0, 1), CellOffset(0, 2), CellOffset(1, 0), CellOffset(2, 0)),
      weight = 5,
    ),
    BlockShape(
      "l3_tr",
      listOf(CellOffset(0, 0), CellOffset(0, 1), CellOffset(0, 2), CellOffset(1, 2), CellOffset(2, 2)),
      weight = 5,
    ),
    // T shapes
    BlockShape(
      "t_down",
      listOf(CellOffset(0, 0), CellOffset(0, 1), CellOffset(0, 2), CellOffset(1, 1)),
      weight = 9,
    ),
    BlockShape(
      "t_up",
      listOf(CellOffset(0, 1), CellOffset(1, 0), CellOffset(1, 1), CellOffset(1, 2)),
      weight = 9,
    ),
    // Z / S / Diagonal pairs (organic studio variety!)
    BlockShape(
      "z_h",
      listOf(CellOffset(0, 0), CellOffset(0, 1), CellOffset(1, 1), CellOffset(1, 2)),
      weight = 7,
    ),
    BlockShape(
      "s_h",
      listOf(CellOffset(0, 1), CellOffset(0, 2), CellOffset(1, 0), CellOffset(1, 1)),
      weight = 7,
    ),
    BlockShape(
      "diag_2a",
      listOf(CellOffset(0, 0), CellOffset(1, 1)),
      weight = 7,
    ),
    BlockShape(
      "diag_2b",
      listOf(CellOffset(0, 1), CellOffset(1, 0)),
      weight = 7,
    ),
  )

  private val shapeById = shapes.associateBy { it.id }

  fun findShape(id: String): BlockShape = shapeById[id] ?: shapes.first()

  fun rotateShapeClockwise(shape: BlockShape, turns: Int = 1): BlockShape {
    var current = shape
    val normalizedTurns = ((turns % 4) + 4) % 4
    repeat(normalizedTurns) {
      val maxR = current.rows - 1
      val rotated = current.cells.map { cell ->
        CellOffset(row = cell.col, col = maxR - cell.row)
      }
      val minR = rotated.minOf { it.row }
      val minC = rotated.minOf { it.col }
      val normalized = rotated.map { CellOffset(it.row - minR, it.col - minC) }
        .sortedWith(compareBy({ it.row }, { it.col }))
      current = current.copy(cells = normalized)
    }
    return current
  }

  fun emptyBoard(): List<List<BoardCell?>> =
    List(GRID_SIZE) { List(GRID_SIZE) { null } }

  fun canPlace(
    board: List<List<BoardCell?>>,
    shape: BlockShape,
    anchorRow: Int,
    anchorCol: Int,
    isPrismBomb: Boolean = false,
  ): Boolean {
    if (isPrismBomb) {
      return anchorRow in 0 until GRID_SIZE && anchorCol in 0 until GRID_SIZE
    }
    for (cell in shape.cells) {
      val r = anchorRow + cell.row
      val c = anchorCol + cell.col
      if (r !in 0 until GRID_SIZE || c !in 0 until GRID_SIZE) return false
      if (board[r][c] != null) return false
    }
    return true
  }

  /** Returns 3x3 chamber index (0..8) for cell (r, c). */
  fun chamberIndex(r: Int, c: Int): Int = (r / CHAMBER_SIZE) * 3 + (c / CHAMBER_SIZE)

  fun chamberCells(chamberIdx: Int): List<Pair<Int, Int>> {
    val startR = (chamberIdx / 3) * CHAMBER_SIZE
    val startC = (chamberIdx % 3) * CHAMBER_SIZE
    return buildList(9) {
      for (dr in 0 until CHAMBER_SIZE) {
        for (dc in 0 until CHAMBER_SIZE) {
          add((startR + dr) to (startC + dc))
        }
      }
    }
  }

  data class ClearPreview(
    val rows: Set<Int> = emptySet(),
    val cols: Set<Int> = emptySet(),
    val chambers: Set<Int> = emptySet(),
    val prismCells: Set<Pair<Int, Int>> = emptySet(),
  ) {
    val hasClears: Boolean
      get() = rows.isNotEmpty() || cols.isNotEmpty() || chambers.isNotEmpty() || prismCells.isNotEmpty()
  }

  fun findClearingPreview(
    board: List<List<BoardCell?>>,
    shape: BlockShape,
    anchorRow: Int,
    anchorCol: Int,
    isPrismBomb: Boolean = false,
  ): ClearPreview {
    if (!canPlace(board, shape, anchorRow, anchorCol, isPrismBomb)) {
      return ClearPreview()
    }
    if (isPrismBomb) {
      val blast = buildSet {
        for (dr in -1..1) {
          for (dc in -1..1) {
            val r = anchorRow + dr
            val c = anchorCol + dc
            if (r in 0 until GRID_SIZE && c in 0 until GRID_SIZE) add(r to c)
          }
        }
      }
      return ClearPreview(prismCells = blast)
    }

    val placedCoords = shape.cells.map { (anchorRow + it.row) to (anchorCol + it.col) }.toSet()
    val fullRows = mutableSetOf<Int>()
    val fullCols = mutableSetOf<Int>()
    val fullChambers = mutableSetOf<Int>()

    for (r in 0 until GRID_SIZE) {
      if ((0 until GRID_SIZE).all { c -> board[r][c] != null || (r to c) in placedCoords }) {
        fullRows.add(r)
      }
    }
    for (c in 0 until GRID_SIZE) {
      if ((0 until GRID_SIZE).all { r -> board[r][c] != null || (r to c) in placedCoords }) {
        fullCols.add(c)
      }
    }
    for (ch in 0 until 9) {
      if (chamberCells(ch).all { (r, c) -> board[r][c] != null || (r to c) in placedCoords }) {
        fullChambers.add(ch)
      }
    }

    return ClearPreview(fullRows, fullCols, fullChambers)
  }

  data class ClearedCellInfo(
    val row: Int,
    val col: Int,
    val color: BlockColor,
  )

  data class PlacementResult(
    val board: List<List<BoardCell?>>,
    val pointsEarned: Int,
    val zonesCleared: Int,
    val chambersCleared: Int,
    val clearedRows: Set<Int>,
    val clearedCols: Set<Int>,
    val clearedChambers: Set<Int>,
    val clearedCells: List<ClearedCellInfo>,
    val goldenCollected: Int,
    val iceMelted: Int,
    val hasColorHarmony: Boolean,
    val newCombo: Int,
    val movesSinceClear: Int,
    val isAllClear: Boolean,
    val bonusSecondsEarned: Int,
    val rotateChargeEarned: Int,
    val prismBombEarned: Boolean,
  )

  fun placePiece(
    board: List<List<BoardCell?>>,
    piece: TrayPiece,
    anchorRow: Int,
    anchorCol: Int,
    currentCombo: Int,
    movesSinceClear: Int,
    nowMs: Long = System.currentTimeMillis(),
    isFeverActive: Boolean = false,
  ): PlacementResult {
    val mutable = board.map { it.toMutableList() }.toMutableList()

    if (piece.isPrismBomb) {
      val clearedCells = mutableListOf<ClearedCellInfo>()
      var golden = 0
      var ice = 0
      for (dr in -1..1) {
        for (dc in -1..1) {
          val r = anchorRow + dr
          val c = anchorCol + dc
          if (r !in 0 until GRID_SIZE || c !in 0 until GRID_SIZE) continue
          val existing = mutable[r][c]
          if (existing != null) {
            clearedCells.add(ClearedCellInfo(r, c, existing.color))
            when (existing.kind) {
              CellKind.GOLDEN_TARGET -> {
                golden++
                mutable[r][c] = null
              }
              CellKind.FROZEN -> {
                ice++
                mutable[r][c] = null
              }
              CellKind.NORMAL -> mutable[r][c] = null
            }
          } else {
            clearedCells.add(ClearedCellInfo(r, c, piece.color))
          }
        }
      }
      val isAllClear = mutable.all { row -> row.all { it == null } }
      val nextCombo = currentCombo + 1
      val rawPts = 180 + clearedCells.size * 25 + if (isAllClear) 350 else 0
      val finalPts = if (isFeverActive) rawPts * 2 else rawPts
      return PlacementResult(
        board = mutable.map { it.toList() },
        pointsEarned = finalPts,
        zonesCleared = 1,
        chambersCleared = 1,
        clearedRows = emptySet(),
        clearedCols = emptySet(),
        clearedChambers = setOf(chamberIndex(anchorRow, anchorCol)),
        clearedCells = clearedCells,
        goldenCollected = golden,
        iceMelted = ice,
        hasColorHarmony = false,
        newCombo = nextCombo,
        movesSinceClear = 0,
        isAllClear = isAllClear,
        bonusSecondsEarned = 6,
        rotateChargeEarned = 0,
        prismBombEarned = false,
      )
    }

    for (cell in piece.shape.cells) {
      mutable[anchorRow + cell.row][anchorCol + cell.col] = BoardCell(
        color = piece.color,
        kind = CellKind.NORMAL,
        placedAtMs = nowMs,
      )
    }

    val fullRows = mutableSetOf<Int>()
    val fullCols = mutableSetOf<Int>()
    val fullChambers = mutableSetOf<Int>()

    for (r in 0 until GRID_SIZE) {
      if ((0 until GRID_SIZE).all { c -> mutable[r][c] != null }) {
        fullRows.add(r)
      }
    }
    for (c in 0 until GRID_SIZE) {
      if ((0 until GRID_SIZE).all { r -> mutable[r][c] != null }) {
        fullCols.add(c)
      }
    }
    for (ch in 0 until 9) {
      if (chamberCells(ch).all { (r, c) -> mutable[r][c] != null }) {
        fullChambers.add(ch)
      }
    }

    val clearedCells = mutableListOf<ClearedCellInfo>()
    var goldenCollected = 0
    var iceMelted = 0
    val colorCounts = mutableMapOf<BlockColor, Int>()

    for (r in 0 until GRID_SIZE) {
      for (c in 0 until GRID_SIZE) {
        val ch = chamberIndex(r, c)
        if (r in fullRows || c in fullCols || ch in fullChambers) {
          val cell = mutable[r][c] ?: continue
          colorCounts[cell.color] = (colorCounts[cell.color] ?: 0) + 1
          clearedCells.add(ClearedCellInfo(r, c, cell.color))
          when (cell.kind) {
            CellKind.FROZEN -> {
              iceMelted++
              if (cell.iceHits > 1) {
                mutable[r][c] = cell.copy(iceHits = cell.iceHits - 1)
              } else {
                // First shatter turns frozen crystal into normal gem, or clears if iceHits <= 0
                mutable[r][c] = cell.copy(kind = CellKind.NORMAL, iceHits = 0)
              }
            }
            CellKind.GOLDEN_TARGET -> {
              goldenCollected++
              mutable[r][c] = null
            }
            CellKind.NORMAL -> {
              mutable[r][c] = null
            }
          }
        }
      }
    }

    val zonesCleared = fullRows.size + fullCols.size + fullChambers.size
    val hasColorHarmony = zonesCleared > 0 && (colorCounts.values.maxOrNull() ?: 0) >= 5
    val isAllClear = zonesCleared > 0 && mutable.all { row -> row.all { it == null } }

    val nextCombo: Int
    val nextMovesSinceClear: Int
    if (zonesCleared > 0) {
      nextCombo = currentCombo + 1
      nextMovesSinceClear = 0
    } else {
      val updatedGap = movesSinceClear + 1
      if (updatedGap >= 3) {
        nextCombo = 0
        nextMovesSinceClear = 0
      } else {
        nextCombo = currentCombo
        nextMovesSinceClear = updatedGap
      }
    }

    val placementPts = piece.shape.cells.size * 10
    val zonePts = if (zonesCleared > 0) {
      val base = zonesCleared * 110
      val multiBonus = if (zonesCleared > 1) (zonesCleared - 1) * 95 else 0
      val comboBonus = (nextCombo - 1).coerceAtLeast(0) * 60
      val harmonyBonus = if (hasColorHarmony) 120 else 0
      base + multiBonus + comboBonus + harmonyBonus
    } else {
      0
    }
    val allClearBonus = if (isAllClear) 350 else 0
    val rawTotal = placementPts + zonePts + allClearBonus
    val totalPts = if (isFeverActive || nextCombo >= 3) (rawTotal * 1.5f).toInt() else rawTotal

    val bonusSec = if (zonesCleared > 0) {
      zonesCleared * 4 + (zonesCleared - 1).coerceAtLeast(0) * 3 + if (nextCombo >= 3) 2 else 0
    } else {
      0
    }
    val rotateEarned = if (zonesCleared >= 2 || fullChambers.isNotEmpty()) 1 else 0
    val prismEarned = zonesCleared > 0 && nextCombo > 0 && nextCombo % 3 == 0

    return PlacementResult(
      board = mutable.map { it.toList() },
      pointsEarned = totalPts,
      zonesCleared = zonesCleared,
      chambersCleared = fullChambers.size,
      clearedRows = fullRows,
      clearedCols = fullCols,
      clearedChambers = fullChambers,
      clearedCells = clearedCells,
      goldenCollected = goldenCollected,
      iceMelted = iceMelted,
      hasColorHarmony = hasColorHarmony,
      newCombo = nextCombo,
      movesSinceClear = nextMovesSinceClear,
      isAllClear = isAllClear,
      bonusSecondsEarned = bonusSec,
      rotateChargeEarned = rotateEarned,
      prismBombEarned = prismEarned,
    )
  }

  fun canPlaceAnywhere(
    board: List<List<BoardCell?>>,
    shape: BlockShape,
    isPrismBomb: Boolean = false,
  ): Boolean {
    if (isPrismBomb) return true
    for (r in 0 until GRID_SIZE) {
      for (c in 0 until GRID_SIZE) {
        if (canPlace(board, shape, r, c)) return true
      }
    }
    return false
  }

  fun hasAnyValidMove(
    board: List<List<BoardCell?>>,
    tray: List<TrayPiece?>,
    holdPiece: TrayPiece? = null,
    rotateCharges: Int = 0,
  ): Boolean {
    val active = tray.filterNotNull()
    if (active.any { piece ->
        canPlaceAnywhere(board, piece.shape, piece.isPrismBomb) ||
          (rotateCharges > 0 && (1..3).any { turn ->
            canPlaceAnywhere(board, rotateShapeClockwise(piece.shape, turn))
          })
      }
    ) {
      return true
    }
    if (holdPiece != null && canPlaceAnywhere(board, holdPiece.shape, holdPiece.isPrismBomb)) {
      return true
    }
    return false
  }

  fun generateClassicTray(
    board: List<List<BoardCell?>>,
    rng: Random,
    nextIdStart: Long,
    includePrismBomb: Boolean = false,
  ): List<TrayPiece> {
    val result = mutableListOf<TrayPiece>()
    for (i in 0 until 3) {
      val shape = pickWeightedShape(rng)
      val color = BlockColor.entries[rng.nextInt(BlockColor.entries.size)]
      result.add(TrayPiece(nextIdStart + i, shape, color))
    }
    if (includePrismBomb) {
      val color = BlockColor.entries[rng.nextInt(BlockColor.entries.size)]
      result[1] = TrayPiece(
        instanceId = nextIdStart + 1,
        shape = findShape("dot_1"),
        color = color,
        isPrismBomb = true,
      )
    }
    if (result.none { canPlaceAnywhere(board, it.shape, it.isPrismBomb) }) {
      val playable = shapes.filter { canPlaceAnywhere(board, it) }
      if (playable.isNotEmpty()) {
        val picked = playable[rng.nextInt(playable.size)]
        val color = BlockColor.entries[rng.nextInt(BlockColor.entries.size)]
        result[0] = TrayPiece(nextIdStart, picked, color)
      }
    }
    return result
  }

  private fun pickWeightedShape(rng: Random): BlockShape {
    val totalWeight = shapes.sumOf { it.weight }
    var roll = rng.nextInt(totalWeight)
    for (shape in shapes) {
      roll -= shape.weight
      if (roll < 0) return shape
    }
    return shapes.first()
  }

  fun dailySeed(date: DayKey): Long {
    val raw = date.year * 10000L + date.month * 100L + date.day
    var z = raw + 0x9E3779B97F4A7C15UL.toLong()
    z = (z xor (z ushr 30)) * -0x40a7b892e31b1a47L
    z = (z xor (z ushr 27)) * -0x6b2fb644ecceee15L
    return z xor (z ushr 31)
  }

  fun createDailyBoard(date: DayKey): List<List<BoardCell?>> {
    val rng = Random(dailySeed(date))
    val board = MutableList(GRID_SIZE) { MutableList<BoardCell?>(GRID_SIZE) { null } }

    // Near-complete row + near-complete 3x3 center chamber for immediate strategic hooks
    val hookRow = rng.nextInt(1, GRID_SIZE - 1)
    val rowGap1 = rng.nextInt(GRID_SIZE)
    val rowGap2 = (rowGap1 + rng.nextInt(2, 5)) % GRID_SIZE
    for (c in 0 until GRID_SIZE) {
      if (c != rowGap1 && c != rowGap2) {
        board[hookRow][c] = BoardCell(BlockColor.entries[rng.nextInt(BlockColor.entries.size)])
      }
    }

    val hookChamber = rng.nextInt(9)
    val chCells = chamberCells(hookChamber)
    val skipIdx1 = rng.nextInt(chCells.size)
    val skipIdx2 = (skipIdx1 + 3) % chCells.size
    chCells.forEachIndexed { idx, (r, c) ->
      if (idx != skipIdx1 && idx != skipIdx2 && board[r][c] == null) {
        board[r][c] = BoardCell(BlockColor.entries[rng.nextInt(BlockColor.entries.size)])
      }
    }

    var extras = rng.nextInt(4, 7)
    var attempts = 0
    while (extras > 0 && attempts < 50) {
      attempts++
      val r = rng.nextInt(GRID_SIZE)
      val c = rng.nextInt(GRID_SIZE)
      if (board[r][c] != null) continue
      val rowCount = (0 until GRID_SIZE).count { board[r][it] != null }
      val colCount = (0 until GRID_SIZE).count { board[it][c] != null }
      val chCount = chamberCells(chamberIndex(r, c)).count { (cr, cc) -> board[cr][cc] != null }
      if (rowCount < GRID_SIZE - 2 && colCount < GRID_SIZE - 2 && chCount < 7) {
        board[r][c] = BoardCell(BlockColor.entries[rng.nextInt(BlockColor.entries.size)])
        extras--
      }
    }

    return board.map { it.toList() }
  }

  fun generateDailyTray(
    date: DayKey,
    waveIndex: Int,
    board: List<List<BoardCell?>>,
    nextIdStart: Long,
  ): List<TrayPiece> {
    val waveSeed = dailySeed(date) xor (waveIndex.toLong() * 0x517CC1B727220A95L)
    val rng = Random(waveSeed)
    return generateClassicTray(board, rng, nextIdStart)
  }

  fun evaluateUnlocks(progress: PlayerProgress): Pair<Set<String>, Set<String>> {
    val themes = progress.unlockedThemeIds.toMutableSet()
    themes.add("classic_ivory")
    if (progress.bestZenScore >= 300 || progress.totalLinesCleared >= 3 || progress.levelStars.isNotEmpty()) {
      themes.add("night_cedar")
    }
    if (progress.bestZenScore >= 1000 || progress.totalLinesCleared >= 15 || progress.bestBlitzScore >= 600) {
      themes.add("matcha_clay")
    }
    if (progress.bestDailyStreak >= 3 || progress.bestZenScore >= 2500 || progress.levelStars.size >= 5) {
      themes.add("northern_aurora")
    }
    if (progress.bestZenScore >= 5000 || progress.allClearsCount >= 1 || progress.levelStars.size >= 10) {
      themes.add("golden_bauhaus")
    }

    val cards = progress.unlockedCardIds.toMutableSet()
    if (progress.totalLinesCleared >= 1) cards.add("first_line")
    if (progress.bestComboEver >= 2) cards.add("combo_spark")
    if (progress.bestComboEver >= 4) cards.add("combo_master")
    if (progress.todayDailyCompleted || progress.bestDailyStreak >= 1) cards.add("daily_finisher")
    if (progress.bestDailyStreak >= 3) cards.add("streak_3")
    if (progress.allClearsCount >= 1) cards.add("clean_table")
    if (progress.bestZenScore >= 1500) cards.add("score_1500")
    if (progress.bestZenScore >= 4000) cards.add("score_4000")
    if (progress.bestBlitzScore >= 800) cards.add("blitz_sprinter")
    if (progress.levelStars.size >= 5) cards.add("campaign_explorer")

    return themes to cards
  }
}
