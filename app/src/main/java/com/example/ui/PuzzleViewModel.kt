package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEngine
import com.example.data.PuzzleCatalog
import com.example.data.PuzzlePreferencesRepository
import com.example.data.ZenSnapshot
import com.example.engine.DayKey
import com.example.engine.PuzzleEngine
import com.example.haptics.HapticsEngine
import com.example.model.BoardCell
import com.example.model.CampaignLevel
import com.example.model.GameMode
import com.example.model.LevelObjective
import com.example.model.PlayerProgress
import com.example.model.PuzzleTheme
import com.example.model.TrayPiece
import kotlin.random.Random
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BoardSessionState(
  val board: List<List<BoardCell?>> = PuzzleEngine.emptyBoard(),
  val tray: List<TrayPiece?> = listOf(null, null, null),
  val holdPiece: TrayPiece? = null,
  val rotateCharges: Int = 3,
  val score: Int = 0,
  val zonesCleared: Int = 0,
  val chambersCleared: Int = 0,
  val goldenCollected: Int = 0,
  val iceMelted: Int = 0,
  val movesMade: Int = 0,
  val combo: Int = 0,
  val maxComboInGame: Int = 0,
  val movesSinceClear: Int = 0,
  val isGameOver: Boolean = false,
  val isLevelWon: Boolean = false,
  val levelEarnedStars: Int = 0,
  val isNewRecord: Boolean = false,
  val waveIndex: Int = 0,
  val nextPieceId: Long = 1L,
  val dailyDate: DayKey = DayKey.today(),
  val levelId: Int = 1,
  val blitzSecondsLeft: Int = PuzzleEngine.BLITZ_INITIAL_SECONDS,
  val blitzRunning: Boolean = false,
  val pendingPrismNextTray: Boolean = false,
)

data class ClearBurstEvent(
  val id: Long,
  val cells: List<PuzzleEngine.ClearedCellInfo>,
  val rows: Set<Int>,
  val cols: Set<Int>,
  val chambers: Set<Int>,
)

data class ScorePopupEvent(
  val id: Long,
  val points: Int,
  val combo: Int,
  val zonesCleared: Int,
  val chambersCleared: Int,
  val hasHarmony: Boolean,
  val isAllClear: Boolean,
  val bonusSeconds: Int = 0,
)

data class UnlockBannerEvent(
  val id: Long,
  val title: String,
  val subtitle: String,
)

data class PuzzleUiState(
  val activeMode: GameMode = GameMode.ZEN,
  val zen: BoardSessionState = BoardSessionState(),
  val blitz: BoardSessionState = BoardSessionState(),
  val levelSession: BoardSessionState = BoardSessionState(),
  val daily: BoardSessionState = BoardSessionState(),
  val activeLevel: CampaignLevel = PuzzleCatalog.levels.first(),
  val progress: PlayerProgress = PlayerProgress(),
  val activeTheme: PuzzleTheme = PuzzleCatalog.themes.first(),
  val burstEvent: ClearBurstEvent? = null,
  val scorePopup: ScorePopupEvent? = null,
  val unlockBanner: UnlockBannerEvent? = null,
  val isLoaded: Boolean = false,
) {
  val currentSession: BoardSessionState
    get() = when (activeMode) {
      GameMode.ZEN -> zen
      GameMode.BLITZ -> blitz
      GameMode.LEVEL -> levelSession
      GameMode.DAILY -> daily
    }
}

class PuzzleViewModel(application: Application) : AndroidViewModel(application) {
  private val repository = PuzzlePreferencesRepository(application)
  val sound = SoundEngine()
  val haptics = HapticsEngine(application)

  private val rng = Random(System.currentTimeMillis())
  private var eventCounter = 1L
  private var blitzTimerJob: Job? = null

  private val _uiState = MutableStateFlow(PuzzleUiState())
  val uiState: StateFlow<PuzzleUiState> = _uiState.asStateFlow()

