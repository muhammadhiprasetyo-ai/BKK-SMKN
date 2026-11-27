package com.adhi.bkk.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.favDataStore by preferencesDataStore(name = "favorites")

object FavoriteStore {
    private val KEY = stringPreferencesKey("jobs_json")
    private val gson = Gson()
    private val listType = object : TypeToken<List<Lowongan>>() {}.type

    private fun parse(json: String?): List<Lowongan> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            gson.fromJson<List<Lowongan>>(json, listType) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun ringkas(l: Lowongan) = l.copy(
        descriptionHtml = null, descriptionText = null,
        requirementsHtml = null, requirementsText = null,
        howToApplyHtml = null, howToApplyText = null
    )

    fun flow(context: Context): Flow<List<Lowongan>> =
        context.applicationContext.favDataStore.data.map { parse(it[KEY]) }

    suspend fun isFavorite(context: Context, id: Int): Boolean =
        flow(context).first().any { it.id == id }

    suspend fun toggle(context: Context, l: Lowongan): Boolean {
        var sekarangFavorit = false
        context.applicationContext.favDataStore.edit { prefs ->
            val list = parse(prefs[KEY]).toMutableList()
            if (list.removeAll { it.id == l.id }) {
                sekarangFavorit = false
            } else {
                list.add(0, ringkas(l))
                sekarangFavorit = true
            }
            prefs[KEY] = gson.toJson(list)
        }
        return sekarangFavorit
    }
}