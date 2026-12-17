package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.example.R
import com.example.model.FeedbackMessage
import com.example.model.FeedbackTone
import com.example.model.GameSettings
import com.example.model.TroubleshootingEngine
import com.example.model.TroubleshootingProblem
import com.example.model.TroubleshootingProduct
import com.example.ui.components.ComponentIllustration
import com.example.ui.components.DragDropController
import com.example.ui.components.DragGhostOverlay
import com.example.ui.components.PauseDialog
import com.example.ui.components.PipeLegendStrip
import com.example.ui.components.StraightLineCircuitCanvas
import com.example.ui.components.draggableFromTray
import com.example.ui.components.rememberDragDropController
import com.example.ui.theme.DryAllForest
import com.example.ui.theme.DryAllGreen
import com.example.ui.theme.DryAllGreenArrow
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalDryAllColors
import com.example.ui.theme.PipeHighPressureGas
import com.example.viewmodel.TroubleshootingUiState
import com.example.viewmodel.TroubleshootingViewModel

@Composable
fun Level3Screen(
    state: TroubleshootingUiState,
    settings: GameSettings,
    viewModel: TroubleshootingViewModel,
    onToggleSound: () -> Unit,
    onToggleFullScreen: () -> Unit,
    onOpenSettings: () -> Unit,
    onNavigateHome: () -> Unit
) {
    val dragController = rememberDragDropController()
    val haptic = LocalHapticFeedback.current
    val currentSoundEnabled by rememberUpdatedState(settings.soundEnabled)

    LaunchedEffect(Unit) {
        if (!state.isInitialized) {
            viewModel.startNewChallenge(settings.timerSeconds)
        }
    }

    DisposableEffect(Unit) {
        onDispose { dragController.cancelDrag() }
    }

    LaunchedEffect(state.wrongShakeTick) {
        if (state.wrongShakeTick > 0) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    BackHandler {
        when {
            state.isFinished -> {
                viewModel.exitSession()
                onNavigateHome()
            }
            state.isPaused -> viewModel.setPaused(false)
            else -> viewModel.setPaused(true)
        }
    }

    val exitToHome = {
        dragController.cancelDrag()
        viewModel.exitSession()
        onNavigateHome()
    }
    val restartChallenge = {
        dragController.cancelDrag()
        viewModel.startNewChallenge(settings.timerSeconds)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .onGloballyPositioned { coords ->
                if (coords.isAttached) dragController.rootWindowOffset = coords.positionInWindow()
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(if (settings.fullScreen) Modifier else Modifier.statusBarsPadding())
        ) {
            Level3HudBar(
                state = state,
                settings = settings,
                onBack = {
                    if (state.isFinished) exitToHome() else viewModel.setPaused(true)
                },
                onToggleSound = onToggleSound,
                onToggleFullScreen = onToggleFullScreen,
                onRestart = restartChallenge,
                onPause = { viewModel.setPaused(true) },
                onOpenSettings = onOpenSettings
            )

            if (state.isFinished) {
                Level3ResultsContent(
                    state = state,
                    onPlayAgain = restartChallenge,
                    onExitHome = exitToHome,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .then(if (settings.fullScreen) Modifier else Modifier.navigationBarsPadding())
                )
            } else {
                val installedSlots = remember(state.placedSlot, state.placedProduct) {
                    val slot = state.placedSlot
                    val prod = state.placedProduct
                    if (slot != null && prod != null) mapOf(slot to prod) else emptyMap()
                }
                val scrollState = rememberScrollState()
                var problemExpanded by rememberSaveable(state.currentRoundIndex) { mutableStateOf(true) }

                LaunchedEffect(state.currentRoundIndex) {
                    scrollState.scrollTo(0)
                }

                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    val useSidePanel = maxWidth >= 760.dp

                    val workspace: @Composable (Modifier) -> Unit = { mod ->
                        Column(
                            modifier = mod
                                .verticalScroll(scrollState)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (state.roundSolved) {
                                SolvedLearningCard(
                                    problem = state.currentProblem,
                                    earnedPoints = state.lastEarnedPoints,
                                    isLastRound = state.isLastRound,
                                    onNext = { viewModel.proceedNextRound(currentSoundEnabled) }
                                )
                            } else {
                                ProblemStatementCard(
                                    problem = state.currentProblem,
                                    expanded = problemExpanded,
                                    onToggleExpand = { problemExpanded = !problemExpanded }
                                )
                                val fb = state.feedback
                                if (fb != null) {
                                    Level3FeedbackBanner(feedback = fb)
                                }
                            }

                            StraightLineCircuitCanvas(
                                installedSlots = installedSlots,
                                isFlowing = state.roundSolved,
                                difficulty = settings.difficulty,
                                hoveredSlotId = dragController.hoveredSlotId,
                                lastWrongSlot = state.lastWrongSlot,
                                wrongShakeTick = state.wrongShakeTick,
                                hasSelectedProduct = state.selectedProduct != null,
                                interactive = !state.roundSolved && !state.isPaused,
                                dragDropController = dragController,
                                onSlotTapped = { viewModel.onSlotTapped(it, currentSoundEnabled) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(if (useSidePanel) 260.dp else 296.dp)
                            )

                            PipeLegendStrip(
                                compact = true,
                                modifier = Modifier.padding(horizontal = 2.dp, vertical = 2.dp)
                            )
                        }
                    }

                    if (useSidePanel) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .then(if (settings.fullScreen) Modifier else Modifier.navigationBarsPadding())
                        ) {
                            workspace(Modifier.weight(1f).fillMaxHeight())
                            SolutionProductTray(
                                products = state.choiceOrder,
                                selected = state.selectedProduct,
                                enabled = !state.roundSolved && !state.isPaused,
                                isVertical = true,
                                dragController = dragController,
                                onSelect = { viewModel.selectProduct(it, currentSoundEnabled) },
                                onAttemptDrop = { comp, slotId ->
                                    viewModel.attemptDropComponent(comp, slotId, currentSoundEnabled)
                                },
                                modifier = Modifier
                                    .width(248.dp)
                                    .fillMaxHeight()
                            )
                        }
                    } else {
                        Column(modifier = Modifier.fillMaxSize()) {
                            workspace(Modifier.weight(1f).fillMaxWidth())
                            SolutionProductTray(
                                products = state.choiceOrder,
                                selected = state.selectedProduct,
                                enabled = !state.roundSolved && !state.isPaused,
                                isVertical = false,
                                dragController = dragController,
                                onSelect = { viewModel.selectProduct(it, currentSoundEnabled) },
                                onAttemptDrop = { comp, slotId ->
                                    viewModel.attemptDropComponent(comp, slotId, currentSoundEnabled)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .then(if (settings.fullScreen) Modifier else Modifier.navigationBarsPadding())
                            )
                        }
                    }
                }
            }
        }

        DragGhostOverlay(controller = dragController)

        if (state.isPaused && !state.isFinished) {
            PauseDialog(
                onResume = { viewModel.setPaused(false) },
                onRestart = restartChallenge,
                onOpenSettings = onOpenSettings,
                onExitHome = exitToHome
            )
        }
    }
}