  init {
    viewModelScope.launch {
      val initialProgress = repository.loadProgressOnce()
      sound.enabled = initialProgress.soundEnabled
      haptics.enabled = initialProgress.hapticsEnabled

      val savedZen = repository.loadZenSnapshot()
      val zenSession = if (savedZen != null &&
        PuzzleEngine.hasAnyValidMove(savedZen.board, savedZen.tray, savedZen.holdPiece, savedZen.rotateCharges)
      ) {
        BoardSessionState(
          board = savedZen.board,
          tray = savedZen.tray,
          holdPiece = savedZen.holdPiece,
          rotateCharges = savedZen.rotateCharges,
          score = savedZen.score,
          zonesCleared = savedZen.lines,
          combo = savedZen.combo,
          movesSinceClear = savedZen.movesSinceClear,
          nextPieceId = savedZen.nextPieceId,
        )
      } else {
        createFreshZenSession()
      }

      val dailySession = createFreshDailySession(DayKey.today())
      val blitzSession = createFreshBlitzSession()
      val firstLevel = PuzzleCatalog.findLevel(1)
      val levelSess = createLevelSession(firstLevel)

      _uiState.update {
        it.copy(
          zen = zenSession,
          blitz = blitzSession,
          daily = dailySession,
          levelSession = levelSess,
          activeLevel = firstLevel,
          progress = initialProgress,
          activeTheme = PuzzleCatalog.findTheme(initialProgress.selectedThemeId),
          isLoaded = true,
        )
      }

      repository.progressFlow.collect { latest ->
        sound.enabled = latest.soundEnabled
        haptics.enabled = latest.hapticsEnabled
        _uiState.update {
          it.copy(
            progress = latest,
            activeTheme = PuzzleCatalog.findTheme(latest.selectedThemeId),
          )
        }
      }
    }
  }

  private fun createFreshZenSession(): BoardSessionState {
    val empty = PuzzleEngine.emptyBoard()
    val tray = PuzzleEngine.generateClassicTray(empty, rng, nextIdStart = 1L)
    return BoardSessionState(
      board = empty,
      tray = tray,
      rotateCharges = 3,
      nextPieceId = 4L,
    )
  }

  private fun createFreshBlitzSession(): BoardSessionState {
    val empty = PuzzleEngine.emptyBoard()
    val tray = PuzzleEngine.generateClassicTray(empty, rng, nextIdStart = 5000L)
    return BoardSessionState(
      board = empty,
      tray = tray,
      rotateCharges = 3,
      nextPieceId = 5003L,
      blitzSecondsLeft = PuzzleEngine.BLITZ_INITIAL_SECONDS,
      blitzRunning = false,
    )
  }

  private fun createLevelSession(level: CampaignLevel): BoardSessionState {
    val board = level.boardBuilder()
    val tray = PuzzleEngine.generateClassicTray(board, rng, nextIdStart = 8000L)
    return BoardSessionState(
      board = board,
      tray = tray,
      rotateCharges = 3,
      nextPieceId = 8003L,
      levelId = level.id,
    )
  }

  private fun createFreshDailySession(date: DayKey): BoardSessionState {
    val board = PuzzleEngine.createDailyBoard(date)
    val tray = PuzzleEngine.generateDailyTray(date, waveIndex = 0, board = board, nextIdStart = 1000L)
    return BoardSessionState(
      board = board,
      tray = tray,
      rotateCharges = 2,
      waveIndex = 1,
      nextPieceId = 1003L,
      dailyDate = date,
    )
  }

  fun setMode(mode: GameMode) {
    if (mode != GameMode.BLITZ) {
      pauseBlitzTimer()
    }
    _uiState.update { state ->
      val today = DayKey.today()
      val refreshedDaily = if (mode == GameMode.DAILY && state.daily.dailyDate != today) {
        createFreshDailySession(today)
      } else {
        state.daily
      }
      state.copy(activeMode = mode, daily = refreshedDaily, scorePopup = null)
    }
  }

