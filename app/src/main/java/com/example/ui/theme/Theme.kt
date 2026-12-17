package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class DryAllExtendedColors(
    val forest: Color = DryAllForest,
    val brandGreen: Color = DryAllGreen,
    val labelGreen: Color = DryAllGreenLabel,
    val arrowGreen: Color = DryAllGreenArrow,
    val logoCyan: Color = DryAllLogoCyan,
    val frameGrey: Color = TemplateFrameGrey,
    val gridLine: Color = DraftingGridLine,
    val gridMajor: Color = DraftingGridMajor,
    val correct: Color = StatusCorrect,
    val correctBg: Color = StatusCorrectBg,
    val error: Color = StatusError,
    val errorBg: Color = StatusErrorBg,
    val warning: Color = StatusWarning,
    val warningBg: Color = StatusWarningBg,
    val dischargeGas: Color = PipeHighPressureGas,
    val hpLiquid: Color = PipeHighPressureLiquid,
    val lpLiquid: Color = PipeLowPressureLiquid,
    val suctionGas: Color = PipeLowPressureGas,
    val oilReturn: Color = PipeOil,
    val pipeOutline: Color = PipeOutlineInk
)

val LocalDryAllColors = staticCompositionLocalOf { DryAllExtendedColors() }

private val DryAllLightColorScheme = lightColorScheme(
    primary = DryAllGreen,
    onPrimary = Color.White,
    primaryContainer = DryAllMintContainer,
    onPrimaryContainer = DryAllOnMintContainer,
    secondary = IndustrialGrey,
    onSecondary = Color.White,
    secondaryContainer = IndustrialGreyContainer,
    onSecondaryContainer = IndustrialOnGreyContainer,
    tertiary = DryAllLogoCyan,
    onTertiary = Color.White,
    tertiaryContainer = DryAllLogoCyanContainer,
    onTertiaryContainer = DryAllForest,
    background = PageBackground,
    onBackground = InkPrimary,
    surface = CanvasWhite,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceHigh,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = CanvasWhite,
    surfaceContainerLow = SurfaceLow,
    surfaceContainer = PageBackground,
    surfaceContainerHigh = SurfaceHigh,
    surfaceContainerHighest = SurfaceHighest,
    outline = BorderSubtle,
    outlineVariant = BorderHairline,
    error = StatusError,
    onError = Color.White,
    errorContainer = StatusErrorBg,
    onErrorContainer = StatusError
)

private val DryAllShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun DryAllTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalDryAllColors provides DryAllExtendedColors()) {
        MaterialTheme(
            colorScheme = DryAllLightColorScheme,
            typography = DryAllTypography,
            shapes = DryAllShapes,
            content = content
        )
    }
}
