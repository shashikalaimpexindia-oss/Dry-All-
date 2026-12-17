package com.example.ui.components

import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.model.ComponentType
import com.example.ui.theme.DryAllGreen
import com.example.ui.theme.StatusError
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

data class SnapBackAnimation(
    val id: Long,
    val component: ComponentType,
    val fromWindowPos: Offset,
    val toWindowPos: Offset,
    val isRejection: Boolean,
    val labelOverride: String? = null
)

@Stable
class DragDropController {
    var rootWindowOffset: Offset = Offset.Zero
    private val slotBounds = mutableMapOf<String, Rect>()

    var draggingComponent by mutableStateOf<ComponentType?>(null)
        private set
    var draggingLabelOverride by mutableStateOf<String?>(null)
        private set
    var dragOriginWindow by mutableStateOf(Offset.Zero)
        private set
    var dragCurrentWindow by mutableStateOf(Offset.Zero)
        private set
    var hoveredSlotId by mutableStateOf<String?>(null)
        private set
    var snapBack by mutableStateOf<SnapBackAnimation?>(null)
        private set

    private var snapCounter = 0L

    fun registerSlot(slotId: String, boundsInWindow: Rect) {
        slotBounds[slotId] = boundsInWindow
    }

    fun clearSlots() {
        slotBounds.clear()
    }

    fun startDrag(component: ComponentType, startWindowPos: Offset, labelOverride: String? = null) {
        snapBack = null
        draggingComponent = component
        draggingLabelOverride = labelOverride
        dragOriginWindow = startWindowPos
        dragCurrentWindow = startWindowPos
        hoveredSlotId = findHoveredSlot(startWindowPos, tolerancePx = 38f)
    }

    fun updateDrag(currentWindowPos: Offset, tolerancePx: Float) {
        if (draggingComponent == null) return
        dragCurrentWindow = currentWindowPos
        hoveredSlotId = findHoveredSlot(currentWindowPos, tolerancePx)
    }

    fun endDrag(onAttemptDrop: (ComponentType, String) -> Boolean) {
        val comp = draggingComponent ?: return
        val label = draggingLabelOverride
        val dropPos = dragCurrentWindow
        val origin = dragOriginWindow
        val targetSlot = hoveredSlotId

        draggingComponent = null
        draggingLabelOverride = null
        hoveredSlotId = null

        if (targetSlot != null) {
            val accepted = onAttemptDrop(comp, targetSlot)
            if (!accepted) {
                triggerSnapBack(comp, dropPos, origin, isRejection = true, labelOverride = label)
            }
        } else {
            triggerSnapBack(comp, dropPos, origin, isRejection = false, labelOverride = label)
        }
    }

    fun cancelDrag() {
        val comp = draggingComponent ?: return
        val label = draggingLabelOverride
        val dropPos = dragCurrentWindow
        val origin = dragOriginWindow
        draggingComponent = null
        draggingLabelOverride = null
        hoveredSlotId = null
        triggerSnapBack(comp, dropPos, origin, isRejection = false, labelOverride = label)
    }

    private fun triggerSnapBack(
        comp: ComponentType,
        from: Offset,
        to: Offset,
        isRejection: Boolean,
        labelOverride: String? = null
    ) {
        snapCounter += 1L
        snapBack = SnapBackAnimation(snapCounter, comp, from, to, isRejection, labelOverride)
    }

    fun clearSnapBack(id: Long) {
        if (snapBack?.id == id) snapBack = null
    }

    private fun findHoveredSlot(point: Offset, tolerancePx: Float): String? {
        var bestId: String? = null
        var bestDist = Float.MAX_VALUE
        for ((id, rect) in slotBounds) {
            val expanded = rect.inflate(tolerancePx)
            if (expanded.contains(point)) {
                val dist = hypot(point.x - rect.center.x, point.y - rect.center.y)
                if (dist < bestDist) {
                    bestDist = dist
                    bestId = id
                }
            }
        }
        return bestId
    }
}

@Composable
fun rememberDragDropController(): DragDropController = remember { DragDropController() }

/**
 * Allows a component bank card to coexist smoothly with a parent scrollable [LazyRow] or
 * [LazyColumn]: dragging perpendicular to the tray scroll axis (upward from a bottom tray,
 * leftward from a right sidebar) OR pressing briefly (180ms) lifts the card into drag-and-drop.
 * Quick taps invoke [onTap] for one-handed tap-to-select + tap-slot placement.
 */
