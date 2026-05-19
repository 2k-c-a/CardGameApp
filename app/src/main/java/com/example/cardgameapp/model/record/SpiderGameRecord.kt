package com.example.cardgameapp.model.record

import com.example.cardgameapp.spider.SpiderDifficulty
import java.io.Serializable

data class SpiderGameRecord(
    val difficulty: SpiderDifficulty,
    val score: Int,
    val _date: String,
    val _durationSeconds: Int
) : GameRecord(
    gameType = "Spider",
    date = _date,
    durationSeconds = _durationSeconds
), Serializable