  fun startLevel(levelId: Int) {
    pauseBlitzTimer()
    val level = PuzzleCatalog.findLevel(levelId)
    val sess = createLevelSession(level)
    sound.playPickup()
    haptics.pickup()
    _uiState.update {
      it.copy(
        activeMode = GameMode.LEVEL,
        activeLevel = level,
        levelSession = sess,
        scorePopup = null,
        burstEvent = null,
      )
    }
  }

  fun restartCurrentMode() {
    sound.playPickup()
    haptics.pickup()
    when (_uiState.value.activeMode) {
      GameMode.ZEN -> {
        val fresh = createFreshZenSession()
        _uiState.update { it.copy(zen = fresh, scorePopup = null, burstEvent = null) }
        persistZenSnapshot(fresh)
      }
      GameMode.BLITZ -> {
        pauseBlitzTimer()
        val fresh = createFreshBlitzSession()
        _uiState.update { it.copy(blitz = fresh, scorePopup = null, burstEvent = null) }
      }
      GameMode.LEVEL -> {
        val fresh = createLevelSession(_uiState.value.activeLevel)
        _uiState.update { it.copy(levelSession = fresh, scorePopup = null, burstEvent = null) }
      }
      GameMode.DAILY -> {
        val fresh = createFreshDailySession(DayKey.today())
        _uiState.update { it.copy(daily = fresh, scorePopup = null, burstEvent = null) }
      }
    }
  }

  fun pauseBlitzTimer() {
    blitzTimerJob?.cancel()
    blitzTimerJob = null
    _uiState.update { it.copy(blitz = it.blitz.copy(blitzRunning = false)) }
  }

  private fun ensureBlitzTimerRunning() {
    if (blitzTimerJob?.isActive == true) return
    _uiState.update { it.copy(blitz = it.blitz.copy(blitzRunning = true)) }
    blitzTimerJob = viewModelScope.launch {
      while (true) {
        delay(1000L)
        val state = _uiState.value
        if (state.activeMode != GameMode.BLITZ || state.blitz.isGameOver) {
          break
        }
        val nextSec = (state.blitz.blitzSecondsLeft - 1).coerceAtLeast(0)
        if (nextSec == 0) {
          val finalBlitz = state.blitz.copy(
            blitzSecondsLeft = 0,
            blitzRunning = false,
            isGameOver = true,
          )
          _uiState.update { it.copy(blitz = finalBlitz) }
          sound.playGameOver()
          haptics.gameOver()
          commitBlitzEnd(finalBlitz.score)
          break
        } else {
          _uiState.update { it.copy(blitz = it.blitz.copy(blitzSecondsLeft = nextSec)) }
        }
      }
    }
  }

  fun onPiecePickup() {
    sound.playPickup()
    haptics.pickup()
  }

  fun onCellHoverChanged() {
    sound.playTick()
    haptics.tick()
  }

  fun rotateTrayPiece(trayIndex: Int) {
    val current = _uiState.value
    val session = current.currentSession
    if (session.isGameOver || session.isLevelWon) return
    if (session.rotateCharges <= 0) return
    val piece = session.tray.getOrNull(trayIndex) ?: return
    if (piece.isPrismBomb) return

    val rotatedShape = PuzzleEngine.rotateShapeClockwise(piece.shape, 1)
    val rotatedPiece = piece.copy(
      shape = rotatedShape,
      rotationQuarterTurns = (piece.rotationQuarterTurns + 1) % 4,
    )
    val newTray = session.tray.toMutableList()
    newTray[trayIndex] = rotatedPiece

    sound.playRotate()
    haptics.pickup()

    val updated = session.copy(
      tray = newTray,
      rotateCharges = session.rotateCharges - 1,
    )
    updateSessionForMode(current.activeMode, updated)
    if (current.activeMode == GameMode.ZEN) persistZenSnapshot(updated)
  }

