package com.example.pausasactivas.ui

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// DataStore global
val Context.dataStore by preferencesDataStore("area_prefs")

class DataStoreManager(private val context: Context) {

    companion object {
        val AREA_KEY = stringPreferencesKey("area_name")
        val CUMPLIMIENTOS_KEY = stringPreferencesKey("cumplimientos")
    }

    // Obtener nombre del área
    val areaName: Flow<String?> = context.dataStore.data
        .map { preferences -> preferences[AREA_KEY] }

    // Guardar nombre del área
    suspend fun saveArea(name: String) {
        context.dataStore.edit { preferences ->
            preferences[AREA_KEY] = name
        }
    }

    // Guardar fecha de cumplimiento
    suspend fun guardarCumplimiento(fecha: String) {
        context.dataStore.edit { prefs ->
            val actuales = prefs[CUMPLIMIENTOS_KEY]?.split(",")?.toMutableSet() ?: mutableSetOf()
            actuales.add(fecha)
            prefs[CUMPLIMIENTOS_KEY] = actuales.joinToString(",")
        }
    }

    // Obtener lista de días cumplidos
    val cumplimientos: Flow<Set<String>> = context.dataStore.data
        .map { prefs ->
            prefs[CUMPLIMIENTOS_KEY]?.split(",")?.toSet() ?: emptySet()
        }
}
