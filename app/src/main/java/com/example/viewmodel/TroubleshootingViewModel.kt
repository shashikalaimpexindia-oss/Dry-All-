package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundCue
import com.example.audio.SoundEffectsPlayer
import com.example.model.ComponentType
import com.example.model.FeedbackMessage
import com.example.model.FeedbackTone
import com.example.model.PerformanceTier
import com.example.model.PlacementOutcome
import com.example.model.RoundRecord
import com.example.model.TroubleshootingEngine
import com.example.model.TroubleshootingMistake
import com.example.model.TroubleshootingProblem
import com.example.model.TroubleshootingProduct
import com.example.model.TroubleshootingSlot
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TroubleshootingUiState(
    val isInitialized: Boolean = false,
    val currentRoundIndex: Int = 0,
    val choiceOrder: List<TroubleshootingProduct> = TroubleshootingEngine.choicesForRound(0),
    val perRoundLimitSeconds: Int = 120,
    val roundRemainingSeconds: Int = 120,
    val roundElapsedSeconds: Int = 0,
    val roundOvertime: Boolean = false,
    val roundSolved: Boolean = false,
    val placedProduct: TroubleshootingProduct? = null,
    val placedSlot: TroubleshootingSlot? = null,
    val selectedProduct: TroubleshootingProduct? = null,
    val roundWrongProducts: Int = 0,
    val roundWrongPositions: Int = 0,
    val lastEarnedPoints: Int = 0,
    val completedRounds: List<RoundRecord> = emptyList(),
    val mistakes: List<TroubleshootingMistake> = emptyList(),
    val isPaused: Boolean = false,
    val isFinished: Boolean = false,
    val feedback: FeedbackMessage? = null,
    val lastWrongSlot: TroubleshootingSlot? = null,
    val wrongShakeTick: Int = 0
) {
    val currentProblem: TroubleshootingProblem
        get() = TroubleshootingEngine.problems[currentRoundIndex.coerceIn(0, TroubleshootingEngine.problems.lastIndex)]

    val solvedCount: Int get() = completedRounds.size

    val firstTryProductCount: Int
        get() = completedRounds.count { it.wrongProductCount == 0 }

    val totalIncorrectAttempts: Int get() = mistakes.size

    val totalElapsedSeconds: Int
        get() = completedRounds.sumOf { it.elapsedSeconds } +
            if (!roundSolved && !isFinished) roundElapsedSeconds else 0

    val finalScore: Int
        get() = completedRounds.sumOf { it.earnedPoints }
            .coerceIn(0, TroubleshootingEngine.MAX_TOTAL_SCORE)

    val performanceTier: PerformanceTier
        get() = TroubleshootingEngine.performanceTier(finalScore)

    val isLastRound: Boolean
        get() = currentRoundIndex >= TroubleshootingEngine.problems.lastIndex
}

/**
 * Self-contained ViewModel for Expert Level 3 – Refrigeration System Troubleshooting Challenge.
 * Kept independent from [AppViewModel] so Game 1 and Game 2 behavior remain untouched.
 */
class TroubleshootingViewModel(application: Application) : AndroidViewModel(application) {

    private val soundPlayer = SoundEffectsPlayer()

    private val _uiState = MutableStateFlow(TroubleshootingUiState())
    val uiState: StateFlow<TroubleshootingUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var feedbackCounter = 0L
    private var settingsSheetOpen = false

    fun startNewChallenge(perRoundSeconds: Int) {
        val safeLimit = perRoundSeconds.coerceIn(60, 300)
        _uiState.value = TroubleshootingUiState(
            isInitialized = true,
            currentRoundIndex = 0,
            choiceOrder = TroubleshootingEngine.choicesForRound(0),
            perRoundLimitSeconds = safeLimit,
            roundRemainingSeconds = safeLimit,
            roundElapsedSeconds = 0
        )
        startTimerLoop()
    }

    fun setSettingsSheetOpen(open: Boolean) {
        settingsSheetOpen = open
    }

    fun setPaused(paused: Boolean) {
        _uiState.update { state ->
            if (!state.isInitialized || state.isFinished) state
            else state.copy(isPaused = paused)
        }
    }

    fun selectProduct(product: TroubleshootingProduct?, soundEnabled: Boolean) {
        val s = _uiState.value
        if (!s.isInitialized || s.isFinished || s.isPaused || s.roundSolved) return
        val next = if (s.selectedProduct == product) null else product
        if (next != null) soundPlayer.play(SoundCue.SELECT, soundEnabled)
        _uiState.update { it.copy(selectedProduct = next) }
    }

    fun attemptDropComponent(
        component: ComponentType,
        slotId: String,
        soundEnabled: Boolean
    ): Boolean {
        val product = TroubleshootingProduct.fromComponentType(component) ?: return false
        val slot = TroubleshootingSlot.fromId(slotId) ?: return false
        return attemptPlacement(product, slot, soundEnabled)
    }

    fun onSlotTapped(slotId: String, soundEnabled: Boolean) {
        val s = _uiState.value
        if (!s.isInitialized || s.isFinished || s.isPaused || s.roundSolved) return
        val slot = TroubleshootingSlot.fromId(slotId) ?: return
        val selected = s.selectedProduct
        if (selected != null) {
            attemptPlacement(selected, slot, soundEnabled)
        } else {
            _uiState.update {
                it.copy(
                    feedback = nextFeedback(
                        "First select one of the four Dry All products below, then tap or drag it onto a piping position.",
                        FeedbackTone.INFO
                    )
                )
            }
        }
    }