  fun swapWithHoldPocket(trayIndex: Int) {
    val current = _uiState.value
    val session = current.currentSession
    if (session.isGameOver || session.isLevelWon) return
    val trayPiece = session.tray.getOrNull(trayIndex) ?: return

    val newHold = trayPiece
    val newTray = session.tray.toMutableList()
    newTray[trayIndex] = session.holdPiece

    var nextId = session.nextPieceId
    var nextWave = session.waveIndex
    val finalTray: List<TrayPiece?> = if (newTray.all { it == null }) {
      val generated = if (current.activeMode == GameMode.DAILY) {
        val list = PuzzleEngine.generateDailyTray(session.dailyDate, nextWave, session.board, nextId)
        nextWave++
        list
      } else {
        PuzzleEngine.generateClassicTray(session.board, rng, nextId)
      }
      nextId += 3L
      generated
    } else {
      newTray
    }

    sound.playRotate()
    haptics.pickup()

    val updated = session.copy(
      tray = finalTray,
      holdPiece = newHold,
      nextPieceId = nextId,
      waveIndex = nextWave,
    )
    updateSessionForMode(current.activeMode, updated)
    if (current.activeMode == GameMode.ZEN) persistZenSnapshot(updated)
  }

  fun placePiece(trayIndex: Int, anchorRow: Int, anchorCol: Int): Boolean {
    val current = _uiState.value
    val mode = current.activeMode
    val session = current.currentSession
    if (session.isGameOver || session.isLevelWon) return false

    // trayIndex == -1 represents placing from the Hold Pocket
    val piece = if (trayIndex == -1) session.holdPiece else session.tray.getOrNull(trayIndex)
    if (piece == null) return false

    if (!PuzzleEngine.canPlace(session.board, piece.shape, anchorRow, anchorCol, piece.isPrismBomb)) {
      return false
    }

    if (mode == GameMode.BLITZ) {
      ensureBlitzTimerRunning()
    }

    val nowMs = System.currentTimeMillis()
    val result = PuzzleEngine.placePiece(
      board = session.board,
      piece = piece,
      anchorRow = anchorRow,
      anchorCol = anchorCol,
      currentCombo = session.combo,
      movesSinceClear = session.movesSinceClear,
      nowMs = nowMs,
      isFeverActive = mode == GameMode.BLITZ && session.combo >= 2,
    )

    val newScore = session.score + result.pointsEarned
    val newZones = session.zonesCleared + result.zonesCleared
    val newChambers = session.chambersCleared + result.chambersCleared
    val newGolden = session.goldenCollected + result.goldenCollected
    val newIce = session.iceMelted + result.iceMelted
    val newMoves = session.movesMade + 1
    val newMaxCombo = maxOf(session.maxComboInGame, result.newCombo)
    val newRotates = (session.rotateCharges + result.rotateChargeEarned)
      .coerceAtMost(PuzzleEngine.MAX_ROTATE_CHARGES)

    val updatedTray = session.tray.toMutableList()
    var updatedHold = session.holdPiece
    if (trayIndex == -1) {
      updatedHold = null
    } else {
      updatedTray[trayIndex] = null
    }

    var nextWave = session.waveIndex
    var nextId = session.nextPieceId
    var pendingPrism = session.pendingPrismNextTray || result.prismBombEarned

    val finalTray: List<TrayPiece?> = if (updatedTray.all { it == null }) {
      val generated = if (mode == GameMode.DAILY) {
        val list = PuzzleEngine.generateDailyTray(session.dailyDate, nextWave, result.board, nextId)
        nextWave += 1
        list
      } else {
        val spawnPrism = pendingPrism && mode != GameMode.LEVEL
        pendingPrism = false
        PuzzleEngine.generateClassicTray(result.board, rng, nextId, includePrismBomb = spawnPrism)
      }
      nextId += 3L
      generated
    } else {
      updatedTray
    }

    // Check Level Objective
    var isLevelWon = false
    var earnedStars = 0
    if (mode == GameMode.LEVEL) {
      val lvl = current.activeLevel
      val objMet = when (val obj = lvl.objective) {
        is LevelObjective.ClearZones -> newZones >= obj.targetZones
        is LevelObjective.CollectGolden -> newGolden >= obj.targetGems
        is LevelObjective.ClearChambers -> newChambers >= obj.targetChambers
        is LevelObjective.MeltIce -> newIce >= obj.targetIce
      }
      if (objMet) {
        isLevelWon = true
        val moveBonus = ((lvl.maxMoves ?: 25) - newMoves).coerceAtLeast(0) * 35
        val finalLevelScore = newScore + moveBonus
        earnedStars = when {
          finalLevelScore >= lvl.starScores.third -> 3
          finalLevelScore >= lvl.starScores.second -> 2
          else -> 1
        }
      }
    }

    val outOfMoves = mode == GameMode.LEVEL &&
      current.activeLevel.maxMoves != null &&
      newMoves >= current.activeLevel.maxMoves!! &&
      !isLevelWon

    val noValidMoves = !PuzzleEngine.hasAnyValidMove(result.board, finalTray, updatedHold, newRotates)
    val isGameOver = !isLevelWon && (outOfMoves || noValidMoves)

    if (mode == GameMode.BLITZ && isGameOver) {
      pauseBlitzTimer()
    }

    val isNewRecord = when (mode) {
      GameMode.ZEN -> newScore > current.progress.bestZenScore
      GameMode.BLITZ -> newScore > current.progress.bestBlitzScore
      else -> false
    }

    // Audio & Haptics
    when {
      isLevelWon -> {
        sound.playLevelWin()
        haptics.allClear()
      }
      piece.isPrismBomb -> {
        sound.playPrismBlast()
        haptics.allClear()
      }
      result.isAllClear -> {
        sound.playAllClear()
        haptics.allClear()
      }
      result.zonesCleared > 0 -> {
        sound.playClear(result.newCombo, result.zonesCleared)
        haptics.clear(result.newCombo)
      }
      else -> {
        sound.playPlace()
        haptics.place()
      }
    }

    if (isGameOver) {
      viewModelScope.launch {
        delay(260)
        sound.playGameOver()
        haptics.gameOver()
      }
    }

    val updatedBlitzSeconds = if (mode == GameMode.BLITZ && !isGameOver) {
      (session.blitzSecondsLeft + result.bonusSecondsEarned).coerceAtMost(120)
    } else {
      session.blitzSecondsLeft
    }

    val updatedSession = session.copy(
      board = result.board,
      tray = finalTray,
      holdPiece = updatedHold,
      rotateCharges = newRotates,
      score = newScore,
      zonesCleared = newZones,
      chambersCleared = newChambers,
      goldenCollected = newGolden,
      iceMelted = newIce,
      movesMade = newMoves,
      combo = result.newCombo,
      maxComboInGame = newMaxCombo,
      movesSinceClear = result.movesSinceClear,
      isGameOver = isGameOver,
      isLevelWon = isLevelWon,
      levelEarnedStars = earnedStars,
      isNewRecord = session.isNewRecord || isNewRecord,
      waveIndex = nextWave,
      nextPieceId = nextId,
      blitzSecondsLeft = updatedBlitzSeconds,
      pendingPrismNextTray = pendingPrism,
    )

    val burst = if (result.clearedCells.isNotEmpty()) {
      ClearBurstEvent(
        id = ++eventCounter,
        cells = result.clearedCells,
        rows = result.clearedRows,
        cols = result.clearedCols,
        chambers = result.clearedChambers,
      )
    } else {
      null
    }

    val popup = if (result.zonesCleared > 0 || result.isAllClear || piece.isPrismBomb) {
      ScorePopupEvent(
        id = ++eventCounter,
        points = result.pointsEarned,
        combo = result.newCombo,
        zonesCleared = result.zonesCleared,
        chambersCleared = result.chambersCleared,
        hasHarmony = result.hasColorHarmony,
        isAllClear = result.isAllClear,
        bonusSeconds = if (mode == GameMode.BLITZ) result.bonusSecondsEarned else 0,
      )
    } else {
      null
    }

    _uiState.update { state ->
      val nextState = when (mode) {
        GameMode.ZEN -> state.copy(zen = updatedSession)
        GameMode.BLITZ -> state.copy(blitz = updatedSession)
        GameMode.LEVEL -> state.copy(levelSession = updatedSession)
        GameMode.DAILY -> state.copy(daily = updatedSession)
      }
      nextState.copy(burstEvent = burst, scorePopup = popup)
    }

    if (mode == GameMode.ZEN) {
      persistZenSnapshot(if (isGameOver) null else updatedSession)
    }

    commitProgressAfterMove(
      mode = mode,
      newScore = newScore,
      zonesClearedNow = result.zonesCleared,
      totalSessionZones = newZones,
      newCombo = result.newCombo,
      isAllClear = result.isAllClear,
      isGameOver = isGameOver,
      isLevelWon = isLevelWon,
      levelId = session.levelId,
      earnedStars = earnedStars,
      dailyDate = session.dailyDate,
    )

    return true
  }

