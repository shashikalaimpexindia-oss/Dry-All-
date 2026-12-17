package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Architecture
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CircuitBlueprintFactory
import com.example.model.CoaxialRole
import com.example.model.ComponentType
import com.example.model.Difficulty
import com.example.model.GameSettings
import com.example.ui.components.ComponentIllustration
import com.example.ui.components.DryAllLogo
import com.example.ui.components.PipeLegendStrip
import com.example.ui.components.RefrigerationIntroCard
import com.example.ui.theme.DryAllForest
import com.example.ui.theme.DryAllGreen
import com.example.ui.theme.DryAllGreenArrow
import com.example.ui.theme.DryAllGreenDark
import com.example.ui.theme.DryAllGreenLabel
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalDryAllColors
import com.example.ui.theme.PipeHighPressureGas
import com.example.ui.theme.PipeHighPressureLiquid
import com.example.ui.theme.PipeLowPressureGas
import com.example.ui.theme.PipeLowPressureLiquid
import com.example.ui.theme.PipeOil
import com.example.ui.theme.PipeOutlineInk
import com.example.ui.theme.TemplateFrameGrey
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HomeScreen(
    settings: GameSettings,
    onStartGame1: () -> Unit,
    onStartGame2: () -> Unit,
    onStartLevel3: () -> Unit,
    onOpenReference: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val palette = LocalDryAllColors.current
    val blueprint = remember(settings.circuitConfig) {
        CircuitBlueprintFactory.build(settings.circuitConfig)
    }
    val game1Count = blueprint.dryAllSlots.size
    val game2Parts = blueprint.slots.size
    val game2Pipes = blueprint.pipes.size

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Subtle animated Dry All green drafting backdrop
            AnimatedDraftingBackdrop(modifier = Modifier.fillMaxSize())

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .statusBarsPadding()
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Brand Header Bar with official Dry All® logo on crisp white
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                    shadowElevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier
                                .widthIn(max = 1160.dp)
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                DryAllLogo(height = 38.dp, showTagline = true)
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                FilledTonalButton(
                                    onClick = onOpenReference,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    ),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("home_circuit_guide_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AccountTree,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.home_reference_label),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        maxLines = 1
                                    )
                                }
                                IconButton(
                                    onClick = onOpenSettings,
                                    modifier = Modifier.testTag("home_settings_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Settings,
                                        contentDescription = stringResource(R.string.home_settings_desc),
                                        tint = DryAllForest
                                    )
                                }
                            }
                        }
                        HorizontalDivider(
                            thickness = 2.dp,
                            color = DryAllGreen.copy(alpha = 0.22f)
                        )
                    }
                }

                // Centered responsive content container
                BoxWithConstraints(
                    modifier = Modifier
                        .widthIn(max = 1120.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp)
                ) {
                    val isWide = maxWidth >= 680.dp

                    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                        // Hero Banner showcasing the official Dry All refrigeration cycle template
                        HeroBanner(
                            settings = settings,
                            isWide = isWide,
                            onOpenReference = onOpenReference,
                            onOpenSettings = onOpenSettings
                        )

                        // Beginner-friendly Refrigeration Cycle Introduction
                        RefrigerationIntroCard(isWide = isWide)

                        // Two Large Game Selection Cards
                        if (isWide) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(18.dp)
                            ) {
                                GameModeCard(
                                    eyebrow = stringResource(R.string.game1_eyebrow),
                                    title = stringResource(R.string.game1_title),
                                    description = stringResource(R.string.game1_desc),
                                    accentColor = DryAllGreen,
                                    badgeIcon = Icons.Rounded.Extension,
                                    metaLeft = stringResource(R.string.game1_meta_components, game1Count),
                                    metaRight = stringResource(R.string.game1_meta_points),
                                    buttonLabel = stringResource(R.string.game1_start_button),
                                    buttonTag = "start_game1_button",
                                    onStart = onStartGame1,
                                    preview = { Game1PreviewBanner() },
                                    modifier = Modifier.weight(1f)
                                )
                                GameModeCard(
                                    eyebrow = stringResource(R.string.game2_eyebrow),
                                    title = stringResource(R.string.game2_title),
                                    description = stringResource(R.string.game2_desc),
                                    accentColor = DryAllForest,
                                    badgeIcon = Icons.Rounded.Architecture,
                                    metaLeft = stringResource(R.string.game2_meta_components, game2Parts, game2Pipes),
                                    metaRight = stringResource(R.string.game2_meta_points),
                                    buttonLabel = stringResource(R.string.game2_start_button),
                                    buttonTag = "start_game2_button",
                                    onStart = onStartGame2,
                                    preview = { Game2PreviewBanner() },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                GameModeCard(
                                    eyebrow = stringResource(R.string.game1_eyebrow),
                                    title = stringResource(R.string.game1_title),
                                    description = stringResource(R.string.game1_desc),
                                    accentColor = DryAllGreen,
                                    badgeIcon = Icons.Rounded.Extension,
                                    metaLeft = stringResource(R.string.game1_meta_components, game1Count),
                                    metaRight = stringResource(R.string.game1_meta_points),
                                    buttonLabel = stringResource(R.string.game1_start_button),
                                    buttonTag = "start_game1_button",
                                    onStart = onStartGame1,
                                    preview = { Game1PreviewBanner() },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                GameModeCard(
                                    eyebrow = stringResource(R.string.game2_eyebrow),
                                    title = stringResource(R.string.game2_title),
                                    description = stringResource(R.string.game2_desc),
                                    accentColor = DryAllForest,
                                    badgeIcon = Icons.Rounded.Architecture,
                                    metaLeft = stringResource(R.string.game2_meta_components, game2Parts, game2Pipes),
                                    metaRight = stringResource(R.string.game2_meta_points),
                                    buttonLabel = stringResource(R.string.game2_start_button),
                                    buttonTag = "start_game2_button",
                                    onStart = onStartGame2,
                                    preview = { Game2PreviewBanner() },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        // Featured Expert Level 3 Troubleshooting Challenge Card
                        ExpertLevel3Card(
                            isWide = isWide,
                            onStart = onStartLevel3
                        )

                        // Official Refrigerant & Oil Line Legend Card
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "OFFICIAL CIRCUIT LEGEND",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.9.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "Open Guide →",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = palette.brandGreen,
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(6.dp))
                                            .clickable(onClick = onOpenReference)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                            .testTag("home_legend_open_guide")
                                    )
                                }
                                PipeLegendStrip(compact = false)
                            }
                        }

                        // Signature Dry All Forest-Green Footer Banner
                        FooterBrandBanner(isWide = isWide)

                        Spacer(Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroBanner(
    settings: GameSettings,
    isWide: Boolean,
    onOpenReference: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 3.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            // Left Dry All green engineering accent stripe
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(5.dp)
                    .background(Brush.verticalGradient(listOf(DryAllGreen, DryAllGreenArrow)))
            )

            if (isWide) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 24.dp, vertical = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(22.dp)
                ) {
                    HeroTextContent(
                        settings = settings,
                        isWide = true,
                        onOpenSettings = onOpenSettings,
                        modifier = Modifier.weight(1.06f)
                    )
                    TemplatePreviewFrame(
                        onClick = onOpenReference,
                        modifier = Modifier.weight(0.94f)
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 18.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    HeroTextContent(
                        settings = settings,
                        isWide = false,
                        onOpenSettings = onOpenSettings,
                        modifier = Modifier.fillMaxWidth()
                    )
                    TemplatePreviewFrame(
                        onClick = onOpenReference,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroTextContent(
    settings: GameSettings,
    isWide: Boolean,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(DryAllGreen)
                    )
                    Text(
                        text = stringResource(R.string.home_badge_simulation),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.7.sp
                        ),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Language,
                        contentDescription = null,
                        tint = DryAllGreenLabel,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = stringResource(R.string.brand_website),
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Text(
            text = stringResource(R.string.home_heading),
            style = if (isWide) MaterialTheme.typography.displaySmall else MaterialTheme.typography.headlineLarge,
            color = DryAllForest
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.home_subtitle),
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(14.dp))

        // Active configuration quick chips (tap to adjust in Settings)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ConfigPill(
                icon = Icons.Rounded.Tune,
                label = if (settings.difficulty == Difficulty.BEGINNER) "Beginner" else "Expert",
                onClick = onOpenSettings
            )
            ConfigPill(
                icon = Icons.Rounded.Timer,
                label = "${settings.timerSeconds}s",
                onClick = onOpenSettings
            )
            ConfigPill(
                icon = Icons.Rounded.AcUnit,
                label = stringResource(
                    if (settings.circuitConfig.coaxialRole == CoaxialRole.EVAPORATOR)
                        R.string.config_chip_evaporator
                    else R.string.config_chip_additional
                ),
                onClick = onOpenSettings
            )
        }
    }
}

