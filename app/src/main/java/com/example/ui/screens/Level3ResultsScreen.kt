package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.Difficulty
import com.example.model.RoundRecord
import com.example.model.TroubleshootingEngine
import com.example.model.TroubleshootingMistake
import com.example.model.TroubleshootingProduct
import com.example.ui.components.ComponentIllustration
import com.example.ui.components.PipeLegendStrip
import com.example.ui.components.StraightLineCircuitCanvas
import com.example.ui.components.VictoryConfettiOverlay
import com.example.ui.theme.DryAllForest
import com.example.ui.theme.DryAllGreen
import com.example.ui.theme.DryAllGreenArrow
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalDryAllColors
import com.example.ui.theme.PipeOil
import com.example.viewmodel.TroubleshootingUiState
import java.util.Locale

internal fun formatPoints(points: Int): String =
    String.format(Locale.US, "%,d", points)

@Composable
fun Level3ResultsContent(
    state: TroubleshootingUiState,
    onPlayAgain: () -> Unit,
    onExitHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalDryAllColors.current
    val allInstalled = remember {
        TroubleshootingProduct.entries.associateBy { it.targetSlot }
    }
    val tier = state.performanceTier

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .widthIn(max = 960.dp)
                    .fillMaxWidth()
            ) {
                val isWide = maxWidth >= 640.dp
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    // 1. Hero Forest-Green Score & Rating Header
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("level3_results_header"),
                        shape = RoundedCornerShape(22.dp),
                        shadowElevation = 4.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Brush.linearGradient(listOf(DryAllForest, DryAllGreen)))
                                .padding(horizontal = 20.dp, vertical = 22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = DryAllGreenArrow,
                                modifier = Modifier.size(58.dp),
                                shadowElevation = 4.dp
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.EmojiEvents,
                                        contentDescription = null,
                                        tint = DryAllForest,
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                            }
                            Text(
                                text = stringResource(R.string.level3_results_complete),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.sp
                                ),
                                color = DryAllGreenArrow,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "${formatPoints(state.finalScore)} / 1,000",
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = if (isWide) 42.sp else 36.sp,
                                color = Color.White,
                                modifier = Modifier.testTag("level3_final_score_value")
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                for (i in 1..5) {
                                    Icon(
                                        imageVector = if (i <= tier.stars) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                        contentDescription = null,
                                        tint = if (i <= tier.stars) PipeOil else Color.White.copy(alpha = 0.45f),
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, DryAllGreenArrow.copy(alpha = 0.7f))
                            ) {
                                Text(
                                    text = tier.title,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.4.sp
                                    ),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    // 2. Exact 5-row bordered Performance Parameter | Result table
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("level3_results_table"),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(DryAllForest)
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = stringResource(R.string.level3_results_col_param),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.6.sp
                                    ),
                                    color = Color.White
                                )
                                Text(
                                    text = stringResource(R.string.level3_results_col_result),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.6.sp
                                    ),
                                    color = DryAllGreenArrow
                                )
                            }
                            val rows = listOf(
                                Triple("Problems completed", "${state.solvedCount} / ${TroubleshootingEngine.TOTAL_ROUNDS}", false),
                                Triple("Correct product selections", "${state.solvedCount} / ${TroubleshootingEngine.TOTAL_ROUNDS} (${state.firstTryProductCount} first-try)", false),
                                Triple("Incorrect attempts", "${state.totalIncorrectAttempts}", false),
                                Triple("Total time", formatClock(state.totalElapsedSeconds), false),
                                Triple("Final score", "${formatPoints(state.finalScore)} / 1,000", true)
                            )
                            rows.forEachIndexed { index, (label, value, highlight) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            when {
                                                highlight -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                                                index % 2 == 1 -> MaterialTheme.colorScheme.surfaceContainerLow
                                                else -> MaterialTheme.colorScheme.surface
                                            }
                                        )
                                        .padding(horizontal = 14.dp, vertical = 11.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = if (highlight) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = value,
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = if (highlight) FontWeight.ExtraBold else FontWeight.Bold,
                                        fontSize = if (highlight) 14.sp else 13.sp,
                                        color = when {
                                            highlight -> DryAllGreen
                                            label == "Incorrect attempts" && state.totalIncorrectAttempts > 0 -> palette.error
                                            else -> DryAllForest
                                        },
                                        textAlign = TextAlign.End
                                    )
                                }
                                if (index < rows.lastIndex) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                }
                            }
                        }
                    }

                    // 3. Per-Round Breakdown
                    if (state.completedRounds.isNotEmpty()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.level3_results_round_breakdown),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.8.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (isWide) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        state.completedRounds.forEach { record ->
                                            RoundSummaryTile(record = record, modifier = Modifier.weight(1f))
                                        }
                                    }
                                } else {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        state.completedRounds.chunked(2).forEach { pair ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                pair.forEach { record ->
                                                    RoundSummaryTile(record = record, modifier = Modifier.weight(1f))
                                                }
                                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 4. Complete Assembled Circuit Preview (all 4 products installed & flowing)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.level3_results_circuit_title),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        StraightLineCircuitCanvas(
                            installedSlots = allInstalled,
                            isFlowing = true,
                            difficulty = Difficulty.BEGINNER,
                            interactive = false,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(if (isWide) 250.dp else 290.dp)
                        )
                        PipeLegendStrip(
                            compact = true,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }

                    // 5. Mistake Review Section
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = stringResource(R.string.level3_results_review_title, state.mistakes.size),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = DryAllForest
                        )
                        if (state.mistakes.isEmpty()) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("level3_perfect_review_card"),
                                shape = RoundedCornerShape(16.dp),
                                color = palette.correctBg,
                                border = BorderStroke(1.2.dp, palette.correct.copy(alpha = 0.55f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Verified,
                                        contentDescription = null,
                                        tint = palette.correct,
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = stringResource(R.string.level3_results_perfect_title),
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = DryAllForest
                                        )
                                        Text(
                                            text = stringResource(R.string.level3_results_perfect_desc),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        } else {
                            state.mistakes.forEachIndexed { idx, mistake ->
                                MistakeReviewCard(index = idx + 1, mistake = mistake)
                            }
                        }
                    }

                    // 6. Action Buttons
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp, bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = onPlayAgain,
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("level3_play_again_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DryAllGreen)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.level3_results_play_again),
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        OutlinedButton(
                            onClick = onExitHome,
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("level3_home_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.2.dp, DryAllForest.copy(alpha = 0.45f))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Home,
                                contentDescription = null,
                                tint = DryAllForest,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.level3_results_back_home),
                                style = MaterialTheme.typography.labelLarge,
                                color = DryAllForest,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        if (state.finalScore >= 600) {
            VictoryConfettiOverlay()
        }
    }
}

