package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.engine.DayKey
import com.example.engine.PuzzleEngine
import com.example.model.BlockColor
import com.example.model.BoardCell
import com.example.model.CellKind
import com.example.model.PlayerProgress
import com.example.model.TrayPiece
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.puzzleDataStore by preferencesDataStore(name = "honest_puzzle_prefs")

data class ZenSnapshot(
  val board: List<List<BoardCell?>>,
  val tray: List<TrayPiece?>,
  val holdPiece: TrayPiece?,
  val rotateCharges: Int,
  val score: Int,
  val lines: Int,
  val combo: Int,
  val movesSinceClear: Int,
  val nextPieceId: Long,
)

class PuzzlePreferencesRepository(private val context: Context) {

  private object Keys {
    val BEST_ZEN_SCORE = intPreferencesKey("best_zen_score")
    val BEST_BLITZ_SCORE = intPreferencesKey("best_blitz_score")
    val TOTAL_LINES_CLEARED = intPreferencesKey("total_lines_cleared")
    val BEST_COMBO_EVER = intPreferencesKey("best_combo_ever")
    val ALL_CLEARS_COUNT = intPreferencesKey("all_clears_count")
    val GAMES_PLAYED = intPreferencesKey("games_played")
    val DAILY_STREAK = intPreferencesKey("daily_streak")
    val BEST_DAILY_STREAK = intPreferencesKey("best_daily_streak")
    val LAST_COMPLETED_DAILY_DATE = stringPreferencesKey("last_completed_daily_date")
    val TODAY_DAILY_DATE = stringPreferencesKey("today_daily_date")
    val TODAY_DAILY_BEST_SCORE = intPreferencesKey("today_daily_best_score")
    val TODAY_DAILY_COMPLETED = booleanPreferencesKey("today_daily_completed")
    val LEVEL_STARS_JSON = stringPreferencesKey("level_stars_json")
    val UNLOCKED_THEMES = stringSetPreferencesKey("unlocked_themes")
    val SELECTED_THEME = stringPreferencesKey("selected_theme")
    val UNLOCKED_CARDS = stringSetPreferencesKey("unlocked_cards")
    val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
    val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")

    // Active Zen 9x9 snapshot
    val ZEN_BOARD_STR = stringPreferencesKey("zen_board_str_9x9")
    val ZEN_TRAY_JSON = stringPreferencesKey("zen_tray_json_9x9")
    val ZEN_HOLD_JSON = stringPreferencesKey("zen_hold_json_9x9")
    val ZEN_ROTATE_CHARGES = intPreferencesKey("zen_rotate_charges")
    val ZEN_SCORE = intPreferencesKey("zen_score_9x9")
    val ZEN_LINES = intPreferencesKey("zen_lines_9x9")
    val ZEN_COMBO = intPreferencesKey("zen_combo_9x9")
    val ZEN_MOVES_SINCE_CLEAR = intPreferencesKey("zen_moves_since_clear_9x9")
    val ZEN_NEXT_PIECE_ID = longPreferencesKey("zen_next_piece_id_9x9")
  }

  val progressFlow: Flow<PlayerProgress> = context.puzzleDataStore.data.map { prefs ->
    mapProgress(prefs)
  }

  private fun mapProgress(prefs: Preferences): PlayerProgress {
    val todayStr = DayKey.today().asIsoString()
    val storedDailyDate = prefs[Keys.TODAY_DAILY_DATE] ?: ""
    val isSameDay = storedDailyDate == todayStr
    val lastCompleted = prefs[Keys.LAST_COMPLETED_DAILY_DATE] ?: ""

    val rawStreak = prefs[Keys.DAILY_STREAK] ?: 0
    val yesterdayStr = DayKey.today().previousDay().asIsoString()
    val effectiveStreak = if (lastCompleted == todayStr || lastCompleted == yesterdayStr) {
      rawStreak
    } else {
      0
    }

    return PlayerProgress(
      bestZenScore = prefs[Keys.BEST_ZEN_SCORE] ?: 0,
      bestBlitzScore = prefs[Keys.BEST_BLITZ_SCORE] ?: 0,
      totalLinesCleared = prefs[Keys.TOTAL_LINES_CLEARED] ?: 0,
      bestComboEver = prefs[Keys.BEST_COMBO_EVER] ?: 0,
      allClearsCount = prefs[Keys.ALL_CLEARS_COUNT] ?: 0,
      gamesPlayed = prefs[Keys.GAMES_PLAYED] ?: 0,
      dailyStreak = effectiveStreak,
      bestDailyStreak = prefs[Keys.BEST_DAILY_STREAK] ?: 0,
      lastCompletedDailyDate = lastCompleted,
      todayDailyDate = todayStr,
      todayDailyBestScore = if (isSameDay) (prefs[Keys.TODAY_DAILY_BEST_SCORE] ?: 0) else 0,
      todayDailyCompleted = if (isSameDay) (prefs[Keys.TODAY_DAILY_COMPLETED] ?: false) else false,
      levelStars = decodeLevelStars(prefs[Keys.LEVEL_STARS_JSON]),
      unlockedThemeIds = prefs[Keys.UNLOCKED_THEMES] ?: setOf("classic_ivory"),
      selectedThemeId = prefs[Keys.SELECTED_THEME] ?: "classic_ivory",
      unlockedCardIds = prefs[Keys.UNLOCKED_CARDS] ?: emptySet(),
      soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
      hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
    )
  }

