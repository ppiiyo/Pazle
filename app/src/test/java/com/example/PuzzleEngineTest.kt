package com.example

import com.example.data.PuzzleCatalog
import com.example.engine.DayKey
import com.example.engine.PuzzleEngine
import com.example.model.BlockColor
import com.example.model.BoardCell
import com.example.model.CellKind
import com.example.model.PlayerProgress
import com.example.model.TrayPiece
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PuzzleEngineTest {

  @Test
  fun `row column and 3x3 chamber clear simultaneously with bonuses`() {
    val board = PuzzleEngine.emptyBoard().map { it.toMutableList() }
    // Fill row 0 except (0,0), col 0 except (0,0), and chamber 0 except (0,0)
    for (c in 1 until PuzzleEngine.GRID_SIZE) {
      board[0][c] = BoardCell(BlockColor.CORAL)
    }
    for (r in 1 until PuzzleEngine.GRID_SIZE) {
      board[r][0] = BoardCell(BlockColor.TEAL)
    }
    for (r in 1..2) {
      for (c in 1..2) {
        board[r][c] = BoardCell(BlockColor.OCHRE)
      }
    }

    val piece = TrayPiece(
      instanceId = 1L,
      shape = PuzzleEngine.findShape("dot_1"),
      color = BlockColor.CORAL,
    )
    val preview = PuzzleEngine.findClearingPreview(board, piece.shape, 0, 0)
    assertEquals(setOf(0), preview.rows)
    assertEquals(setOf(0), preview.cols)
    assertEquals(setOf(0), preview.chambers)

    val result = PuzzleEngine.placePiece(
      board = board,
      piece = piece,
      anchorRow = 0,
      anchorCol = 0,
      currentCombo = 0,
      movesSinceClear = 0,
    )
    assertEquals(3, result.zonesCleared)
    assertEquals(1, result.chambersCleared)
    assertTrue(result.isAllClear)
    assertTrue(result.hasColorHarmony)
    assertTrue(result.pointsEarned > 800)
    assertTrue(result.board.all { row -> row.all { it == null } })
  }

  @Test
  fun `frozen tile melts on first clear and golden target is collected`() {
    val board = PuzzleEngine.emptyBoard().map { it.toMutableList() }
    for (c in 1 until PuzzleEngine.GRID_SIZE - 1) {
      board[0][c] = BoardCell(BlockColor.SAGE)
    }
    board[0][7] = BoardCell(BlockColor.COBALT, CellKind.FROZEN, iceHits = 1)
    board[0][8] = BoardCell(BlockColor.OCHRE, CellKind.GOLDEN_TARGET)

    val piece = TrayPiece(1L, PuzzleEngine.findShape("dot_1"), BlockColor.CORAL)
    val result = PuzzleEngine.placePiece(board, piece, 0, 0, currentCombo = 0, movesSinceClear = 0)

    assertEquals(1, result.iceMelted)
    assertEquals(1, result.goldenCollected)
    assertEquals(CellKind.NORMAL, result.board[0][7]?.kind)
    assertEquals(null, result.board[0][8])
  }

  @Test
  fun `prism bomb blasts 3x3 region`() {
    val board = PuzzleEngine.emptyBoard().map { it.toMutableList() }
    board[4][4] = BoardCell(BlockColor.OCHRE, CellKind.GOLDEN_TARGET)
    board[3][3] = BoardCell(BlockColor.CORAL)

    val bomb = TrayPiece(2L, PuzzleEngine.findShape("dot_1"), BlockColor.PLUM, isPrismBomb = true)
    val result = PuzzleEngine.placePiece(board, bomb, 4, 4, currentCombo = 0, movesSinceClear = 0)
    assertEquals(1, result.goldenCollected)
    assertEquals(null, result.board[3][3])
    assertEquals(null, result.board[4][4])
  }

  @Test
  fun `shape rotation rotates 90 degrees clockwise`() {
    val h3 = PuzzleEngine.findShape("h_3")
    val rotated = PuzzleEngine.rotateShapeClockwise(h3, 1)
    assertEquals(3, rotated.rows)
    assertEquals(1, rotated.cols)
  }

  @Test
  fun `daily board and tray are deterministic for identical day`() {
    val date = DayKey(2026, 12, 11)
    val boardA = PuzzleEngine.createDailyBoard(date)
    val boardB = PuzzleEngine.createDailyBoard(date)
    assertEquals(boardA, boardB)

    val trayA = PuzzleEngine.generateDailyTray(date, waveIndex = 0, board = boardA, nextIdStart = 1L)
    val trayB = PuzzleEngine.generateDailyTray(date, waveIndex = 0, board = boardB, nextIdStart = 1L)
    assertEquals(trayA.map { it.shape.id to it.color }, trayB.map { it.shape.id to it.color })

    val otherBoard = PuzzleEngine.createDailyBoard(DayKey(2026, 12, 12))
    assertNotEquals(boardA, otherBoard)
  }

  @Test
  fun `campaign levels catalog has 15 valid 9x9 levels`() {
    assertEquals(15, PuzzleCatalog.levels.size)
    PuzzleCatalog.levels.forEach { lvl ->
      val board = lvl.boardBuilder()
      assertEquals(PuzzleEngine.GRID_SIZE, board.size)
      board.forEach { row -> assertEquals(PuzzleEngine.GRID_SIZE, row.size) }
    }
  }

  @Test
  fun `classic bag generator guarantees playable piece when board has room`() {
    val board = MutableList(PuzzleEngine.GRID_SIZE) {
      MutableList<BoardCell?>(PuzzleEngine.GRID_SIZE) { BoardCell(BlockColor.COBALT) }
    }
    board[4][4] = null
    val tray = PuzzleEngine.generateClassicTray(board, Random(42), nextIdStart = 1L)
    assertTrue(PuzzleEngine.hasAnyValidMove(board, tray))
  }

  @Test
  fun `cannot place overlapping or out of bounds piece`() {
    val board = PuzzleEngine.emptyBoard().map { it.toMutableList() }
    board[0][1] = BoardCell(BlockColor.SAGE)
    val h2 = PuzzleEngine.findShape("h_2")
    assertFalse(PuzzleEngine.canPlace(board, h2, 0, 0))
    assertFalse(PuzzleEngine.canPlace(board, h2, 0, 8))
    assertTrue(PuzzleEngine.canPlace(board, h2, 1, 0))
  }

  @Test
  fun `unlock evaluator unlocks themes and cards on blitz and level milestones`() {
    val progress = PlayerProgress(
      bestZenScore = 1550,
      bestBlitzScore = 900,
      totalLinesCleared = 16,
      bestComboEver = 4,
      allClearsCount = 1,
      bestDailyStreak = 3,
      todayDailyCompleted = true,
      levelStars = mapOf(1 to 3, 2 to 2, 3 to 3, 4 to 2, 5 to 3),
    )
    val (themes, cards) = PuzzleEngine.evaluateUnlocks(progress)
    assertTrue("night_cedar" in themes)
    assertTrue("matcha_clay" in themes)
    assertTrue("northern_aurora" in themes)
    assertTrue("golden_bauhaus" in themes)
    assertTrue("blitz_sprinter" in cards)
    assertTrue("campaign_explorer" in cards)
    assertTrue("clean_table" in cards)
  }
}
