package com.simplemacro.tracker

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

// A small journal: one JSON array per day, no database or network dependency.
class TrackerStore(context: Context) {
    private val prefs = context.getSharedPreferences("macro_journal", Context.MODE_PRIVATE)

    fun goals() = Goals(
        prefs.getString("calorie_goal", null)?.toDoubleOrNull() ?: 2000.0,
        prefs.getString("protein_goal", null)?.toDoubleOrNull() ?: 100.0,
    )

    fun saveGoals(goals: Goals) {
        prefs.edit()
            .putString("calorie_goal", goals.calories.toString())
            .putString("protein_goal", goals.protein.toString())
            .apply()
    }

    fun entries(date: LocalDate): List<Entry> {
        val array = JSONArray(prefs.getString(date.toString(), "[]") ?: "[]")
        return List(array.length()) { index ->
            val item = array.getJSONObject(index)
            Entry(
                macros = Macros(
                    item.amount("calories"), item.amount("protein"),
                    item.amount("carbs"), item.amount("fat"),
                ),
                name = item.getString("name"),
                id = item.getString("id"),
            )
        }
    }

    fun saveEntries(date: LocalDate, entries: List<Entry>) {
        val array = JSONArray()
        entries.forEach { entry ->
            array.put(JSONObject().apply {
                put("id", entry.id)
                put("name", entry.name)
                put("calories", entry.macros.calories)
                put("protein", entry.macros.protein)
                put("carbs", entry.macros.carbs)
                put("fat", entry.macros.fat)
            })
        }
        prefs.edit().putString(date.toString(), array.toString()).apply()
    }

    private fun JSONObject.amount(key: String): Double? =
        if (isNull(key)) null else getDouble(key)
}
