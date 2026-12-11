package com.example

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.model.GameMode
import com.example.ui.PuzzleViewModel
import com.example.ui.components.SettingsSheet
import com.example.ui.screens.CollectionScreen
import com.example.ui.screens.GameScreen
import com.example.ui.screens.LevelsScreen
import com.example.ui.theme.HonestPuzzleTheme
import com.example.ui.theme.LocalPuzzleTheme

const val ROUTE_PLAY = "play"
const val ROUTE_LEVELS = "levels"
const val ROUTE_LEVEL_PLAY = "level_play"
const val ROUTE_DAILY = "daily"
const val ROUTE_COLLECTION = "collection"

private data class NavDestination(
  val route: String,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val viewModel: PuzzleViewModel = viewModel()
      val uiState by viewModel.uiState.collectAsStateWithLifecycle()

      HonestPuzzleTheme(puzzleTheme = uiState.activeTheme) {
        SyncSystemBarAppearance(isDarkTheme = uiState.activeTheme.isDark)
        HonestPuzzleApp(viewModel = viewModel)
      }
    }
  }
}

@Composable
private fun SyncSystemBarAppearance(isDarkTheme: Boolean) {
  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window ?: return@SideEffect
      val controller = WindowCompat.getInsetsController(window, view)
      controller.isAppearanceLightStatusBars = !isDarkTheme
      controller.isAppearanceLightNavigationBars = !isDarkTheme
    }
  }
}

