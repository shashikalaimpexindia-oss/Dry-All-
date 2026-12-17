package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CircuitBlueprintFactory
import com.example.model.CoaxialRole
import com.example.model.ComponentType
import com.example.model.Difficulty
import com.example.model.GameSettings
import com.example.ui.components.ComponentInfoPopup
import com.example.ui.components.PipeLegendStrip
import com.example.ui.components.SchematicCanvas
import com.example.ui.theme.DryAllForest
import com.example.ui.theme.DryAllGreen
import com.example.ui.theme.StatusCorrect

@Composable
fun CircuitReferenceScreen(
    settings: GameSettings,
    onCoaxialRoleChange: (CoaxialRole) -> Unit,
    onOpenSettings: () -> Unit,
    onBack: () -> Unit
) {
    val blueprint = remember(settings.circuitConfig) {
        CircuitBlueprintFactory.build(settings.circuitConfig)
    }
    val allPlaced = remember(blueprint) {
        blueprint.slots.associate { it.id to it.expected }
    }
    val allPipes = remember(blueprint) {
        blueprint.pipes.mapTo(mutableSetOf()) { it.id }
    }
    var inspected by remember { mutableStateOf<ComponentType?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("ref_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.hud_back_desc))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.ref_title),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = DryAllForest
                    )
                    Text(
                        text = stringResource(R.string.ref_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onOpenSettings, modifier = Modifier.testTag("ref_settings_button")) {
                    Icon(Icons.Rounded.Settings, contentDescription = stringResource(R.string.home_settings_desc), tint = DryAllForest)
                }
            }
        }

        // Quick configuration switcher + live flow status pill
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = settings.circuitConfig.coaxialRole == CoaxialRole.EVAPORATOR,
                    onClick = { onCoaxialRoleChange(CoaxialRole.EVAPORATOR) },
                    label = { Text("Standard Layout", fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DryAllGreen,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.testTag("ref_chip_evaporator")
                )
                FilterChip(
                    selected = settings.circuitConfig.coaxialRole == CoaxialRole.ADDITIONAL_SUBCOOLER,
                    onClick = { onCoaxialRoleChange(CoaxialRole.ADDITIONAL_SUBCOOLER) },
                    label = { Text("Subcooler Layout", fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DryAllGreen,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.testTag("ref_chip_subcooler")
                )
                Spacer(Modifier.weight(1f))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.PlayCircle, contentDescription = null, tint = StatusCorrect, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "LIVE",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = StatusCorrect
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            SchematicCanvas(
                blueprint = blueprint,
                placedSlots = allPlaced,
                connectedPipeIds = allPipes,
                difficulty = Difficulty.BEGINNER,
                isBlankBuildMode = false,
                isPipingPhase = false,
                isFlowing = true,
                showSubtleFlow = false,
                onSlotTapped = { slotId ->
                    inspected = blueprint.slotById(slotId)?.expected
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            PipeLegendStrip(
                compact = false,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            )
        }
    }

    val comp = inspected
    if (comp != null) {
        ComponentInfoPopup(
            component = comp,
            config = settings.circuitConfig,
            fromCorrectPlacement = false,
            onDismiss = { inspected = null }
        )
    }
}
