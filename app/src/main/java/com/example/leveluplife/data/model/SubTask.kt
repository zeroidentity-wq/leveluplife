package com.example.leveluplife.data.model

import org.json.JSONArray
import org.json.JSONObject

data class SubTask(val title: String, val done: Boolean)

object SubTaskSerializer {
    fun toJson(subtasks: List<SubTask>): String {
        if (subtasks.isEmpty()) return ""
        val arr = JSONArray()
        subtasks.forEach { st ->
            arr.put(JSONObject().apply {
                put("title", st.title)
                put("done", st.done)
            })
        }
        return arr.toString()
    }

    fun fromJson(json: String?): List<SubTask> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(json)
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                SubTask(obj.getString("title"), obj.optBoolean("done", false))
            }
        } catch (_: Exception) { emptyList() }
    }
}
