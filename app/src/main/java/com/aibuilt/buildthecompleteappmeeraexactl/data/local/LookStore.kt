package com.aibuilt.buildthecompleteappmeeraexactl.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.lookDataStore by preferencesDataStore("meera_look")

/** Small separate store for colours that are not part of the main settings. */
class LookStore(private val context: Context) {

    private val outfitKey = intPreferencesKey("outfit_colour")
    private val underwearKey = intPreferencesKey("underwear_colour")

    val flow: Flow<Pair<Int, Int>> = context.lookDataStore.data.map { p ->
        (p[outfitKey] ?: 0) to (p[underwearKey] ?: 1)
    }

    suspend fun setOutfit(index: Int) {
        context.lookDataStore.edit { it[outfitKey] = index }
    }

    suspend fun setUnderwear(index: Int) {
        context.lookDataStore.edit { it[underwearKey] = index }
    }
}
