package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.model.ComponentType
import com.example.ui.theme.DryAllGreen
import com.example.ui.theme.DryAllGreenLabel
import com.example.ui.theme.DryAllLogoCyan
import com.example.ui.theme.MetalBlackDark
import com.example.ui.theme.MetalBlackLight
import com.example.ui.theme.MetalBlackMid
import com.example.ui.theme.MetalCopperDark
import com.example.ui.theme.MetalCopperLight
import com.example.ui.theme.MetalCopperMid
import com.example.ui.theme.MetalSteelDark
import com.example.ui.theme.MetalSteelLight
import com.example.ui.theme.MetalSteelMid
import com.example.ui.theme.PipeHighPressureGas
import com.example.ui.theme.PipeHighPressureLiquid
import com.example.ui.theme.PipeLowPressureLiquid
import com.example.ui.theme.PipeOil
import com.example.ui.theme.PipeOutlineInk

/**
 * Renders the authentic official Dry All® product visuals extracted from the supplied
 * Dry All refrigeration cycle template diagram, paired with crisp template-matched vector
 * drawings for the Coaxial Heat Exchanger, Condenser serpentine coil, Thermostatic Expansion
 * Valve, Vibration Absorber, and optional standalone Evaporator.
 */
@Composable
fun ComponentIllustration(
    type: ComponentType,
    modifier: Modifier = Modifier,
    isActive: Boolean = false,
    fanAngleDeg: Float = 0f
) {
    val drawableRes = when (type) {
        ComponentType.COMPRESSOR -> R.drawable.prod_compressor
        ComponentType.SUCTION_LINE_FILTER_DRIER -> R.drawable.prod_suction_drier
        ComponentType.SUCTION_ACCUMULATOR -> R.drawable.prod_suction_accumulator
        ComponentType.OIL_SEPARATOR -> R.drawable.prod_oil_separator
        ComponentType.OIL_RESERVOIR -> R.drawable.prod_oil_reservoir
        ComponentType.REFRIGERANT_RECEIVER -> R.drawable.prod_receiver
        ComponentType.LIQUID_LINE_FILTER_DRIER -> R.drawable.prod_liquid_drier
        ComponentType.SIGHT_GLASS -> R.drawable.prod_sight_glass
        ComponentType.COAXIAL_HEAT_EXCHANGER,
        ComponentType.CONDENSER,
        ComponentType.EXPANSION_VALVE,
        ComponentType.EVAPORATOR,
        ComponentType.VIBRATION_ABSORBER -> null
    }

    if (drawableRes != null) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = type.displayName,
            contentScale = ContentScale.Fit,
            modifier = modifier
        )
    } else {
        Canvas(modifier = modifier) {
            when (type) {
                ComponentType.COAXIAL_HEAT_EXCHANGER -> drawDryAllCoaxialHx()
                ComponentType.CONDENSER -> drawTemplateCondenser(fanAngleDeg, isActive)
                ComponentType.EXPANSION_VALVE -> drawTemplateExpansionValve()
                ComponentType.EVAPORATOR -> drawStandaloneEvaporator(fanAngleDeg)
                ComponentType.VIBRATION_ABSORBER -> drawDryAllVibrationAbsorber()
                else -> Unit
            }
        }
    }
}

private fun verticalBrush(x: Float, width: Float, light: Color, mid: Color, dark: Color): Brush =
    Brush.horizontalGradient(
        0.0f to dark,
        0.24f to mid,
        0.42f to light,
        0.68f to mid,
        1.0f to dark,
        startX = x,
        endX = x + width
    )

/**
 * Exact replica of the Condenser coil in the attached Dry All template:
 * 6 horizontal serpentine passes — top 3 red (HIGH PRESSURE GAS) transitioning midway
 * to bottom 3 magenta (HIGH PRESSURE LIQUID) — over a circular condenser fan silhouette.
 */
