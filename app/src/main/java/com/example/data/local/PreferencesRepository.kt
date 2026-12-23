package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppPreferences
import com.example.data.model.NeonPalette
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "iudi_sensix_prefs")

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val AUTO_OPEN_FF = booleanPreferencesKey("auto_open_free_fire")
        val PALETTE = stringPreferencesKey("neon_palette")
        val GLOW = floatPreferencesKey("glow_intensity")
        val ANIMATIONS = booleanPreferencesKey("animations_enabled")
        val COMPACT = booleanPreferencesKey("compact_ui")
        val TUTORIAL_SEEN = booleanPreferencesKey("tutorial_seen")
        val MASSINHA_MODE = booleanPreferencesKey("massinha_mode_enabled")
    }

    val preferences: Flow<AppPreferences> = context.dataStore.data.map { prefs ->
        AppPreferences(
            autoOpenFreeFire = prefs[Keys.AUTO_OPEN_FF] ?: false,
            palette = NeonPalette.fromId(prefs[Keys.PALETTE] ?: NeonPalette.PURPLE.id),
            glowIntensity = prefs[Keys.GLOW] ?: 0.75f,
            animationsEnabled = prefs[Keys.ANIMATIONS] ?: true,
            compactUi = prefs[Keys.COMPACT] ?: false,
            tutorialSeen = prefs[Keys.TUTORIAL_SEEN] ?: false,
            massinhaModeEnabled = prefs[Keys.MASSINHA_MODE] ?: false
        )
    }

    suspend fun setAutoOpenFreeFire(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_OPEN_FF] = enabled }
    }

    suspend fun setPalette(palette: NeonPalette) {
        context.dataStore.edit { it[Keys.PALETTE] = palette.id }
    }

    suspend fun setGlowIntensity(intensity: Float) {
        context.dataStore.edit { it[Keys.GLOW] = intensity.coerceIn(0f, 1f) }
    }

    suspend fun setAnimationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.ANIMATIONS] = enabled }
    }

    suspend fun setCompactUi(enabled: Boolean) {
        context.dataStore.edit { it[Keys.COMPACT] = enabled }
    }

    suspend fun setTutorialSeen(seen: Boolean) {
        context.dataStore.edit { it[Keys.TUTORIAL_SEEN] = seen }
    }

    suspend fun setMassinhaModeEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.MASSINHA_MODE] = enabled }
    }
}
