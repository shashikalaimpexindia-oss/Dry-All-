package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.model.ComponentType
import com.example.model.Difficulty
import com.example.model.FeedbackMessage
import com.example.model.FeedbackTone
import com.example.model.Game2Phase
import com.example.model.GameMode
import com.example.model.GameSettings
import com.example.model.PipeLineType
import com.example.ui.components.ComponentIllustration
import com.example.ui.components.ComponentInfoPopup
import com.example.ui.components.DragDropController
import com.example.ui.components.DragGhostOverlay
import com.example.ui.components.PauseDialog
import com.example.ui.components.PipeLegendStrip
import com.example.ui.components.SchematicCanvas
import com.example.ui.components.VictoryConfettiOverlay
import com.example.ui.components.draggableFromTray
import com.example.ui.components.rememberDragDropController
import com.example.ui.theme.DryAllForest
import com.example.ui.theme.DryAllGreen
import com.example.ui.theme.DryAllGreenLabel
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalDryAllColors
import com.example.ui.theme.PipeOutlineInk
import com.example.ui.theme.StatusCorrect
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusWarning
import com.example.viewmodel.AppViewModel
import com.example.viewmodel.GameUiState
import kotlinx.coroutines.delay

@Composable
fun GameScreen(
    mode: GameMode,
    state: GameUiState,
    settings: GameSettings,
    viewModel: AppViewModel,
    onOpenSettings: () -> Unit,
    onNavigateHome: () -> Unit
) {
    val dragController = rememberDragDropController()
    val haptic = LocalHapticFeedback.current

    // Initialize a fresh game session whenever entering GameScreen for a given mode
    LaunchedEffect(mode) {
        if (!state.isInitialized || state.mode != mode) {
            viewModel.startNewGame(mode)
        }
    }

    // Clear stale slot hit-boxes when blueprint layout changes
    LaunchedEffect(state.blueprint.config) {
        dragController.clearSlots()
    }

    DisposableEffect(Unit) {
        onDispose { dragController.cancelDrag() }
    }

    BackHandler {
        when {
            state.activePopup != null -> viewModel.dismissPopup()
            state.inspectingCorrectCircuit -> viewModel.reopenCompletionSummary()
            state.isPaused -> viewModel.setPaused(false)
            !state.isFinished -> viewModel.setPaused(true)
            else -> {
                viewModel.exitGameSession()
                onNavigateHome()
            }
        }
    }

    // Auto-dismiss transient feedback banner after 3.2 seconds
    var visibleFeedback by remember { mutableStateOf<FeedbackMessage?>(null) }
    LaunchedEffect(state.feedback?.id) {
        val fb = state.feedback
        if (fb != null) {
            visibleFeedback = fb
            delay(3200L)
            if (visibleFeedback?.id == fb.id) visibleFeedback = null
        }
    }

    // Haptic nudge on incorrect placement/pipe
    LaunchedEffect(state.wrongShakeTick) {
        if (state.wrongShakeTick > 0) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    val isPipingPhase = state.mode == GameMode.BUILD_SYSTEM &&
        state.game2Phase == Game2Phase.CONNECT_PIPES &&
        !state.inspectingCorrectCircuit

    val displayPlaced = remember(state.placedSlots, state.inspectingCorrectCircuit, state.blueprint) {
        if (state.inspectingCorrectCircuit) {
            state.blueprint.slots.associate { it.id to it.expected }
        } else {
            state.placedSlots
        }
    }
    val displayPipes = remember(state.connectedPipeIds, state.inspectingCorrectCircuit, state.blueprint) {
        if (state.inspectingCorrectCircuit) {
            state.blueprint.pipes.mapTo(mutableSetOf()) { it.id }
        } else {
            state.connectedPipeIds
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .onGloballyPositioned { coords ->
                if (coords.isAttached) {
                    dragController.rootWindowOffset = coords.positionInWindow()
                }
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(if (!settings.fullScreen) Modifier.statusBarsPadding() else Modifier)
        ) {
            // Top Industrial Telemetry HUD
            GameHudBar(
                state = state,
                settings = settings,
                onBack = {
                    if (state.inspectingCorrectCircuit) {
                        viewModel.reopenCompletionSummary()
                    } else if (!state.isFinished) {
                        viewModel.setPaused(true)
                    } else {
                        viewModel.exitGameSession()
                        onNavigateHome()
                    }
                },
                onHint = { viewModel.requestHint() },
                onToggleSound = { viewModel.toggleSound() },
                onToggleFullScreen = { viewModel.toggleFullScreen() },
                onRestart = { viewModel.restartCurrentGame() },
                onPause = { viewModel.setPaused(true) },
                onOpenSettings = onOpenSettings
            )

            // Banner when inspecting the assembled reference circuit after completion
            AnimatedVisibility(visible = state.inspectingCorrectCircuit) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = StatusCorrect
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.inspect_circuit_banner),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            modifier = Modifier.weight(1f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = { viewModel.reopenCompletionSummary() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = StatusCorrect
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("inspect_view_summary_button")
                        ) {
                            Icon(Icons.Rounded.Assessment, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = stringResource(R.string.inspect_open_summary),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }

            // Adaptive Workspace: Side-by-side (right panel) on wide/landscape screens; bottom tray on portrait phones
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val useSidePanel = maxWidth >= 660.dp

                if (useSidePanel) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            ) {
                                SchematicCanvas(
                                    blueprint = state.blueprint,
                                    placedSlots = displayPlaced,
                                    connectedPipeIds = displayPipes,
                                    difficulty = if (state.inspectingCorrectCircuit) Difficulty.BEGINNER else settings.difficulty,
                                    isBlankBuildMode = state.mode == GameMode.BUILD_SYSTEM && !state.inspectingCorrectCircuit,
                                    isPipingPhase = isPipingPhase,
                                    isFlowing = state.isCircuitFlowing,
                                    showSubtleFlow = state.mode == GameMode.COMPLETE_CYCLE && !state.isFinished,
                                    hoveredSlotId = dragController.hoveredSlotId,
                                    hintSlotId = state.hintSlotId,
                                    hintPipeId = state.hintPipeId,
                                    lastCorrectSlotId = state.lastCorrectSlotId,
                                    lastWrongSlotId = state.lastWrongSlotId,
                                    wrongShakeTick = state.wrongShakeTick,
                                    pipeSourceSlotId = state.pipeSourceSlotId,
                                    selectedPipeType = state.selectedPipeType,
                                    lastWrongPipe = state.lastWrongPipe,
                                    dragDropController = dragController,
                                    onSlotTapped = { viewModel.onSlotTapped(it) },
                                    modifier = Modifier.fillMaxSize()
                                )
                                FeedbackBannerOverlay(
                                    feedback = visibleFeedback,
                                    modifier = Modifier
                                        .align(Alignment.TopCenter)
                                        .padding(top = 8.dp, start = 12.dp, end = 12.dp)
                                )
                                if (state.isVictory && !state.showCompletionModal && !state.inspectingCorrectCircuit) {
                                    VictoryConfettiOverlay(modifier = Modifier.fillMaxSize())
                                }
                            }
                            if (state.mode == GameMode.COMPLETE_CYCLE || state.inspectingCorrectCircuit) {
                                Surface(
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    PipeLegendStrip(
                                        compact = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                            .then(if (!settings.fullScreen) Modifier.navigationBarsPadding() else Modifier)
                                    )
                                }
                            }
                        }

                        if (!state.inspectingCorrectCircuit) {
                            VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            ComponentOrPipePanel(
                                state = state,
                                isPipingPhase = isPipingPhase,
                                isHorizontalTray = false,
                                dragController = dragController,
                                onSelectComponent = { viewModel.selectBankComponent(it) },
                                onAttemptDrop = { comp, slotId -> viewModel.attemptPlaceComponent(comp, slotId) },
                                onSelectPipeType = { viewModel.selectPipeType(it) },
                                onClearPipeSource = { viewModel.clearPipeSource() },
                                modifier = Modifier
                                    .width(248.dp)
                                    .fillMaxHeight()
                                    .then(if (!settings.fullScreen) Modifier.navigationBarsPadding() else Modifier)
                            )
                        }
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            SchematicCanvas(
                                blueprint = state.blueprint,
                                placedSlots = displayPlaced,
                                connectedPipeIds = displayPipes,
                                difficulty = if (state.inspectingCorrectCircuit) Difficulty.BEGINNER else settings.difficulty,
                                isBlankBuildMode = state.mode == GameMode.BUILD_SYSTEM && !state.inspectingCorrectCircuit,
                                isPipingPhase = isPipingPhase,
                                isFlowing = state.isCircuitFlowing,
                                showSubtleFlow = state.mode == GameMode.COMPLETE_CYCLE && !state.isFinished,
                                hoveredSlotId = dragController.hoveredSlotId,
                                hintSlotId = state.hintSlotId,
                                hintPipeId = state.hintPipeId,
                                lastCorrectSlotId = state.lastCorrectSlotId,
                                lastWrongSlotId = state.lastWrongSlotId,
                                wrongShakeTick = state.wrongShakeTick,
                                pipeSourceSlotId = state.pipeSourceSlotId,
                                selectedPipeType = state.selectedPipeType,
                                lastWrongPipe = state.lastWrongPipe,
                                dragDropController = dragController,
                                onSlotTapped = { viewModel.onSlotTapped(it) },
                                modifier = Modifier.fillMaxSize()
                            )
                            FeedbackBannerOverlay(
                                feedback = visibleFeedback,
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 6.dp, start = 10.dp, end = 10.dp)
                            )
                            if (state.isVictory && !state.showCompletionModal && !state.inspectingCorrectCircuit) {
                                VictoryConfettiOverlay(modifier = Modifier.fillMaxSize())
                            }
                        }

                        if (state.mode == GameMode.COMPLETE_CYCLE || state.inspectingCorrectCircuit) {
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                PipeLegendStrip(
                                    compact = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                        .then(
                                            if (state.inspectingCorrectCircuit && !settings.fullScreen) Modifier.navigationBarsPadding()
                                            else Modifier
                                        )
                                )
                            }
                        }

                        if (!state.inspectingCorrectCircuit) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            ComponentOrPipePanel(
                                state = state,
                                isPipingPhase = isPipingPhase,
                                isHorizontalTray = true,
                                dragController = dragController,
                                onSelectComponent = { viewModel.selectBankComponent(it) },
                                onAttemptDrop = { comp, slotId -> viewModel.attemptPlaceComponent(comp, slotId) },
                                onSelectPipeType = { viewModel.selectPipeType(it) },
                                onClearPipeSource = { viewModel.clearPipeSource() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surface)
                                    .then(if (!settings.fullScreen) Modifier.navigationBarsPadding() else Modifier)
                            )
                        }
                    }
                }
            }
        }

        // Lifted drag-and-drop ghost & snap-back animation layer
        DragGhostOverlay(controller = dragController)

        // Educational popup shown on correct placement or inspecting a component
        val popup = state.activePopup
        if (popup != null) {
            ComponentInfoPopup(
                component = popup.component,
                config = state.blueprint.config,
                fromCorrectPlacement = popup.fromCorrectPlacement,
                onDismiss = { viewModel.dismissPopup() }
            )
        }

        // Pause dialog
        if (state.isPaused && !state.isFinished) {
            PauseDialog(
                onResume = { viewModel.setPaused(false) },
                onRestart = { viewModel.restartCurrentGame() },
                onOpenSettings = onOpenSettings,
                onExitHome = {
                    viewModel.exitGameSession()
                    onNavigateHome()
                }
            )
        }

        // Completion / Timeout dialog
        if (state.showCompletionModal) {
            CompletionDialog(
                state = state,
                onPlayAgain = { viewModel.restartCurrentGame() },
                onViewCorrectCircuit = { viewModel.openCorrectCircuitInspection() },
                onExitHome = {
                    viewModel.exitGameSession()
                    onNavigateHome()
                }
            )
        }
    }
}

