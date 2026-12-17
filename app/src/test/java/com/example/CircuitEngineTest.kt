package com.example

import com.example.model.CircuitBlueprintFactory
import com.example.model.CircuitConfig
import com.example.model.CoaxialRole
import com.example.model.ComponentType
import com.example.model.GameMode
import com.example.model.PipeLineType
import com.example.model.SuctionArrangement
import com.example.viewmodel.GameUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CircuitEngineTest {

    @Test
    fun additionalSubcoolerBlueprint_has13UniqueComponentsAnd14Pipes() {
        val bp = CircuitBlueprintFactory.build(
            CircuitConfig(
                coaxialRole = CoaxialRole.ADDITIONAL_SUBCOOLER,
                suctionArrangement = SuctionArrangement.DRIER_BEFORE_ACCUMULATOR
            )
        )
        assertEquals(13, bp.slots.size)
        assertEquals(13, bp.allComponents.toSet().size)
        assertEquals(4, bp.coreSlotIds.size)
        assertEquals(9, bp.dryAllSlots.size)
        assertEquals(14, bp.pipes.size)
        assertTrue(bp.allComponents.contains(ComponentType.EVAPORATOR))
        assertTrue(bp.allComponents.contains(ComponentType.COAXIAL_HEAT_EXCHANGER))
    }

    @Test
    fun evaporatorCoaxialBlueprint_replacesStandaloneEvaporatorWithoutDuplication() {
        val bp = CircuitBlueprintFactory.build(
            CircuitConfig(
                coaxialRole = CoaxialRole.EVAPORATOR,
                suctionArrangement = SuctionArrangement.ACCUMULATOR_BEFORE_DRIER
            )
        )
        assertEquals(12, bp.slots.size)
        assertEquals(12, bp.allComponents.toSet().size)
        assertFalse(bp.allComponents.contains(ComponentType.EVAPORATOR))
        assertEquals(1, bp.allComponents.count { it == ComponentType.COAXIAL_HEAT_EXCHANGER })
        assertEquals(9, bp.dryAllSlots.size)
        assertEquals(13, bp.pipes.size)

        val evapSlot = bp.slotById("slot_evaporator")
        assertNotNull(evapSlot)
        assertEquals(ComponentType.COAXIAL_HEAT_EXCHANGER, evapSlot!!.expected)
    }

    @Test
    fun allBlueprintConfigurations_haveValidPipeEndpointsAndAllFiveLineTypes() {
        for (role in CoaxialRole.entries) {
            for (order in SuctionArrangement.entries) {
                val bp = CircuitBlueprintFactory.build(CircuitConfig(role, order))
                val slotIds = bp.slots.mapTo(mutableSetOf()) { it.id }
                assertEquals(bp.slots.size, slotIds.size)
                assertEquals(bp.pipes.size, bp.pipes.mapTo(mutableSetOf()) { it.id }.size)

                for (pipe in bp.pipes) {
                    assertTrue("Missing fromSlot ${pipe.fromSlotId}", slotIds.contains(pipe.fromSlotId))
                    assertTrue("Missing toSlot ${pipe.toSlotId}", slotIds.contains(pipe.toSlotId))
                    assertTrue("Pipe ${pipe.id} needs >= 2 waypoints", pipe.waypoints.size >= 2)
                }

                val presentTypes = bp.pipes.mapTo(mutableSetOf()) { it.lineType }
                assertEquals(PipeLineType.entries.toSet(), presentTypes)
            }
        }
    }

    @Test
    fun suctionArrangement_swapsSuctionLineSlots() {
        val drierFirst = CircuitBlueprintFactory.build(
            CircuitConfig(suctionArrangement = SuctionArrangement.DRIER_BEFORE_ACCUMULATOR)
        )
        assertEquals(
            ComponentType.SUCTION_LINE_FILTER_DRIER,
            drierFirst.slotById("slot_suction_first")?.expected
        )
        assertEquals(
            ComponentType.SUCTION_ACCUMULATOR,
            drierFirst.slotById("slot_suction_second")?.expected
        )

        val accFirst = CircuitBlueprintFactory.build(
            CircuitConfig(suctionArrangement = SuctionArrangement.ACCUMULATOR_BEFORE_DRIER)
        )
        assertEquals(
            ComponentType.SUCTION_ACCUMULATOR,
            accFirst.slotById("slot_suction_first")?.expected
        )
        assertEquals(
            ComponentType.SUCTION_LINE_FILTER_DRIER,
            accFirst.slotById("slot_suction_second")?.expected
        )
    }

    @Test
    fun initialBankSizes_matchGameMode() {
        val defaultBp = CircuitBlueprintFactory.build(CircuitConfig())
        assertEquals(CoaxialRole.EVAPORATOR, defaultBp.config.coaxialRole)
        assertEquals(9, CircuitBlueprintFactory.createInitialBank(defaultBp, GameMode.COMPLETE_CYCLE).size)
        assertEquals(12, CircuitBlueprintFactory.createInitialBank(defaultBp, GameMode.BUILD_SYSTEM).size)

        val subcoolerBp = CircuitBlueprintFactory.build(
            CircuitConfig(coaxialRole = CoaxialRole.ADDITIONAL_SUBCOOLER)
        )
        assertEquals(9, CircuitBlueprintFactory.createInitialBank(subcoolerBp, GameMode.COMPLETE_CYCLE).size)
        assertEquals(13, CircuitBlueprintFactory.createInitialBank(subcoolerBp, GameMode.BUILD_SYSTEM).size)
    }

    @Test
    fun gameUiState_accuracyAndTimeCalculations() {
        val empty = GameUiState(totalDurationSeconds = 120, remainingSeconds = 120)
        assertEquals(0, empty.accuracyPercent)
        assertEquals(0, empty.timeTakenSeconds)

        val mid = GameUiState(
            totalDurationSeconds = 120,
            remainingSeconds = 75,
            correctCount = 9,
            incorrectCount = 1
        )
        assertEquals(90, mid.accuracyPercent)
        assertEquals(45, mid.timeTakenSeconds)
    }
}
