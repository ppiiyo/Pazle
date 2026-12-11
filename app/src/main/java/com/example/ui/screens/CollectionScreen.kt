package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PuzzleCatalog
import com.example.model.BlockColor
import com.example.model.CollectibleCard
import com.example.model.PlayerProgress
import com.example.model.PuzzleTheme
import com.example.ui.components.AmbientMosaicBackground
import com.example.ui.components.drawSculptedGemTile
import com.example.ui.theme.LocalPuzzleTheme
import java.text.NumberFormat
import java.util.Locale

@Composable
fun CollectionScreen(
  progress: PlayerProgress,
  onSelectTheme: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val theme = LocalPuzzleTheme.current
  val nf = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("ru-RU")) }
  var inspectedCard by remember { mutableStateOf<CollectibleCard?>(null) }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    AmbientMosaicBackground(theme = theme)

    LazyColumn(
      modifier = Modifier
        .widthIn(max = 640.dp)
        .fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      item {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = stringResource(R.string.collection_title),
            style = MaterialTheme.typography.headlineMedium,
            color = theme.textPrimary,
          )
          Text(
            text = "Открывайте тактильные темы и открытки честности без покупок",
            style = MaterialTheme.typography.bodyMedium,
            color = theme.textSecondary,
          )
        }
      }

      // Lifetime Stats Strip
      item {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = theme.surface.copy(alpha = 0.94f),
          tonalElevation = 1.dp,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 14.dp, horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
          ) {
            StatPill(label = "Дзен", value = nf.format(progress.bestZenScore))
            StatPill(label = "Блиц", value = nf.format(progress.bestBlitzScore))
            StatPill(label = "Звёзды", value = "${progress.levelStars.values.sum()}/${PuzzleCatalog.levels.size * 3}")
            StatPill(label = "Серия", value = "${progress.bestDailyStreak} д.")
          }
        }
      }

      // Themes Section
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Palette,
              contentDescription = null,
              tint = theme.accent,
              modifier = Modifier.size(20.dp),
            )
            Text(
              text = stringResource(R.string.collection_themes_section),
              style = MaterialTheme.typography.titleLarge,
              color = theme.textPrimary,
            )
          }
          Text(
            text = stringResource(
              R.string.collection_unlocked_count,
              progress.unlockedThemeIds.size,
              PuzzleCatalog.themes.size,
            ),
            style = MaterialTheme.typography.labelMedium,
            color = theme.textSecondary,
          )
        }
      }

      item {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          items(PuzzleCatalog.themes, key = { it.id }) { itemTheme ->
            val unlocked = itemTheme.id in progress.unlockedThemeIds
            val active = itemTheme.id == progress.selectedThemeId
            ThemeCard(
              itemTheme = itemTheme,
              unlocked = unlocked,
              active = active,
              onSelect = { onSelectTheme(itemTheme.id) },
            )
          }
        }
      }

      // Collectible Cards Section
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Style,
              contentDescription = null,
              tint = theme.accent,
              modifier = Modifier.size(20.dp),
            )
            Text(
              text = stringResource(R.string.collection_cards_section),
              style = MaterialTheme.typography.titleLarge,
              color = theme.textPrimary,
            )
          }
          Text(
            text = stringResource(
              R.string.collection_unlocked_count,
              progress.unlockedCardIds.size,
              PuzzleCatalog.cards.size,
            ),
            style = MaterialTheme.typography.labelMedium,
            color = theme.textSecondary,
          )
        }
      }

      items(PuzzleCatalog.cards.chunked(2)) { pair ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          pair.forEach { card ->
            val unlocked = card.id in progress.unlockedCardIds
            CollectiblePostcard(
              card = card,
              unlocked = unlocked,
              onClick = { inspectedCard = card },
              modifier = Modifier.weight(1f),
            )
          }
          if (pair.size == 1) {
            Spacer(modifier = Modifier.weight(1f))
          }
        }
      }

      item { Spacer(modifier = Modifier.height(12.dp)) }
    }
  }

  val cardToView = inspectedCard
  if (cardToView != null) {
    val unlocked = cardToView.id in progress.unlockedCardIds
    AlertDialog(
      onDismissRequest = { inspectedCard = null },
      containerColor = theme.surface,
      titleContentColor = theme.textPrimary,
      textContentColor = theme.textSecondary,
      title = {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = cardToView.accentColor.copy(alpha = if (unlocked) 0.18f else 0.08f),
          ) {
            Text(
              text = cardToView.badgeSymbol,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = if (unlocked) cardToView.accentColor else theme.textSecondary,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            )
          }
          Text(
            text = cardToView.title,
            style = MaterialTheme.typography.titleLarge,
          )
        }
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = if (unlocked) "«${cardToView.quote}»" else "Открытка ещё запечатана.",
            style = MaterialTheme.typography.bodyLarge,
            color = theme.textPrimary,
          )
          Text(
            text = stringResource(R.string.card_locked_hint, cardToView.conditionText),
            style = MaterialTheme.typography.bodyMedium,
            color = theme.textSecondary,
          )
        }
      },
      confirmButton = {
        TextButton(onClick = { inspectedCard = null }) {
          Text(text = stringResource(R.string.cd_close), color = theme.accent)
        }
      },
    )
  }
}

