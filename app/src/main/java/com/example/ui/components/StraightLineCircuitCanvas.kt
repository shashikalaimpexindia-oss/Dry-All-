package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ComponentType
import com.example.model.Difficulty
import com.example.model.NormPoint
import com.example.model.PipeLineType
import com.example.model.TroubleshootingProduct
import com.example.model.TroubleshootingSlot
import com.example.ui.theme.DryAllForest
import com.example.ui.theme.DryAllGreen
import com.example.ui.theme.DryAllGreenArrow
import com.example.ui.theme.DryAllGreenLabel
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalDryAllColors
import com.example.ui.theme.PipeHighPressureGas
import com.example.ui.theme.PipeHighPressureLiquid
import com.example.ui.theme.PipeLowPressureGas
import com.example.ui.theme.PipeLowPressureLiquid
import com.example.ui.theme.PipeOil
import com.example.ui.theme.PipeOutlineInk
import com.example.ui.theme.StatusError
import com.example.ui.theme.TemplateFrameGrey
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

private data class CircuitNodePlacement(
    val center: NormPoint,
    val widthFrac: Float,
    val heightFrac: Float
)

private data class StraightPipeSegment(
    val points: List<NormPoint>,
    val color: Color,
    val isOilReturn: Boolean = false,
    val isConnected: Boolean = true
)

/**
 * Clean, straight-line refrigeration-cycle schematic exclusively for Expert Level 3.
 *
 * Displays the four core vapour-compression components in order:
 * COMPRESSOR -> CONDENSER -> EXPANSION DEVICE -> EVAPORATOR -> COMPRESSOR
 *
 * - On wide screens (`>= 600.dp`), all four core components lie along one crisp straight
 *   horizontal line with a straight suction return line beneath.
 * - On compact portrait phones (`< 600.dp`), uses a spacious 3-column orthogonal loop
 *   (high-pressure top/right, low-pressure bottom/left) so every component and installation
 *   slot stays simultaneously visible with zero scrolling during drag-and-drop.
 */
