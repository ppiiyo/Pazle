package com.example.model

import androidx.compose.ui.graphics.Color

enum class BlockColor(val index: Int) {
  CORAL(0),
  OCHRE(1),
  TEAL(2),
  COBALT(3),
  SAGE(4),
  PLUM(5);

  companion object {
    fun fromIndex(index: Int): BlockColor = entries.getOrElse(index) { CORAL }
  }
}

enum class CellKind {
  NORMAL,
  FROZEN,
  GOLDEN_TARGET,
}

data class BoardCell(
  val color: BlockColor,
  val kind: CellKind = CellKind.NORMAL,
  val iceHits: Int = 0,
  val placedAtMs: Long = 0L,
)

data class CellOffset(val row: Int, val col: Int)

data class BlockShape(
  val id: String,
  val cells: List<CellOffset>,
  val weight: Int = 10,
) {
  val rows: Int = (cells.maxOfOrNull { it.row } ?: 0) + 1
  val cols: Int = (cells.maxOfOrNull { it.col } ?: 0) + 1
}

data class TrayPiece(
  val instanceId: Long,
  val shape: BlockShape,
  val color: BlockColor,
  val isPrismBomb: Boolean = false,
  val rotationQuarterTurns: Int = 0,
)

enum class GameMode {
  ZEN,
  BLITZ,
  LEVEL,
  DAILY,
}

sealed interface LevelObjective {
  val description: String

  data class ClearZones(val targetZones: Int) : LevelObjective {
    override val description: String = "Очистить $targetZones линий или камер"
  }

  data class CollectGolden(val targetGems: Int) : LevelObjective {
    override val description: String = "Собрать $targetGems золотых самоцветов"
  }

  data class ClearChambers(val targetChambers: Int) : LevelObjective {
    override val description: String = "Закрыть $targetChambers камер 3×3"
  }

  data class MeltIce(val targetIce: Int) : LevelObjective {
    override val description: String = "Растопить $targetIce ледяных печатей"
  }
}

data class CampaignLevel(
  val id: Int,
  val title: String,
  val subtitle: String,
  val difficulty: String,
  val maxMoves: Int?,
  val objective: LevelObjective,
  val starScores: Triple<Int, Int, Int>,
  val boardBuilder: () -> List<List<BoardCell?>>,
)

data class TilePalette(
  val fill: Color,
  val highlight: Color,
  val shadow: Color,
  val core: Color,
)

data class PuzzleTheme(
  val id: String,
  val title: String,
  val subtitle: String,
  val unlockHint: String,
  val isDark: Boolean,
  val bgTop: Color,
  val bgBottom: Color,
  val surface: Color,
  val surfaceVariant: Color,
  val boardContainer: Color,
  val boardSlot: Color,
  val boardSlotAlt: Color,
  val boardSlotBorder: Color,
  val textPrimary: Color,
  val textSecondary: Color,
  val accent: Color,
  val accentOnColor: Color,
  val clearGlow: Color,
  val ambientOrb: Color,
  val tilePalettes: Map<BlockColor, TilePalette>,
)

data class CollectibleCard(
  val id: String,
  val title: String,
  val quote: String,
  val conditionText: String,
  val badgeSymbol: String,
  val accentColor: Color,
)

data class PlayerProgress(
  val bestZenScore: Int = 0,
  val bestBlitzScore: Int = 0,
  val totalLinesCleared: Int = 0,
  val bestComboEver: Int = 0,
  val allClearsCount: Int = 0,
  val gamesPlayed: Int = 0,
  val dailyStreak: Int = 0,
  val bestDailyStreak: Int = 0,
  val lastCompletedDailyDate: String = "",
  val todayDailyDate: String = "",
  val todayDailyBestScore: Int = 0,
  val todayDailyCompleted: Boolean = false,
  val levelStars: Map<Int, Int> = emptyMap(),
  val unlockedThemeIds: Set<String> = setOf("classic_ivory"),
  val selectedThemeId: String = "classic_ivory",
  val unlockedCardIds: Set<String> = emptySet(),
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)
