package com.example.motionsensor

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class AlarmEvent(
    val id: Long,
    val timestamp: Long,
    val peakMotion: Float,
    val pinCorrect: Boolean
)

object AlarmStorage {

    private const val FILE_NAME = "alarm_history.json"

    private fun getFile(context: Context): File {
        return File(context.filesDir, FILE_NAME)
    }

    fun save(context: Context, event: AlarmEvent) {
        val all = getAll(context).toMutableList()
        all.add(0, event)
        val array = JSONArray()
        for (e in all) {
            val obj = JSONObject()
            obj.put("id", e.id)
            obj.put("timestamp", e.timestamp)
            obj.put("peakMotion", e.peakMotion.toDouble())
            obj.put("pinCorrect", e.pinCorrect)
            array.put(obj)
        }
        getFile(context).writeText(array.toString())
    }

    fun getAll(context: Context): List<AlarmEvent> {
        val file = getFile(context)
        if (!file.exists()) return emptyList()
        return try {
            val array = JSONArray(file.readText())
            val list = mutableListOf<AlarmEvent>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    AlarmEvent(
                        id         = obj.getLong("id"),
                        timestamp  = obj.getLong("timestamp"),
                        peakMotion = obj.getDouble("peakMotion").toFloat(),
                        pinCorrect = obj.getBoolean("pinCorrect")
                    )
                )
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun deleteAll(context: Context) {
        getFile(context).delete()
    }
}