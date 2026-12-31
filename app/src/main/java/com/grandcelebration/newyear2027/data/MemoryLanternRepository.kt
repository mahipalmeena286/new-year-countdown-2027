package com.grandcelebration.newyear2027.data

import android.content.Context
import com.grandcelebration.newyear2027.model.MemoryLanternNote
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/**
 * Offline store for user-released 2026 farewell memory lanterns.
 */
class MemoryLanternRepository(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _lanterns = MutableStateFlow(loadLanterns())
    val lanterns: StateFlow<List<MemoryLanternNote>> = _lanterns.asStateFlow()

    private fun loadLanterns(): List<MemoryLanternNote> {
        val raw = prefs.getString(KEY_LANTERNS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        MemoryLanternNote(
                            id = obj.getLong("id"),
                            message = obj.getString("message"),
                            createdAtLabel = obj.optString("label", "31 Dec 2026")
                        )
                    )
                }
            }
        }.getOrElse { emptyList() }
    }

    fun addLantern(message: String): MemoryLanternNote? {
        val clean = message.trim().take(120)
        if (clean.isEmpty()) return null
        val timeLabel = LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm a"))
        val note = MemoryLanternNote(
            id = System.currentTimeMillis(),
            message = clean,
            createdAtLabel = timeLabel
        )
        val updated = (listOf(note) + _lanterns.value).take(24)
        _lanterns.value = updated
        persist(updated)
        return note
    }

    fun deleteLantern(id: Long) {
        val updated = _lanterns.value.filterNot { it.id == id }
        _lanterns.value = updated
        persist(updated)
    }

    private fun persist(list: List<MemoryLanternNote>) {
        val arr = JSONArray()
        list.forEach { n ->
            arr.put(
                JSONObject().apply {
                    put("id", n.id)
                    put("message", n.message)
                    put("label", n.createdAtLabel)
                }
            )
        }
        prefs.edit().putString(KEY_LANTERNS, arr.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "new_year_2027_memories"
        private const val KEY_LANTERNS = "lantern_notes_json"
    }
}
