package com.example

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.model.GameMode
import com.example.ui.components.SettingsDialog
import com.example.ui.screens.CircuitReferenceScreen
import com.example.ui.screens.GameScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.Level3Screen
import com.example.ui.theme.DryAllTheme
import com.example.viewmodel.AppViewModel
import com.example.viewmodel.TroubleshootingViewModel

object Routes {
    const val HOME = "home"
    const val GAME_1 = "game_complete_cycle"
    const val GAME_2 = "game_build_system"
    const val LEVEL_3 = "level3_troubleshooting"
    const val REFERENCE = "circuit_reference"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                scrim = Color.Transparent.toArgb(),
                darkScrim = Color.Transparent.toArgb()
            ),
            navigationBarStyle = SystemBarStyle.light(
                scrim = Color.Transparent.toArgb(),
                darkScrim = Color.Transparent.toArgb()
            )
        )
        setContent {
            DryAllTheme {
                DryAllMasterApp()
            }
        }
    }
}

@Composable
private fun DryAllMasterApp(
    viewModel: AppViewModel = viewModel(),
    troubleshootingViewModel: TroubleshootingViewModel = viewModel()
) {
    val navController = rememberNavController()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val gameState by viewModel.gameState.collectAsStateWithLifecycle()
    val level3State by troubleshootingViewModel.uiState.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    var showSettings by remember { mutableStateOf(false) }

    // Keep timers paused automatically whenever the settings dialog is visible
    LaunchedEffect(showSettings) {
        viewModel.setSettingsSheetOpen(showSettings)
        troubleshootingViewModel.setSettingsSheetOpen(showSettings)
    }

    // Apply Android immersive full-screen bars when enabled inside a game screen
    val view = LocalView.current
    val inGame = currentRoute == Routes.GAME_1 ||
        currentRoute == Routes.GAME_2 ||
        currentRoute == Routes.LEVEL_3
    LaunchedEffect(settings.fullScreen, inGame) {
        val window = (view.context as? Activity)?.window ?: return@LaunchedEffect
        val controller = WindowCompat.getInsetsController(window, view)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        if (settings.fullScreen && inGame) {
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    NavHost(
        navController = navController,
        startDestination = Routes.HOME
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                settings = settings,
                onStartGame1 = {
                    viewModel.startNewGame(GameMode.COMPLETE_CYCLE)
                    navController.navigate(Routes.GAME_1) {
                        launchSingleTop = true
                    }
                },
                onStartGame2 = {
                    viewModel.startNewGame(GameMode.BUILD_SYSTEM)
                    navController.navigate(Routes.GAME_2) {
                        launchSingleTop = true
                    }
                },
                onStartLevel3 = {
                    troubleshootingViewModel.startNewChallenge(settings.timerSeconds)
                    navController.navigate(Routes.LEVEL_3) {
                        launchSingleTop = true
                    }
                },
                onOpenReference = {
                    navController.navigate(Routes.REFERENCE) {
                        launchSingleTop = true
                    }
                },
                onOpenSettings = { showSettings = true }
            )
        }

        composable(Routes.GAME_1) {
            GameScreen(
                mode = GameMode.COMPLETE_CYCLE,
                state = gameState,
                settings = settings,
                viewModel = viewModel,
                onOpenSettings = { showSettings = true },
                onNavigateHome = {
                    navController.popBackStack(Routes.HOME, inclusive = false)
                }
            )
        }

        composable(Routes.GAME_2) {
            GameScreen(
                mode = GameMode.BUILD_SYSTEM,
                state = gameState,
                settings = settings,
                viewModel = viewModel,
                onOpenSettings = { showSettings = true },
                onNavigateHome = {
                    navController.popBackStack(Routes.HOME, inclusive = false)
                }
            )
        }

        composable(Routes.LEVEL_3) {
            Level3Screen(
                state = level3State,
                settings = settings,
                viewModel = troubleshootingViewModel,
                onToggleSound = { viewModel.setSoundEnabled(!settings.soundEnabled) },
                onToggleFullScreen = { viewModel.setFullScreen(!settings.fullScreen) },
                onOpenSettings = { showSettings = true },
                onNavigateHome = {
                    navController.popBackStack(Routes.HOME, inclusive = false)
                }
            )
        }

        composable(Routes.REFERENCE) {
            CircuitReferenceScreen(
                settings = settings,
                onCoaxialRoleChange = { viewModel.updateCoaxialRole(it) },
                onOpenSettings = { showSettings = true },
                onBack = { navController.popBackStack() }
            )
        }
    }

    if (showSettings) {
        SettingsDialog(
            settings = settings,
            onDismiss = { showSettings = false },
            onDifficultyChange = { viewModel.updateDifficulty(it) },
            onTimerChange = { viewModel.updateTimerSeconds(it) },
            onSoundChange = { viewModel.setSoundEnabled(it) },
            onFullScreenChange = { viewModel.setFullScreen(it) },
            onPopupsChange = { viewModel.setShowEducationalPopups(it) },
            onCoaxialRoleChange = { viewModel.updateCoaxialRole(it) },
            onSuctionArrangementChange = { viewModel.updateSuctionArrangement(it) }
        )
    }
}
