package com.example.cardgameapp.model.record

class FreeCellGameRecord(
    date: String,
    durationSeconds: Int,
    val moveCount: Int
) : GameRecord("FreeCell", date, durationSeconds) {

}