  suspend fun loadProgressOnce(): PlayerProgress =
    mapProgress(context.puzzleDataStore.data.first())

  suspend fun updateProgress(transform: (PlayerProgress) -> PlayerProgress) {
    context.puzzleDataStore.edit { prefs ->
      val current = mapProgress(prefs)
      val updated = transform(current)
      val (themes, cards) = PuzzleEngine.evaluateUnlocks(updated)

      prefs[Keys.BEST_ZEN_SCORE] = updated.bestZenScore
      prefs[Keys.BEST_BLITZ_SCORE] = updated.bestBlitzScore
      prefs[Keys.TOTAL_LINES_CLEARED] = updated.totalLinesCleared
      prefs[Keys.BEST_COMBO_EVER] = updated.bestComboEver
      prefs[Keys.ALL_CLEARS_COUNT] = updated.allClearsCount
      prefs[Keys.GAMES_PLAYED] = updated.gamesPlayed
      prefs[Keys.DAILY_STREAK] = updated.dailyStreak
      prefs[Keys.BEST_DAILY_STREAK] = updated.bestDailyStreak
      prefs[Keys.LAST_COMPLETED_DAILY_DATE] = updated.lastCompletedDailyDate
      prefs[Keys.TODAY_DAILY_DATE] = updated.todayDailyDate
      prefs[Keys.TODAY_DAILY_BEST_SCORE] = updated.todayDailyBestScore
      prefs[Keys.TODAY_DAILY_COMPLETED] = updated.todayDailyCompleted
      prefs[Keys.LEVEL_STARS_JSON] = encodeLevelStars(updated.levelStars)
      prefs[Keys.UNLOCKED_THEMES] = themes
      prefs[Keys.SELECTED_THEME] = updated.selectedThemeId
      prefs[Keys.UNLOCKED_CARDS] = cards
      prefs[Keys.SOUND_ENABLED] = updated.soundEnabled
      prefs[Keys.HAPTICS_ENABLED] = updated.hapticsEnabled
    }
  }

  suspend fun saveZenSnapshot(snapshot: ZenSnapshot?) {
    context.puzzleDataStore.edit { prefs ->
      if (snapshot == null) {
        prefs.remove(Keys.ZEN_BOARD_STR)
        prefs.remove(Keys.ZEN_TRAY_JSON)
        prefs.remove(Keys.ZEN_HOLD_JSON)
        prefs.remove(Keys.ZEN_ROTATE_CHARGES)
        prefs.remove(Keys.ZEN_SCORE)
        prefs.remove(Keys.ZEN_LINES)
        prefs.remove(Keys.ZEN_COMBO)
        prefs.remove(Keys.ZEN_MOVES_SINCE_CLEAR)
        prefs.remove(Keys.ZEN_NEXT_PIECE_ID)
      } else {
        prefs[Keys.ZEN_BOARD_STR] = encodeBoard(snapshot.board)
        prefs[Keys.ZEN_TRAY_JSON] = encodeTray(snapshot.tray)
        if (snapshot.holdPiece != null) {
          prefs[Keys.ZEN_HOLD_JSON] = encodePiece(snapshot.holdPiece).toString()
        } else {
          prefs.remove(Keys.ZEN_HOLD_JSON)
        }
        prefs[Keys.ZEN_ROTATE_CHARGES] = snapshot.rotateCharges
        prefs[Keys.ZEN_SCORE] = snapshot.score
        prefs[Keys.ZEN_LINES] = snapshot.lines
        prefs[Keys.ZEN_COMBO] = snapshot.combo
        prefs[Keys.ZEN_MOVES_SINCE_CLEAR] = snapshot.movesSinceClear
        prefs[Keys.ZEN_NEXT_PIECE_ID] = snapshot.nextPieceId
      }
    }
  }

