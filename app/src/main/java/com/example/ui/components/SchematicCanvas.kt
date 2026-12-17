package com.example.ui.components

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.PriorityHigh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CircuitBlueprint
import com.example.model.CircuitSlot
import com.example.model.CoaxialRole
import com.example.model.ComponentType
import com.example.model.Difficulty
import com.example.model.PipeLineType
import com.example.model.WrongPipeAttempt
import com.example.ui.theme.DryAllForest
import com.example.ui.theme.DryAllGreen
import com.example.ui.theme.DryAllGreenArrow
import com.example.ui.theme.DryAllGreenLabel
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalDryAllColors
import com.example.ui.theme.PipeOutlineInk
import com.example.ui.theme.StatusCorrect
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.TemplateFrameGrey
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

private const val TEMPLATE_ASPECT = 1.40f

@Composable
fun SchematicCanvas(
    blueprint: CircuitBlueprint,
    placedSlots: Map<String, ComponentType>,
    connectedPipeIds: Set<String>,
    difficulty: Difficulty,
    isBlankBuildMode: Boolean,
    isPipingPhase: Boolean,
    isFlowing: Boolean,
    showSubtleFlow: Boolean,
    modifier: Modifier = Modifier,
    hoveredSlotId: String? = null,
    hintSlotId: String? = null,
    hintPipeId: String? = null,
    lastCorrectSlotId: String? = null,
    lastWrongSlotId: String? = null,
    wrongShakeTick: Int = 0,
    pipeSourceSlotId: String? = null,
    selectedPipeType: PipeLineType = PipeLineType.DISCHARGE_GAS,
    lastWrongPipe: WrongPipeAttempt? = null,
    comparisonErrorSlotIds: Set<String> = emptySet(),
    comparisonWrongPipes: List<WrongPipeAttempt> = emptyList(),
    isComparisonView: Boolean = false,
    showZoomControls: Boolean = true,
    dragDropController: DragDropController? = null,
    onSlotTapped: (String) -> Unit = {}
) {
    val palette = LocalDryAllColors.current
    val density = LocalDensity.current

    var scale by remember(blueprint.config) { mutableFloatStateOf(1f) }
    var pan by remember(blueprint.config) { mutableStateOf(Offset.Zero) }

    val infiniteTransition = rememberInfiniteTransition(label = "refrigeration_flow")
    val flowPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isFlowing) 1250 else 3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "flow_phase"
    )
    val fanAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "fan_angle"
    )
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hint_pulse"
    )

    val wrongPipeAlpha = remember { Animatable(0f) }
    LaunchedEffect(lastWrongPipe?.timestampMs) {
        if (lastWrongPipe != null) {
            wrongPipeAlpha.snapTo(1f)
            wrongPipeAlpha.animateTo(0f, tween(900))
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .clipToBounds()
            .background(MaterialTheme.colorScheme.background)
            .pointerInput(showZoomControls) {
                if (!showZoomControls) return@pointerInput
                detectTransformGestures { _, panChange, zoomChange, _ ->
                    val newScale = (scale * zoomChange).coerceIn(1f, 2.6f)
                    if (newScale > 1.01f) {
                        val maxPanX = size.width * (newScale - 1f) * 0.60f
                        val maxPanY = size.height * (newScale - 1f) * 0.60f
                        val nextPan = pan + panChange
                        pan = Offset(
                            nextPan.x.coerceIn(-maxPanX, maxPanX),
                            nextPan.y.coerceIn(-maxPanY, maxPanY)
                        )
                    } else {
                        pan = Offset.Zero
                    }
                    scale = newScale
                }
            },
        contentAlignment = Alignment.Center
    ) {
        val pad = if (isComparisonView) 4.dp else 10.dp
        val innerW = (maxWidth - pad * 2).coerceAtLeast(120.dp)
        val innerH = (maxHeight - pad * 2).coerceAtLeast(100.dp)

        val (sheetW, sheetH) = if (innerW / innerH > TEMPLATE_ASPECT) {
            (innerH * TEMPLATE_ASPECT) to innerH
        } else {
            innerW to (innerW / TEMPLATE_ASPECT)
        }

        val sheetWPx = with(density) { sheetW.toPx() }
        val sheetHPx = with(density) { sheetH.toPx() }
        val isCompactSheet = sheetW < 430.dp
        val frameCorner = if (isCompactSheet) 12.dp else 20.dp

        // Clean pure-white official Dry All template sheet framed in rounded silver-grey border
        Box(
            modifier = Modifier
                .size(sheetW, sheetH)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationX = pan.x
                    translationY = pan.y
                }
                .clip(RoundedCornerShape(frameCorner))
                .background(Color.White)
                .border(
                    width = if (isComparisonView) 1.dp else 2.dp,
                    color = TemplateFrameGrey,
                    shape = RoundedCornerShape(frameCorner)
                )
        ) {
            val showAuxiliaryFittings = !isBlankBuildMode || isFlowing || isComparisonView ||
                (isPipingPhase && difficulty == Difficulty.BEGINNER)

            // Layer 1: Optional subtle grid in blank build mode + official template pipes + static valves
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                if (isBlankBuildMode && !isFlowing) {
                    val step = (w / 28f).coerceAtLeast(12f)
                    var x = step
                    while (x < w) {
                        drawLine(
                            color = palette.gridLine.copy(alpha = 0.55f),
                            start = Offset(x, 0f),
                            end = Offset(x, h),
                            strokeWidth = 0.8f
                        )
                        x += step
                    }
                    var y = step
                    while (y < h) {
                        drawLine(
                            color = palette.gridLine.copy(alpha = 0.55f),
                            start = Offset(0f, y),
                            end = Offset(w, y),
                            strokeWidth = 0.8f
                        )
                        y += step
                    }
                }

                val strokeBase = (w * 0.0086f).coerceIn(3.0f, 10.5f)
                val arrowSize = (w * 0.0145f).coerceIn(5.2f, 14.5f)

                // Draw static thin auxiliary lines from the official Dry All template:
                // (a) Oil reservoir equalizer vent line to suction line
                // (b) TXV capillary sensing tube down to suction sensing bulb
                if (showAuxiliaryFittings) {
                    val auxStroke = (w * 0.0018f).coerceIn(0.9f, 2.0f)
                    // Equalizer line from Oil Reservoir top-left -> arch -> down-left -> suction line
                    val eqPath = Path().apply {
                        moveTo(w * 0.402f, h * 0.268f)
                        lineTo(w * 0.402f, h * 0.236f)
                        lineTo(w * 0.378f, h * 0.236f)
                        lineTo(w * 0.378f, h * 0.378f)
                        lineTo(w * 0.112f, h * 0.378f)
                    }
                    drawPath(
                        path = eqPath,
                        color = PipeOutlineInk.copy(alpha = 0.72f),
                        style = Stroke(width = auxStroke * 2.2f, join = StrokeJoin.Round)
                    )
                    drawPath(
                        path = eqPath,
                        color = Color.White,
                        style = Stroke(width = auxStroke * 0.95f, join = StrokeJoin.Round)
                    )

                    // TXV capillary tube to Sensing Bulb on suction line
                    val capPath = Path().apply {
                        moveTo(w * 0.405f, h * 0.102f)
                        lineTo(w * 0.405f, h * 0.075f)
                        lineTo(w * 0.365f, h * 0.075f)
                        lineTo(w * 0.335f, h * 0.352f)
                        lineTo(w * 0.172f, h * 0.352f)
                    }
                    drawPath(
                        path = capPath,
                        color = PipeOutlineInk.copy(alpha = 0.85f),
                        style = Stroke(width = auxStroke * 1.15f, join = StrokeJoin.Round)
                    )
                }

                // Draw refrigerant & oil pipes
                blueprint.pipes.forEach { pipe ->
                    val isConnected = connectedPipeIds.contains(pipe.id)
                    val isHint = hintPipeId == pipe.id
                    val pts = pipe.waypoints.map { Offset(it.x * w, it.y * h) }
                    if (pts.size < 2) return@forEach

                    val pipeColor = pipe.lineType.color(palette)

                    when {
                        isConnected -> {
                            drawTemplateOutlinedPipe(
                                points = pts,
                                fillColor = pipeColor,
                                outlineColor = PipeOutlineInk,
                                arrowColor = DryAllGreenArrow,
                                strokeWidth = if (pipe.lineType == PipeLineType.OIL_RETURN) strokeBase * 0.62f else strokeBase,
                                arrowSize = arrowSize,
                                animatePhase = when {
                                    isFlowing -> flowPhase
                                    showSubtleFlow -> flowPhase
                                    else -> null
                                },
                                vibrantFlow = isFlowing
                            )
                        }
                        isHint -> {
                            drawGhostPipe(
                                points = pts,
                                color = pipeColor.copy(alpha = 0.50f + 0.45f * pulse),
                                strokeWidth = strokeBase * 1.0f,
                                arrowSize = arrowSize * 0.9f
                            )
                        }
                        isPipingPhase && difficulty == Difficulty.BEGINNER -> {
                            drawGhostPipe(
                                points = pts,
                                color = TemplateFrameGrey.copy(alpha = 0.90f),
                                strokeWidth = strokeBase * 0.60f,
                                arrowSize = arrowSize * 0.70f
                            )
                        }
                        isComparisonView && !isConnected -> {
                            drawGhostPipe(
                                points = pts,
                                color = StatusError.copy(alpha = 0.50f),
                                strokeWidth = strokeBase * 0.62f,
                                arrowSize = arrowSize * 0.65f
                            )
                        }
                    }
                }

                // Draw static inline valves right on top of the connected pipes (matching attached template)
                if (showAuxiliaryFittings && connectedPipeIds.contains("pipe_sg_txv")) {
                    // Diaphragm Packless Valve centered at (0.518, 0.165)
                    val vx = w * 0.518f
                    val vy = h * 0.165f
                    val vr = (w * 0.015f).coerceIn(5f, 15f)
                    val sw = (w * 0.002f).coerceIn(1f, 2.2f)
                    drawRoundRect(
                        color = palette.hpLiquid,
                        topLeft = Offset(vx - vr * 1.15f, vy - vr * 0.52f),
                        size = Size(vr * 2.3f, vr * 1.04f),
                        cornerRadius = CornerRadius(3f)
                    )
                    drawRoundRect(
                        color = PipeOutlineInk,
                        topLeft = Offset(vx - vr * 1.15f, vy - vr * 0.52f),
                        size = Size(vr * 2.3f, vr * 1.04f),
                        cornerRadius = CornerRadius(3f),
                        style = Stroke(sw)
                    )
                    // Bonnet & handwheel
                    drawRect(Color.White, Offset(vx - vr * 0.3f, vy - vr * 1.25f), Size(vr * 0.6f, vr * 0.78f))
                    drawRect(PipeOutlineInk, Offset(vx - vr * 0.3f, vy - vr * 1.25f), Size(vr * 0.6f, vr * 0.78f), style = Stroke(sw))
                    drawRoundRect(Color.White, Offset(vx - vr * 1.05f, vy - vr * 1.55f), Size(vr * 2.1f, vr * 0.36f), CornerRadius(3f))
                    drawRoundRect(PipeOutlineInk, Offset(vx - vr * 1.05f, vy - vr * 1.55f), Size(vr * 2.1f, vr * 0.36f), CornerRadius(3f), style = Stroke(sw))
                }

                if (showAuxiliaryFittings && connectedPipeIds.contains("pipe_evp_s1")) {
                    // Seal Cap Packed Valve at (0.132, 0.352) & Sensing Bulb at (0.162, 0.352)
                    val vx = w * 0.132f
                    val vy = h * 0.352f
                    val vr = (w * 0.011f).coerceIn(4f, 11f)
                    val sw = (w * 0.0018f).coerceIn(0.9f, 2f)
                    drawRect(Color.White, Offset(vx - vr * 0.85f, vy - vr * 0.55f), Size(vr * 1.7f, vr * 1.1f))
                    drawRect(PipeOutlineInk, Offset(vx - vr * 0.85f, vy - vr * 0.55f), Size(vr * 1.7f, vr * 1.1f), style = Stroke(sw))
                    drawRect(Color.White, Offset(vx - vr * 0.38f, vy - vr * 1.35f), Size(vr * 0.76f, vr * 0.85f))
                    drawRect(PipeOutlineInk, Offset(vx - vr * 0.38f, vy - vr * 1.35f), Size(vr * 0.76f, vr * 0.85f), style = Stroke(sw))
                    // Sensing bulb block
                    val bx = w * 0.162f
                    drawRect(Color.White, Offset(bx - vr * 0.55f, vy - vr * 0.75f), Size(vr * 1.1f, vr * 0.55f))
                    drawRect(PipeOutlineInk, Offset(bx - vr * 0.55f, vy - vr * 0.75f), Size(vr * 1.1f, vr * 0.55f), style = Stroke(sw))
                }

                // Comparison view historical wrong-pipe traces
                if (isComparisonView && comparisonWrongPipes.isNotEmpty()) {
                    comparisonWrongPipes.takeLast(5).forEach { attempt ->
                        val a = blueprint.slotById(attempt.fromSlotId) ?: return@forEach
                        val b = blueprint.slotById(attempt.toSlotId) ?: return@forEach
                        drawLine(
                            color = StatusError.copy(alpha = 0.50f),
                            start = Offset(a.center.x * w, a.center.y * h),
                            end = Offset(b.center.x * w, b.center.y * h),
                            strokeWidth = (strokeBase * 0.45f).coerceAtLeast(1.8f),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
                        )
                    }
                }

                // Active brief wrong-pipe error flash
                if (lastWrongPipe != null && wrongPipeAlpha.value > 0.02f) {
                    val a = blueprint.slotById(lastWrongPipe.fromSlotId)
                    val b = blueprint.slotById(lastWrongPipe.toSlotId)
                    if (a != null && b != null) {
                        drawLine(
                            color = StatusError.copy(alpha = wrongPipeAlpha.value),
                            start = Offset(a.center.x * w, a.center.y * h),
                            end = Offset(b.center.x * w, b.center.y * h),
                            strokeWidth = strokeBase * 1.0f,
                            cap = StrokeCap.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f))
                        )
                    }
                }
            }

            // Static micro-labels for valves & Water In/Out (matching attached template)
            if (showAuxiliaryFittings && !isComparisonView) {
                val microSize = if (isCompactSheet) 5.5.sp else 8.sp
                if (connectedPipeIds.contains("pipe_sg_txv")) {
                    Text(
                        text = "Diaphragm Packless Valve",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = microSize, letterSpacing = 0.sp),
                        color = PipeOutlineInk.copy(alpha = 0.8f),
                        modifier = Modifier.offset {
                            IntOffset((sheetWPx * 0.460f).roundToInt(), (sheetHPx * 0.088f).roundToInt())
                        }
                    )
                }
                if (blueprint.config.coaxialRole == CoaxialRole.EVAPORATOR && connectedPipeIds.contains("pipe_txv_evp")) {
                    Text(
                        text = "Water In ▸",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = microSize, fontWeight = FontWeight.Bold),
                        color = DryAllGreenLabel,
                        modifier = Modifier.offset {
                            IntOffset((sheetWPx * 0.024f).roundToInt(), (sheetHPx * 0.215f).roundToInt())
                        }
                    )
                    Text(
                        text = "▴ Water Out",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = microSize, fontWeight = FontWeight.Bold),
                        color = DryAllGreenLabel,
                        modifier = Modifier.offset {
                            IntOffset((sheetWPx * 0.228f).roundToInt(), (sheetHPx * 0.242f).roundToInt())
                        }
                    )
                }
            }

            // Official inline LEGEND box in bottom-center-right (exact location from attached Dry All template!)
            if (!isComparisonView && (!isBlankBuildMode || difficulty == Difficulty.BEGINNER || isPipingPhase || isFlowing)) {
                InlineTemplateLegend(
                    isCompact = isCompactSheet,
                    modifier = Modifier.offset {
                        IntOffset((sheetWPx * 0.548f).roundToInt(), (sheetHPx * 0.662f).roundToInt())
                    }
                )
            }

            // Layer 2: Interactive component slots
            blueprint.slots.forEach { slot ->
                val installed = placedSlots[slot.id]
                val slotW = sheetW * slot.widthFrac
                val slotH = sheetH * slot.heightFrac
                val leftPx = (slot.center.x * sheetWPx - with(density) { slotW.toPx() } / 2f).roundToInt()
                val topPx = (slot.center.y * sheetHPx - with(density) { slotH.toPx() } / 2f).roundToInt()

                SchematicSlotNode(
                    slot = slot,
                    installed = installed,
                    difficulty = difficulty,
                    isHovered = hoveredSlotId == slot.id,
                    isHinted = hintSlotId == slot.id,
                    isJustCorrect = lastCorrectSlotId == slot.id,
                    isJustWrong = lastWrongSlotId == slot.id,
                    wrongShakeTick = wrongShakeTick,
                    isPipeSource = pipeSourceSlotId == slot.id,
                    isFlowing = isFlowing,
                    pipeAccentColor = selectedPipeType.color(palette),
                    fanAngle = if (isFlowing) fanAngle else 12f,
                    pulse = pulse,
                    isCompact = isCompactSheet,
                    isComparisonView = isComparisonView,
                    hadComparisonError = comparisonErrorSlotIds.contains(slot.id),
                    modifier = Modifier
                        .offset { IntOffset(leftPx, topPx) }
                        .size(slotW, slotH)
                        .onGloballyPositioned { coords ->
                            if (dragDropController != null && coords.isAttached) {
                                dragDropController.registerSlot(slot.id, coords.boundsInWindow())
                            }
                        },
                    onClick = { onSlotTapped(slot.id) }
                )
            }
        }

        // Layer 3: Floating compact zoom controls (48dp touch targets)
        if (showZoomControls) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = 2.dp
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            val next = (scale - 0.35f).coerceIn(1f, 2.6f)
                            scale = next
                            if (next <= 1.01f) pan = Offset.Zero
                        },
                        modifier = Modifier.testTag("canvas_zoom_out")
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Zoom out", modifier = Modifier.size(18.dp))
                    }
                    if (scale > 1.05f) {
                        IconButton(
                            onClick = {
                                scale = 1f
                                pan = Offset.Zero
                            },
                            modifier = Modifier.testTag("canvas_zoom_reset")
                        ) {
                            Icon(
                                Icons.Rounded.CenterFocusStrong,
                                contentDescription = stringResource(R.string.hud_reset_view_desc),
                                modifier = Modifier.size(18.dp),
                                tint = DryAllGreen
                            )
                        }
                    }
                    IconButton(
                        onClick = { scale = (scale + 0.35f).coerceIn(1f, 2.6f) },
                        modifier = Modifier.testTag("canvas_zoom_in")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Zoom in", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun InlineTemplateLegend(
    isCompact: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = LocalDryAllColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(if (isCompact) 6.dp else 10.dp))
            .background(Color.White.copy(alpha = 0.92f))
            .padding(horizontal = if (isCompact) 4.dp else 8.dp, vertical = if (isCompact) 3.dp else 5.dp),
        verticalArrangement = Arrangement.spacedBy(if (isCompact) 1.5.dp else 3.dp)
    ) {
        Text(
            text = "LEGEND",
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = if (isCompact) 6.sp else 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp
            ),
            color = PipeOutlineInk
        )
        PipeLineType.entries.forEach { type ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (isCompact) 3.dp else 6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(
                            width = if (isCompact) 12.dp else 22.dp,
                            height = if (isCompact) 6.dp else 10.dp
                        )
                        .background(type.color(palette))
                        .border(width = 1.dp, color = DryAllGreenLabel)
                )
                Text(
                    text = type.displayName,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = if (isCompact) 5.2.sp else 8.2.sp,
                        lineHeight = if (isCompact) 6.sp else 9.5.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.2.sp
                    ),
                    color = PipeOutlineInk,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun SchematicSlotNode(
    slot: CircuitSlot,
    installed: ComponentType?,
    difficulty: Difficulty,
    isHovered: Boolean,
    isHinted: Boolean,
    isJustCorrect: Boolean,
    isJustWrong: Boolean,
    wrongShakeTick: Int,
    isPipeSource: Boolean,
    isFlowing: Boolean,
    pipeAccentColor: Color,
    fanAngle: Float,
    pulse: Float,
    isCompact: Boolean,
    isComparisonView: Boolean,
    hadComparisonError: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val palette = LocalDryAllColors.current

    val snapScale = remember(slot.id) { Animatable(1f) }
    LaunchedEffect(installed) {
        if (installed != null && !slot.isCore) {
            snapScale.snapTo(1.20f)
            snapScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
        }
    }

    val shakeX = remember(slot.id) { Animatable(0f) }
    var wrongFlashActive by remember(slot.id) { mutableStateOf(false) }
    LaunchedEffect(wrongShakeTick) {
        if (isJustWrong && wrongShakeTick > 0) {
            wrongFlashActive = true
            listOf(-12f, 12f, -8f, 8f, -4f, 0f).forEach { target ->
                shakeX.animateTo(target, tween(45))
            }
            wrongFlashActive = false
        }
    }

    val hoverScale by animateFloatAsState(
        targetValue = when {
            isHovered && installed == null -> 1.08f
            isPipeSource -> 1.07f
            else -> 1f
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "slot_hover_scale"
    )

    val borderColor by animateColorAsState(
        targetValue = when {
            wrongFlashActive -> StatusError
            isHovered && installed == null -> DryAllGreen
            isPipeSource -> if (pipeAccentColor == palette.oilReturn) DryAllForest else pipeAccentColor
            isHinted -> DryAllGreen.copy(alpha = 0.55f + 0.45f * pulse)
            isJustCorrect && installed != null -> StatusCorrect
            isComparisonView && installed == null -> StatusError
            isComparisonView && hadComparisonError -> StatusWarning
            isComparisonView && installed != null -> StatusCorrect
            installed != null && slot.isCore -> Color.Transparent
            installed != null -> DryAllGreen.copy(alpha = 0.35f)
            else -> DryAllGreen.copy(alpha = 0.62f)
        },
        animationSpec = tween(180),
        label = "slot_border"
    )

    val containerColor = when {
        wrongFlashActive -> palette.errorBg
        isHovered && installed == null -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f)
        isPipeSource -> pipeAccentColor.copy(alpha = 0.22f)
        isHinted -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.78f)
        installed != null -> Color.White.copy(alpha = if (slot.isCore) 0.96f else 0.98f)
        isComparisonView -> palette.errorBg.copy(alpha = 0.60f)
        else -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.32f)
    }

    val corner = if (isCompact) 6.dp else 9.dp

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = snapScale.value * hoverScale
                scaleY = snapScale.value * hoverScale
                translationX = shakeX.value
            }
            .clip(RoundedCornerShape(corner))
            .background(containerColor)
            .clickable(enabled = !isComparisonView, onClick = onClick)
            .testTag("schematic_${slot.id}")
    ) {
        if (borderColor != Color.Transparent) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokePx = when {
                    isHovered || isPipeSource || isHinted || wrongFlashActive -> 2.4.dp.toPx()
                    installed != null -> 1.3.dp.toPx()
                    else -> 1.5.dp.toPx()
                }
                val r = corner.toPx()
                drawRoundRect(
                    color = borderColor,
                    topLeft = Offset(strokePx / 2f, strokePx / 2f),
                    size = Size(size.width - strokePx, size.height - strokePx),
                    cornerRadius = CornerRadius(r, r),
                    style = if (installed == null) {
                        Stroke(width = strokePx, pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 6f)))
                    } else {
                        Stroke(width = strokePx)
                    }
                )
            }
        }

        if (installed != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = if (isCompact) 1.dp else 3.dp, vertical = if (isCompact) 1.dp else 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                ComponentIllustration(
                    type = installed,
                    isActive = isFlowing,
                    fanAngleDeg = fanAngle,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )
                if (!isCompact && installed.isDryAllProduct && !isComparisonView) {
                    Image(
                        painter = painterResource(id = R.drawable.logo_dry_all_mark),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.height(7.5.dp)
                    )
                }
                Text(
                    text = if (slot.roleBadge == "EVAPORATOR") "Coaxial HX" else installed.shortName,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = if (isCompact) 5.8.sp else 8.8.sp,
                        lineHeight = if (isCompact) 6.5.sp else 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.sp
                    ),
                    color = PipeOutlineInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }

            if ((!slot.isCore || isComparisonView) && (!isCompact || isComparisonView)) {
                val badgeColor = when {
                    isComparisonView && hadComparisonError -> StatusWarning
                    else -> StatusCorrect
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(2.dp)
                        .size(if (isCompact) 9.dp else 13.dp)
                        .clip(CircleShape)
                        .background(badgeColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isComparisonView && hadComparisonError) Icons.Rounded.PriorityHigh else Icons.Rounded.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(if (isCompact) 6.dp else 9.dp)
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 2.dp, vertical = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = slot.expertCode,
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (isCompact) 5.8.sp else 7.8.sp,
                    color = if (isHovered || isHinted) DryAllGreen else DryAllForest.copy(alpha = 0.65f)
                )
                if (difficulty == Difficulty.BEGINNER && !isComparisonView) {
                    Text(
                        text = slot.beginnerLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = if (isCompact) 5.8.sp else 8.4.sp,
                            lineHeight = if (isCompact) 6.6.sp else 9.6.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.sp
                        ),
                        color = if (isHovered || isHinted) DryAllGreen else DryAllForest,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                } else if (isComparisonView) {
                    Text(
                        text = "MISSING",
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (isCompact) 5.2.sp else 7.5.sp,
                        color = StatusError
                    )
                } else {
                    Text(
                        text = stringResource(R.string.slot_empty_label),
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = if (isCompact) 4.8.sp else 6.8.sp,
                        color = DryAllForest.copy(alpha = 0.55f),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Draws a crisp dark-outlined solid colored pipe matching the official Dry All template
 * (e.g. red HP Gas, magenta HP Liquid, sky-blue LP Liquid, indigo LP Gas, yellow Oil),
 * accompanied by Dry All emerald-green directional flow arrows.
 */
private fun DrawScope.drawTemplateOutlinedPipe(
    points: List<Offset>,
    fillColor: Color,
    outlineColor: Color,
    arrowColor: Color,
    strokeWidth: Float,
    arrowSize: Float,
    animatePhase: Float?,
    vibrantFlow: Boolean
) {
    val path = Path().apply {
        moveTo(points.first().x, points.first().y)
        for (i in 1 until points.size) lineTo(points[i].x, points[i].y)
    }

    if (vibrantFlow) {
        drawPath(
            path = path,
            color = fillColor.copy(alpha = 0.20f),
            style = Stroke(width = strokeWidth * 2.0f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }

    // Crisp dark pipe border matching the official template diagram
    drawPath(
        path = path,
        color = outlineColor,
        style = Stroke(width = strokeWidth + (strokeWidth * 0.34f).coerceAtLeast(1.8f), cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    // Solid refrigerant/oil fill
    drawPath(
        path = path,
        color = fillColor,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    // Subtle inner specular highlight
    drawPath(
        path = path,
        color = Color.White.copy(alpha = if (vibrantFlow) 0.38f else 0.20f),
        style = Stroke(width = (strokeWidth * 0.22f).coerceAtLeast(0.8f), cap = StrokeCap.Round, join = StrokeJoin.Round)
    )

    val segLengths = FloatArray(points.size - 1) { i ->
        hypot(points[i + 1].x - points[i].x, points[i + 1].y - points[i].y)
    }
    val totalLen = segLengths.sum()
    if (totalLen < 6f) return

    fun sampleAt(dist: Float): Pair<Offset, Float> {
        var remaining = dist.coerceIn(0f, totalLen)
        for (i in segLengths.indices) {
            val len = segLengths[i]
            if (remaining <= len || i == segLengths.lastIndex) {
                val t = if (len > 0.001f) remaining / len else 0f
                val a = points[i]
                val b = points[i + 1]
                val pos = Offset(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t)
                val angle = atan2(b.y - a.y, b.x - a.x)
                return pos to angle
            }
            remaining -= len
        }
        return points.last() to 0f
    }

    val count = if (totalLen > arrowSize * 12f) 2 else 1
    if (animatePhase != null) {
        for (k in 0 until count) {
            val frac = (animatePhase + k.toFloat() / count) % 1f
            val dist = totalLen * (0.14f + 0.72f * frac)
            val (pos, angle) = sampleAt(dist)
            drawGreenFlowArrow(pos, angle, arrowSize * if (vibrantFlow) 1.05f else 0.88f, arrowColor, outlineColor)
        }
    } else {
        val (pos, angle) = sampleAt(totalLen * 0.50f)
        drawGreenFlowArrow(pos, angle, arrowSize * 0.90f, arrowColor, outlineColor)
    }
}

private fun DrawScope.drawGhostPipe(
    points: List<Offset>,
    color: Color,
    strokeWidth: Float,
    arrowSize: Float
) {
    val path = Path().apply {
        moveTo(points.first().x, points.first().y)
        for (i in 1 until points.size) lineTo(points[i].x, points[i].y)
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(
            width = strokeWidth,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 7f))
        )
    )
    if (points.size >= 2) {
        val midIdx = (points.size - 1) / 2
        val a = points[midIdx]
        val b = points[midIdx + 1]
        val mid = Offset((a.x + b.x) / 2f, (a.y + b.y) / 2f)
        val angle = atan2(b.y - a.y, b.x - a.x)
        drawGreenFlowArrow(mid, angle, arrowSize * 0.78f, color, Color.Transparent)
    }
}

private fun DrawScope.drawGreenFlowArrow(
    center: Offset,
    angleRad: Float,
    sizePx: Float,
    color: Color,
    outline: Color
) {
    val cosA = cos(angleRad)
    val sinA = sin(angleRad)
    val tip = Offset(center.x + cosA * sizePx * 0.58f, center.y + sinA * sizePx * 0.58f)
    val back = Offset(center.x - cosA * sizePx * 0.44f, center.y - sinA * sizePx * 0.44f)
    val wingX = -sinA * sizePx * 0.50f
    val wingY = cosA * sizePx * 0.50f

    val arrowPath = Path().apply {
        moveTo(tip.x, tip.y)
        lineTo(back.x + wingX, back.y + wingY)
        lineTo(center.x - cosA * sizePx * 0.14f, center.y - sinA * sizePx * 0.14f)
        lineTo(back.x - wingX, back.y - wingY)
        close()
    }
    if (outline != Color.Transparent) {
        drawCircle(
            color = Color.White.copy(alpha = 0.90f),
            radius = sizePx * 0.62f,
            center = center
        )
    }
    drawPath(arrowPath, color = color)
}
