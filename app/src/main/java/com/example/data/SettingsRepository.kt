package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.CircuitConfig
import com.example.model.CoaxialRole
import com.example.model.Difficulty
import com.example.model.GameSettings
import com.example.model.SuctionArrangement
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dryAllDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "dry_all_master_prefs"
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val DIFFICULTY = stringPreferencesKey("difficulty")
        val TIMER_SECONDS = intPreferencesKey("timer_seconds")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val FULL_SCREEN = booleanPreferencesKey("full_screen")
        val SHOW_POPUPS = booleanPreferencesKey("show_educational_popups")
        val COAXIAL_ROLE = stringPreferencesKey("coaxial_role")
        val SUCTION_ARRANGEMENT = stringPreferencesKey("suction_arrangement")
    }

    val settingsFlow: Flow<GameSettings> = context.dryAllDataStore.data.map { prefs ->
        val difficulty = runCatching {
            Difficulty.valueOf(prefs[Keys.DIFFICULTY] ?: Difficulty.BEGINNER.name)
        }.getOrDefault(Difficulty.BEGINNER)

        val coaxialRole = runCatching {
            CoaxialRole.valueOf(prefs[Keys.COAXIAL_ROLE] ?: CoaxialRole.EVAPORATOR.name)
        }.getOrDefault(CoaxialRole.EVAPORATOR)

        val suctionArrangement = runCatching {
            SuctionArrangement.valueOf(
                prefs[Keys.SUCTION_ARRANGEMENT] ?: SuctionArrangement.DRIER_BEFORE_ACCUMULATOR.name
            )
        }.getOrDefault(SuctionArrangement.DRIER_BEFORE_ACCUMULATOR)

        GameSettings(
            difficulty = difficulty,
            timerSeconds = (prefs[Keys.TIMER_SECONDS] ?: 120).coerceIn(60, 300),
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            fullScreen = prefs[Keys.FULL_SCREEN] ?: false,
            showEducationalPopups = prefs[Keys.SHOW_POPUPS] ?: true,
            circuitConfig = CircuitConfig(
                coaxialRole = coaxialRole,
                suctionArrangement = suctionArrangement
            )
        )
    }

    suspend fun updateSettings(transform: (GameSettings) -> GameSettings) {
        context.dryAllDataStore.edit { prefs ->
            val current = GameSettings(
                difficulty = runCatching {
                    Difficulty.valueOf(prefs[Keys.DIFFICULTY] ?: Difficulty.BEGINNER.name)
                }.getOrDefault(Difficulty.BEGINNER),
                timerSeconds = (prefs[Keys.TIMER_SECONDS] ?: 120).coerceIn(60, 300),
                soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
                fullScreen = prefs[Keys.FULL_SCREEN] ?: false,
                showEducationalPopups = prefs[Keys.SHOW_POPUPS] ?: true,
                circuitConfig = CircuitConfig(
                    coaxialRole = runCatching {
                        CoaxialRole.valueOf(prefs[Keys.COAXIAL_ROLE] ?: CoaxialRole.EVAPORATOR.name)
                    }.getOrDefault(CoaxialRole.EVAPORATOR),
                    suctionArrangement = runCatching {
                        SuctionArrangement.valueOf(
                            prefs[Keys.SUCTION_ARRANGEMENT] ?: SuctionArrangement.DRIER_BEFORE_ACCUMULATOR.name
                        )
                    }.getOrDefault(SuctionArrangement.DRIER_BEFORE_ACCUMULATOR)
                )
            )
            val updated = transform(current)
            prefs[Keys.DIFFICULTY] = updated.difficulty.name
            prefs[Keys.TIMER_SECONDS] = updated.timerSeconds.coerceIn(60, 300)
            prefs[Keys.SOUND_ENABLED] = updated.soundEnabled
            prefs[Keys.FULL_SCREEN] = updated.fullScreen
            prefs[Keys.SHOW_POPUPS] = updated.showEducationalPopups
            prefs[Keys.COAXIAL_ROLE] = updated.circuitConfig.coaxialRole.name
            prefs[Keys.SUCTION_ARRANGEMENT] = updated.circuitConfig.suctionArrangement.name
        }
    }
}