@Composable
fun StraightLineCircuitCanvas(
    installedSlots: Map<TroubleshootingSlot, TroubleshootingProduct>,
    isFlowing: Boolean,
    difficulty: Difficulty,
    hoveredSlotId: String? = null,
    lastWrongSlot: TroubleshootingSlot? = null,
    wrongShakeTick: Int = 0,
    hasSelectedProduct: Boolean = false,
    interactive: Boolean = true,
    dragDropController: DragDropController? = null,
    onSlotTapped: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val palette = LocalDryAllColors.current
    val density = LocalDensity.current

    val infinite = rememberInfiniteTransition(label = "l3_circuit_flow")
    val flowPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "l3_flow_phase"
    )
    val fanAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "l3_fan_angle"
    )

    // Smooth auto-connect sweep whenever a correct product is installed
    val connectProgress by animateFloatAsState(
        targetValue = if (installedSlots.isNotEmpty()) 1f else 0f,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "l3_connect_progress"
    )

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(1.8.dp, if (isFlowing) DryAllGreen else TemplateFrameGrey),
        shadowElevation = 2.dp
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp)
        ) {
            val isWide = maxWidth >= 560.dp
            val widthPx = with(density) { maxWidth.toPx() }
            val heightPx = with(density) { maxHeight.toPx() }

            val coreLayout = remember(isWide) {
                if (isWide) wideCoreLayout() else compactCoreLayout()
            }
            val slotLayout = remember(isWide) {
                if (isWide) wideSlotLayout() else compactSlotLayout()
            }
            val oilSepInstalled = installedSlots[TroubleshootingSlot.DISCHARGE_LINE_OIL_SEP] ==
                TroubleshootingProduct.OIL_SEPARATOR
            val pipes = remember(isWide, oilSepInstalled) {
                if (isWide) widePipes(oilSepInstalled) else compactPipes(oilSepInstalled)
            }

            // 1. Background HP/LP pressure zone shading + pipes + animated flow arrows
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Faint drafting grid
                val gridStep = 22.dp.toPx()
                var gx = gridStep
                while (gx < w) {
                    drawLine(palette.gridLine.copy(alpha = 0.25f), Offset(gx, 0f), Offset(gx, h), 0.7f)
                    gx += gridStep
                }
                var gy = gridStep
                while (gy < h) {
                    drawLine(palette.gridLine.copy(alpha = 0.25f), Offset(0f, gy), Offset(w, gy), 0.7f)
                    gy += gridStep
                }

                // High-Pressure vs Low-Pressure shaded regions
                if (isWide) {
                    val splitX = w * 0.72f
                    val splitY = h * 0.62f
                    drawRect(
                        color = PipeHighPressureGas.copy(alpha = 0.045f),
                        topLeft = Offset(0f, 0f),
                        size = Size(splitX, splitY)
                    )
                    drawRect(
                        color = PipeLowPressureGas.copy(alpha = 0.045f),
                        topLeft = Offset(splitX, 0f),
                        size = Size(w - splitX, h)
                    )
                    drawRect(
                        color = PipeLowPressureGas.copy(alpha = 0.045f),
                        topLeft = Offset(0f, splitY),
                        size = Size(splitX, h - splitY)
                    )
                    drawLine(
                        color = TemplateFrameGrey.copy(alpha = 0.85f),
                        start = Offset(splitX, h * 0.06f),
                        end = Offset(splitX, splitY),
                        strokeWidth = 1.2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
                    )
                    drawLine(
                        color = TemplateFrameGrey.copy(alpha = 0.85f),
                        start = Offset(w * 0.03f, splitY),
                        end = Offset(splitX, splitY),
                        strokeWidth = 1.2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
                    )
                } else {
                    // Compact portrait: top+right = High-Pressure, bottom+left = Low-Pressure
                    val splitY = h * 0.74f
                    val splitX = w * 0.34f
                    drawRect(
                        color = PipeHighPressureGas.copy(alpha = 0.045f),
                        topLeft = Offset(0f, 0f),
                        size = Size(w, h * 0.28f)
                    )
                    drawRect(
                        color = PipeHighPressureLiquid.copy(alpha = 0.035f),
                        topLeft = Offset(w * 0.64f, h * 0.28f),
                        size = Size(w * 0.36f, splitY - h * 0.28f)
                    )
                    drawRect(
                        color = PipeLowPressureGas.copy(alpha = 0.045f),
                        topLeft = Offset(0f, h * 0.28f),
                        size = Size(splitX, h - h * 0.28f)
                    )
                    drawRect(
                        color = PipeLowPressureLiquid.copy(alpha = 0.05f),
                        topLeft = Offset(splitX, splitY),
                        size = Size(w - splitX, h - splitY)
                    )
                }

                // Draw template-styled dark-outlined refrigerant & oil pipes
                val pipeWidth = (minOf(w, h) * 0.026f).coerceIn(4.dp.toPx(), 7.5.dp.toPx())
                val outlineWidth = pipeWidth + 2.2.dp.toPx()

                pipes.forEach { seg ->
                    val scaled = seg.points.map { Offset(it.x * w, it.y * h) }
                    val alpha = if (seg.isOilReturn) connectProgress.coerceIn(0f, 1f) else if (isFlowing) 1f else 0.72f
                    if (alpha <= 0.02f) return@forEach

                    val path = Path().apply {
                        moveTo(scaled.first().x, scaled.first().y)
                        for (i in 1 until scaled.size) {
                            lineTo(scaled[i].x, scaled[i].y)
                        }
                    }
                    val actualPipeW = if (seg.isOilReturn) pipeWidth * 0.65f else pipeWidth
                    val actualOutlineW = actualPipeW + 1.8.dp.toPx()

                    drawPath(
                        path = path,
                        color = PipeOutlineInk.copy(alpha = alpha * 0.9f),
                        style = Stroke(width = actualOutlineW, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                    drawPath(
                        path = path,
                        color = seg.color.copy(alpha = alpha),
                        style = Stroke(width = actualPipeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )

                    // Animated directional arrows when circuit is flowing; static subtle chevrons otherwise
                    drawPipeDirectionArrows(
                        points = scaled,
                        phase = if (isFlowing) flowPhase else 0.5f,
                        arrowColor = if (seg.isOilReturn) PipeOutlineInk else if (isFlowing) DryAllGreenArrow else PipeOutlineInk.copy(alpha = 0.75f),
                        arrowSize = (actualPipeW * 1.45f).coerceIn(6.dp.toPx(), 10.dp.toPx()),
                        spacingPx = if (isWide) 92.dp.toPx() else 68.dp.toPx(),
                        animated = isFlowing
                    )
                }
            }

            // 2. High-Pressure / Low-Pressure zone label pills
            ZoneTagPill(
                text = "HIGH-PRESSURE SIDE",
                accent = PipeHighPressureGas,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 6.dp, top = 2.dp)
            )
            ZoneTagPill(
                text = "LOW-PRESSURE SIDE",
                accent = PipeLowPressureGas,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 6.dp, bottom = 2.dp)
            )

            // 3. Four Core Refrigeration-Cycle Components
            val coreLabels = mapOf(
                ComponentType.COMPRESSOR to "Compressor",
                ComponentType.CONDENSER to "Condenser",
                ComponentType.EXPANSION_VALVE to "Expansion Device",
                ComponentType.EVAPORATOR to "Evaporator"
            )
            coreLayout.forEach { (type, placement) ->
                val boxW = (maxWidth * placement.widthFrac)
                val boxH = (maxHeight * placement.heightFrac)
                val leftPx = (placement.center.x * widthPx - with(density) { boxW.toPx() } / 2f).roundToInt()
                val topPx = (placement.center.y * heightPx - with(density) { boxH.toPx() } / 2f).roundToInt()

                CoreCycleNode(
                    type = type,
                    label = coreLabels[type] ?: type.shortName,
                    isFlowing = isFlowing,
                    fanAngle = fanAngle,
                    compact = !isWide,
                    modifier = Modifier
                        .offset { IntOffset(leftPx, topPx) }
                        .size(width = boxW, height = boxH)
                )
            }

            // 4. Four Interactive Dry All Product Installation Slots
            TroubleshootingSlot.entries.forEach { slot ->
                val placement = slotLayout[slot] ?: return@forEach
                val boxW = (maxWidth * placement.widthFrac)
                val boxH = (maxHeight * placement.heightFrac)
                val leftPx = (placement.center.x * widthPx - with(density) { boxW.toPx() } / 2f).roundToInt()
                val topPx = (placement.center.y * heightPx - with(density) { boxH.toPx() } / 2f).roundToInt()
                val installed = installedSlots[slot]
                val isHovered = hoveredSlotId == slot.id
                val isWrong = lastWrongSlot == slot

                TroubleshootingDropSlot(
                    slot = slot,
                    installed = installed,
                    difficulty = difficulty,
                    isHovered = isHovered,
                    isWrong = isWrong,
                    wrongShakeTick = wrongShakeTick,
                    highlightReady = hasSelectedProduct && installed == null && interactive,
                    interactive = interactive && installed == null,
                    compact = !isWide,
                    isVerticalFlow = !isWide && (slot == TroubleshootingSlot.LIQUID_LINE_RECEIVER ||
                        slot == TroubleshootingSlot.LIQUID_LINE_DRIER ||
                        slot == TroubleshootingSlot.SUCTION_LINE_ACCUMULATOR),
                    onBoundsChanged = { rect ->
                        if (interactive && installed == null) {
                            dragDropController?.registerSlot(slot.id, rect)
                        }
                    },
                    onTap = { onSlotTapped(slot.id) },
                    boxWidth = boxW,
                    boxHeight = boxH,
                    modifier = Modifier.offset { IntOffset(leftPx, topPx) }
                )
            }
        }
    }
}

