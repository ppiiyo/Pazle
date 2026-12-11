package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.PuzzleCatalog
import com.example.model.CampaignLevel
import com.example.model.PlayerProgress
import com.example.ui.components.AmbientMosaicBackground
import com.example.ui.theme.LocalPuzzleTheme

@Composable
fun LevelsScreen(
  progress: PlayerProgress,
  onStartLevel: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val theme = LocalPuzzleTheme.current
  val levels = PuzzleCatalog.levels
  val totalStars = progress.levelStars.values.sum()
  val maxStars = levels.size * 3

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
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = "Уровни мозаики",
            style = MaterialTheme.typography.headlineMedium,
            color = theme.textPrimary,
          )
          Text(
            text = "Авторские испытания с золотыми самоцветами и ледяными печатями",
            style = MaterialTheme.typography.bodyMedium,
            color = theme.textSecondary,
          )
        }
      }

      item {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = theme.surface.copy(alpha = 0.94f),
          tonalElevation = 2.dp,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Пройдено ${progress.levelStars.size} из ${levels.size}",
                style = MaterialTheme.typography.titleMedium,
                color = theme.textPrimary,
              )
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Star,
                  contentDescription = null,
                  tint = theme.clearGlow,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = "$totalStars / $maxStars",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = theme.textPrimary,
                )
              }
            }
            LinearProgressIndicator(
              progress = { (totalStars.toFloat() / maxStars.coerceAtLeast(1)).coerceIn(0f, 1f) },
              modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(CircleShape),
              color = theme.accent,
              trackColor = theme.surfaceVariant,
            )
          }
        }
      }

      items(levels, key = { it.id }) { level ->
        val earnedStars = progress.levelStars[level.id] ?: 0
        LevelCard(
          level = level,
          earnedStars = earnedStars,
          onClick = { onStartLevel(level.id) },
        )
      }

      item { Spacer(modifier = Modifier.height(12.dp)) }
    }
  }
}

@Composable
private fun LevelCard(
  level: CampaignLevel,
  earnedStars: Int,
  onClick: () -> Unit,
) {
  val theme = LocalPuzzleTheme.current
  val completed = earnedStars > 0

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = theme.surface.copy(alpha = 0.94f),
    tonalElevation = 1.dp,
    modifier = Modifier
      .fillMaxWidth()
      .border(
        width = 1.dp,
        color = if (completed) theme.accent.copy(alpha = 0.45f) else theme.boardSlotBorder.copy(alpha = 0.4f),
        shape = RoundedCornerShape(20.dp),
      )
      .clip(RoundedCornerShape(20.dp))
      .clickable(onClick = onClick)
      .testTag("level_card_${level.id}"),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (completed) theme.accent else theme.surfaceVariant,
        modifier = Modifier.size(48.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Text(
            text = "${level.id}",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = if (completed) theme.accentOnColor else theme.textPrimary,
          )
        }
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(3.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = level.title,
            style = MaterialTheme.typography.titleMedium,
            color = theme.textPrimary,
          )
          Surface(
            shape = CircleShape,
            color = theme.surfaceVariant,
          ) {
            Text(
              text = level.difficulty,
              style = MaterialTheme.typography.labelSmall,
              color = theme.textSecondary,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            )
          }
        }
        Text(
          text = level.objective.description,
          style = MaterialTheme.typography.bodyMedium,
          color = theme.textSecondary,
        )
      }

      Column(
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
          for (s in 1..3) {
            Icon(
              imageVector = Icons.Rounded.Star,
              contentDescription = null,
              tint = if (s <= earnedStars) theme.clearGlow else theme.surfaceVariant,
              modifier = Modifier.size(16.dp),
            )
          }
        }
        Surface(
          shape = CircleShape,
          color = theme.accent.copy(alpha = 0.14f),
        ) {
          Icon(
            imageVector = Icons.Rounded.PlayArrow,
            contentDescription = "Играть уровень ${level.id}",
            tint = theme.accent,
            modifier = Modifier
              .padding(6.dp)
              .size(18.dp),
          )
        }
      }
    }
  }
}
