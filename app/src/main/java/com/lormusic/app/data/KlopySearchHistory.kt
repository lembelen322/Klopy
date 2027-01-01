/*
 * Adapted from BitChord 1.12 SearchHistory.kt (GPL-3.0).
 */
package com.lormusic.app.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray

/**
 * Local persistent search history (JSON array, max 20 items, newest first).
 * Works offline and independently of any account.
 */
object KlopySearchHistory {
    private const val PREFS_NAME = "klopy_search_history"
    private const val KEY_LOCAL = "recent_local_queries"
    private const val KEY_ONLINE = "recent_online_queries"
    private const val MAX_ENTRIES = 20

    @Volatile
    private var prefs: SharedPreferences? = null

    private val _localQueries = MutableStateFlow<List<String>>(emptyList())
    val localQueries: StateFlow<List<String>> = _localQueries.asStateFlow()

    private val _onlineQueries = MutableStateFlow<List<String>>(emptyList())
    val onlineQueries: StateFlow<List<String>> = _onlineQueries.asStateFlow()

    fun init(context: Context) {
        if (prefs != null) return
        synchronized(this) {
            if (prefs != null) return
            val sp = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs = sp
            _localQueries.value = readList(sp, KEY_LOCAL)
            _onlineQueries.value = readList(sp, KEY_ONLINE)
        }
    }

    fun recordLocal(context: Context, query: String) {
        init(context)
        val q = query.trim()
        if (q.length < 2) return
        val next = (listOf(q) + _localQueries.value.filterNot { it.equals(q, ignoreCase = true) }).take(MAX_ENTRIES)
        _localQueries.value = next
        saveList(KEY_LOCAL, next)
    }

    fun removeLocal(context: Context, query: String) {
        init(context)
        val next = _localQueries.value.filterNot { it.equals(query, ignoreCase = true) }
        _localQueries.value = next
        saveList(KEY_LOCAL, next)
    }

    fun clearLocal(context: Context) {
        init(context)
        _localQueries.value = emptyList()
        saveList(KEY_LOCAL, emptyList())
    }

    fun recordOnline(context: Context, query: String) {
        init(context)
        val q = query.trim()
        if (q.length < 2) return
        val next = (listOf(q) + _onlineQueries.value.filterNot { it.equals(q, ignoreCase = true) }).take(MAX_ENTRIES)
        _onlineQueries.value = next
        saveList(KEY_ONLINE, next)
    }

    fun removeOnline(context: Context, query: String) {
        init(context)
        val next = _onlineQueries.value.filterNot { it.equals(query, ignoreCase = true) }
        _onlineQueries.value = next
        saveList(KEY_ONLINE, next)
    }

    fun clearOnline(context: Context) {
        init(context)
        _onlineQueries.value = emptyList()
        saveList(KEY_ONLINE, emptyList())
    }

    private fun readList(sp: SharedPreferences, key: String): List<String> = runCatching {
        val raw = sp.getString(key, null) ?: return emptyList()
        val arr = JSONArray(raw)
        buildList(arr.length()) {
            for (i in 0 until arr.length()) {
                val item = arr.optString(i).trim()
                if (item.isNotEmpty()) add(item)
            }
        }
    }.getOrDefault(emptyList())

    private fun saveList(key: String, list: List<String>) {
        val arr = JSONArray()
        list.forEach { arr.put(it) }
        prefs?.edit()?.putString(key, arr.toString())?.apply()
    }
}
