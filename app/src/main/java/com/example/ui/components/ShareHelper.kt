package com.example.ui.components

import android.content.Context
import android.content.Intent
import com.example.engine.DayKey
import com.example.engine.PuzzleEngine
import com.example.model.BlockColor
import com.example.model.BoardCell
import com.example.model.GameMode
import java.text.NumberFormat
import java.util.Locale

object ShareHelper {
  fun shareScore(
    context: Context,
    mode: GameMode,
    score: Int,
    zones: Int,
    maxCombo: Int,
    dailyStreak: Int,
    dailyDate: DayKey,
    levelId: Int,
    earnedStars: Int,
    board: List<List<BoardCell?>>,
  ) {
    val nf = NumberFormat.getIntegerInstance(Locale.forLanguageTag("ru-RU"))
    val scoreFormatted = nf.format(score)
    val miniGrid = buildMiniEmojiSummary(board)

    val text = when (mode) {
      GameMode.DAILY -> buildString {
        appendLine("📅 Честный пазл • Расклад дня (${dailyDate.asDisplayRu()})")
        appendLine("🏆 Счёт: $scoreFormatted | ✨ Линии/камеры: $zones/${PuzzleEngine.DAILY_GOAL_ZONES}")
        if (dailyStreak > 0) {
          appendLine("🔥 Серия дней: $dailyStreak | 🚫 0 рекламы")
        } else {
          appendLine("🚫 0 рекламных пауз • Офлайн")
        }
        append(miniGrid)
      }
      GameMode.BLITZ -> buildString {
        appendLine("⚡ Честный пазл • Блиц 90с — $scoreFormatted очков")
        appendLine("✨ Линий/камер: $zones | 🔥 Макс. комбо: ×${maxCombo.coerceAtLeast(1)}")
        appendLine("🚫 0 рекламных пауз • 100% офлайн")
        append(miniGrid)
      }
      GameMode.LEVEL -> buildString {
        val stars = "★".repeat(earnedStars.coerceIn(1, 3))
        appendLine("💎 Честный пазл • Уровень $levelId ($stars)")
        appendLine("🏆 Счёт: $scoreFormatted | 🚫 0 рекламы")
        append(miniGrid)
      }
      GameMode.ZEN -> buildString {
        appendLine("💎 Честный пазл • Дзен 9×9 — $scoreFormatted очков")
        appendLine("✨ Линий/камер: $zones | 🔥 Макс. комбо: ×${maxCombo.coerceAtLeast(1)}")
        appendLine("🚫 0 рекламных пауз • 100% офлайн")
        append(miniGrid)
      }
    }

    val intent = Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_TEXT, text.trim())
    }
    context.startActivity(Intent.createChooser(intent, "Поделиться результатом"))
  }

  private fun buildMiniEmojiSummary(board: List<List<BoardCell?>>): String {
    // 3x3 chamber fingerprint matching our 9x9 mosaic
    val sb = StringBuilder()
    for (chR in 0 until 3) {
      for (chC in 0 until 3) {
        var found: BlockColor? = null
        for (dr in 0 until 3) {
          for (dc in 0 until 3) {
            val cell = board[chR * 3 + dr][chC * 3 + dc]
            if (cell != null && found == null) found = cell.color
          }
        }
        sb.append(
          when (found) {
            BlockColor.CORAL -> "🟥"
            BlockColor.OCHRE -> "🟨"
            BlockColor.TEAL -> "🟩"
            BlockColor.COBALT -> "🟦"
            BlockColor.SAGE -> "🟩"
            BlockColor.PLUM -> "🟪"
            null -> "⬜"
          }
        )
      }
      if (chR < 2) sb.append('\n')
    }
    return sb.toString()
  }
}