    fun attemptPlacement(
        product: TroubleshootingProduct,
        slot: TroubleshootingSlot,
        soundEnabled: Boolean
    ): Boolean {
        val state = _uiState.value
        if (!state.isInitialized || state.isFinished || state.isPaused || state.roundSolved) return false
        val problem = state.currentProblem

        return when (
            val outcome = TroubleshootingEngine.evaluatePlacement(
                problem = problem,
                chosenProduct = product,
                chosenSlot = slot,
                roundLimitSeconds = state.perRoundLimitSeconds,
                elapsedSeconds = state.roundElapsedSeconds,
                priorWrongProducts = state.roundWrongProducts,
                priorWrongPositions = state.roundWrongPositions
            )
        ) {
            is PlacementOutcome.Correct -> {
                val record = RoundRecord(
                    roundNumber = problem.roundNumber,
                    problemTitle = problem.title,
                    product = product,
                    elapsedSeconds = state.roundElapsedSeconds,
                    wrongProductCount = state.roundWrongProducts,
                    wrongPositionCount = state.roundWrongPositions,
                    earnedPoints = outcome.earnedPoints
                )
                _uiState.update {
                    it.copy(
                        roundSolved = true,
                        placedProduct = product,
                        placedSlot = slot,
                        selectedProduct = null,
                        lastEarnedPoints = outcome.earnedPoints,
                        completedRounds = it.completedRounds + record,
                        lastWrongSlot = null,
                        feedback = nextFeedback(
                            "Correct! ${product.displayName} connected — inlet & outlet piping organised (+${outcome.earnedPoints} pts).",
                            FeedbackTone.SUCCESS
                        )
                    )
                }
                soundPlayer.play(SoundCue.PLACE_CORRECT, soundEnabled)
                viewModelScope.launch {
                    delay(240L)
                    soundPlayer.play(SoundCue.PIPE_CONNECT, soundEnabled)
                }
                true
            }

            is PlacementOutcome.WrongPosition -> {
                _uiState.update {
                    it.copy(
                        roundWrongPositions = it.roundWrongPositions + 1,
                        mistakes = it.mistakes + outcome.mistake,
                        lastWrongSlot = slot,
                        wrongShakeTick = it.wrongShakeTick + 1,
                        feedback = nextFeedback(outcome.feedback, FeedbackTone.ERROR)
                    )
                }
                soundPlayer.play(SoundCue.PLACE_WRONG, soundEnabled)
                false
            }

            is PlacementOutcome.WrongProduct -> {
                _uiState.update {
                    it.copy(
                        roundWrongProducts = it.roundWrongProducts + 1,
                        mistakes = it.mistakes + outcome.mistake,
                        selectedProduct = null,
                        lastWrongSlot = slot,
                        wrongShakeTick = it.wrongShakeTick + 1,
                        feedback = nextFeedback(outcome.feedback, FeedbackTone.ERROR)
                    )
                }
                soundPlayer.play(SoundCue.PLACE_WRONG, soundEnabled)
                false
            }
        }
    }

    fun proceedNextRound(soundEnabled: Boolean) {
        val state = _uiState.value
        if (!state.roundSolved || state.isFinished) return

        if (state.isLastRound) {
            timerJob?.cancel()
            _uiState.update {
                it.copy(
                    isFinished = true,
                    feedback = null
                )
            }
            soundPlayer.play(SoundCue.VICTORY, soundEnabled)
        } else {
            val nextIndex = state.currentRoundIndex + 1
            val limit = state.perRoundLimitSeconds
            _uiState.update {
                it.copy(
                    currentRoundIndex = nextIndex,
                    choiceOrder = TroubleshootingEngine.choicesForRound(nextIndex),
                    roundRemainingSeconds = limit,
                    roundElapsedSeconds = 0,
                    roundOvertime = false,
                    roundSolved = false,
                    placedProduct = null,
                    placedSlot = null,
                    selectedProduct = null,
                    roundWrongProducts = 0,
                    roundWrongPositions = 0,
                    lastEarnedPoints = 0,
                    lastWrongSlot = null,
                    feedback = null
                )
            }
            soundPlayer.play(SoundCue.PHASE_UNLOCK, soundEnabled)
        }
    }

    fun exitSession() {
        timerJob?.cancel()
        _uiState.update { it.copy(isInitialized = false, isPaused = false, feedback = null) }
    }

    private fun startTimerLoop() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val s = _uiState.value
                if (!s.isInitialized || s.isFinished) break
                if (s.isPaused || s.roundSolved || settingsSheetOpen) continue

                val nextElapsed = s.roundElapsedSeconds + 1
                val nextRemaining = (s.roundRemainingSeconds - 1).coerceAtLeast(0)
                _uiState.update {
                    it.copy(
                        roundElapsedSeconds = nextElapsed,
                        roundRemainingSeconds = nextRemaining,
                        roundOvertime = nextRemaining == 0
                    )
                }
            }
        }
    }

    private fun nextFeedback(text: String, tone: FeedbackTone): FeedbackMessage {
        feedbackCounter += 1L
        return FeedbackMessage(feedbackCounter, text, tone)
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        soundPlayer.release()
    }
}