@Composable
private fun GameHudBar(
    state: GameUiState,
    settings: GameSettings,
    onBack: () -> Unit,
    onHint: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleFullScreen: () -> Unit,
    onRestart: () -> Unit,
    onPause: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val palette = LocalDryAllColors.current
    val timerUrgent = state.remainingSeconds <= 10
    val timerWarning = state.remainingSeconds in 11..30
    val timerColor = when {
        timerUrgent -> StatusError
        timerWarning -> StatusWarning
        else -> DryAllForest
    }
    val timerBg = when {
        timerUrgent -> palette.errorBg
        timerWarning -> palette.warningBg
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val isWide = maxWidth >= 700.dp

            if (isWide) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("hud_back_button")) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.hud_back_desc))
                        }
                        Column {
                            Text(
                                text = stringResource(
                                    if (state.mode == GameMode.COMPLETE_CYCLE) R.string.game1_short_title else R.string.game2_short_title
                                ),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = DryAllForest,
                                maxLines = 1
                            )
                            Text(
                                text = if (settings.difficulty == Difficulty.BEGINNER) "Beginner Mode" else "Expert Mode",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TimerPill(state.remainingSeconds, timerColor, timerBg)
                        HudMetricPill(stringResource(R.string.hud_score_label), "${state.score}", DryAllGreen)
                        HudMetricPill(stringResource(R.string.hud_correct_label), "${state.correctCount}", StatusCorrect)
                        HudMetricPill(stringResource(R.string.hud_wrong_label), "${state.incorrectCount}", StatusError)
                        if (state.mode == GameMode.BUILD_SYSTEM) {
                            PhasePill(state.game2Phase)
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (settings.difficulty == Difficulty.BEGINNER && !state.isFinished) {
                            IconButton(onClick = onHint, modifier = Modifier.testTag("hud_hint_button")) {
                                Icon(Icons.Rounded.Lightbulb, contentDescription = stringResource(R.string.hud_hint_desc), tint = StatusWarning)
                            }
                        }
                        IconButton(onClick = onToggleSound, modifier = Modifier.testTag("hud_sound_button")) {
                            Icon(
                                imageVector = if (settings.soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                                contentDescription = stringResource(R.string.hud_sound_desc),
                                tint = DryAllForest
                            )
                        }
                        IconButton(onClick = onToggleFullScreen, modifier = Modifier.testTag("hud_fullscreen_button")) {
                            Icon(
                                imageVector = if (settings.fullScreen) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                                contentDescription = stringResource(R.string.hud_fullscreen_desc),
                                tint = DryAllForest
                            )
                        }
                        IconButton(onClick = onRestart, modifier = Modifier.testTag("hud_restart_button")) {
                            Icon(Icons.Rounded.Refresh, contentDescription = stringResource(R.string.hud_restart_desc), tint = DryAllForest)
                        }
                        if (!state.isFinished) {
                            IconButton(onClick = onPause, modifier = Modifier.testTag("hud_pause_button")) {
                                Icon(Icons.Rounded.Pause, contentDescription = stringResource(R.string.hud_pause_desc), tint = DryAllGreen)
                            }
                        }
                        IconButton(onClick = onOpenSettings, modifier = Modifier.testTag("hud_settings_button")) {
                            Icon(Icons.Rounded.Settings, contentDescription = stringResource(R.string.hud_settings_desc), tint = DryAllForest)
                        }
                    }
                }
            } else {
                // Compact 2-row telemetry header for portrait phones (clean, zero clipping!)
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("hud_back_button")) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.hud_back_desc))
                        }
                        Text(
                            text = stringResource(
                                if (state.mode == GameMode.COMPLETE_CYCLE) R.string.game1_short_title else R.string.game2_short_title
                            ),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = DryAllForest,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (settings.difficulty == Difficulty.BEGINNER && !state.isFinished) {
                            IconButton(onClick = onHint, modifier = Modifier.testTag("hud_hint_button")) {
                                Icon(Icons.Rounded.Lightbulb, contentDescription = stringResource(R.string.hud_hint_desc), tint = StatusWarning, modifier = Modifier.size(21.dp))
                            }
                        }
                        IconButton(onClick = onToggleFullScreen, modifier = Modifier.testTag("hud_fullscreen_button")) {
                            Icon(
                                imageVector = if (settings.fullScreen) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                                contentDescription = stringResource(R.string.hud_fullscreen_desc),
                                tint = DryAllForest,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        IconButton(onClick = onRestart, modifier = Modifier.testTag("hud_restart_button")) {
                            Icon(Icons.Rounded.Refresh, contentDescription = stringResource(R.string.hud_restart_desc), tint = DryAllForest, modifier = Modifier.size(21.dp))
                        }
                        if (!state.isFinished) {
                            IconButton(onClick = onPause, modifier = Modifier.testTag("hud_pause_button")) {
                                Icon(Icons.Rounded.Pause, contentDescription = stringResource(R.string.hud_pause_desc), tint = DryAllGreen, modifier = Modifier.size(22.dp))
                            }
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TimerPill(state.remainingSeconds, timerColor, timerBg)
                        HudMetricPill(stringResource(R.string.hud_score_label), "${state.score}", DryAllGreen)
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            HudMetricPill("✓", "${state.correctCount}", StatusCorrect)
                            HudMetricPill("✕", "${state.incorrectCount}", StatusError)
                        }
                        if (state.mode == GameMode.BUILD_SYSTEM) {
                            PhasePill(state.game2Phase)
                        } else {
                            HudMetricPill(
                                label = "",
                                value = "${state.componentCorrectCount}/${state.totalPlaceableCount}",
                                accent = DryAllForest
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimerPill(seconds: Int, textColor: Color, bgColor: Color) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bgColor,
        border = BorderStroke(1.dp, textColor.copy(alpha = 0.28f)),
        modifier = Modifier.testTag("hud_timer")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(Icons.Rounded.Timer, contentDescription = null, tint = textColor, modifier = Modifier.size(14.dp))
            Text(
                text = formatClock(seconds),
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = textColor
            )
        }
    }
}

@Composable
private fun HudMetricPill(label: String, value: String, accent: Color) {
    Surface(
        shape = RoundedCornerShape(9.dp),
        color = accent.copy(alpha = 0.09f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (label.isNotEmpty()) {
                Text(
                    text = label,
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.5.sp,
                    color = accent.copy(alpha = 0.85f)
                )
            }
            Text(
                text = value,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp,
                color = accent
            )
        }
    }
}

@Composable
private fun PhasePill(phase: Game2Phase) {
    val isPiping = phase == Game2Phase.CONNECT_PIPES
    Surface(
        shape = RoundedCornerShape(9.dp),
        color = if (isPiping) DryAllGreen else DryAllForest
    ) {
        Text(
            text = stringResource(if (isPiping) R.string.phase_piping else R.string.phase_components),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 9.5.sp),
            color = Color.White,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun ComponentOrPipePanel(
    state: GameUiState,
    isPipingPhase: Boolean,
    isHorizontalTray: Boolean,
    dragController: DragDropController,
    onSelectComponent: (ComponentType) -> Unit,
    onAttemptDrop: (ComponentType, String) -> Boolean,
    onSelectPipeType: (PipeLineType) -> Unit,
    onClearPipeSource: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Panel header strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when {
                            isPipingPhase -> stringResource(R.string.tray_pipe_routing)
                            state.mode == GameMode.COMPLETE_CYCLE -> stringResource(R.string.tray_missing_products)
                            else -> stringResource(R.string.tray_component_bank)
                        },
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = DryAllForest,
                        maxLines = 1
                    )
                    val subtitle = when {
                        isPipingPhase && state.pipeSourceSlotId != null -> {
                            val srcName = state.blueprint.slotById(state.pipeSourceSlotId)?.expected?.shortName ?: ""
                            stringResource(R.string.tray_pipe_source_selected, srcName)
                        }
                        isPipingPhase -> stringResource(R.string.tray_pipe_instruction)
                        state.selectedBankComponent != null ->
                            stringResource(R.string.tray_selected_instruction, state.selectedBankComponent.shortName)
                        else -> stringResource(R.string.tray_drag_instruction)
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = if (state.selectedBankComponent != null || state.pipeSourceSlotId != null) {
                            DryAllGreen
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = if (isHorizontalTray) 1 else 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (isPipingPhase && state.pipeSourceSlotId != null) {
                    TextButton(onClick = onClearPipeSource) {
                        Text(stringResource(R.string.pipe_undo_source), fontSize = 12.sp)
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        val badge = if (isPipingPhase) {
                            "${state.pipeCorrectCount}/${state.totalPipesCount}"
                        } else {
                            "${state.bank.size} left"
                        }
                        Text(
                            text = badge,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.5.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            if (isPipingPhase) {
                PipeSelectorTray(
                    state = state,
                    isHorizontal = isHorizontalTray,
                    onSelectPipeType = onSelectPipeType
                )
            } else {
                if (state.bank.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (isHorizontalTray) 104.dp else 160.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = StatusCorrect)
                            Text(
                                text = stringResource(R.string.tray_all_placed),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = StatusCorrect
                            )
                        }
                    }
                } else if (isHorizontalTray) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(112.dp)
                    ) {
                        items(state.bank, key = { it.name }) { comp ->
                            BankComponentCard(
                                component = comp,
                                isSelected = state.selectedBankComponent == comp,
                                isBeingDragged = dragController.draggingComponent == comp,
                                isHorizontalTray = true,
                                enabled = !state.isFinished && !state.isPaused,
                                dragController = dragController,
                                onTap = { onSelectComponent(comp) },
                                onAttemptDrop = onAttemptDrop
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(state.bank, key = { it.name }) { comp ->
                            BankComponentCard(
                                component = comp,
                                isSelected = state.selectedBankComponent == comp,
                                isBeingDragged = dragController.draggingComponent == comp,
                                isHorizontalTray = false,
                                enabled = !state.isFinished && !state.isPaused,
                                dragController = dragController,
                                onTap = { onSelectComponent(comp) },
                                onAttemptDrop = onAttemptDrop
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BankComponentCard(
    component: ComponentType,
    isSelected: Boolean,
    isBeingDragged: Boolean,
    isHorizontalTray: Boolean,
    enabled: Boolean,
    dragController: DragDropController,
    onTap: () -> Unit,
    onAttemptDrop: (ComponentType, String) -> Boolean
) {
    var coords by remember(component) { mutableStateOf<LayoutCoordinates?>(null) }

    Surface(
        modifier = Modifier
            .then(
                if (isHorizontalTray) Modifier
                    .width(102.dp)
                    .fillMaxHeight()
                else Modifier
                    .fillMaxWidth()
                    .height(68.dp)
            )
            .alpha(if (isBeingDragged) 0.30f else 1f)
            .onGloballyPositioned { coords = it }
            .draggableFromTray(
                component = component,
                isHorizontalTray = isHorizontalTray,
                enabled = enabled,
                coordinatesProvider = { coords },
                controller = dragController,
                onTap = onTap,
                onAttemptDrop = onAttemptDrop
            )
            .testTag("bank_item_${component.name.lowercase()}"),
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            width = if (isSelected) 2.2.dp else 1.dp,
            color = if (isSelected) DryAllGreen else MaterialTheme.colorScheme.outlineVariant
        ),
        shadowElevation = if (isSelected) 3.dp else 0.dp
    ) {
        if (isHorizontalTray) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp, vertical = 5.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                ComponentIllustration(
                    type = component,
                    modifier = Modifier.size(52.dp)
                )
                Text(
                    text = component.shortName,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 12.sp
                    ),
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else DryAllForest,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.size(50.dp)
                ) {
                    ComponentIllustration(
                        type = component,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = component.displayName,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 15.sp
                        ),
                        color = DryAllForest,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (component.isDryAllProduct) "DRY ALL • ${component.tag}" else "CORE • ${component.tag}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = if (component.isDryAllProduct) DryAllGreen else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun PipeSelectorTray(
    state: GameUiState,
    isHorizontal: Boolean,
    onSelectPipeType: (PipeLineType) -> Unit
) {
    val palette = LocalDryAllColors.current
    val countsByType = remember(state.blueprint, state.connectedPipeIds) {
        PipeLineType.entries.associateWith { type ->
            val total = state.blueprint.pipes.count { it.lineType == type }
            val done = state.blueprint.pipes.count { it.lineType == type && state.connectedPipeIds.contains(it.id) }
            done to total
        }
    }

    if (isHorizontal) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(PipeLineType.entries) { type ->
                val (done, total) = countsByType[type] ?: (0 to 0)
                PipeTypeChip(
                    type = type,
                    color = type.color(palette),
                    selected = state.selectedPipeType == type,
                    doneCount = done,
                    totalCount = total,
                    compact = true,
                    onClick = { onSelectPipeType(type) }
                )
            }
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(PipeLineType.entries) { type ->
                val (done, total) = countsByType[type] ?: (0 to 0)
                PipeTypeChip(
                    type = type,
                    color = type.color(palette),
                    selected = state.selectedPipeType == type,
                    doneCount = done,
                    totalCount = total,
                    compact = false,
                    onClick = { onSelectPipeType(type) }
                )
            }
            item {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.error_attempts_deduction),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun PipeTypeChip(
    type: PipeLineType,
    color: Color,
    selected: Boolean,
    doneCount: Int,
    totalCount: Int,
    compact: Boolean,
    onClick: () -> Unit
) {
    val complete = doneCount >= totalCount && totalCount > 0
    Surface(
        modifier = Modifier
            .then(if (compact) Modifier.height(64.dp) else Modifier.fillMaxWidth())
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("pipe_type_${type.name.lowercase()}"),
        shape = RoundedCornerShape(14.dp),
        color = when {
            selected -> if (type == PipeLineType.OIL_RETURN) MaterialTheme.colorScheme.primaryContainer else color.copy(alpha = 0.14f)
            complete -> MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.65f)
            else -> MaterialTheme.colorScheme.surfaceContainerLow
        },
        border = BorderStroke(
            width = if (selected) 2.2.dp else 1.dp,
            color = when {
                selected -> if (type == PipeLineType.OIL_RETURN) DryAllGreen else color
                complete -> StatusCorrect.copy(alpha = 0.55f)
                else -> MaterialTheme.colorScheme.outlineVariant
            }
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Canvas(modifier = Modifier.size(width = 26.dp, height = 14.dp)) {
                val radius = CornerRadius(2.dp.toPx())
                drawRoundRect(
                    color = color,
                    topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                    size = Size(size.width - 2.dp.toPx(), size.height - 2.dp.toPx()),
                    cornerRadius = radius
                )
                drawRoundRect(
                    color = PipeOutlineInk.copy(alpha = 0.55f),
                    topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                    size = Size(size.width - 2.dp.toPx(), size.height - 2.dp.toPx()),
                    cornerRadius = radius,
                    style = Stroke(width = 0.8.dp.toPx())
                )
                drawRoundRect(
                    color = DryAllGreenLabel,
                    cornerRadius = CornerRadius(2.5.dp.toPx()),
                    style = Stroke(width = 1.4.dp.toPx())
                )
            }
            Column(
                modifier = if (compact) Modifier else Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    text = if (compact) type.shortName else type.displayName,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    ),
                    color = DryAllForest,
                    maxLines = 1
                )
                Text(
                    text = if (complete) "Done ($doneCount/$totalCount)" else "$doneCount / $totalCount connected",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 10.sp,
                    color = if (complete) StatusCorrect else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (complete) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = StatusCorrect,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun FeedbackBannerOverlay(
    feedback: FeedbackMessage?,
    modifier: Modifier = Modifier
) {
    val palette = LocalDryAllColors.current
    AnimatedVisibility(
        visible = feedback != null,
        enter = fadeIn() + slideInVertically { -it / 2 },
        exit = fadeOut() + slideOutVertically { -it / 2 },
        modifier = modifier.zIndex(20f)
    ) {
        if (feedback != null) {
            val (bg, fg, icon) = when (feedback.tone) {
                FeedbackTone.SUCCESS -> Triple(palette.correctBg, palette.correct, Icons.Rounded.CheckCircle)
                FeedbackTone.ERROR -> Triple(palette.errorBg, palette.error, Icons.Rounded.Error)
                FeedbackTone.INFO -> Triple(MaterialTheme.colorScheme.primaryContainer, DryAllForest, Icons.Rounded.Info)
                FeedbackTone.BONUS -> Triple(palette.warningBg, DryAllForest, Icons.Rounded.Stars)
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = bg.copy(alpha = 0.97f),
                border = BorderStroke(1.2.dp, fg.copy(alpha = 0.45f)),
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(18.dp))
                    Text(
                        text = feedback.text,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = fg,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