@Composable
private fun Level3HudBar(
    state: TroubleshootingUiState,
    settings: GameSettings,
    onBack: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleFullScreen: () -> Unit,
    onRestart: () -> Unit,
    onPause: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val palette = LocalDryAllColors.current
    val timerColor = when {
        state.roundOvertime -> palette.warning
        state.roundRemainingSeconds <= 10 -> palette.error
        state.roundRemainingSeconds <= 30 -> palette.warning
        else -> DryAllForest
    }
    val timerBg = when {
        state.roundOvertime -> palette.warningBg
        state.roundRemainingSeconds <= 10 -> palette.errorBg
        state.roundRemainingSeconds <= 30 -> palette.warningBg
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val singleRow = maxWidth >= 680.dp
            val showExtraActions = maxWidth >= 480.dp
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("level3_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.hud_back_desc),
                            tint = DryAllForest
                        )
                    }
                    Text(
                        text = stringResource(R.string.level3_short_title),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = DryAllForest,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (singleRow) {
                        HudMetricsRow(state, timerColor, timerBg)
                        Spacer(Modifier.width(6.dp))
                    }
                    IconButton(onClick = onToggleSound, modifier = Modifier.testTag("level3_sound_button")) {
                        Icon(
                            imageVector = if (settings.soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                            contentDescription = stringResource(R.string.hud_sound_desc),
                            tint = DryAllForest
                        )
                    }
                    if (showExtraActions) {
                        IconButton(onClick = onToggleFullScreen, modifier = Modifier.testTag("level3_fullscreen_button")) {
                            Icon(
                                imageVector = if (settings.fullScreen) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                                contentDescription = stringResource(R.string.hud_fullscreen_desc),
                                tint = DryAllForest
                            )
                        }
                    }
                    if (showExtraActions || state.isFinished) {
                        IconButton(onClick = onRestart, modifier = Modifier.testTag("level3_restart_button")) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = stringResource(R.string.hud_restart_desc),
                                tint = DryAllForest
                            )
                        }
                    }
                    if (!state.isFinished) {
                        IconButton(onClick = onPause, modifier = Modifier.testTag("level3_pause_button")) {
                            Icon(
                                imageVector = Icons.Rounded.Pause,
                                contentDescription = stringResource(R.string.hud_pause_desc),
                                tint = DryAllForest
                            )
                        }
                    }
                    IconButton(onClick = onOpenSettings, modifier = Modifier.testTag("level3_settings_button")) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = stringResource(R.string.hud_settings_desc),
                            tint = DryAllForest
                        )
                    }
                }
                if (!singleRow) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HudMetricsRow(state, timerColor, timerBg)
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
    }
}

