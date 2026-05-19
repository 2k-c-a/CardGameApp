package com.example.cardgameapp.model.record

import com.example.cardgameapp.spider.SpiderDifficulty
import java.io.Serializable

open class GameRecord(
    val gameType: String,
    val date: String,
    val durationSeconds: Int
) : Serializable