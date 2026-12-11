package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.engine.PuzzleEngine
import com.example.model.BlockColor
import com.example.model.BoardCell
import com.example.model.CampaignLevel
import com.example.model.CellKind
import com.example.model.CollectibleCard
import com.example.model.LevelObjective
import com.example.model.PuzzleTheme
import com.example.model.TilePalette

object PuzzleCatalog {

  val themes: List<PuzzleTheme> = listOf(
    PuzzleTheme(
      id = "classic_ivory",
      title = "Честная классика",
      subtitle = "Тёплый мрамор и самоцветы",
      unlockHint = "Доступна сразу",
      isDark = false,
      bgTop = Color(0xFFF9F5EC),
      bgBottom = Color(0xFFEBE2D1),
      surface = Color(0xFFFFFDF9),
      surfaceVariant = Color(0xFFE8DFCE),
      boardContainer = Color(0xFFD8CEBC),
      boardSlot = Color(0xFFF2ECE0),
      boardSlotAlt = Color(0xFFE5DCCB),
      boardSlotBorder = Color(0xFFCBBFA9),
      textPrimary = Color(0xFF1F232C),
      textSecondary = Color(0xFF6B6459),
      accent = Color(0xFFE05D42),
      accentOnColor = Color(0xFFFFFFFF),
      clearGlow = Color(0xFFF6B73C),
      ambientOrb = Color(0xFFE89870),
      tilePalettes = mapOf(
        BlockColor.CORAL to TilePalette(Color(0xFFE46045), Color(0xFFF99077), Color(0xFFAD3D26), Color(0xFFFFC1B0)),
        BlockColor.OCHRE to TilePalette(Color(0xFFF0AA2C), Color(0xFFFBD26D), Color(0xFFBD7E0D), Color(0xFFFFEAB0)),
        BlockColor.TEAL to TilePalette(Color(0xFF2D988A), Color(0xFF5EC2B4), Color(0xFF1A6B60), Color(0xFFB3EDE4)),
        BlockColor.COBALT to TilePalette(Color(0xFF3E6BB8), Color(0xFF6E98DE), Color(0xFF244787), Color(0xFFB8D1FA)),
        BlockColor.SAGE to TilePalette(Color(0xFF689D52), Color(0xFF93C67C), Color(0xFF457233), Color(0xFFC9EAB9)),
        BlockColor.PLUM to TilePalette(Color(0xFF9A5791), Color(0xFFC482BB), Color(0xFF6B3464), Color(0xFFEAC0E4)),
      ),
    ),
    PuzzleTheme(
      id = "night_cedar",
      title = "Ночной кедр",
      subtitle = "Глубокий графит и янтарный свет",
      unlockHint = "300 очков или 1-й уровень",
      isDark = true,
      bgTop = Color(0xFF161922),
      bgBottom = Color(0xFF0E1016),
      surface = Color(0xFF202531),
      surfaceVariant = Color(0xFF2B3141),
      boardContainer = Color(0xFF191D27),
      boardSlot = Color(0xFF272D3B),
      boardSlotAlt = Color(0xFF212633),
      boardSlotBorder = Color(0xFF363E52),
      textPrimary = Color(0xFFF5EFE6),
      textSecondary = Color(0xFFA0A8B8),
      accent = Color(0xFFF3A73A),
      accentOnColor = Color(0xFF161922),
      clearGlow = Color(0xFFFFCF66),
      ambientOrb = Color(0xFFF2A63B),
      tilePalettes = mapOf(
        BlockColor.CORAL to TilePalette(Color(0xFFEB6B50), Color(0xFFFF9880), Color(0xFFB33F28), Color(0xFFFFC7B8)),
        BlockColor.OCHRE to TilePalette(Color(0xFFF4B133), Color(0xFFFFD873), Color(0xFFBA7C0C), Color(0xFFFFEFB8)),
        BlockColor.TEAL to TilePalette(Color(0xFF34AD9D), Color(0xFF66DACB), Color(0xFF1C756A), Color(0xFFB5F5EC)),
        BlockColor.COBALT to TilePalette(Color(0xFF5284DA), Color(0xFF81ADFA), Color(0xFF2F58A6), Color(0xFFC2DAFF)),
        BlockColor.SAGE to TilePalette(Color(0xFF79B65D), Color(0xFFA6DC8B), Color(0xFF4A7F33), Color(0xFFD2F2C2)),
        BlockColor.PLUM to TilePalette(Color(0xFFB86BA9), Color(0xFFDF97D1), Color(0xFF7F3E72), Color(0xFFF4C8EC)),
      ),
    ),
    PuzzleTheme(
      id = "matcha_clay",
      title = "Матча и глина",
      subtitle = "Японский сад и терракота",
      unlockHint = "1 000 очков или 600 в Блице",
      isDark = false,
      bgTop = Color(0xFFEEF3E8),
      bgBottom = Color(0xFFDFE7D5),
      surface = Color(0xFFF9FCF6),
      surfaceVariant = Color(0xFFDCE5D1),
      boardContainer = Color(0xFFC5D1B8),
      boardSlot = Color(0xFFE7EDE0),
      boardSlotAlt = Color(0xFFD9E3CE),
      boardSlotBorder = Color(0xFFB2C1A3),
      textPrimary = Color(0xFF1F2B21),
      textSecondary = Color(0xFF5C6C5D),
      accent = Color(0xFF4C8754),
      accentOnColor = Color(0xFFFFFFFF),
      clearGlow = Color(0xFFE68350),
      ambientOrb = Color(0xFF71A878),
      tilePalettes = mapOf(
        BlockColor.CORAL to TilePalette(Color(0xFFD86D4A), Color(0xFFF29A7C), Color(0xFFA34729), Color(0xFFFFC9B8)),
        BlockColor.OCHRE to TilePalette(Color(0xFFE3AC40), Color(0xFFF7CD73), Color(0xFFB07E1D), Color(0xFFFFEAB5)),
        BlockColor.TEAL to TilePalette(Color(0xFF488F7F), Color(0xFF72B9A9), Color(0xFF2B6256), Color(0xFFBAE8DD)),
        BlockColor.COBALT to TilePalette(Color(0xFF53749C), Color(0xFF7D9EC7), Color(0xFF344F70), Color(0xFFC1D6F0)),
        BlockColor.SAGE to TilePalette(Color(0xFF699B51), Color(0xFF93C37A), Color(0xFF446E31), Color(0xFFCBEBB9)),
        BlockColor.PLUM to TilePalette(Color(0xFF9E667C), Color(0xFFC792A7), Color(0xFF6F4153), Color(0xFFEDC7D6)),
      ),
    ),
    PuzzleTheme(
      id = "northern_aurora",
      title = "Северное сияние",
      subtitle = "Полярный индиго и кристаллы льда",
      unlockHint = "5 уровней или серия 3 дня",
      isDark = true,
      bgTop = Color(0xFF0E1728),
      bgBottom = Color(0xFF080E1A),
      surface = Color(0xFF162238),
      surfaceVariant = Color(0xFF1F2F4D),
      boardContainer = Color(0xFF111B2E),
      boardSlot = Color(0xFF1D2C48),
      boardSlotAlt = Color(0xFF17233B),
      boardSlotBorder = Color(0xFF2C4066),
      textPrimary = Color(0xFFEDF5FF),
      textSecondary = Color(0xFF8CA3C9),
      accent = Color(0xFF34D6B8),
      accentOnColor = Color(0xFF081420),
      clearGlow = Color(0xFF72F2DC),
      ambientOrb = Color(0xFF38D4B7),
      tilePalettes = mapOf(
        BlockColor.CORAL to TilePalette(Color(0xFFF36478), Color(0xFFFF96A5), Color(0xFFB53649), Color(0xFFFFC9D1)),
        BlockColor.OCHRE to TilePalette(Color(0xFFF8BE44), Color(0xFFFFDF84), Color(0xFFBF8815), Color(0xFFFFF0BA)),
        BlockColor.TEAL to TilePalette(Color(0xFF2AD2B3), Color(0xFF6CF5DC), Color(0xFF13947C), Color(0xFFBDFDF1)),
        BlockColor.COBALT to TilePalette(Color(0xFF478AF6), Color(0xFF80B4FF), Color(0xFF2359B8), Color(0xFFC7DEFF)),
        BlockColor.SAGE to TilePalette(Color(0xFF56D488), Color(0xFF8EF4B6), Color(0xFF2D9658), Color(0xFFC8FBE0)),
        BlockColor.PLUM to TilePalette(Color(0xFF9F6CFF), Color(0xFFC7A8FF), Color(0xFF6B3CC7), Color(0xFFE5D4FF)),
      ),
    ),
    PuzzleTheme(
      id = "golden_bauhaus",
      title = "Золотой баухаус",
      subtitle = "Архитектурный контраст и латунь",
      unlockHint = "10 уровней или Чистый стол",
      isDark = false,
      bgTop = Color(0xFFF5EEE0),
      bgBottom = Color(0xFFE5DAC2),
      surface = Color(0xFFFFFAF0),
      surfaceVariant = Color(0xFFE2D6BC),
      boardContainer = Color(0xFF1E1D1B),
      boardSlot = Color(0xFF32302C),
      boardSlotAlt = Color(0xFF282623),
      boardSlotBorder = Color(0xFF4B4740),
      textPrimary = Color(0xFF1C1B19),
      textSecondary = Color(0xFF625C51),
      accent = Color(0xFFD6392D),
      accentOnColor = Color(0xFFFFFFFF),
      clearGlow = Color(0xFFF5B82E),
      ambientOrb = Color(0xFFF2B627),
      tilePalettes = mapOf(
        BlockColor.CORAL to TilePalette(Color(0xFFD83C2F), Color(0xFFF46D61), Color(0xFF9B1E14), Color(0xFFFFBCB5)),
        BlockColor.OCHRE to TilePalette(Color(0xFFF2B625), Color(0xFFFFD666), Color(0xFFBA8307), Color(0xFFFFEEB3)),
        BlockColor.TEAL to TilePalette(Color(0xFF23877C), Color(0xFF4DB3A8), Color(0xFF125C54), Color(0xFFACE6DF)),
        BlockColor.COBALT to TilePalette(Color(0xFF2554A8), Color(0xFF5082D8), Color(0xFF133675), Color(0xFFB5CEFA)),
        BlockColor.SAGE to TilePalette(Color(0xFF589545), Color(0xFF81BF6D), Color(0xFF396B29), Color(0xFFC5EBBA)),
        BlockColor.PLUM to TilePalette(Color(0xFF8E4B79), Color(0xFFB974A4), Color(0xFF612B50), Color(0xFFE9C0DC)),
      ),
    ),
  )

