package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.DryAllExtendedColors

enum class GameMode {
    COMPLETE_CYCLE,
    BUILD_SYSTEM
}

enum class Difficulty {
    BEGINNER,
    EXPERT
}

enum class CoaxialRole {
    /** Matches the official Dry All refrigeration cycle template (Coaxial HX is the Evaporator). */
    EVAPORATOR,
    /** Adds Coaxial HX as a liquid-line subcooler alongside a standalone Evaporator. */
    ADDITIONAL_SUBCOOLER
}

enum class SuctionArrangement {
    DRIER_BEFORE_ACCUMULATOR,
    ACCUMULATOR_BEFORE_DRIER
}

data class CircuitConfig(
    val coaxialRole: CoaxialRole = CoaxialRole.EVAPORATOR,
    val suctionArrangement: SuctionArrangement = SuctionArrangement.DRIER_BEFORE_ACCUMULATOR
)

data class GameSettings(
    val difficulty: Difficulty = Difficulty.BEGINNER,
    val timerSeconds: Int = 120,
    val soundEnabled: Boolean = true,
    val fullScreen: Boolean = false,
    val showEducationalPopups: Boolean = true,
    val circuitConfig: CircuitConfig = CircuitConfig()
)

enum class PressureZone(val label: String) {
    HIGH_PRESSURE("High-Pressure"),
    LOW_PRESSURE("Low-Pressure"),
    OIL_MANAGEMENT("Oil Circuit")
}

/**
 * Exact 5 refrigerant and oil line classifications from the official Dry All template LEGEND.
 */
enum class PipeLineType(
    val displayName: String,
    val shortName: String,
    val code: String
) {
    DISCHARGE_GAS("HIGH PRESSURE GAS", "HP Gas", "HP-G"),
    HP_LIQUID("HIGH PRESSURE LIQUID", "HP Liquid", "HP-L"),
    LP_LIQUID("LOW PRESSURE LIQUID", "LP Liquid", "LP-L"),
    SUCTION_GAS("LOW PRESSURE GAS", "LP Gas", "LP-G"),
    OIL_RETURN("OIL", "Oil", "OIL");

    fun color(palette: DryAllExtendedColors): Color = when (this) {
        DISCHARGE_GAS -> palette.dischargeGas
        HP_LIQUID -> palette.hpLiquid
        LP_LIQUID -> palette.lpLiquid
        SUCTION_GAS -> palette.suctionGas
        OIL_RETURN -> palette.oilReturn
    }
}