@Composable
private fun TemplatePreviewFrame(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("home_template_preview"),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.5.dp, TemplateFrameGrey),
        shadowElevation = 2.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.36f)
                .padding(6.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_dry_all_template),
                contentDescription = stringResource(R.string.hero_image_desc),
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(4.dp),
                shape = RoundedCornerShape(8.dp),
                color = DryAllForest.copy(alpha = 0.86f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.OpenInFull,
                        contentDescription = null,
                        tint = DryAllGreenArrow,
                        modifier = Modifier.size(11.dp)
                    )
                    Text(
                        text = "Inspect",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun ConfigPill(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = DryAllGreen,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = label,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                color = DryAllForest
            )
        }
    }
}

@Composable
private fun GameModeCard(
    eyebrow: String,
    title: String,
    description: String,
    accentColor: Color,
    badgeIcon: ImageVector,
    metaLeft: String,
    metaRight: String,
    buttonLabel: String,
    buttonTag: String,
    onStart: () -> Unit,
    preview: @Composable BoxScope.() -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 4.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(166.dp)
            ) {
                preview()
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = accentColor.copy(alpha = 0.95f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = badgeIcon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = eyebrow,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.7.sp
                            ),
                            color = Color.White
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = DryAllForest
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Text(
                            text = metaLeft,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = metaRight,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                Spacer(Modifier.height(2.dp))
                Button(
                    onClick = onStart,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag(buttonTag),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = buttonLabel,
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

/**
 * Lightweight preview for Game 1: official Dry All template subtly framed behind floating
 * authentic Dry All product tiles snapping into dashed green installation placeholders.
 */
@Composable
private fun BoxScope.Game1PreviewBanner() {
    val palette = LocalDryAllColors.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(Color.White, MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f))
                )
            )
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_dry_all_template),
            contentDescription = stringResource(R.string.game1_image_desc),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.20f)
        )
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 18.dp, top = 46.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MiniProductTile(type = ComponentType.OIL_SEPARATOR, label = "Oil Sep.")
            DashedDropPreviewSlot()
            MiniProductTile(type = ComponentType.LIQUID_LINE_FILTER_DRIER, label = "Filter Drier")
            DashedDropPreviewSlot()
            MiniProductTile(type = ComponentType.SIGHT_GLASS, label = "Sight Glass")
        }
        // Thin green baseline piping accent connecting the bottom preview strip
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(3.dp)
                .background(palette.brandGreen.copy(alpha = 0.45f))
        )
    }
}