  fun findTheme(id: String): PuzzleTheme =
    themes.firstOrNull { it.id == id } ?: themes.first()

  val cards: List<CollectibleCard> = listOf(
    CollectibleCard(
      id = "first_line",
      title = "Первая гармония",
      quote = "Ни одного баннера между вами и первой собранной линией.",
      conditionText = "Очистите любую линию или камеру",
      badgeSymbol = "01",
      accentColor = Color(0xFFE05D42),
    ),
    CollectibleCard(
      id = "combo_spark",
      title = "Искра ритма",
      quote = "Ритм складывается сам, когда никто не прерывает поток.",
      conditionText = "Сделайте комбо ×2",
      badgeSymbol = "×2",
      accentColor = Color(0xFFF0AA2C),
    ),
    CollectibleCard(
      id = "combo_master",
      title = "Непрерывный поток",
      quote = "Четыре удачных хода подряд — и ни единого рекламного ролика.",
      conditionText = "Сделайте комбо ×4",
      badgeSymbol = "×4",
      accentColor = Color(0xFF2D988A),
    ),
    CollectibleCard(
      id = "blitz_sprinter",
      title = "Мастер блица",
      quote = "Чистый адреналин 90 секунд без бустеров за донат.",
      conditionText = "Наберите 800 очков в режиме «Блиц»",
      badgeSymbol = "90с",
      accentColor = Color(0xFFE05D42),
    ),
    CollectibleCard(
      id = "campaign_explorer",
      title = "Хранитель мозаики",
      quote = "Пять авторских уровней пройдены честной логикой.",
      conditionText = "Пройдите 5 уровней кампании",
      badgeSymbol = "★5",
      accentColor = Color(0xFF3E6BB8),
    ),
    CollectibleCard(
      id = "daily_finisher",
      title = "Расклад дня",
      quote = "Один общий уровень для всех — честное соревнование.",
      conditionText = "Пройдите «Расклад дня»",
      badgeSymbol = "24ч",
      accentColor = Color(0xFF3E6BB8),
    ),
    CollectibleCard(
      id = "streak_3",
      title = "Три дня подряд",
      quote = "Возвращаетесь, потому что хочется, а не из-за таймера энергии.",
      conditionText = "Серия 3 дня в «Раскладе дня»",
      badgeSymbol = "3д",
      accentColor = Color(0xFF9A5791),
    ),
    CollectibleCard(
      id = "clean_table",
      title = "Чистый стол",
      quote = "Идеальная тишина пустого поля — лучшая награда.",
      conditionText = "Полностью очистите поле 9×9",
      badgeSymbol = "✦",
      accentColor = Color(0xFF689D52),
    ),
    CollectibleCard(
      id = "score_1500",
      title = "Мастер самоцветов",
      quote = "1 500 очков чистой стратегии без подсказок за монеты.",
      conditionText = "Наберите 1 500 очков в Дзене",
      badgeSymbol = "1.5K",
      accentColor = Color(0xFFE05D42),
    ),
    CollectibleCard(
      id = "score_4000",
      title = "Легенда честности",
      quote = "Ноль трекеров, ноль интернета, 100% удовольствия.",
      conditionText = "Наберите 4 000 очков в Дзене",
      badgeSymbol = "4K",
      accentColor = Color(0xFFF2B625),
    ),
  )