@Composable
fun Modifier.draggableFromTray(
    component: ComponentType,
    isHorizontalTray: Boolean,
    enabled: Boolean,
    coordinatesProvider: () -> LayoutCoordinates?,
    controller: DragDropController,
    onTap: () -> Unit,
    onAttemptDrop: (ComponentType, String) -> Boolean,
    labelOverride: String? = null
): Modifier {
    val haptic = LocalHapticFeedback.current
    val tolerancePx = with(LocalDensity.current) { 26.dp.toPx() }
    if (!enabled) return this

    return this.pointerInput(component, isHorizontalTray, enabled) {
        val touchSlop = viewConfiguration.touchSlop
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            var dragStarted = false
            var totalDrag = Offset.Zero
            var cancelledByScroll = false
            var latestLocalPos = down.position

            fun toWindow(local: Offset): Offset {
                val coords = coordinatesProvider()
                return if (coords != null && coords.isAttached) {
                    coords.positionInWindow() + local
                } else {
                    local
                }
            }

            fun beginDrag() {
                if (dragStarted || cancelledByScroll) return
                dragStarted = true
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                controller.startDrag(component, toWindow(latestLocalPos), labelOverride = labelOverride)
            }

            val holdThresholdMs = 190L
            val downTimeMs = SystemClock.uptimeMillis()
            val pointerId = down.id
            var releasedNormally = false

            try {
                while (true) {
                    val event = if (!dragStarted && !cancelledByScroll) {
                        val remaining = (holdThresholdMs - (SystemClock.uptimeMillis() - downTimeMs)).coerceAtLeast(1L)
                        withTimeoutOrNull(remaining) { awaitPointerEvent() }
                    } else {
                        awaitPointerEvent()
                    }

                    if (event == null) {
                        if (!dragStarted && !cancelledByScroll && totalDrag.getDistance() < touchSlop) {
                            beginDrag()
                        }
                        continue
                    }

                    val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                    if (!change.pressed) {
                        releasedNormally = true
                        break
                    }
                    val delta = change.positionChange()
                    latestLocalPos = change.position
                    totalDrag += delta

                    if (!dragStarted && !cancelledByScroll) {
                        val dist = totalDrag.getDistance()
                        if (dist >= touchSlop) {
                            val wantsDrag = if (isHorizontalTray) {
                                totalDrag.y < -touchSlop * 0.45f && abs(totalDrag.y) >= abs(totalDrag.x) * 0.65f
                            } else {
                                totalDrag.x < -touchSlop * 0.45f && abs(totalDrag.x) >= abs(totalDrag.y) * 0.65f
                            }
                            if (wantsDrag) {
                                change.consume()
                                beginDrag()
                            } else {
                                // Yield gesture cleanly to parent LazyRow / LazyColumn scroll
                                cancelledByScroll = true
                            }
                        }
                    } else if (dragStarted) {
                        change.consume()
                        controller.updateDrag(toWindow(latestLocalPos), tolerancePx)
                    }
                }

                if (dragStarted) {
                    if (releasedNormally) {
                        controller.endDrag(onAttemptDrop)
                    } else {
                        controller.cancelDrag()
                    }
                } else if (releasedNormally && !cancelledByScroll && totalDrag.getDistance() < touchSlop) {
                    onTap()
                }
            } catch (_: Throwable) {
                if (dragStarted) controller.cancelDrag()
            }
        }
    }
}

/**
 * Full-screen overlay rendering the active lifted ghost card under the user's finger
 * as well as the smooth spring/tween return-to-origin animation when dropped off-target
 * or on an incorrect slot.
 */
@Composable
fun DragGhostOverlay(
    controller: DragDropController,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val ghostSizeDp = 98.dp
    val halfPx = with(density) { (ghostSizeDp / 2).toPx() }
    val liftOffsetPx = with(density) { 28.dp.toPx() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .zIndex(50f)
    ) {
        val activeComp = controller.draggingComponent
        if (activeComp != null) {
            val local = controller.dragCurrentWindow - controller.rootWindowOffset
            GhostComponentCard(
                component = activeComp,
                isError = false,
                isHoveringTarget = controller.hoveredSlotId != null,
                labelOverride = controller.draggingLabelOverride,
                modifier = Modifier
                    .offset {
                        IntOffset(
                            (local.x - halfPx).roundToInt(),
                            (local.y - halfPx - liftOffsetPx).roundToInt()
                        )
                    }
                    .size(ghostSizeDp)
                    .graphicsLayer {
                        val s = if (controller.hoveredSlotId != null) 1.08f else 1.04f
                        scaleX = s
                        scaleY = s
                        shadowElevation = 18f
                    }
            )
        }

        val snap = controller.snapBack
        if (snap != null) {
            val progress = remember(snap.id) { Animatable(0f) }
            LaunchedEffect(snap.id) {
                progress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = if (snap.isRejection) 280 else 200, easing = FastOutSlowInEasing)
                )
                controller.clearSnapBack(snap.id)
            }
            val t = progress.value
            val start = snap.fromWindowPos - controller.rootWindowOffset
            val end = snap.toWindowPos - controller.rootWindowOffset
            val curX = start.x + (end.x - start.x) * t
            val curY = start.y + (end.y - start.y) * t
            GhostComponentCard(
                component = snap.component,
                isError = snap.isRejection && t < 0.7f,
                isHoveringTarget = false,
                labelOverride = snap.labelOverride,
                modifier = Modifier
                    .offset {
                        IntOffset(
                            (curX - halfPx).roundToInt(),
                            (curY - halfPx).roundToInt()
                        )
                    }
                    .size(ghostSizeDp)
                    .graphicsLayer {
                        val s = 1f - 0.16f * t
                        scaleX = s
                        scaleY = s
                        alpha = 1f - 0.55f * t
                    }
            )
        }
    }
}

@Composable
private fun GhostComponentCard(
    component: ComponentType,
    isError: Boolean,
    isHoveringTarget: Boolean,
    modifier: Modifier = Modifier,
    labelOverride: String? = null
) {
    val borderColor = when {
        isError -> StatusError
        isHoveringTarget -> DryAllGreen
        else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.75f)
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        border = BorderStroke(if (isHoveringTarget || isError) 2.5.dp else 1.5.dp, borderColor),
        shadowElevation = 10.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            ComponentIllustration(
                type = component,
                modifier = Modifier.size(54.dp)
            )
            Text(
                text = labelOverride ?: component.shortName,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}
