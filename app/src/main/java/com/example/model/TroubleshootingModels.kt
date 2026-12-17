package com.example.model

import kotlin.math.roundToInt

/**
 * The four selectable Dry All solution products for Expert Level 3
 * (Refrigeration System Troubleshooting Challenge).
 */
enum class TroubleshootingProduct(
    val displayName: String,
    val solutionTitle: String,
    val componentType: ComponentType,
    val targetSlot: TroubleshootingSlot
) {
    FILTER_DRIER(
        displayName = "Filter Drier",
        solutionTitle = "FILTER DRIERS",
        componentType = ComponentType.LIQUID_LINE_FILTER_DRIER,
        targetSlot = TroubleshootingSlot.LIQUID_LINE_DRIER
    ),
    SUCTION_ACCUMULATOR(
        displayName = "Suction Accumulator",
        solutionTitle = "SUCTION ACCUMULATORS",
        componentType = ComponentType.SUCTION_ACCUMULATOR,
        targetSlot = TroubleshootingSlot.SUCTION_LINE_ACCUMULATOR
    ),
    OIL_SEPARATOR(
        displayName = "Oil Separator",
        solutionTitle = "OIL SEPARATORS",
        componentType = ComponentType.OIL_SEPARATOR,
        targetSlot = TroubleshootingSlot.DISCHARGE_LINE_OIL_SEP
    ),
    LIQUID_RECEIVER(
        displayName = "Liquid Receiver",
        solutionTitle = "LIQUID RECEIVERS",
        componentType = ComponentType.REFRIGERANT_RECEIVER,
        targetSlot = TroubleshootingSlot.LIQUID_LINE_RECEIVER
    );

    companion object {
        fun fromComponentType(type: ComponentType): TroubleshootingProduct? =
            entries.find { it.componentType == type }
    }
}

/**
 * The four installation positions along the clean refrigeration-cycle loop:
 * COMPRESSOR -> [1. Discharge Line] -> CONDENSER -> [2. After Condenser]
 *            -> [3. Before Exp. Device] -> EXPANSION DEVICE -> EVAPORATOR
 *            -> [4. Suction Line] -> COMPRESSOR
 */
enum class TroubleshootingSlot(
    val id: String,
    val lineLabel: String,
    val shortLineLabel: String,
    val expertCode: String,
    val pipeType: PipeLineType,
    val isHighPressure: Boolean
) {
    DISCHARGE_LINE_OIL_SEP(
        id = "l3_slot_discharge",
        lineLabel = "Compressor discharge line (between Compressor & Condenser)",
        shortLineLabel = "Discharge Line",
        expertCode = "Pos. A",
        pipeType = PipeLineType.DISCHARGE_GAS,
        isHighPressure = true
    ),
    LIQUID_LINE_RECEIVER(
        id = "l3_slot_receiver",
        lineLabel = "High-pressure liquid line (downstream of Condenser)",
        shortLineLabel = "After Condenser",
        expertCode = "Pos. B",
        pipeType = PipeLineType.HP_LIQUID,
        isHighPressure = true
    ),
    LIQUID_LINE_DRIER(
        id = "l3_slot_drier",
        lineLabel = "Liquid line (upstream of Expansion Device)",
        shortLineLabel = "Before Exp. Device",
        expertCode = "Pos. C",
        pipeType = PipeLineType.HP_LIQUID,
        isHighPressure = true
    ),
    SUCTION_LINE_ACCUMULATOR(
        id = "l3_slot_suction",
        lineLabel = "Suction line (between Evaporator & Compressor)",
        shortLineLabel = "Suction Line",
        expertCode = "Pos. D",
        pipeType = PipeLineType.SUCTION_GAS,
        isHighPressure = false
    );

    companion object {
        fun fromId(id: String): TroubleshootingSlot? = entries.find { it.id == id }
    }
}

data class TroubleshootingProblem(
    val roundNumber: Int,
    val title: String,
    val symptoms: List<String>,
    val causes: List<String>,
    val importantNote: String? = null,
    val correctProduct: TroubleshootingProduct,
    val learningExplanation: String,
    val installationPosition: String
)

data class TroubleshootingMistake(
    val roundNumber: Int,
    val problemTitle: String,
    val selectedProduct: TroubleshootingProduct,
    val selectedSlot: TroubleshootingSlot,
    val correctProduct: TroubleshootingProduct,
    val correctSlot: TroubleshootingSlot,
    val isWrongProduct: Boolean,
    val whyWrong: String,
    val whyCorrect: String,
    val installPosition: String
)