  suspend fun loadZenSnapshot(): ZenSnapshot? {
    val prefs = context.puzzleDataStore.data.first()
    val boardStr = prefs[Keys.ZEN_BOARD_STR] ?: return null
    val trayStr = prefs[Keys.ZEN_TRAY_JSON] ?: return null
    return runCatching {
      val board = decodeBoard(boardStr)
      val tray = decodeTray(trayStr)
      val hold = prefs[Keys.ZEN_HOLD_JSON]?.let { decodePiece(JSONObject(it)) }
      ZenSnapshot(
        board = board,
        tray = tray,
        holdPiece = hold,
        rotateCharges = prefs[Keys.ZEN_ROTATE_CHARGES] ?: 3,
        score = prefs[Keys.ZEN_SCORE] ?: 0,
        lines = prefs[Keys.ZEN_LINES] ?: 0,
        combo = prefs[Keys.ZEN_COMBO] ?: 0,
        movesSinceClear = prefs[Keys.ZEN_MOVES_SINCE_CLEAR] ?: 0,
        nextPieceId = prefs[Keys.ZEN_NEXT_PIECE_ID] ?: 1L,
      )
    }.getOrNull()
  }

  private fun encodeLevelStars(map: Map<Int, Int>): String {
    val obj = JSONObject()
    map.forEach { (lvl, stars) -> obj.put(lvl.toString(), stars) }
    return obj.toString()
  }

  private fun decodeLevelStars(json: String?): Map<Int, Int> {
    if (json.isNullOrBlank()) return emptyMap()
    return runCatching {
      val obj = JSONObject(json)
      buildMap {
        obj.keys().forEach { key ->
          key.toIntOrNull()?.let { lvl -> put(lvl, obj.getInt(key)) }
        }
      }
    }.getOrDefault(emptyMap())
  }

  private fun encodeBoard(board: List<List<BoardCell?>>): String {
    val sb = StringBuilder(81)
    for (r in 0 until PuzzleEngine.GRID_SIZE) {
      for (c in 0 until PuzzleEngine.GRID_SIZE) {
        val cell = board[r][c]
        sb.append(if (cell == null) '.' else ('0' + cell.color.index))
      }
    }
    return sb.toString()
  }

  private fun decodeBoard(encoded: String): List<List<BoardCell?>> {
    require(encoded.length == PuzzleEngine.GRID_SIZE * PuzzleEngine.GRID_SIZE)
    return List(PuzzleEngine.GRID_SIZE) { r ->
      List(PuzzleEngine.GRID_SIZE) { c ->
        val ch = encoded[r * PuzzleEngine.GRID_SIZE + c]
        if (ch == '.') null else BoardCell(BlockColor.fromIndex(ch - '0'))
      }
    }
  }

  private fun encodePiece(piece: TrayPiece): JSONObject =
    JSONObject().apply {
      put("id", piece.instanceId)
      put("shape", piece.shape.id)
      put("color", piece.color.index)
      put("bomb", piece.isPrismBomb)
      put("rot", piece.rotationQuarterTurns)
    }

  private fun decodePiece(obj: JSONObject): TrayPiece {
    val baseShape = PuzzleEngine.findShape(obj.getString("shape"))
    val rot = obj.optInt("rot", 0)
    val rotatedShape = PuzzleEngine.rotateShapeClockwise(baseShape, rot)
    return TrayPiece(
      instanceId = obj.getLong("id"),
      shape = rotatedShape,
      color = BlockColor.fromIndex(obj.getInt("color")),
      isPrismBomb = obj.optBoolean("bomb", false),
      rotationQuarterTurns = rot,
    )
  }

  private fun encodeTray(tray: List<TrayPiece?>): String {
    val arr = JSONArray()
    tray.forEach { piece ->
      if (piece == null) arr.put(JSONObject.NULL) else arr.put(encodePiece(piece))
    }
    return arr.toString()
  }

  private fun decodeTray(encoded: String): List<TrayPiece?> {
    val arr = JSONArray(encoded)
    return List(arr.length()) { idx ->
      if (arr.isNull(idx)) null else decodePiece(arr.getJSONObject(idx))
    }
  }
}