@Composable
private fun HudMetricsRow(
    state: TroubleshootingUiState,
    timerColor: Color,
    timerBg: Color
) {
    val palette = LocalDryAllColors.current
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Round pill + 4 progress dots
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = "R${(state.currentRoundIndex + 1).coerceAtMost(TroubleshootingEngine.TOTAL_ROUNDS)}/${TroubleshootingEngine.TOTAL_ROUNDS}",
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                for (i in 0 until TroubleshootingEngine.TOTAL_ROUNDS) {
                    val done = i < state.completedRounds.size
                    val active = i == state.currentRoundIndex && !state.isFinished
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    done -> DryAllGreen
                                    active -> DryAllForest
                                    else -> DryAllForest.copy(alpha = 0.22f)
                                }
                            )
                    )
                }
            }
        }

        // Per-problem timer
        Surface(shape = RoundedCornerShape(8.dp), color = timerBg) {
            Row(
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(Icons.Rounded.Timer, contentDescription = null, tint = timerColor, modifier = Modifier.size(13.dp))
                Text(
                    text = if (state.roundOvertime) "OT" else formatClock(state.roundRemainingSeconds),
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = timerColor,
                    modifier = Modifier.testTag("level3_round_timer")
                )
            }
        }

        // Total time
        Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh) {
            Text(
                text = "Σ ${formatClock(state.totalElapsedSeconds)}",
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
            )
        }

        // Score
        Surface(shape = RoundedCornerShape(8.dp), color = DryAllForest) {
            Text(
                text = "${state.finalScore}/1000",
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
            )
        }

        // Wrong count
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = if (state.totalIncorrectAttempts > 0) palette.errorBg else MaterialTheme.colorScheme.surfaceContainerHigh
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = null,
                    tint = if (state.totalIncorrectAttempts > 0) palette.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = "${state.totalIncorrectAttempts}",
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = if (state.totalIncorrectAttempts > 0) palette.error else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ProblemStatementCard(
    problem: TroubleshootingProblem,
    expanded: Boolean,
    onToggleExpand: () -> Unit
) {
    val palette = LocalDryAllColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("level3_problem_card"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, palette.warning.copy(alpha = 0.45f)),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .fillMaxHeight()
                    .background(PipeHighPressureGas)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = palette.warningBg
                    ) {
                        Text(
                            text = "ROUND ${problem.roundNumber} OF ${TroubleshootingEngine.TOTAL_ROUNDS}",
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            letterSpacing = 0.6.sp,
                            color = palette.warning,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Surface(
                        onClick = onToggleExpand,
                        shape = RoundedCornerShape(8.dp),
                        color = Color.Transparent,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("level3_problem_toggle")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = if (expanded) "Hide" else "Details",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = DryAllForest
                            )
                            Icon(
                                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = if (expanded) "Hide details" else "Show details",
                                tint = DryAllForest,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Text(
                    text = problem.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp
                    ),
                    color = DryAllForest,
                    modifier = Modifier.padding(end = 6.dp)
                )

                AnimatedVisibility(
                    visible = expanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(
                        modifier = Modifier.padding(end = 6.dp, top = 2.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        BulletSection(heading = "Problem Symptoms", items = problem.symptoms)
                        BulletSection(
                            heading = if (problem.causes.size == 1) "Cause" else "Causes",
                            items = problem.causes
                        )
                        val note = problem.importantNote
                        if (note != null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(palette.warningBg.copy(alpha = 0.7f))
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WarningAmber,
                                    contentDescription = null,
                                    tint = palette.warning,
                                    modifier = Modifier
                                        .padding(top = 1.dp)
                                        .size(15.dp)
                                )
                                Text(
                                    text = "Important note: $note",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 11.5.sp,
                                        lineHeight = 15.5.sp
                                    ),
                                    color = DryAllForest
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BulletSection(heading: String, items: List<String>) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = "$heading:",
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.4.sp
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        items.forEach { line ->
            Text(
                text = "• $line",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun SolvedLearningCard(
    problem: TroubleshootingProblem,
    earnedPoints: Int,
    isLastRound: Boolean,
    onNext: () -> Unit
) {
    val palette = LocalDryAllColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("level3_solved_card"),
        shape = RoundedCornerShape(16.dp),
        color = palette.correctBg,
        border = BorderStroke(1.6.dp, DryAllGreen),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = DryAllGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "CORRECT SOLUTION: ${problem.correctProduct.solutionTitle}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.5.sp
                        ),
                        color = DryAllForest
                    )
                }
                Surface(shape = RoundedCornerShape(8.dp), color = DryAllGreen) {
                    Text(
                        text = "+$earnedPoints PTS",
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, DryAllGreen.copy(alpha = 0.5f)),
                    modifier = Modifier.size(66.dp)
                ) {
                    ComponentIllustration(
                        type = problem.correctProduct.componentType,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(5.dp)
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                    Text(
                        text = problem.learningExplanation,
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Place,
                            contentDescription = null,
                            tint = DryAllGreen,
                            modifier = Modifier
                                .padding(top = 1.dp)
                                .size(14.dp)
                        )
                        Text(
                            text = "Installation: ${problem.installationPosition}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                lineHeight = 15.sp
                            ),
                            color = DryAllForest
                        )
                    }
                }
            }

            Button(
                onClick = onNext,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("level3_next_round_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DryAllGreen)
            ) {
                Text(
                    text = stringResource(
                        if (isLastRound) R.string.level3_view_results else R.string.level3_next_round
                    ),
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun Level3FeedbackBanner(feedback: FeedbackMessage) {
    val palette = LocalDryAllColors.current
    val isError = feedback.tone == FeedbackTone.ERROR
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("level3_feedback_banner"),
        shape = RoundedCornerShape(12.dp),
        color = if (isError) palette.errorBg else MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(
            1.dp,
            if (isError) palette.error.copy(alpha = 0.5f) else DryAllGreen.copy(alpha = 0.45f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = if (isError) Icons.Rounded.ErrorOutline else Icons.Rounded.Info,
                contentDescription = null,
                tint = if (isError) palette.error else DryAllGreen,
                modifier = Modifier
                    .padding(top = 1.dp)
                    .size(18.dp)
            )
            Text(
                text = feedback.text,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Medium,
                    lineHeight = 16.5.sp
                ),
                color = if (isError) palette.error else DryAllForest,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SolutionProductTray(
    products: List<TroubleshootingProduct>,
    selected: TroubleshootingProduct?,
    enabled: Boolean,
    isVertical: Boolean,
    dragController: DragDropController,
    onSelect: (TroubleshootingProduct) -> Unit,
    onAttemptDrop: (com.example.model.ComponentType, String) -> Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = if (selected != null) {
                    "Selected: ${selected.displayName} — tap a piping slot"
                } else {
                    "Select or drag a Dry All product to its piping slot"
                },
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.5.sp
                ),
                color = if (selected != null) DryAllGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )
            if (isVertical) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    products.forEach { product ->
                        SolutionProductCard(
                            product = product,
                            isSelected = selected == product,
                            enabled = enabled,
                            isHorizontalTray = false,
                            dragController = dragController,
                            onSelect = { onSelect(product) },
                            onAttemptDrop = onAttemptDrop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 96.dp)
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    products.forEach { product ->
                        SolutionProductCard(
                            product = product,
                            isSelected = selected == product,
                            enabled = enabled,
                            isHorizontalTray = true,
                            dragController = dragController,
                            onSelect = { onSelect(product) },
                            onAttemptDrop = onAttemptDrop,
                            modifier = Modifier
                                .weight(1f)
                                .height(92.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SolutionProductCard(
    product: TroubleshootingProduct,
    isSelected: Boolean,
    enabled: Boolean,
    isHorizontalTray: Boolean,
    dragController: DragDropController,
    onSelect: () -> Unit,
    onAttemptDrop: (com.example.model.ComponentType, String) -> Boolean,
    modifier: Modifier = Modifier
) {
    var coords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val currentOnSelect by rememberUpdatedState(onSelect)
    val currentOnAttemptDrop by rememberUpdatedState(onAttemptDrop)

    Surface(
        modifier = modifier
            .onGloballyPositioned { coords = it }
            .draggableFromTray(
                component = product.componentType,
                isHorizontalTray = isHorizontalTray,
                enabled = enabled,
                coordinatesProvider = { coords },
                controller = dragController,
                onTap = { currentOnSelect() },
                onAttemptDrop = { comp, slotId -> currentOnAttemptDrop(comp, slotId) },
                labelOverride = product.displayName
            )
            .testTag("level3_product_${product.name.lowercase()}"),
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.White,
        border = BorderStroke(
            width = if (isSelected) 2.2.dp else 1.dp,
            color = if (isSelected) DryAllGreen else MaterialTheme.colorScheme.outline
        ),
        shadowElevation = if (isSelected) 3.dp else 1.dp
    ) {
        if (isHorizontalTray) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 4.dp, vertical = 5.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                ComponentIllustration(
                    type = product.componentType,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )
                Text(
                    text = product.displayName,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 10.sp
                    ),
                    color = DryAllForest,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ComponentIllustration(
                    type = product.componentType,
                    modifier = Modifier.size(62.dp)
                )
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = if (isSelected) DryAllGreen else DryAllGreenArrow.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = "DRY ALL",
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 8.5.sp,
                            color = if (isSelected) Color.White else DryAllForest,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                    Text(
                        text = product.displayName,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            lineHeight = 16.sp
                        ),
                        color = DryAllForest,
                        maxLines = 2
                    )
                }
            }
        }
    }
}