data class RoundRecord(
    val roundNumber: Int,
    val problemTitle: String,
    val product: TroubleshootingProduct,
    val elapsedSeconds: Int,
    val wrongProductCount: Int,
    val wrongPositionCount: Int,
    val earnedPoints: Int
)

enum class PerformanceTier(val title: String, val stars: Int) {
    MASTER("Master HVAC&R Engineer", 5),
    SENIOR("Senior Service Technician", 4),
    SPECIALIST("Certified Field Specialist", 3),
    APPRENTICE("Apprentice Technician", 2),
    TRAINEE("Trainee — Review & Retry", 1)
}

sealed interface PlacementOutcome {
    data class Correct(val earnedPoints: Int) : PlacementOutcome
    data class WrongPosition(val feedback: String, val mistake: TroubleshootingMistake) : PlacementOutcome
    data class WrongProduct(val feedback: String, val mistake: TroubleshootingMistake) : PlacementOutcome
}

object TroubleshootingEngine {

    const val TOTAL_ROUNDS = 4
    const val MAX_POINTS_PER_ROUND = 250
    const val MAX_TOTAL_SCORE = TOTAL_ROUNDS * MAX_POINTS_PER_ROUND // 1,000
    const val BASE_ACCURACY_POINTS = 200
    const val MAX_SPEED_BONUS_POINTS = 50
    const val MIN_ACCURACY_POINTS = 40
    const val PENALTY_WRONG_PRODUCT = 40
    const val PENALTY_WRONG_POSITION = 25
    const val FULL_SPEED_GRACE_SECONDS = 15

    /**
     * Exact four troubleshooting rounds in required progression order.
     */
    val problems: List<TroubleshootingProblem> = listOf(
        TroubleshootingProblem(
            roundNumber = 1,
            title = "PROBLEM 1 – Refrigerant Contamination and Moisture",
            symptoms = listOf(
                "Reduction in system efficiency.",
                "Rusting of internal parts.",
                "Compressor damage and failure.",
                "Blockage in expansion valve."
            ),
            causes = listOf(
                "Presence of solid particles, contamination and moisture in the system.",
                "Formation of acids."
            ),
            correctProduct = TroubleshootingProduct.FILTER_DRIER,
            learningExplanation = "Filter driers remove moisture, acids and solid contaminants from the refrigerant circuit, helping protect the refrigeration system and its components.",
            installationPosition = "Liquid line, normally downstream of the receiver and upstream of the expansion device."
        ),
        TroubleshootingProblem(
            roundNumber = 2,
            title = "PROBLEM 2 – Liquid Refrigerant Entering the Compressor",
            symptoms = listOf(
                "Compressor bearing failure.",
                "Damaged compressor crankshaft."
            ),
            causes = listOf(
                "Refrigerant may enter the compressor in liquid form instead of vapour."
            ),
            correctProduct = TroubleshootingProduct.SUCTION_ACCUMULATOR,
            learningExplanation = "A suction accumulator helps prevent liquid refrigerant from entering the compressor by separating and temporarily holding liquid refrigerant while allowing refrigerant vapour to return to the compressor. It also allows controlled oil return.",
            installationPosition = "Suction line, between the evaporator outlet and compressor inlet."
        ),
        TroubleshootingProblem(
            roundNumber = 3,
            title = "PROBLEM 3 – Oil Circulation in the Refrigeration System",
            symptoms = listOf(
                "Low lubrication and premature compressor failure.",
                "Oil coating inside heat exchanger walls.",
                "Reduced heat transfer and lower system efficiency."
            ),
            causes = listOf(
                "Oil escapes from the compressor along with refrigerant."
            ),
            importantNote = "Refrigerant and refrigeration oil can be miscible, depending on their chemical combination and operating conditions.",
            correctProduct = TroubleshootingProduct.OIL_SEPARATOR,
            learningExplanation = "Oil separators separate a major portion of the oil carried by compressor discharge gas and return it to the compressor crankcase or oil-management system. This reduces excessive oil circulation through the refrigeration system.",
            installationPosition = "Compressor discharge line, between the compressor and condenser."
        ),
        TroubleshootingProblem(
            roundNumber = 4,
            title = "PROBLEM 4 – Insufficient Refrigerant Storage and Supply",
            symptoms = listOf(
                "Non-availability of reserve refrigerant quantity during periods of high-load demand.",
                "Possible system performance issues or system failure due to inadequate liquid supply.",
                "Need to store refrigerant during servicing."
            ),
            causes = listOf(
                "Refrigerant storage issues during low-load conditions.",
                "Vapour refrigerant instead of liquid refrigerant entering the TXV."
            ),
            correctProduct = TroubleshootingProduct.LIQUID_RECEIVER,
            learningExplanation = "A liquid receiver stores liquid refrigerant after the condenser and provides a reserve supply to the liquid line when required. It also facilitates refrigerant storage during servicing and system operating variations.",
            installationPosition = "High-pressure liquid line, downstream of the condenser and upstream of the liquid-line filter drier."
        )
    )

