package com.example

import com.example.model.PerformanceTier
import com.example.model.PlacementOutcome
import com.example.model.RoundRecord
import com.example.model.TroubleshootingEngine
import com.example.model.TroubleshootingProduct
import com.example.model.TroubleshootingSlot
import com.example.viewmodel.TroubleshootingUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TroubleshootingEngineTest {

    @Test
    fun fourProblemsExistInExactOrderWithExpectedSolutions() {
        val problems = TroubleshootingEngine.problems
        assertEquals(4, problems.size)
        assertEquals(
            listOf(
                TroubleshootingProduct.FILTER_DRIER,
                TroubleshootingProduct.SUCTION_ACCUMULATOR,
                TroubleshootingProduct.OIL_SEPARATOR,
                TroubleshootingProduct.LIQUID_RECEIVER
            ),
            problems.map { it.correctProduct }
        )
        assertEquals(listOf(1, 2, 3, 4), problems.map { it.roundNumber })
        assertTrue(problems[0].title.startsWith("PROBLEM 1"))
        assertTrue(problems[1].title.startsWith("PROBLEM 2"))
        assertTrue(problems[2].title.startsWith("PROBLEM 3"))
        assertTrue(problems[3].title.startsWith("PROBLEM 4"))

        // Problem 3 must preserve the required miscibility note
        val p3Note = problems[2].importantNote
        assertNotNull(p3Note)
        assertTrue(p3Note!!.contains("miscible", ignoreCase = true))
    }

    @Test
    fun onlyFourAllowedProductsAndEachRoundShowsAllFour() {
        assertEquals(4, TroubleshootingProduct.entries.size)
        val expectedSet = setOf(
            TroubleshootingProduct.FILTER_DRIER,
            TroubleshootingProduct.SUCTION_ACCUMULATOR,
            TroubleshootingProduct.OIL_SEPARATOR,
            TroubleshootingProduct.LIQUID_RECEIVER
        )
        assertEquals(expectedSet, TroubleshootingProduct.entries.toSet())
        for (roundIndex in 0 until 4) {
            val choices = TroubleshootingEngine.choicesForRound(roundIndex)
            assertEquals(4, choices.size)
            assertEquals(expectedSet, choices.toSet())
        }
    }

    @Test
    fun allFourCorrectPlacementsSucceed() {
        TroubleshootingEngine.problems.forEach { problem ->
            val outcome = TroubleshootingEngine.evaluatePlacement(
                problem = problem,
                chosenProduct = problem.correctProduct,
                chosenSlot = problem.correctProduct.targetSlot,
                roundLimitSeconds = 120,
                elapsedSeconds = 10,
                priorWrongProducts = 0,
                priorWrongPositions = 0
            )
            assertTrue("Expected Correct for ${problem.title}", outcome is PlacementOutcome.Correct)
            assertEquals(250, (outcome as PlacementOutcome.Correct).earnedPoints)
        }
    }

    @Test
    fun allTwelveWrongProductSelectionsReturnHelpfulExplanations() {
        TroubleshootingEngine.problems.forEach { problem ->
            val wrongProducts = TroubleshootingProduct.entries.filter { it != problem.correctProduct }
            assertEquals(3, wrongProducts.size)
            wrongProducts.forEach { chosen ->
                val outcome = TroubleshootingEngine.evaluatePlacement(
                    problem = problem,
                    chosenProduct = chosen,
                    chosenSlot = problem.correctProduct.targetSlot,
                    roundLimitSeconds = 120,
                    elapsedSeconds = 20,
                    priorWrongProducts = 0,
                    priorWrongPositions = 0
                )
                assertTrue(outcome is PlacementOutcome.WrongProduct)
                val wp = outcome as PlacementOutcome.WrongProduct
                assertTrue(wp.feedback.contains(chosen.displayName))
                assertTrue(wp.mistake.isWrongProduct)
                assertTrue(wp.mistake.whyWrong.isNotBlank())
                assertTrue(wp.mistake.whyCorrect.isNotBlank())
                assertTrue(wp.mistake.installPosition.isNotBlank())
                assertEquals(problem.correctProduct, wp.mistake.correctProduct)
            }
        }
    }

    @Test
    fun rightProductInAnyWrongSlotReturnsWrongPosition() {
        TroubleshootingEngine.problems.forEach { problem ->
            val wrongSlots = TroubleshootingSlot.entries.filter { it != problem.correctProduct.targetSlot }
            assertEquals(3, wrongSlots.size)
            wrongSlots.forEach { slot ->
                val outcome = TroubleshootingEngine.evaluatePlacement(
                    problem = problem,
                    chosenProduct = problem.correctProduct,
                    chosenSlot = slot,
                    roundLimitSeconds = 120,
                    elapsedSeconds = 20,
                    priorWrongProducts = 0,
                    priorWrongPositions = 0
                )
                assertTrue(outcome is PlacementOutcome.WrongPosition)
                val wp = outcome as PlacementOutcome.WrongPosition
                assertFalse(wp.mistake.isWrongProduct)
                assertEquals(slot, wp.mistake.selectedSlot)
                assertEquals(problem.correctProduct.targetSlot, wp.mistake.correctSlot)
                assertTrue(wp.feedback.contains("Right product!", ignoreCase = true))
            }
        }
    }

    @Test
    fun scoringPenaltiesFloorAndSpeedBonusAreAccurate() {
        // Within 15s grace window, 0 mistakes => full 250 pts
        assertEquals(250, TroubleshootingEngine.calculateRoundScore(120, 0, 0, 0))
        assertEquals(250, TroubleshootingEngine.calculateRoundScore(120, 15, 0, 0))

        // Wrong product (-40) and wrong position (-25)
        assertEquals(210, TroubleshootingEngine.calculateRoundScore(120, 15, 1, 0))
        assertEquals(225, TroubleshootingEngine.calculateRoundScore(120, 15, 0, 1))
        assertEquals(185, TroubleshootingEngine.calculateRoundScore(120, 15, 1, 1))

        // Accuracy floors at 40 even with many mistakes; overtime gives 0 speed bonus
        assertEquals(90, TroubleshootingEngine.calculateRoundScore(120, 10, 10, 0))
        assertEquals(40, TroubleshootingEngine.calculateRoundScore(120, 135, 10, 5))
        assertEquals(200, TroubleshootingEngine.calculateRoundScore(120, 135, 0, 0))

        // Halfway past grace (15 + 60 = 75s) => half speed bonus (25)
        assertEquals(225, TroubleshootingEngine.calculateRoundScore(120, 75, 0, 0))
    }

    @Test
    fun performanceTiersMatchExpectedThresholds() {
        assertEquals(PerformanceTier.MASTER, TroubleshootingEngine.performanceTier(1000))
        assertEquals(PerformanceTier.MASTER, TroubleshootingEngine.performanceTier(900))
        assertEquals(PerformanceTier.SENIOR, TroubleshootingEngine.performanceTier(899))
        assertEquals(PerformanceTier.SENIOR, TroubleshootingEngine.performanceTier(750))
        assertEquals(PerformanceTier.SPECIALIST, TroubleshootingEngine.performanceTier(600))
        assertEquals(PerformanceTier.APPRENTICE, TroubleshootingEngine.performanceTier(400))
        assertEquals(PerformanceTier.TRAINEE, TroubleshootingEngine.performanceTier(160))
    }

    @Test
    fun uiStateAggregatesElapsedTimeScoreAndFirstTryCounts() {
        val records = listOf(
            RoundRecord(1, "P1", TroubleshootingProduct.FILTER_DRIER, 12, 0, 0, 250),
            RoundRecord(2, "P2", TroubleshootingProduct.SUCTION_ACCUMULATOR, 25, 1, 0, 206),
            RoundRecord(3, "P3", TroubleshootingProduct.OIL_SEPARATOR, 18, 0, 1, 224),
            RoundRecord(4, "P4", TroubleshootingProduct.LIQUID_RECEIVER, 15, 0, 0, 250)
        )
        val finished = TroubleshootingUiState(
            isInitialized = true,
            completedRounds = records,
            isFinished = true,
            roundSolved = true,
            roundElapsedSeconds = 15
        )
        assertEquals(4, finished.solvedCount)
        assertEquals(3, finished.firstTryProductCount)
        assertEquals(70, finished.totalElapsedSeconds)
        assertEquals(930, finished.finalScore)
        assertEquals(PerformanceTier.MASTER, finished.performanceTier)

        // While actively playing an unsolved round, roundElapsedSeconds is included in total
        val active = TroubleshootingUiState(
            isInitialized = true,
            completedRounds = records.take(1),
            isFinished = false,
            roundSolved = false,
            roundElapsedSeconds = 9
        )
        assertEquals(21, active.totalElapsedSeconds)
    }
}