@Composable
private fun ZoneTagPill(text: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = accent.copy(alpha = 0.11f),
        border = BorderStroke(0.8.dp, accent.copy(alpha = 0.35f))
    ) {
        Text(
            text = text,
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 8.sp,
            letterSpacing = 0.5.sp,
            color = accent,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun CoreCycleNode(
    type: ComponentType,
    label: String,
    isFlowing: Boolean,
    fanAngle: Float,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.3.dp, DryAllForest.copy(alpha = 0.38f)),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = if (compact) 4.dp else 6.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            ComponentIllustration(
                type = type,
                isActive = isFlowing,
                fanAngleDeg = fanAngle,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = if (compact) 8.5.sp else 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = if (compact) 10.sp else 11.sp
                ),
                color = DryAllForest,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TroubleshootingDropSlot(
    slot: TroubleshootingSlot,
    installed: TroubleshootingProduct?,
    difficulty: Difficulty,
    isHovered: Boolean,
    isWrong: Boolean,
    wrongShakeTick: Int,
    highlightReady: Boolean,
    interactive: Boolean,
    compact: Boolean,
    isVerticalFlow: Boolean,
    onBoundsChanged: (androidx.compose.ui.geometry.Rect) -> Unit,
    onTap: () -> Unit,
    boxWidth: Dp,
    boxHeight: Dp,
    modifier: Modifier = Modifier
) {
    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(wrongShakeTick, isWrong) {
        if (isWrong && wrongShakeTick > 0) {
            shakeOffset.snapTo(0f)
            listOf(-10f, 10f, -7f, 7f, -3f, 0f).forEach { target ->
                shakeOffset.animateTo(target, tween(45))
            }
        }
    }

    val snapScale by animateFloatAsState(
        targetValue = if (installed != null) 1f else if (isHovered) 1.07f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "l3_slot_scale"
    )

    val safeW = boxWidth.coerceAtLeast(48.dp)
    val safeH = boxHeight.coerceAtLeast(48.dp)

    Box(
        modifier = modifier
            .size(width = safeW, height = safeH)
            .graphicsLayer {
                translationX = shakeOffset.value
                scaleX = snapScale
                scaleY = snapScale
            }
            .onGloballyPositioned { coords ->
                if (coords.isAttached) onBoundsChanged(coords.boundsInWindow())
            }
            .then(
                if (interactive) {
                    Modifier
                        .clip(RoundedCornerShape(11.dp))
                        .clickable(onClick = onTap)
                } else {
                    Modifier
                }
            )
            .testTag(slot.id),
        contentAlignment = Alignment.Center
    ) {
        if (installed != null) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(11.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                border = BorderStroke(2.dp, DryAllGreen),
                shadowElevation = 3.dp
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 4.dp, vertical = 3.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        ComponentIllustration(
                            type = installed.componentType,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        )
                        Text(
                            text = installed.displayName,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = if (compact) 7.5.sp else 8.5.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 9.5.sp
                            ),
                            color = DryAllForest,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    // Verified green badge
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(2.dp)
                            .size(15.dp),
                        shape = CircleShape,
                        color = Color.White
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Installed",
                            tint = DryAllGreen,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    // IN / OUT connection badges when product snaps cleanly into piping
                    val inReversed = slot == TroubleshootingSlot.SUCTION_LINE_ACCUMULATOR
                    val inAlign = when {
                        isVerticalFlow && inReversed -> Alignment.BottomCenter
                        isVerticalFlow -> Alignment.TopCenter
                        inReversed -> Alignment.CenterEnd
                        else -> Alignment.CenterStart
                    }
                    val outAlign = when {
                        isVerticalFlow && inReversed -> Alignment.TopCenter
                        isVerticalFlow -> Alignment.BottomCenter
                        inReversed -> Alignment.CenterStart
                        else -> Alignment.CenterEnd
                    }
                    PortMicroBadge("IN", Modifier.align(inAlign))
                    PortMicroBadge("OUT", Modifier.align(outAlign))
                }
            }
        } else {
            val borderColor = when {
                isWrong -> StatusError
                isHovered -> DryAllGreen
                highlightReady -> DryAllGreenLabel
                else -> DryAllForest.copy(alpha = 0.45f)
            }
            val fillColor = when {
                isWrong -> StatusError.copy(alpha = 0.14f)
                isHovered -> DryAllGreen.copy(alpha = 0.18f)
                highlightReady -> DryAllGreen.copy(alpha = 0.08f)
                else -> Color.White.copy(alpha = 0.94f)
            }
            Box(modifier = Modifier.fillMaxSize()) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRoundRect(
                        color = fillColor,
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(10.dp.toPx())
                    )
                    drawRoundRect(
                        color = borderColor,
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(10.dp.toPx()),
                        style = Stroke(
                            width = if (isHovered || isWrong || highlightReady) 2.dp.toPx() else 1.4.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
                        )
                    )
                }
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 4.dp, vertical = 3.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = slot.shortLineLabel,
                        tint = borderColor,
                        modifier = Modifier.size(if (compact) 14.dp else 16.dp)
                    )
                    Text(
                        text = if (difficulty == Difficulty.BEGINNER) slot.shortLineLabel else slot.expertCode,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = if (compact) 7.5.sp else 8.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 9.5.sp
                        ),
                        color = if (isWrong) StatusError else DryAllForest,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun PortMicroBadge(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(3.dp))
            .background(DryAllForest.copy(alpha = 0.88f))
            .padding(horizontal = 2.5.dp, vertical = 0.5.dp)
    ) {
        Text(
            text = text,
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 6.sp,
            color = Color.White,
            lineHeight = 7.sp
        )
    }
}

