package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.PuzzleCatalog
import com.example.model.PuzzleTheme

val LocalPuzzleTheme = staticCompositionLocalOf { PuzzleCatalog.themes.first() }

@Composable
fun HonestPuzzleTheme(
  puzzleTheme: PuzzleTheme = PuzzleCatalog.themes.first(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (puzzleTheme.isDark) {
    darkColorScheme(
      primary = puzzleTheme.accent,
      onPrimary = puzzleTheme.accentOnColor,
      secondary = SageTeal,
      background = puzzleTheme.bgBottom,
      onBackground = puzzleTheme.textPrimary,
      surface = puzzleTheme.surface,
      onSurface = puzzleTheme.textPrimary,
      surfaceVariant = puzzleTheme.surfaceVariant,
      onSurfaceVariant = puzzleTheme.textSecondary,
      outline = puzzleTheme.boardSlotBorder,
    )
  } else {
    lightColorScheme(
      primary = puzzleTheme.accent,
      onPrimary = puzzleTheme.accentOnColor,
      secondary = SageTeal,
      background = puzzleTheme.bgTop,
      onBackground = puzzleTheme.textPrimary,
      surface = puzzleTheme.surface,
      onSurface = puzzleTheme.textPrimary,
      surfaceVariant = puzzleTheme.surfaceVariant,
      onSurfaceVariant = puzzleTheme.textSecondary,
      outline = puzzleTheme.boardSlotBorder,
    )
  }

  CompositionLocalProvider(LocalPuzzleTheme provides puzzleTheme) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = HonestTypography,
      content = content,
    )
  }
}