private fun DrawScope.drawTemplateCondenser(fanAngleDeg: Float, isActive: Boolean) {
    val w = size.width
    val h = size.height
    val padX = w * 0.06f
    val padY = h * 0.10f
    val cw = w - padX * 2f
    val ch = h - padY * 2f

    // Circular condenser fan outline behind the serpentine coil
    val center = Offset(w / 2f, h / 2f)
    val fanR = minOf(cw * 0.34f, ch * 0.46f)
    drawCircle(
        color = if (isActive) DryAllGreen.copy(alpha = 0.07f) else Color.White,
        radius = fanR,
        center = center
    )
    drawCircle(
        color = PipeOutlineInk.copy(alpha = 0.72f),
        radius = fanR,
        center = center,
        style = Stroke(width = (minOf(w, h) * 0.018f).coerceAtLeast(1f))
    )
    if (isActive) {
        rotate(degrees = fanAngleDeg, pivot = center) {
            for (b in 0..3) {
                rotate(b * 90f, center) {
                    drawLine(
                        color = MetalSteelDark.copy(alpha = 0.25f),
                        start = center,
                        end = Offset(center.x, center.y - fanR * 0.85f),
                        strokeWidth = fanR * 0.20f,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }

    val passes = 6
    val stepY = ch / (passes - 1)
    val leftX = padX + stepY * 0.55f
    val rightX = w - padX - stepY * 0.55f
    val tubeW = (stepY * 0.42f).coerceIn(3f, 12f)
    val borderW = tubeW + (minOf(w, h) * 0.022f).coerceAtLeast(1.8f)

    fun buildHalfPath(topHalf: Boolean): Path = Path().apply {
        if (topHalf) {
            // Starts top-left (inlet from oil separator), goes R, L, R to middle of pass 2 (0-indexed)
            val y0 = padY
            val y1 = padY + stepY
            val y2 = padY + stepY * 2f
            moveTo(padX * 0.2f, y0)
            lineTo(rightX, y0)
            arcTo(
                rect = androidx.compose.ui.geometry.Rect(rightX - stepY / 2f, y0, rightX + stepY / 2f, y1),
                startAngleDegrees = -90f,
                sweepAngleDegrees = 180f,
                forceMoveTo = false
            )
            lineTo(leftX, y1)
            arcTo(
                rect = androidx.compose.ui.geometry.Rect(leftX - stepY / 2f, y1, leftX + stepY / 2f, y2),
                startAngleDegrees = -90f,
                sweepAngleDegrees = -180f,
                forceMoveTo = false
            )
            lineTo(w * 0.52f, y2)
        } else {
            // Continues from middle of pass 2 -> R, L, R, exits bottom-right (to receiver)
            val y2 = padY + stepY * 2f
            val y3 = padY + stepY * 3f
            val y4 = padY + stepY * 4f
            val y5 = padY + stepY * 5f
            moveTo(w * 0.50f, y2)
            lineTo(rightX, y2)
            arcTo(
                rect = androidx.compose.ui.geometry.Rect(rightX - stepY / 2f, y2, rightX + stepY / 2f, y3),
                startAngleDegrees = -90f,
                sweepAngleDegrees = 180f,
                forceMoveTo = false
            )
            lineTo(leftX, y3)
            arcTo(
                rect = androidx.compose.ui.geometry.Rect(leftX - stepY / 2f, y3, leftX + stepY / 2f, y4),
                startAngleDegrees = -90f,
                sweepAngleDegrees = -180f,
                forceMoveTo = false
            )
            lineTo(rightX, y4)
            arcTo(
                rect = androidx.compose.ui.geometry.Rect(rightX - stepY / 2f, y4, rightX + stepY / 2f, y5),
                startAngleDegrees = -90f,
                sweepAngleDegrees = 180f,
                forceMoveTo = false
            )
            lineTo(leftX, y5)
            // Return bottom header sweeping straight to right exit
            lineTo(w - padX * 0.2f, y5)
        }
    }

    val topPath = buildHalfPath(true)
    val bottomPath = buildHalfPath(false)
    val outlineStroke = Stroke(width = borderW, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val fillStroke = Stroke(width = tubeW, cap = StrokeCap.Round, join = StrokeJoin.Round)

    drawPath(topPath, PipeOutlineInk, style = outlineStroke)
    drawPath(bottomPath, PipeOutlineInk, style = outlineStroke)
    drawPath(topPath, PipeHighPressureGas, style = fillStroke)
    drawPath(bottomPath, PipeHighPressureLiquid, style = fillStroke)
}

/**
 * Crisp inline Thermostatic Expansion Valve matching the attached Dry All template
 * (sky-blue LP liquid outlet left, magenta HP liquid inlet right, powerhead dome top).
 */
private fun DrawScope.drawTemplateExpansionValve() {
    val w = size.width
    val h = size.height
    val u = minOf(w, h) * 0.88f
    val ox = (w - u) / 2f
    val oy = (h - u) / 2f
    val stroke = (u * 0.032f).coerceAtLeast(1.2f)

    // Left sky-blue low-pressure outlet stub
    drawRect(
        color = PipeLowPressureLiquid,
        topLeft = Offset(ox + u * 0.04f, oy + u * 0.44f),
        size = Size(u * 0.36f, u * 0.14f)
    )
    drawRect(
        color = PipeOutlineInk,
        topLeft = Offset(ox + u * 0.04f, oy + u * 0.44f),
        size = Size(u * 0.36f, u * 0.14f),
        style = Stroke(stroke)
    )

    // Right magenta high-pressure inlet stub
    drawRect(
        color = PipeHighPressureLiquid,
        topLeft = Offset(ox + u * 0.60f, oy + u * 0.44f),
        size = Size(u * 0.36f, u * 0.14f)
    )
    drawRect(
        color = PipeOutlineInk,
        topLeft = Offset(ox + u * 0.60f, oy + u * 0.44f),
        size = Size(u * 0.36f, u * 0.14f),
        style = Stroke(stroke)
    )

    // Center valve body T-block
    val body = Path().apply {
        moveTo(ox + u * 0.32f, oy + u * 0.34f)
        lineTo(ox + u * 0.68f, oy + u * 0.34f)
        lineTo(ox + u * 0.60f, oy + u * 0.64f)
        lineTo(ox + u * 0.40f, oy + u * 0.64f)
        close()
    }
    drawPath(body, Color.White)
    drawPath(body, PipeOutlineInk, style = Stroke(stroke, join = StrokeJoin.Round))

    // Lower adjusting stem
    drawRect(
        color = PipeHighPressureLiquid.copy(alpha = 0.88f),
        topLeft = Offset(ox + u * 0.43f, oy + u * 0.64f),
        size = Size(u * 0.14f, u * 0.22f)
    )
    drawRect(
        color = PipeOutlineInk,
        topLeft = Offset(ox + u * 0.43f, oy + u * 0.64f),
        size = Size(u * 0.14f, u * 0.22f),
        style = Stroke(stroke)
    )

    // Upper stainless diaphragm powerhead dome
    drawOval(
        brush = verticalBrush(ox + u * 0.28f, u * 0.44f, MetalSteelLight, MetalSteelMid, MetalSteelDark),
        topLeft = Offset(ox + u * 0.28f, oy + u * 0.20f),
        size = Size(u * 0.44f, u * 0.16f)
    )
    drawOval(
        color = PipeOutlineInk,
        topLeft = Offset(ox + u * 0.28f, oy + u * 0.20f),
        size = Size(u * 0.44f, u * 0.16f),
        style = Stroke(stroke)
    )

    // Coiled capillary lead arching from top left of dome
    val cap = Path().apply {
        moveTo(ox + u * 0.50f, oy + u * 0.20f)
        cubicTo(ox + u * 0.50f, oy + u * 0.04f, ox + u * 0.14f, oy + u * 0.04f, ox + u * 0.14f, oy + u * 0.26f)
    }
    drawPath(cap, PipeOutlineInk, style = Stroke(stroke * 0.9f, cap = StrokeCap.Round))
    // Sensing bulb dot
    drawRoundRect(
        color = MetalCopperMid,
        topLeft = Offset(ox + u * 0.10f, oy + u * 0.25f),
        size = Size(u * 0.08f, u * 0.13f),
        cornerRadius = CornerRadius(u * 0.04f)
    )
}

/**
 * Dry All braided stainless-steel Vibration Absorber with copper sweat stubs and
 * authentic glossy-black & Dry All green ferrules.
 */
private fun DrawScope.drawDryAllVibrationAbsorber() {
    val w = size.width
    val h = size.height
    val u = minOf(w, h) * 0.92f
    val ox = (w - u) / 2f
    val oy = (h - u) / 2f
    val cx = ox + u * 0.50f

    // Top & bottom copper ODS stubs
    val stubW = u * 0.18f
    drawRect(
        verticalBrush(cx - stubW / 2f, stubW, MetalCopperLight, MetalCopperMid, MetalCopperDark),
        Offset(cx - stubW / 2f, oy + u * 0.02f),
        Size(stubW, u * 0.20f)
    )
    drawRect(
        verticalBrush(cx - stubW / 2f, stubW, MetalCopperLight, MetalCopperMid, MetalCopperDark),
        Offset(cx - stubW / 2f, oy + u * 0.78f),
        Size(stubW, u * 0.20f)
    )

    // Braided stainless corrugated body
    val hoseW = u * 0.30f
    val hoseTop = oy + u * 0.22f
    val hoseH = u * 0.56f
    drawRoundRect(
        brush = verticalBrush(cx - hoseW / 2f, hoseW, MetalSteelLight, MetalSteelMid, MetalSteelDark),
        topLeft = Offset(cx - hoseW / 2f, hoseTop),
        size = Size(hoseW, hoseH),
        cornerRadius = CornerRadius(u * 0.03f)
    )
    val steps = 8
    for (i in 0 until steps) {
        val y0 = hoseTop + hoseH * i / steps
        val y1 = hoseTop + hoseH * (i + 1) / steps
        drawLine(
            color = MetalBlackMid.copy(alpha = 0.48f),
            start = Offset(cx - hoseW * 0.44f, y0),
            end = Offset(cx + hoseW * 0.44f, y1),
            strokeWidth = (u * 0.018f).coerceAtLeast(1f)
        )
        drawLine(
            color = Color.White.copy(alpha = 0.6f),
            start = Offset(cx + hoseW * 0.44f, y0),
            end = Offset(cx - hoseW * 0.44f, y1),
            strokeWidth = (u * 0.016f).coerceAtLeast(1f)
        )
    }

    // Black & Dry All green welded ferrules
    val ferW = u * 0.34f
    listOf(0.18f, 0.73f).forEach { yf ->
        drawRoundRect(
            brush = verticalBrush(cx - ferW / 2f, ferW, MetalBlackLight, MetalBlackMid, MetalBlackDark),
            topLeft = Offset(cx - ferW / 2f, oy + u * yf),
            size = Size(ferW, u * 0.09f),
            cornerRadius = CornerRadius(u * 0.025f)
        )
        drawLine(
            color = DryAllGreenLabel,
            start = Offset(cx - ferW * 0.44f, oy + u * (yf + 0.045f)),
            end = Offset(cx + ferW * 0.44f, oy + u * (yf + 0.045f)),
            strokeWidth = (u * 0.018f).coerceAtLeast(1f)
        )
    }
}

/**
 * Clean white/green unit cooler Evaporator (displayed when administrator switches
 * Coaxial Heat Exchanger to Additional Subcooler mode).
 */
private fun DrawScope.drawStandaloneEvaporator(fanAngleDeg: Float) {
    val w = size.width
    val h = size.height
    val pad = minOf(w, h) * 0.08f
    val u = minOf(w, h) - pad * 2f
    val bw = (u * 1.25f).coerceAtMost(w - pad * 2f)
    val bh = u * 0.80f
    val ox = (w - bw) / 2f
    val oy = (h - bh) / 2f

    drawRoundRect(
        color = Color.White,
        topLeft = Offset(ox, oy),
        size = Size(bw, bh),
        cornerRadius = CornerRadius(u * 0.08f)
    )
    drawRoundRect(
        color = DryAllGreen,
        topLeft = Offset(ox, oy),
        size = Size(bw, bh),
        cornerRadius = CornerRadius(u * 0.08f),
        style = Stroke(width = (u * 0.03f).coerceAtLeast(1.5f))
    )
    val inset = u * 0.09f
    drawRoundRect(
        color = MetalBlackMid,
        topLeft = Offset(ox + inset, oy + inset),
        size = Size(bw - inset * 2f, bh - inset * 2f),
        cornerRadius = CornerRadius(u * 0.04f)
    )
    val fanR = bh * 0.25f
    listOf(ox + bw * 0.33f, ox + bw * 0.67f).forEach { fx ->
        val center = Offset(fx, oy + bh * 0.49f)
        rotate(degrees = -fanAngleDeg, pivot = center) {
            for (b in 0..3) {
                rotate(b * 90f, center) {
                    drawLine(
                        color = DryAllLogoCyan,
                        start = center,
                        end = Offset(center.x, center.y - fanR * 0.82f),
                        strokeWidth = fanR * 0.26f,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
        drawCircle(Color.White, fanR * 0.2f, center)
        drawCircle(MetalSteelLight, fanR, center, style = Stroke(width = (u * 0.02f).coerceAtLeast(1f)))
    }
}

/**
 * Glossy-black helical Dry All® Coaxial (tube-in-tube) Heat Exchanger modeled directly on the
 * official template photograph: 4 stacked epoxy-coated oval coils, two dark steel mounting feet,
 * angled manifold ports, small green-and-yellow Dry All label, and copper ODS refrigerant stubs.
 */
private fun DrawScope.drawDryAllCoaxialHx() {
    val w = size.width
    val h = size.height
    val u = minOf(w, h) * 0.94f
    val ox = (w - u) / 2f
    val oy = (h - u) / 2f

    // Two dark steel L-bracket mounting feet under the coil base
    val leftFoot = Path().apply {
        moveTo(ox + u * 0.20f, oy + u * 0.64f)
        lineTo(ox + u * 0.29f, oy + u * 0.64f)
        lineTo(ox + u * 0.29f, oy + u * 0.78f)
        lineTo(ox + u * 0.14f, oy + u * 0.78f)
        lineTo(ox + u * 0.17f, oy + u * 0.72f)
        lineTo(ox + u * 0.20f, oy + u * 0.72f)
        close()
    }
    drawPath(leftFoot, MetalBlackMid)
    drawPath(leftFoot, MetalSteelDark, style = Stroke(width = (u * 0.012f).coerceAtLeast(0.8f)))

    val rightFoot = Path().apply {
        moveTo(ox + u * 0.56f, oy + u * 0.66f)
        lineTo(ox + u * 0.66f, oy + u * 0.66f)
        lineTo(ox + u * 0.66f, oy + u * 0.85f)
        lineTo(ox + u * 0.75f, oy + u * 0.88f)
        lineTo(ox + u * 0.70f, oy + u * 0.93f)
        lineTo(ox + u * 0.56f, oy + u * 0.88f)
        close()
    }
    drawPath(rightFoot, MetalBlackMid)
    drawPath(rightFoot, MetalSteelDark, style = Stroke(width = (u * 0.012f).coerceAtLeast(0.8f)))

    // Lower-right outlet manifold tube + copper refrigerant ODS stub
    val manW = (u * 0.095f).coerceAtLeast(3.5f)
    val outStart = Offset(ox + u * 0.60f, oy + u * 0.53f)
    val outEnd = Offset(ox + u * 0.88f, oy + u * 0.83f)
    // Copper inner stub angled slightly down-left from outlet end
    drawLine(
        color = MetalCopperDark,
        start = Offset(ox + u * 0.82f, oy + u * 0.77f),
        end = Offset(ox + u * 0.74f, oy + u * 0.85f),
        strokeWidth = (u * 0.068f).coerceAtLeast(2.5f),
        cap = StrokeCap.Round
    )
    drawLine(
        color = MetalCopperLight,
        start = Offset(ox + u * 0.81f, oy + u * 0.76f),
        end = Offset(ox + u * 0.73f, oy + u * 0.84f),
        strokeWidth = (u * 0.026f).coerceAtLeast(1.2f),
        cap = StrokeCap.Round
    )
    drawLine(MetalBlackDark, outStart, outEnd, strokeWidth = manW + (u * 0.016f).coerceAtLeast(1f), cap = StrokeCap.Round)
    drawLine(MetalBlackMid, outStart, outEnd, strokeWidth = manW, cap = StrokeCap.Round)
    drawLine(
        color = Color.White.copy(alpha = 0.34f),
        start = Offset(outStart.x + u * 0.014f, outStart.y - u * 0.012f),
        end = Offset(outEnd.x + u * 0.012f, outEnd.y - u * 0.014f),
        strokeWidth = (manW * 0.22f).coerceAtLeast(1f),
        cap = StrokeCap.Round
    )
    drawCircle(MetalSteelMid, manW * 0.42f, outEnd)
    drawCircle(MetalBlackDark, manW * 0.24f, outEnd)

    // 4 stacked helical glossy-black oval coils drawn bottom-to-top
    val cx = ox + u * 0.46f
    val rx = u * 0.32f
    val ry = u * 0.165f
    val coilTube = (u * 0.102f).coerceAtLeast(4f)
    val baseCy = oy + u * 0.56f
    val pitchY = u * 0.098f
    val turns = 4

    for (i in 0 until turns) {
        val cy = baseCy - i * pitchY
        val ovalTopLeft = Offset(cx - rx, cy - ry)
        val ovalSize = Size(rx * 2f, ry * 2f)

        // Subtle dark outer separation edge
        drawOval(
            color = MetalBlackDark,
            topLeft = ovalTopLeft,
            size = ovalSize,
            style = Stroke(width = coilTube + (u * 0.016f).coerceAtLeast(1f))
        )
        // Main glossy black epoxy coil body
        drawOval(
            brush = Brush.verticalGradient(
                0.0f to MetalBlackLight,
                0.35f to MetalBlackMid,
                0.75f to MetalBlackDark,
                1.0f to MetalBlackMid,
                startY = cy - ry - coilTube / 2f,
                endY = cy + ry + coilTube / 2f
            ),
            topLeft = ovalTopLeft,
            size = ovalSize,
            style = Stroke(width = coilTube)
        )
        // Front specular highlight arc for crisp cylindrical sheen
        val hlInset = coilTube * 0.16f
        drawArc(
            color = Color.White.copy(alpha = 0.36f),
            startAngle = 14f,
            sweepAngle = 152f,
            useCenter = false,
            topLeft = Offset(cx - rx + hlInset, cy - ry + hlInset - coilTube * 0.08f),
            size = Size((rx - hlInset) * 2f, (ry - hlInset) * 2f),
            style = Stroke(width = (coilTube * 0.20f).coerceAtLeast(1f), cap = StrokeCap.Round)
        )
        // Back-rim subtle highlight on the topmost turn
        if (i == turns - 1) {
            drawArc(
                color = Color.White.copy(alpha = 0.42f),
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(cx - rx + hlInset, cy - ry + hlInset - coilTube * 0.05f),
                size = Size((rx - hlInset) * 2f, (ry - hlInset) * 2f),
                style = Stroke(width = (coilTube * 0.22f).coerceAtLeast(1f), cap = StrokeCap.Round)
            )
            // Inner helical copper/steel bore ring suggestion on top turn
            drawOval(
                color = MetalSteelDark.copy(alpha = 0.32f),
                topLeft = Offset(cx - rx + coilTube * 0.48f, cy - ry + coilTube * 0.48f),
                size = Size((rx - coilTube * 0.48f) * 2f, (ry - coilTube * 0.48f) * 2f),
                style = Stroke(width = (u * 0.012f).coerceAtLeast(0.8f))
            )
        }
    }

    // Small copper refrigerant outlet stub poking out upper-front-right of coil
    drawLine(
        color = MetalCopperMid,
        start = Offset(ox + u * 0.61f, oy + u * 0.45f),
        end = Offset(ox + u * 0.67f, oy + u * 0.56f),
        strokeWidth = (u * 0.055f).coerceAtLeast(2.2f),
        cap = StrokeCap.Round
    )
    drawLine(
        color = MetalCopperLight,
        start = Offset(ox + u * 0.605f, oy + u * 0.45f),
        end = Offset(ox + u * 0.66f, oy + u * 0.55f),
        strokeWidth = (u * 0.02f).coerceAtLeast(1f),
        cap = StrokeCap.Round
    )

    // Upper-left diagonal inlet water manifold spanning across front of coil
    val inStart = Offset(ox + u * 0.21f, oy + u * 0.24f)
    val inEnd = Offset(ox + u * 0.48f, oy + u * 0.58f)
    drawLine(MetalBlackDark, inStart, inEnd, strokeWidth = manW + (u * 0.018f).coerceAtLeast(1.1f), cap = StrokeCap.Round)
    drawLine(MetalBlackMid, inStart, inEnd, strokeWidth = manW, cap = StrokeCap.Round)
    drawLine(
        color = Color.White.copy(alpha = 0.40f),
        start = Offset(inStart.x + u * 0.015f, inStart.y - u * 0.012f),
        end = Offset(inEnd.x + u * 0.014f, inEnd.y - u * 0.014f),
        strokeWidth = (manW * 0.24f).coerceAtLeast(1f),
        cap = StrokeCap.Round
    )
    // Brass/copper tee collar & water inlet port cap
    drawCircle(MetalSteelMid, manW * 0.44f, inEnd)
    drawCircle(MetalBlackDark, manW * 0.25f, inEnd)

    // Authentic miniature white / Dry All green / yellow product sticker on inlet manifold
    val labelCenter = Offset(ox + u * 0.28f, oy + u * 0.33f)
    val lw = u * 0.145f
    val lh = manW * 0.66f
    rotate(degrees = 51f, pivot = labelCenter) {
        val rect = Rect(
            left = labelCenter.x - lw / 2f,
            top = labelCenter.y - lh / 2f,
            right = labelCenter.x + lw / 2f,
            bottom = labelCenter.y + lh / 2f
        )
        drawRoundRect(
            color = Color.White,
            topLeft = rect.topLeft,
            size = rect.size,
            cornerRadius = CornerRadius(u * 0.01f)
        )
        drawRect(
            color = DryAllGreenLabel,
            topLeft = Offset(rect.left + lw * 0.06f, rect.top + lh * 0.14f),
            size = Size(lw * 0.52f, lh * 0.72f)
        )
        drawRect(
            color = PipeOil,
            topLeft = Offset(rect.left + lw * 0.60f, rect.top + lh * 0.14f),
            size = Size(lw * 0.32f, lh * 0.72f)
        )
    }
}

