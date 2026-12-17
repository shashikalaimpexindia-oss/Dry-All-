package com.example.model

/**
 * Generates the exact counter-clockwise refrigeration cycle schematic matching the
 * official attached Dry All® template diagram (aspect ~1.40).
 *
 * Default (CoaxialRole.EVAPORATOR — 12 slots, 13 pipes):
 *   Compressor (BL-center) -> Vib. Absorber (discharge arch) -> Oil Separator (bottom-center)
 *   -> Condenser (center-right) -> Refrigerant Receiver (bottom-right) -> [right riser]
 *   -> Liquid Line Filter Drier (top-right) -> Moisture Liquid Indicators (top-center-right)
 *   -> Thermostatic Expansion Valve (top-center-left) -> Evaporator / Coaxial HX (top-left)
 *   -> Suction Line Filter Drier (mid-left) -> Suction Accumulator (bottom-left) -> Compressor.
 *   Plus Oil branch: Oil Separator -> Oil Reservoir (center-left) -> Compressor crankcase.
 *
 * Admin option (CoaxialRole.ADDITIONAL_SUBCOOLER — 13 slots, 14 pipes):
 *   Restores standalone Evaporator at top-left and places Coaxial HX on the right HP liquid riser
 *   above the Refrigerant Receiver.
 */
object CircuitBlueprintFactory {