private fun DrawScope.drawPipeDirectionArrows(
    points: List<Offset>,
    phase: Float,
    arrowColor: Color,
    arrowSize: Float,
    spacingPx: Float,
    animated: Boolean
) {
    if (points.size < 2) return
    val segLengths = FloatArray(points.size - 1)
    var totalLen = 0f
    for (i in 0 until points.size - 1) {
        val len = hypot(points[i + 1].x - points[i].x, points[i + 1].y - points[i].y)
        segLengths[i] = len
        totalLen += len
    }
    if (totalLen < arrowSize * 1.6f) return

    fun sampleAt(dist: Float): Pair<Offset, Float> {
        var remaining = dist.coerceIn(0f, totalLen)
        for (i in segLengths.indices) {
            val len = segLengths[i]
            if (remaining <= len || i == segLengths.lastIndex) {
                val t = if (len > 0f) remaining / len else 0f
                val p0 = points[i]
                val p1 = points[i + 1]
                val pos = Offset(p0.x + (p1.x - p0.x) * t, p0.y + (p1.y - p0.y) * t)
                val angle = atan2(p1.y - p0.y, p1.x - p0.x)
                return pos to angle
            }
            remaining -= len
        }
        return points.last() to 0f
    }

    val startOffset = if (animated) (phase * spacingPx) % spacingPx else spacingPx * 0.5f
    var d = startOffset
    while (d < totalLen - arrowSize * 0.6f) {
        if (d > arrowSize * 0.6f) {
            val (pos, angle) = sampleAt(d)
            drawChevron(pos, angle, arrowSize, arrowColor)
        }
        d += spacingPx
    }
}

