package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundCue
import com.example.audio.SoundEffectsPlayer
import com.example.data.SettingsRepository
import com.example.model.CircuitBlueprint
import com.example.model.CircuitBlueprintFactory
import com.example.model.CircuitConfig
import com.example.model.CoaxialRole
import com.example.model.ComponentType
import com.example.model.Difficulty
import com.example.model.FeedbackMessage
import com.example.model.FeedbackTone
import com.example.model.Game2Phase
import com.example.model.GameMode
import com.example.model.GameSettings
import com.example.model.PipeLineType
import com.example.model.SuctionArrangement
import com.example.model.WrongPipeAttempt
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class ActivePopup(
    val component: ComponentType,
    val fromCorrectPlacement: Boolean
)

data class GameUiState(
    val isInitialized: Boolean = false,
    val mode: GameMode = GameMode.COMPLETE_CYCLE,
    val blueprint: CircuitBlueprint = CircuitBlueprintFactory.build(CircuitConfig()),
    /** Map of slotId -> installed ComponentType (includes pre-installed core in Game 1). */
    val placedSlots: Map<String, ComponentType> = emptyMap(),
    /** Remaining unplaced component cards in the bank. */
    val bank: List<ComponentType> = emptyList(),
    /** Optional tap-selected component in bank (alternative to drag-and-drop). */
    val selectedBankComponent: ComponentType? = null,
    /** Game 2: current phase. */
    val game2Phase: Game2Phase = Game2Phase.PLACE_COMPONENTS,
    /** Game 2: active selected refrigerant/oil line type for piping. */
    val selectedPipeType: PipeLineType = PipeLineType.DISCHARGE_GAS,
    /** Game 2: currently picked source slot ID when wiring pipes. */
    val pipeSourceSlotId: String? = null,
    /** IDs of correctly connected pipes (all in Game 1; built progressively in Game 2). */
    val connectedPipeIds: Set<String> = emptySet(),
    /** Last brief wrong pipe trace (for animated red flash in Game 2). */
    val lastWrongPipe: WrongPipeAttempt? = null,
    /** Slots that ever received an incorrect drop attempt (for Game 2 design comparison). */
    val slotsWithErrors: Set<String> = emptySet(),
    /** Pipes that had a wrong attempt targeting them (for Game 2 design comparison). */
    val wrongPipeHistory: List<WrongPipeAttempt> = emptyList(),
    /** Highlighted flash cues. */
    val lastCorrectSlotId: String? = null,
    val lastWrongSlotId: String? = null,
    val wrongShakeTick: Int = 0,
    val hintSlotId: String? = null,
    val hintPipeId: String? = null,
    /** Scoring & timer. */
    val score: Int = 0,
    val correctCount: Int = 0,
    val incorrectCount: Int = 0,
    val componentCorrectCount: Int = 0,
    val pipeCorrectCount: Int = 0,
    val bonusAwarded: Boolean = false,
    val totalDurationSeconds: Int = 120,
    val remainingSeconds: Int = 120,
    val isPaused: Boolean = false,
    val isFinished: Boolean = false,
    val isVictory: Boolean = false,
    val showCompletionModal: Boolean = false,
    val inspectingCorrectCircuit: Boolean = false,
    val activePopup: ActivePopup? = null,
    val feedback: FeedbackMessage? = null
) {
    val totalPlaceableCount: Int
        get() = when (mode) {
            GameMode.COMPLETE_CYCLE -> blueprint.dryAllSlots.size
            GameMode.BUILD_SYSTEM -> blueprint.slots.size
        }

    val totalPipesCount: Int get() = blueprint.pipes.size

    val timeTakenSeconds: Int
        get() = (totalDurationSeconds - remainingSeconds).coerceIn(0, totalDurationSeconds)

    val accuracyPercent: Int
        get() {
            val attempts = correctCount + incorrectCount
            if (attempts == 0) return 0
            return ((correctCount.toFloat() / attempts.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
        }

    val isTimerRunning: Boolean
        get() = isInitialized && !isPaused && !isFinished && activePopup == null

    val isCircuitFlowing: Boolean
        get() = isVictory || inspectingCorrectCircuit

    val remainingComponents: List<ComponentType>
        get() = blueprint.slots
            .filter { !placedSlots.containsKey(it.id) }
            .map { it.expected }

    val remainingPipes
        get() = blueprint.pipes.filter { !connectedPipeIds.contains(it.id) }
}

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepository(application.applicationContext)
    private val soundPlayer = SoundEffectsPlayer()

    val settings: StateFlow<GameSettings> = settingsRepository.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = GameSettings()
    )

    private val _gameState = MutableStateFlow(GameUiState())
    val gameState: StateFlow<GameUiState> = _gameState.asStateFlow()

    private var timerJob: Job? = null
    private var feedbackCounter = 0L
    private var settingsSheetOpen = false

    companion object {
        const val POINTS_COMPONENT = 10
        const val POINTS_PIPE = 10
        const val POINTS_BONUS = 20
        const val PENALTY_WRONG_PIPE = 5
    }

    fun startNewGame(mode: GameMode, customSettings: GameSettings = settings.value) {
        val blueprint = CircuitBlueprintFactory.build(customSettings.circuitConfig)
        val initialPlaced = when (mode) {
            GameMode.COMPLETE_CYCLE -> blueprint.slots
                .filter { it.isCore }
                .associate { it.id to it.expected }
            GameMode.BUILD_SYSTEM -> emptyMap()
        }
        val initialPipes = when (mode) {
            GameMode.COMPLETE_CYCLE -> blueprint.pipes.mapTo(mutableSetOf()) { it.id }
            GameMode.BUILD_SYSTEM -> emptySet()
        }
        val bank = CircuitBlueprintFactory.createInitialBank(blueprint, mode)

        _gameState.value = GameUiState(
            isInitialized = true,
            mode = mode,
            blueprint = blueprint,
            placedSlots = initialPlaced,
            bank = bank,
            selectedBankComponent = null,
            game2Phase = Game2Phase.PLACE_COMPONENTS,
            selectedPipeType = PipeLineType.DISCHARGE_GAS,
            pipeSourceSlotId = null,
            connectedPipeIds = initialPipes,
            totalDurationSeconds = customSettings.timerSeconds,
            remainingSeconds = customSettings.timerSeconds
        )
        startTimerLoop()
    }

    fun restartCurrentGame() {
        val currentMode = _gameState.value.mode
        startNewGame(currentMode)
    }

    fun setSettingsSheetOpen(open: Boolean) {
        settingsSheetOpen = open
    }

    fun setPaused(paused: Boolean) {
        _gameState.update { state ->
            if (!state.isInitialized || state.isFinished) state
            else state.copy(isPaused = paused)
        }
    }

    fun selectBankComponent(component: ComponentType?) {
        val s = _gameState.value
        if (s.isFinished || s.isPaused) return
        val next = if (s.selectedBankComponent == component) null else component
        if (next != null) soundPlayer.play(SoundCue.SELECT, settings.value.soundEnabled)
        _gameState.update { it.copy(selectedBankComponent = next, hintSlotId = null) }
    }

    fun selectPipeType(type: PipeLineType) {
        val s = _gameState.value
        if (s.isFinished || s.isPaused) return
        soundPlayer.play(SoundCue.SELECT, settings.value.soundEnabled)
        _gameState.update { it.copy(selectedPipeType = type, hintPipeId = null) }
    }

    fun clearPipeSource() {
        _gameState.update { it.copy(pipeSourceSlotId = null) }
    }

    /**
     * Validates placing [component] into [slotId].
     * Returns `true` if accepted and snapped, `false` if rejected (caller animates return-to-bank).
     */
    fun attemptPlaceComponent(component: ComponentType, slotId: String): Boolean {
        val state = _gameState.value
        val currentSettings = settings.value
        if (!state.isInitialized || state.isFinished || state.isPaused) return false
        if (state.mode == GameMode.BUILD_SYSTEM && state.game2Phase != Game2Phase.PLACE_COMPONENTS) {
            return false
        }
        val slot = state.blueprint.slotById(slotId) ?: return false
        if (state.placedSlots.containsKey(slotId)) return false
        if (!state.bank.contains(component)) return false

        return if (slot.expected == component) {
            val newPlaced = state.placedSlots + (slotId to component)
            val newBank = state.bank.toMutableList().apply { remove(component) }
            val newComponentCorrect = state.componentCorrectCount + 1
            val newCorrect = state.correctCount + 1
            val newScore = state.score + POINTS_COMPONENT
            val allPlaced = newBank.isEmpty()

            val nextPhase = if (state.mode == GameMode.BUILD_SYSTEM && allPlaced) {
                Game2Phase.CONNECT_PIPES
            } else {
                state.game2Phase
            }

            val game1Won = state.mode == GameMode.COMPLETE_CYCLE && allPlaced
            val showPopup = currentSettings.showEducationalPopups

            val feedbackText = when {
                game1Won -> "Circuit complete! ${component.displayName} installed (+10 pts)."
                state.mode == GameMode.BUILD_SYSTEM && allPlaced ->
                    "All components installed! Now connect the color-coded piping."
                else -> "Correct! ${component.displayName} snapped into place (+10 pts)."
            }

            _gameState.update {
                it.copy(
                    placedSlots = newPlaced,
                    bank = newBank,
                    selectedBankComponent = if (it.selectedBankComponent == component) null else it.selectedBankComponent,
                    game2Phase = nextPhase,
                    score = newScore,
                    correctCount = newCorrect,
                    componentCorrectCount = newComponentCorrect,
                    lastCorrectSlotId = slotId,
                    lastWrongSlotId = null,
                    hintSlotId = null,
                    isFinished = game1Won,
                    isVictory = game1Won,
                    activePopup = if (showPopup) ActivePopup(component, true) else null,
                    feedback = nextFeedback(
                        feedbackText,
                        if (game1Won || allPlaced) FeedbackTone.BONUS else FeedbackTone.SUCCESS
                    )
                )
            }

            when {
                game1Won -> {
                    soundPlayer.play(SoundCue.VICTORY, currentSettings.soundEnabled)
                    if (!showPopup) scheduleCompletionModalReveal()
                }
                allPlaced -> soundPlayer.play(SoundCue.PHASE_UNLOCK, currentSettings.soundEnabled)
                else -> soundPlayer.play(SoundCue.PLACE_CORRECT, currentSettings.soundEnabled)
            }
            true
        } else {
            val msg = if (currentSettings.difficulty == Difficulty.BEGINNER) {
                "${component.shortName} doesn't belong at ${slot.beginnerLabel}. Returned to bank."
            } else {
                "Incorrect position for ${component.shortName}. Returned to bank."
            }
            _gameState.update {
                it.copy(
                    incorrectCount = it.incorrectCount + 1,
                    slotsWithErrors = it.slotsWithErrors + slotId,
                    lastWrongSlotId = slotId,
                    lastCorrectSlotId = null,
                    wrongShakeTick = it.wrongShakeTick + 1,
                    feedback = nextFeedback(msg, FeedbackTone.ERROR)
                )
            }
            soundPlayer.play(SoundCue.PLACE_WRONG, currentSettings.soundEnabled)
            false
        }
    }

    /**
     * Handles tapping a slot on the schematic canvas:
     * - If in Game 2 piping phase: acts as source/target endpoint picker.
     * - If a bank component is selected and slot is empty: attempts placement.
     * - If slot already has a component (and completed/inspecting or empty selection): opens educational spec card.
     */
    fun onSlotTapped(slotId: String) {
        val state = _gameState.value
        val slot = state.blueprint.slotById(slotId) ?: return

        if (state.isFinished || state.inspectingCorrectCircuit) {
            val comp = if (state.inspectingCorrectCircuit) slot.expected else state.placedSlots[slotId]
            if (comp != null) {
                _gameState.update { it.copy(activePopup = ActivePopup(comp, false)) }
            }
            return
        }

        if (state.isPaused) return

        if (state.mode == GameMode.BUILD_SYSTEM && state.game2Phase == Game2Phase.CONNECT_PIPES) {
            val currentSource = state.pipeSourceSlotId
            when {
                currentSource == null -> {
                    soundPlayer.play(SoundCue.SELECT, settings.value.soundEnabled)
                    _gameState.update { it.copy(pipeSourceSlotId = slotId) }
                }
                currentSource == slotId -> {
                    _gameState.update { it.copy(pipeSourceSlotId = null) }
                }
                else -> {
                    attemptConnectPipe(currentSource, slotId, state.selectedPipeType)
                }
            }
            return
        }

        val selected = state.selectedBankComponent
        if (selected != null && !state.placedSlots.containsKey(slotId)) {
            attemptPlaceComponent(selected, slotId)
            return
        }

        val installed = state.placedSlots[slotId]
        if (installed != null) {
            _gameState.update { it.copy(activePopup = ActivePopup(installed, false)) }
        } else if (settings.value.difficulty == Difficulty.BEGINNER) {
            _gameState.update {
                it.copy(
                    hintSlotId = slotId,
                    feedback = nextFeedback("Hint: ${slot.hintText}", FeedbackTone.INFO)
                )
            }
        }
    }

    fun attemptConnectPipe(fromSlotId: String, toSlotId: String, chosenType: PipeLineType): Boolean {
        val state = _gameState.value
        val currentSettings = settings.value
        if (!state.isInitialized || state.isFinished || state.isPaused) return false
        if (state.mode != GameMode.BUILD_SYSTEM || state.game2Phase != Game2Phase.CONNECT_PIPES) return false
        if (fromSlotId == toSlotId) {
            _gameState.update { it.copy(pipeSourceSlotId = null) }
            return false
        }

        val fromSlot = state.blueprint.slotById(fromSlotId) ?: return false
        val toSlot = state.blueprint.slotById(toSlotId) ?: return false

        // Match exact directed edge; also handle friendly hint if player clicked reverse direction
        val exactMatch = state.blueprint.pipes.find {
            it.fromSlotId == fromSlotId && it.toSlotId == toSlotId
        }
        val reverseMatch = state.blueprint.pipes.find {
            it.fromSlotId == toSlotId && it.toSlotId == fromSlotId
        }

        if (exactMatch != null) {
            if (state.connectedPipeIds.contains(exactMatch.id)) {
                _gameState.update {
                    it.copy(
                        pipeSourceSlotId = null,
                        feedback = nextFeedback("That pipe connection is already completed.", FeedbackTone.INFO)
                    )
                }
                return false
            }
            if (exactMatch.lineType == chosenType) {
                val newConnected = state.connectedPipeIds + exactMatch.id
                val allPiped = newConnected.size == state.blueprint.pipes.size
                val bonus = if (allPiped) POINTS_BONUS else 0
                val newScore = state.score + POINTS_PIPE + bonus
                val msg = if (allPiped) {
                    "Full circuit complete! +20 bonus points awarded."
                } else {
                    "Connected: ${fromSlot.expected.shortName} → ${toSlot.expected.shortName} (+10 pts)."
                }
                _gameState.update {
                    it.copy(
                        connectedPipeIds = newConnected,
                        pipeSourceSlotId = null,
                        hintPipeId = null,
                        lastWrongPipe = null,
                        score = newScore,
                        correctCount = it.correctCount + 1,
                        pipeCorrectCount = it.pipeCorrectCount + 1,
                        bonusAwarded = allPiped,
                        isFinished = allPiped,
                        isVictory = allPiped,
                        feedback = nextFeedback(msg, if (allPiped) FeedbackTone.BONUS else FeedbackTone.SUCCESS)
                    )
                }
                if (allPiped) {
                    soundPlayer.play(SoundCue.VICTORY, currentSettings.soundEnabled)
                    scheduleCompletionModalReveal()
                } else {
                    soundPlayer.play(SoundCue.PIPE_CONNECT, currentSettings.soundEnabled)
                }
                return true
            } else {
                val attempt = WrongPipeAttempt(fromSlotId, toSlotId, chosenType, System.currentTimeMillis())
                val msg = if (currentSettings.difficulty == Difficulty.BEGINNER) {
                    "Right path, wrong line type! Use ${exactMatch.lineType.shortName} (-5 pts)."
                } else {
                    "Incorrect refrigerant line type (-5 pts)."
                }
                _gameState.update {
                    it.copy(
                        score = (it.score - PENALTY_WRONG_PIPE).coerceAtLeast(0),
                        incorrectCount = it.incorrectCount + 1,
                        pipeSourceSlotId = null,
                        lastWrongPipe = attempt,
                        wrongPipeHistory = (it.wrongPipeHistory + attempt).takeLast(12),
                        wrongShakeTick = it.wrongShakeTick + 1,
                        feedback = nextFeedback(msg, FeedbackTone.ERROR)
                    )
                }
                soundPlayer.play(SoundCue.PLACE_WRONG, currentSettings.soundEnabled)
                return false
            }
        } else {
            val attempt = WrongPipeAttempt(fromSlotId, toSlotId, chosenType, System.currentTimeMillis())
            val msg = if (reverseMatch != null && currentSettings.difficulty == Difficulty.BEGINNER) {
                "Check flow direction! Pipe flows from ${toSlot.expected.shortName} → ${fromSlot.expected.shortName} (-5 pts)."
            } else {
                "No direct line from ${fromSlot.expected.shortName} to ${toSlot.expected.shortName} (-5 pts)."
            }
            _gameState.update {
                it.copy(
                    score = (it.score - PENALTY_WRONG_PIPE).coerceAtLeast(0),
                    incorrectCount = it.incorrectCount + 1,
                    pipeSourceSlotId = null,
                    lastWrongPipe = attempt,
                    wrongPipeHistory = (it.wrongPipeHistory + attempt).takeLast(12),
                    wrongShakeTick = it.wrongShakeTick + 1,
                    feedback = nextFeedback(msg, FeedbackTone.ERROR)
                )
            }
            soundPlayer.play(SoundCue.PLACE_WRONG, currentSettings.soundEnabled)
            return false
        }
    }

    fun requestHint() {
        if (settings.value.difficulty != Difficulty.BEGINNER) return
        val state = _gameState.value
        if (state.isFinished || state.isPaused) return

        if (state.mode == GameMode.BUILD_SYSTEM && state.game2Phase == Game2Phase.CONNECT_PIPES) {
            val nextPipe = state.blueprint.pipes.firstOrNull { !state.connectedPipeIds.contains(it.id) }
                ?: return
            val from = state.blueprint.slotById(nextPipe.fromSlotId)?.expected?.shortName ?: return
            val to = state.blueprint.slotById(nextPipe.toSlotId)?.expected?.shortName ?: return
            soundPlayer.play(SoundCue.SELECT, settings.value.soundEnabled)
            _gameState.update {
                it.copy(
                    hintPipeId = nextPipe.id,
                    selectedPipeType = nextPipe.lineType,
                    pipeSourceSlotId = nextPipe.fromSlotId,
                    feedback = nextFeedback(
                        "Hint: Connect $from → $to using ${nextPipe.lineType.shortName}.",
                        FeedbackTone.INFO
                    )
                )
            }
        } else {
            val targetComp = state.selectedBankComponent ?: state.bank.firstOrNull() ?: return
            val slot = state.blueprint.slots.firstOrNull {
                it.expected == targetComp && !state.placedSlots.containsKey(it.id)
            } ?: return
            soundPlayer.play(SoundCue.SELECT, settings.value.soundEnabled)
            _gameState.update {
                it.copy(
                    selectedBankComponent = targetComp,
                    hintSlotId = slot.id,
                    feedback = nextFeedback("Hint: ${slot.hintText}", FeedbackTone.INFO)
                )
            }
        }
    }

    fun dismissPopup() {
        val state = _gameState.value
        val shouldReveal = state.isFinished && !state.showCompletionModal && !state.inspectingCorrectCircuit
        _gameState.update { it.copy(activePopup = null) }
        if (shouldReveal) {
            scheduleCompletionModalReveal(delayMs = 550L)
        }
    }

    fun openCorrectCircuitInspection() {
        _gameState.update {
            it.copy(
                showCompletionModal = false,
                inspectingCorrectCircuit = true,
                activePopup = null
            )
        }
    }

    fun reopenCompletionSummary() {
        _gameState.update {
            it.copy(
                inspectingCorrectCircuit = false,
                showCompletionModal = true
            )
        }
    }

    fun exitGameSession() {
        timerJob?.cancel()
        _gameState.update { it.copy(isInitialized = false, isPaused = false, activePopup = null) }
    }

    private fun scheduleCompletionModalReveal(delayMs: Long = 800L) {
        viewModelScope.launch {
            delay(delayMs)
            _gameState.update { s ->
                if (s.isFinished && !s.inspectingCorrectCircuit && s.activePopup == null) {
                    s.copy(showCompletionModal = true)
                } else {
                    s
                }
            }
        }
    }

    private fun startTimerLoop() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val s = _gameState.value
                if (!s.isInitialized || s.isFinished) break
                if (s.isPaused || s.activePopup != null || settingsSheetOpen) continue

                val nextSec = (s.remainingSeconds - 1).coerceAtLeast(0)
                if (nextSec in 1..5) {
                    soundPlayer.play(SoundCue.TICK_URGENT, settings.value.soundEnabled)
                }
                if (nextSec == 0) {
                    soundPlayer.play(SoundCue.TIMEOUT, settings.value.soundEnabled)
                    _gameState.update {
                        it.copy(
                            remainingSeconds = 0,
                            isFinished = true,
                            isVictory = false,
                            showCompletionModal = true,
                            selectedBankComponent = null,
                            pipeSourceSlotId = null,
                            activePopup = null
                        )
                    }
                    break
                } else {
                    _gameState.update { it.copy(remainingSeconds = nextSec) }
                }
            }
        }
    }

    // Settings updates
    fun updateDifficulty(difficulty: Difficulty) {
        viewModelScope.launch {
            settingsRepository.updateSettings { it.copy(difficulty = difficulty) }
            if (difficulty == Difficulty.EXPERT) {
                _gameState.update { it.copy(hintSlotId = null, hintPipeId = null) }
            }
        }
    }

    fun updateTimerSeconds(seconds: Int) {
        val clamped = seconds.coerceIn(60, 300)
        viewModelScope.launch {
            settingsRepository.updateSettings { it.copy(timerSeconds = clamped) }
            _gameState.update { s ->
                if (s.isInitialized && !s.isFinished && s.correctCount == 0 && s.incorrectCount == 0) {
                    s.copy(totalDurationSeconds = clamped, remainingSeconds = clamped)
                } else {
                    s
                }
            }
        }
    }

    fun toggleSound() {
        val next = !settings.value.soundEnabled
        viewModelScope.launch {
            settingsRepository.updateSettings { it.copy(soundEnabled = next) }
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateSettings { it.copy(soundEnabled = enabled) }
        }
    }

    fun toggleFullScreen() {
        val next = !settings.value.fullScreen
        viewModelScope.launch {
            settingsRepository.updateSettings { it.copy(fullScreen = next) }
        }
    }

    fun setFullScreen(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateSettings { it.copy(fullScreen = enabled) }
        }
    }

    fun setShowEducationalPopups(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateSettings { it.copy(showEducationalPopups = enabled) }
        }
    }

    fun updateCoaxialRole(role: CoaxialRole) {
        if (settings.value.circuitConfig.coaxialRole == role) return
        val updatedSettings = settings.value.copy(
            circuitConfig = settings.value.circuitConfig.copy(coaxialRole = role)
        )
        viewModelScope.launch {
            settingsRepository.updateSettings { updatedSettings }
            if (_gameState.value.isInitialized) {
                val mode = _gameState.value.mode
                startNewGame(mode, updatedSettings)
                _gameState.update {
                    it.copy(
                        feedback = nextFeedback(
                            "Circuit layout updated — round restarted.",
                            FeedbackTone.INFO
                        )
                    )
                }
            }
        }
    }

    fun updateSuctionArrangement(arrangement: SuctionArrangement) {
        if (settings.value.circuitConfig.suctionArrangement == arrangement) return
        val updatedSettings = settings.value.copy(
            circuitConfig = settings.value.circuitConfig.copy(suctionArrangement = arrangement)
        )
        viewModelScope.launch {
            settingsRepository.updateSettings { updatedSettings }
            if (_gameState.value.isInitialized) {
                val mode = _gameState.value.mode
                startNewGame(mode, updatedSettings)
                _gameState.update {
                    it.copy(
                        feedback = nextFeedback(
                            "Suction line order updated — round restarted.",
                            FeedbackTone.INFO
                        )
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