  private fun updateSessionForMode(mode: GameMode, session: BoardSessionState) {
    _uiState.update { state ->
      when (mode) {
        GameMode.ZEN -> state.copy(zen = session)
        GameMode.BLITZ -> state.copy(blitz = session)
        GameMode.LEVEL -> state.copy(levelSession = session)
        GameMode.DAILY -> state.copy(daily = session)
      }
    }
  }

  private fun persistZenSnapshot(session: BoardSessionState?) {
    viewModelScope.launch {
      if (session == null) {
        repository.saveZenSnapshot(null)
      } else {
        repository.saveZenSnapshot(
          ZenSnapshot(
            board = session.board,
            tray = session.tray,
            holdPiece = session.holdPiece,
            rotateCharges = session.rotateCharges,
            score = session.score,
            lines = session.zonesCleared,
            combo = session.combo,
            movesSinceClear = session.movesSinceClear,
            nextPieceId = session.nextPieceId,
          )
        )
      }
    }
  }

  private fun commitBlitzEnd(finalScore: Int) {
    viewModelScope.launch {
      repository.updateProgress { cur ->
        cur.copy(
          bestBlitzScore = maxOf(cur.bestBlitzScore, finalScore),
          gamesPlayed = cur.gamesPlayed + 1,
        )
      }
    }
  }