private fun DrawScope.drawChevron(center: Offset, angleRad: Float, size: Float, color: Color) {
    val tip = Offset(center.x + cos(angleRad) * size * 0.62f, center.y + sin(angleRad) * size * 0.62f)
    val leftAngle = angleRad + (142f * PI.toFloat() / 180f)
    val rightAngle = angleRad - (142f * PI.toFloat() / 180f)
    val backLeft = Offset(center.x + cos(leftAngle) * size * 0.62f, center.y + sin(leftAngle) * size * 0.62f)
    val backRight = Offset(center.x + cos(rightAngle) * size * 0.62f, center.y + sin(rightAngle) * size * 0.62f)

    val path = Path().apply {
        moveTo(tip.x, tip.y)
        lineTo(backLeft.x, backLeft.y)
        lineTo(center.x - cos(angleRad) * size * 0.2f, center.y - sin(angleRad) * size * 0.2f)
        lineTo(backRight.x, backRight.y)
        close()
    }
    drawPath(path, PipeOutlineInk.copy(alpha = 0.8f), style = Stroke(width = 1.6f, join = StrokeJoin.Round))
    drawPath(path, color)
}

// --- Wide horizontal straight-line layout (COMPRESSOR -> CONDENSER -> EXP. DEVICE -> EVAPORATOR) ---
private fun wideCoreLayout(): Map<ComponentType, CircuitNodePlacement> = mapOf(
    ComponentType.COMPRESSOR to CircuitNodePlacement(NormPoint(0.085f, 0.34f), 0.125f, 0.42f),
    ComponentType.CONDENSER to CircuitNodePlacement(NormPoint(0.365f, 0.34f), 0.130f, 0.42f),
    ComponentType.EXPANSION_VALVE to CircuitNodePlacement(NormPoint(0.755f, 0.34f), 0.115f, 0.40f),
    ComponentType.EVAPORATOR to CircuitNodePlacement(NormPoint(0.915f, 0.34f), 0.125f, 0.42f)
)

private fun wideSlotLayout(): Map<TroubleshootingSlot, CircuitNodePlacement> = mapOf(
    TroubleshootingSlot.DISCHARGE_LINE_OIL_SEP to CircuitNodePlacement(NormPoint(0.225f, 0.34f), 0.112f, 0.34f),
    TroubleshootingSlot.LIQUID_LINE_RECEIVER to CircuitNodePlacement(NormPoint(0.500f, 0.34f), 0.108f, 0.34f),
    TroubleshootingSlot.LIQUID_LINE_DRIER to CircuitNodePlacement(NormPoint(0.625f, 0.34f), 0.108f, 0.34f),
    TroubleshootingSlot.SUCTION_LINE_ACCUMULATOR to CircuitNodePlacement(NormPoint(0.495f, 0.80f), 0.145f, 0.28f)
)