@Composable
private fun RoundSummaryTile(record: RoundRecord, modifier: Modifier = Modifier) {
    val palette = LocalDryAllColors.current
    val totalWrong = record.wrongProductCount + record.wrongPositionCount
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "R${record.roundNumber}",
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = DryAllGreen
                )
                Text(
                    text = formatClock(record.elapsedSeconds),
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 10.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = record.product.displayName,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = DryAllForest,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${record.earnedPoints}/${TroubleshootingEngine.MAX_POINTS_PER_ROUND}",
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = DryAllForest
                )
                Text(
                    text = if (totalWrong == 0) "Clean" else "${totalWrong} err",
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp,
                    color = if (totalWrong == 0) palette.correct else palette.error
                )
            }
        }
    }
}

@Composable
private fun MistakeReviewCard(index: Int, mistake: TroubleshootingMistake) {
    val palette = LocalDryAllColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("level3_mistake_card_$index"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, palette.error.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 1. Problem presented
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = palette.errorBg
                ) {
                    Text(
                        text = "ATTEMPT #$index • R${mistake.roundNumber}",
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = palette.error,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = if (mistake.isWrongProduct) "Wrong product" else "Wrong position",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = palette.error
                )
            }
            Text(
                text = mistake.problemTitle,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = DryAllForest
            )

            // 2. Your incorrect selection & why wrong
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.errorBg)
                    .padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Rounded.Cancel,
                    contentDescription = null,
                    tint = palette.error,
                    modifier = Modifier
                        .padding(top = 1.dp)
                        .size(18.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (mistake.isWrongProduct) {
                            "Selected: ${mistake.selectedProduct.displayName} (placed on ${mistake.selectedSlot.shortLineLabel})"
                        } else {
                            "Selected: ${mistake.selectedProduct.displayName} — Wrong position: ${mistake.selectedSlot.shortLineLabel}"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = palette.error
                    )
                    Text(
                        text = mistake.whyWrong,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // 3. Correct product + why correct + where installed
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.correctBg)
                    .padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, palette.correct.copy(alpha = 0.45f)),
                    modifier = Modifier.size(56.dp)
                ) {
                    ComponentIllustration(
                        type = mistake.correctProduct.componentType,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp)
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = palette.correct,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Correct: ${mistake.correctProduct.displayName}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = DryAllForest
                        )
                    }
                    Text(
                        text = mistake.whyCorrect,
                        style = MaterialTheme.typography.bodySmall,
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
                            text = "Install: ${mistake.installPosition}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 15.sp
                            ),
                            color = DryAllForest
                        )
                    }
                }
            }
        }
    }
}