    fun build(config: CircuitConfig): CircuitBlueprint {
        val coaxIsEvap = config.coaxialRole == CoaxialRole.EVAPORATOR
        val drierFirst = config.suctionArrangement == SuctionArrangement.DRIER_BEFORE_ACCUMULATOR

        val firstSuction = if (drierFirst) ComponentType.SUCTION_LINE_FILTER_DRIER else ComponentType.SUCTION_ACCUMULATOR
        val secondSuction = if (drierFirst) ComponentType.SUCTION_ACCUMULATOR else ComponentType.SUCTION_LINE_FILTER_DRIER

        val slots = buildList {
            // 1. Evaporator / Coaxial Heat Exchanger (Top-Left)
            if (coaxIsEvap) {
                add(
                    CircuitSlot(
                        id = "slot_evaporator",
                        expected = ComponentType.COAXIAL_HEAT_EXCHANGER,
                        center = NormPoint(0.160f, 0.185f),
                        widthFrac = 0.175f,
                        heightFrac = 0.205f,
                        isCore = false,
                        beginnerLabel = "Evaporator / Coaxial HX",
                        expertCode = "S-01",
                        hintText = "Top-left: Coaxial Heat Exchanger configured as the Evaporator after the TXV.",
                        zone = PressureZone.LOW_PRESSURE,
                        roleBadge = "EVAPORATOR"
                    )
                )
            } else {
                add(
                    CircuitSlot(
                        id = "slot_evaporator",
                        expected = ComponentType.EVAPORATOR,
                        center = NormPoint(0.160f, 0.185f),
                        widthFrac = 0.175f,
                        heightFrac = 0.195f,
                        isCore = true,
                        beginnerLabel = "Evaporator",
                        expertCode = "S-01",
                        hintText = "Top-left low-pressure section, downstream of the expansion valve.",
                        zone = PressureZone.LOW_PRESSURE
                    )
                )
            }

            // 2. Suction Line Slot 1 (Mid-Left, vertical)
            add(
                CircuitSlot(
                    id = "slot_suction_first",
                    expected = firstSuction,
                    center = NormPoint(0.105f, 0.490f),
                    widthFrac = 0.118f,
                    heightFrac = 0.175f,
                    isCore = false,
                    beginnerLabel = firstSuction.shortName,
                    expertCode = "S-02",
                    hintText = if (drierFirst) {
                        "Mid-left suction line: place Suction Line Filter Drier below the evaporator."
                    } else {
                        "Mid-left suction line (configured): place Suction Accumulator right below the evaporator."
                    },
                    zone = PressureZone.LOW_PRESSURE
                )
            )

            // 3. Suction Line Slot 2 (Bottom-Left, tall vertical)
            add(
                CircuitSlot(
                    id = "slot_suction_second",
                    expected = secondSuction,
                    center = NormPoint(0.115f, 0.775f),
                    widthFrac = 0.128f,
                    heightFrac = 0.240f,
                    isCore = false,
                    beginnerLabel = secondSuction.shortName,
                    expertCode = "S-03",
                    hintText = if (drierFirst) {
                        "Bottom-left suction line immediately before the compressor inlet."
                    } else {
                        "Bottom-left suction line (configured): Suction Line Filter Drier before compressor."
                    },
                    zone = PressureZone.LOW_PRESSURE
                )
            )

            // 4. Compressor (Bottom-Left-Center, core)
            add(
                CircuitSlot(
                    id = "slot_compressor",
                    expected = ComponentType.COMPRESSOR,
                    center = NormPoint(0.295f, 0.755f),
                    widthFrac = 0.145f,
                    heightFrac = 0.225f,
                    isCore = true,
                    beginnerLabel = "Compressor",
                    expertCode = "S-04",
                    hintText = "Bottom-left-center: between the suction accumulator and the oil separator.",
                    zone = PressureZone.HIGH_PRESSURE
                )
            )

            // 5. Vibration Absorber (Discharge riser arch between Compressor & Oil Separator)
            add(
                CircuitSlot(
                    id = "slot_vibration_absorber",
                    expected = ComponentType.VIBRATION_ABSORBER,
                    center = NormPoint(0.340f, 0.540f),
                    widthFrac = 0.102f,
                    heightFrac = 0.115f,
                    isCore = false,
                    beginnerLabel = "Vib. Absorber",
                    expertCode = "S-05",
                    hintText = "Discharge riser right above the compressor outlet, leading to the oil separator.",
                    zone = PressureZone.HIGH_PRESSURE
                )
            )

            // 6. Oil Separator (Bottom-Center, tall vertical)
            add(
                CircuitSlot(
                    id = "slot_oil_separator",
                    expected = ComponentType.OIL_SEPARATOR,
                    center = NormPoint(0.468f, 0.765f),
                    widthFrac = 0.120f,
                    heightFrac = 0.235f,
                    isCore = false,
                    beginnerLabel = "Oil Separator",
                    expertCode = "S-06",
                    hintText = "Bottom-center discharge line, downstream of the compressor and vibration absorber.",
                    zone = PressureZone.HIGH_PRESSURE
                )
            )

            // 7. Oil Reservoir (Center-Left, above Oil Separator / Compressor)
            add(
                CircuitSlot(
                    id = "slot_oil_reservoir",
                    expected = ComponentType.OIL_RESERVOIR,
                    center = NormPoint(0.432f, 0.345f),
                    widthFrac = 0.104f,
                    heightFrac = 0.155f,
                    isCore = false,
                    beginnerLabel = "Oil Reservoir",
                    expertCode = "S-07",
                    hintText = "Center oil management circuit between the oil separator and compressor crankcase.",
                    zone = PressureZone.OIL_MANAGEMENT
                )
            )

            // 8. Condenser (Center-Right, wide red-to-magenta serpentine coil, core)
            add(
                CircuitSlot(
                    id = "slot_condenser",
                    expected = ComponentType.CONDENSER,
                    center = NormPoint(0.655f, 0.495f),
                    widthFrac = 0.215f,
                    heightFrac = 0.215f,
                    isCore = true,
                    beginnerLabel = "Condenser",
                    expertCode = "S-08",
                    hintText = "Center-right: receives hot gas from the oil separator and condenses it to liquid.",
                    zone = PressureZone.HIGH_PRESSURE
                )
            )

            // 9. Refrigerant Receiver (Bottom-Right, tall vertical)
            add(
                CircuitSlot(
                    id = "slot_receiver",
                    expected = ComponentType.REFRIGERANT_RECEIVER,
                    center = NormPoint(0.870f, 0.715f),
                    widthFrac = 0.128f,
                    heightFrac = 0.295f,
                    isCore = false,
                    beginnerLabel = "Refrigerant Receiver",
                    expertCode = "S-09",
                    hintText = "Bottom-right: stores high-pressure liquid exiting the condenser.",
                    zone = PressureZone.HIGH_PRESSURE
                )
            )

            // Optional 13th slot: Coaxial HX as liquid-line subcooler when admin switches mode
            if (!coaxIsEvap) {
                add(
                    CircuitSlot(
                        id = "slot_coaxial",
                        expected = ComponentType.COAXIAL_HEAT_EXCHANGER,
                        center = NormPoint(0.870f, 0.390f),
                        widthFrac = 0.130f,
                        heightFrac = 0.155f,
                        isCore = false,
                        beginnerLabel = "Coaxial HX",
                        expertCode = "S-13",
                        hintText = "Mid-right HP liquid riser: subcools liquid between receiver and liquid drier.",
                        zone = PressureZone.HIGH_PRESSURE,
                        roleBadge = "SUBCOOLER"
                    )
                )
            }

            // 10. Liquid Line Filter Drier (Top-Right, horizontal)
            add(
                CircuitSlot(
                    id = "slot_liquid_drier",
                    expected = ComponentType.LIQUID_LINE_FILTER_DRIER,
                    center = NormPoint(0.815f, 0.165f),
                    widthFrac = 0.138f,
                    heightFrac = 0.125f,
                    isCore = false,
                    beginnerLabel = "Liquid Line Drier",
                    expertCode = "S-10",
                    hintText = "Top-right horizontal liquid line, after the receiver riser and before the sight glass.",
                    zone = PressureZone.HIGH_PRESSURE
                )
            )

            // 11. Moisture Liquid Indicators / Sight Glass (Top-Center-Right, horizontal)
            add(
                CircuitSlot(
                    id = "slot_sight_glass",
                    expected = ComponentType.SIGHT_GLASS,
                    center = NormPoint(0.640f, 0.165f),
                    widthFrac = 0.138f,
                    heightFrac = 0.125f,
                    isCore = false,
                    beginnerLabel = "Sight Glass",
                    expertCode = "S-11",
                    hintText = "Top-center-right: directly downstream of the liquid line filter drier.",
                    zone = PressureZone.HIGH_PRESSURE
                )
            )

            // 12. Thermostatic Expansion Valve (Top-Center-Left, core)
            add(
                CircuitSlot(
                    id = "slot_expansion_valve",
                    expected = ComponentType.EXPANSION_VALVE,
                    center = NormPoint(0.405f, 0.165f),
                    widthFrac = 0.122f,
                    heightFrac = 0.125f,
                    isCore = true,
                    beginnerLabel = "TXV Valve",
                    expertCode = "S-12",
                    hintText = "Top-center-left: meters HP liquid into LP liquid before the evaporator.",
                    zone = PressureZone.LOW_PRESSURE
                )
            )
        }

        val slotMap = slots.associateBy { it.id }
        fun top(id: String, dx: Float = 0f): NormPoint {
            val s = slotMap.getValue(id)
            return NormPoint(s.center.x + dx, s.center.y - s.heightFrac / 2f)
        }
        fun bottom(id: String, dx: Float = 0f): NormPoint {
            val s = slotMap.getValue(id)
            return NormPoint(s.center.x + dx, s.center.y + s.heightFrac / 2f)
        }
        fun left(id: String, dy: Float = 0f): NormPoint {
            val s = slotMap.getValue(id)
            return NormPoint(s.center.x - s.widthFrac / 2f, s.center.y + dy)
        }
        fun right(id: String, dy: Float = 0f): NormPoint {
            val s = slotMap.getValue(id)
            return NormPoint(s.center.x + s.widthFrac / 2f, s.center.y + dy)
        }

        val pipes = buildList {
            // --- HIGH PRESSURE GAS (Red) ---
            // 1. Compressor top-right discharge -> Vibration Absorber bottom
            val cmpDis = top("slot_compressor", +0.022f)
            val vaBot = bottom("slot_vibration_absorber")
            add(
                PipeSpec(
                    id = "pipe_cmp_va",
                    fromSlotId = "slot_compressor",
                    toSlotId = "slot_vibration_absorber",
                    lineType = PipeLineType.DISCHARGE_GAS,
                    waypoints = listOf(cmpDis, NormPoint(vaBot.x, cmpDis.y), vaBot)
                )
            )
            // 2. Vibration Absorber top -> inverted U-arch -> Oil Separator top-left
            val vaTop = top("slot_vibration_absorber")
            val osIn = top("slot_oil_separator", -0.032f)
            add(
                PipeSpec(
                    id = "pipe_va_os",
                    fromSlotId = "slot_vibration_absorber",
                    toSlotId = "slot_oil_separator",
                    lineType = PipeLineType.DISCHARGE_GAS,
                    waypoints = listOf(
                        vaTop,
                        NormPoint(vaTop.x, 0.452f),
                        NormPoint(osIn.x, 0.452f),
                        osIn
                    )
                )
            )
            // 3. Oil Separator top-right -> up & right -> Condenser top-left inlet
            val osOut = top("slot_oil_separator", +0.032f)
            val cndIn = left("slot_condenser", -0.072f)
            add(
                PipeSpec(
                    id = "pipe_os_cnd",
                    fromSlotId = "slot_oil_separator",
                    toSlotId = "slot_condenser",
                    lineType = PipeLineType.DISCHARGE_GAS,
                    waypoints = listOf(
                        osOut,
                        NormPoint(osOut.x, cndIn.y),
                        cndIn
                    )
                )
            )

            // --- OIL (Yellow) ---
            // 4. Oil Separator top-center -> straight UP into Oil Reservoir bottom-right
            val osOil = top("slot_oil_separator", 0f)
            val orIn = bottom("slot_oil_reservoir", +0.036f)
            add(
                PipeSpec(
                    id = "pipe_os_or",
                    fromSlotId = "slot_oil_separator",
                    toSlotId = "slot_oil_reservoir",
                    lineType = PipeLineType.OIL_RETURN,
                    waypoints = listOf(osOil, orIn)
                )
            )
            // 5. Oil Reservoir bottom-left -> straight DOWN between VA & OS -> Compressor right crankcase
            val orOut = bottom("slot_oil_reservoir", -0.028f)
            val cmpOil = right("slot_compressor", +0.030f)
            add(
                PipeSpec(
                    id = "pipe_or_cmp",
                    fromSlotId = "slot_oil_reservoir",
                    toSlotId = "slot_compressor",
                    lineType = PipeLineType.OIL_RETURN,
                    waypoints = listOf(
                        orOut,
                        NormPoint(orOut.x, cmpOil.y),
                        cmpOil
                    )
                )
            )

            // --- HIGH PRESSURE LIQUID (Magenta) ---
            // 6. Condenser bottom-right -> Refrigerant Receiver left-upper inlet
            val cndOut = right("slot_condenser", +0.082f)
            val recIn = left("slot_receiver", -0.138f)
            add(
                PipeSpec(
                    id = "pipe_cnd_rec",
                    fromSlotId = "slot_condenser",
                    toSlotId = "slot_receiver",
                    lineType = PipeLineType.HP_LIQUID,
                    waypoints = listOf(cndOut, NormPoint(recIn.x, cndOut.y))
                )
            )

            // 7. Receiver right-lower -> tall right vertical riser -> [optional Coaxial HX] -> Liquid Line Drier right
            val recOut = right("slot_receiver", +0.055f)
            val lfdRight = right("slot_liquid_drier")
            if (coaxIsEvap) {
                add(
                    PipeSpec(
                        id = "pipe_rec_lfd",
                        fromSlotId = "slot_receiver",
                        toSlotId = "slot_liquid_drier",
                        lineType = PipeLineType.HP_LIQUID,
                        waypoints = listOf(
                            recOut,
                            NormPoint(0.962f, recOut.y),
                            NormPoint(0.962f, lfdRight.y),
                            lfdRight
                        )
                    )
                )
            } else {
                val chxRightBot = right("slot_coaxial", +0.030f)
                val chxRightTop = right("slot_coaxial", -0.030f)
                add(
                    PipeSpec(
                        id = "pipe_rec_chx",
                        fromSlotId = "slot_receiver",
                        toSlotId = "slot_coaxial",
                        lineType = PipeLineType.HP_LIQUID,
                        waypoints = listOf(
                            recOut,
                            NormPoint(0.962f, recOut.y),
                            NormPoint(0.962f, chxRightBot.y),
                            chxRightBot
                        )
                    )
                )
                add(
                    PipeSpec(
                        id = "pipe_chx_lfd",
                        fromSlotId = "slot_coaxial",
                        toSlotId = "slot_liquid_drier",
                        lineType = PipeLineType.HP_LIQUID,
                        waypoints = listOf(
                            chxRightTop,
                            NormPoint(0.962f, chxRightTop.y),
                            NormPoint(0.962f, lfdRight.y),
                            lfdRight
                        )
                    )
                )
            }

            // 8. Liquid Line Filter Drier left -> Moisture Liquid Indicators (Sight Glass) right
            add(
                PipeSpec(
                    id = "pipe_lfd_sg",
                    fromSlotId = "slot_liquid_drier",
                    toSlotId = "slot_sight_glass",
                    lineType = PipeLineType.HP_LIQUID,
                    waypoints = listOf(left("slot_liquid_drier"), right("slot_sight_glass"))
                )
            )
            // 9. Sight Glass left -> TXV right (passes through static Diaphragm Packless Valve at x = 0.52)
            add(
                PipeSpec(
                    id = "pipe_sg_txv",
                    fromSlotId = "slot_sight_glass",
                    toSlotId = "slot_expansion_valve",
                    lineType = PipeLineType.HP_LIQUID,
                    waypoints = listOf(left("slot_sight_glass"), right("slot_expansion_valve"))
                )
            )

            // --- LOW PRESSURE LIQUID (Light Sky Blue) ---
            // 10. TXV left -> U-loop drop -> Evaporator / Coaxial HX bottom-right
            val txvOut = left("slot_expansion_valve")
            val evpIn = bottom("slot_evaporator", +0.056f)
            add(
                PipeSpec(
                    id = "pipe_txv_evp",
                    fromSlotId = "slot_expansion_valve",
                    toSlotId = "slot_evaporator",
                    lineType = PipeLineType.LP_LIQUID,
                    waypoints = listOf(
                        txvOut,
                        NormPoint(0.288f, txvOut.y),
                        NormPoint(0.288f, 0.326f),
                        NormPoint(evpIn.x, 0.326f),
                        evpIn
                    )
                )
            )

            // --- LOW PRESSURE GAS (Deep Indigo Blue) ---
            // 11. Evaporator / Coaxial HX bottom -> left across sensing bulb & packed valve -> Suction 1 top
            val evpOut = bottom("slot_evaporator", +0.014f)
            val s1Top = top("slot_suction_first")
            add(
                PipeSpec(
                    id = "pipe_evp_s1",
                    fromSlotId = "slot_evaporator",
                    toSlotId = "slot_suction_first",
                    lineType = PipeLineType.SUCTION_GAS,
                    waypoints = listOf(
                        evpOut,
                        NormPoint(evpOut.x, 0.352f),
                        NormPoint(s1Top.x, 0.352f),
                        s1Top
                    )
                )
            )
            // 12. Suction 1 bottom -> straight down -> Suction 2 top-left
            val s1Bot = bottom("slot_suction_first")
            val s2In = top("slot_suction_second", -0.010f)
            add(
                PipeSpec(
                    id = "pipe_s1_s2",
                    fromSlotId = "slot_suction_first",
                    toSlotId = "slot_suction_second",
                    lineType = PipeLineType.SUCTION_GAS,
                    waypoints = listOf(s1Bot, s2In)
                )
            )
            // 13. Suction 2 top-right -> arch up-right-down -> Compressor left suction valve
            val s2Out = top("slot_suction_second", +0.022f)
            val cmpIn = top("slot_compressor", -0.042f)
            add(
                PipeSpec(
                    id = "pipe_s2_cmp",
                    fromSlotId = "slot_suction_second",
                    toSlotId = "slot_compressor",
                    lineType = PipeLineType.SUCTION_GAS,
                    waypoints = listOf(
                        s2Out,
                        NormPoint(s2Out.x, 0.600f),
                        NormPoint(cmpIn.x, 0.600f),
                        cmpIn
                    )
                )
            )
        }

        return CircuitBlueprint(
            config = config,
            slots = slots,
            pipes = pipes
        )
    }

    fun createInitialBank(blueprint: CircuitBlueprint, mode: GameMode): List<ComponentType> {
        val required = when (mode) {
            GameMode.COMPLETE_CYCLE -> blueprint.dryAllSlots.map { it.expected }
            GameMode.BUILD_SYSTEM -> blueprint.slots.map { it.expected }
        }
        return required.shuffled()
    }
}