    /**
     * Non-sequential display permutations so players diagnose each problem rather than
     * picking cards 1-2-3-4 in order. Every round always presents only the 4 allowed products.
     */
    private val roundChoiceOrders: List<List<TroubleshootingProduct>> = listOf(
        listOf(
            TroubleshootingProduct.OIL_SEPARATOR,
            TroubleshootingProduct.FILTER_DRIER,
            TroubleshootingProduct.LIQUID_RECEIVER,
            TroubleshootingProduct.SUCTION_ACCUMULATOR
        ),
        listOf(
            TroubleshootingProduct.FILTER_DRIER,
            TroubleshootingProduct.LIQUID_RECEIVER,
            TroubleshootingProduct.SUCTION_ACCUMULATOR,
            TroubleshootingProduct.OIL_SEPARATOR
        ),
        listOf(
            TroubleshootingProduct.SUCTION_ACCUMULATOR,
            TroubleshootingProduct.OIL_SEPARATOR,
            TroubleshootingProduct.FILTER_DRIER,
            TroubleshootingProduct.LIQUID_RECEIVER
        ),
        listOf(
            TroubleshootingProduct.LIQUID_RECEIVER,
            TroubleshootingProduct.SUCTION_ACCUMULATOR,
            TroubleshootingProduct.OIL_SEPARATOR,
            TroubleshootingProduct.FILTER_DRIER
        )
    )

    fun choicesForRound(roundIndex: Int): List<TroubleshootingProduct> =
        roundChoiceOrders[roundIndex.coerceIn(0, roundChoiceOrders.lastIndex)]

    fun calculateRoundScore(
        roundLimitSeconds: Int,
        elapsedSeconds: Int,
        wrongProductCount: Int,
        wrongPositionCount: Int
    ): Int {
        val base = (BASE_ACCURACY_POINTS -
            wrongProductCount * PENALTY_WRONG_PRODUCT -
            wrongPositionCount * PENALTY_WRONG_POSITION
            ).coerceAtLeast(MIN_ACCURACY_POINTS)

        val safeLimit = roundLimitSeconds.coerceAtLeast(1)
        val overtimePastGrace = (elapsedSeconds - FULL_SPEED_GRACE_SECONDS).coerceAtLeast(0)
        val effectiveRemaining = (safeLimit - overtimePastGrace).coerceIn(0, safeLimit)
        val speedBonus = ((MAX_SPEED_BONUS_POINTS.toFloat() * effectiveRemaining) / safeLimit.toFloat())
            .roundToInt()
            .coerceIn(0, MAX_SPEED_BONUS_POINTS)

        return (base + speedBonus).coerceIn(MIN_ACCURACY_POINTS, MAX_POINTS_PER_ROUND)
    }

    fun performanceTier(finalScore: Int): PerformanceTier = when {
        finalScore >= 900 -> PerformanceTier.MASTER
        finalScore >= 750 -> PerformanceTier.SENIOR
        finalScore >= 600 -> PerformanceTier.SPECIALIST
        finalScore >= 400 -> PerformanceTier.APPRENTICE
        else -> PerformanceTier.TRAINEE
    }

