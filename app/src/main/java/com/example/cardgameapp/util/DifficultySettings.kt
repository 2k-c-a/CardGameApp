package com.example.cardgameapp.util

import android.content.Context
import com.example.cardgameapp.spider.SpiderDifficulty

object DifficultySettings {
    private const val PREF_NAME = "difficulty_pref"
    private const val KEY_DIFFICULTY = "difficulty"

    fun saveDifficulty(context: Context, difficulty: SpiderDifficulty) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_DIFFICULTY, difficulty.name)
            .apply()
    }

    fun getDifficulty(context: Context): SpiderDifficulty {
        val name = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_DIFFICULTY, SpiderDifficulty.EASY.name)
        return SpiderDifficulty.valueOf(name!!)
    }
}