@Composable
private fun StatPill(label: String, value: String) {
  val theme = LocalPuzzleTheme.current
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(
      text = value,
      style = MaterialTheme.typography.titleLarge,
      fontWeight = FontWeight.Bold,
      color = theme.textPrimary,
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = theme.textSecondary,
    )
  }
}

@Composable
private fun ThemeCard(
  itemTheme: PuzzleTheme,
  unlocked: Boolean,
  active: Boolean,
  onSelect: () -> Unit,
) {
  val activeTheme = LocalPuzzleTheme.current
  val borderColor = if (active) activeTheme.accent else activeTheme.boardSlotBorder.copy(alpha = 0.5f)

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = activeTheme.surface.copy(alpha = 0.96f),
    tonalElevation = if (active) 3.dp else 1.dp,
    modifier = Modifier
      .width(188.dp)
      .border(width = if (active) 2.dp else 1.dp, color = borderColor, shape = RoundedCornerShape(20.dp))
      .clip(RoundedCornerShape(20.dp))
      .clickable(enabled = unlocked) { onSelect() }
      .testTag("theme_card_${itemTheme.id}"),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Canvas(
        modifier = Modifier
          .fillMaxWidth()
          .height(82.dp)
          .alpha(if (unlocked) 1f else 0.55f),
      ) {
        drawRoundRect(
          color = itemTheme.boardContainer,
          topLeft = Offset.Zero,
          size = size,
          cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
        )
        val tileSize = 18.dp.toPx()
        val gap = 4.dp.toPx()
        val startX = (size.width - (tileSize * 4 + gap * 3)) / 2f
        val startY = (size.height - (tileSize * 2 + gap)) / 2f
        val sampleColors = listOf(
          BlockColor.CORAL,
          BlockColor.OCHRE,
          BlockColor.TEAL,
          BlockColor.COBALT,
          BlockColor.SAGE,
          BlockColor.PLUM,
          BlockColor.CORAL,
          BlockColor.OCHRE,
        )
        for (r in 0..1) {
          for (c in 0..3) {
            val color = sampleColors[r * 4 + c]
            val pal = itemTheme.tilePalettes[color] ?: itemTheme.tilePalettes.values.first()
            drawSculptedGemTile(
              topLeft = Offset(startX + c * (tileSize + gap), startY + r * (tileSize + gap)),
              tileSize = tileSize,
              palette = pal,
            )
          }
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = itemTheme.title,
          style = MaterialTheme.typography.titleMedium,
          color = activeTheme.textPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = if (unlocked) itemTheme.subtitle else itemTheme.unlockHint,
          style = MaterialTheme.typography.bodyMedium,
          color = activeTheme.textSecondary,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }

      if (unlocked) {
        Button(
          onClick = onSelect,
          enabled = !active,
          colors = ButtonDefaults.buttonColors(
            containerColor = activeTheme.accent,
            contentColor = activeTheme.accentOnColor,
            disabledContainerColor = activeTheme.surfaceVariant,
            disabledContentColor = activeTheme.textPrimary,
          ),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(40.dp),
        ) {
          if (active) {
            Icon(
              imageVector = Icons.Rounded.CheckCircle,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
          }
          Text(
            text = if (active) stringResource(R.string.theme_active) else stringResource(R.string.theme_apply),
            style = MaterialTheme.typography.labelLarge,
          )
        }
      } else {
        Surface(
          shape = CircleShape,
          color = activeTheme.surfaceVariant.copy(alpha = 0.7f),
          modifier = Modifier
            .fillMaxWidth()
            .height(40.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.Lock,
              contentDescription = null,
              tint = activeTheme.textSecondary,
              modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = stringResource(R.string.theme_locked),
              style = MaterialTheme.typography.labelLarge,
              color = activeTheme.textSecondary,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun CollectiblePostcard(
  card: CollectibleCard,
  unlocked: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val theme = LocalPuzzleTheme.current
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = if (unlocked) theme.surface.copy(alpha = 0.95f) else theme.surfaceVariant.copy(alpha = 0.45f),
    tonalElevation = if (unlocked) 2.dp else 0.dp,
    modifier = modifier
      .height(148.dp)
      .clip(RoundedCornerShape(18.dp))
      .clickable(onClick = onClick)
      .testTag("collectible_card_${card.id}"),
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(14.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = if (unlocked) card.accentColor.copy(alpha = 0.16f) else theme.surface,
        ) {
          Text(
            text = card.badgeSymbol,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = if (unlocked) card.accentColor else theme.textSecondary,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
          )
        }
        Icon(
          imageVector = if (unlocked) Icons.Rounded.CheckCircle else Icons.Rounded.Lock,
          contentDescription = null,
          tint = if (unlocked) card.accentColor else theme.textSecondary.copy(alpha = 0.6f),
          modifier = Modifier.size(18.dp),
        )
      }

      Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
          text = card.title,
          style = MaterialTheme.typography.titleMedium,
          color = if (unlocked) theme.textPrimary else theme.textSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = if (unlocked) card.quote else card.conditionText,
          style = MaterialTheme.typography.bodyMedium,
          color = theme.textSecondary,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}