    fun evaluatePlacement(
        problem: TroubleshootingProblem,
        chosenProduct: TroubleshootingProduct,
        chosenSlot: TroubleshootingSlot,
        roundLimitSeconds: Int,
        elapsedSeconds: Int,
        priorWrongProducts: Int,
        priorWrongPositions: Int
    ): PlacementOutcome {
        val correctProduct = problem.correctProduct
        val correctSlot = correctProduct.targetSlot

        if (chosenProduct == correctProduct && chosenSlot == correctSlot) {
            val points = calculateRoundScore(
                roundLimitSeconds = roundLimitSeconds,
                elapsedSeconds = elapsedSeconds,
                wrongProductCount = priorWrongProducts,
                wrongPositionCount = priorWrongPositions
            )
            return PlacementOutcome.Correct(points)
        }

        if (chosenProduct == correctProduct) {
            val feedback = "Right product! ${chosenProduct.displayName} solves this issue, but it should not be placed on the ${chosenSlot.shortLineLabel}. Try another installation position in the circuit."
            val mistake = TroubleshootingMistake(
                roundNumber = problem.roundNumber,
                problemTitle = problem.title,
                selectedProduct = chosenProduct,
                selectedSlot = chosenSlot,
                correctProduct = correctProduct,
                correctSlot = correctSlot,
                isWrongProduct = false,
                whyWrong = "Placed on the ${chosenSlot.lineLabel} instead of the ${correctSlot.lineLabel}.",
                whyCorrect = problem.learningExplanation,
                installPosition = problem.installationPosition
            )
            return PlacementOutcome.WrongPosition(feedback, mistake)
        }

        val whyWrong = wrongProductReason(problem.correctProduct, chosenProduct)
        val feedback = "Not quite — ${chosenProduct.displayName} is not the right solution here. $whyWrong Try again."
        val mistake = TroubleshootingMistake(
            roundNumber = problem.roundNumber,
            problemTitle = problem.title,
            selectedProduct = chosenProduct,
            selectedSlot = chosenSlot,
            correctProduct = correctProduct,
            correctSlot = correctSlot,
            isWrongProduct = true,
            whyWrong = whyWrong,
            whyCorrect = problem.learningExplanation,
            installPosition = problem.installationPosition
        )
        return PlacementOutcome.WrongProduct(feedback, mistake)
    }

    /**
     * Explains why [chosen] does not solve a problem whose solution is [expected],
     * without spoiling the exact answer so the player can learn and retry.
     */
    fun wrongProductReason(
        expected: TroubleshootingProduct,
        chosen: TroubleshootingProduct
    ): String = when (expected) {
        TroubleshootingProduct.FILTER_DRIER -> when (chosen) {
            TroubleshootingProduct.SUCTION_ACCUMULATOR ->
                "A Suction Accumulator holds liquid refrigerant on the suction line; it does not remove moisture, acids, or solid contaminants."
            TroubleshootingProduct.OIL_SEPARATOR ->
                "An Oil Separator separates lubricating oil from discharge gas; it cannot trap moisture, acids, or dirt particles."
            TroubleshootingProduct.LIQUID_RECEIVER ->
                "A Liquid Receiver stores reserve liquid refrigerant; it does not dry or filter out moisture, acids, and debris."
            TroubleshootingProduct.FILTER_DRIER -> ""
        }

        TroubleshootingProduct.SUCTION_ACCUMULATOR -> when (chosen) {
            TroubleshootingProduct.FILTER_DRIER ->
                "A Filter Drier removes moisture, acids, and particles; it cannot hold back surges of liquid refrigerant before the compressor."
            TroubleshootingProduct.OIL_SEPARATOR ->
                "An Oil Separator separates oil on the discharge side after the compressor; it does not prevent liquid refrigerant from entering the suction inlet."
            TroubleshootingProduct.LIQUID_RECEIVER ->
                "A Liquid Receiver stores high-pressure liquid after the condenser; it is not designed to separate liquid from suction vapour before the compressor."
            TroubleshootingProduct.SUCTION_ACCUMULATOR -> ""
        }

        TroubleshootingProduct.OIL_SEPARATOR -> when (chosen) {
            TroubleshootingProduct.FILTER_DRIER ->
                "A Filter Drier filters moisture, acids, and solid debris; it does not separate and return lubricating oil from discharge gas."
            TroubleshootingProduct.SUCTION_ACCUMULATOR ->
                "A Suction Accumulator protects the compressor from liquid slugging on the suction line; it does not remove escaping oil at the compressor discharge."
            TroubleshootingProduct.LIQUID_RECEIVER ->
                "A Liquid Receiver stores reserve liquid refrigerant after the condenser; it cannot stop oil from circulating out of the compressor."
            TroubleshootingProduct.OIL_SEPARATOR -> ""
        }

        TroubleshootingProduct.LIQUID_RECEIVER -> when (chosen) {
            TroubleshootingProduct.FILTER_DRIER ->
                "A Filter Drier cleans moisture and contaminants from refrigerant; it does not provide reserve liquid storage during high-load demand or servicing."
            TroubleshootingProduct.SUCTION_ACCUMULATOR ->
                "A Suction Accumulator catches low-pressure liquid on the suction line before the compressor; it does not store high-pressure liquid supply after the condenser."
            TroubleshootingProduct.OIL_SEPARATOR ->
                "An Oil Separator returns lubricating oil to the compressor; it cannot store liquid refrigerant or ensure a liquid seal to the TXV."
            TroubleshootingProduct.LIQUID_RECEIVER -> ""
        }
    }
}