@Composable
private fun HonestPuzzleApp(viewModel: PuzzleViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val theme = LocalPuzzleTheme.current
  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route ?: ROUTE_PLAY
  var showSettings by remember { mutableStateOf(false) }
  var lastPlaySubMode by remember { mutableStateOf(GameMode.ZEN) }

  val destinations = remember {
    listOf(
      NavDestination(
        route = ROUTE_PLAY,
        labelRes = R.string.nav_play,
        selectedIcon = Icons.Filled.Extension,
        unselectedIcon = Icons.Outlined.Extension,
        testTag = "nav_play",
      ),
      NavDestination(
        route = ROUTE_LEVELS,
        labelRes = R.string.nav_levels,
        selectedIcon = Icons.Filled.Flag,
        unselectedIcon = Icons.Outlined.Flag,
        testTag = "nav_levels",
      ),
      NavDestination(
        route = ROUTE_DAILY,
        labelRes = R.string.nav_daily,
        selectedIcon = Icons.Filled.CalendarToday,
        unselectedIcon = Icons.Outlined.CalendarToday,
        testTag = "nav_daily",
      ),
      NavDestination(
        route = ROUTE_COLLECTION,
        labelRes = R.string.nav_collection,
        selectedIcon = Icons.Filled.CollectionsBookmark,
        unselectedIcon = Icons.Outlined.CollectionsBookmark,
        testTag = "nav_collection",
      ),
    )
  }

  val navigateToTab: (String) -> Unit = { route ->
    when (route) {
      ROUTE_PLAY -> viewModel.setMode(lastPlaySubMode)
      ROUTE_DAILY -> viewModel.setMode(GameMode.DAILY)
      else -> viewModel.pauseBlitzTimer()
    }
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) {
        saveState = true
      }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val isWideScreen = maxWidth >= 700.dp

    Scaffold(
      contentWindowInsets = WindowInsets.safeDrawing,
      containerColor = theme.bgBottom,
      bottomBar = {
        if (!isWideScreen) {
          NavigationBar(
            containerColor = theme.surface,
            contentColor = theme.textPrimary,
            tonalElevation = 2.dp,
          ) {
            destinations.forEach { item ->
              val selected = currentRoute == item.route ||
                (item.route == ROUTE_LEVELS && currentRoute == ROUTE_LEVEL_PLAY)
              NavigationBarItem(
                selected = selected,
                onClick = { navigateToTab(item.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                    contentDescription = stringResource(item.labelRes),
                  )
                },
                label = {
                  Text(
                    text = stringResource(item.labelRes),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                  )
                },
                colors = NavigationBarItemDefaults.colors(
                  selectedIconColor = theme.accent,
                  selectedTextColor = theme.accent,
                  indicatorColor = theme.accent.copy(alpha = 0.14f),
                  unselectedIconColor = theme.textSecondary,
                  unselectedTextColor = theme.textSecondary,
                ),
                modifier = Modifier.testTag(item.testTag),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        if (isWideScreen) {
          NavigationRail(
            containerColor = theme.surface,
            contentColor = theme.textPrimary,
            modifier = Modifier.fillMaxHeight(),
          ) {
            destinations.forEach { item ->
              val selected = currentRoute == item.route ||
                (item.route == ROUTE_LEVELS && currentRoute == ROUTE_LEVEL_PLAY)
              NavigationRailItem(
                selected = selected,
                onClick = { navigateToTab(item.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                    contentDescription = stringResource(item.labelRes),
                  )
                },
                label = { Text(text = stringResource(item.labelRes)) },
                colors = NavigationRailItemDefaults.colors(
                  selectedIconColor = theme.accent,
                  selectedTextColor = theme.accent,
                  indicatorColor = theme.accent.copy(alpha = 0.14f),
                  unselectedIconColor = theme.textSecondary,
                  unselectedTextColor = theme.textSecondary,
                ),
                modifier = Modifier.testTag(item.testTag),
              )
            }
          }
        }

        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
          NavHost(
            navController = navController,
            startDestination = ROUTE_PLAY,
            modifier = Modifier.fillMaxSize(),
          ) {
            composable(ROUTE_PLAY) {
              GameScreen(
                uiState = uiState,
                showPlayModeSwitcher = true,
                onSelectPlayMode = { mode ->
                  lastPlaySubMode = mode
                  viewModel.setMode(mode)
                },
                onPickup = viewModel::onPiecePickup,
                onCellHoverChanged = viewModel::onCellHoverChanged,
                onRotateTrayPiece = viewModel::rotateTrayPiece,
                onSwapWithHold = viewModel::swapWithHoldPocket,
                onPlacePiece = viewModel::placePiece,
                onRestart = viewModel::restartCurrentMode,
                onToggleSound = viewModel::toggleSound,
                onOpenSettings = { showSettings = true },
              )
            }
            composable(ROUTE_LEVELS) {
              LevelsScreen(
                progress = uiState.progress,
                onStartLevel = { levelId ->
                  viewModel.startLevel(levelId)
                  navController.navigate(ROUTE_LEVEL_PLAY) {
                    launchSingleTop = true
                  }
                },
              )
            }
            composable(ROUTE_LEVEL_PLAY) {
              GameScreen(
                uiState = uiState,
                showPlayModeSwitcher = false,
                onSelectPlayMode = {},
                onBackFromLevel = {
                  navController.popBackStack()
                },
                onNextLevel = { nextId ->
                  viewModel.startLevel(nextId)
                },
                onPickup = viewModel::onPiecePickup,
                onCellHoverChanged = viewModel::onCellHoverChanged,
                onRotateTrayPiece = viewModel::rotateTrayPiece,
                onSwapWithHold = viewModel::swapWithHoldPocket,
                onPlacePiece = viewModel::placePiece,
                onRestart = viewModel::restartCurrentMode,
                onToggleSound = viewModel::toggleSound,
                onOpenSettings = { showSettings = true },
              )
            }
            composable(ROUTE_DAILY) {
              GameScreen(
                uiState = uiState,
                showPlayModeSwitcher = false,
                onSelectPlayMode = {},
                onPickup = viewModel::onPiecePickup,
                onCellHoverChanged = viewModel::onCellHoverChanged,
                onRotateTrayPiece = viewModel::rotateTrayPiece,
                onSwapWithHold = viewModel::swapWithHoldPocket,
                onPlacePiece = viewModel::placePiece,
                onRestart = viewModel::restartCurrentMode,
                onToggleSound = viewModel::toggleSound,
                onOpenSettings = { showSettings = true },
              )
            }
            composable(ROUTE_COLLECTION) {
              CollectionScreen(
                progress = uiState.progress,
                onSelectTheme = viewModel::selectTheme,
              )
            }
          }
        }
      }
    }

    AnimatedVisibility(
      visible = uiState.unlockBanner != null,
      enter = fadeIn() + slideInVertically { -it },
      exit = fadeOut() + slideOutVertically { -it },
      modifier = Modifier
        .align(Alignment.TopCenter)
        .statusBarsPadding()
        .padding(top = 12.dp, start = 20.dp, end = 20.dp),
    ) {
      val banner = uiState.unlockBanner
      if (banner != null) {
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = theme.surface,
          shadowElevation = 8.dp,
          onClick = viewModel::dismissUnlockBanner,
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.AutoAwesome,
              contentDescription = null,
              tint = theme.accent,
              modifier = Modifier.size(22.dp),
            )
            Column {
              Text(
                text = banner.title,
                style = MaterialTheme.typography.titleMedium,
                color = theme.textPrimary,
              )
              if (banner.subtitle.isNotEmpty()) {
                Text(
                  text = banner.subtitle,
                  style = MaterialTheme.typography.bodyMedium,
                  color = theme.textSecondary,
                )
              }
            }
          }
        }
      }
    }
  }

  if (showSettings) {
    SettingsSheet(
      progress = uiState.progress,
      onToggleSound = viewModel::toggleSound,
      onToggleHaptics = viewModel::toggleHaptics,
      onDismiss = { showSettings = false },
    )
  }
}
