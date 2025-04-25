package com.example.projet_poubheille

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "trash_preferences")

class PoubelleDataStore(private val context: Context) {
    companion object {
        val TRASH_NAMES_KEY = stringSetPreferencesKey("trash_names")
    }

    val trashNamesFlow: Flow<List<String>> = context.dataStore.data
        .map { preferences ->
            preferences[TRASH_NAMES_KEY]?.toList() ?: listOf("Poubelle 1", "Poubelle 2", "Poubelle 3")
        }

    suspend fun saveTrashNames(names: List<String>) {
        context.dataStore.edit { preferences ->
            preferences[TRASH_NAMES_KEY] = names.toSet()
        }
    }
}