  private fun commitProgressAfterMove(
    mode: GameMode,
    newScore: Int,
    zonesClearedNow: Int,
    totalSessionZones: Int,
    newCombo: Int,
    isAllClear: Boolean,
    isGameOver: Boolean,
    isLevelWon: Boolean,
    levelId: Int,
    earnedStars: Int,
    dailyDate: DayKey,
  ) {
    viewModelScope.launch {
      val prev = _uiState.value.progress
      var unlockedTitle: String? = null
      var unlockedSubtitle: String? = null

      repository.updateProgress { cur ->
        val todayIso = dailyDate.asIsoString()
        val yesterdayIso = dailyDate.previousDay().asIsoString()
        val dailyGoalMet = mode == GameMode.DAILY && totalSessionZones >= PuzzleEngine.DAILY_GOAL_ZONES

        val newStreak: Int
        val newLastDaily: String
        if (dailyGoalMet && cur.lastCompletedDailyDate != todayIso) {
          newStreak = if (cur.lastCompletedDailyDate == yesterdayIso) cur.dailyStreak + 1 else 1
          newLastDaily = todayIso
        } else {
          newStreak = cur.dailyStreak
          newLastDaily = cur.lastCompletedDailyDate
        }

        val nextBestZen = if (mode == GameMode.ZEN) maxOf(cur.bestZenScore, newScore) else cur.bestZenScore
        val nextBestBlitz = if (mode == GameMode.BLITZ) maxOf(cur.bestBlitzScore, newScore) else cur.bestBlitzScore

        val nextDailyBest = if (mode == GameMode.DAILY) {
          if (cur.todayDailyDate == todayIso) maxOf(cur.todayDailyBestScore, newScore) else newScore
        } else {
          cur.todayDailyBestScore
        }

        val nextLevelStars = if (mode == GameMode.LEVEL && isLevelWon) {
          val updated = cur.levelStars.toMutableMap()
          updated[levelId] = maxOf(updated[levelId] ?: 0, earnedStars)
          updated
        } else {
          cur.levelStars
        }

        val candidate = cur.copy(
          bestZenScore = nextBestZen,
          bestBlitzScore = nextBestBlitz,
          totalLinesCleared = cur.totalLinesCleared + zonesClearedNow,
          bestComboEver = maxOf(cur.bestComboEver, newCombo),
          allClearsCount = cur.allClearsCount + if (isAllClear) 1 else 0,
          gamesPlayed = cur.gamesPlayed + if (isGameOver) 1 else 0,
          dailyStreak = newStreak,
          bestDailyStreak = maxOf(cur.bestDailyStreak, newStreak),
          lastCompletedDailyDate = newLastDaily,
          todayDailyDate = todayIso,
          todayDailyBestScore = nextDailyBest,
          todayDailyCompleted = (cur.todayDailyDate == todayIso && cur.todayDailyCompleted) || dailyGoalMet,
          levelStars = nextLevelStars,
        )

        val (newThemes, newCards) = PuzzleEngine.evaluateUnlocks(candidate)
        val addedTheme = (newThemes - prev.unlockedThemeIds).firstOrNull()
        val addedCard = (newCards - prev.unlockedCardIds).firstOrNull()
        if (addedTheme != null) {
          val t = PuzzleCatalog.findTheme(addedTheme)
          unlockedTitle = "Открыта тема: ${t.title}"
          unlockedSubtitle = "Доступна в Коллекции"
        } else if (addedCard != null) {
          val c = PuzzleCatalog.cards.firstOrNull { it.id == addedCard }
          if (c != null) {
            unlockedTitle = "Открытка: ${c.title}"
            unlockedSubtitle = c.conditionText
          }
        }
        candidate.copy(unlockedThemeIds = newThemes, unlockedCardIds = newCards)
      }

      if (unlockedTitle != null) {
        sound.playUnlock()
        val banner = UnlockBannerEvent(
          id = ++eventCounter,
          title = unlockedTitle!!,
          subtitle = unlockedSubtitle ?: "",
        )
        _uiState.update { it.copy(unlockBanner = banner) }
        delay(3200)
        _uiState.update { current ->
          if (current.unlockBanner?.id == banner.id) current.copy(unlockBanner = null) else current
        }
      }
    }
  }

  fun selectTheme(themeId: String) {
    val progress = _uiState.value.progress
    if (themeId !in progress.unlockedThemeIds) return
    sound.playPickup()
    haptics.pickup()
    viewModelScope.launch {
      repository.updateProgress { it.copy(selectedThemeId = themeId) }
    }
  }

  fun toggleSound() {
    val next = !_uiState.value.progress.soundEnabled
    sound.enabled = next
    if (next) sound.playPickup()
    viewModelScope.launch {
      repository.updateProgress { it.copy(soundEnabled = next) }
    }
  }

  fun toggleHaptics() {
    val next = !_uiState.value.progress.hapticsEnabled
    haptics.enabled = next
    if (next) haptics.pickup()
    viewModelScope.launch {
      repository.updateProgress { it.copy(hapticsEnabled = next) }
    }
  }

  fun dismissUnlockBanner() {
    _uiState.update { it.copy(unlockBanner = null) }
  }

  override fun onCleared() {
    super.onCleared()
    blitzTimerJob?.cancel()
  }
}
