package com.example.cardgameapp.util

import android.content.Context
import com.example.cardgameapp.model.record.FreeCellGameRecord
import com.example.cardgameapp.model.record.GameRecord
import com.example.cardgameapp.model.record.SpiderGameRecord
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken

object RecordStorage {
    private const val PREFS_NAME = "game_records"
    private const val KEY_RECORDS = "records"

    private val gson = Gson()

    fun saveRecord(context: Context, newRecord: GameRecord) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val currentRecords = getRawJsonList(context).toMutableList()

        val newJson = gson.toJsonTree(newRecord).asJsonObject
        currentRecords.add(newJson)

        val updatedJson = gson.toJson(currentRecords)
        prefs.edit().putString(KEY_RECORDS, updatedJson).apply()
    }

    fun getRecords(context: Context, gameType: String): List<GameRecord> {
        val rawList = getRawJsonList(context)

        return rawList.mapNotNull { obj ->
            when (obj["gameType"]?.asString) {
                "Spider" -> gson.fromJson(obj, SpiderGameRecord::class.java)
                "FreeCell" -> gson.fromJson(obj, FreeCellGameRecord::class.java)
                else -> null
            }
        }.filter { it.gameType == gameType }
    }

    private fun getRawJsonList(context: Context): List<JsonObject> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_RECORDS, null) ?: return emptyList()

        val type = object : TypeToken<List<JsonObject>>() {}.type
        return gson.fromJson(json, type)
    }
}
