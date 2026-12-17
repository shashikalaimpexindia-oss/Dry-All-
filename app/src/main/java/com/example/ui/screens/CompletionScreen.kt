package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.TimerOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.Difficulty
import com.example.model.GameMode
import com.example.ui.components.SchematicCanvas
import com.example.ui.components.VictoryConfettiOverlay
import com.example.ui.theme.DryAllForest
import com.example.ui.theme.DryAllGreen
import com.example.ui.theme.DryAllGreenArrow
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalDryAllColors
import com.example.ui.theme.StatusCorrect
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusWarning
import com.example.viewmodel.GameUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CompletionDialog(
    state: GameUiState,
    onPlayAgain: () -> Unit,
    onViewCorrectCircuit: () -> Unit,
    onExitHome: () -> Unit
) {
    val palette = LocalDryAllColors.current
    val isWin = state.isVictory
    val allCorrectPlaced = remember(state.blueprint) {
        state.blueprint.slots.associate { it.id to it.expected }
    }
    val allCorrectPipes = remember(state.blueprint) {
        state.blueprint.pipes.mapTo(mutableSetOf()) { it.id }
    }

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 18.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxWidth()
                    .heightIn(max = 760.dp)
                    .testTag("completion_dialog"),
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 20.dp
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                    ) {
                        // Hero Status Header
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        colors = if (isWin) {
                                            listOf(DryAllForest, DryAllGreen)
                                        } else {
                                            listOf(DryAllForest, StatusError.copy(alpha = 0.9f))
                                        }
                                    )
                                )
                                .padding(horizontal = 24.dp, vertical = 22.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (isWin) DryAllGreenArrow else Color.White.copy(alpha = 0.18f),
                                    modifier = Modifier.size(62.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (isWin) Icons.Rounded.EmojiEvents else Icons.Rounded.TimerOff,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(34.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = stringResource(if (isWin) R.string.complete_congrats else R.string.complete_timeout),
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.8.sp
                                    ),
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = stringResource(
                                        if (isWin) R.string.complete_subtitle_win else R.string.complete_subtitle_timeout
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.9f),
                                    textAlign = TextAlign.Center
                                )
                                if (state.bonusAwarded) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = StatusCorrect.copy(alpha = 0.25f),
                                        border = BorderStroke(1.dp, StatusCorrect.copy(alpha = 0.8f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = stringResource(R.string.complete_bonus_note),
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Body metrics + remaining + comparison + actions
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Top highlight stats: Score & Accuracy & Time Taken
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                StatCard(
                                    label = stringResource(R.string.complete_total_score),
                                    value = "${state.score}",
                                    accent = DryAllGreen,
                                    modifier = Modifier.weight(1f)
                                )
                                StatCard(
                                    label = stringResource(R.string.complete_time_taken),
                                    value = formatClock(state.timeTakenSeconds),
                                    accent = DryAllForest,
                                    modifier = Modifier.weight(1f)
                                )
                                StatCard(
                                    label = stringResource(R.string.complete_accuracy),
                                    value = "${state.accuracyPercent}%",
                                    accent = if (state.accuracyPercent >= 80) StatusCorrect else StatusWarning,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            // Accuracy progress bar + Correct / Incorrect breakdown
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${stringResource(R.string.complete_correct)}: ${state.correctCount}",
                                            fontFamily = JetBrainsMonoFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = palette.correct
                                        )
                                        if (state.mode == GameMode.BUILD_SYSTEM) {
                                            Text(
                                                text = "Parts ${state.componentCorrectCount}/${state.totalPlaceableCount} • Pipes ${state.pipeCorrectCount}/${state.totalPipesCount}",
                                                fontFamily = JetBrainsMonoFamily,
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Text(
                                            text = "${stringResource(R.string.complete_incorrect)}: ${state.incorrectCount}",
                                            fontFamily = JetBrainsMonoFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = palette.error
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { state.accuracyPercent / 100f },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(50)),
                                        color = if (state.accuracyPercent >= 80) StatusCorrect else DryAllGreen,
                                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                                    )
                                }
                            }

                            // Remaining components on timeout
                            if (!isWin && state.remainingComponents.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = stringResource(R.string.complete_remaining_title, state.remainingComponents.size),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = palette.error
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        state.remainingComponents.forEach { comp ->
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = palette.errorBg,
                                                border = BorderStroke(1.dp, palette.error.copy(alpha = 0.3f))
                                            ) {
                                                Text(
                                                    text = comp.displayName,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                    color = palette.error,
                                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Remaining pipe connections on Game 2 timeout
                            if (!isWin && state.mode == GameMode.BUILD_SYSTEM && state.remainingPipes.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = stringResource(R.string.complete_remaining_pipes_title, state.remainingPipes.size),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = palette.warning
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        state.remainingPipes.take(8).forEach { pipe ->
                                            val from = state.blueprint.slotById(pipe.fromSlotId)?.expected?.shortName ?: ""
                                            val to = state.blueprint.slotById(pipe.toSlotId)?.expected?.shortName ?: ""
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = palette.warningBg
                                            ) {
                                                Text(
                                                    text = "$from → $to (${pipe.lineType.code})",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = palette.warning,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Game 2 Design Comparison: Your Design vs Correct Circuit
                            if (state.mode == GameMode.BUILD_SYSTEM) {
                                DesignComparisonSection(
                                    state = state,
                                    allCorrectPlaced = allCorrectPlaced,
                                    allCorrectPipes = allCorrectPipes
                                )
                            }

                            // Primary & Secondary CTA Buttons
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = onViewCorrectCircuit,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("completion_view_circuit_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = DryAllGreen)
                                ) {
                                    Icon(Icons.Rounded.AccountTree, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text(stringResource(R.string.complete_view_circuit))
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    FilledTonalButton(
                                        onClick = onPlayAgain,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("completion_play_again_button"),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(stringResource(R.string.complete_play_again))
                                    }
                                    OutlinedButton(
                                        onClick = onExitHome,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("completion_home_button"),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(stringResource(R.string.complete_home))
                                    }
                                }
                            }
                        }
                    }

                    if (isWin) {
                        VictoryConfettiOverlay(modifier = Modifier.matchParentSize())
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = accent
            )
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun DesignComparisonSection(
    state: GameUiState,
    allCorrectPlaced: Map<String, com.example.model.ComponentType>,
    allCorrectPipes: Set<String>
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Your Design, 1 = Correct Circuit

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.complete_compare_title).uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    ),
                    color = DryAllForest
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MiniKeyDot(StatusCorrect, "1st try")
                    MiniKeyDot(StatusWarning, "Retried")
                    MiniKeyDot(StatusError, "Missed")
                }
            }

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val sideBySide = maxWidth >= 500.dp
                if (sideBySide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ComparisonPane(
                            title = stringResource(R.string.complete_tab_yours),
                            modifier = Modifier.weight(1f)
                        ) {
                            SchematicCanvas(
                                blueprint = state.blueprint,
                                placedSlots = state.placedSlots,
                                connectedPipeIds = state.connectedPipeIds,
                                difficulty = Difficulty.EXPERT,
                                isBlankBuildMode = true,
                                isPipingPhase = false,
                                isFlowing = false,
                                showSubtleFlow = false,
                                comparisonErrorSlotIds = state.slotsWithErrors,
                                comparisonWrongPipes = state.wrongPipeHistory,
                                isComparisonView = true,
                                showZoomControls = false,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1.40f)
                            )
                        }
                        ComparisonPane(
                            title = stringResource(R.string.complete_tab_correct),
                            modifier = Modifier.weight(1f)
                        ) {
                            SchematicCanvas(
                                blueprint = state.blueprint,
                                placedSlots = allCorrectPlaced,
                                connectedPipeIds = allCorrectPipes,
                                difficulty = Difficulty.BEGINNER,
                                isBlankBuildMode = false,
                                isPipingPhase = false,
                                isFlowing = true,
                                showSubtleFlow = false,
                                isComparisonView = true,
                                showZoomControls = false,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1.40f)
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf(
                                stringResource(R.string.complete_tab_yours),
                                stringResource(R.string.complete_tab_correct)
                            ).forEachIndexed { idx, label ->
                                val active = selectedTab == idx
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { selectedTab = idx }
                                        .testTag("compare_tab_$idx"),
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (active) MaterialTheme.colorScheme.surface else Color.Transparent,
                                    shadowElevation = if (active) 1.dp else 0.dp
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (active) DryAllGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1.40f)
                        ) {
                            if (selectedTab == 0) {
                                SchematicCanvas(
                                    blueprint = state.blueprint,
                                    placedSlots = state.placedSlots,
                                    connectedPipeIds = state.connectedPipeIds,
                                    difficulty = Difficulty.EXPERT,
                                    isBlankBuildMode = true,
                                    isPipingPhase = false,
                                    isFlowing = false,
                                    showSubtleFlow = false,
                                    comparisonErrorSlotIds = state.slotsWithErrors,
                                    comparisonWrongPipes = state.wrongPipeHistory,
                                    isComparisonView = true,
                                    showZoomControls = false,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                SchematicCanvas(
                                    blueprint = state.blueprint,
                                    placedSlots = allCorrectPlaced,
                                    connectedPipeIds = allCorrectPipes,
                                    difficulty = Difficulty.BEGINNER,
                                    isBlankBuildMode = false,
                                    isPipingPhase = false,
                                    isFlowing = true,
                                    showSubtleFlow = false,
                                    isComparisonView = true,
                                    showZoomControls = false,
                                    modifier = Modifier.fillMaxSize()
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
private fun ComparisonPane(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = DryAllForest
        )
        Surface(
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            content()
        }
    }
}

@Composable
private fun MiniKeyDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

internal fun formatClock(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return "%02d:%02d".format(mins, secs)
}