private fun widePipes(showOilReturn: Boolean): List<StraightPipeSegment> = buildList {
    // Top straight line: Compressor -> Condenser (HP Gas, red)
    add(StraightPipeSegment(listOf(NormPoint(0.145f, 0.34f), NormPoint(0.300f, 0.34f)), PipeHighPressureGas))
    // Top straight line: Condenser -> Expansion Device (HP Liquid, magenta)
    add(StraightPipeSegment(listOf(NormPoint(0.430f, 0.34f), NormPoint(0.698f, 0.34f)), PipeHighPressureLiquid))
    // Top straight line: Expansion Device -> Evaporator (LP Liquid, sky blue)
    add(StraightPipeSegment(listOf(NormPoint(0.812f, 0.34f), NormPoint(0.854f, 0.34f)), PipeLowPressureLiquid))
    // Straight bottom return line: Evaporator -> Suction Accumulator slot -> Compressor (LP Gas, indigo)
    add(
        StraightPipeSegment(
            listOf(
                NormPoint(0.915f, 0.54f),
                NormPoint(0.915f, 0.80f),
                NormPoint(0.085f, 0.80f),
                NormPoint(0.085f, 0.54f)
            ),
            PipeLowPressureGas
        )
    )
    if (showOilReturn) {
        add(
            StraightPipeSegment(
                listOf(
                    NormPoint(0.225f, 0.51f),
                    NormPoint(0.225f, 0.59f),
                    NormPoint(0.120f, 0.59f),
                    NormPoint(0.120f, 0.54f)
                ),
                PipeOil,
                isOilReturn = true
            )
        )
    }
}

// --- Compact portrait loop layout (all 4 core + all 4 slots 100% visible, zero scroll) ---
private fun compactCoreLayout(): Map<ComponentType, CircuitNodePlacement> = mapOf(
    ComponentType.COMPRESSOR to CircuitNodePlacement(NormPoint(0.175f, 0.21f), 0.255f, 0.24f),
    ComponentType.CONDENSER to CircuitNodePlacement(NormPoint(0.825f, 0.21f), 0.255f, 0.24f),
    ComponentType.EXPANSION_VALVE to CircuitNodePlacement(NormPoint(0.825f, 0.82f), 0.255f, 0.23f),
    ComponentType.EVAPORATOR to CircuitNodePlacement(NormPoint(0.175f, 0.82f), 0.255f, 0.23f)
)

private fun compactSlotLayout(): Map<TroubleshootingSlot, CircuitNodePlacement> = mapOf(
    TroubleshootingSlot.DISCHARGE_LINE_OIL_SEP to CircuitNodePlacement(NormPoint(0.50f, 0.21f), 0.245f, 0.20f),
    TroubleshootingSlot.LIQUID_LINE_RECEIVER to CircuitNodePlacement(NormPoint(0.825f, 0.445f), 0.255f, 0.175f),
    TroubleshootingSlot.LIQUID_LINE_DRIER to CircuitNodePlacement(NormPoint(0.825f, 0.625f), 0.255f, 0.175f),
    TroubleshootingSlot.SUCTION_LINE_ACCUMULATOR to CircuitNodePlacement(NormPoint(0.175f, 0.525f), 0.255f, 0.21f)
)

private fun compactPipes(showOilReturn: Boolean): List<StraightPipeSegment> = buildList {
    // Compressor -> Condenser (top HP Gas, red)
    add(StraightPipeSegment(listOf(NormPoint(0.30f, 0.21f), NormPoint(0.70f, 0.21f)), PipeHighPressureGas))
    // Condenser -> Expansion Device (right HP Liquid, magenta)
    add(StraightPipeSegment(listOf(NormPoint(0.825f, 0.33f), NormPoint(0.825f, 0.71f)), PipeHighPressureLiquid))
    // Expansion Device -> Evaporator (bottom LP Liquid, sky blue)
    add(StraightPipeSegment(listOf(NormPoint(0.70f, 0.82f), NormPoint(0.30f, 0.82f)), PipeLowPressureLiquid))
    // Evaporator -> Compressor (left LP Gas, indigo)
    add(StraightPipeSegment(listOf(NormPoint(0.175f, 0.71f), NormPoint(0.175f, 0.33f)), PipeLowPressureGas))
    if (showOilReturn) {
        add(
            StraightPipeSegment(
                listOf(
                    NormPoint(0.50f, 0.31f),
                    NormPoint(0.50f, 0.37f),
                    NormPoint(0.24f, 0.37f),
                    NormPoint(0.24f, 0.33f)
                ),
                PipeOil,
                isOilReturn = true
            )
        )
    }
}