enum class ComponentType(
    val displayName: String,
    val shortName: String,
    val tag: String,
    val isDryAllProduct: Boolean,
    val zone: PressureZone,
    val functionText: String,
    val installationText: String,
    val importanceText: String
) {
    COMPRESSOR(
        displayName = "Compressor",
        shortName = "Compressor",
        tag = "CMP-01",
        isDryAllProduct = false,
        zone = PressureZone.HIGH_PRESSURE,
        functionText = "Draws in low-pressure suction gas and compresses it into high-pressure, high-temperature discharge gas to circulate refrigerant through the cycle.",
        installationText = "Bottom-center of the circuit, linking the suction accumulator outlet, the discharge line to the oil separator, and the crankcase oil return line.",
        importanceText = "Establishes the pressure differential required for heat rejection in the condenser and heat absorption in the evaporator."
    ),
    CONDENSER(
        displayName = "Condenser",
        shortName = "Condenser",
        tag = "CND-01",
        isDryAllProduct = false,
        zone = PressureZone.HIGH_PRESSURE,
        functionText = "Rejects latent and sensible heat from the hot high-pressure gas to ambient air, condensing it midway through the coil into high-pressure liquid.",
        installationText = "Center-right high-pressure section, downstream of the oil separator gas outlet and upstream of the refrigerant receiver.",
        importanceText = "Ensures complete condensation and proper head pressure so solid liquid refrigerant feeds the receiver and liquid line."
    ),
    EXPANSION_VALVE(
        displayName = "Thermostatic Expansion Valve",
        shortName = "TXV Valve",
        tag = "TXV-01",
        isDryAllProduct = false,
        zone = PressureZone.LOW_PRESSURE,
        functionText = "Meters liquid refrigerant flow into the evaporator and drops its pressure sharply, creating a cold low-pressure liquid-vapor mixture regulated via its sensing bulb.",
        installationText = "Top-center-left, downstream of the moisture liquid indicator and diaphragm packless valve, and immediately upstream of the evaporator / coaxial heat exchanger.",
        importanceText = "Controls evaporator superheat to maximize cooling efficiency while preventing harmful liquid refrigerant from flooding back to the compressor."
    ),
    EVAPORATOR(
        displayName = "Evaporator",
        shortName = "Evaporator",
        tag = "EVP-01",
        isDryAllProduct = false,
        zone = PressureZone.LOW_PRESSURE,
        functionText = "Absorbs heat from the refrigerated space or product load, boiling cold low-pressure liquid refrigerant into low-pressure suction gas.",
        installationText = "Top-left low-pressure section, directly downstream of the thermostatic expansion valve and upstream of the suction line filter drier.",
        importanceText = "Delivers the cooling effect of the refrigeration plant while fully vaporizing refrigerant prior to the compressor."
    ),
    VIBRATION_ABSORBER(
        displayName = "Vibration Absorber",
        shortName = "Vib. Absorber",
        tag = "VA-01",
        isDryAllProduct = true,
        zone = PressureZone.HIGH_PRESSURE,
        functionText = "Absorbs mechanical pulsation, thermal expansion, and compressor-induced vibration using a flexible braided stainless-steel corrugated hose (mounted alongside/in place of a discharge muffler).",
        installationText = "High-pressure discharge line immediately exiting the compressor discharge valve and leading into the oil separator.",
        importanceText = "Prevents fatigue cracks, brazed-joint fractures, refrigerant leaks, and noise transmission throughout the rigid copper piping network."
    ),
    OIL_SEPARATOR(
        displayName = "Oil Separator",
        shortName = "Oil Separator",
        tag = "OS-01",
        isDryAllProduct = true,
        zone = PressureZone.HIGH_PRESSURE,
        functionText = "Separates entrained lubricating oil droplets from hot compressed discharge gas before the refrigerant enters the condenser and evaporator.",
        installationText = "Bottom-center discharge line, downstream of the compressor and upstream of the condenser inlet, with its oil line feeding upward to the oil reservoir.",
        importanceText = "Maintains safe oil levels in the compressor crankcase and prevents oil fouling on heat-exchanger surfaces, preserving system efficiency."
    ),
    OIL_RESERVOIR(
        displayName = "Oil Reservoir",
        shortName = "Oil Reservoir",
        tag = "OR-01",
        isDryAllProduct = true,
        zone = PressureZone.OIL_MANAGEMENT,
        functionText = "Stores separated lubricating oil as a buffer volume and feeds it steadily to the compressor crankcase as operating loads fluctuate, with twin level sight glasses and an equalizer vent.",
        installationText = "Center oil management circuit, receiving oil from the oil separator and returning it down to the compressor crankcase oil regulator.",
        importanceText = "Prevents oil starvation during low-load or startup conditions and provides instant visual verification of reserve oil level."
    ),
    REFRIGERANT_RECEIVER(
        displayName = "Refrigerant Receiver",
        shortName = "Receiver",
        tag = "LR-01",
        isDryAllProduct = true,
        zone = PressureZone.HIGH_PRESSURE,
        functionText = "Stores excess high-pressure liquid refrigerant during varying load conditions and maintains a dependable liquid seal feeding the liquid line riser.",
        installationText = "Bottom-right high-pressure liquid section, immediately downstream of the condenser outlet and upstream of the liquid line filter drier.",
        importanceText = "Compensates for fluctuating system charge demands, keeps condenser coils drained for efficient heat transfer, and enables safe pump-down during service."
    ),
    LIQUID_LINE_FILTER_DRIER(
        displayName = "Liquid Line Filter Drier",
        shortName = "Liquid Drier",
        tag = "LFD-01",
        isDryAllProduct = true,
        zone = PressureZone.HIGH_PRESSURE,
        functionText = "Removes moisture, acids, sludge, and solid contaminants from the circulating high-pressure liquid refrigerant using an activated desiccant core.",
        installationText = "Top-right horizontal liquid line, downstream of the refrigerant receiver and upstream of the moisture liquid indicator and expansion valve.",
        importanceText = "Protects the expansion valve orifice from ice freeze-ups and clogging, and shields compressor windings from acid corrosion and copper plating."
    ),
    SIGHT_GLASS(
        displayName = "Moisture Liquid Indicators",
        shortName = "Sight Glass",
        tag = "SG-01",
        isDryAllProduct = true,
        zone = PressureZone.HIGH_PRESSURE,
        functionText = "Provides a clear window to verify a solid liquid column (free of flash-gas bubbles) and indicates refrigerant moisture content: dark green = dry, light green = caution, yellow = wet.",
        installationText = "Top-center-right liquid line, immediately downstream of the liquid line filter drier and upstream of the diaphragm packless valve and TXV.",
        importanceText = "Alerts technicians early to undercharge, excessive pressure drop, or a saturated filter drier core before moisture damages the system."
    ),
    SUCTION_LINE_FILTER_DRIER(
        displayName = "Suction Line Filter Drier",
        shortName = "Suction Drier",
        tag = "SFD-01",
        isDryAllProduct = true,
        zone = PressureZone.LOW_PRESSURE,
        functionText = "Captures fine solid debris, moisture, wax, and corrosive acids from low-pressure suction gas with minimal pressure drop.",
        installationText = "Left vertical low-pressure suction line, downstream of the evaporator / coaxial heat exchanger and seal cap packed valve, upstream of the suction accumulator.",
        importanceText = "Essential for protecting new or repaired compressors during clean-up after a motor burnout and keeping internal valves free from scale."
    ),
    SUCTION_ACCUMULATOR(
        displayName = "Suction Accumulator",
        shortName = "Accumulator",
        tag = "SA-01",
        isDryAllProduct = true,
        zone = PressureZone.LOW_PRESSURE,
        functionText = "Traps sudden surges of unvaporized liquid refrigerant returning from the evaporator and meters vapor plus entrained oil safely back to the compressor.",
        installationText = "Bottom-left low-pressure suction line, directly downstream of the suction line filter drier and immediately before the compressor suction inlet.",
        importanceText = "Prevents catastrophic liquid slugging, valve breakage, and oil dilution inside the compressor during defrost, startup, or abrupt load drops."
    ),
    COAXIAL_HEAT_EXCHANGER(
        displayName = "Evaporator / Coaxial Heat Exchanger",
        shortName = "Coaxial HX",
        tag = "CHX-01",
        isDryAllProduct = true,
        zone = PressureZone.LOW_PRESSURE,
        functionText = "Transfers heat efficiently in counter-flow through a fluted tube-in-tube coil between refrigerant and a secondary fluid (Water In / Water Out).",
        installationText = "Configured per system design: in the standard Dry All template it sits at top-left acting as the Evaporator directly after the TXV.",
        importanceText = "Delivers compact, high-efficiency, freeze-tolerant heat transfer in water-chiller evaporators, or boosts capacity and COP when used as a subcooler."
    );

    fun installationTextFor(config: CircuitConfig): String = when {
        this == COAXIAL_HEAT_EXCHANGER && config.coaxialRole == CoaxialRole.EVAPORATOR ->
            "Standard Dry All template (Evaporator): top-left low-pressure section, downstream of the TXV (LP liquid in) and upstream of the suction line (LP gas out), with Water In / Water Out ports."
        this == COAXIAL_HEAT_EXCHANGER ->
            "Configured as Additional Heat Exchanger (Subcooler): right-side high-pressure liquid riser between the refrigerant receiver and the liquid line filter drier."
        this == SUCTION_LINE_FILTER_DRIER && config.suctionArrangement == SuctionArrangement.ACCUMULATOR_BEFORE_DRIER ->
            "Left low-pressure suction line, downstream of the suction accumulator and immediately upstream of the compressor suction inlet."
        this == SUCTION_ACCUMULATOR && config.suctionArrangement == SuctionArrangement.ACCUMULATOR_BEFORE_DRIER ->
            "Left low-pressure suction line, directly below the evaporator and upstream of the suction line filter drier to trap liquid surges first."
        else -> installationText
    }
}