  val levels: List<CampaignLevel> = buildLevels()

  fun findLevel(id: Int): CampaignLevel =
    levels.firstOrNull { it.id == id } ?: levels.first()

  private fun buildLevels(): List<CampaignLevel> {
    fun grid(vararg entries: Pair<Pair<Int, Int>, BoardCell>): List<List<BoardCell?>> {
      val b = MutableList(PuzzleEngine.GRID_SIZE) { MutableList<BoardCell?>(PuzzleEngine.GRID_SIZE) { null } }
      for ((pos, cell) in entries) {
        b[pos.first][pos.second] = cell
      }
      return b.map { it.toList() }
    }

    fun normal(c: BlockColor) = BoardCell(c, CellKind.NORMAL)
    fun gold(c: BlockColor = BlockColor.OCHRE) = BoardCell(c, CellKind.GOLDEN_TARGET)
    fun ice(c: BlockColor, hits: Int = 1) = BoardCell(c, CellKind.FROZEN, iceHits = hits)

    return listOf(
      CampaignLevel(
        id = 1,
        title = "Первые камеры",
        subtitle = "Собирайте линии или квадраты 3×3",
        difficulty = "Лёгкий",
        maxMoves = null,
        objective = LevelObjective.ClearZones(4),
        starScores = Triple(400, 750, 1100),
        boardBuilder = {
          grid(
            (3 to 3) to normal(BlockColor.TEAL), (3 to 4) to normal(BlockColor.TEAL), (3 to 5) to normal(BlockColor.CORAL),
            (4 to 3) to normal(BlockColor.OCHRE), (4 to 5) to normal(BlockColor.CORAL),
            (5 to 3) to normal(BlockColor.TEAL), (5 to 4) to normal(BlockColor.OCHRE),
          )
        },
      ),
      CampaignLevel(
        id = 2,
        title = "Золотая жила",
        subtitle = "Соберите золотые самоцветы в линиях",
        difficulty = "Лёгкий",
        maxMoves = 18,
        objective = LevelObjective.CollectGolden(4),
        starScores = Triple(550, 900, 1300),
        boardBuilder = {
          grid(
            (2 to 1) to normal(BlockColor.COBALT), (2 to 2) to gold(), (2 to 5) to normal(BlockColor.COBALT), (2 to 6) to gold(),
            (4 to 3) to normal(BlockColor.SAGE), (4 to 4) to gold(), (4 to 5) to normal(BlockColor.SAGE),
            (6 to 2) to gold(), (6 to 3) to normal(BlockColor.CORAL), (6 to 6) to normal(BlockColor.CORAL),
          )
        },
      ),
      CampaignLevel(
        id = 3,
        title = "Тройной фокус",
        subtitle = "Закрывайте 3×3 камеры мозаики",
        difficulty = "Лёгкий",
        maxMoves = 20,
        objective = LevelObjective.ClearChambers(2),
        starScores = Triple(600, 1000, 1450),
        boardBuilder = {
          grid(
            (0 to 0) to normal(BlockColor.CORAL), (0 to 1) to normal(BlockColor.CORAL), (1 to 0) to normal(BlockColor.OCHRE),
            (1 to 2) to normal(BlockColor.TEAL), (2 to 1) to normal(BlockColor.TEAL),
            (6 to 6) to normal(BlockColor.PLUM), (6 to 7) to normal(BlockColor.PLUM), (7 to 8) to normal(BlockColor.COBALT),
            (8 to 6) to normal(BlockColor.COBALT), (8 to 7) to normal(BlockColor.SAGE),
          )
        },
      ),
      CampaignLevel(
        id = 4,
        title = "Тонкий лёд",
        subtitle = "Первый клир раскалывает ледяную печать",
        difficulty = "Средний",
        maxMoves = 22,
        objective = LevelObjective.MeltIce(4),
        starScores = Triple(700, 1150, 1600),
        boardBuilder = {
          grid(
            (1 to 4) to ice(BlockColor.COBALT), (3 to 4) to ice(BlockColor.TEAL),
            (4 to 1) to ice(BlockColor.COBALT), (4 to 7) to ice(BlockColor.TEAL),
            (4 to 3) to normal(BlockColor.OCHRE), (4 to 5) to normal(BlockColor.OCHRE),
            (5 to 4) to normal(BlockColor.SAGE),
          )
        },
      ),
      CampaignLevel(
        id = 5,
        title = "Кристальный крест",
        subtitle = "Золотые камни в самом центре поля",
        difficulty = "Средний",
        maxMoves = 21,
        objective = LevelObjective.CollectGolden(5),
        starScores = Triple(800, 1300, 1800),
        boardBuilder = {
          grid(
            (1 to 4) to gold(), (4 to 1) to gold(), (4 to 4) to gold(), (4 to 7) to gold(), (7 to 4) to gold(),
            (3 to 4) to normal(BlockColor.PLUM), (5 to 4) to normal(BlockColor.PLUM),
            (4 to 3) to normal(BlockColor.TEAL), (4 to 5) to normal(BlockColor.TEAL),
          )
        },
      ),
      CampaignLevel(
        id = 6,
        title = "Симметрия сада",
        subtitle = "Семь чистых линий или камер за 22 хода",
        difficulty = "Средний",
        maxMoves = 22,
        objective = LevelObjective.ClearZones(7),
        starScores = Triple(950, 1450, 2000),
        boardBuilder = {
          grid(
            (2 to 2) to normal(BlockColor.SAGE), (2 to 6) to normal(BlockColor.SAGE),
            (6 to 2) to normal(BlockColor.CORAL), (6 to 6) to normal(BlockColor.CORAL),
            (3 to 4) to normal(BlockColor.OCHRE), (4 to 3) to normal(BlockColor.OCHRE),
            (4 to 5) to normal(BlockColor.OCHRE), (5 to 4) to normal(BlockColor.OCHRE),
          )
        },
      ),
      CampaignLevel(
        id = 7,
        title = "Ледяная корона",
        subtitle = "Растопите 6 ледяных печатей",
        difficulty = "Средний",
        maxMoves = 24,
        objective = LevelObjective.MeltIce(6),
        starScores = Triple(1000, 1550, 2100),
        boardBuilder = {
          grid(
            (0 to 3) to ice(BlockColor.COBALT), (0 to 5) to ice(BlockColor.COBALT),
            (2 to 4) to ice(BlockColor.TEAL), (4 to 2) to ice(BlockColor.TEAL),
            (4 to 6) to ice(BlockColor.COBALT), (6 to 4) to ice(BlockColor.TEAL),
            (1 to 4) to normal(BlockColor.SAGE), (7 to 4) to normal(BlockColor.SAGE),
          )
        },
      ),
      CampaignLevel(
        id = 8,
        title = "Мастер камер",
        subtitle = "Закройте 4 камеры 3×3",
        difficulty = "Сложный",
        maxMoves = 24,
        objective = LevelObjective.ClearChambers(4),
        starScores = Triple(1100, 1700, 2300),
        boardBuilder = {
          grid(
            (0 to 0) to normal(BlockColor.CORAL), (1 to 1) to normal(BlockColor.OCHRE), (2 to 2) to normal(BlockColor.CORAL),
            (0 to 8) to normal(BlockColor.TEAL), (1 to 7) to normal(BlockColor.COBALT), (2 to 6) to normal(BlockColor.TEAL),
            (6 to 2) to normal(BlockColor.PLUM), (7 to 1) to normal(BlockColor.SAGE), (8 to 0) to normal(BlockColor.PLUM),
            (6 to 6) to normal(BlockColor.OCHRE), (7 to 7) to normal(BlockColor.CORAL), (8 to 8) to normal(BlockColor.OCHRE),
          )
        },
      ),
      CampaignLevel(
        id = 9,
        title = "Сокровищница",
        subtitle = "7 золотых самоцветов под охраной",
        difficulty = "Сложный",
        maxMoves = 24,
        objective = LevelObjective.CollectGolden(7),
        starScores = Triple(1200, 1850, 2500),
        boardBuilder = {
          grid(
            (1 to 1) to gold(), (1 to 7) to gold(), (3 to 3) to gold(), (3 to 5) to gold(),
            (5 to 4) to gold(), (7 to 1) to gold(), (7 to 7) to gold(),
            (4 to 3) to ice(BlockColor.COBALT), (4 to 5) to ice(BlockColor.COBALT),
          )
        },
      ),
      CampaignLevel(
        id = 10,
        title = "Десятый рубеж",
        subtitle = "10 очищенных линий и камер",
        difficulty = "Сложный",
        maxMoves = 26,
        objective = LevelObjective.ClearZones(10),
        starScores = Triple(1400, 2100, 2800),
        boardBuilder = {
          grid(
            (2 to 3) to normal(BlockColor.TEAL), (2 to 4) to normal(BlockColor.TEAL), (2 to 5) to normal(BlockColor.TEAL),
            (6 to 3) to normal(BlockColor.CORAL), (6 to 4) to normal(BlockColor.CORAL), (6 to 5) to normal(BlockColor.CORAL),
            (4 to 1) to ice(BlockColor.COBALT), (4 to 7) to ice(BlockColor.COBALT),
          )
        },
      ),
      CampaignLevel(
        id = 11,
        title = "Вечная мерзлота",
        subtitle = "Двойной лёд требует повторной очистки",
        difficulty = "Сложный",
        maxMoves = 25,
        objective = LevelObjective.MeltIce(8),
        starScores = Triple(1400, 2100, 2900),
        boardBuilder = {
          grid(
            (3 to 3) to ice(BlockColor.COBALT, hits = 2), (3 to 5) to ice(BlockColor.COBALT, hits = 2),
            (5 to 3) to ice(BlockColor.TEAL, hits = 2), (5 to 5) to ice(BlockColor.TEAL, hits = 2),
            (1 to 4) to ice(BlockColor.PLUM), (7 to 4) to ice(BlockColor.PLUM),
            (4 to 1) to ice(BlockColor.SAGE), (4 to 7) to ice(BlockColor.SAGE),
          )
        },
      ),
      CampaignLevel(
        id = 12,
        title = "Золотой лабиринт",
        subtitle = "8 самоцветов в шахматном порядке",
        difficulty = "Эксперт",
        maxMoves = 26,
        objective = LevelObjective.CollectGolden(8),
        starScores = Triple(1500, 2300, 3100),
        boardBuilder = {
          grid(
            (0 to 4) to gold(), (2 to 2) to gold(), (2 to 6) to gold(), (4 to 0) to gold(),
            (4 to 8) to gold(), (6 to 2) to gold(), (6 to 6) to gold(), (8 to 4) to gold(),
            (4 to 4) to ice(BlockColor.COBALT, hits = 2),
            (3 to 4) to normal(BlockColor.SAGE), (5 to 4) to normal(BlockColor.SAGE),
          )
        },
      ),
      CampaignLevel(
        id = 13,
        title = "Архитектор 3×3",
        subtitle = "Закройте 5 камер 3×3 без лишних ходов",
        difficulty = "Эксперт",
        maxMoves = 25,
        objective = LevelObjective.ClearChambers(5),
        starScores = Triple(1600, 2400, 3200),
        boardBuilder = {
          grid(
            (1 to 1) to ice(BlockColor.TEAL), (1 to 4) to ice(BlockColor.TEAL), (1 to 7) to ice(BlockColor.TEAL),
            (4 to 1) to normal(BlockColor.OCHRE), (4 to 4) to normal(BlockColor.CORAL), (4 to 7) to normal(BlockColor.OCHRE),
            (7 to 1) to ice(BlockColor.PLUM), (7 to 4) to ice(BlockColor.PLUM), (7 to 7) to ice(BlockColor.PLUM),
          )
        },
      ),
      CampaignLevel(
        id = 14,
        title = "Гранд-каскад",
        subtitle = "12 линий и камер с ледяными узлами",
        difficulty = "Эксперт",
        maxMoves = 28,
        objective = LevelObjective.ClearZones(12),
        starScores = Triple(1800, 2700, 3600),
        boardBuilder = {
          grid(
            (2 to 2) to ice(BlockColor.COBALT, hits = 2), (2 to 6) to ice(BlockColor.COBALT, hits = 2),
            (6 to 2) to ice(BlockColor.TEAL, hits = 2), (6 to 6) to ice(BlockColor.TEAL, hits = 2),
            (4 to 3) to normal(BlockColor.CORAL), (4 to 4) to normal(BlockColor.OCHRE), (4 to 5) to normal(BlockColor.CORAL),
          )
        },
      ),
      CampaignLevel(
        id = 15,
        title = "Абсолютная гармония",
        subtitle = "Финальное испытание мастера мозаики",
        difficulty = "Мастер",
        maxMoves = 28,
        objective = LevelObjective.CollectGolden(9),
        starScores = Triple(2000, 3000, 4200),
        boardBuilder = {
          grid(
            (0 to 0) to gold(), (0 to 4) to gold(), (0 to 8) to gold(),
            (4 to 0) to gold(), (4 to 4) to gold(), (4 to 8) to gold(),
            (8 to 0) to gold(), (8 to 4) to gold(), (8 to 8) to gold(),
            (2 to 4) to ice(BlockColor.COBALT, hits = 2), (6 to 4) to ice(BlockColor.COBALT, hits = 2),
            (4 to 2) to ice(BlockColor.TEAL, hits = 2), (4 to 6) to ice(BlockColor.TEAL, hits = 2),
          )
        },
      ),
    )
  }
}