@Composable
private fun DashedDropPreviewSlot() {
    Box(
        modifier = Modifier.size(48.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRoundRect(
                color = DryAllGreen.copy(alpha = 0.12f),
                cornerRadius = CornerRadius(10.dp.toPx())
            )
            drawRoundRect(
                color = DryAllGreen,
                cornerRadius = CornerRadius(10.dp.toPx()),
                style = Stroke(
                    width = 1.6.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
                )
            )
        }
        Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = null,
            tint = DryAllGreen,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun MiniProductTile(type: ComponentType, label: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            ComponentIllustration(
                type = type,
                modifier = Modifier.size(44.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = DryAllForest,
                maxLines = 1
            )
        }
    }
}

/**
 * Bold forest-green blueprint preview for Game 2: drafting grid, modular component tiles,
 * and the official 5-color template refrigerant & oil piping spectrum bar.
 */
@Composable
private fun BoxScope.Game2PreviewBanner() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(DryAllForest, DryAllGreenDark)))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 18.dp.toPx()
            var x = 0f
            while (x <= size.width) {
                drawLine(Color.White.copy(alpha = 0.08f), Offset(x, 0f), Offset(x, size.height), 0.9f)
                x += step
            }
            var y = 0f
            while (y <= size.height) {
                drawLine(Color.White.copy(alpha = 0.08f), Offset(0f, y), Offset(size.width, y), 0.9f)
                y += step
            }
            // Stylized 5-color official template pipe bar running across the lower blueprint
            val pipeColors = listOf(
                PipeHighPressureGas,
                PipeHighPressureLiquid,
                PipeLowPressureLiquid,
                PipeLowPressureGas,
                PipeOil
            )
            val barY = size.height - 16.dp.toPx()
            val barH = 7.dp.toPx()
            val pad = 18.dp.toPx()
            val gap = 6.dp.toPx()
            val segW = (size.width - pad * 2f - gap * (pipeColors.size - 1)) / pipeColors.size
            pipeColors.forEachIndexed { idx, color ->
                val left = pad + idx * (segW + gap)
                drawRoundRect(
                    color = PipeOutlineInk,
                    topLeft = Offset(left - 1.dp.toPx(), barY - 1.dp.toPx()),
                    size = Size(segW + 2.dp.toPx(), barH + 2.dp.toPx()),
                    cornerRadius = CornerRadius(3.dp.toPx())
                )
                drawRoundRect(
                    color = color,
                    topLeft = Offset(left, barY),
                    size = Size(segW, barH),
                    cornerRadius = CornerRadius(2.dp.toPx())
                )
            }
        }
        Row(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 32.dp, bottom = 18.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MiniProductTile(type = ComponentType.COMPRESSOR, label = "Compressor")
            MiniProductTile(type = ComponentType.CONDENSER, label = "Condenser")
            MiniProductTile(type = ComponentType.EXPANSION_VALVE, label = "Exp. Valve")
            MiniProductTile(type = ComponentType.REFRIGERANT_RECEIVER, label = "Receiver")
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExpertLevel3Card(
    isWide: Boolean,
    onStart: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.6.dp, DryAllGreen.copy(alpha = 0.55f)),
        shadowElevation = 4.dp
    ) {
        val copyContent: @Composable (Modifier) -> Unit = { mod ->
            Column(
                modifier = mod.padding(if (isWide) 22.dp else 18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = DryAllForest
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Build,
                                contentDescription = null,
                                tint = DryAllGreenArrow,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = stringResource(R.string.level3_eyebrow),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.7.sp
                                ),
                                color = Color.White
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = DryAllGreenArrow
                    ) {
                        Text(
                            text = stringResource(R.string.level3_badge_new),
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp,
                            color = DryAllForest,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.level3_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = DryAllForest
                )
                Text(
                    text = stringResource(R.string.level3_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Text(
                            text = stringResource(R.string.level3_meta_rounds),
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = stringResource(R.string.level3_meta_points),
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
                Spacer(Modifier.height(2.dp))
                Button(
                    onClick = onStart,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("start_level3_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DryAllGreen)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.level3_start_button),
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        if (isWide) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
            ) {
                Box(
                    modifier = Modifier
                        .weight(0.95f)
                        .fillMaxHeight()
                ) {
                    Level3PreviewBanner()
                }
                copyContent(Modifier.weight(1.05f))
            }
        } else {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(152.dp)
                ) {
                    Level3PreviewBanner()
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                copyContent(Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun BoxScope.Level3PreviewBanner() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(DryAllGreenDark, DryAllGreen, DryAllForest)))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val midY = size.height * 0.56f
            val pad = 16.dp.toPx()
            drawLine(
                color = PipeOutlineInk.copy(alpha = 0.7f),
                start = Offset(pad, midY),
                end = Offset(size.width - pad, midY),
                strokeWidth = 7.dp.toPx()
            )
            drawLine(
                color = DryAllGreenArrow,
                start = Offset(pad, midY),
                end = Offset(size.width - pad, midY),
                strokeWidth = 4.dp.toPx()
            )
        }
        Surface(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp),
            shape = RoundedCornerShape(8.dp),
            color = Color.White.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, DryAllGreenArrow.copy(alpha = 0.55f))
        ) {
            Text(
                text = "STRAIGHT-LINE CIRCUIT  •  HP → LP",
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
        Row(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(start = 10.dp, end = 10.dp, top = 26.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MiniProductTile(type = ComponentType.LIQUID_LINE_FILTER_DRIER, label = "Filter Drier")
            MiniProductTile(type = ComponentType.SUCTION_ACCUMULATOR, label = "Accumulator")
            MiniProductTile(type = ComponentType.OIL_SEPARATOR, label = "Oil Sep.")
            MiniProductTile(type = ComponentType.REFRIGERANT_RECEIVER, label = "Receiver")
        }
    }
}

@Composable
private fun FooterBrandBanner(isWide: Boolean) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = DryAllForest
    ) {
        if (isWide) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                DryAllLogo(height = 28.dp, showTagline = false, onDarkSurface = true)
                Text(
                    text = stringResource(R.string.home_tagline),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        lineHeight = 17.sp
                    ),
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp)
                )
                Text(
                    text = stringResource(R.string.brand_website),
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.5.sp,
                    color = DryAllGreenArrow
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DryAllLogo(height = 26.dp, showTagline = false, onDarkSurface = true)
                Text(
                    text = stringResource(R.string.home_tagline),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        lineHeight = 17.sp
                    ),
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = stringResource(R.string.brand_website),
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    color = DryAllGreenArrow
                )
            }
        }
    }
}