data class NormPoint(val x: Float, val y: Float)

data class CircuitSlot(
    val id: String,
    val expected: ComponentType,
    val center: NormPoint,
    val widthFrac: Float,
    val heightFrac: Float,
    val isCore: Boolean,
    val beginnerLabel: String,
    val expertCode: String,
    val hintText: String,
    val zone: PressureZone,
    val roleBadge: String? = null
)

data class PipeSpec(
    val id: String,
    val fromSlotId: String,
    val toSlotId: String,
    val lineType: PipeLineType,
    val waypoints: List<NormPoint>
)

data class CircuitBlueprint(
    val config: CircuitConfig,
    val slots: List<CircuitSlot>,
    val pipes: List<PipeSpec>
) {
    fun slotById(id: String): CircuitSlot? = slots.find { it.id == id }
    fun pipeById(id: String): PipeSpec? = pipes.find { it.id == id }
    val allComponents: List<ComponentType> get() = slots.map { it.expected }
    val coreSlotIds: Set<String> get() = slots.filter { it.isCore }.mapTo(mutableSetOf()) { it.id }
    val dryAllSlots: List<CircuitSlot> get() = slots.filter { !it.isCore }
}

enum class FeedbackTone { SUCCESS, ERROR, INFO, BONUS }

data class FeedbackMessage(
    val id: Long,
    val text: String,
    val tone: FeedbackTone
)

enum class Game2Phase {
    PLACE_COMPONENTS,
    CONNECT_PIPES
}

data class WrongPipeAttempt(
    val fromSlotId: String,
    val toSlotId: String,
    val chosenType: PipeLineType,
    val timestampMs: Long
)
