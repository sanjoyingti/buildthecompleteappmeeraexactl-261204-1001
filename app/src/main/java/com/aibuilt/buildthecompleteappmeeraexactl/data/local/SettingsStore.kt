package com.aibuilt.buildthecompleteappmeeraexactl.data.local

import android.content.Context
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.aibuilt.buildthecompleteappmeeraexactl.model.AppSettings
import com.aibuilt.buildthecompleteappmeeraexactl.model.Mood
import com.aibuilt.buildthecompleteappmeeraexactl.model.Outfit
import com.aibuilt.buildthecompleteappmeeraexactl.model.UnderwearStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore("meera_settings")

class SettingsStore(private val context: Context) {

    private object K {
        val hair = intPreferencesKey("hair")
        val outfit = intPreferencesKey("outfit")
        val underwear = intPreferencesKey("underwear")
        val skin = intPreferencesKey("skin")
        val room = intPreferencesKey("room")
        val pitch = floatPreferencesKey("pitch")
        val speed = floatPreferencesKey("speed")
        val intensity = floatPreferencesKey("intensity")
        val danceSpeed = floatPreferencesKey("dance_speed")
        val reacts = booleanPreferencesKey("reacts")
        val wake = booleanPreferencesKey("wake")
        val mood = stringPreferencesKey("mood")
        val apiAddress = stringPreferencesKey("api_address")
        val apiKey = stringPreferencesKey("api_key")
        val apiModel = stringPreferencesKey("api_model")
        val systemPrompt = stringPreferencesKey("system_prompt")
        val temperature = floatPreferencesKey("temperature")
        val modelSiteKey = stringPreferencesKey("model_site_key")
    }

    fun flow(): Flow<AppSettings> = context.settingsDataStore.data.map { p -> p.toSettings() }

    private fun Preferences.toSettings() = AppSettings(
        hairColor = this[K.hair] ?: 0,
        outfit = Outfit.entries.getOrElse(this[K.outfit] ?: 0) { Outfit.SUNDRESS },
        underwear = UnderwearStyle.entries.getOrElse(this[K.underwear] ?: 0) { UnderwearStyle.CLASSIC },
        skinTone = this[K.skin] ?: 1,
        roomColor = this[K.room] ?: 0,
        voicePitch = this[K.pitch] ?: 1f,
        voiceSpeed = this[K.speed] ?: 1f,
        animationIntensity = this[K.intensity] ?: 1f,
        danceSpeed = this[K.dance] ?: 1f,
        reactToVoice = this[K.reacts] ?: true,
        wakeWordEnabled = this[K.wake] ?: true,
        defaultMood = Mood.entries.getOrElse(this[K.mood] ?: 0) { Mood.PLAYFUL },
        apiAddress = this[K.apiAddress] ?: "",
        apiKey = this[K.apiKey] ?: "",
        apiModel = this[K.apiModel] ?: "gpt-4o-mini",
        systemPrompt = this[K.systemPrompt] ?: AppSettings.DEFAULT_PROMPT,
        temperature = this[K.temperature] ?: 0.8f,
        modelSiteKey = this[K.modelSiteKey] ?: ""
    )

    suspend fun update(block: (MutablePreferences, Keys) -> Unit) {
        context.settingsDataStore.edit { prefs -> block(prefs, Keys()) }
    }

    /** Typed facade so the ViewModel never touches raw preference keys. */
    inner class Keys {
        fun hair(p: MutablePreferences, v: Int) { p[K.hair] = v }
        fun outfit(p: MutablePreferences, v: Int) { p[K.outfit] = v }
        fun underwear(p: MutablePreferences, v: Int) { p[K.underwear] = v }
        fun skin(p: MutablePreferences, v: Int) { p[K.skin] = v }
        fun room(p: MutablePreferences, v: Int) { p[K.room] = v }
        fun pitch(p: MutablePreferences, v: Float) { p[K.pitch] = v }
        fun speed(p: MutablePreferences, v: Float) { p[K.speed] = v }
        fun intensity(p: MutablePreferences, v: Float) { p[K.intensity] = v }
        fun danceSpeed(p: MutablePreferences, v: Float) { p[K.danceSpeed] = v }
        fun reacts(p: MutablePreferences, v: Boolean) { p[K.reacts] = v }
        fun wake(p: MutablePreferences, v: Boolean) { p[K.wake] = v }
        fun mood(p: MutablePreferences, v: String) { p[K.mood] = v }
        fun apiAddress(p: MutablePreferences, v: String) { p[K.apiAddress] = v }
        fun apiKey(p: MutablePreferences, v: String) { p[K.apiKey] = v }
        fun apiModel(p: MutablePreferences, v: String) { p[K.apiModel] = v }
        fun systemPrompt(p: MutablePreferences, v: String) { p[K.systemPrompt] = v }
        fun temperature(p: MutablePreferences, v: Float) { p[K.temperature] = v }
        fun modelSiteKey(p: MutablePreferences, v: String) { p[K.modelSiteKey] = v }
    }
}