/**
 * Subtle animated industrial drafting blueprint grid with gently orbiting green
 * refrigeration-cycle arcs and drifting flow nodes.
 */
@Composable
private fun AnimatedDraftingBackdrop(modifier: Modifier = Modifier) {
    val palette = LocalDryAllColors.current
    val transition = rememberInfiniteTransition(label = "home_backdrop")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "backdrop_phase"
    )

    Canvas(modifier = modifier) {
        val step = 28.dp.toPx()
        var x = 0f
        while (x <= size.width) {
            drawLine(
                color = palette.gridLine.copy(alpha = 0.40f),
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = 0.8f
            )
            x += step
        }
        var y = 0f
        while (y <= size.height) {
            drawLine(
                color = palette.gridLine.copy(alpha = 0.40f),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 0.8f
            )
            y += step
        }

        // Subtle slowly rotating orbital refrigeration rings in background corners
        val c1 = Offset(size.width * 0.92f, size.height * 0.30f)
        val r1 = size.minDimension * 0.32f
        drawCircle(
            color = DryAllGreen.copy(alpha = 0.06f),
            radius = r1,
            center = c1,
            style = Stroke(width = 2.dp.toPx())
        )
        val angle1 = phase * 2f * PI.toFloat()
        drawCircle(
            color = DryAllGreenArrow.copy(alpha = 0.28f),
            radius = 5.dp.toPx(),
            center = Offset(c1.x + cos(angle1) * r1, c1.y + sin(angle1) * r1)
        )

        val c2 = Offset(size.width * 0.08f, size.height * 0.78f)
        val r2 = size.minDimension * 0.26f
        drawCircle(
            color = DryAllGreenArrow.copy(alpha = 0.07f),
            radius = r2,
            center = c2,
            style = Stroke(width = 1.8.dp.toPx())
        )
        val angle2 = -phase * 2f * PI.toFloat()
        drawCircle(
            color = DryAllGreen.copy(alpha = 0.24f),
            radius = 4.5.dp.toPx(),
            center = Offset(c2.x + cos(angle2) * r2, c2.y + sin(angle2) * r2)
        )
    }
}
